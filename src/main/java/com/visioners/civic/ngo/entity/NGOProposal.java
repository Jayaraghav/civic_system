package com.visioners.civic.ngo.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import com.visioners.civic.complaint.entity.Complaint;
import com.visioners.civic.ngo.model.ProposalStatus;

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
 * NGO Proposal - When an NGO proposes to handle a complaint
 * Officer can approve/reject the proposal
 * If approved, NGO can submit solution
 */
@Entity
@Table(name = "ngo_proposal")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NGOProposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String proposalId; // public proposal id like C09H2_NGO_PROP_1

    @ManyToOne
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne
    @JoinColumn(name = "ngo_id", nullable = false)
    private NGO ngo;

    @Column(length = 1000)
    private String proposalNote; // Why NGO thinks they can handle it

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProposalStatus status = ProposalStatus.PENDING;

    /** Officer's approval/rejection note */
    @Column(name = "decision_note", length = 1000)
    private String decisionNote;

    /** Officer who approved/rejected the proposal */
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
