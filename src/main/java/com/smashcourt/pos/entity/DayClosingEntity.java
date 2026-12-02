package com.smashcourt.pos.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "day_closings")
public class DayClosingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String employeeName;

    @Column(nullable = false)
    private String employeeCode;

    @Column(nullable = false)
    private String dateLabel;

    @Column(nullable = false)
    private int expectedCash;

    @Column(nullable = false)
    private int declaredCash;

    @Column(nullable = false)
    private int upiTotal;

    @Column(nullable = false)
    private int totalAmount;

    @Column(nullable = false)
    private int transactionCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayClosingStatus status = DayClosingStatus.PENDING;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    public String getDateLabel() { return dateLabel; }
    public void setDateLabel(String dateLabel) { this.dateLabel = dateLabel; }
    public int getExpectedCash() { return expectedCash; }
    public void setExpectedCash(int expectedCash) { this.expectedCash = expectedCash; }
    public int getDeclaredCash() { return declaredCash; }
    public void setDeclaredCash(int declaredCash) { this.declaredCash = declaredCash; }
    public int getUpiTotal() { return upiTotal; }
    public void setUpiTotal(int upiTotal) { this.upiTotal = upiTotal; }
    public int getTotalAmount() { return totalAmount; }
    public void setTotalAmount(int totalAmount) { this.totalAmount = totalAmount; }
    public int getTransactionCount() { return transactionCount; }
    public void setTransactionCount(int transactionCount) { this.transactionCount = transactionCount; }
    public DayClosingStatus getStatus() { return status; }
    public void setStatus(DayClosingStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
