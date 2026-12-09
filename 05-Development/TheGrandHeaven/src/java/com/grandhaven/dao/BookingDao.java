/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/BookingDao.java
 * VAI TRÒ: DAO interface: hợp đồng; mở Impl cùng hàm để thấy SQL.
 *
 * [M5 3 - GIẢI THÍCH CODE]
 *
 * CÁCH NÓI: dữ liệu vào -> kiểm/xử lý -> dữ liệu ra/ghi DB -> kết quả màn hình. Ctrl+F ĐIỂM TRÌNH
 * BÀY VIEW để đọc khối bổ sung gần hàm, rồi chỉ câu lệnh thật. M5 3 cũ vẫn giải thích từng dòng.
 *
 * [M5 4 - FILE VÀ HÀM MỞ TIẾP]
 *
 * CÁCH ĐI: theo nút đang demo và đúng nhánh; sau DAO/Model quay lại hàm gọi. setAttribute/forward
 * dẫn sang JSP; redirect tạo GET mới và đọc dữ liệu lại.
 *
 * --------------------------------------------------------------------------
 */
/*
 * [M5 - HƯỚNG DẪN TÌM CODE KHI BẢO VỆ]
 * FILE       : src/java/com/grandhaven/dao/BookingDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm insert; findById; findConfirmation.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.dao;

import com.grandhaven.dto.response.ArrivalRowResponse;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.model.Booking;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * DAO Interface cho bảng booking.
 *
 * <p>Layer: DAO
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07, UC08, UC10
 * <p>BR: Data BR #8, #14
 *
 * @author Phan Hải Minh
 */
public interface BookingDao {

    /** UC07: ghi booking trong transaction do Service mở và quản lý. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: insert(Connection conn,Booking booking)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int insert(Connection conn, Booking booking) throws SQLException;

    /** Module 5: đọc booking trong transaction xử lý folio/check-out. */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng findById khai báo tên chức năng, dữ liệu đầu vào và kiểu
    // kết quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở BookingDaoImpl.java và tìm
    // đúng hàm findById để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
    // transaction của Service.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findById(Connection conn,int bookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findById(Connection conn,int bookingId) là hợp đồng nhận Connection
    // conn,int bookingId và trả Booking. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được
    // khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM : findById
    // CHỌN ĐÚNG THAM SỐ: findById(Connection conn,int bookingId)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    Booking findById(Connection conn, int bookingId) throws SQLException;

    /** UC07 bước xác nhận: chỉ chủ booking (qua account_id) mới xem được; null nếu không có. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findConfirmation(int accountId,int bookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findConfirmation(int accountId,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    BookingConfirmationResponse findConfirmation(int accountId, int bookingId) throws SQLException;

    /**
     * UC07: hủy booking Pending quá {@code minutes} chưa được thanh toán để trả lại suất villa.
     * @return số booking đã chuyển sang trạng thái hủy
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: cancelExpiredPending(int minutes)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : cancelExpiredPending(int minutes)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int cancelExpiredPending(int minutes) throws SQLException;

    /**
     * UC08: lấy booking đến vào {@code date} ở trạng thái Confirmed/Checked-In và Pending còn trong thời hạn giữ chỗ,
     * để lễ tân biết trường hợp còn chờ tiền cọc (EF08-2).
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findArrivals(LocalDate date,int pendingHoldMinutes)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findArrivals(LocalDate date,int pendingHoldMinutes)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<ArrivalRowResponse> findArrivals(LocalDate date, int pendingHoldMinutes) throws SQLException;

    /**
     * Lịch lễ tân: lấy booking có kỳ ở giao với [from, to], bao gồm Confirmed, Checked-In, Checked-Out
     * và Pending chưa hết thời hạn giữ suất.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findStays(LocalDate from,LocalDate to,int pendingHoldMinutes)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findStays(LocalDate from,LocalDate to,int pendingHoldMinutes)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<ArrivalRowResponse> findStays(LocalDate from, LocalDate to, int pendingHoldMinutes) throws SQLException;

    /**
     * UC08 no-show: lấy các booking Confirmed có ngày đến trước {@code today} nhưng chưa check-in,
     * sắp xếp ngày đến cũ nhất trước; suất vẫn được giữ đến khi lễ tân xử lý.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findOverdueArrivals(LocalDate today)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findOverdueArrivals(LocalDate today)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<ArrivalRowResponse> findOverdueArrivals(LocalDate today) throws SQLException;

    /** Dashboard: đếm booking còn chờ thanh toán và vẫn đang giữ suất villa. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: countPendingHeld(int pendingHoldMinutes)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : countPendingHeld(int pendingHoldMinutes)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int countPendingHeld(int pendingHoldMinutes) throws SQLException;

    /** UC08/dashboard: lấy khách đang ở villa có ngày trả phòng bằng {@code date}. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findDepartures(LocalDate date)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findDepartures(LocalDate date)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<ArrivalRowResponse> findDepartures(LocalDate date) throws SQLException;

    /**
     * Sổ booking lễ tân: lấy mọi trạng thái có kỳ lưu trú giao với [from, to];
     * mỗi mốc có thể null để bỏ giới hạn, kết quả mới nhất trước.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findAllBookings(LocalDate from,LocalDate to)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findAllBookings(LocalDate from,LocalDate to)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<ArrivalRowResponse> findAllBookings(LocalDate from, LocalDate to) throws SQLException;

    /** Chi tiết sổ lễ tân: lấy các booking khác do cùng người đặt tạo, sắp xếp mới nhất trước. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findOtherBookingsOfBooker(int bookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findOtherBookingsOfBooker(int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<ArrivalRowResponse> findOtherBookingsOfBooker(int bookingId) throws SQLException;

    /** UC08: một booking (đầu trang chi tiết); null nếu không có. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findArrival(int bookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findArrival(int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    ArrivalRowResponse findArrival(int bookingId) throws SQLException;

    /** UC08: cập nhật trạng thái có điều kiện; trả 0 nếu trạng thái hiện tại khác {@code fromStatus}. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: compareAndSetStatus(Connection conn,int bookingId,String fromStatus,String toStatus)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : compareAndSetStatus(Connection conn,int bookingId,String fromStatus,String toStatus)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int compareAndSetStatus(Connection conn, int bookingId, String fromStatus, String toStatus)
            throws SQLException;

    /** UC10: mọi booking của chính guest, kể cả đang chờ thanh toán và đã huỷ. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findMyBookings(int guestProfileId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findMyBookings(int guestProfileId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<MyBookingCardDto> findMyBookings(int guestProfileId) throws SQLException;

    /** UC10: một booking của chính guest (mọi trạng thái); null nếu không có hoặc không thuộc guest. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: findMyBooking(int guestProfileId,int bookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findMyBooking(int guestProfileId,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    MyBookingCardDto findMyBooking(int guestProfileId, int bookingId) throws SQLException;

    /** Tạo mã booking hiển thị từ booking_id vì schema không lưu riêng cột booking_code. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/BookingDao.java
    // HÀM HIỆN TẠI: codeFor(int bookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : codeFor(int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    static String codeFor(int bookingId) {
        return String.format("GH-%06d", bookingId);
    }
}
