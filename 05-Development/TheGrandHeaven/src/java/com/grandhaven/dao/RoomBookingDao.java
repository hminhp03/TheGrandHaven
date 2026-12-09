/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/RoomBookingDao.java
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
 * FILE       : src/java/com/grandhaven/dao/RoomBookingDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm findByBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.dao;

import com.grandhaven.dto.response.ActiveStay;
import com.grandhaven.model.RoomBooking;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DAO thao tác bảng {@code room_booking}, do Module 2 sở hữu; các module dịch vụ dùng các hợp đồng
 * đọc được mô tả dưới đây.
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Bốn method cuối là HỢP ĐỒNG ĐỌC cho Module 3 và Module 4 (ADR-M2-008). Đổi chữ ký phải tạo ADR
 * mới.
 *
 * <p>Layer: DAO <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú <p>UC: UC07, UC08, UC10 <p>BR:
 * Không có
 *
 * @version 1.0
 * @author Phan Hải Minh
 */
public interface RoomBookingDao {

    /**
     * Ghi suất ở gắn với loại villa và trả room_booking_id. Chưa gán villa vật lý
     * (villa_id = NULL); lễ tân thực hiện việc đó khi check-in qua {@link #markCheckedIn}.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/RoomBookingDao.java
    // HÀM HIỆN TẠI: insert(Connection conn,int bookingId,int villaCategoryId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,int bookingId,int villaCategoryId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int insert(Connection conn, int bookingId, int villaCategoryId) throws SQLException;

    /** Ghi villa vật lý được giao, thời điểm check-in và trạng thái suất ở thành Checked-In. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/RoomBookingDao.java
    // HÀM HIỆN TẠI: markCheckedIn(Connection conn,int roomBookingId,int villaId,String villaNumber,LocalDateTime at)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : markCheckedIn(Connection conn,int roomBookingId,int villaId,String villaNumber,LocalDateTime at)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int markCheckedIn(Connection conn, int roomBookingId, int villaId,
                      String villaNumber, LocalDateTime at) throws SQLException;

    /** Module 5: đọc suất ở trong transaction check-out. */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng findById khai báo tên chức năng, dữ liệu đầu vào và kiểu
    // kết quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở RoomBookingDaoImpl.java và
    // tìm đúng hàm findById để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng
    // chung transaction của Service.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/RoomBookingDao.java
    // HÀM HIỆN TẠI: findById(Connection conn,int roomBookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findById(Connection conn,int roomBookingId) là hợp đồng nhận
    // Connection conn,int roomBookingId và trả RoomBooking. Interface chưa chạy nghiệp vụ/SQL; đối
    // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM : findById
    // CHỌN ĐÚNG THAM SỐ: findById(Connection conn,int roomBookingId)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    RoomBooking findById(Connection conn, int roomBookingId) throws SQLException;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : RoomBookingDao.java / updateStatus()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM    : updateStatus
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    /** Module 5: chuyển Checked-In sang Checked-Out trong transaction check-out. */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatus dùng để ghi trạng thái mới vào bản ghi được xác
    // định bằng mã truyền vào. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
    // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateStatus(Connection conn,int roomBookingId,String status) là
    // hợp đồng nhận Connection conn,int roomBookingId,String status và trả void. Interface chưa
    // chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM : updateStatus
    // CHỌN ĐÚNG THAM SỐ: updateStatus(Connection conn,int roomBookingId,String status)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    void updateStatus(Connection conn, int roomBookingId, String status) throws SQLException;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : RoomBookingDao.java / updateCheckOutActual()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM    : updateCheckOutActual
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    /** Module 5: ghi thời điểm trả phòng cho suất ở đã check-out. */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateCheckOutActual dùng để ghi thời điểm checkout thực tế của
    // phòng đặt. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
    // được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateCheckOutActual(Connection conn,int roomBookingId) là hợp đồng
    // nhận Connection conn,int roomBookingId và trả void. Interface chưa chạy nghiệp vụ/SQL; đối
    // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM : updateCheckOutActual
    // CHỌN ĐÚNG THAM SỐ: updateCheckOutActual(Connection conn,int roomBookingId)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    void updateCheckOutActual(Connection conn, int roomBookingId) throws SQLException;

    /** Tìm suất ở tương ứng với booking_id. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/RoomBookingDao.java
    // HÀM HIỆN TẠI: findByBookingId(int bookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : findByBookingId(int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    RoomBooking findByBookingId(int bookingId) throws SQLException;

    /**
     * Tìm suất ở Checked-In mà tài khoản là người đặt; trả null nếu không có.
     * Đây là hợp đồng đọc dùng chung cho Module 3/4.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/RoomBookingDao.java
    // HÀM HIỆN TẠI: findActiveStayForGuest(int guestProfileId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : findActiveStayForGuest(int guestProfileId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    RoomBooking findActiveStayForGuest(int guestProfileId) throws SQLException;

    /** Tìm suất Checked-In theo tên người đặt, số villa hoặc mã booking. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/RoomBookingDao.java
    // HÀM HIỆN TẠI: searchActiveStays(String keyword)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : searchActiveStays(String keyword)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<RoomBooking> searchActiveStays(String keyword) throws SQLException;

    /** Lấy kỳ Checked-In của khách kèm gói ăn để Module 4 hiển thị. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/RoomBookingDao.java
    // HÀM HIỆN TẠI: findActiveStayDetailForGuest(int guestProfileId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : findActiveStayDetailForGuest(int guestProfileId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    ActiveStay findActiveStayDetailForGuest(int guestProfileId) throws SQLException;

    /**
     * M4 — Lấy mọi suất Checked-In mà tài khoản là người đặt hoặc thành viên (room_booking_member), mới nhận trước.
     * Một tài khoản có thể ở nhiều villa cùng lúc; mỗi villa có booking và gói riêng.
     * Mặc định chỉ trả suất từ {@link #findActiveStayDetailForGuest(int)}; DAO JDBC có thể trả đầy đủ danh sách.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/RoomBookingDao.java
    // HÀM HIỆN TẠI: findActiveStayDetailsForGuest(int guestProfileId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : findActiveStayDetailsForGuest(int guestProfileId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    default List<ActiveStay> findActiveStayDetailsForGuest(int guestProfileId) throws SQLException {
        ActiveStay stay = findActiveStayDetailForGuest(guestProfileId);
        return stay == null ? List.of() : List.of(stay);
    }
}
