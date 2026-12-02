package com.smashcourt.pos.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "approval_requests")
public class ApprovalRequestEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String txnCode;

    @Column(nullable = false)
    private String requestedBy;

    @Column(nullable = false)
    private String requestType;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private int originalAmount;

    @Column(nullable = false)
    private int requestedAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalStatus status = ApprovalStatus.PENDING;

    @Column(nullable = false)
    private Instant requestedAt = Instant.now();

    public UUID getId() { return id; }
    public String getTxnCode() { return txnCode; }
    public void setTxnCode(String txnCode) { this.txnCode = txnCode; }
    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public int getOriginalAmount() { return originalAmount; }
    public void setOriginalAmount(int originalAmount) { this.originalAmount = originalAmount; }
    public int getRequestedAmount() { return requestedAmount; }
    public void setRequestedAmount(int requestedAmount) { this.requestedAmount = requestedAmount; }
    public ApprovalStatus getStatus() { return status; }
    public void setStatus(ApprovalStatus status) { this.status = status; }
    public Instant getRequestedAt() { return requestedAt; }
}
