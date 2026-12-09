package com.grandhaven.util;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Unicode, localization and pagination checks on synthetic account exports.
 * Layer: View test. Module: 1. UC: UC01, UC05. BR: BR-03.
 * @author TheGrandHaven Team
 */
public class AccountDataPdfTest {
    @Test void vietnameseReportPreservesAccentsAndFormatsDatesAndMoney() throws Exception {
        byte[] bytes = AccountDataPdf.render(fixture(1), "vi");
        try (PDDocument pdf = PDDocument.load(bytes)) {
            String text = new PDFTextStripper().getText(pdf);
            assertTrue(text.contains("Nguyễn Ánh Minh"));
            assertTrue(text.contains("BẢN SAO DỮ LIỆU TÀI KHOẢN"));
            assertTrue(text.contains("12/12/2026"));
            assertTrue(text.contains("3.180.000 VNĐ"));
            assertFalse(text.contains("password_hash"));
            assertFalse(text.contains("SECRET_NOT_FOR_REPORT"));
            assertTrue(text.contains("Trang 1 /"));
        }
    }
    @Test void longHistoryPaginatesAndIncludesEveryBookingAndPageNumber() throws Exception {
        try (PDDocument pdf = PDDocument.load(AccountDataPdf.render(fixture(15), "en"))) {
            assertTrue(pdf.getNumberOfPages() > 2);
            PDFTextStripper strip = new PDFTextStripper();
            String text = strip.getText(pdf);
            assertTrue(text.contains("ACCOUNT DATA REPORT"));
            assertTrue(text.contains("3,180,000 VNĐ"));
            for (int i = 1; i <= 15; i++) { assertTrue(text.contains("Record " + i + " / 15")); }
            for (int i = 1; i <= pdf.getNumberOfPages(); i++) {
                strip.setStartPage(i); strip.setEndPage(i);
                assertTrue(strip.getText(pdf).contains("Page " + i + " / " + pdf.getNumberOfPages()));
            }
        }
    }
    @Test void paymentTablesRepeatHeadersAndKeepEveryRow() throws Exception {
        JsonObject root = com.google.gson.JsonParser.parseString(fixture(1)).getAsJsonObject();
        JsonArray payments = new JsonArray();
        for (int i = 0; i < 70; i++) {
            JsonObject row = new JsonObject(); row.addProperty("booking_payment_id", i + 1);
            row.addProperty("booking_id", 2001); row.addProperty("payment_option", "Deposit");
            row.addProperty("payment_method", "Credit Card"); row.addProperty("amount", 100000 + i);
            row.addProperty("payment_status", "Completed"); row.addProperty("paid_at", "2026-11-04T10:20:00");
            payments.add(row);
        }
        root.add("bookingPayments", payments);
        try (PDDocument pdf = PDDocument.load(AccountDataPdf.render(root.toString(), "vi"))) {
            String text = new PDFTextStripper().getText(pdf);
            assertTrue(pdf.getNumberOfPages() >= 4);
            for (int i = 0; i < 70; i++) assertTrue(text.contains("100." + String.format("%03d", i) + " VNĐ"));
            assertTrue(text.contains("Cập nhật gần nhất"));
            assertTrue(text.contains("70 bản ghi"));
        }
    }
    /** Example data is synthetic and contains no customer information. */
    public static String fixture(int count) {
        JsonObject root = new JsonObject(), account = new JsonObject();
        root.addProperty("exportedAtUtc", "2026-11-03T11:00:00");
        account.addProperty("account_id", 1001); account.addProperty("full_name", "Nguyễn Ánh Minh");
        account.addProperty("email", "minh.example@example.invalid"); account.addProperty("phone", "0900000000");
        account.addProperty("account_type", "Guest"); account.addProperty("is_verified", true);
        account.addProperty("password_hash", "SECRET_NOT_FOR_REPORT");
        account.addProperty("created_at", "2026-10-01T09:10:00"); root.add("account", account);
        JsonArray bookings = new JsonArray();
        for (int i = 1; i <= count; i++) {
            JsonObject b = new JsonObject(); b.addProperty("booking_id", 2000 + i); b.addProperty("package_id", 3);
            b.addProperty("check_in_date", "2026-12-12"); b.addProperty("check_out_date", "2026-12-15");
            b.addProperty("booking_status", "Confirmed"); b.addProperty("total_cost", 3180000.45);
            b.addProperty("tax_amount", 10); b.addProperty("service_charge_amount", 5); b.addProperty("guest_count", 2);
            bookings.add(b);
        }
        root.add("bookings", bookings);
        for (String section : new String[]{"guestProfile", "bookingPayments", "folios", "payments", "consents"}) {
            root.add(section, new JsonArray());
        }
        return root.toString();
    }
}
