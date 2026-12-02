package com.smashcourt.pos.controller;

import com.smashcourt.pos.dto.PosDtos.*;
import com.smashcourt.pos.entity.*;
import com.smashcourt.pos.repository.*;
import com.smashcourt.pos.security.JwtService;
import com.smashcourt.pos.service.SlotBookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/counter")
public class CounterController {
    private final ProductRepository productRepo;
    private final CustomerCardRepository cardRepo;
    private final TransactionRepository txnRepo;
    private final DayClosingRepository dayClosingRepo;
    private final SlotBookingService slotBookingService;
    private final PlayerRepository playerRepo;

    public CounterController(
            ProductRepository productRepo,
            CustomerCardRepository cardRepo,
            TransactionRepository txnRepo,
            DayClosingRepository dayClosingRepo,
            SlotBookingService slotBookingService,
            PlayerRepository playerRepo
    ) {
        this.productRepo = productRepo;
        this.cardRepo = cardRepo;
        this.txnRepo = txnRepo;
        this.dayClosingRepo = dayClosingRepo;
        this.slotBookingService = slotBookingService;
        this.playerRepo = playerRepo;
    }

    @GetMapping("/products")
    public List<ProductEntity> products() {
        return productRepo.findAll();
    }

    @GetMapping("/players")
    public List<PlayerEntity> players() {
        return playerRepo.findByActiveTrueOrderByNameAsc();
    }

    @GetMapping("/slot-bookings")
    public List<SlotBookingEntity> slotBookings(@RequestParam(required = false) LocalDate date) {
        return slotBookingService.listForCounter(date);
    }

    @PostMapping("/slot-bookings")
    public SlotBookingEntity bookSlot(
            @Valid @RequestBody CreateSlotBookingRequest req,
            @AuthenticationPrincipal JwtService.JwtClaims user
    ) {
        return slotBookingService.createBooking(req, user.name());
    }

    @GetMapping("/cards")
    public List<CustomerCardEntity> savedCards() {
        return cardRepo.findByStatusOrderByUpdatedAtDesc(CardStatus.SAVED);
    }

    @PostMapping("/cards")
    @Transactional
    public CustomerCardEntity createCard(
            @Valid @RequestBody CreateCardRequest req,
            @AuthenticationPrincipal JwtService.JwtClaims user
    ) {
        var card = new CustomerCardEntity();
        card.setCardCode("#FC-" + (1000 + (int) (cardRepo.count() + 1)));
        card.setCustomerName(req.customerName().trim());
        card.setCourtNumber(req.courtNumber().trim());
        card.setMobileNumber(req.mobileNumber());
        card.setCreatedBy(user.name());
        card.setStatus(CardStatus.SAVED);

        if (req.items() != null) {
            for (var input : req.items()) {
                ProductEntity product = findProduct(input.productId());
                var item = new CustomerCardItemEntity();
                item.setCard(card);
                item.setProduct(product);
                item.setQuantity(input.quantity());
                card.getItems().add(item);
            }
        }
        return cardRepo.save(card);
    }

    @PutMapping("/cards/{id}/items")
    @Transactional
    public CustomerCardEntity updateCardItems(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCardItemsRequest req
    ) {
        CustomerCardEntity card = cardRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found"));
        if (card.getStatus() != CardStatus.SAVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Submitted card cannot be edited");
        }
        card.getItems().clear();
        for (var input : req.items()) {
            ProductEntity product = findProduct(input.productId());
            var item = new CustomerCardItemEntity();
            item.setCard(card);
            item.setProduct(product);
            item.setQuantity(input.quantity());
            card.getItems().add(item);
        }
        card.setUpdatedAt(Instant.now());
        return cardRepo.save(card);
    }

    @PostMapping("/cards/{id}/submit")
    @Transactional
    public TransactionEntity submitCard(
            @PathVariable UUID id,
            @Valid @RequestBody SubmitCardRequest req,
            @AuthenticationPrincipal JwtService.JwtClaims user
    ) {
        CustomerCardEntity card = cardRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found"));
        if (card.getStatus() != CardStatus.SAVED || card.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Card cannot be submitted");
        }

        var txn = new TransactionEntity();
        txn.setTxnCode("#TXN-" + (1000 + (int) (txnRepo.count() + 1)));
        txn.setCardCode(card.getCardCode());
        txn.setCustomerName(card.getCustomerName());
        txn.setMobileNumber(card.getMobileNumber());
        txn.setCourtNumber(card.getCourtNumber());
        txn.setType(TransactionType.CUSTOMER_CARD);
        txn.setPaymentMethod(req.paymentMethod());
        txn.setPaymentStatus(PaymentStatus.PAID);
        txn.setSubmittedBy(user.name());
        txn.setEmployeeCode(user.employeeCode());

        int total = 0;
        for (CustomerCardItemEntity ci : card.getItems()) {
            ProductEntity product = ci.getProduct();
            decrementStockIfTracked(product, ci.getQuantity());
            var ti = new TransactionItemEntity();
            ti.setTransaction(txn);
            ti.setProduct(product);
            ti.setUnitPrice(product.getPrice());
            ti.setQuantity(ci.getQuantity());
            txn.getItems().add(ti);
            total += product.getPrice() * ci.getQuantity();
        }
        txn.setTotalAmount(total);

        card.setStatus(CardStatus.SUBMITTED);
        card.setUpdatedAt(Instant.now());
        cardRepo.save(card);

        return txnRepo.save(txn);
    }

    @PostMapping("/quick-transactions")
    @Transactional
    public TransactionEntity submitQuickTransaction(
            @Valid @RequestBody QuickTransactionRequest req,
            @AuthenticationPrincipal JwtService.JwtClaims user
    ) {
        var txn = new TransactionEntity();
        txn.setTxnCode("#QT-" + (2000 + (int) (txnRepo.count() + 1)));
        txn.setCustomerName("Walk-in Customer");
        txn.setType(TransactionType.QUICK_SALE);
        txn.setPaymentMethod(req.paymentMethod());
        txn.setPaymentStatus(PaymentStatus.PAID);
        txn.setSubmittedBy(user.name());
        txn.setEmployeeCode(user.employeeCode());

        int total = 0;
        for (var input : req.items()) {
            ProductEntity product = findProduct(input.productId());
            decrementStockIfTracked(product, input.quantity());
            var ti = new TransactionItemEntity();
            ti.setTransaction(txn);
            ti.setProduct(product);
            ti.setUnitPrice(product.getPrice());
            ti.setQuantity(input.quantity());
            txn.getItems().add(ti);
            total += product.getPrice() * input.quantity();
        }
        txn.setTotalAmount(total);
        return txnRepo.save(txn);
    }

    @GetMapping("/transactions")
    public List<TransactionEntity> submittedTransactions() {
        return txnRepo.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/day-summary")
    public EmployeeDaySummaryDto daySummary(@AuthenticationPrincipal JwtService.JwtClaims user) {
        List<TransactionEntity> mine = txnRepo.findBySubmittedByOrderByCreatedAtDesc(user.name());
        int cash = mine.stream()
                .filter(t -> t.getPaymentMethod() == PaymentMethod.CASH)
                .mapToInt(TransactionEntity::getTotalAmount).sum();
        int upi = mine.stream()
                .filter(t -> t.getPaymentMethod() == PaymentMethod.UPI)
                .mapToInt(TransactionEntity::getTotalAmount).sum();
        int cards = (int) mine.stream().filter(t -> t.getType() == TransactionType.CUSTOMER_CARD).count();
        int quick = (int) mine.stream().filter(t -> t.getType() == TransactionType.QUICK_SALE).count();

        return new EmployeeDaySummaryDto(
                user.name(),
                cash + upi,
                mine.size(),
                cash,
                upi,
                cards,
                quick
        );
    }

    @PostMapping("/day-summary/close")
    public DayClosingEntity closeDay(
            @Valid @RequestBody DayClosingSubmitRequest req,
            @AuthenticationPrincipal JwtService.JwtClaims user
    ) {
        EmployeeDaySummaryDto summary = daySummary(user);
        var dc = new DayClosingEntity();
        dc.setEmployeeName(user.name());
        dc.setEmployeeCode(user.employeeCode());
        dc.setDateLabel(LocalDate.now().toString());
        dc.setExpectedCash(summary.cashCollection());
        dc.setDeclaredCash(req.declaredCash());
        dc.setUpiTotal(summary.upiCollection());
        dc.setTotalAmount(summary.totalSubmittedAmount());
        dc.setTransactionCount(summary.totalTransactions());
        dc.setStatus(req.declaredCash() == summary.cashCollection()
                ? DayClosingStatus.PENDING
                : DayClosingStatus.FLAGGED);
        return dayClosingRepo.save(dc);
    }

    private ProductEntity findProduct(UUID id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    private void decrementStockIfTracked(ProductEntity product, int qty) {
        if (product.getCategory() == ProductCategory.PARKING
                || product.getSaleType() == ProductSaleType.RENT) {
            return;
        }
        int next = Math.max(0, product.getStockQty() - qty);
        product.setStockQty(next);
        if (next == 0) {
            product.setAvailable(false);
        }
        productRepo.save(product);
    }
}
