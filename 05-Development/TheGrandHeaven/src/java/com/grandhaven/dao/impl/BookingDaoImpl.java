/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
 * VAI TRÒ: DAOImpl: JDBC/SQL trả ResultSet -> Model/DTO hoặc kết quả ghi về Service.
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
 * FILE       : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm insert; findById; findConfirmation.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.dao.impl;

import com.grandhaven.dao.BookingDao;
import com.grandhaven.dto.response.ArrivalRowResponse;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.model.Booking;
import com.grandhaven.util.DbContext;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * BookingDaoImpl — triển khai BookingDao cho bảng [booking].
 *
 * <p>Layer: DAO · Module: 2 · UC: UC07, UC08, UC10
 * <p>BR: Data BR #8, #14
 *
 * @version 1.0
 * @author Phan Hải Minh
 */
public class BookingDaoImpl implements BookingDao {

    // --------------------------------------------------------------------------
    // ===== UC07 =====
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: insert(Connection conn,Booking b)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : hasColumn(Connection conn,String column)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public int insert(Connection conn, Booking b) throws SQLException {
        // Q-INS-BOOKING: cột mở rộng (guest_count, special_request, guest_details) chỉ ghi khi đã migrate
        boolean withGuestCount = hasColumn(conn, "guest_count");
        boolean withRequest = hasColumn(conn, "special_request");
        boolean withDetails = hasColumn(conn, "guest_details");
        boolean withCharges = hasColumn(conn, "tax_amount") && hasColumn(conn, "service_charge_amount");
        String sql = "INSERT INTO booking (guest_profile_id, package_id, check_in_date, check_out_date, "
                + "booking_status, total_cost"
                + (withCharges ? ", tax_amount, service_charge_amount" : "")
                + (withGuestCount ? ", guest_count" : "")
                + (withRequest ? ", special_request" : "")
                + (withDetails ? ", guest_details" : "")
                + ") VALUES (?,?,?,?,?,?" + (withCharges ? ",?,?" : "")
                + (withGuestCount ? ",?" : "") + (withRequest ? ",?" : "") + (withDetails ? ",?" : "") + ")";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i = 1;
            ps.setInt(i++, b.getGuestProfileId());
            // package_id NULL biểu thị giá Bed and Breakfast cơ bản, không gắn gói nghỉ dưỡng.
            if (b.getPackageId() > 0) {
                ps.setInt(i++, b.getPackageId());
            } else {
                ps.setNull(i++, Types.INTEGER);
            }
            ps.setDate(i++, Date.valueOf(b.getCheckInDate()));
            ps.setDate(i++, Date.valueOf(b.getCheckOutDate()));
            ps.setString(i++, b.getBookingStatus());
            ps.setBigDecimal(i++, b.getTotalCost());
            if (withCharges) {
                ps.setBigDecimal(i++, b.getTaxAmount());
                ps.setBigDecimal(i++, b.getServiceChargeAmount());
            }
            if (withGuestCount) {
                ps.setInt(i++, b.getGuestCount());
            }
            if (withRequest) {
                ps.setString(i++, b.getSpecialRequest());
            }
            if (withDetails) {
                ps.setString(i++, b.getGuestDetails());
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Đọc booking theo khóa chính để lấy thông tin phục vụ luồng đang gọi.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param bookingId mã lượt đặt tổng
     * @return kết quả dữ liệu theo kiểu Booking của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    // dịch kiểm tra đúng chữ ký.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findById(Connection conn,int bookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Booking.java
    // TÌM HÀM   : setBookingId(int bookingId)
    // TÌM HÀM   : setGuestProfileId(int guestProfileId)
    // TÌM HÀM   : setPackageId(int packageId)
    // TÌM HÀM   : setCheckInDate(LocalDate checkInDate)
    // TÌM HÀM   : setCheckOutDate(LocalDate checkOutDate)
    // TÌM HÀM   : setBookingStatus(String bookingStatus)
    // TÌM HÀM   : setTotalCost(BigDecimal totalCost)
    // TÌM HÀM   : setTaxAmount(BigDecimal taxAmount)
    // TÌM HÀM   : setServiceChargeAmount(BigDecimal serviceChargeAmount)
    // TÌM HÀM   : setCreatedAt(LocalDateTime createdAt)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm findById dùng để đọc booking theo khóa chính để lấy thông tin
    //   phục vụ luồng đang gọi. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; bookingId là
    //   mã lượt đặt tổng. Chữ ký khai báo kết quả kiểu Booking.
    public Booking findById(Connection conn, int bookingId) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findById(Connection conn,int bookingId)
      // ĐẦU VÀO: Connection conn,int bookingId.
      // DATABASE: booking. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC đọc
      // cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới;
      // kết quả quay lại Service, không tự gửi sang JSP.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      // KẾT QUẢ TRONG RAM: Booking. Getter/setter nối cột SQL với trường Java; chưa phải frontend.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
      // TÌM HÀM : getFolios
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT booking_id, guest_profile_id, package_id,
      // check_in_date, check_out_date,'; các cột/alias: booking_id là mã lượt đặt tổng;
      // guest_profile_id là mã hồ sơ khách; package_id là mã gói nghỉ dưỡng; check_in_date là
      // ngày nhận phòng dự kiến; check_out_date là ngày trả phòng dự kiến.
      //
      // --------------------------------------------------------------------------
        String sql = "SELECT booking_id, guest_profile_id, package_id, check_in_date, check_out_date, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'booking_status, total_cost, tax_amount,
                //   service_charge_amount, created_at'; các cột/alias: booking_status là trạng thái
                //   lượt đặt tổng; total_cost là tổng giá trị lượt đặt; tax_amount là tiền thuế;
                //   service_charge_amount là phí phục vụ; created_at là thời điểm tạo lượt đặt.
                + "booking_status, total_cost, tax_amount, service_charge_amount, created_at "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'FROM booking WHERE booking_id = ?'; các
                //   cột/alias: booking_id là mã lượt đặt tổng.
                + "FROM booking WHERE booking_id = ?";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng (bookingId) vào tham số ? thứ 1 bằng
            //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, bookingId);
            // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng
            //   dữ liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện rs.next().  Nếu sai, bỏ
                //   qua nhánh này và tiếp tục theo code bên dưới.
                if (!rs.next()) {
                    // [M5 3 - GIẢI THÍCH CODE] Trả null, tức chưa có giá trị/không tìm thấy dữ liệu
                    //   cho hàm gọi. Giá trị này báo không tìm thấy dữ liệu.
                    return null;
                // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
                }
                // [M5 3 - GIẢI THÍCH CODE] Tạo Booking mới và giữ trong biến booking. Đối tượng ban
                //   đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
                Booking booking = new Booking();
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "booking_id" của dòng SQL hiện tại (mã lượt đặt
                //   tổng) đọc bằng getInt vào mã lượt đặt tổng của đối tượng booking qua
                //   setBookingId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự
                //   lưu SQL hay chuyển trang.
                booking.setBookingId(rs.getInt("booking_id"));
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "guest_profile_id" của dòng SQL hiện tại (mã hồ
                //   sơ khách) đọc bằng getInt vào mã hồ sơ khách của đối tượng booking qua
                //   setGuestProfileId. Giá trị này được các bước sau đọc lại qua getter; setter
                //   chưa tự lưu SQL hay chuyển trang.
                booking.setGuestProfileId(rs.getInt("guest_profile_id"));
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "package_id" của dòng SQL hiện tại (mã gói nghỉ
                //   dưỡng) đọc bằng getInt vào mã gói nghỉ dưỡng của đối tượng booking qua
                //   setPackageId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự
                //   lưu SQL hay chuyển trang.
                booking.setPackageId(rs.getInt("package_id"));
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "check_in_date").toLocalDate( của dòng SQL hiện
                //   tại đọc bằng getDate vào ngày nhận phòng dự kiến của đối tượng booking qua
                //   setCheckInDate. Giá trị này được các bước sau đọc lại qua getter; setter chưa
                //   tự lưu SQL hay chuyển trang.
                booking.setCheckInDate(rs.getDate("check_in_date").toLocalDate());
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "check_out_date").toLocalDate( của dòng SQL hiện
                //   tại đọc bằng getDate vào ngày trả phòng dự kiến của đối tượng booking qua
                //   setCheckOutDate. Giá trị này được các bước sau đọc lại qua getter; setter chưa
                //   tự lưu SQL hay chuyển trang.
                booking.setCheckOutDate(rs.getDate("check_out_date").toLocalDate());
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "booking_status" của dòng SQL hiện tại (trạng
                //   thái lượt đặt tổng) đọc bằng getString vào trạng thái lượt đặt tổng của đối
                //   tượng booking qua setBookingStatus. Giá trị này được các bước sau đọc lại qua
                //   getter; setter chưa tự lưu SQL hay chuyển trang.
                booking.setBookingStatus(rs.getString("booking_status"));
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "total_cost" của dòng SQL hiện tại (tổng giá trị
                //   lượt đặt) đọc bằng getBigDecimal vào tổng giá trị lượt đặt của đối tượng
                //   booking qua setTotalCost. Giá trị này được các bước sau đọc lại qua getter;
                //   setter chưa tự lưu SQL hay chuyển trang.
                booking.setTotalCost(rs.getBigDecimal("total_cost"));
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "tax_amount" của dòng SQL hiện tại (tiền thuế)
                //   đọc bằng getBigDecimal vào tiền thuế của đối tượng booking qua setTaxAmount.
                //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
                //   chuyển trang.
                booking.setTaxAmount(rs.getBigDecimal("tax_amount"));
                // [M5 3 - GIẢI THÍCH CODE] Gán cột "service_charge_amount" của dòng SQL hiện tại
                //   (phí phục vụ) đọc bằng getBigDecimal vào phí phục vụ của đối tượng booking qua
                //   setServiceChargeAmount. Giá trị này được các bước sau đọc lại qua getter;
                //   setter chưa tự lưu SQL hay chuyển trang.
                booking.setServiceChargeAmount(rs.getBigDecimal("service_charge_amount"));
                // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột "created_at" trong dòng ResultSet hiện
                //   tại (thời điểm tạo lượt đặt) đọc bằng getTimestamp vào biến createdAt (thời
                //   điểm tạo lượt đặt). Giá trị được dùng bởi các dòng xử lý tiếp theo.
                Timestamp createdAt = rs.getTimestamp("created_at");
                // [M5 3 - GIẢI THÍCH CODE] Kiểm tra thời điểm tạo lượt đặt (createdAt) đã có dữ
                //   liệu (khác null).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
                if (createdAt != null) {
                    // [M5 3 - GIẢI THÍCH CODE] Gán createdAt.toLocalDateTime() vào thời điểm tạo
                    //   lượt đặt của đối tượng booking qua setCreatedAt. Giá trị này được các bước
                    //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
                    booking.setCreatedAt(createdAt.toLocalDateTime());
                // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
                }
                // [M5 3 - GIẢI THÍCH CODE] Trả đối tượng lượt đặt đang giữ trong booking cho bên
                //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service,
                //   Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
                return booking;
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findById. Kết quả hoặc ngoại lệ của lần gọi đã
    //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findConfirmation(int accountId,int bookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : hasColumn(Connection conn,String column)
    // TÌM HÀM   : codeFor(int bookingId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public BookingConfirmationResponse findConfirmation(int accountId, int bookingId) throws SQLException {
        // Q-BOOKING-CONFIRMATION: chỉ chủ booking (qua account_id) mới xem được
        try (Connection conn = DbContext.getConnection()) {
            String guestCountExpr = hasColumn(conn, "guest_count") ? "b.guest_count" : "0";
            String sql = "SELECT b.booking_id, b.booking_status, b.check_in_date, b.check_out_date, "
                    + "b.total_cost, DATEDIFF(SECOND, b.created_at, SYSDATETIME()) AS age_seconds, " + guestCountExpr + " AS guest_count, "
                    + "rp.package_name AS package_name, rp.cancellation_policy, vc.category_name, v.villa_number, "
                    + "b.tax_amount, b.service_charge_amount, b.guest_details, a.full_name, a.email "
                    + "FROM booking b "
                    + "JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id "
                    + "JOIN account a ON a.account_id = gp.account_id "
                    + "LEFT JOIN retreat_package rp ON rp.package_id = b.package_id "
                    + "JOIN room_booking rb ON rb.booking_id = b.booking_id "
                    + "LEFT JOIN villa v ON v.villa_id = rb.villa_id "
                    + "JOIN villa_category vc ON vc.villa_category_id = rb.villa_category_id "
                    + "WHERE b.booking_id = ? AND gp.account_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                ps.setInt(2, accountId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    BookingConfirmationResponse r = new BookingConfirmationResponse();
                    r.setBookingId(rs.getInt("booking_id"));
                    r.setBookingCode(codeFor(rs.getInt("booking_id")));
                    r.setStatus(rs.getString("booking_status"));
                    r.setCheckIn(rs.getDate("check_in_date").toLocalDate());
                    r.setCheckOut(rs.getDate("check_out_date").toLocalDate());
                    r.setNights((int) java.time.temporal.ChronoUnit.DAYS.between(r.getCheckIn(), r.getCheckOut()));
                    r.setTotal(rs.getBigDecimal("total_cost"));
                    r.setAgeSeconds(rs.getLong("age_seconds"));
                    r.setGuestCount(rs.getInt("guest_count"));
                    r.setPackageName(rs.getString("package_name") != null
                            ? rs.getString("package_name") : "Bed and Breakfast");
                    r.setCategoryName(rs.getString("category_name"));
                    r.setVillaNumber(rs.getString("villa_number"));
                    r.setTaxAmount(rs.getBigDecimal("tax_amount"));
                    r.setServiceChargeAmount(rs.getBigDecimal("service_charge_amount"));
                    r.setCancellationPolicy(rs.getString("cancellation_policy"));
                    // guest_details lưu mỗi khách thành một dòng "Guest n: tên (adult|child)" để dựng số người lớn/trẻ em.
                    String details = rs.getString("guest_details");
                    int children = details == null ? 0 : details.split("\\(child\\)", -1).length - 1;
                    r.setChildCount(children);
                    r.setAdultCount(Math.max(0, r.getGuestCount() - children));
                    r.setGuestName(rs.getString("full_name"));
                    r.setGuestEmail(rs.getString("email"));
                    return r;
                }
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: cancelExpiredPending(int minutes)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int cancelExpiredPending(int minutes) throws SQLException {
        // Booking chưa thanh toán chỉ giữ chỗ trong thời hạn cấu hình; quá hạn sẽ được giải phóng.
        String sql = "UPDATE booking SET booking_status = 'Cancelled' "
                + "WHERE booking_status = 'Pending' AND created_at < DATEADD(MINUTE, -?, SYSDATETIME())";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, minutes);
            return ps.executeUpdate();
        }
    }

    /** Mã booking hiển thị cho khách, suy ra từ booking_id (resort.sql không có cột booking_code). */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: codeFor(int bookingId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findConfirmation(int accountId,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : mapArrival(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : mapCard(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findHistory(int villaId,int limit)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    public static String codeFor(int bookingId) {
        return String.format("GH-%06d", bookingId);
    }

    private static final java.util.Map<String, Boolean> BOOKING_COLUMNS =
            new java.util.concurrent.ConcurrentHashMap<>();

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: hasColumn(Connection conn,String column)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findConfirmation(int accountId,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private static boolean hasColumn(Connection conn, String column) throws SQLException {
        Boolean cached = BOOKING_COLUMNS.get(column);
        if (cached == null) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT COL_LENGTH('booking', ?)")) {
                ps.setString(1, column);
                try (ResultSet rs = ps.executeQuery()) {
                    cached = rs.next() && rs.getObject(1) != null;
                }
            }
            BOOKING_COLUMNS.put(column, cached);
        }
        return cached;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: compareAndSetStatus(Connection conn,int bookingId,String fromStatus,String toStatus)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int compareAndSetStatus(Connection conn, int bookingId, String fromStatus, String toStatus)
            throws SQLException {
        // Q-BOOKING-CAS
        String sql = "UPDATE booking SET booking_status = ? WHERE booking_id = ? AND booking_status = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, toStatus);
            ps.setInt(2, bookingId);
            ps.setString(3, fromStatus);
            return ps.executeUpdate();
        }
    }

    /** Truy vấn booking, gói, villa và người đặt dùng chung cho UC08/UC10 (mỗi booking có một room_booking). */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: selectCore(Connection conn)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : hasColumn(Connection conn,String column)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findArrivals(LocalDate date,int pendingHoldMinutes)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findOverdueArrivals(LocalDate today)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findStays(LocalDate from,LocalDate to,int pendingHoldMinutes)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findDepartures(LocalDate date)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private String selectCore(Connection conn) throws SQLException {
        // Truy vấn chung ghép booking với người đặt, gói và room_booking; villa là LEFT JOIN vì chỉ được gán khi check-in.
        // Đếm residence_declaration theo room_booking_id để Service xác định đã khai báo đủ khách lưu trú hay chưa.
        String guestCount = hasColumn(conn, "guest_count") ? "b.guest_count" : "0";
        String request = hasColumn(conn, "special_request") ? "b.special_request" : "NULL";
        String details = hasColumn(conn, "guest_details") ? "b.guest_details" : "NULL";
        return "SELECT b.booking_id, b.booking_status, b.check_in_date, b.check_out_date, b.total_cost, b.created_at, "
                + "DATEDIFF(SECOND, b.created_at, SYSDATETIME()) AS age_seconds, "
                + guestCount + " AS guest_count, " + request + " AS special_request, "
                + details + " AS guest_details, "
                + "rp.package_name, vc.villa_category_id, vc.category_name, "
                + "v.villa_id, v.villa_number, rb.room_booking_id, a.full_name, a.email, "
                + "(SELECT COUNT(1) FROM residence_declaration rd WHERE rd.room_booking_id = rb.room_booking_id)"
                + " AS declared_count, "
                + "(SELECT COALESCE(SUM(bp.amount), 0) FROM booking_payment bp WHERE bp.booking_id = b.booking_id "
                + "AND bp.payment_status = 'Completed') AS paid_amount "
                + "FROM booking b "
                + "JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id "
                + "JOIN account a ON a.account_id = gp.account_id "
                + "LEFT JOIN retreat_package rp ON rp.package_id = b.package_id "
                + "JOIN room_booking rb ON rb.booking_id = b.booking_id "
                + "LEFT JOIN villa v ON v.villa_id = rb.villa_id "   // Villa vật lý chỉ được gán tại thời điểm check-in.
                + "JOIN villa_category vc ON vc.villa_category_id = rb.villa_category_id ";
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findArrivals(LocalDate date,int pendingHoldMinutes)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapArrival(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<ArrivalRowResponse> findArrivals(LocalDate date, int pendingHoldMinutes) throws SQLException {
        // Q-ARRIVALS
        List<ArrivalRowResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE b.check_in_date = ? AND (b.booking_status IN ('Confirmed', 'Checked-In') "
                    + "OR (b.booking_status = 'Pending' AND b.created_at >= DATEADD(MINUTE, -?, SYSDATETIME()))) "
                    + "ORDER BY b.booking_id";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(date));
                ps.setInt(2, pendingHoldMinutes);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapArrival(rs));
                    }
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findOverdueArrivals(LocalDate today)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapArrival(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<ArrivalRowResponse> findOverdueArrivals(LocalDate today) throws SQLException {
        // Q-ARRIVALS-OVERDUE
        List<ArrivalRowResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE b.booking_status = 'Confirmed' AND b.check_in_date < ? "
                    + "ORDER BY b.check_in_date, b.booking_id";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(today));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapArrival(rs));
                    }
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findStays(LocalDate from,LocalDate to,int pendingHoldMinutes)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapArrival(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<ArrivalRowResponse> findStays(LocalDate from, LocalDate to, int pendingHoldMinutes)
            throws SQLException {
        // Q-STAYS: lấy khách đến, khách đi và khách đang lưu trú trong khoảng ngày trên lịch lễ tân.
        List<ArrivalRowResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE b.check_in_date <= ? AND b.check_out_date >= ? "
                    + "AND (b.booking_status IN ('Confirmed', 'Checked-In', 'Checked-Out') "
                    + "OR (b.booking_status = 'Pending' AND b.created_at >= DATEADD(MINUTE, -?, SYSDATETIME()))) "
                    + "ORDER BY b.check_in_date, b.booking_id";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(to));
                ps.setDate(2, Date.valueOf(from));
                ps.setInt(3, pendingHoldMinutes);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapArrival(rs));
                    }
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: countPendingHeld(int pendingHoldMinutes)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int countPendingHeld(int pendingHoldMinutes) throws SQLException {
        // Q-PENDING-HELD
        String sql = "SELECT COUNT(1) FROM booking WHERE booking_status = 'Pending' "
                + "AND created_at >= DATEADD(MINUTE, -?, SYSDATETIME())";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pendingHoldMinutes);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findDepartures(LocalDate date)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapArrival(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<ArrivalRowResponse> findDepartures(LocalDate date) throws SQLException {
        // Q-DEPARTURES
        List<ArrivalRowResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE b.check_out_date = ? AND b.booking_status = 'Checked-In' "
                    + "ORDER BY b.booking_id";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(date));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapArrival(rs));
                    }
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findAllBookings(LocalDate from,LocalDate to)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapArrival(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<ArrivalRowResponse> findAllBookings(LocalDate from, LocalDate to) throws SQLException {
        // Q-BOOKINGS-ALL: sổ lễ tân gồm mọi trạng thái booking có thời gian lưu trú giao với khoảng lọc.
        List<ArrivalRowResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE (? IS NULL OR b.check_out_date >= ?) "
                    + "AND (? IS NULL OR b.check_in_date <= ?) "
                    + "ORDER BY b.check_in_date DESC, b.booking_id DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                Date fromDate = from == null ? null : Date.valueOf(from);
                Date toDate = to == null ? null : Date.valueOf(to);
                ps.setDate(1, fromDate);
                ps.setDate(2, fromDate);
                ps.setDate(3, toDate);
                ps.setDate(4, toDate);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapArrival(rs));
                    }
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findOtherBookingsOfBooker(int bookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapArrival(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<ArrivalRowResponse> findOtherBookingsOfBooker(int bookingId) throws SQLException {
        // Q-BOOKINGS-OF-BOOKER
        List<ArrivalRowResponse> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE b.booking_id <> ? AND b.guest_profile_id = "
                    + "(SELECT guest_profile_id FROM booking WHERE booking_id = ?) "
                    + "ORDER BY b.check_in_date DESC, b.booking_id DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                ps.setInt(2, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapArrival(rs));
                    }
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findArrival(int bookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapArrival(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public ArrivalRowResponse findArrival(int bookingId) throws SQLException {
        // Q-ARRIVAL-ONE
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE b.booking_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapArrival(rs) : null;
                }
            }
        }
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findMyBookings(int guestProfileId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapCard(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<MyBookingCardDto> findMyBookings(int guestProfileId) throws SQLException {
        // Q-MY-BOOKINGS: booking của chính người đặt
        List<MyBookingCardDto> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE b.guest_profile_id = ? "
                    + "ORDER BY b.check_in_date DESC, b.booking_id DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, guestProfileId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapCard(rs));
                    }
                }
            }
        }
        return list;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: findMyBooking(int guestProfileId,int bookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : selectCore(Connection conn)
    // TÌM HÀM   : mapCard(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public MyBookingCardDto findMyBooking(int guestProfileId, int bookingId) throws SQLException {
        // Q-BOOKING-VISIBLE
        try (Connection conn = DbContext.getConnection()) {
            String sql = selectCore(conn) + "WHERE b.booking_id = ? AND b.guest_profile_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                ps.setInt(2, guestProfileId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapCard(rs) : null;
                }
            }
        }
    }

    // --------------------------------------------------------------------------
    // ===== Mappers =====
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: mapArrival(ResultSet rs)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : codeFor(int bookingId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findArrivals(LocalDate date,int pendingHoldMinutes)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findOverdueArrivals(LocalDate today)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findStays(LocalDate from,LocalDate to,int pendingHoldMinutes)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findDepartures(LocalDate date)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private ArrivalRowResponse mapArrival(ResultSet rs) throws SQLException {
        ArrivalRowResponse row = new ArrivalRowResponse();
        row.setBookingId(rs.getInt("booking_id"));
        row.setRoomBookingId(rs.getInt("room_booking_id"));
        row.setBookingCode(codeFor(rs.getInt("booking_id")));
        row.setStatus(rs.getString("booking_status"));
        row.setBookerName(rs.getString("full_name"));
        row.setBookerEmail(rs.getString("email"));
        row.setPackageName(rs.getString("package_name") != null ? rs.getString("package_name") : "Bed and Breakfast");
        row.setVillaCategoryId(rs.getInt("villa_category_id"));
        row.setCategoryName(rs.getString("category_name"));
        row.setVillaId(rs.getInt("villa_id"));          // 0 while the villa is not assigned yet
        row.setVillaNumber(rs.getString("villa_number")); // null while the villa is not assigned yet
        row.setCheckIn(rs.getDate("check_in_date").toLocalDate());
        row.setCheckOut(rs.getDate("check_out_date").toLocalDate());
        row.setGuestCount(Math.max(1, rs.getInt("guest_count")));
        row.setDeclaredCount(rs.getInt("declared_count"));
        row.setGuestDetails(rs.getString("guest_details"));
        row.setSpecialRequest(rs.getString("special_request"));
        row.setTotalCost(rs.getBigDecimal("total_cost"));
        row.setPaidAmount(rs.getBigDecimal("paid_amount"));
        java.sql.Timestamp created = rs.getTimestamp("created_at");
        row.setCreatedAt(created == null ? null : created.toLocalDateTime());
        return row;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // HÀM HIỆN TẠI: mapCard(ResultSet rs)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : codeFor(int bookingId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findMyBookings(int guestProfileId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findMyBooking(int guestProfileId,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private MyBookingCardDto mapCard(ResultSet rs) throws SQLException {
        MyBookingCardDto card = new MyBookingCardDto();
        card.setBookingId(rs.getInt("booking_id"));
        card.setBookingCode(codeFor(rs.getInt("booking_id")));
        card.setPackageName(rs.getString("package_name") != null ? rs.getString("package_name") : "Bed and Breakfast");
        card.setCategoryName(rs.getString("category_name"));
        card.setVillaNumber(rs.getString("villa_number"));
        card.setCheckIn(rs.getDate("check_in_date").toLocalDate());
        card.setCheckOut(rs.getDate("check_out_date").toLocalDate());
        card.setNights((int) java.time.temporal.ChronoUnit.DAYS.between(card.getCheckIn(), card.getCheckOut()));
        card.setGuestCount(rs.getInt("guest_count"));
        card.setStatus(rs.getString("booking_status"));
        card.setTotal(rs.getBigDecimal("total_cost"));
        card.setGuestDetails(rs.getString("guest_details"));
        card.setSpecialRequest(rs.getString("special_request"));
        card.setPaidAmount(rs.getBigDecimal("paid_amount"));
        java.sql.Timestamp created = rs.getTimestamp("created_at");
        card.setCreatedAt(created == null ? null : created.toLocalDateTime());
        card.setAgeSeconds(rs.getLong("age_seconds"));
        return card;
    }
}
