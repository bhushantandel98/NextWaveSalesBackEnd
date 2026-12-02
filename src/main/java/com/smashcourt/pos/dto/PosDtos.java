package com.smashcourt.pos.dto;

import com.smashcourt.pos.entity.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class PosDtos {
    private PosDtos() {}

    public record LoginRequest(@NotBlank String identifier, @NotBlank String password) {}
    public record QuickLoginRequest(@NotNull UserRole role) {}

    public record UserDto(
            UUID id,
            String name,
            String employeeCode,
            String email,
            UserRole role
    ) {}

    public record AuthResponse(String token, UserDto user) {}

    public record CartItemInput(@NotNull UUID productId, @Min(1) int quantity) {}

    public record CreateCardRequest(
            @NotBlank String customerName,
            @NotBlank String courtNumber,
            String mobileNumber,
            List<CartItemInput> items
    ) {}

    public record UpdateCardItemsRequest(@NotNull List<CartItemInput> items) {}
    public record SubmitCardRequest(@NotNull PaymentMethod paymentMethod) {}

    public record QuickTransactionRequest(
            @NotEmpty List<CartItemInput> items,
            @NotNull PaymentMethod paymentMethod
    ) {}

    public record StockAddRequest(@Min(1) int quantity, String notes) {}
    public record StockAdjustRequest(int delta, @NotBlank String reason) {}

    public record ProductUpsertRequest(
            @NotBlank String name,
            @NotNull ProductCategory category,
            ProductSaleType saleType,
            @Min(1) int price,
            @Min(0) int stockQty
    ) {}

    public record EmployeeCreateRequest(
            @NotBlank String name,
            @NotBlank String employeeCode,
            @NotBlank String email,
            @NotBlank String password,
            String shiftLabel
    ) {}

    public record ApprovalResolveRequest(boolean approved) {}
    public record DayClosingStatusRequest(@NotNull DayClosingStatus status) {}
    public record DayClosingSubmitRequest(@Min(0) int declaredCash) {}

    public record EmployeeDaySummaryDto(
            String employeeName,
            int totalSubmittedAmount,
            int totalTransactions,
            int cashCollection,
            int upiCollection,
            int customerCardsCount,
            int quickTransactionsCount
    ) {}

    public record CreateSlotBookingRequest(
            @NotNull LocalDate date,
            @NotBlank String startTimeLabel,
            @NotBlank String endTimeLabel,
            @NotBlank String courtNumber,
            @NotBlank String customerName
    ) {}

    public record UpdateSlotPaymentStatusRequest(@NotNull PaymentStatus status) {}

    public record PlayerCreateRequest(
            @NotBlank String name,
            String mobileNumber
    ) {}
}
