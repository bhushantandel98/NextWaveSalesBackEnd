package com.smashcourt.pos.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smashcourt.pos.dto.PosDtos.CreateSlotBookingRequest;
import com.smashcourt.pos.entity.PaymentStatus;
import com.smashcourt.pos.entity.SlotBookingEntity;
import com.smashcourt.pos.repository.SlotBookingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class SlotBookingService {
    private final SlotBookingRepository slotBookingRepo;

    public SlotBookingService(SlotBookingRepository slotBookingRepo) {
        this.slotBookingRepo = slotBookingRepo;
    }

    public List<SlotBookingEntity> listForCounter(LocalDate date) {
        if (date != null) {
            return slotBookingRepo.findByBookingDateOrderByCreatedAtDesc(date);
        }
        return slotBookingRepo.findAllByOrderByBookingDateDescCreatedAtDesc();
    }

    public SlotBookingEntity createBooking(CreateSlotBookingRequest req, String employeeName) {
        var booking = new SlotBookingEntity();
        booking.setSlotCode("#SL-" + (1000 + (int) (slotBookingRepo.count() + 1)));
        booking.setBookingDate(req.date());
        booking.setStartTimeLabel(req.startTimeLabel().trim());
        booking.setEndTimeLabel(req.endTimeLabel().trim());
        booking.setCourtNumber(req.courtNumber().trim());
        booking.setCustomerName(req.customerName().trim());
        booking.setBookedBy(employeeName);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        return slotBookingRepo.save(booking);
    }

    public List<SlotBookingEntity> listFiltered(
            String courtNumber,
            PaymentStatus paymentStatus,
            String bookedBy,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        return slotBookingRepo.findAllByOrderByBookingDateDescCreatedAtDesc().stream()
                .filter(b -> courtNumber == null || courtNumber.isBlank() || courtNumber.equalsIgnoreCase("All Courts")
                        || b.getCourtNumber().equalsIgnoreCase(courtNumber.trim()))
                .filter(b -> paymentStatus == null || b.getPaymentStatus() == paymentStatus)
                .filter(b -> bookedBy == null || bookedBy.isBlank() || bookedBy.equalsIgnoreCase("All Employees")
                        || b.getBookedBy().equalsIgnoreCase(bookedBy.trim()))
                .filter(b -> fromDate == null || !b.getBookingDate().isBefore(fromDate))
                .filter(b -> toDate == null || !b.getBookingDate().isAfter(toDate))
                .toList();
    }

    public SlotBookingEntity updatePaymentStatus(UUID id, PaymentStatus status) {
        SlotBookingEntity booking = slotBookingRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Slot booking not found"));
        booking.setPaymentStatus(status);
        return slotBookingRepo.save(booking);
    }

    public byte[] exportCsv(List<SlotBookingEntity> bookings) {
        var sb = new StringBuilder();
        sb.append("Slot Code,Date,Start Time,End Time,Court,Customer Name,Booked By,Payment Status\n");
        for (SlotBookingEntity b : bookings) {
            sb.append(csvEscape(b.getSlotCode())).append(',')
              .append(csvEscape(b.getBookingDate().toString())).append(',')
              .append(csvEscape(b.getStartTimeLabel())).append(',')
              .append(csvEscape(b.getEndTimeLabel())).append(',')
              .append(csvEscape(b.getCourtNumber())).append(',')
              .append(csvEscape(b.getCustomerName())).append(',')
              .append(csvEscape(b.getBookedBy())).append(',')
              .append(csvEscape(b.getPaymentStatus().name())).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportPdf(List<SlotBookingEntity> bookings) {
        try (var out = new ByteArrayOutputStream()) {
            var document = new Document(PageSize.A4.rotate(), 24, 24, 24, 24);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.DARK_GRAY);
            var title = new Paragraph("SmashCourt POS - Slot Bookings Report", titleFont);
            title.setSpacingAfter(12f);
            document.add(title);

            var table = new PdfPTable(new float[]{1.2f, 1.3f, 2.0f, 1.2f, 2.0f, 1.8f, 1.3f});
            table.setWidthPercentage(100);

            String[] headers = {"Slot Code", "Date", "Time Slot", "Court", "Customer", "Booked By", "Status"};
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            for (String h : headers) {
                var cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(30, 64, 175));
                cell.setPadding(6f);
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                table.addCell(cell);
            }

            Font rowFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
            boolean alt = false;
            for (SlotBookingEntity b : bookings) {
                Color bg = alt ? new Color(245, 247, 250) : Color.WHITE;
                addRowCell(table, b.getSlotCode(), rowFont, bg);
                addRowCell(table, b.getBookingDate().toString(), rowFont, bg);
                addRowCell(table, b.getStartTimeLabel() + " - " + b.getEndTimeLabel(), rowFont, bg);
                addRowCell(table, b.getCourtNumber(), rowFont, bg);
                addRowCell(table, b.getCustomerName(), rowFont, bg);
                addRowCell(table, b.getBookedBy(), rowFont, bg);
                addRowCell(table, b.getPaymentStatus().name(), rowFont, bg);
                alt = !alt;
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate PDF", e);
        }
    }

    private void addRowCell(PdfPTable table, String text, Font font, Color bg) {
        var cell = new PdfPCell(new Phrase(text == null ? "" : text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(5f);
        table.addCell(cell);
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }
}
