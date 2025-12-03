package com.visioners.civic.subcomplaint.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.visioners.civic.complaint.entity.Department;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.subcomplaint.model.SubComplaintStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sub_complaint_assignment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubComplaintAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Reference to the parent sub-complaint
     */
    @ManyToOne
    @JoinColumn(name = "sub_complaint_id", nullable = false)
    @JsonBackReference
    private SubComplaint subComplaint;

    /**
     * Target department that is being asked for help
     */
    @ManyToOne
    @JoinColumn(name = "target_department_id", nullable = false)
    @JsonManagedReference
    private Department targetDepartment;

    /**
     * Specific note for this department about what help is needed
     */
    @Column(name = "note", nullable = false, length = 1000)
    private String note;

    /**
     * Status of this specific assignment (independent of other assignments)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubComplaintStatus status;

    /**
     * Staff member assigned to handle this (optional, can be assigned later)
     */
    @ManyToOne
    @JoinColumn(name = "assigned_to_staff_id")
    @JsonManagedReference
    private Staff assignedTo;

    /**
     * Staff member (officer) who assigned this to a worker
     */
    @ManyToOne
    @JoinColumn(name = "assigned_by_staff_id")
    @JsonManagedReference
    private Staff assignedBy;

    /**
     * When this assignment was assigned to a staff member
     */
    @Column(name = "assigned_at")
    private Instant assignedAt;

    /**
     * Resolution note from the target department
     */
    @Column(name = "resolution_note", length = 1000)
    private String resolutionNote;

    /**
     * Image URL from parent complaint (copied when assignment is created)
     */
    @Column(name = "image_url")
    private String imageUrl;

    /**
     * Solution image URL uploaded by worker (stored in S3)
     */
    @Column(name = "solution_image_url")
    private String solutionImageUrl;

    /**
     * Latitude coordinate where worker resolved the assignment
     */
    @Column(name = "solution_lat")
    private Double solutionLat;

    /**
     * Longitude coordinate where worker resolved the assignment
     */
    @Column(name = "solution_lon")
    private Double solutionLon;

    /**
     * When this assignment was resolved
     */
    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
