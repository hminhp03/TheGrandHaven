package com.grandhaven.dao.impl;

import com.grandhaven.constant.PaymentStatus;
import com.grandhaven.dao.BookingPaymentDao;
import com.grandhaven.model.BookingPayment;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Triển khai đọc/ghi các khoản thanh toán gắn với booking trong bảng {@code booking_payment}.
 *
 * <p>Layer: DAO
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public class BookingPaymentDaoImpl implements BookingPaymentDao {

    @Override
    public int insert(Connection conn, BookingPayment payment) throws SQLException {
        // Ghi khoản thanh toán trong connection của transaction tạo booking và trả khóa sinh tự động.
        // booking_id là FK về booking; một booking có thể có nhiều attempt (Pending/Failed/Completed).
        String sql = "INSERT INTO booking_payment (booking_id, payment_option, payment_method, amount, "
                + "payment_status, transaction_ref, failure_reason, paid_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getBookingId());
            ps.setString(2, payment.getPaymentOption());
            ps.setString(3, payment.getPaymentMethod());
            ps.setBigDecimal(4, payment.getAmount());
            ps.setString(5, payment.getPaymentStatus());
            ps.setString(6, payment.getTransactionRef());
            ps.setString(7, payment.getFailureReason());
            ps.setTimestamp(8, payment.getPaidAt() == null ? null : Timestamp.valueOf(payment.getPaidAt()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    @Override
    public List<BookingPayment> findCompletedByBookingId(int bookingId) throws SQLException {
        try (Connection conn = DbContext.getConnection()) {
            return findCompletedByBookingId(conn, bookingId);
        }
    }

    @Override
    public List<BookingPayment> findCompletedByBookingId(Connection conn, int bookingId) throws SQLException {
        // Chỉ lấy các khoản đã hoàn tất để tính tiền cọc và số dư còn lại.
        // Lọc theo cả booking_id lẫn payment_status để attempt lỗi/chưa xử lý không được tính thành tiền đã trả.
        String sql = "SELECT booking_payment_id, booking_id, payment_option, payment_method, amount, "
                + "payment_status, transaction_ref, failure_reason, paid_at, created_at "
                + "FROM booking_payment WHERE booking_id = ? AND payment_status = ? "
                + "ORDER BY booking_payment_id";
        List<BookingPayment> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            ps.setString(2, PaymentStatus.COMPLETED.toDbValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingPayment p = new BookingPayment();
                    p.setBookingPaymentId(rs.getInt("booking_payment_id"));
                    p.setBookingId(rs.getInt("booking_id"));
                    p.setPaymentOption(rs.getString("payment_option"));
                    p.setPaymentMethod(rs.getString("payment_method"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    p.setPaymentStatus(rs.getString("payment_status"));
                    p.setTransactionRef(rs.getString("transaction_ref"));
                    p.setFailureReason(rs.getString("failure_reason"));
                    Timestamp paidAt = rs.getTimestamp("paid_at");
                    p.setPaidAt(paidAt == null ? null : paidAt.toLocalDateTime());
                    p.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    result.add(p);
                }
            }
        }
        return result;
    }

    @Override
    public List<BookingPayment> findByTransactionReferenceForUpdate(Connection conn, String reference)
            throws SQLException {
        // Khóa các dòng theo mã giao dịch để callback không đồng thời cập nhật cùng khoản thanh toán.
        String sql = "SELECT booking_payment_id, booking_id, payment_option, payment_method, amount, "
                + "payment_status, transaction_ref, failure_reason, paid_at, created_at "
                + "FROM booking_payment WITH (UPDLOCK, HOLDLOCK) WHERE transaction_ref = ? "
                + "ORDER BY booking_payment_id";
        List<BookingPayment> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    @Override
    public int updatePendingByTransactionReference(Connection conn, String reference, String status,
                                                    String failureReason) throws SQLException {
        // Chỉ chuyển các dòng Pending; paid_at chỉ được đặt khi trạng thái mới là Completed.
        // WHERE theo reference cập nhật toàn bộ các booking thuộc một giao dịch nhóm nhưng không sửa attempt đã chốt.
        String sql = "UPDATE booking_payment SET payment_status = ?, failure_reason = ?, "
                + "paid_at = CASE WHEN ? = N'Completed' THEN SYSDATETIME() ELSE NULL END "
                + "WHERE transaction_ref = ? AND payment_status = N'Pending'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, failureReason);
            ps.setString(3, status);
            ps.setString(4, reference);
            return ps.executeUpdate();
        }
    }

    private static BookingPayment map(ResultSet rs) throws SQLException {
        // Ánh xạ một dòng SQL sang entity thanh toán, đổi timestamp sang LocalDateTime.
        BookingPayment p = new BookingPayment();
        p.setBookingPaymentId(rs.getInt("booking_payment_id"));
        p.setBookingId(rs.getInt("booking_id"));
        p.setPaymentOption(rs.getString("payment_option"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setPaymentStatus(rs.getString("payment_status"));
        p.setTransactionRef(rs.getString("transaction_ref"));
        p.setFailureReason(rs.getString("failure_reason"));
        Timestamp paidAt = rs.getTimestamp("paid_at");
        p.setPaidAt(paidAt == null ? null : paidAt.toLocalDateTime());
        Timestamp createdAt = rs.getTimestamp("created_at");
        p.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        return p;
    }
}
