package com.visioners.civic.subcomplaint.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.complaint.entity.Department;
import com.visioners.civic.staff.entity.Staff;
import com.visioners.civic.subcomplaint.model.SubComplaintStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sub_complaint")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubComplaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Generated sub-complaint ID in format: {parent_complaint_id}_SUB_COM_{origin_dept_id}
     * Example: C09H2_SUB_COM_5
     */
    @Column(name = "sub_complaint_id", unique = true, nullable = false)
    private String subComplaintId;

    /**
     * Reference to the original/parent complaint
     */
    @ManyToOne
    @JoinColumn(name = "parent_complaint_id", nullable = false)
    @JsonManagedReference
    private Complaint parentComplaint;

    /**
     * Department that initiated/created this sub-complaint (requesting help)
     */
    @ManyToOne
    @JoinColumn(name = "origin_department_id", nullable = false)
    @JsonManagedReference
    private Department originDepartment;

    /**
     * Staff member who created this sub-complaint request
     */
    @ManyToOne
    @JoinColumn(name = "created_by_staff_id", nullable = false)
    @JsonManagedReference
    private Staff createdBy;

    /**
     * Overall status of this sub-complaint
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubComplaintStatus status;

    /**
     * General note about why help is needed
     */
    @Column(name = "general_note", length = 1000)
    private String generalNote;

    /**
     * Assignments to target departments - one per department
     */
    @OneToMany(mappedBy = "subComplaint", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @Builder.Default
    private List<SubComplaintAssignment> assignments = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Helper method to add an assignment
     */
    public void addAssignment(SubComplaintAssignment assignment) {
        assignments.add(assignment);
        assignment.setSubComplaint(this);
    }
}
