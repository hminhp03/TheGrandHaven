/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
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
 * FILE       : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm requireRole; lockRoom; findGuestProfile.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt CheckoutDaoImpl vào com.grandhaven.dao.impl, để Java nhận diện đúng
//   tên đầy đủ và tầng chứa lớp.
package com.grandhaven.dao.impl;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dao.CheckoutDao để dùng kiểu dữ liệu hoặc hợp đồng
//   CheckoutDao trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dao.CheckoutDao;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dto.request.PaymentRequest để dùng kiểu dữ liệu
//   hoặc hợp đồng PaymentRequest trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dto.request.PaymentRequest;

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

// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDateTime để mang thời điểm có ngày và giờ.
import java.time.LocalDateTime;

/**
 * CheckoutDaoImpl thực hiện truy vấn và ghi dữ liệu theo hợp đồng DAO.
 *
 * <p>Layer: DAO
 *
 * <p>Module: 5
 *
 * <p>UC: UC21, UC22, UC23, UC24, UC25
 *
 * <p>BR: BR-02, BR-03
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : CheckoutDaoImpl.java
 * MỞ FILE    : src/java/com/grandhaven/model/FolioLineItem.java
 * TÌM HÀM    : getAmount
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Chỉ trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : CheckoutDaoImpl.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
 * TÌM HÀM    : adjustLineItem
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp CheckoutDaoImpl triển khai các thao tác DAO; Service gọi
//   qua interface tương ứng.
public class CheckoutDaoImpl implements CheckoutDao {

  /**
   * Kiểm tra tài khoản active và vai trò được phép bằng truy vấn SQL.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21: Khi được hỏi sửa phí, mở updateLineItem để chỉ UPDATE theo cả Folio ID và Line Item ID.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Khi được hỏi kết quả thanh toán, mở findGatewayPayment hoặc findFinalPayment để chỉ cách
   * tìm attempt theo tham chiếu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: Khi được hỏi đã trả hết phòng chưa, mở findCheckoutTime và giải thích HAVING đối chiếu số
   * phòng đã trả với tổng phòng.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param accountId mã tài khoản thực hiện thao tác
   * @param role dữ liệu role dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // [M5 3 - GIẢI THÍCH CODE] Hàm requireRole dùng để kiểm tra tài khoản đang hoạt động và có vai
  //   trò được phép thực hiện thao tác. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  //   dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm requireRole dùng để kiểm tra tài khoản đang hoạt động và có vai
  //   trò được phép thực hiện thao tác. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
  //   accountId là mã tài khoản; role là vai trò cần kiểm tra. Chữ ký khai báo kết quả kiểu void.
  public void requireRole(Connection conn, int accountId, String role) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: requireRole(Connection conn,int accountId,String role)
    // ĐẦU VÀO: Connection conn,int accountId,String role.
    // DATABASE: account, account_role. executeQuery trả ResultSet. rs.next() xác định có dòng;
    // getter JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của
    // nhánh bên dưới; kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : notifyGuest
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : transaction
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT 1 FROM account a JOIN account_role ar ON
        //   ar.account_id=a.account_id JOIN [role] r'; các cột/alias: account_id là mã tài khoản.
        "SELECT 1 FROM account a JOIN account_role ar ON ar.account_id=a.account_id JOIN [role] r"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'ON r.role_id=ar.role_id WHERE a.account_id=? AND
            //   a.is_active=1'; các cột/alias: account_id là mã tài khoản; is_active là cờ tài
            //   khoản đang hoạt động.
            + " ON r.role_id=ar.role_id WHERE a.account_id=? AND a.is_active=1"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'AND (r.role_name=? OR (r.role_name=? AND ?=?))';
            //   các cột/alias: role_name là tên vai trò.
            + " AND (r.role_name=? OR (r.role_name=? AND ?=?))";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản (accountId) vào tham số ? thứ 1 bằng ps.setInt.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, accountId);
      // [M5 3 - GIẢI THÍCH CODE] Gán vai trò cần kiểm tra (role) vào tham số ? thứ 2 bằng
      //   ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(2, role);
      // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi "Admin" vào tham số ? thứ 3 bằng ps.setString. Thứ tự
      //   phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(3, "Admin");
      // [M5 3 - GIẢI THÍCH CODE] Gán vai trò cần kiểm tra (role) vào tham số ? thứ 4 bằng
      //   ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(4, role);
      // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi "Receptionist" vào tham số ? thứ 5 bằng ps.setString.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(5, "Receptionist");
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện rs.next(). Nếu đúng, dừng nhánh
        //   bằng SecurityException với thông báo "Bạn không có quyền thực hiện thao tác này.". Nếu
        //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (!rs.next()) throw new SecurityException("Bạn không có quyền thực hiện thao tác này.");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm requireRole. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Khóa dữ liệu phòng trong transaction trước khi kiểm tra hoặc ghi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * BR-07: Giữ khóa trên booking, phòng và folio trong transaction để các thao tác quyết toán liên
   * quan đọc trạng thái nhất quán.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm lockRoom dùng để đọc và khóa booking, phòng đặt và folio để phối
  // hợp các thao tác checkout trong transaction. Đọc các tham số để xác định dữ liệu đầu vào; các
  // dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: lockRoom(Connection conn,int roomBookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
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
  // [M5 3 - GIẢI THÍCH CODE] Hàm lockRoom dùng để đọc và khóa booking, phòng đặt và folio để phối
  //   hợp các thao tác checkout trong transaction. Đầu vào: conn là kết nối JDBC do tầng gọi truyền
  //   vào; roomBookingId là mã của từng phòng đặt. Chữ ký khai báo kết quả kiểu void.
  public void lockRoom(Connection conn, int roomBookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: lockRoom(Connection conn,int roomBookingId)
    // ĐẦU VÀO: Connection conn,int roomBookingId.
    // DATABASE: booking, room_booking, folio. executeQuery trả ResultSet. rs.next() xác định có
    // dòng; getter JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list
    // của nhánh bên dưới; kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : handleVnpayNotification
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutDaoImpl.java / lockRoom()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : lockRoom
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT b.booking_id FROM booking b WITH
        //   (UPDLOCK,HOLDLOCK) JOIN room_booking rb WITH'; đọc kèm khóa cập nhật/khóa giữ trong
        //   transaction để phối hợp truy cập đồng thời. các cột/alias: booking_id là mã lượt đặt
        //   tổng.
        "SELECT b.booking_id FROM booking b WITH (UPDLOCK,HOLDLOCK) JOIN room_booking rb WITH"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL '(UPDLOCK,HOLDLOCK) ON rb.booking_id=b.booking_id
            //   WHERE rb.room_booking_id=?'; đọc kèm khóa cập nhật/khóa giữ trong transaction để
            //   phối hợp truy cập đồng thời. các cột/alias: booking_id là mã lượt đặt tổng;
            //   room_booking_id là mã của từng phòng đặt.
            + " (UPDLOCK,HOLDLOCK) ON rb.booking_id=b.booking_id WHERE rb.room_booking_id=?";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt (roomBookingId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, roomBookingId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện rs.next(). Nếu đúng, dừng nhánh
        //   bằng IllegalArgumentException với thông báo "Không tìm thấy phòng đặt.". Nếu sai, bỏ
        //   qua nhánh này và tiếp tục theo code bên dưới.
        if (!rs.next()) throw new IllegalArgumentException("Không tìm thấy phòng đặt.");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Bắt đầu try-with-resources cho PreparedStatement; phần khởi tạo nằm
    //   ở dòng tiếp theo và statement tự đóng khi rời khối.
    try (PreparedStatement ps =
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ câu SQL ở các dòng kế tiếp trên
        //   kết nối hiện tại. Dữ liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú
        //   pháp SQL.
        conn.prepareStatement(
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT folio_id FROM folio WITH (UPDLOCK,HOLDLOCK)
            //   WHERE room_booking_id=?'; đọc kèm khóa cập nhật/khóa giữ trong transaction để phối
            //   hợp truy cập đồng thời. các cột/alias: folio_id là mã hồ sơ chi phí (folio);
            //   room_booking_id là mã của từng phòng đặt.
            "SELECT folio_id FROM folio WITH (UPDLOCK,HOLDLOCK) WHERE room_booking_id=?")) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã của từng phòng đặt (roomBookingId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, roomBookingId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện rs.next(). Nếu đúng, dừng nhánh
        //   bằng IllegalStateException với thông báo "Chưa có folio. Cần hoàn tất check-in tại
        //   Module 2.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (!rs.next())
          // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Chưa có
          //   folio. Cần hoàn tất check-in tại Module 2.". Tầng gọi bắt ngoại lệ để trả lỗi; các
          //   câu lệnh sau throw trong nhánh này không chạy.
          throw new IllegalStateException("Chưa có folio. Cần hoàn tất check-in tại Module 2.");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm lockRoom. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Thực hiện bước findGuestProfile của CheckoutDaoImpl.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param accountId mã tài khoản thực hiện thao tác
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGuestProfile dùng để xác minh booking thuộc tài khoản khách và
  // lấy mã hồ sơ khách đó. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: findGuestProfile(Connection conn,int accountId,int bookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : getReviewByBookingId(int bookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGuestProfile dùng để xác minh booking thuộc tài khoản khách và
  //   lấy mã hồ sơ khách đó. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; accountId là mã
  //   tài khoản; bookingId là mã lượt đặt tổng. Chữ ký khai báo kết quả kiểu int.
  public int findGuestProfile(Connection conn, int accountId, int bookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findGuestProfile(Connection conn,int accountId,int bookingId)
    // ĐẦU VÀO: Connection conn,int accountId,int bookingId.
    // DATABASE: booking, guest_profile. executeQuery trả ResultSet. rs.next() xác định có dòng;
    // getter JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của
    // nhánh bên dưới; kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : getReviewByBookingId
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutDaoImpl.java / findGuestProfile()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : findGuestProfile
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT gp.guest_profile_id FROM booking b JOIN
        //   guest_profile gp ON'; các cột/alias: guest_profile_id là mã hồ sơ khách.
        "SELECT gp.guest_profile_id FROM booking b JOIN guest_profile gp ON"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'gp.guest_profile_id=b.guest_profile_id WHERE
            //   b.booking_id=? AND gp.account_id=?'; các cột/alias: guest_profile_id là mã hồ sơ
            //   khách; booking_id là mã lượt đặt tổng; account_id là mã tài khoản.
            + " gp.guest_profile_id=b.guest_profile_id WHERE b.booking_id=? AND gp.account_id=?";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng (bookingId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản (accountId) vào tham số ? thứ 2 bằng ps.setInt.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(2, accountId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện rs.next(). Nếu đúng, dừng nhánh
        //   bằng SecurityException với thông báo "Bạn không sở hữu đơn đặt phòng này.". Nếu sai, bỏ
        //   qua nhánh này và tiếp tục theo code bên dưới.
        if (!rs.next()) throw new SecurityException("Bạn không sở hữu đơn đặt phòng này.");
        // [M5 3 - GIẢI THÍCH CODE] Trả giá trị cột 1 trong dòng ResultSet hiện tại đọc bằng getInt
        //   về tầng gọi.
        return rs.getInt(1);
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findGuestProfile. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Đọc thời điểm đã trả hết phòng để kiểm tra điều kiện đánh giá.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: Chỉ trả mốc checkout khi các phòng của booking đã trả và có thời điểm trả thực tế.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: Truy vấn chỉ trả mốc checkout khi tất cả phòng của booking đã trả. Service dùng mốc này
   * để kiểm tra hạn review.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findCheckoutTime dùng để lấy thời điểm checkout cuối cùng khi toàn
  // bộ phòng trong booking đã trả. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
  // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: findCheckoutTime(Connection conn,int bookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : notifyGuest(int bookingId,int actorId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findCheckoutTime dùng để lấy thời điểm checkout cuối cùng khi toàn
  //   bộ phòng trong booking đã trả. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
  //   bookingId là mã lượt đặt tổng. Chữ ký khai báo kết quả kiểu LocalDateTime.
  public LocalDateTime findCheckoutTime(Connection conn, int bookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findCheckoutTime(Connection conn,int bookingId)
    // ĐẦU VÀO: Connection conn,int bookingId.
    // DATABASE: room_booking. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC
    // đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới;
    // kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : notifyGuest
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutDaoImpl.java / findCheckoutTime()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : findCheckoutTime
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT MAX(check_out_actual) FROM room_booking WHERE
        //   booking_id=? HAVING COUNT(*)=SUM(CASE'; COUNT(*) đếm các dòng thỏa điều kiện. SUM cộng
        //   các giá trị hoặc các cờ 0/1 trong nhóm. các cột/alias: check_out_actual là thời điểm
        //   trả phòng thực tế; booking_id là mã lượt đặt tổng.
        "SELECT MAX(check_out_actual) FROM room_booking WHERE booking_id=? HAVING COUNT(*)=SUM(CASE"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "WHEN status=N'Checked-Out' AND check_out_actual IS
            //   NOT NULL THEN 1 ELSE 0 END)"; các cột/alias: check_out_actual là thời điểm trả
            //   phòng thực tế.
            + " WHEN status=N'Checked-Out' AND check_out_actual IS NOT NULL THEN 1 ELSE 0 END)";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng (bookingId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Đọc dòng đầu: có dữ liệu thì trả rs.getObject(1,
        //   LocalDateTime.class), không có thì trả null. Dấu ? : là toán tử chọn một trong hai kết
        //   quả.
        return rs.next() ? rs.getObject(1, LocalDateTime.class) : null;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findCheckoutTime. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Thực hiện bước finishBooking của CheckoutDaoImpl.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Chỉ chuyển booking tổng sang Checked-Out khi không còn phòng nào chưa trả.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: UPDATE booking tổng khi tất cả phòng đã Checked-Out. Kết quả true cho biết lần checkout
   * này vừa đóng booking.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm finishBooking dùng để chuyển booking tổng sang Checked-Out khi
  // không còn phòng chưa trả. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: finishBooking(Connection conn,int bookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm finishBooking dùng để chuyển booking tổng sang Checked-Out khi
  //   không còn phòng chưa trả. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; bookingId là
  //   mã lượt đặt tổng. Chữ ký khai báo kết quả kiểu boolean.
  public boolean finishBooking(Connection conn, int bookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: finishBooking(Connection conn,int bookingId)
    // ĐẦU VÀO: Connection conn,int bookingId.
    // DATABASE: booking, room_booking. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng;
    // getGeneratedKeys, nếu có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào
    // thuộc transaction của Service; DAO không tự commit toàn bộ nghiệp vụ.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : complete
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutDaoImpl.java / finishBooking()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : finishBooking
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL "UPDATE booking SET booking_status=N'Checked-Out' WHERE
        //   booking_id=? AND"; các cột/alias: booking_status là trạng thái lượt đặt tổng;
        //   booking_id là mã lượt đặt tổng.
        "UPDATE booking SET booking_status=N'Checked-Out' WHERE booking_id=? AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "booking_status<>N'Checked-Out' AND NOT
            //   EXISTS(SELECT 1 FROM room_booking WHERE"; NOT EXISTS chỉ cho qua khi truy vấn con
            //   không tìm thấy dòng. các cột/alias: booking_status là trạng thái lượt đặt tổng.
            + " booking_status<>N'Checked-Out' AND NOT EXISTS(SELECT 1 FROM room_booking WHERE"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "booking_id=? AND status<>N'Checked-Out')"; các
            //   cột/alias: booking_id là mã lượt đặt tổng.
            + " booking_id=? AND status<>N'Checked-Out')";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng (bookingId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng (bookingId) vào tham số ? thứ 2 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(2, bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy UPDATE và trả true chỉ khi đúng 1 dòng được cập nhật; false
      //   khi không có dòng đủ điều kiện.
      return ps.executeUpdate() == 1;
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm finishBooking. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Thực hiện bước awardLoyalty của CheckoutDaoImpl.
   *
   * @param connection kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @param points dữ liệu points dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm awardLoyalty dùng để cộng điểm thành viên cho chủ booking đã hoàn
  // tất. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được
  // tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: awardLoyalty(Connection connection,int bookingId,int points)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm awardLoyalty dùng để cộng điểm thành viên cho chủ booking đã hoàn
  //   tất. Đầu vào: connection là kết nối JDBC dùng trong thao tác hiện tại; bookingId là mã lượt
  //   đặt tổng; points là số điểm thành viên cần cộng. Chữ ký khai báo kết quả kiểu void.
  public void awardLoyalty(Connection connection, int bookingId, int points) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: awardLoyalty(Connection connection,int bookingId,int points)
    // ĐẦU VÀO: Connection connection,int bookingId,int points.
    // DATABASE: gp, guest_profile, booking. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng;
    // getGeneratedKeys, nếu có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào
    // thuộc transaction của Service; DAO không tự commit toàn bộ nghiệp vụ.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : complete
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'UPDATE gp SET loyalty_points=gp.loyalty_points+? FROM
        //   guest_profile gp JOIN booking b ON'; xác định bảng và thao tác ghi dữ liệu.
        "UPDATE gp SET loyalty_points=gp.loyalty_points+? FROM guest_profile gp JOIN booking b ON"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'b.guest_profile_id=gp.guest_profile_id WHERE
            //   b.booking_id=? AND'; các cột/alias: guest_profile_id là mã hồ sơ khách; booking_id
            //   là mã lượt đặt tổng.
            + " b.guest_profile_id=gp.guest_profile_id WHERE b.booking_id=? AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "b.booking_status=N'Checked-Out'"; các cột/alias:
            //   booking_status là trạng thái lượt đặt tổng.
            + " b.booking_status=N'Checked-Out'";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán số điểm thành viên cần cộng (points) vào tham số ? thứ 1 bằng
      //   statement.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      statement.setInt(1, points);
      // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng (bookingId) vào tham số ? thứ 2 bằng
      //   statement.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      statement.setInt(2, bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra statement.executeUpdate() khác 1. Nếu đúng, dừng nhánh
      //   bằng SQLException với thông báo "Completed booking owner not found.". Nếu sai, bỏ qua
      //   nhánh này và tiếp tục theo code bên dưới.
      if (statement.executeUpdate() != 1)
        // --------------------------------------------------------------------------
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
        // HÀM HIỆN TẠI: awardLoyalty(Connection connection,int bookingId,int points)
        // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
        // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
        // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
        // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
        // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
        //
        // LƯU Ý      : Hàm gọi phía ngoài nhận lỗi để phản hồi hoặc rollback transaction.
        //
        // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng SQLException với thông báo "Completed booking
        // owner not found.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong nhánh
        // này không chạy.
        //
        // --------------------------------------------------------------------------
        throw new SQLException("Completed booking owner not found.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm awardLoyalty. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Cập nhật dòng phí theo cả mã folio và mã dòng.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   * @param lineItemId mã dòng phí cần điều chỉnh
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateLineItem dùng để cập nhật số tiền của đúng dòng phí thuộc
  // đúng folio. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
  // được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: updateLineItem(Connection conn,int folioId,int lineItemId,BigDecimal amount)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateLineItem dùng để cập nhật số tiền của đúng dòng phí thuộc
  //   đúng folio. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; folioId là mã hồ sơ chi phí
  //   (folio); lineItemId là mã dòng phí; amount là số tiền. Chữ ký khai báo kết quả kiểu void.
  public void updateLineItem(Connection conn, int folioId, int lineItemId, BigDecimal amount)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateLineItem(Connection conn,int folioId,int
    // lineItemId,BigDecimal amount)
    // ĐẦU VÀO: Connection conn,int folioId,int lineItemId,BigDecimal amount.
    // DATABASE: folio_line_item. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng;
    // getGeneratedKeys, nếu có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào
    // thuộc transaction của Service; DAO không tự commit toàn bộ nghiệp vụ.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : adjustLineItem
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutDaoImpl.java / updateLineItem()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : updateLineItem
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'UPDATE folio_line_item SET amount=? WHERE folio_id=? AND
    // line_item_id=?'; các cột/alias: folio_id là mã hồ sơ chi phí (folio); line_item_id là mã
    // dòng phí.
    //
    // --------------------------------------------------------------------------
    String sql = "UPDATE folio_line_item SET amount=? WHERE folio_id=? AND line_item_id=?";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán số tiền (amount) vào tham số ? thứ 1 bằng ps.setBigDecimal.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setBigDecimal(1, amount);
      // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ 2 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(2, folioId);
      // [M5 3 - GIẢI THÍCH CODE] Gán mã dòng phí (lineItemId) vào tham số ? thứ 3 bằng ps.setInt.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(3, lineItemId);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh bằng
      //   IllegalArgumentException với thông báo "Không tìm thấy dòng phí thuộc folio này.". Nếu
      //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
      if (ps.executeUpdate() != 1)
        // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Không
        //   tìm thấy dòng phí thuộc folio này.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau
        //   throw trong nhánh này không chạy.
        throw new IllegalArgumentException("Không tìm thấy dòng phí thuộc folio này.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm updateLineItem. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Kiểm tra các lần quyết toán đang chờ hoặc cần tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Dò khoản quyết toán Pending hoặc Pending Reconciliation đang tồn tại của folio trước khi
   * cho phép thao tác mới.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm requireNoGatewayPayment dùng để chặn thao tác khi đang có quyết
  // toán Pending hoặc Pending Reconciliation. Đọc các tham số để xác định dữ liệu đầu vào; các
  // dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: requireNoGatewayPayment(Connection conn,int folioId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm requireNoGatewayPayment dùng để chặn thao tác khi đang có quyết
  //   toán Pending hoặc Pending Reconciliation. Đầu vào: conn là kết nối JDBC do tầng gọi truyền
  //   vào; folioId là mã hồ sơ chi phí (folio). Chữ ký khai báo kết quả kiểu void.
  public void requireNoGatewayPayment(Connection conn, int folioId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: requireNoGatewayPayment(Connection conn,int folioId)
    // ĐẦU VÀO: Connection conn,int folioId.
    // DATABASE: payment. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC đọc
    // cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới; kết
    // quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : startVnpayPayment
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : startVietQrTransfer
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutDaoImpl.java / requireNoGatewayPayment()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : requireNoGatewayPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Bắt đầu try-with-resources cho PreparedStatement; phần khởi tạo nằm
    // ở dòng tiếp theo và statement tự đóng khi rời khối.
    //
    // --------------------------------------------------------------------------
    try (PreparedStatement ps =
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ câu SQL ở các dòng kế tiếp trên
        //   kết nối hiện tại. Dữ liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú
        //   pháp SQL.
        conn.prepareStatement(
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT 1 FROM payment WITH (UPDLOCK,HOLDLOCK)
            //   WHERE folio_id=? AND'; đọc kèm khóa cập nhật/khóa giữ trong transaction để phối hợp
            //   truy cập đồng thời. các cột/alias: folio_id là mã hồ sơ chi phí (folio).
            "SELECT 1 FROM payment WITH (UPDLOCK,HOLDLOCK) WHERE folio_id=? AND"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "payment_type=N'Final Settlement' AND
                //   payment_status IN(N'Pending',N'Pending"; các cột/alias: payment_type là loại
                //   giao dịch như đặt trước, quyết toán hoặc hoàn tiền; payment_status là trạng
                //   thái giao dịch.
                + " payment_type=N'Final Settlement' AND payment_status IN(N'Pending',N'Pending"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "Reconciliation')"; tiếp tục phần SQL của câu
                //   lệnh đang ghép; không chạy truy vấn ở dòng này.
                + " Reconciliation')")) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, folioId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next(). Nếu đúng, dừng nhánh bằng
        //   IllegalStateException với thông báo "Giao dịch đang chờ xác nhận/đối soát. Không thu
        //   tiền lần hai.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (rs.next())
          // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Giao dịch
          //   đang chờ xác nhận/đối soát. Không thu tiền lần hai.". Tầng gọi bắt ngoại lệ để trả
          //   lỗi; các câu lệnh sau throw trong nhánh này không chạy.
          throw new IllegalStateException(
              // [M5 3 - GIẢI THÍCH CODE] Thông báo của ngoại lệ vừa tạo: 'Giao dịch đang chờ xác
              //   nhận/đối soát. Không thu tiền lần hai.'. Dòng này hoàn tất câu lệnh ném lỗi ở
              //   phía trên; không phải một phần câu SQL.
              "Giao dịch đang chờ xác nhận/đối soát. Không thu tiền lần hai.");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm requireNoGatewayPayment. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Tìm lần thanh toán VNPay theo mã tham chiếu.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param reference mã tham chiếu của giao dịch
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGatewayPayment dùng để tìm giao dịch quyết toán VNPay theo mã
  // tham chiếu và khóa bản ghi để kiểm tra. Đọc các tham số để xác định dữ liệu đầu vào; các dòng
  // bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: findGatewayPayment(Connection conn,String reference)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dto/request/PaymentRequest.java
  // TÌM HÀM   : setFolioId(int folioId)
  // TÌM HÀM   : setAmount(BigDecimal amount)
  // TÌM HÀM   : setPaymentStatus(String paymentStatus)
  // TÌM HÀM   : setRoomBookingId(int roomBookingId)
  // TÌM HÀM   : setGatewayRef(String gatewayRef)
  // TÌM HÀM   : setPaymentMethod(String paymentMethod)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGatewayPayment dùng để tìm giao dịch quyết toán VNPay theo mã
  //   tham chiếu và khóa bản ghi để kiểm tra. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
  //   reference là mã tham chiếu cần đối chiếu. Chữ ký khai báo kết quả kiểu PaymentRequest.
  public PaymentRequest findGatewayPayment(Connection conn, String reference) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findGatewayPayment(Connection conn,String reference)
    // ĐẦU VÀO: Connection conn,String reference.
    // DATABASE: payment, folio. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC
    // đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới;
    // kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    // KẾT QUẢ TRONG RAM: PaymentRequest. Getter/setter nối cột SQL với trường Java; chưa phải
    // frontend.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : handleVnpayNotification
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT
        //   p.folio_id,p.amount,p.payment_status,f.room_booking_id FROM payment p'; các cột/alias:
        //   folio_id là mã hồ sơ chi phí (folio); payment_status là trạng thái giao dịch;
        //   room_booking_id là mã của từng phòng đặt.
        "SELECT p.folio_id,p.amount,p.payment_status,f.room_booking_id FROM payment p"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WITH(UPDLOCK,HOLDLOCK) JOIN folio f ON
            //   f.folio_id=p.folio_id WHERE p.gateway_ref=?'; đọc kèm khóa cập nhật/khóa giữ trong
            //   transaction để phối hợp truy cập đồng thời. các cột/alias: folio_id là mã hồ sơ chi
            //   phí (folio); gateway_ref là mã tham chiếu giao dịch.
            + " WITH(UPDLOCK,HOLDLOCK) JOIN folio f ON f.folio_id=p.folio_id WHERE p.gateway_ref=?"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "AND p.payment_method=N'VNPay' AND
            //   p.payment_type=N'Final Settlement'"; các cột/alias: payment_method là phương thức
            //   thanh toán; payment_type là loại giao dịch như đặt trước, quyết toán hoặc hoàn
            //   tiền.
            + " AND p.payment_method=N'VNPay' AND p.payment_type=N'Final Settlement'";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu cần đối chiếu (reference) vào tham số ? thứ 1
      //   bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(1, reference);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện rs.next(). Nếu đúng, trả null, tức
        //   chưa có dữ liệu rồi kết thúc hàm. Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
        //   dưới.
        if (!rs.next()) return null;
        // [M5 3 - GIẢI THÍCH CODE] Tạo PaymentRequest mới và giữ trong biến result. Đối tượng ban
        //   đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
        PaymentRequest result = new PaymentRequest();
        // [M5 3 - GIẢI THÍCH CODE] Gán cột 1 của dòng SQL hiện tại đọc bằng getInt vào mã hồ sơ chi
        //   phí (folio) của đối tượng result qua setFolioId. Giá trị này được các bước sau đọc lại
        //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setFolioId(rs.getInt(1));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột 2 của dòng SQL hiện tại đọc bằng getBigDecimal vào số
        //   tiền của đối tượng result qua setAmount. Giá trị này được các bước sau đọc lại qua
        //   getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setAmount(rs.getBigDecimal(2));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột 3 của dòng SQL hiện tại đọc bằng getString vào trạng
        //   thái giao dịch của đối tượng result qua setPaymentStatus. Giá trị này được các bước sau
        //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setPaymentStatus(rs.getString(3));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột 4 của dòng SQL hiện tại đọc bằng getInt vào mã của từng
        //   phòng đặt của đối tượng result qua setRoomBookingId. Giá trị này được các bước sau đọc
        //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setRoomBookingId(rs.getInt(4));
        // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu cần đối chiếu (reference) vào mã tham chiếu
        //   giao dịch của đối tượng result qua setGatewayRef. Giá trị này được các bước sau đọc lại
        //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setGatewayRef(reference);
        // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "VNPay" vào phương thức thanh toán của đối
        //   tượng result qua setPaymentMethod. Giá trị này được các bước sau đọc lại qua getter;
        //   setter chưa tự lưu SQL hay chuyển trang.
        result.setPaymentMethod("VNPay");
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next(). Nếu đúng, dừng nhánh bằng SQLException với
        //   thông báo "Duplicate gateway reference.". Nếu sai, bỏ qua nhánh này và tiếp tục theo
        //   code bên dưới.
        if (rs.next()) throw new SQLException("Duplicate gateway reference.");
        // [M5 3 - GIẢI THÍCH CODE] Trả dữ liệu giao dịch đã đọc cho hàm gọi. Không có câu SQL mới
        //   được thực thi bởi return này.
        return result;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findGatewayPayment. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Tìm lần quyết toán theo mã tham chiếu và phương thức.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Tìm attempt quyết toán theo reference và phương thức, trả dữ liệu để Service đối chiếu
   * trước khi đổi trạng thái.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param reference mã tham chiếu của giao dịch
   * @param paymentMethod phương thức thu tiền của lần giao dịch
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findFinalPayment dùng để tìm giao dịch quyết toán theo mã tham
  // chiếu cùng phương thức thanh toán. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: findFinalPayment(Connection conn,String reference,String paymentMethod)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dto/request/PaymentRequest.java
  // TÌM HÀM   : setFolioId(int folioId)
  // TÌM HÀM   : setAmount(BigDecimal amount)
  // TÌM HÀM   : setPaymentStatus(String paymentStatus)
  // TÌM HÀM   : setRoomBookingId(int roomBookingId)
  // TÌM HÀM   : setGatewayRef(String gatewayRef)
  // TÌM HÀM   : setPaymentMethod(String paymentMethod)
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
  // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findFinalPayment dùng để tìm giao dịch quyết toán theo mã tham
  //   chiếu cùng phương thức thanh toán. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
  //   reference là mã tham chiếu cần đối chiếu; paymentMethod là phương thức thanh toán. Chữ ký
  //   khai báo kết quả kiểu PaymentRequest.
  public PaymentRequest findFinalPayment(Connection conn, String reference, String paymentMethod)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findFinalPayment(Connection conn,String reference,String
    // paymentMethod)
    // ĐẦU VÀO: Connection conn,String reference,String paymentMethod.
    // DATABASE: payment, folio. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC
    // đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới;
    // kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    // KẾT QUẢ TRONG RAM: PaymentRequest. Getter/setter nối cột SQL với trường Java; chưa phải
    // frontend.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : confirmVietQrTransfer
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutDaoImpl.java / findFinalPayment()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : findFinalPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT
        //   p.folio_id,p.amount,p.payment_status,f.room_booking_id FROM payment p'; các cột/alias:
        //   folio_id là mã hồ sơ chi phí (folio); payment_status là trạng thái giao dịch;
        //   room_booking_id là mã của từng phòng đặt.
        "SELECT p.folio_id,p.amount,p.payment_status,f.room_booking_id FROM payment p"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WITH(UPDLOCK,HOLDLOCK) JOIN folio f ON
            //   f.folio_id=p.folio_id WHERE p.gateway_ref=?'; đọc kèm khóa cập nhật/khóa giữ trong
            //   transaction để phối hợp truy cập đồng thời. các cột/alias: folio_id là mã hồ sơ chi
            //   phí (folio); gateway_ref là mã tham chiếu giao dịch.
            + " WITH(UPDLOCK,HOLDLOCK) JOIN folio f ON f.folio_id=p.folio_id WHERE p.gateway_ref=?"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "AND p.payment_method=? AND p.payment_type=N'Final
            //   Settlement'"; các cột/alias: payment_method là phương thức thanh toán; payment_type
            //   là loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền.
            + " AND p.payment_method=? AND p.payment_type=N'Final Settlement'";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu cần đối chiếu (reference) vào tham số ? thứ 1
      //   bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(1, reference);
      // [M5 3 - GIẢI THÍCH CODE] Gán phương thức thanh toán (paymentMethod) vào tham số ? thứ 2
      //   bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(2, paymentMethod);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện rs.next(). Nếu đúng, trả null, tức
        //   chưa có dữ liệu rồi kết thúc hàm. Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
        //   dưới.
        if (!rs.next()) return null;
        // [M5 3 - GIẢI THÍCH CODE] Tạo PaymentRequest mới và giữ trong biến result. Đối tượng ban
        //   đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
        PaymentRequest result = new PaymentRequest();
        // [M5 3 - GIẢI THÍCH CODE] Gán cột 1 của dòng SQL hiện tại đọc bằng getInt vào mã hồ sơ chi
        //   phí (folio) của đối tượng result qua setFolioId. Giá trị này được các bước sau đọc lại
        //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setFolioId(rs.getInt(1));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột 2 của dòng SQL hiện tại đọc bằng getBigDecimal vào số
        //   tiền của đối tượng result qua setAmount. Giá trị này được các bước sau đọc lại qua
        //   getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setAmount(rs.getBigDecimal(2));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột 3 của dòng SQL hiện tại đọc bằng getString vào trạng
        //   thái giao dịch của đối tượng result qua setPaymentStatus. Giá trị này được các bước sau
        //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setPaymentStatus(rs.getString(3));
        // [M5 3 - GIẢI THÍCH CODE] Gán cột 4 của dòng SQL hiện tại đọc bằng getInt vào mã của từng
        //   phòng đặt của đối tượng result qua setRoomBookingId. Giá trị này được các bước sau đọc
        //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setRoomBookingId(rs.getInt(4));
        // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu cần đối chiếu (reference) vào mã tham chiếu
        //   giao dịch của đối tượng result qua setGatewayRef. Giá trị này được các bước sau đọc lại
        //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setGatewayRef(reference);
        // [M5 3 - GIẢI THÍCH CODE] Gán phương thức thanh toán (paymentMethod) vào phương thức thanh
        //   toán của đối tượng result qua setPaymentMethod. Giá trị này được các bước sau đọc lại
        //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
        result.setPaymentMethod(paymentMethod);
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next(). Nếu đúng, dừng nhánh bằng SQLException với
        //   thông báo "Duplicate transfer reference.". Nếu sai, bỏ qua nhánh này và tiếp tục theo
        //   code bên dưới.
        if (rs.next()) throw new SQLException("Duplicate transfer reference.");
        // [M5 3 - GIẢI THÍCH CODE] Trả dữ liệu giao dịch đã đọc cho hàm gọi. Không có câu SQL mới
        //   được thực thi bởi return này.
        return result;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findFinalPayment. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Ghi trạng thái mới của lần thanh toán VNPay.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param reference mã tham chiếu của giao dịch
   * @param status dữ liệu status dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateGatewayPayment dùng để cập nhật trạng thái giao dịch VNPay
  // còn chờ và thời điểm thanh toán. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: updateGatewayPayment(Connection conn,String reference,String status)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateGatewayPayment dùng để cập nhật trạng thái giao dịch VNPay
  //   còn chờ và thời điểm thanh toán. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào;
  //   reference là mã tham chiếu cần đối chiếu; status là trạng thái đang xử lý. Chữ ký khai báo
  //   kết quả kiểu void.
  public void updateGatewayPayment(Connection conn, String reference, String status)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateGatewayPayment(Connection conn,String reference,String
    // status)
    // ĐẦU VÀO: Connection conn,String reference,String status.
    // DATABASE: payment. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng; getGeneratedKeys, nếu
    // có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào thuộc transaction của
    // Service; DAO không tự commit toàn bộ nghiệp vụ.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : handleVnpayNotification
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 3 - GIẢI THÍCH CODE] Bắt đầu try-with-resources cho PreparedStatement; phần khởi tạo nằm
    // ở dòng tiếp theo và statement tự đóng khi rời khối.
    //
    // --------------------------------------------------------------------------
    try (PreparedStatement ps =
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ câu SQL ở các dòng kế tiếp trên
        //   kết nối hiện tại. Dữ liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú
        //   pháp SQL.
        conn.prepareStatement(
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "UPDATE payment SET payment_status=?,paid_at=CASE
            //   WHEN ?=N'Completed' THEN"; đối chiếu trạng thái Completed của dữ liệu tương ứng.
            //   các cột/alias: payment_status là trạng thái giao dịch; paid_at là thời điểm thanh
            //   toán.
            "UPDATE payment SET payment_status=?,paid_at=CASE WHEN ?=N'Completed' THEN"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "SYSDATETIME() ELSE NULL END WHERE
                //   gateway_ref=? AND payment_method=N'VNPay' AND"; SYSDATETIME lấy thời gian hiện
                //   tại của SQL Server. các cột/alias: gateway_ref là mã tham chiếu giao dịch;
                //   payment_method là phương thức thanh toán.
                + " SYSDATETIME() ELSE NULL END WHERE gateway_ref=? AND payment_method=N'VNPay' AND"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "payment_status IN(N'Pending',N'Pending
                //   Reconciliation')"; các cột/alias: payment_status là trạng thái giao dịch.
                + " payment_status IN(N'Pending',N'Pending Reconciliation')")) {
      // [M5 3 - GIẢI THÍCH CODE] Gán trạng thái đang xử lý (status) vào tham số ? thứ 1 bằng
      //   ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(1, status);
      // [M5 3 - GIẢI THÍCH CODE] Gán trạng thái đang xử lý (status) vào tham số ? thứ 2 bằng
      //   ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(2, status);
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu cần đối chiếu (reference) vào tham số ? thứ 3
      //   bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(3, reference);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh bằng
      //   SQLException với thông báo "Gateway payment state changed.". Nếu sai, bỏ qua nhánh này và
      //   tiếp tục theo code bên dưới.
      if (ps.executeUpdate() != 1) throw new SQLException("Gateway payment state changed.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm updateGatewayPayment. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Ghi trạng thái mới của lần quyết toán theo tham chiếu.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param reference mã tham chiếu của giao dịch
   * @param paymentMethod phương thức thu tiền của lần giao dịch
   * @param status dữ liệu status dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateFinalPaymentStatus dùng để cập nhật trạng thái lần quyết
  // toán theo đúng tham chiếu và phương thức. Đọc các tham số để xác định dữ liệu đầu vào; các
  // dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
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
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateFinalPaymentStatus dùng để cập nhật trạng thái lần quyết
  //   toán theo đúng tham chiếu và phương thức. Đầu vào: conn là kết nối JDBC do tầng gọi truyền
  //   vào; reference là mã tham chiếu cần đối chiếu; paymentMethod là phương thức thanh toán;
  //   status là trạng thái đang xử lý. Chữ ký khai báo kết quả kiểu void.
  public void updateFinalPaymentStatus(
      // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chữ ký hàm updateFinalPaymentStatus: Connection conn,
      //   String reference, String paymentMethod, String status) throws SQLException . Các tham số
      //   truyền vào cùng lời gọi, chưa có SQL được chạy ở đây.
      Connection conn, String reference, String paymentMethod, String status) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateFinalPaymentStatus(Connection conn,String reference,String
    // paymentMethod,String status)
    // ĐẦU VÀO: Connection conn,String reference,String paymentMethod,String status.
    // DATABASE: payment. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng; getGeneratedKeys, nếu
    // có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào thuộc transaction của
    // Service; DAO không tự commit toàn bộ nghiệp vụ.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : confirmVietQrTransfer
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : CheckoutDaoImpl.java / updateFinalPaymentStatus()
    // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
    // TÌM HÀM    : updateFinalPaymentStatus
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL "UPDATE payment SET payment_status=?,paid_at=CASE WHEN
        //   ?=N'Completed' THEN SYSDATETIME()"; SYSDATETIME lấy thời gian hiện tại của SQL Server.
        //   đối chiếu trạng thái Completed của dữ liệu tương ứng. các cột/alias: payment_status là
        //   trạng thái giao dịch; paid_at là thời điểm thanh toán.
        "UPDATE payment SET payment_status=?,paid_at=CASE WHEN ?=N'Completed' THEN SYSDATETIME()"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "ELSE NULL END WHERE gateway_ref=? AND
            //   payment_method=? AND payment_type=N'Final Settlement'"; các cột/alias: gateway_ref
            //   là mã tham chiếu giao dịch; payment_method là phương thức thanh toán; payment_type
            //   là loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền.
            + " ELSE NULL END WHERE gateway_ref=? AND payment_method=? AND payment_type=N'Final Settlement'"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "AND payment_status IN(N'Pending',N'Pending
            //   Reconciliation')"; các cột/alias: payment_status là trạng thái giao dịch.
            + " AND payment_status IN(N'Pending',N'Pending Reconciliation')";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán trạng thái đang xử lý (status) vào tham số ? thứ 1 bằng
      //   ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(1, status);
      // [M5 3 - GIẢI THÍCH CODE] Gán trạng thái đang xử lý (status) vào tham số ? thứ 2 bằng
      //   ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(2, status);
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu cần đối chiếu (reference) vào tham số ? thứ 3
      //   bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(3, reference);
      // [M5 3 - GIẢI THÍCH CODE] Gán phương thức thanh toán (paymentMethod) vào tham số ? thứ 4
      //   bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(4, paymentMethod);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh bằng
      //   SQLException với thông báo "Payment state changed.". Nếu sai, bỏ qua nhánh này và tiếp
      //   tục theo code bên dưới.
      if (ps.executeUpdate() != 1) throw new SQLException("Payment state changed.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm updateFinalPaymentStatus. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Thực hiện bước findGuestEmail của CheckoutDaoImpl.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGuestEmail dùng để đọc địa chỉ email của chủ booking để gửi
  // tóm tắt sau checkout. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết
  // kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // HÀM HIỆN TẠI: findGuestEmail(Connection conn,int bookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : notifyGuest(int bookingId,int actorId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGuestEmail dùng để đọc địa chỉ email của chủ booking để gửi
  //   tóm tắt sau checkout. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; bookingId là mã
  //   lượt đặt tổng. Chữ ký khai báo kết quả kiểu String.
  public String findGuestEmail(Connection conn, int bookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findGuestEmail(Connection conn,int bookingId)
    // ĐẦU VÀO: Connection conn,int bookingId.
    // DATABASE: booking, guest_profile, account. executeQuery trả ResultSet. rs.next() xác định có
    // dòng; getter JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list
    // của nhánh bên dưới; kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : notifyGuest
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 3 - GIẢI THÍCH CODE] Bắt đầu try-with-resources cho PreparedStatement; phần khởi tạo nằm
    // ở dòng tiếp theo và statement tự đóng khi rời khối.
    //
    // --------------------------------------------------------------------------
    try (PreparedStatement ps =
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ câu SQL ở các dòng kế tiếp trên
        //   kết nối hiện tại. Dữ liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú
        //   pháp SQL.
        conn.prepareStatement(
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT a.email FROM booking b JOIN guest_profile
            //   gp ON'; bắt đầu hoặc tiếp tục danh sách dữ liệu cần SELECT.
            "SELECT a.email FROM booking b JOIN guest_profile gp ON"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'gp.guest_profile_id=b.guest_profile_id JOIN
                //   account a ON'; các cột/alias: guest_profile_id là mã hồ sơ khách.
                + " gp.guest_profile_id=b.guest_profile_id JOIN account a ON"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'a.account_id=gp.account_id WHERE
                //   b.booking_id=?'; các cột/alias: account_id là mã tài khoản; booking_id là mã
                //   lượt đặt tổng.
                + " a.account_id=gp.account_id WHERE b.booking_id=?")) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng (bookingId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Đọc dòng đầu: có dữ liệu thì trả rs.getString(1), không có thì
        //   trả null. Dấu ? : là toán tử chọn một trong hai kết quả.
        return rs.next() ? rs.getString(1) : null;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findGuestEmail. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp CheckoutDaoImpl.
}
