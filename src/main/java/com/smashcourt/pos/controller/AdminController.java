package com.smashcourt.pos.controller;

import com.smashcourt.pos.dto.PosDtos.*;
import com.smashcourt.pos.entity.*;
import com.smashcourt.pos.repository.*;
import com.smashcourt.pos.service.SlotBookingService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final TransactionRepository txnRepo;
    private final ProductRepository productRepo;
    private final AppUserRepository userRepo;
    private final ApprovalRequestRepository approvalRepo;
    private final DayClosingRepository dayClosingRepo;
    private final FacilitySettingsRepository settingsRepo;
    private final PasswordEncoder passwordEncoder;
    private final SlotBookingService slotBookingService;
    private final PlayerRepository playerRepo;

    public AdminController(
            TransactionRepository txnRepo,
            ProductRepository productRepo,
            AppUserRepository userRepo,
            ApprovalRequestRepository approvalRepo,
            DayClosingRepository dayClosingRepo,
            FacilitySettingsRepository settingsRepo,
            PasswordEncoder passwordEncoder,
            SlotBookingService slotBookingService,
            PlayerRepository playerRepo
    ) {
        this.txnRepo = txnRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
        this.approvalRepo = approvalRepo;
        this.dayClosingRepo = dayClosingRepo;
        this.settingsRepo = settingsRepo;
        this.passwordEncoder = passwordEncoder;
        this.slotBookingService = slotBookingService;
        this.playerRepo = playerRepo;
    }

    @GetMapping("/transactions")
    public List<TransactionEntity> transactions() {
        return txnRepo.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/products")
    public List<ProductEntity> products() {
        return productRepo.findAll();
    }

    @PostMapping("/products")
    public ProductEntity createProduct(@Valid @RequestBody ProductUpsertRequest req) {
        return applyProductRequest(new ProductEntity(), req);
    }

    @PutMapping("/products/{id}")
    public ProductEntity updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody ProductUpsertRequest req
    ) {
        ProductEntity p = productRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return applyProductRequest(p, req);
    }

    private ProductEntity applyProductRequest(ProductEntity p, ProductUpsertRequest req) {
        var saleType = req.saleType() != null ? req.saleType() : ProductSaleType.SELL;
        p.setName(req.name().trim());
        p.setCategory(req.category());
        p.setSaleType(saleType);
        p.setPrice(req.price());
        p.setStockQty(req.stockQty());
        p.setAvailable(saleType == ProductSaleType.RENT || req.stockQty() > 0);
        return productRepo.save(p);
    }

    @PatchMapping("/products/{id}/toggle")
    public ProductEntity toggleProduct(@PathVariable UUID id) {
        ProductEntity p = productRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        p.setAvailable(!p.isAvailable());
        return productRepo.save(p);
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable UUID id) {
        if (!productRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        try {
            productRepo.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete product used in existing cards or transactions"
            );
        }
    }

    @PostMapping("/inventory/{productId}/add-stock")
    public ProductEntity addStock(
            @PathVariable UUID productId,
            @Valid @RequestBody StockAddRequest req
    ) {
        ProductEntity p = productRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        p.setStockQty(p.getStockQty() + req.quantity());
        p.setAvailable(true);
        return productRepo.save(p);
    }

    @PostMapping("/inventory/{productId}/adjust")
    public ProductEntity adjustStock(
            @PathVariable UUID productId,
            @Valid @RequestBody StockAdjustRequest req
    ) {
        ProductEntity p = productRepo.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        int next = Math.max(0, p.getStockQty() + req.delta());
        p.setStockQty(next);
        p.setAvailable(next > 0);
        return productRepo.save(p);
    }

    @GetMapping("/employees")
    public List<AppUserEntity> employees() {
        return userRepo.findAll();
    }

    @PostMapping("/employees")
    public AppUserEntity createEmployee(@Valid @RequestBody EmployeeCreateRequest req) {
        var u = new AppUserEntity();
        u.setName(req.name().trim());
        u.setEmployeeCode(req.employeeCode().trim());
        u.setEmail(req.email().trim());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRole(UserRole.EMPLOYEE);
        if (req.shiftLabel() != null && !req.shiftLabel().isBlank()) {
            u.setShiftLabel(req.shiftLabel().trim());
        }
        return userRepo.save(u);
    }

    @PatchMapping("/employees/{id}/toggle")
    public AppUserEntity toggleEmployee(@PathVariable UUID id) {
        AppUserEntity u = userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        u.setActive(!u.isActive());
        return userRepo.save(u);
    }

    @GetMapping("/approvals")
    public List<ApprovalRequestEntity> approvals() {
        return approvalRepo.findAllByOrderByRequestedAtDesc();
    }

    @PostMapping("/approvals/{id}/resolve")
    public ApprovalRequestEntity resolveApproval(
            @PathVariable UUID id,
            @Valid @RequestBody ApprovalResolveRequest req
    ) {
        ApprovalRequestEntity a = approvalRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Approval not found"));
        a.setStatus(req.approved() ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        return approvalRepo.save(a);
    }

    @GetMapping("/day-closings")
    public List<DayClosingEntity> dayClosings() {
        return dayClosingRepo.findAllByOrderByCreatedAtDesc();
    }

    @PatchMapping("/day-closings/{id}/status")
    public DayClosingEntity updateDayClosingStatus(
            @PathVariable UUID id,
            @Valid @RequestBody DayClosingStatusRequest req
    ) {
        DayClosingEntity dc = dayClosingRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Day closing not found"));
        dc.setStatus(req.status());
        return dayClosingRepo.save(dc);
    }

    @GetMapping("/settings")
    public FacilitySettingsEntity getSettings() {
        return settingsRepo.findById(1L).orElseGet(() -> settingsRepo.save(new FacilitySettingsEntity()));
    }

    @PutMapping("/settings")
    public FacilitySettingsEntity updateSettings(@RequestBody FacilitySettingsEntity updated) {
        FacilitySettingsEntity s = getSettings();
        s.setFacilityName(updated.getFacilityName());
        s.setCourtCount(updated.getCourtCount());
        s.setUpiId(updated.getUpiId());
        s.setLowStockThreshold(updated.getLowStockThreshold());
        s.setAllowQuickEntry(updated.isAllowQuickEntry());
        return settingsRepo.save(s);
    }

    @GetMapping("/slot-bookings")
    public List<SlotBookingEntity> slotBookings(
            @RequestParam(required = false) String courtNumber,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) String bookedBy,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate
    ) {
        return slotBookingService.listFiltered(courtNumber, paymentStatus, bookedBy, fromDate, toDate);
    }

    @PatchMapping("/slot-bookings/{id}/payment-status")
    public SlotBookingEntity updateSlotPaymentStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSlotPaymentStatusRequest req
    ) {
        return slotBookingService.updatePaymentStatus(id, req.status());
    }

    @GetMapping(value = "/slot-bookings/export/csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportSlotBookingsCsv(
            @RequestParam(required = false) String courtNumber,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) String bookedBy,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate
    ) {
        List<SlotBookingEntity> bookings = slotBookingService.listFiltered(
                courtNumber, paymentStatus, bookedBy, fromDate, toDate);
        byte[] csv = slotBookingService.exportCsv(bookings);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"slot-bookings.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @GetMapping(value = "/slot-bookings/export/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> exportSlotBookingsPdf(
            @RequestParam(required = false) String courtNumber,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) String bookedBy,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate
    ) {
        List<SlotBookingEntity> bookings = slotBookingService.listFiltered(
                courtNumber, paymentStatus, bookedBy, fromDate, toDate);
        byte[] pdf = slotBookingService.exportPdf(bookings);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"slot-bookings.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/players")
    public List<PlayerEntity> players() {
        return playerRepo.findAllByOrderByNameAsc();
    }

    @PostMapping("/players")
    public PlayerEntity createPlayer(@Valid @RequestBody PlayerCreateRequest req) {
        String trimmedName = req.name().trim();
        if (playerRepo.existsByNameIgnoreCase(trimmedName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Player already exists");
        }
        var player = new PlayerEntity();
        player.setName(trimmedName);
        if (req.mobileNumber() != null && !req.mobileNumber().isBlank()) {
            player.setMobileNumber(req.mobileNumber().trim());
        }
        return playerRepo.save(player);
    }

    @PatchMapping("/players/{id}/toggle")
    public PlayerEntity togglePlayer(@PathVariable UUID id) {
        PlayerEntity player = playerRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found"));
        player.setActive(!player.isActive());
        return playerRepo.save(player);
    }

    @DeleteMapping("/players/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlayer(@PathVariable UUID id) {
        if (!playerRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found");
        }
        playerRepo.deleteById(id);
    }
}
