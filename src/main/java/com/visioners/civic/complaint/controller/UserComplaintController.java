    package com.visioners.civic.complaint.controller;

    import java.io.IOException;
    import java.util.Date;
    import java.util.Map;

    import com.visioners.civic.complaint.dto.usercomplaintdtos.*;
    import org.springframework.data.web.SortDefault;
    import org.springframework.format.annotation.DateTimeFormat;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.MediaType;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.access.prepost.PreAuthorize;
    import org.springframework.security.core.annotation.AuthenticationPrincipal;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PathVariable;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.RequestBody;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RequestParam;
    import org.springframework.web.bind.annotation.RequestPart;
    import org.springframework.web.bind.annotation.RestController;
    import org.springframework.web.multipart.MultipartFile;

    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.visioners.civic.auth.userdetails.UserPrincipal;
    import com.visioners.civic.complaint.model.IssueSeverity;
    import com.visioners.civic.complaint.model.IssueStatus;
    import com.visioners.civic.complaint.service.UserComplaintService;
    import org.springframework.data.domain.*;

    import lombok.RequiredArgsConstructor;

    @RestController
    @RequestMapping("/api/users/complaints")
    @PreAuthorize("hasRole('USER')")
    @RequiredArgsConstructor
    public class UserComplaintController {

        private final UserComplaintService userComplaintService;

        @PostMapping(
        value = "/precheck",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<DuplicateCheckResponse> precheckDuplicate(
            @RequestBody ComplaintRaiseRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        DuplicateCheckResponse response =
                userComplaintService.precheckDuplicate(request, principal);

        return ResponseEntity.ok(response);
    }


        @PostMapping(value = "/join", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<Map<String, Object>> joinComplaint(
                @RequestPart MultipartFile imageFile,
                @AuthenticationPrincipal UserPrincipal principal, @RequestPart("data")String data) throws IOException {

            ObjectMapper mapper = new ObjectMapper();
            ComplaintRaiseRequest request = mapper.readValue(data, ComplaintRaiseRequest.class);

            userComplaintService.joinExistingComplaint(principal, request, imageFile);

            return ResponseEntity.ok(Map.of(
                    "status", "JOINED",
                    "complaintId", request.representativeId(),
                    "message", "You have successfully joined the complaint"));
        }

        @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<ComplaintRaiseResponseDTO> raiseComplaint(
                @RequestPart("data") String data,
                @RequestPart MultipartFile imageFile,
                @RequestPart(required = false) MultipartFile audioFile,
                @AuthenticationPrincipal UserPrincipal principal) throws IOException {

            ObjectMapper mapper = new ObjectMapper();
            ComplaintRaiseRequest request = mapper.readValue(data, ComplaintRaiseRequest.class);

            ComplaintRaiseResponseDTO response = userComplaintService.raiseComplaint(request, imageFile, audioFile,
                    principal);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        /** Paginated complaints for user with optional filters */
        @GetMapping
        public ResponseEntity<Page<ComplaintSummaryDTO>> getAllComplaints(
                @AuthenticationPrincipal UserPrincipal principal,
                @SortDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable page,
                @RequestParam(required = false) IssueSeverity severity,
                @RequestParam(required = false) IssueStatus status,
                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date from,
                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date to) {

            Page<ComplaintSummaryDTO> complaints = userComplaintService.getAllComplaints(principal, page, severity, status,
                    from, to);
            return ResponseEntity.ok(complaints);
        }

        @GetMapping("/{id}")
        public ResponseEntity<ComplaintDetailDTO> getComplaintDetail(
                @AuthenticationPrincipal UserPrincipal principal,
                @PathVariable String id) {

            ComplaintDetailDTO detail = userComplaintService.getComplaintDetail(principal, id);
            return ResponseEntity.ok(detail);
        }

        /** User complaint statistics */
        @GetMapping("/stats")
        public ResponseEntity<ComplaintStatisticsDTO> getUserStats(
                @AuthenticationPrincipal UserPrincipal principal,
                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date from,
                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date to) {

            ComplaintStatisticsDTO stats = userComplaintService.getUserStatistics(principal, from, to);
            return ResponseEntity.ok(stats);
        }
    }
