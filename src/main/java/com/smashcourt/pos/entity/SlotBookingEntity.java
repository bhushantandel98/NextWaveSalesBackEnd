package com.smashcourt.pos.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "slot_bookings")
public class SlotBookingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String slotCode;

    @Column(nullable = false)
    private LocalDate bookingDate;

    @Column(nullable = false)
    private String startTimeLabel;

    @Column(nullable = false)
    private String endTimeLabel;

    @Column(nullable = false)
    private String courtNumber;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String bookedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public String getSlotCode() { return slotCode; }
    public void setSlotCode(String slotCode) { this.slotCode = slotCode; }
    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
    public String getStartTimeLabel() { return startTimeLabel; }
    public void setStartTimeLabel(String startTimeLabel) { this.startTimeLabel = startTimeLabel; }
    public String getEndTimeLabel() { return endTimeLabel; }
    public void setEndTimeLabel(String endTimeLabel) { this.endTimeLabel = endTimeLabel; }
    public String getCourtNumber() { return courtNumber; }
    public void setCourtNumber(String courtNumber) { this.courtNumber = courtNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getBookedBy() { return bookedBy; }
    public void setBookedBy(String bookedBy) { this.bookedBy = bookedBy; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public Instant getCreatedAt() { return createdAt; }
}
