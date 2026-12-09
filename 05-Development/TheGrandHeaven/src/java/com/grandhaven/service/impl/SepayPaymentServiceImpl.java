package com.grandhaven.service.impl;

import com.grandhaven.dao.*;
import com.grandhaven.dao.impl.*;
import com.grandhaven.dto.request.SepayTransferRequest;
import com.grandhaven.dto.response.BookingVnpayResult;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.BookingPayment;
import com.grandhaven.service.SepayPaymentService;
import com.grandhaven.util.DbContext;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Xử lý webhook SePay: đối chiếu mã chuyển khoản, số tiền, chủ booking và cập nhật trạng thái trong transaction.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: BR-03, Data BR #14
 *
 * @author TheGrandHaven Team
 */
public class SepayPaymentServiceImpl implements SepayPaymentService {
    private static final Pattern REFERENCE = Pattern.compile("(?<![A-Z0-9])VQR[0-9]+R([0-9]+)X[A-F0-9]{32}(?![A-Z0-9])");
    private final BookingPaymentDao payments = new BookingPaymentDaoImpl();
    private final BookingDao bookings = new BookingDaoImpl();
    private final SepayReceiptDao receipts = new SepayReceiptDaoImpl();
    private final AuditLogDao audit = new AuditLogDaoImpl();

    @Override
    public void receive(SepayTransferRequest transfer) {
        // Xác thực tài khoản nhận, loại giao dịch và số tiền trước khi mở transaction ghi nhận.
        String recipient = System.getenv("VIETQR_ACCOUNT_NUMBER");
        if (recipient == null || recipient.isBlank()) throw new IllegalStateException("Recipient not configured");
        if (!"in".equals(transfer.transferType()) || !recipient.equals(transfer.accountNumber())) return;
        if (transfer.id() <= 0 || transfer.transferAmount() == null || transfer.transferAmount().signum() <= 0)
            throw new IllegalArgumentException("Invalid transfer");
        var matcher = REFERENCE.matcher(transfer.content() == null ? "" : transfer.content().toUpperCase(Locale.ROOT));
        if (!matcher.find()) return; // Bỏ qua giao dịch đến không liên quan tới booking VietQR.
        String matched = matcher.group();
        int accountId = Integer.parseInt(matcher.group(1));
        String reference = matched.substring(0, matched.indexOf('X') + 1)
                + matched.substring(matched.indexOf('X') + 1).toLowerCase(Locale.ROOT);
        if (matcher.find()) throw new IllegalArgumentException("Ambiguous transfer reference");
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Khóa ID biên nhận để webhook gửi lặp cùng giao dịch không ghi nhận hai lần.
                String previous = receipts.lockReceipt(conn, transfer.id());
                if (previous != null) {
                    if (!previous.equals(reference)) throw new IllegalArgumentException("Receipt already used");
                    conn.commit(); return;
                }
                List<BookingPayment> rows = payments.findByTransactionReferenceForUpdate(conn, reference);
                // BR-03: đối chiếu quyền sở hữu bằng dữ liệu SQL, không chỉ tin mã tham chiếu trong nội dung chuyển khoản.
                List<BookingPayment> owned = receipts.findOwned(conn, reference, accountId);
                if (rows.isEmpty() || owned.size() != rows.size()) throw new IllegalArgumentException("Unknown payment");
                BigDecimal expected = rows.stream().map(BookingPayment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                if (expected.compareTo(transfer.transferAmount()) != 0) throw new IllegalArgumentException("Amount mismatch");
                if (rows.stream().allMatch(p -> "Completed".equals(p.getPaymentStatus()))) {
                    recordReceipt(conn, transfer.id(), accountId, reference);
                    conn.commit(); return;
                }
                if (rows.stream().anyMatch(p -> !"Pending".equals(p.getPaymentStatus())
                        || !"Bank Transfer".equals(p.getPaymentMethod()))) throw new IllegalArgumentException("Invalid payment state");
                // Không khôi phục booking đã hủy/hết hạn; chỉ chuyển Pending sang Confirmed theo Data BR #14.
                for (BookingPayment row : rows) {
                    if (bookings.compareAndSetStatus(conn, row.getBookingId(), "Pending", "Confirmed") != 1)
                        throw new IllegalArgumentException("Booking no longer payable");
                }
                if (payments.updatePendingByTransactionReference(conn, reference, "Completed", null) != rows.size())
                    throw new IllegalStateException("Concurrent payment change");
                recordReceipt(conn, transfer.id(), accountId, reference);
                conn.commit();
            } catch (SQLException | RuntimeException ex) { conn.rollback(); throw ex; }
        } catch (SQLException ex) { throw new IllegalStateException("Payment database unavailable", ex); }
    }

    private void recordReceipt(Connection conn, long id, int accountId, String reference) throws SQLException {
        // Lưu dấu vết biên nhận và audit trong cùng transaction với việc cập nhật thanh toán.
        AuditLog log = new AuditLog(); log.setAccountId(accountId); log.setAction("UPDATE");
        log.setEntityAffected("sepay:" + id); log.setDetails(reference);
        log.setTimestamp(LocalDateTime.now()); audit.insert(conn, log);
    }

    @Override
    public BookingVnpayResult status(int accountId, String reference) {
        // Chỉ đọc giao dịch thuộc accountId được xác thực; không tiết lộ trạng thái của booking người khác.
        if (reference == null || reference.length() > 100) throw new IllegalArgumentException("Invalid reference");
        try (Connection conn = DbContext.getConnection()) {
            // BR-03: chỉ chủ booking đang đăng nhập mới được tra trạng thái thanh toán.
            List<BookingPayment> rows = receipts.findOwned(conn, reference, accountId);
            if (rows.isEmpty()) throw new IllegalArgumentException("Unknown payment");
            return new BookingVnpayResult(accountId, rows.stream().map(BookingPayment::getBookingId).distinct().toList(),
                    rows.stream().allMatch(p -> "Completed".equals(p.getPaymentStatus())), "");
        } catch (SQLException ex) { throw new IllegalStateException("Payment database unavailable", ex); }
    }
}
