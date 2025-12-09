package com.visioners.civic.complaint.service;

import java.io.IOException;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.visioners.civic.auth.userdetails.UserPrincipal;
import com.visioners.civic.aws.S3Service;
import com.visioners.civic.complaint.Specifications.ComplaintSpecification;
import com.visioners.civic.complaint.dto.ComplaintView;
import com.visioners.civic.complaint.dto.departmentcomplaintdtos.ComplaintRejectView;
import com.visioners.civic.complaint.dto.departmentcomplaintdtos.ComplaintViewDTO;
import com.visioners.civic.complaint.dto.fieldworkerdtos.FieldWorkerComplaintStatsDTO;
import com.visioners.civic.complaint.dto.fieldworkerdtos.ResolveComplaintDto;
import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.complaint.model.IssueSeverity;
import com.visioners.civic.complaint.model.IssueStatus;
import com.visioners.civic.complaint.model.NotificationType;
import com.visioners.civic.complaint.model.ReopenStatus;
import com.visioners.civic.complaint.repository.ComplaintRepository;
import com.visioners.civic.notification.ComplaintNotificationService;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.staff.service.StaffService;
import com.visioners.civic.complaint.model.ActionType;
import com.visioners.civic.complaint.model.ActorType;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FieldWorkerComplaintService {

    private final double WORKER_RADIUS = 50;

    private final StaffService staffService;
    private final ComplaintRepository complaintRepository;
    private final ComplaintService complaintService;
    private final S3Service s3Service;
    private final ComplaintNotificationService notificationService;
    private final ComplaintAuditService auditService;
    private final com.visioners.civic.subcomplaint.repository.SubComplaintAssignmentRepository subComplaintAssignmentRepository;
    
    /**
     * Get unified view of all assigned work for a worker
     * Includes both regular complaints AND sub-complaint assignments
     * This provides a single API for workers to see all their tasks
     */
    public Page<com.visioners.civic.complaint.dto.UnifiedWorkerTaskView> viewAssignedComplaints(
            UserPrincipal principal,
            Pageable page,
            IssueSeverity severity,
            Date from, Date to) {

        Staff staff = staffService.getStaff(principal.getUser());

        // Get regular complaints
        Specification<Complaint> specification = ComplaintSpecification
                .getComplaintSpecification(severity, null, from, to);
        specification = specification
                .and(ComplaintSpecification.hasAssignedTo(staff));

        Page<Complaint> complaints = complaintRepository.findAll(specification, page);

        // Get sub-complaint assignments
        java.util.List<com.visioners.civic.subcomplaint.entity.SubComplaintAssignment> assignments =
                subComplaintAssignmentRepository.findByAssignedToOrderByAssignedAtDesc(staff);

        // Filter sub-complaint assignments by date and severity if provided
        if (from != null || to != null || severity != null) {
            assignments = assignments.stream()
                    .filter(a -> {
                        boolean matches = true;

                        // Date filtering
                        if (from != null) {
                            matches = matches && a.getAssignedAt() != null &&
                                    a.getAssignedAt().isAfter(from.toInstant());
                        }
                        if (to != null) {
                            matches = matches && a.getAssignedAt() != null &&
                                    a.getAssignedAt().isBefore(to.toInstant());
                        }

                        // Severity filtering (from parent complaint)
                        if (severity != null) {
                            matches = matches &&
                                    a.getSubComplaint().getParentComplaint().getSeverity() == severity;
                        }

                        return matches;
                    })
                    .collect(java.util.stream.Collectors.toList());
        }

        // Combine into unified view - prioritize by creation/assignment date
        java.util.List<com.visioners.civic.complaint.dto.UnifiedWorkerTaskView> unifiedTasks =
                new java.util.ArrayList<>();

        // Add regular complaints
        complaints.getContent().forEach(complaint -> {
            if(complaint.getRepresentativeId() == null){
                unifiedTasks.add(buildUnifiedViewFromComplaint(complaint));
            }
        });

        // Add sub-complaint assignments (limited to page size)
        int remainingSlots = page.getPageSize() - complaints.getContent().size();
        assignments.stream()
                .limit(Math.max(0, remainingSlots))
                .forEach(assignment -> {
                    unifiedTasks.add(buildUnifiedViewFromAssignment(assignment));
                });

        // Sort by date (most recent first)
        unifiedTasks.sort((a, b) -> {
            // For simplicity, we'll keep the original order
            // In production, you might want to sort by a common timestamp field
            return 0;
        });

        return new org.springframework.data.domain.PageImpl<>(
                unifiedTasks,
                page,
                complaints.getTotalElements() + assignments.size());
    }

    /**
     * Build unified view from regular complaint
     */
    private com.visioners.civic.complaint.dto.UnifiedWorkerTaskView buildUnifiedViewFromComplaint(
            Complaint complaint) {
        
        return com.visioners.civic.complaint.dto.UnifiedWorkerTaskView.builder()
                .taskId(complaint.getComplaintId())
                .taskType(com.visioners.civic.complaint.dto.UnifiedWorkerTaskView.TaskType.COMPLAINT)
                .parentComplaintId(complaint.getComplaintId())
                .imageUrl(complaint.getImageUrl())
                .status(complaint.getStatus())
                .severity(complaint.getSeverity())
                .location(complaint.getLocationPoint() != null 
                        ? com.visioners.civic.complaint.model.Location.builder()
                                .latitude(complaint.getLocationPoint().getY())
                                .longitude(complaint.getLocationPoint().getX())
                                .build()
                        : null)
                .assignedBy(complaint.getAssignedBy() != null 
                        ? complaint.getAssignedBy().getUser().getUsername() 
                        : null)
                .assignedTo(complaint.getAssignedTo() != null 
                        ? complaint.getAssignedTo().getUser().getUsername() 
                        : null)
                .solutionImageUrl(complaint.getSolutionImageUrl())
                .solutionNote(complaint.getSolutionNote())
                .mergeCount(complaint.getMergeCount())
                .subComplaintId(null)
                .originDepartmentName(null)
                .targetDepartmentName(null)
                .assignmentNote(null)
                .criticalStatus(complaint.getCriticalTags())
                .proximityScore(complaint.getProximityScore())
                .build();
    }
    
    /**
     * Build unified view from sub-complaint assignment
     */
    private com.visioners.civic.complaint.dto.UnifiedWorkerTaskView buildUnifiedViewFromAssignment(
            com.visioners.civic.subcomplaint.entity.SubComplaintAssignment assignment) {
        
        Complaint parentComplaint = assignment.getSubComplaint().getParentComplaint();
        
        // Map SubComplaintStatus to IssueStatus for unified view
        IssueStatus mappedStatus = switch (assignment.getStatus()) {
            case OPEN -> IssueStatus.OPEN;
            case IN_PROGRESS -> IssueStatus.ASSIGNED;
            case RESOLVED -> IssueStatus.RESOLVED;
            case CLOSED -> IssueStatus.CLOSED;
        };
        
        return com.visioners.civic.complaint.dto.UnifiedWorkerTaskView.builder()
                .taskId("SUB_" + assignment.getId())
                .taskType(com.visioners.civic.complaint.dto.UnifiedWorkerTaskView.TaskType.SUB_COMPLAINT_ASSIGNMENT)
                .parentComplaintId(parentComplaint.getComplaintId())
                .imageUrl(parentComplaint.getImageUrl())
                .status(mappedStatus)
                .severity(parentComplaint.getSeverity())
                .location(parentComplaint.getLocationPoint() != null 
                        ? com.visioners.civic.complaint.model.Location.builder()
                                .latitude(parentComplaint.getLocationPoint().getY())
                                .longitude(parentComplaint.getLocationPoint().getX())
                                .build()
                        : null)
                .assignedBy(assignment.getAssignedBy() != null 
                        ? assignment.getAssignedBy().getUser().getUsername() 
                        : null)
                .assignedTo(assignment.getAssignedTo() != null 
                        ? assignment.getAssignedTo().getUser().getUsername() 
                        : null)
                .solutionImageUrl(assignment.getSolutionImageUrl())
                .solutionNote(assignment.getResolutionNote())
                .mergeCount(parentComplaint.getMergeCount())
                .subComplaintId(assignment.getSubComplaint().getSubComplaintId())
                .originDepartmentName(assignment.getSubComplaint().getOriginDepartment().getName())
                .targetDepartmentName(assignment.getTargetDepartment().getName())
                .assignmentNote(assignment.getNote())
                .criticalStatus(parentComplaint.getCriticalTags())
                .proximityScore(parentComplaint.getProximityScore())
                .build();
    }

    @Transactional
    public ComplaintView resolve(UserPrincipal principal,
            MultipartFile imageFile,
            ResolveComplaintDto resolveComplaintDto) throws IOException {

        Complaint complaint = complaintService.getComplaintByComplaintId(resolveComplaintDto.complaintId());

        Staff worker = staffService.getStaff(principal.getUser());

        validateResolve(worker, complaint);

        boolean isWithin = complaintRepository.isWorkerWithinDistance(resolveComplaintDto.complaintId(),
                resolveComplaintDto.lat(), resolveComplaintDto.lon(), WORKER_RADIUS);

        if (!isWithin) {
            throw new com.visioners.civic.exception.InvalidAssignmentException("Worker must be within 50 meters of complaint location to resolve it.");
        }
        
        String solutionImageUrl = s3Service.uploadFile(imageFile, complaint.getRaisedBy().getId());

        complaint.setResolvedAt(Instant.now());
        complaint.setSolutionImageUrl(solutionImageUrl);
        complaint.setSolutionNote(resolveComplaintDto.solutionNote());
        complaint.setStatus(IssueStatus.RESOLVED);

        complaintRepository.save(complaint);

        notificationService.notifyDepartmentOfficer(
                complaint.getComplaintId(),
                complaint.getAssignedBy().getDepartment().getId(),
                NotificationType.RESOLVED_COMPLAINT);

        // audit: worker resolved
        try {
            auditService.log(
                    complaint.getId(),
                    null,
                    ActionType.WORKER_RESOLVED,
                    ActorType.WORKER,
                    worker.getId(),
                    IssueStatus.ASSIGNED.name(),
                    complaint.getStatus().name(),
                    resolveComplaintDto.solutionNote(),
                    complaint.getSolutionImageUrl(),
                    null,
                    resolveComplaintDto.lat(),
                    resolveComplaintDto.lon());
        } catch (Exception ex) {
            // continue on audit failure
        }

        Complaint rep = complaintService.getRootRepresentative(complaint);
        var children = complaintService.getClusterMembers(rep);
        syncResolve(rep, children, resolveComplaintDto.lat(), resolveComplaintDto.lon());

        return ComplaintService.getComplaintView(complaint);
    }

    //sync resolve
    @Transactional
    void syncResolve(Complaint rep, List<Complaint> children, double lat, double lon){
        for(Complaint complaint : children){
            complaint.setResolvedAt(Instant.now());
            complaint.setSolutionImageUrl(rep.getSolutionImageUrl());
            complaint.setSolutionNote(rep.getSolutionNote());
            complaint.setStatus(rep.getStatus());

            complaintRepository.save(complaint);

            notificationService.notifyDepartmentOfficer(
                    complaint.getComplaintId(),
                    complaint.getAssignedBy().getDepartment().getId(),
                    NotificationType.RESOLVED_COMPLAINT);

            // audit: worker resolved
            try {
                auditService.log(
                        complaint.getId(),
                        null,
                        ActionType.WORKER_RESOLVED,
                        ActorType.WORKER,
                        complaint.getAssignedTo().getId(),
                        IssueStatus.ASSIGNED.name(),
                        complaint.getStatus().name(),
                        complaint.getSolutionNote(),
                        complaint.getSolutionImageUrl(),
                        null,
                        lat,
                        lon);
            } catch (Exception ex) {
                // continue on audit failure
            }
        }
    }

    private void validateResolve(Staff worker, Complaint complaint) {
        if (!worker.equals(complaint.getAssignedTo())) {
            throw new com.visioners.civic.exception.UnauthorizedActionException("Complaint " + complaint.getId() + " not assigned to staff " + worker.getId());
        }
        if (complaint.getStatus() != IssueStatus.ASSIGNED) {
            throw new com.visioners.civic.complaint.exception.InvalidStatusTransitionException("Complaint " + complaint.getId() + " is not in ASSIGNED status");
        }
    }

    public Page<ComplaintRejectView> rejectedComplaints(UserPrincipal principal, Pageable page) {
        Staff worker = staffService.getStaff(principal.getUser());
        
        Specification<Complaint> specification = ComplaintSpecification.hasAssignedTo(worker)
                .and(ComplaintSpecification.hasRejected())
                .and(ComplaintSpecification.hasStatus(ReopenStatus.ASSIGNED));

        Page<Complaint> complaints = complaintRepository.findAll(specification, page);

        return complaints.map(c -> ComplaintRejectView.builder()
                .id(c.getId())
                .raisedBy(c.getRaisedBy().getUsername())
                .assignedBy(c.getAssignedBy().getUser().getUsername())
                .assignedTo(c.getAssignedTo().getUser().getUsername())
                .imageUrl(c.getImageUrl())
                .status(c.getStatus())
                .severity(c.getSeverity())
                .location(ComplaintService.convertToLocation(c))
                .rejectionNote(c.getRejectionNote())
                .solutionImageUrl(c.getSolutionImageUrl())
                .solutionNote(c.getSolutionNote())
                .build());
    }

    public FieldWorkerComplaintStatsDTO getComplaintStats(UserPrincipal principal, Date from, Date to) {
        Staff worker = staffService.getStaff(principal.getUser());

        Specification<Complaint> baseSpec = ComplaintSpecification
                .getComplaintSpecification(null, null, from, to)
                .and(ComplaintSpecification.hasAssignedTo(worker));

        long total = complaintRepository.count(baseSpec);
        long open = complaintRepository.count(baseSpec.and(ComplaintSpecification.hasStatus(IssueStatus.OPEN)));
        long assigned = complaintRepository.count(baseSpec.and(ComplaintSpecification.hasStatus(IssueStatus.ASSIGNED)));
        long resolved = complaintRepository.count(baseSpec.and(ComplaintSpecification.hasStatus(IssueStatus.RESOLVED)));
        long rejected = complaintRepository.count(baseSpec.and(ComplaintSpecification.hasRejected()));
        long closed = complaintRepository.count(baseSpec.and(ComplaintSpecification.hasStatus(IssueStatus.CLOSED)));

        return FieldWorkerComplaintStatsDTO.builder()
                .total(total)
                .open(open)
                .assigned(assigned)
                .resolved(resolved)
                .rejected(rejected)
                .closed(closed)
                .build();
    }

    public ComplaintViewDTO getComplaintDetail(UserPrincipal principal, String complaintId) {
        Staff worker = staffService.getStaff(principal.getUser());
        Complaint complaint = complaintService.getComplaintByComplaintId(complaintId);

        if (!worker.equals(complaint.getAssignedTo())) {
            throw new com.visioners.civic.exception.UnauthorizedActionException("You are not authorized to view this complaint");
        }

        return complaintService.mapToComplaintViewDTO(complaint);
    }
}
