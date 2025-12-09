package com.visioners.civic.ngo.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.ngo.model.SolutionStatus;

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

/**
 * NGO Solution - Solution submitted by NGO for a complaint
 * Officer can approve/reject, if rejected NGO can resubmit
 */
@Entity
@Table(name = "ngo_solution")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NGOSolution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String solutionId; // public solution id like C09H2_NGO_SOL_1

    @ManyToOne
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne
    @JoinColumn(name = "ngo_proposal_id", nullable = false)
    private NGOProposal ngoProposal;

    @ManyToOne
    @JoinColumn(name = "ngo_id", nullable = false)
    private NGO ngo;

    /** Solution image uploaded by NGO */
    @Column(nullable = false, name = "solution_image_url")
    private String solutionImageUrl;

    /** Solution description/note */
    @Column(length = 1000)
    private String solutionNote;

    /** Coordinates where solution was implemented */
    private Double latitude;
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SolutionStatus status = SolutionStatus.PENDING;

    /** Officer's approval/rejection note */
    @Column(name = "decision_note", length = 1000)
    private String decisionNote;

    /** Officer who approved/rejected */
    @ManyToOne
    @JoinColumn(name = "decided_by_id")
    private com.visioners.civic.staff.entity.Staff decidedBy;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
