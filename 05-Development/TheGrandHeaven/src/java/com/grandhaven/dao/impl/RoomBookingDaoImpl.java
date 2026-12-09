/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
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
 * FILE       : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm findByBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.dao.impl;

import com.grandhaven.dto.response.ActiveStay;
import com.grandhaven.dao.RoomBookingDao;
import com.grandhaven.dto.response.EligibleVillaResponse;
import com.grandhaven.model.RoomBooking;
import com.grandhaven.util.DbContext;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * RoomBookingDaoImpl — triển khai RoomBookingDao cho bảng [room_booking].
 *
 * <p>Layer: DAO · Module: 2 · UC: UC07, UC08, UC10
 * <p>BR: ADR-M2-002, ADR-M2-008
 *
 * @version 1.0
 * @author Phan Hải Minh
 */
public class RoomBookingDaoImpl implements RoomBookingDao {
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] BF-29 · Trong complete, Service truyền cùng Connection đến
    // updateStatus và updateCheckOutActual. Chỉ lần lượt UPDATE trạng thái phòng và thời điểm
    // checkout thực tế. Thời điểm này là cột DAO doanh thu dùng khi lọc.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: insert(Connection conn,int bookingId,int villaCategoryId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int insert(Connection conn, int bookingId, int villaCategoryId) throws SQLException {
// Tạo suất room_booking liên kết booking_id và villa_category_id; villa_id để trống đến khi lễ tân check-in.
        // [M5 3 - GIẢI THÍCH CODE] Chỉ giữ chỗ theo loại villa; lễ tân mới gán villa vật lý khi
        //   check-in.
        String sql = """
            INSERT INTO room_booking (booking_id, villa_category_id, status)
            VALUES (?, ?, 'Reserved')
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bookingId);
            ps.setInt(2, villaCategoryId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: markCheckedIn(Connection conn,int roomBookingId,int villaId,String villaNumber,LocalDateTime at)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int markCheckedIn(Connection conn, int roomBookingId, int villaId,
                             String villaNumber, LocalDateTime at) throws SQLException {
// Hoàn tất liên kết tới villa.villa_id, lưu số phòng/giờ nhận thực tế và đổi trạng thái suất ở trong một UPDATE.
        // [M5 3 - GIẢI THÍCH CODE] Ghi villa vật lý vào suất ở đúng tại thời điểm check-in, không
        //   gán trước trong luồng booking.
        String sql = """
            UPDATE room_booking
            SET villa_id = ?, assigned_villa_number = ?, check_in_actual = ?, status = 'Checked-In'
            WHERE room_booking_id = ? AND status = 'Reserved'
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villaId);
            ps.setString(2, villaNumber);
            ps.setTimestamp(3, Timestamp.valueOf(at));
            ps.setInt(4, roomBookingId);
            return ps.executeUpdate();
        }
    }

    /**
     * Đọc room_booking theo khóa chính để lấy thông tin phục vụ luồng đang gọi.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param roomBookingId mã của từng phòng đặt
     * @return kết quả dữ liệu theo kiểu RoomBooking của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    // dịch kiểm tra đúng chữ ký.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: findById(Connection conn,int roomBookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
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
    // [M5 3 - GIẢI THÍCH CODE] Hàm findById dùng để đọc room_booking theo khóa chính để lấy thông
    //   tin phục vụ luồng đang gọi. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
    //   roomBookingId là mã của từng phòng đặt. Chữ ký khai báo kết quả kiểu RoomBooking.
    public RoomBooking findById(Connection conn, int roomBookingId) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findById(Connection conn,int roomBookingId)
      // ĐẦU VÀO: Connection conn,int roomBookingId.
      // DATABASE: room_booking. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC
      // đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên
      // dưới; kết quả quay lại Service, không tự gửi sang JSP.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // MỞ FILE : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CHỌN ĐÚNG THAM SỐ: mapRow(ResultSet rs)
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : handleVnpayNotification
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : complete
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // = lấy * từ đặt phòng/villa(room_booking) ĐIỀU KIỆN: mã đặt phòng = ?
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT * FROM room_booking WHERE room_booking_id = ?';
      // các cột/alias: room_booking_id là mã của từng phòng đặt.
      //
      // --------------------------------------------------------------------------
        String sql = "SELECT * FROM room_booking WHERE room_booking_id = ?";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt (roomBookingId) vào tham số ? thứ
            //   1 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, roomBookingId);
            // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng
            //   dữ liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
            try (ResultSet rs = ps.executeQuery()) {
                // [M5 3 - GIẢI THÍCH CODE] Đọc dòng đầu: có dữ liệu thì trả mapRow(rs), không có
                //   thì trả null. Dấu ? : là toán tử chọn một trong hai kết quả.
                return rs.next() ? mapRow(rs) : null;
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findById. Kết quả hoặc ngoại lệ của lần gọi đã
    //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Ghi trạng thái mới vào bản ghi được xác định bằng mã truyền vào.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param roomBookingId mã của từng phòng đặt
     * @param status trạng thái đang xử lý
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatus dùng để ghi trạng thái mới vào bản ghi được xác
    // định bằng mã truyền vào. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
    // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: updateStatus(Connection conn,int roomBookingId,String status)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatus dùng để ghi trạng thái mới vào bản ghi được xác
    //   định bằng mã truyền vào. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
    //   roomBookingId là mã của từng phòng đặt; status là trạng thái đang xử lý. Chữ ký khai báo
    //   kết quả kiểu void.
    public void updateStatus(Connection conn, int roomBookingId, String status) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateStatus(Connection conn,int roomBookingId,String status)
      // ĐẦU VÀO: Connection conn,int roomBookingId,String status.
      // DATABASE: room_booking. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng;
      // getGeneratedKeys, nếu có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào
      // thuộc transaction của Service; DAO không tự commit toàn bộ nghiệp vụ.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : complete
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện trạng thái đang xử lý (status)
      // bằng giá trị cố định "Checked-Out". Nếu đúng, dừng nhánh bằng IllegalArgumentException
      // với thông báo "Checkout only supports Checked-Out status.". Nếu sai, bỏ qua nhánh này
      // và tiếp tục theo code bên dưới.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : RoomBookingDaoImpl.java / updateStatus()
      // MỞ FILE    : src/java/com/grandhaven/dao/RoomBookingDao.java
      // TÌM HÀM    : updateStatus
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện trạng thái đang xử lý (status)
      // bằng giá trị cố định "Checked-Out". Nếu đúng, dừng nhánh bằng IllegalArgumentException
      // với thông báo "Checkout only supports Checked-Out status.". Nếu sai, bỏ qua nhánh này
      // và tiếp tục theo code bên dưới.
      //
      // --------------------------------------------------------------------------
        if (!"Checked-Out".equals(status)) {
            // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo
            //   "Checkout only supports Checked-Out status.". Tầng gọi bắt ngoại lệ để trả lỗi; các
            //   câu lệnh sau throw trong nhánh này không chạy.
            throw new IllegalArgumentException("Checkout only supports Checked-Out status.");
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
// = SỬA đặt phòng/villa(room_booking) đặt trạng thái = ?
// = ĐIỀU KIỆN: mã đặt phòng = ? VÀ trạng thái = 'Đã nhận phòng'
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'UPDATE room_booking SET status = ?'; xác định bảng và
        //   thao tác ghi dữ liệu.
        String sql = "UPDATE room_booking SET status = ? "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "WHERE room_booking_id = ? AND status =
                //   N'Checked-In'"; các cột/alias: room_booking_id là mã của từng phòng đặt.
                + "WHERE room_booking_id = ? AND status = N'Checked-In'";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán trạng thái đang xử lý (status) vào tham số ? thứ 1 bằng
            //   ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setString(1, status);
            // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt (roomBookingId) vào tham số ? thứ
            //   2 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(2, roomBookingId);
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh
            //   bằng SQLException với thông báo "Room booking is no longer checked in.". Nếu sai,
            //   bỏ qua nhánh này và tiếp tục theo code bên dưới.
            if (ps.executeUpdate() != 1) {
                // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SQLException với thông báo "Room booking
                //   is no longer checked in.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau
                //   throw trong nhánh này không chạy.
                throw new SQLException("Room booking is no longer checked in.");
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm updateStatus. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Ghi thời điểm checkout thực tế của phòng đặt.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param roomBookingId mã của từng phòng đặt
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateCheckOutActual dùng để ghi thời điểm checkout thực tế của
    // phòng đặt. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
    // được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: updateCheckOutActual(Connection conn,int roomBookingId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateCheckOutActual dùng để ghi thời điểm checkout thực tế của
    //   phòng đặt. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; roomBookingId là mã của
    //   từng phòng đặt. Chữ ký khai báo kết quả kiểu void.
    public void updateCheckOutActual(Connection conn, int roomBookingId) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateCheckOutActual(Connection conn,int roomBookingId)
      // ĐẦU VÀO: Connection conn,int roomBookingId.
      // DATABASE: room_booking. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng;
      // getGeneratedKeys, nếu có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào
      // thuộc transaction của Service; DAO không tự commit toàn bộ nghiệp vụ.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : complete
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // = SỬA đặt phòng/villa(room_booking) đặt check_out_actual = SYSDATETIME()
      // = ĐIỀU KIỆN: mã đặt phòng = ? VÀ trạng thái = N'Checked-Out' VÀ check_out_actual chưa có
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : RoomBookingDaoImpl.java / updateCheckOutActual()
      // MỞ FILE    : src/java/com/grandhaven/dao/RoomBookingDao.java
      // TÌM HÀM    : updateCheckOutActual
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'UPDATE room_booking SET check_out_actual =
      // SYSDATETIME()'; SYSDATETIME lấy thời gian hiện tại của SQL Server. các cột/alias:
      // check_out_actual là thời điểm trả phòng thực tế.
      //
      // --------------------------------------------------------------------------
        String sql = "UPDATE room_booking SET check_out_actual = SYSDATETIME() "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "WHERE room_booking_id = ? AND status =
                //   N'Checked-Out' AND check_out_actual IS NULL"; các cột/alias: room_booking_id là
                //   mã của từng phòng đặt; check_out_actual là thời điểm trả phòng thực tế.
                + "WHERE room_booking_id = ? AND status = N'Checked-Out' AND check_out_actual IS NULL";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt (roomBookingId) vào tham số ? thứ
            //   1 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, roomBookingId);
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh
            //   bằng SQLException với thông báo "Could not record room booking checkout time.". Nếu
            //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
            if (ps.executeUpdate() != 1) {
                // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SQLException với thông báo "Could not
                //   record room booking checkout time.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu
                //   lệnh sau throw trong nhánh này không chạy.
                throw new SQLException("Could not record room booking checkout time.");
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm updateCheckOutActual. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: findByBookingId(int bookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public RoomBooking findByBookingId(int bookingId) throws SQLException {
        String sql = "SELECT * FROM room_booking WHERE booking_id = ?";  // = lấy * từ đặt phòng/villa(room_booking) ĐIỀU KIỆN: mã booking = ?
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: findActiveStayForGuest(int guestProfileId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public RoomBooking findActiveStayForGuest(int guestProfileId) throws SQLException {
// Q-ACTIVE-STAY: phòng Checked-In của người đặt
// [DỊCH SQL → TIẾNG VIỆT] Q-ACTIVE-STAY (bản đơn giản): lấy 1 phòng Checked-In (đã nhận phòng) của booking do khách (guest_profile_id = ?) đặt, sắp theo mã đặt phòng.
// NÚT BẤM / TRANG: Như trên (bản đơn giản).
        // [M5 3 - GIẢI THÍCH CODE] Q-ACTIVE-STAY: phòng Checked-In của người đặt
        String sql = """
            SELECT TOP 1 rb.* FROM room_booking rb
            JOIN booking b ON b.booking_id = rb.booking_id
            WHERE rb.status = 'Checked-In' AND b.guest_profile_id = ?
            ORDER BY rb.room_booking_id
            """;
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: searchActiveStays(String keyword)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    public List<RoomBooking> searchActiveStays(String keyword) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Q-STAY-SEARCH: chỉ Checked-In; mã booking GH-000123 khớp theo
        //   booking_id
        String like = "%" + keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        String code = keyword.trim().toUpperCase().replace("GH-", "");
        String sql = """
            SELECT rb.* FROM room_booking rb
            JOIN booking b ON b.booking_id = rb.booking_id
            JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id
            JOIN account a ON a.account_id = gp.account_id
            JOIN villa v ON v.villa_id = rb.villa_id
            WHERE rb.status = 'Checked-In'
              AND (a.full_name LIKE ? ESCAPE '\\'
                   OR v.villa_number LIKE ? ESCAPE '\\'
                   OR CAST(b.booking_id AS NVARCHAR(20)) = ?)
            ORDER BY v.villa_number
            """;
        List<RoomBooking> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, code.replaceFirst("^0+(?!$)", ""));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Ánh xạ dòng resultset hiện tại thành đối tượng roombooking để trả về tầng gọi.
     * @param rs rs
     * @return kết quả dữ liệu theo kiểu RoomBooking của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm mapRow dùng để ánh xạ dòng ResultSet hiện tại thành đối tượng
    // RoomBooking để trả về tầng gọi. Đầu vào: rs là rs. Chữ ký khai báo kết quả kiểu
    // RoomBooking.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: mapRow(ResultSet rs)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/RoomBooking.java
    // TÌM HÀM   : setRoomBookingId(int roomBookingId)
    // TÌM HÀM   : setBookingId(int bookingId)
    // TÌM HÀM   : setVillaCategoryId(int villaCategoryId)
    // TÌM HÀM   : setVillaId(Integer villaId)
    // TÌM HÀM   : setAssignedVillaNumber(String assignedVillaNumber)
    // TÌM HÀM   : setCheckInActual(LocalDateTime checkInActual)
    // TÌM HÀM   : setCheckOutActual(LocalDateTime checkOutActual)
    // TÌM HÀM   : setStatus(String status)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : findByBookingId(int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : findActiveStayForGuest(int guestProfileId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : searchActiveStays(String keyword)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private RoomBooking mapRow(ResultSet rs) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: mapRow(ResultSet rs)
      // ĐẦU VÀO: ResultSet rs.
      // DATABASE: xem helper được gọi. Theo câu return và phép đọc/gán thực tế; kết quả quay về hàm
      // gọi. DAO không chuyển trang và không tạo HTML.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      // KẾT QUẢ TRONG RAM: RoomBooking. Getter/setter nối cột SQL với trường Java; chưa phải
      // frontend.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // [M5 3 - GIẢI THÍCH CODE] Tạo RoomBooking mới và giữ trong biến rb. Đối tượng ban đầu chưa
      // chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
      //
      // --------------------------------------------------------------------------
        RoomBooking rb = new RoomBooking();
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "room_booking_id" của dòng SQL hiện tại (mã của từng
        //   phòng đặt) đọc bằng getInt vào mã của từng phòng đặt của đối tượng rb qua
        //   setRoomBookingId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
        //   SQL hay chuyển trang.
        rb.setRoomBookingId(rs.getInt("room_booking_id"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "booking_id" của dòng SQL hiện tại (mã lượt đặt tổng)
        //   đọc bằng getInt vào mã lượt đặt tổng của đối tượng rb qua setBookingId. Giá trị này
        //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        rb.setBookingId(rs.getInt("booking_id"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "villa_category_id" của dòng SQL hiện tại (mã loại
        //   villa) đọc bằng getInt vào mã loại villa của đối tượng rb qua setVillaCategoryId. Giá
        //   trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        rb.setVillaCategoryId(rs.getInt("villa_category_id"));
        // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột "villa_id" trong dòng ResultSet hiện tại (mã
        //   villa) đọc bằng getInt vào biến villaId (mã villa). Giá trị được dùng bởi các dòng xử
        //   lý tiếp theo.
        int villaId = rs.getInt("villa_id");
        // [M5 3 - GIẢI THÍCH CODE] Gán rs.wasNull() ? null : villaId vào mã villa của đối tượng rb
        //   qua setVillaId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
        //   SQL hay chuyển trang.
        rb.setVillaId(rs.wasNull() ? null : villaId);
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "assigned_villa_number" của dòng SQL hiện tại (số villa
        //   đã phân cho phòng đặt) đọc bằng getString vào số villa đã phân cho phòng đặt của đối
        //   tượng rb qua setAssignedVillaNumber. Giá trị này được các bước sau đọc lại qua getter;
        //   setter chưa tự lưu SQL hay chuyển trang.
        rb.setAssignedVillaNumber(rs.getString("assigned_villa_number"));
        // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột "check_in_actual" trong dòng ResultSet hiện tại
        //   (thời điểm nhận phòng thực tế) đọc bằng getTimestamp vào biến cia (cia). Giá trị được
        //   dùng bởi các dòng xử lý tiếp theo.
        Timestamp cia = rs.getTimestamp("check_in_actual");
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra cia đã có dữ liệu (khác null).  Nếu sai, bỏ qua nhánh
        //   này và tiếp tục theo code bên dưới.
        if (cia != null) rb.setCheckInActual(cia.toLocalDateTime());
        // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột "check_out_actual" trong dòng ResultSet hiện tại
        //   (thời điểm trả phòng thực tế) đọc bằng getTimestamp vào biến coa (coa). Giá trị được
        //   dùng bởi các dòng xử lý tiếp theo.
        Timestamp coa = rs.getTimestamp("check_out_actual");
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra coa đã có dữ liệu (khác null).  Nếu sai, bỏ qua nhánh
        //   này và tiếp tục theo code bên dưới.
        if (coa != null) rb.setCheckOutActual(coa.toLocalDateTime());
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "status" của dòng SQL hiện tại (trạng thái đang xử lý)
        //   đọc bằng getString vào trạng thái đang xử lý của đối tượng rb qua setStatus. Giá trị
        //   này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        rb.setStatus(rs.getString("status"));
        // [M5 3 - GIẢI THÍCH CODE] Trả rb cho hàm gọi. Không có câu SQL mới được thực thi bởi
        //   return này.
        return rb;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm mapRow. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [DỊCH SQL → TIẾNG VIỆT] SQL_ACTIVE_STAY — villa khách ĐANG Ở (để M4 biết khách đặt món cho villa nào):
    // NÚT BẤM / TRANG: Trang chọn villa /fnb/stays và mọi trang đặt món: xác định khách đang ở villa nào (V-102...) trước khi bấm "Xác nhận món trong ngày".
    //   SELECT TOP 1 = lấy 1 dòng: mã đặt phòng, mã booking, SỐ VILLA, ngày nhận/trả phòng, số khách, gói ăn (included_meal_plan), tên gói
    //   FROM room_booking rb JOIN booking b (thông tin đặt) JOIN retreat_package rp (gói nghỉ dưỡng, cho biết gói ăn gì)
    //   WHERE rb.status = 'Checked-In' = đã nhận phòng · AND (người đặt = khách (? 1) HOẶC khách là thành viên của phòng: EXISTS room_booking_member (? 2))
    //   ORDER BY check_in_actual DESC = phòng nhận gần nhất lên đầu. (Hàm findActiveStayDetailsForGuest bỏ chữ TOP 1 để lấy mọi villa.)
    private static final String SQL_ACTIVE_STAY =
            "SELECT TOP 1 rb.room_booking_id, rb.booking_id, rb.assigned_villa_number, "  // = lấy TOP 1 mã đặt phòng, mã booking, số villa,
          + "       b.check_in_date, b.check_out_date, b.guest_count, "  // = ngày nhận phòng, ngày trả phòng, số khách,
          + "       rp.included_meal_plan, rp.package_name "  // = gói ăn kèm, tên gói
          + "FROM room_booking rb "  // = từ đặt phòng/villa(room_booking) rb
          + "JOIN booking b          ON b.booking_id  = rb.booking_id "  // = nối với booking(booking) b khi mã booking = mã booking
          + "JOIN retreat_package rp ON rp.package_id = b.package_id "  // = nối với gói nghỉ dưỡng(retreat_package) rp khi mã gói = mã gói
          + "WHERE rb.status = N'Checked-In' "  // = ĐIỀU KIỆN: trạng thái = 'Đã nhận phòng'
          + "  AND (b.guest_profile_id = ? "  // = VÀ (hồ sơ khách = ?
          + "       OR EXISTS (SELECT 1 FROM room_booking_member m "  // = HOẶC tồn tại (lấy 1 từ thành viên phòng(room_booking_member) m
          + "                  WHERE m.room_booking_id = rb.room_booking_id AND m.guest_profile_id = ?)) "  // = ĐIỀU KIỆN: mã đặt phòng = mã đặt phòng VÀ hồ sơ khách = ?))
          + "ORDER BY rb.check_in_actual DESC";  // = sắp theo giờ nhận phòng thực tế DESC

    /** {@inheritDoc} Cùng điều kiện với Q-ACTIVE-STAY của M4 nhưng không giới hạn TOP 1. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: findActiveStayDetailsForGuest(int guestProfileId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    // [DB] SELECT room_booking + booking + retreat_package + room_booking_member (Module 2): villa Checked-In và gói
    //   ăn của khách
    // [DB] Xem trong SSMS: SELECT rb.room_booking_id, rb.assigned_villa_number, rb.status, b.guest_profile_id,
    //   rp.package_name, rp.included_meal_plan FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id JOIN
    //   retreat_package rp ON rp.package_id = b.package_id WHERE rb.status = N'Checked-In';
    public List<ActiveStay> findActiveStayDetailsForGuest(int guestProfileId) throws SQLException {   // [LUỒNG XÁC NHẬN MÓN · 5a] (tiếp theo → 5b: MealOrderServiceImpl.java dòng 442) ← MealOrderServiceImpl.java dòng 957 (requireStay)
        String sql = SQL_ACTIVE_STAY.replace("SELECT TOP 1 ", "SELECT ");
        List<ActiveStay> stays = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestProfileId);
            ps.setInt(2, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stays.add(new ActiveStay(rs.getInt("room_booking_id"), rs.getInt("booking_id"),
                            rs.getString("assigned_villa_number"), rs.getDate("check_in_date").toLocalDate(),
                            rs.getDate("check_out_date").toLocalDate(), rs.getString("included_meal_plan"),
                            rs.getString("package_name"), rs.getInt("guest_count")));
                }
            }
        }
        return stays;
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // HÀM HIỆN TẠI: findActiveStayDetailForGuest(int guestProfileId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/RoomBookingDao.java
    // TÌM HÀM   : findActiveStayDetailsForGuest(int guestProfileId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    public ActiveStay findActiveStayDetailForGuest(int guestProfileId) throws SQLException {
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTIVE_STAY)) {
            ps.setInt(1, guestProfileId);
            ps.setInt(2, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new ActiveStay(rs.getInt("room_booking_id"), rs.getInt("booking_id"),
                        rs.getString("assigned_villa_number"), rs.getDate("check_in_date").toLocalDate(),
                        rs.getDate("check_out_date").toLocalDate(), rs.getString("included_meal_plan"),
                        rs.getString("package_name"), rs.getInt("guest_count"));
            }
        }
    }
}
