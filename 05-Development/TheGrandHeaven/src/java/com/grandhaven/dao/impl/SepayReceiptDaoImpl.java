package com.grandhaven.dao.impl;

import com.grandhaven.dao.SepayReceiptDao;
import com.grandhaven.model.BookingPayment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lưu và khóa biên nhận SePay để xử lý callback chuyển khoản lặp một cách an toàn.
 *
 * <p>Layer: DAO
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: BR-03, Data BR #14
 *
 * @author TheGrandHaven Team
 */
public class SepayReceiptDaoImpl implements SepayReceiptDao {
    @Override
    public List<BookingPayment> findOwned(Connection conn, String reference, int accountId) throws SQLException {
        // Ràng buộc chủ booking ngay trong SQL để không trả thông tin giao dịch của tài khoản khác.
        String sql = "SELECT p.booking_id, p.amount, p.payment_status, p.payment_method FROM booking_payment p "
                + "JOIN booking b ON b.booking_id = p.booking_id "
                + "JOIN guest_profile g ON g.guest_profile_id = b.guest_profile_id "
                + "WHERE p.transaction_ref = ? AND g.account_id = ? ORDER BY p.booking_payment_id";
        List<BookingPayment> rows = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference); ps.setInt(2, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingPayment p = new BookingPayment();
                    p.setBookingId(rs.getInt("booking_id")); p.setAmount(rs.getBigDecimal("amount"));
                    p.setPaymentStatus(rs.getString("payment_status")); p.setPaymentMethod(rs.getString("payment_method"));
                    rows.add(p);
                }
            }
        }
        return rows;
    }

    @Override
    public String lockReceipt(Connection conn, long id) throws SQLException {
        // Mở transaction SQL Server trước khi gọi sp_getapplock với @LockOwner='Transaction',
        // kể cả khi audit_log chưa có bản ghi.
        try (PreparedStatement ps = conn.prepareStatement("SELECT TOP (1) log_id FROM audit_log")) {
            try (ResultSet rs = ps.executeQuery()) { rs.next(); }
        }
        // Tuần tự hóa xử lý theo ID sự kiện ngân hàng, kể cả khi webhook gửi kèm mã tham chiếu khác nhau.
        try (PreparedStatement ps = conn.prepareStatement(
                "DECLARE @r int; EXEC @r = sp_getapplock @Resource=?, @LockMode='Exclusive', "
                + "@LockOwner='Transaction', @LockTimeout=10000; SELECT @r")) {
            ps.setString(1, "sepay:" + id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) < 0) throw new SQLException("Cannot lock bank receipt");
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT details FROM audit_log WHERE entity_affected = ? AND action = N'UPDATE'")) {
            ps.setString(1, "sepay:" + id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
        }
    }
}
