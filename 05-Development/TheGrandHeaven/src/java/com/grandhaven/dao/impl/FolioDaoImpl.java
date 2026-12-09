/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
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
 * FILE       : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm findByRoomBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt FolioDaoImpl vào com.grandhaven.dao.impl, để Java nhận diện đúng tên
//   đầy đủ và tầng chứa lớp.
package com.grandhaven.dao.impl;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dao.FolioDao để dùng kiểu dữ liệu hoặc hợp đồng
//   FolioDao trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dao.FolioDao;
// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.constant.FolioStatus để dùng enum trạng thái/loại
//   giao dịch trong các khai báo và lời gọi phía dưới.
import com.grandhaven.constant.FolioStatus;
// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.model.Folio để dùng kiểu dữ liệu hoặc hợp đồng
//   Folio trong các khai báo và lời gọi phía dưới.
import com.grandhaven.model.Folio;
// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.util.DbContext để lấy kết nối database ở overload
//   tự mở kết nối.
import com.grandhaven.util.DbContext;

// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.PreparedStatement để chuẩn bị SQL và gán dữ liệu vào dấu
//   hỏi.
import java.sql.PreparedStatement;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.ResultSet để đọc các dòng kết quả truy vấn.
import java.sql.ResultSet;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;

/**
 * FolioDaoImpl thực hiện truy vấn và ghi dữ liệu theo hợp đồng DAO.
 *
 * <p>Layer: DAO
 *
 * <p>Module: 2, 5, 6
 *
 * <p>UC: UC08, UC28, UC30
 *
 * <p>BR: BR-07, BR-10
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Implementation of {@link FolioDao} for table {@code folio}.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : FolioDaoImpl.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
 * TÌM HÀM    : summary
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author The Grand Haven Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp FolioDaoImpl triển khai các thao tác DAO; Service gọi qua
//   interface tương ứng.
public class FolioDaoImpl implements FolioDao {

    /**
     * Thực hiện bước openIfAbsent của FolioDaoImpl.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * UC21: findByRoomBookingId chuyển mã lễ tân nhập thành tham số SELECT. mapRow ánh xạ cột SQL
     * sang model Folio. Khi chốt hoặc trả phòng, theo folioDao.update từ Service để chỉ nơi lưu
     * trạng thái và số dư xuống bảng.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     * @param packageCost dữ liệu packageCost dùng trong bước xử lý này
     * @param bookingPaid dữ liệu bookingPaid dùng trong bước xử lý này
     * @param balanceDue số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ
     * tính tổng hợp hóa đơn
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // [M5 3 - GIẢI THÍCH CODE] Hàm openIfAbsent dùng để tạo folio Open cho phòng khi chưa tồn tại
    //   hồ sơ phí. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
    //   được tính, lấy từ DAO hay ghi xuống database.
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm openIfAbsent dùng để tạo folio Open cho phòng khi chưa tồn tại
    //   hồ sơ phí. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; roomBookingId là mã của
    //   từng phòng đặt; packageCost là chi phí gói truyền vào DAO; bookingPaid là tiền đặt phòng đã
    //   được ghi nhận thanh toán; balanceDue là số dư còn phải quyết toán. Chữ ký khai báo kết quả
    //   kiểu int.
    public int openIfAbsent(Connection conn, int roomBookingId, BigDecimal packageCost, BigDecimal bookingPaid,
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chữ ký hàm openIfAbsent: BigDecimal balanceDue)
            //   throws SQLException . Các tham số truyền vào cùng lời gọi, chưa có SQL được chạy ở
            //   đây.
            BigDecimal balanceDue) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'INSERT INTO folio (room_booking_id,
        //   total_package_cost, total_extra_spa, total_extra_fb,'; các cột/alias: room_booking_id
        //   là mã của từng phòng đặt; total_package_cost là tổng chi phí gói nghỉ dưỡng;
        //   total_extra_spa là tổng phí Spa phát sinh; total_extra_fb là tổng phí ăn uống phát
        //   sinh.
        String sql = "INSERT INTO folio (room_booking_id, total_package_cost, total_extra_spa, total_extra_fb, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'total_minibar, total_laundry, booking_paid,
                //   deposit_paid, balance_due, folio_status)'; các cột/alias: total_minibar là tổng
                //   phí minibar; total_laundry là tổng phí giặt ủi; booking_paid là tiền đặt phòng
                //   đã được ghi nhận thanh toán; deposit_paid là tiền trả trước đang lưu trong hồ
                //   sơ; balance_due là số dư còn phải quyết toán.
                + "total_minibar, total_laundry, booking_paid, deposit_paid, balance_due, folio_status) "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "SELECT ?, ?, 0, 0, 0, 0, ?, ?, ?, N'Open'";
                //   bắt đầu hoặc tiếp tục danh sách dữ liệu cần SELECT.
                + "SELECT ?, ?, 0, 0, 0, 0, ?, ?, ?, N'Open' "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WHERE NOT EXISTS (SELECT 1 FROM folio WHERE
                //   room_booking_id = ?)'; NOT EXISTS chỉ cho qua khi truy vấn con không tìm thấy
                //   dòng. các cột/alias: room_booking_id là mã của từng phòng đặt.
                + "WHERE NOT EXISTS (SELECT 1 FROM folio WHERE room_booking_id = ?)";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt (roomBookingId) vào tham số ? thứ
            //   1 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, roomBookingId);
            // [M5 3 - GIẢI THÍCH CODE] Gán chi phí gói truyền vào DAO (packageCost) vào tham số ?
            //   thứ 2 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn
            //   bị.
            ps.setBigDecimal(2, packageCost);
            // [M5 3 - GIẢI THÍCH CODE] Gán tiền đặt phòng đã được ghi nhận thanh toán (bookingPaid)
            //   vào tham số ? thứ 3 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(3, bookingPaid);
            // [M5 3 - GIẢI THÍCH CODE] Gán tiền đặt phòng đã được ghi nhận thanh toán (bookingPaid)
            //   vào tham số ? thứ 4 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(4, bookingPaid);
            // [M5 3 - GIẢI THÍCH CODE] Gán số dư còn phải quyết toán (balanceDue) vào tham số ? thứ
            //   5 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(5, balanceDue);
            // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt (roomBookingId) vào tham số ? thứ
            //   6 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(6, roomBookingId);
            // [M5 3 - GIẢI THÍCH CODE] Chạy lệnh ghi rồi trả số dòng bị tác động cho bên gọi;
            //   Service quyết định bước tiếp theo dựa trên kết quả.
            return ps.executeUpdate();
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm openIfAbsent. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước findById của FolioDaoImpl.
     *
     * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    // dịch kiểm tra đúng chữ ký.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: findById(int folioId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int folioId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm findById dùng để đọc folio theo khóa chính để lấy thông tin phục
    //   vụ luồng đang gọi. Đầu vào: folioId là mã hồ sơ chi phí (folio). Chữ ký khai báo kết quả
    //   kiểu Folio.
    public Folio findById(int folioId) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này;
        //   try-with-resources đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối
        //   bên gọi truyền vào.
        try (Connection connection = DbContext.getConnection()) {
            // [M5 3 - GIẢI THÍCH CODE] Gọi findById(connection, folioId) và trả kết quả về bên gọi.
            //   Đây là chuyển sang overload dùng Connection để tái sử dụng phần SQL.
            return findById(connection, folioId);
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findById. Kết quả hoặc ngoại lệ của lần gọi đã
    //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước findById của FolioDaoImpl.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    // dịch kiểm tra đúng chữ ký.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: findById(Connection conn,int folioId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm findById dùng để đọc folio theo khóa chính để lấy thông tin phục
    //   vụ luồng đang gọi. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; folioId là mã hồ
    //   sơ chi phí (folio). Chữ ký khai báo kết quả kiểu Folio.
    public Folio findById(Connection conn, int folioId) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT folio_id, room_booking_id, total_package_cost,
        //   total_extra_spa,'; các cột/alias: folio_id là mã hồ sơ chi phí (folio); room_booking_id
        //   là mã của từng phòng đặt; total_package_cost là tổng chi phí gói nghỉ dưỡng;
        //   total_extra_spa là tổng phí Spa phát sinh.
        String sql = "SELECT folio_id, room_booking_id, total_package_cost, total_extra_spa, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'total_extra_fb, total_minibar, total_laundry,
                //   deposit_paid, balance_due,'; các cột/alias: total_extra_fb là tổng phí ăn uống
                //   phát sinh; total_minibar là tổng phí minibar; total_laundry là tổng phí giặt
                //   ủi; deposit_paid là tiền trả trước đang lưu trong hồ sơ; balance_due là số dư
                //   còn phải quyết toán.
                + "total_extra_fb, total_minibar, total_laundry, deposit_paid, balance_due, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'folio_status, generated_at FROM folio WHERE
                //   folio_id = ?'; các cột/alias: folio_status là trạng thái hồ sơ chi phí;
                //   generated_at là thời điểm lập hồ sơ; folio_id là mã hồ sơ chi phí (folio).
                + "folio_status, generated_at FROM folio WHERE folio_id = ?";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ 1
            //   bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(1, folioId);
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
     * Đọc hồ sơ chi phí theo mã của từng phòng đặt.
     *
     * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByRoomBookingId dùng để đọc folio của đúng phòng đặt để lập
    // hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
    // được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: findByRoomBookingId(int roomBookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByRoomBookingId dùng để đọc folio của đúng phòng đặt để lập
    //   hóa đơn. Đầu vào: roomBookingId là mã của từng phòng đặt. Chữ ký khai báo kết quả kiểu
    //   Folio.
    public Folio findByRoomBookingId(int roomBookingId) throws SQLException {
        // --------------------------------------------------------------------------
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : FolioDaoImpl.java / findByRoomBookingId()
        // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
        // TÌM HÀM    : findByRoomBookingId
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này;
        // try-with-resources đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối
        // bên gọi truyền vào.
        //
        // --------------------------------------------------------------------------
        try (Connection connection = DbContext.getConnection()) {
            // --------------------------------------------------------------------------
            // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
            //
            // ĐANG XEM   : FolioDaoImpl.java / findByRoomBookingId()
            // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
            // TÌM HÀM    : findByRoomBookingId
            // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
            // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên
            // hàm
            // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
            //
            // [M5 3 - GIẢI THÍCH CODE] Gọi findByRoomBookingId(connection, roomBookingId) và trả
            // kết quả về bên gọi. Đây là chuyển sang overload dùng Connection để tái sử dụng phần
            // SQL.
            //
            // --------------------------------------------------------------------------
            return findByRoomBookingId(connection, roomBookingId);
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findByRoomBookingId. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Đọc hồ sơ chi phí theo mã của từng phòng đặt.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * UC21: Hàm service gọi khi bấm Look up invoice. Connection do service quản lý để truy vấn cùng
     * folio, phí và khoản thanh toán.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận Connection và mã phòng từ Service. SQL SELECT có điều kiện room_booking_id = ?;
     * PreparedStatement gán mã phòng vào dấu hỏi rồi executeQuery đọc dữ liệu. Khi có dòng phù hợp,
     * mapRow đưa các cột SQL vào model Folio. Nếu không có hồ sơ, kết quả trả về giúp Service báo
     * lỗi. folioId đọc từ hồ sơ được dùng tiếp để lấy các dòng phí và giao dịch của hóa đơn.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByRoomBookingId dùng để đọc folio của đúng phòng đặt để lập
    // hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
    // được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: findByRoomBookingId(Connection conn,int roomBookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByRoomBookingId dùng để đọc folio của đúng phòng đặt để lập
    //   hóa đơn. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; roomBookingId là mã của từng
    //   phòng đặt. Chữ ký khai báo kết quả kiểu Folio.
    public Folio findByRoomBookingId(Connection conn, int roomBookingId) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findByRoomBookingId(Connection conn,int roomBookingId)
      // ĐẦU VÀO: Connection conn,int roomBookingId.
      // DATABASE: folio. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC đọc
      // cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới;
      // kết quả quay lại Service, không tự gửi sang JSP.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // MỞ FILE : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
      // TÌM HÀM : mapRow
      // CHỌN ĐÚNG THAM SỐ: mapRow(ResultSet rs)
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : complete
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : validateSettlement
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : FolioDaoImpl.java / findByRoomBookingId()
      // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
      // TÌM HÀM    : findByRoomBookingId
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT folio_id, room_booking_id, total_package_cost,
      // total_extra_spa,'; các cột/alias: folio_id là mã hồ sơ chi phí (folio); room_booking_id
      // là mã của từng phòng đặt; total_package_cost là tổng chi phí gói nghỉ dưỡng;
      // total_extra_spa là tổng phí Spa phát sinh.
      //
      // --------------------------------------------------------------------------
        String sql = "SELECT folio_id, room_booking_id, total_package_cost, total_extra_spa, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'total_extra_fb, total_minibar, total_laundry,
                //   deposit_paid, balance_due,'; các cột/alias: total_extra_fb là tổng phí ăn uống
                //   phát sinh; total_minibar là tổng phí minibar; total_laundry là tổng phí giặt
                //   ủi; deposit_paid là tiền trả trước đang lưu trong hồ sơ; balance_due là số dư
                //   còn phải quyết toán.
                + "total_extra_fb, total_minibar, total_laundry, deposit_paid, balance_due, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'folio_status, generated_at FROM folio WHERE
                //   room_booking_id = ?'; các cột/alias: folio_status là trạng thái hồ sơ chi phí;
                //   generated_at là thời điểm lập hồ sơ; room_booking_id là mã của từng phòng đặt.
                + "folio_status, generated_at FROM folio WHERE room_booking_id = ?";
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
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findByRoomBookingId. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Ghi dữ liệu vào bảng qua PreparedStatement và Connection được chọn.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param folio dữ liệu folio dùng trong bước xử lý này
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    // dịch kiểm tra đúng chữ ký.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: insert(Connection conn,Folio folio)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Folio.java
    // TÌM HÀM   : getRoomBookingId()
    // TÌM HÀM   : getTotalPackageCost()
    // TÌM HÀM   : getTotalExtraSpa()
    // TÌM HÀM   : getTotalExtraFb()
    // TÌM HÀM   : getTotalMinibar()
    // TÌM HÀM   : getTotalLaundry()
    // TÌM HÀM   : getDepositPaid()
    // TÌM HÀM   : getBalanceDue()
    // TÌM HÀM   : getFolioStatus()
    // TÌM HÀM   : setFolioId(int folioId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm insert dùng để ghi folio vào database bằng dữ liệu đối tượng
    //   truyền vào. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; folio là đối tượng hồ sơ
    //   chi phí. Chữ ký khai báo kết quả kiểu void.
    public void insert(Connection conn, Folio folio) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'INSERT INTO folio (room_booking_id,
        //   total_package_cost, total_extra_spa,'; các cột/alias: room_booking_id là mã của từng
        //   phòng đặt; total_package_cost là tổng chi phí gói nghỉ dưỡng; total_extra_spa là tổng
        //   phí Spa phát sinh.
        String sql = "INSERT INTO folio (room_booking_id, total_package_cost, total_extra_spa, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'total_extra_fb, total_minibar, total_laundry,
                //   booking_paid, deposit_paid, balance_due,'; các cột/alias: total_extra_fb là
                //   tổng phí ăn uống phát sinh; total_minibar là tổng phí minibar; total_laundry là
                //   tổng phí giặt ủi; booking_paid là tiền đặt phòng đã được ghi nhận thanh toán;
                //   deposit_paid là tiền trả trước đang lưu trong hồ sơ.
                + "total_extra_fb, total_minibar, total_laundry, booking_paid, deposit_paid, balance_due, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'folio_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?,
                //   ?, ?)'; các cột/alias: folio_status là trạng thái hồ sơ chi phí.
                + "folio_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. Yêu cầu JDBC trả
        //   mã tự tăng sau INSERT. try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt đọc qua folio.getRoomBookingId()
            //   vào tham số ? thứ 1 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang
            //   chuẩn bị.
            ps.setInt(1, folio.getRoomBookingId());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng chi phí gói nghỉ dưỡng đọc qua
            //   folio.getTotalPackageCost() vào tham số ? thứ 2 bằng ps.setBigDecimal. Thứ tự phải
            //   khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(2, folio.getTotalPackageCost());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí Spa phát sinh đọc qua folio.getTotalExtraSpa()
            //   vào tham số ? thứ 3 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(3, folio.getTotalExtraSpa());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí ăn uống phát sinh đọc qua
            //   folio.getTotalExtraFb() vào tham số ? thứ 4 bằng ps.setBigDecimal. Thứ tự phải khớp
            //   các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(4, folio.getTotalExtraFb());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí minibar đọc qua folio.getTotalMinibar() vào
            //   tham số ? thứ 5 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(5, folio.getTotalMinibar());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí giặt ủi đọc qua folio.getTotalLaundry() vào
            //   tham số ? thứ 6 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(6, folio.getTotalLaundry());
            // [M5 3 - GIẢI THÍCH CODE] Gán tiền trả trước đang lưu trong hồ sơ đọc qua
            //   folio.getDepositPaid() vào tham số ? thứ 7 bằng ps.setBigDecimal. Thứ tự phải khớp
            //   các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(7, folio.getDepositPaid());
            // [M5 3 - GIẢI THÍCH CODE] Gán tiền trả trước đang lưu trong hồ sơ đọc qua
            //   folio.getDepositPaid() vào tham số ? thứ 8 bằng ps.setBigDecimal. Thứ tự phải khớp
            //   các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(8, folio.getDepositPaid());
            // [M5 3 - GIẢI THÍCH CODE] Gán số dư còn phải quyết toán đọc qua folio.getBalanceDue()
            //   vào tham số ? thứ 9 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(9, folio.getBalanceDue());
            // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi giá trị lưu trong database chuyển từ trạng thái hồ
            //   sơ chi phí đọc qua folio.getFolioStatus() vào tham số ? thứ 10 bằng ps.setString.
            //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setString(10, folio.getFolioStatus().getDbValue());
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh
            //   bằng SQLException với thông báo "Folio was not inserted.". Nếu sai, bỏ qua nhánh
            //   này và tiếp tục theo code bên dưới.
            if (ps.executeUpdate() != 1) {
                // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SQLException với thông báo "Folio was
                //   not inserted.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
                //   nhánh này không chạy.
                throw new SQLException("Folio was not inserted.");
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
            // [M5 3 - GIẢI THÍCH CODE] Đọc ResultSet chứa khóa tự tăng của lệnh INSERT vừa chạy;
            //   try-with-resources đóng ResultSet sau khi đọc xong.
            try (ResultSet rs = ps.getGeneratedKeys()) {
                // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp
                //   tục theo code bên dưới.
                if (rs.next()) {
                    // [M5 3 - GIẢI THÍCH CODE] Gán cột 1 của dòng SQL hiện tại đọc bằng getInt vào
                    //   mã hồ sơ chi phí (folio) của đối tượng folio qua setFolioId. Giá trị này
                    //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
                    //   trang.
                    folio.setFolioId(rs.getInt(1));
                // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
                }
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm insert. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Lưu các trường của đối tượng vào bản ghi được xác định trong SQL.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param folio dữ liệu folio dùng trong bước xử lý này
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    // dịch kiểm tra đúng chữ ký.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: update(Connection conn,Folio folio)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Folio.java
    // TÌM HÀM   : getTotalPackageCost()
    // TÌM HÀM   : getTotalExtraSpa()
    // TÌM HÀM   : getTotalExtraFb()
    // TÌM HÀM   : getTotalMinibar()
    // TÌM HÀM   : getTotalLaundry()
    // TÌM HÀM   : getDepositPaid()
    // TÌM HÀM   : getBalanceDue()
    // TÌM HÀM   : getFolioStatus()
    // TÌM HÀM   : getFolioId()
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm update dùng để cập nhật bản ghi folio bằng dữ liệu đối tượng
    //   truyền vào. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; folio là đối tượng hồ sơ
    //   chi phí. Chữ ký khai báo kết quả kiểu void.
    public void update(Connection conn, Folio folio) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: update(Connection conn,Folio folio)
      // ĐẦU VÀO: Connection conn,Folio folio.
      // DATABASE: folio. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng; getGeneratedKeys, nếu
      // có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào thuộc transaction của
      // Service; DAO không tự commit toàn bộ nghiệp vụ.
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
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : finalizeInvoice
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : FolioDaoImpl.java / update()
      // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
      // TÌM HÀM    : update
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'UPDATE folio SET total_package_cost = ?,
      // total_extra_spa = ?,'; các cột/alias: total_package_cost là tổng chi phí gói nghỉ
      // dưỡng; total_extra_spa là tổng phí Spa phát sinh.
      //
      // --------------------------------------------------------------------------
        String sql = "UPDATE folio SET total_package_cost = ?, total_extra_spa = ?, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'total_extra_fb = ?, total_minibar = ?,
                //   total_laundry = ?, deposit_paid = ?,'; các cột/alias: total_extra_fb là tổng
                //   phí ăn uống phát sinh; total_minibar là tổng phí minibar; total_laundry là tổng
                //   phí giặt ủi; deposit_paid là tiền trả trước đang lưu trong hồ sơ.
                + "total_extra_fb = ?, total_minibar = ?, total_laundry = ?, deposit_paid = ?, "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'balance_due = ?, folio_status = ? WHERE
                //   folio_id = ?'; các cột/alias: balance_due là số dư còn phải quyết toán;
                //   folio_status là trạng thái hồ sơ chi phí; folio_id là mã hồ sơ chi phí (folio).
                + "balance_due = ?, folio_status = ? WHERE folio_id = ?";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng chi phí gói nghỉ dưỡng đọc qua
            //   folio.getTotalPackageCost() vào tham số ? thứ 1 bằng ps.setBigDecimal. Thứ tự phải
            //   khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(1, folio.getTotalPackageCost());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí Spa phát sinh đọc qua folio.getTotalExtraSpa()
            //   vào tham số ? thứ 2 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(2, folio.getTotalExtraSpa());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí ăn uống phát sinh đọc qua
            //   folio.getTotalExtraFb() vào tham số ? thứ 3 bằng ps.setBigDecimal. Thứ tự phải khớp
            //   các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(3, folio.getTotalExtraFb());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí minibar đọc qua folio.getTotalMinibar() vào
            //   tham số ? thứ 4 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(4, folio.getTotalMinibar());
            // [M5 3 - GIẢI THÍCH CODE] Gán tổng phí giặt ủi đọc qua folio.getTotalLaundry() vào
            //   tham số ? thứ 5 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(5, folio.getTotalLaundry());
            // [M5 3 - GIẢI THÍCH CODE] Gán tiền trả trước đang lưu trong hồ sơ đọc qua
            //   folio.getDepositPaid() vào tham số ? thứ 6 bằng ps.setBigDecimal. Thứ tự phải khớp
            //   các dấu ? trong câu SQL đang chuẩn bị.
            ps.setBigDecimal(6, folio.getDepositPaid());
            // [M5 3 - GIẢI THÍCH CODE] Gán số dư còn phải quyết toán đọc qua folio.getBalanceDue()
            //   vào tham số ? thứ 7 bằng ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL
            //   đang chuẩn bị.
            ps.setBigDecimal(7, folio.getBalanceDue());
            // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi giá trị lưu trong database chuyển từ trạng thái hồ
            //   sơ chi phí đọc qua folio.getFolioStatus() vào tham số ? thứ 8 bằng ps.setString.
            //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setString(8, folio.getFolioStatus().getDbValue());
            // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) đọc qua folio.getFolioId() vào
            //   tham số ? thứ 9 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn
            //   bị.
            ps.setInt(9, folio.getFolioId());
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh
            //   bằng SQLException với thông báo "Folio was not updated.". Nếu sai, bỏ qua nhánh này
            //   và tiếp tục theo code bên dưới.
            if (ps.executeUpdate() != 1) {
                // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SQLException với thông báo "Folio was
                //   not updated.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
                //   nhánh này không chạy.
                throw new SQLException("Folio was not updated.");
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm update. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước updateStatus của FolioDaoImpl.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
     * @param newStatus dữ liệu newStatus dùng trong bước xử lý này
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatus dùng để ghi trạng thái mới vào bản ghi được xác
    // định bằng mã truyền vào. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
    // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: updateStatus(Connection conn,int folioId,String newStatus)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatus dùng để ghi trạng thái mới vào bản ghi được xác
    //   định bằng mã truyền vào. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; folioId là
    //   mã hồ sơ chi phí (folio); newStatus là trạng thái mới cần lưu. Chữ ký khai báo kết quả kiểu
    //   void.
    public void updateStatus(Connection conn, int folioId, String newStatus) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateStatus(Connection conn,int folioId,String newStatus)
      // ĐẦU VÀO: Connection conn,int folioId,String newStatus.
      // DATABASE: folio. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng; getGeneratedKeys, nếu
      // có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào thuộc transaction của
      // Service; DAO không tự commit toàn bộ nghiệp vụ.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : reconcilePayment
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : adjustLineItem
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : FolioDaoImpl.java / updateStatus()
      // MỞ FILE    : src/java/com/grandhaven/dao/FolioDao.java
      // TÌM HÀM    : updateStatus
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'UPDATE folio SET folio_status = ? WHERE folio_id = ?';
      // các cột/alias: folio_status là trạng thái hồ sơ chi phí; folio_id là mã hồ sơ chi phí
      // (folio).
      //
      // --------------------------------------------------------------------------
        String sql = "UPDATE folio SET folio_status = ? WHERE folio_id = ?";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán trạng thái mới cần lưu (newStatus) vào tham số ? thứ 1
            //   bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setString(1, newStatus);
            // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ 2
            //   bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            ps.setInt(2, folioId);
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh
            //   bằng SQLException với thông báo "Folio status was not updated.". Nếu sai, bỏ qua
            //   nhánh này và tiếp tục theo code bên dưới.
            if (ps.executeUpdate() != 1) {
                // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SQLException với thông báo "Folio status
                //   was not updated.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
                //   trong nhánh này không chạy.
                throw new SQLException("Folio status was not updated.");
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm updateStatus. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước hasPendingSpaOrders của FolioDaoImpl.
     *
     * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingSpaOrders dùng để kiểm tra phòng còn ca Spa Scheduled
    // hoặc Pending Payment. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
    // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: hasPendingSpaOrders(int roomBookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : hasPendingSpaOrders(Connection conn,int roomBookingId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingSpaOrders dùng để kiểm tra phòng còn ca Spa Scheduled
    //   hoặc Pending Payment. Đầu vào: roomBookingId là mã của từng phòng đặt. Chữ ký khai báo kết
    //   quả kiểu boolean.
    public boolean hasPendingSpaOrders(int roomBookingId) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này;
        //   try-with-resources đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối
        //   bên gọi truyền vào.
        try (Connection connection = DbContext.getConnection()) {
            // [M5 3 - GIẢI THÍCH CODE] Gọi hasPendingSpaOrders(connection, roomBookingId) và trả
            //   kết quả về bên gọi. Đây là chuyển sang overload dùng Connection để tái sử dụng phần
            //   SQL.
            return hasPendingSpaOrders(connection, roomBookingId);
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm hasPendingSpaOrders. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước hasPendingSpaOrders của FolioDaoImpl.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * BR-02: Trả về có hay không ca Spa Scheduled hoặc Pending Payment của đúng phòng đang
     * checkout.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingSpaOrders dùng để kiểm tra phòng còn ca Spa Scheduled
    // hoặc Pending Payment. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
    // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: hasPendingSpaOrders(Connection conn,int roomBookingId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingSpaOrders dùng để kiểm tra phòng còn ca Spa Scheduled
    //   hoặc Pending Payment. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; roomBookingId
    //   là mã của từng phòng đặt. Chữ ký khai báo kết quả kiểu boolean.
    public boolean hasPendingSpaOrders(Connection conn, int roomBookingId) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: hasPendingSpaOrders(Connection conn,int roomBookingId)
      // ĐẦU VÀO: Connection conn,int roomBookingId.
      // DATABASE: spa_session. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC
      // đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên
      // dưới; kết quả quay lại Service, không tự gửi sang JSP.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT COUNT(*) FROM spa_session WHERE room_booking_id
      // = ?'; COUNT(*) đếm các dòng thỏa điều kiện. các cột/alias: room_booking_id là mã của
      // từng phòng đặt.
      //
      // --------------------------------------------------------------------------
        String sql = "SELECT COUNT(*) FROM spa_session WHERE room_booking_id = ? "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "AND session_status IN (N'Scheduled', N'Pending
                //   Payment')"; ca Spa Scheduled hoặc Pending Payment làm phòng còn vướng điều kiện
                //   checkout. các cột/alias: session_status là trạng thái ca Spa.
                + "AND session_status IN (N'Scheduled', N'Pending Payment')";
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
                // [M5 3 - GIẢI THÍCH CODE] Trả true khi đọc được dòng COUNT và số đếm lớn hơn 0;
                //   nghĩa là còn dịch vụ vướng. Không có dòng hoặc số đếm 0 thì false.
                return rs.next() && rs.getInt(1) > 0;
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm hasPendingSpaOrders. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước hasPendingFbOrders của FolioDaoImpl.
     *
     * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingFbOrders dùng để kiểm tra phòng còn đơn ăn uống chưa
    // đủ điều kiện hoàn tất checkout. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
    // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: hasPendingFbOrders(int roomBookingId)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : hasPendingFbOrders(Connection conn,int roomBookingId)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingFbOrders dùng để kiểm tra phòng còn đơn ăn uống chưa
    //   đủ điều kiện hoàn tất checkout. Đầu vào: roomBookingId là mã của từng phòng đặt. Chữ ký
    //   khai báo kết quả kiểu boolean.
    public boolean hasPendingFbOrders(int roomBookingId) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này;
        //   try-with-resources đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối
        //   bên gọi truyền vào.
        try (Connection connection = DbContext.getConnection()) {
            // [M5 3 - GIẢI THÍCH CODE] Gọi hasPendingFbOrders(connection, roomBookingId) và trả kết
            //   quả về bên gọi. Đây là chuyển sang overload dùng Connection để tái sử dụng phần
            //   SQL.
            return hasPendingFbOrders(connection, roomBookingId);
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm hasPendingFbOrders. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước hasPendingFbOrders của FolioDaoImpl.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * BR-02: Kiểm tra đơn F&amp;B ngoài gói còn mở của phòng. Trạng thái đã giao hoặc đã hủy không
     * chặn checkout.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingFbOrders dùng để kiểm tra phòng còn đơn ăn uống chưa
    // đủ điều kiện hoàn tất checkout. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
    // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: hasPendingFbOrders(Connection conn,int roomBookingId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingFbOrders dùng để kiểm tra phòng còn đơn ăn uống chưa
    //   đủ điều kiện hoàn tất checkout. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
    //   roomBookingId là mã của từng phòng đặt. Chữ ký khai báo kết quả kiểu boolean.
    public boolean hasPendingFbOrders(Connection conn, int roomBookingId) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: hasPendingFbOrders(Connection conn,int roomBookingId)
      // ĐẦU VÀO: Connection conn,int roomBookingId.
      // DATABASE: extra_fb_order. executeQuery trả ResultSet. rs.next() xác định có dòng; getter
      // JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên
      // dưới; kết quả quay lại Service, không tự gửi sang JSP.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT COUNT(*) FROM extra_fb_order WHERE
      // room_booking_id = ?'; COUNT(*) đếm các dòng thỏa điều kiện. các cột/alias:
      // room_booking_id là mã của từng phòng đặt.
      //
      // --------------------------------------------------------------------------
        String sql = "SELECT COUNT(*) FROM extra_fb_order WHERE room_booking_id = ? "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "AND order_status IN (N'Pending Payment',
                //   N'Ordered', N'Preparing', N'Ready for Delivery')"; đơn F&B đang chờ hoặc đang
                //   phục vụ làm phòng còn vướng checkout. các cột/alias: order_status là trạng thái
                //   đơn ăn uống.
                + "AND order_status IN (N'Pending Payment', N'Ordered', N'Preparing', N'Ready for Delivery')";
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
                // [M5 3 - GIẢI THÍCH CODE] Trả true khi đọc được dòng COUNT và số đếm lớn hơn 0;
                //   nghĩa là còn dịch vụ vướng. Không có dòng hoặc số đếm 0 thì false.
                return rs.next() && rs.getInt(1) > 0;
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm hasPendingFbOrders. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Ánh xạ các cột của dòng SQL hiện tại sang đối tượng Java.
     *
     * @param rs dữ liệu rs dùng trong bước xử lý này
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm mapRow dùng để ánh xạ dòng ResultSet hiện tại thành đối tượng
    // Folio để trả về tầng gọi. Đầu vào: rs là rs. Chữ ký khai báo kết quả kiểu Folio.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: mapRow(ResultSet rs)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Folio.java
    // TÌM HÀM   : setFolioId(int folioId)
    // TÌM HÀM   : setRoomBookingId(int roomBookingId)
    // TÌM HÀM   : setTotalPackageCost(BigDecimal totalPackageCost)
    // TÌM HÀM   : setTotalExtraSpa(BigDecimal totalExtraSpa)
    // TÌM HÀM   : setTotalExtraFb(BigDecimal totalExtraFb)
    // TÌM HÀM   : setTotalMinibar(BigDecimal totalMinibar)
    // TÌM HÀM   : setTotalLaundry(BigDecimal totalLaundry)
    // TÌM HÀM   : setDepositPaid(BigDecimal depositPaid)
    // TÌM HÀM   : setBalanceDue(BigDecimal balanceDue)
    // TÌM HÀM   : setFolioStatus(FolioStatus folioStatus)
    // TÌM HÀM   : setGeneratedAt(LocalDateTime generatedAt)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int folioId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : findByRoomBookingId(Connection conn,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    private Folio mapRow(ResultSet rs) throws SQLException {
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
      // KẾT QUẢ TRONG RAM: Folio. Getter/setter nối cột SQL với trường Java; chưa phải frontend.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // [M5 3 - GIẢI THÍCH CODE] Tạo Folio mới và giữ trong biến folio. Đối tượng ban đầu chưa
      // chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
      //
      // --------------------------------------------------------------------------
        Folio folio = new Folio();
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "folio_id" của dòng SQL hiện tại (mã hồ sơ chi phí
        //   (folio)) đọc bằng getInt vào mã hồ sơ chi phí (folio) của đối tượng folio qua
        //   setFolioId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
        //   hay chuyển trang.
        folio.setFolioId(rs.getInt("folio_id"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "room_booking_id" của dòng SQL hiện tại (mã của từng
        //   phòng đặt) đọc bằng getInt vào mã của từng phòng đặt của đối tượng folio qua
        //   setRoomBookingId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
        //   SQL hay chuyển trang.
        folio.setRoomBookingId(rs.getInt("room_booking_id"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "total_package_cost" của dòng SQL hiện tại (tổng chi phí
        //   gói nghỉ dưỡng) đọc bằng getBigDecimal vào tổng chi phí gói nghỉ dưỡng của đối tượng
        //   folio qua setTotalPackageCost. Giá trị này được các bước sau đọc lại qua getter; setter
        //   chưa tự lưu SQL hay chuyển trang.
        folio.setTotalPackageCost(rs.getBigDecimal("total_package_cost"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "total_extra_spa" của dòng SQL hiện tại (tổng phí Spa
        //   phát sinh) đọc bằng getBigDecimal vào tổng phí Spa phát sinh của đối tượng folio qua
        //   setTotalExtraSpa. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
        //   SQL hay chuyển trang.
        folio.setTotalExtraSpa(rs.getBigDecimal("total_extra_spa"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "total_extra_fb" của dòng SQL hiện tại (tổng phí ăn uống
        //   phát sinh) đọc bằng getBigDecimal vào tổng phí ăn uống phát sinh của đối tượng folio
        //   qua setTotalExtraFb. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự
        //   lưu SQL hay chuyển trang.
        folio.setTotalExtraFb(rs.getBigDecimal("total_extra_fb"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "total_minibar" của dòng SQL hiện tại (tổng phí minibar)
        //   đọc bằng getBigDecimal vào tổng phí minibar của đối tượng folio qua setTotalMinibar.
        //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
        //   trang.
        folio.setTotalMinibar(rs.getBigDecimal("total_minibar"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "total_laundry" của dòng SQL hiện tại (tổng phí giặt ủi)
        //   đọc bằng getBigDecimal vào tổng phí giặt ủi của đối tượng folio qua setTotalLaundry.
        //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
        //   trang.
        folio.setTotalLaundry(rs.getBigDecimal("total_laundry"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "deposit_paid" của dòng SQL hiện tại (tiền trả trước
        //   đang lưu trong hồ sơ) đọc bằng getBigDecimal vào tiền trả trước đang lưu trong hồ sơ
        //   của đối tượng folio qua setDepositPaid. Giá trị này được các bước sau đọc lại qua
        //   getter; setter chưa tự lưu SQL hay chuyển trang.
        folio.setDepositPaid(rs.getBigDecimal("deposit_paid"));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột "balance_due" của dòng SQL hiện tại (số dư còn phải
        //   quyết toán) đọc bằng getBigDecimal vào số dư còn phải quyết toán của đối tượng folio
        //   qua setBalanceDue. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
        //   SQL hay chuyển trang.
        folio.setBalanceDue(rs.getBigDecimal("balance_due"));
        // [M5 3 - GIẢI THÍCH CODE] Gán enum FolioStatus chuyển từ cột "folio_status" của dòng SQL
        //   hiện tại (trạng thái hồ sơ chi phí) đọc bằng getString để Java so sánh bằng trạng thái
        //   chuẩn vào trạng thái hồ sơ chi phí của đối tượng folio qua setFolioStatus. Giá trị này
        //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        folio.setFolioStatus(FolioStatus.fromDbValue(rs.getString("folio_status")));
        // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột "generated_at" trong dòng ResultSet hiện tại
        //   (thời điểm lập hồ sơ) đọc bằng getTimestamp vào biến generatedAt (thời điểm lập hồ sơ).
        //   Giá trị được dùng bởi các dòng xử lý tiếp theo.
        java.sql.Timestamp generatedAt = rs.getTimestamp("generated_at");
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra thời điểm lập hồ sơ (generatedAt) đã có dữ liệu (khác
        //   null).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (generatedAt != null) {
            // [M5 3 - GIẢI THÍCH CODE] Gán generatedAt.toLocalDateTime() vào thời điểm lập hồ sơ
            //   của đối tượng folio qua setGeneratedAt. Giá trị này được các bước sau đọc lại qua
            //   getter; setter chưa tự lưu SQL hay chuyển trang.
            folio.setGeneratedAt(generatedAt.toLocalDateTime());
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
        // [M5 3 - GIẢI THÍCH CODE] Trả đối tượng hồ sơ chi phí đang giữ trong folio cho bên gọi.
        //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
        //   liệu trả về để dựng phản hồi.
        return folio;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm mapRow. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Thực hiện bước findOpenByRoomBookingForUpdate của FolioDaoImpl.
     *
     * @param conn kết nối dùng chung với transaction hiện tại
     * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     * @return dữ liệu hoặc kết quả chuyển cho bước gọi
     * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm findOpenByRoomBookingForUpdate dùng để lấy và khóa folio Open để
    // cập nhật phí trong cùng transaction. Đọc các tham số để xác định dữ liệu đầu vào; các dòng
    // bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // HÀM HIỆN TẠI: findOpenByRoomBookingForUpdate(Connection conn,int roomBookingId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm findOpenByRoomBookingForUpdate dùng để lấy và khóa folio Open để
    //   cập nhật phí trong cùng transaction. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
    //   roomBookingId là mã của từng phòng đặt. Chữ ký khai báo kết quả kiểu Integer.
    public Integer findOpenByRoomBookingForUpdate(Connection conn, int roomBookingId) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT f.folio_id FROM folio f WITH (UPDLOCK,
        //   HOLDLOCK, ROWLOCK)'; đọc kèm khóa cập nhật/khóa giữ trong transaction để phối hợp truy
        //   cập đồng thời. các cột/alias: folio_id là mã hồ sơ chi phí (folio).
        String sql = "SELECT f.folio_id FROM folio f WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                   // [M5 3 - GIẢI THÍCH CODE] Phần SQL "WHERE f.room_booking_id = ? AND
                   //   f.folio_status = N'Open'"; các cột/alias: room_booking_id là mã của từng
                   //   phòng đặt; folio_status là trạng thái hồ sơ chi phí.
                   + "WHERE f.room_booking_id = ? AND f.folio_status = N'Open'";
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
                // [M5 3 - GIẢI THÍCH CODE] Đọc dòng đầu: có dữ liệu thì trả rs.getInt(1), không có
                //   thì trả null. Dấu ? : là toán tử chọn một trong hai kết quả.
                return rs.next() ? rs.getInt(1) : null;
            // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng
            //   tự động.
            }
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findOpenByRoomBookingForUpdate. Kết quả hoặc
    //   ngoại lệ của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm
    //   này.
    }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp FolioDaoImpl.
}
