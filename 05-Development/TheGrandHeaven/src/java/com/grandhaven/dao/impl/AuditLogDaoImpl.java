/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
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
 * FILE       : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm insert; countRecentEvents.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.dao.impl;

import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.model.AuditLog;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Lớp truy cập bảng nhật ký audit_log trên SQL Server.
 *
 * Layer: DAO
 * Module: 1, 6
 * UC: UC26, UC27, UC29
 * BR: Data BR #11, #14
 * @author The Grand Haven Team
 */
public class AuditLogDaoImpl implements AuditLogDao {

    /**
     * Ghi audit_log vào database bằng dữ liệu đối tượng truyền vào.
     * @param auditLog đối tượng nhật ký chứa tài khoản, thao tác, đối tượng và chi tiết
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    // dịch kiểm tra đúng chữ ký.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // HÀM HIỆN TẠI: insert(AuditLog auditLog)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm insert dùng để ghi audit_log vào database bằng dữ liệu đối tượng
    //   truyền vào. Đầu vào: auditLog là đối tượng nhật ký chứa tài khoản, thao tác, đối tượng và
    //   chi tiết. Chữ ký khai báo kết quả kiểu void.
    public void insert(AuditLog auditLog) throws SQLException {
        // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này;
        //   try-with-resources đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối
        //   bên gọi truyền vào.
        try (Connection connection = DbContext.getConnection()) {
            // [M5 3 - GIẢI THÍCH CODE] Gọi insert(connection, auditLog) để chuyển sang overload
            //   nhận Connection; dữ liệu dùng cùng kết nối trong khối hiện tại.
            insert(connection, auditLog);
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm insert. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    /**
     * Ghi audit_log vào database bằng dữ liệu đối tượng truyền vào.
     * @param connection kết nối JDBC dùng trong thao tác hiện tại
     * @param auditLog đối tượng nhật ký chứa tài khoản, thao tác, đối tượng và chi tiết
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên
    // dịch kiểm tra đúng chữ ký.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // HÀM HIỆN TẠI: insert(Connection connection,AuditLog auditLog)
    // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
    // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/AuditLog.java
    // TÌM HÀM   : getAccountId()
    // TÌM HÀM   : getAction()
    // TÌM HÀM   : getEntityAffected()
    // TÌM HÀM   : getTimestamp()
    // TÌM HÀM   : getDetails()
    // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
    // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
    // khác.
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
    // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
    //
    // --------------------------------------------------------------------------
    @Override
    // [M5 3 - GIẢI THÍCH CODE] Hàm insert dùng để ghi audit_log vào database bằng dữ liệu đối tượng
    //   truyền vào. Đầu vào: connection là kết nối JDBC dùng trong thao tác hiện tại; auditLog là
    //   đối tượng nhật ký chứa tài khoản, thao tác, đối tượng và chi tiết. Chữ ký khai báo kết quả
    //   kiểu void.
    public void insert(Connection connection, AuditLog auditLog) throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: insert(Connection connection,AuditLog auditLog)
      // ĐẦU VÀO: Connection connection,AuditLog auditLog.
      // DATABASE: audit_log. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng; getGeneratedKeys,
      // nếu có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào thuộc transaction
      // của Service; DAO không tự commit toàn bộ nghiệp vụ.
      // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
      // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : notifyGuest
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : audit
      // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước
      // gì.
      //
      // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'INSERT INTO audit_log (account_id, action,
      // entity_affected, timestamp, details)'; các cột/alias: audit_log là đối tượng nhật ký
      // chứa tài khoản, thao tác, đối tượng và chi tiết; account_id là mã tài khoản;
      // entity_affected là đối tượng dữ liệu chịu tác động.
      //
      // --------------------------------------------------------------------------
        String sql = "INSERT INTO audit_log (account_id, action, entity_affected, timestamp, details) "
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'VALUES (?, ?, ?, ?, ?)'; các dấu ? nhận dữ
                //   liệu qua PreparedStatement theo đúng thứ tự cột.
                + "VALUES (?, ?, ?, ?, ?)";
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        //   try-with-resources tự đóng statement khi rời khối.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản đọc qua auditLog.getAccountId() vào tham số
            //   ? thứ 1 bằng statement.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn
            //   bị.
            statement.setInt(1, auditLog.getAccountId());
            // [M5 3 - GIẢI THÍCH CODE] Gán loại thao tác trong nhật ký đọc qua auditLog.getAction()
            //   vào tham số ? thứ 2 bằng statement.setString. Thứ tự phải khớp các dấu ? trong câu
            //   SQL đang chuẩn bị.
            statement.setString(2, auditLog.getAction());
            // [M5 3 - GIẢI THÍCH CODE] Gán đối tượng dữ liệu chịu tác động đọc qua
            //   auditLog.getEntityAffected() vào tham số ? thứ 3 bằng statement.setString. Thứ tự
            //   phải khớp các dấu ? trong câu SQL đang chuẩn bị.
            statement.setString(3, auditLog.getEntityAffected());
            // [M5 3 - GIẢI THÍCH CODE] Kiểm tra thời điểm ghi nhật ký đọc từ auditLog bằng
            //   getTimestamp() chưa có dữ liệu (null).  Nếu sai, chạy nhánh else: {
            //   statement.setTimestamp(4, Timestamp.valueOf(auditLog.getTimestamp())); }.
            if (auditLog.getTimestamp() == null) {
                // [M5 3 - GIẢI THÍCH CODE] Gán NULL SQL vào dấu ? thứ 4; java.sql.Types.TIMESTAMP
                //   chỉ định kiểu JDBC của giá trị NULL, không phải dữ liệu thời gian thực tế.
                statement.setNull(4, java.sql.Types.TIMESTAMP);
            // [M5 3 - GIẢI THÍCH CODE] Kết thúc nhánh if và mở nhánh else; nhánh này chạy khi điều
            //   kiện if không thỏa.
            } else {
                // [M5 3 - GIẢI THÍCH CODE] Gán Timestamp JDBC chuyển từ auditLog.getTimestamp() vào
                //   tham số ? thứ 4 bằng statement.setTimestamp. Thứ tự phải khớp các dấu ? trong
                //   câu SQL đang chuẩn bị.
                statement.setTimestamp(4, Timestamp.valueOf(auditLog.getTimestamp()));
            // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
            }
            // [M5 3 - GIẢI THÍCH CODE] Gán chi tiết thao tác đọc qua auditLog.getDetails() vào tham
            //   số ? thứ 5 bằng statement.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang
            //   chuẩn bị.
            statement.setString(5, auditLog.getDetails());
            // [M5 3 - GIẢI THÍCH CODE] Thực thi INSERT/UPDATE/DELETE đã chuẩn bị với các tham số
            //   vừa gán. Dòng này không chứa lệnh commit; việc commit phụ thuộc cấu hình Connection
            //   và transaction của tầng gọi.
            statement.executeUpdate();
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
        //   động.
        }
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm insert. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // HÀM HIỆN TẠI: countRecentEvents(Connection connection,int accountId,String entity,String event,LocalDateTime since)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    @Override
    public int countRecentEvents(Connection connection, int accountId, String entity,
            String event, LocalDateTime since) throws SQLException {
        String sql = "SELECT COUNT(*) FROM audit_log WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE account_id = ? AND entity_affected = ? AND action = N'UPDATE' "
                + "AND [timestamp] >= ? AND details LIKE ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, accountId);
            statement.setString(2, entity);
            statement.setTimestamp(3, Timestamp.valueOf(since));
            statement.setString(4, "%\"event\":\"" + event + "\"%");
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }
}
