package com.grandhaven.dao;

import com.grandhaven.model.BookingPayment;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO thao tác các giao dịch thanh toán gắn với booking trong bảng {@code booking_payment}.
 *
 * <p>Layer: DAO
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public interface BookingPaymentDao {

    /** Ghi một lần thanh toán trong transaction của bên gọi và trả về ID dòng vừa thêm. */
    int insert(Connection conn, BookingPayment payment) throws SQLException;

    /** Lấy các khoản đã thanh toán thành công của booking, theo thời gian cũ nhất trước. */
    List<BookingPayment> findCompletedByBookingId(int bookingId) throws SQLException;

    /** Lấy khoản đã thanh toán bằng connection của transaction hiện tại. */
    List<BookingPayment> findCompletedByBookingId(Connection connection, int bookingId) throws SQLException;

    /** Khóa các dòng thanh toán của một mã giao dịch VNPay để callback xử lý nhất quán. */
    List<BookingPayment> findByTransactionReferenceForUpdate(Connection connection, String reference)
            throws SQLException;

    /** Chỉ cập nhật các dòng Pending của giao dịch VNPay để xử lý callback lặp an toàn. */
    int updatePendingByTransactionReference(Connection connection, String reference, String status,
                                            String failureReason) throws SQLException;
}
