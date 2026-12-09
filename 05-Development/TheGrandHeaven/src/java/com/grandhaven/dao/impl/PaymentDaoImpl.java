/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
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
 * FILE       : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm findByFolioId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt PaymentDaoImpl vào com.grandhaven.dao.impl, để Java nhận diện đúng
//   tên đầy đủ và tầng chứa lớp.
package com.grandhaven.dao.impl;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.constant.PaymentMethod để dùng enum trạng
//   thái/loại giao dịch trong các khai báo và lời gọi phía dưới.
import com.grandhaven.constant.PaymentMethod;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.constant.PaymentStatus để dùng enum trạng
//   thái/loại giao dịch trong các khai báo và lời gọi phía dưới.
import com.grandhaven.constant.PaymentStatus;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.constant.PaymentType để dùng enum trạng thái/loại
//   giao dịch trong các khai báo và lời gọi phía dưới.
import com.grandhaven.constant.PaymentType;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dao.PaymentDao để dùng kiểu dữ liệu hoặc hợp đồng
//   PaymentDao trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dao.PaymentDao;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.model.Payment để dùng kiểu dữ liệu hoặc hợp đồng
//   Payment trong các khai báo và lời gọi phía dưới.
import com.grandhaven.model.Payment;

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

// [M5 3 - GIẢI THÍCH CODE] Import java.util.ArrayList để tạo danh sách kết quả.
import java.util.ArrayList;

// [M5 3 - GIẢI THÍCH CODE] Import java.util.HashMap để lưu tổng tiền theo khóa nhóm.
import java.util.HashMap;

// [M5 3 - GIẢI THÍCH CODE] Import java.util.List để khai báo danh sách có thứ tự.
import java.util.List;

// [M5 3 - GIẢI THÍCH CODE] Import java.util.Map để khai báo ánh xạ khóa và giá trị.
import java.util.Map;

/**
 * PaymentDaoImpl thực hiện truy vấn và ghi dữ liệu theo hợp đồng DAO.
 *
 * <p>Layer: DAO
 *
 * <p>Module: 5
 *
 * <p>UC: UC22, UC24
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Implementation of PaymentDao for table [payment].
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : PaymentDaoImpl.java
 * MỞ FILE    : src/java/com/grandhaven/model/Payment.java
 * TÌM HÀM    : getPaymentStatus
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Chỉ trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp PaymentDaoImpl triển khai các thao tác DAO; Service gọi qua
//   interface tương ứng.
public class PaymentDaoImpl implements PaymentDao {

  /**
   * Đọc các bản ghi thuộc đúng hồ sơ chi phí.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21/UC22 — findByFolioId đọc các payment gắn với hóa đơn. insert ghi bản ghi thanh toán mới.
   * Chỉ cách gán Folio ID hoặc số tiền vào PreparedStatement. Payment status từ ResultSet đi vào
   * model để phép tính chỉ ghi nhận khoản Completed.
   *
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng hợp
  //   hoặc hiển thị hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  //   biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng hợp
  //   hoặc hiển thị hóa đơn. Đầu vào: folioId là mã hồ sơ chi phí (folio). Chữ ký khai báo kết quả
  //   kiểu List<Payment>.
  public List<Payment> findByFolioId(int folioId) throws SQLException {
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : PaymentDaoImpl.java / findByFolioId()
    // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
    // TÌM HÀM    : findByFolioId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này; try-with-resources
    // đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối bên gọi truyền vào.
    //
    // --------------------------------------------------------------------------
    try (Connection conn = DbContext.getConnection()) {
      // --------------------------------------------------------------------------
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : PaymentDaoImpl.java / findByFolioId()
      // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
      // TÌM HÀM    : findByFolioId
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // [M5 3 - GIẢI THÍCH CODE] Gọi findByFolioId(conn, folioId) và trả kết quả về bên gọi. Đây là
      // chuyển sang overload dùng Connection để tái sử dụng phần SQL.
      //
      // --------------------------------------------------------------------------
      return findByFolioId(conn, folioId);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findByFolioId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Đọc các bản ghi thuộc đúng hồ sơ chi phí.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21: Đọc lịch sử payment theo folioId. FolioCalculator dùng trạng thái từng dòng để quyết định
   * khoản nào đã trả.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em đọc các giao dịch theo folioId của hóa đơn. PreparedStatement gán mã hồ sơ vào tham số SQL,
   * executeQuery lấy ResultSet và DAO ánh xạ từng dòng thành Payment. Service chuyển danh sách này
   * tới FolioCalculator. Trạng thái và loại của từng Payment quyết định khoản tiền được cộng hoặc
   * trừ khi tính tổng đã trả.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng hợp
  // hoặc hiển thị hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // HÀM HIỆN TẠI: findByFolioId(java.sql.Connection conn,int folioId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : mapResultSetToPayment(ResultSet rs)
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
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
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
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng hợp
  //   hoặc hiển thị hóa đơn. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; folioId là mã hồ
  //   sơ chi phí (folio). Chữ ký khai báo kết quả kiểu List<Payment>.
  public List<Payment> findByFolioId(java.sql.Connection conn, int folioId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findByFolioId(java.sql.Connection conn,int folioId)
    // ĐẦU VÀO: java.sql.Connection conn,int folioId.
    // DATABASE: payment. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC đọc
    // cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới; kết
    // quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
    // TÌM HÀM : mapResultSetToPayment
    // CHỌN ĐÚNG THAM SỐ: mapResultSetToPayment(ResultSet rs)
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : PaymentDaoImpl.java / findByFolioId()
    // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
    // TÌM HÀM    : findByFolioId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Tạo ArrayList<> mới và giữ trong biến list. Danh sách/map ban đầu
    // rỗng, sẽ được điền từ các dòng SQL.
    //
    // --------------------------------------------------------------------------
    List<Payment> list = new ArrayList<>();

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    //   Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    //   mới thực thi trên database.
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT payment_id, folio_id, payment_type, amount,
        //   payment_method,'; các cột/alias: payment_id là mã giao dịch thanh toán; folio_id là mã
        //   hồ sơ chi phí (folio); payment_type là loại giao dịch như đặt trước, quyết toán hoặc
        //   hoàn tiền; payment_method là phương thức thanh toán.
        "SELECT payment_id, folio_id, payment_type, amount, payment_method, "
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'gateway_ref, payment_status, paid_at FROM payment
            //   WHERE folio_id = ?'; các cột/alias: gateway_ref là mã tham chiếu giao dịch;
            //   payment_status là trạng thái giao dịch; paid_at là thời điểm thanh toán; folio_id
            //   là mã hồ sơ chi phí (folio).
            + "gateway_ref, payment_status, paid_at FROM payment WHERE folio_id = ? "
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'ORDER BY paid_at ASC'; các cột/alias: paid_at là
            //   thời điểm thanh toán.
            + "ORDER BY paid_at ASC";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, folioId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next() thành
        //   công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
        while (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Thêm mapResultSetToPayment(rs) vào danh sách list. Mỗi lần lặp
          //   đóng góp một phần tử để trả về Service.
          list.add(mapResultSetToPayment(rs));
        // [M5 3 - GIẢI THÍCH CODE] Đóng một lượt xử lý dòng SQL; vòng lặp kiểm tra next() ở lượt
        //   tiếp theo.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả danh sách Payment đã đọc cho hàm gọi. Không có câu SQL mới được
    //   thực thi bởi return này.
    return list;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findByFolioId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Thực hiện bước sumCompletedPaymentsByFolioId của PaymentDaoImpl.
   *
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm sumCompletedPaymentsByFolioId dùng để cộng amount của các payment
  // Completed thuộc một folio. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // HÀM HIỆN TẠI: sumCompletedPaymentsByFolioId(int folioId)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm sumCompletedPaymentsByFolioId dùng để cộng amount của các payment
  //   Completed thuộc một folio. Đầu vào: folioId là mã hồ sơ chi phí (folio). Chữ ký khai báo kết
  //   quả kiểu BigDecimal.
  public BigDecimal sumCompletedPaymentsByFolioId(int folioId) throws SQLException {

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    //   Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    //   mới thực thi trên database.
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT COALESCE(SUM(amount), 0) FROM payment'; SUM
        //   cộng các giá trị hoặc các cờ 0/1 trong nhóm. COALESCE dùng giá trị dự phòng khi dữ liệu
        //   NULL.
        "SELECT COALESCE(SUM(amount), 0) FROM payment "
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "WHERE folio_id = ? AND payment_status =
            //   N'Completed'"; đối chiếu trạng thái Completed của dữ liệu tương ứng. các cột/alias:
            //   folio_id là mã hồ sơ chi phí (folio); payment_status là trạng thái giao dịch.
            + "WHERE folio_id = ? AND payment_status = N'Completed'";
    // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này; try-with-resources
    //   đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối bên gọi truyền vào.
    try (Connection conn = DbContext.getConnection();
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) (folioId) vào tham số ? thứ 1 bằng
      //   ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, folioId);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp tục theo
        //   code bên dưới.
        if (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Trả giá trị cột 1 trong dòng ResultSet hiện tại đọc bằng
          //   getBigDecimal về tầng gọi.
          return rs.getBigDecimal(1);
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả số tiền 0 dưới dạng BigDecimal cho hàm gọi. Không có câu SQL mới
    //   được thực thi bởi return này.
    return BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm sumCompletedPaymentsByFolioId. Kết quả hoặc ngoại
  //   lệ của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Ghi dữ liệu vào bảng qua PreparedStatement và Connection được chọn.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param payment dữ liệu payment dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên dịch
  // kiểm tra đúng chữ ký.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // HÀM HIỆN TẠI: insert(Connection conn,Payment payment)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Payment.java
  // TÌM HÀM   : getFolioId()
  // TÌM HÀM   : getPaymentType()
  // TÌM HÀM   : getAmount()
  // TÌM HÀM   : getPaymentMethod()
  // TÌM HÀM   : getGatewayRef()
  // TÌM HÀM   : getPaymentStatus()
  // TÌM HÀM   : getPaidAt()
  // TÌM HÀM   : setPaymentId(int paymentId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVietQrTransfer(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm insert dùng để ghi payment vào database bằng dữ liệu đối tượng
  //   truyền vào. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; payment là đối tượng giao
  //   dịch thanh toán. Chữ ký khai báo kết quả kiểu void.
  public void insert(Connection conn, Payment payment) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: insert(Connection conn,Payment payment)
    // ĐẦU VÀO: Connection conn,Payment payment.
    // DATABASE: payment. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng; getGeneratedKeys, nếu
    // có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào thuộc transaction của
    // Service; DAO không tự commit toàn bộ nghiệp vụ.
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
    // ĐANG XEM   : PaymentDaoImpl.java / insert()
    // MỞ FILE    : src/java/com/grandhaven/dao/PaymentDao.java
    // TÌM HÀM    : insert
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
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'INSERT INTO payment (folio_id, payment_type, amount,
        //   payment_method,'; các cột/alias: folio_id là mã hồ sơ chi phí (folio); payment_type là
        //   loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền; payment_method là phương thức
        //   thanh toán.
        "INSERT INTO payment (folio_id, payment_type, amount, payment_method, "
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'gateway_ref, payment_status, paid_at) VALUES (?,
            //   ?, ?, ?, ?, ?, ?)'; các cột/alias: gateway_ref là mã tham chiếu giao dịch;
            //   payment_status là trạng thái giao dịch; paid_at là thời điểm thanh toán.
            + "gateway_ref, payment_status, paid_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
    // [M5 3 - GIẢI THÍCH CODE] Bắt đầu try-with-resources cho PreparedStatement; phần khởi tạo nằm
    //   ở dòng tiếp theo và statement tự đóng khi rời khối.
    try (PreparedStatement ps =
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. Yêu cầu JDBC trả
        //   mã tự tăng sau INSERT.
        conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ chi phí (folio) đọc qua payment.getFolioId() vào tham
      //   số ? thứ 1 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, payment.getFolioId());
      // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi giá trị lưu trong database chuyển từ loại giao dịch như
      //   đặt trước, quyết toán hoặc hoàn tiền đọc qua payment.getPaymentType() vào tham số ? thứ 2
      //   bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(2, payment.getPaymentType().getDbValue());
      // [M5 3 - GIẢI THÍCH CODE] Gán số tiền đọc qua payment.getAmount() vào tham số ? thứ 3 bằng
      //   ps.setBigDecimal. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setBigDecimal(3, payment.getAmount());
      // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi giá trị lưu trong database chuyển từ phương thức thanh
      //   toán đọc qua payment.getPaymentMethod() vào tham số ? thứ 4 bằng ps.setString. Thứ tự
      //   phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(4, payment.getPaymentMethod().toDbValue());
      // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu giao dịch đọc qua payment.getGatewayRef() vào
      //   tham số ? thứ 5 bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn
      //   bị.
      ps.setString(5, payment.getGatewayRef());
      // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi giá trị lưu trong database chuyển từ trạng thái giao
      //   dịch đọc qua payment.getPaymentStatus() vào tham số ? thứ 6 bằng ps.setString. Thứ tự
      //   phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setString(6, payment.getPaymentStatus().getDbValue());
      // [M5 3 - GIẢI THÍCH CODE] Gán thời điểm thanh toán đọc qua payment.getPaidAt() vào tham số ?
      //   thứ 7 bằng ps.setObject. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(7, payment.getPaidAt());
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra ps.executeUpdate() khác 1. Nếu đúng, dừng nhánh bằng
      //   SQLException với thông báo "Payment was not inserted.". Nếu sai, bỏ qua nhánh này và tiếp
      //   tục theo code bên dưới.
      if (ps.executeUpdate() != 1) throw new SQLException("Payment was not inserted.");
      // [M5 3 - GIẢI THÍCH CODE] Đọc ResultSet chứa khóa tự tăng của lệnh INSERT vừa chạy;
      //   try-with-resources đóng ResultSet sau khi đọc xong.
      try (ResultSet rs = ps.getGeneratedKeys()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp tục theo
        //   code bên dưới.
        if (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 1 của dòng SQL hiện tại đọc bằng getInt vào mã giao
          //   dịch thanh toán của đối tượng payment qua setPaymentId. Giá trị này được các bước sau
          //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          payment.setPaymentId(rs.getInt(1));
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm insert. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Đọc trường totalSettledRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC24: Tổng doanh thu đã quyết toán hoàn tất
   *
   * @return totalSettledRevenue của đối tượng hiện tại
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm getTotalSettledRevenue dùng để cộng các giao dịch Completed thuộc
  // folio Paid và trừ khoản Refund. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // HÀM HIỆN TẠI: getTotalSettledRevenue()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm getTotalSettledRevenue dùng để cộng các giao dịch Completed thuộc
  //   folio Paid và trừ khoản Refund. Chữ ký khai báo kết quả kiểu BigDecimal.
  public BigDecimal getTotalSettledRevenue() throws SQLException {

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    //   Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    //   mới thực thi trên database.
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL "SELECT COALESCE(SUM(CASE WHEN p.payment_type=N'Refund'
        //   THEN -p.amount ELSE p.amount"; SUM cộng các giá trị hoặc các cờ 0/1 trong nhóm.
        //   COALESCE dùng giá trị dự phòng khi dữ liệu NULL. Refund được đưa vào tổng tiền với dấu
        //   âm. các cột/alias: payment_type là loại giao dịch như đặt trước, quyết toán hoặc hoàn
        //   tiền.
        "SELECT COALESCE(SUM(CASE WHEN p.payment_type=N'Refund' THEN -p.amount ELSE p.amount"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'END),0) FROM payment p JOIN folio f ON
            //   f.folio_id=p.folio_id WHERE'; các cột/alias: folio_id là mã hồ sơ chi phí (folio).
            + " END),0) FROM payment p JOIN folio f ON f.folio_id=p.folio_id WHERE"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "p.payment_status=N'Completed' AND
            //   f.folio_status=N'Paid'"; chỉ lấy folio đã Paid. đối chiếu trạng thái Completed của
            //   dữ liệu tương ứng. các cột/alias: payment_status là trạng thái giao dịch;
            //   folio_status là trạng thái hồ sơ chi phí.
            + " p.payment_status=N'Completed' AND f.folio_status=N'Paid'";
    // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này; try-with-resources
    //   đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối bên gọi truyền vào.
    try (Connection conn = DbContext.getConnection();
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        PreparedStatement ps = conn.prepareStatement(sql);
        // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
        //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
        ResultSet rs = ps.executeQuery()) {
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp tục theo
      //   code bên dưới.
      if (rs.next()) {
        // [M5 3 - GIẢI THÍCH CODE] Trả giá trị cột 1 trong dòng ResultSet hiện tại đọc bằng
        //   getBigDecimal về tầng gọi.
        return rs.getBigDecimal(1);
      // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả số tiền 0 dưới dạng BigDecimal cho hàm gọi. Không có câu SQL mới
    //   được thực thi bởi return này.
    return BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalSettledRevenue. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Đọc trường revenueBreakdownByMethod của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC24: Doanh thu theo phương thức thanh toán
   *
   * @return revenueBreakdownByMethod của đối tượng hiện tại
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm getRevenueBreakdownByMethod dùng để nhóm tiền thu ròng theo phương
  // thức, coi Refund là khoản trừ. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
  // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // HÀM HIỆN TẠI: getRevenueBreakdownByMethod()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm getRevenueBreakdownByMethod dùng để nhóm tiền thu ròng theo phương
  //   thức, coi Refund là khoản trừ. Chữ ký khai báo kết quả kiểu Map<String, BigDecimal>.
  public Map<String, BigDecimal> getRevenueBreakdownByMethod() throws SQLException {
    // [M5 3 - GIẢI THÍCH CODE] Tạo HashMap<> mới và giữ trong biến map. Danh sách/map ban đầu rỗng,
    //   sẽ được điền từ các dòng SQL.
    Map<String, BigDecimal> map = new HashMap<>();

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    //   Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    //   mới thực thi trên database.
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL "SELECT p.payment_method,COALESCE(SUM(CASE WHEN
        //   p.payment_type=N'Refund' THEN -p.amount"; SUM cộng các giá trị hoặc các cờ 0/1 trong
        //   nhóm. COALESCE dùng giá trị dự phòng khi dữ liệu NULL. Refund được đưa vào tổng tiền
        //   với dấu âm. các cột/alias: payment_method là phương thức thanh toán; payment_type là
        //   loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền.
        "SELECT p.payment_method,COALESCE(SUM(CASE WHEN p.payment_type=N'Refund' THEN -p.amount"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'ELSE p.amount END),0) AS total_amount FROM payment
            //   p JOIN folio f ON'; các cột/alias: total_amount là tổng số tiền.
            + " ELSE p.amount END),0) AS total_amount FROM payment p JOIN folio f ON"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "f.folio_id=p.folio_id WHERE
            //   p.payment_status=N'Completed' AND"; đối chiếu trạng thái Completed của dữ liệu
            //   tương ứng. các cột/alias: folio_id là mã hồ sơ chi phí (folio); payment_status là
            //   trạng thái giao dịch.
            + " f.folio_id=p.folio_id WHERE p.payment_status=N'Completed' AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "f.folio_status=N'Paid' GROUP BY p.payment_method";
            //   chỉ lấy folio đã Paid. các cột/alias: folio_status là trạng thái hồ sơ chi phí;
            //   payment_method là phương thức thanh toán.
            + " f.folio_status=N'Paid' GROUP BY p.payment_method";
    // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này; try-with-resources
    //   đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối bên gọi truyền vào.
    try (Connection conn = DbContext.getConnection();
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
        PreparedStatement ps = conn.prepareStatement(sql);
        // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
        //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
        ResultSet rs = ps.executeQuery()) {
      // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next() thành
      //   công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
      while (rs.next()) {
        // [M5 3 - GIẢI THÍCH CODE] Ghi vào map map: khóa là giá trị cột "payment_method" trong dòng
        //   ResultSet hiện tại (phương thức thanh toán) đọc bằng getString, giá trị là giá trị cột
        //   "total_amount" trong dòng ResultSet hiện tại (tổng số tiền) đọc bằng getBigDecimal.
        map.put(rs.getString("payment_method"), rs.getBigDecimal("total_amount"));
      // [M5 3 - GIẢI THÍCH CODE] Đóng một lượt xử lý dòng SQL; vòng lặp kiểm tra next() ở lượt tiếp
      //   theo.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả bảng tổng tiền theo phương thức cho hàm gọi. Không có câu SQL
    //   mới được thực thi bởi return này.
    return map;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getRevenueBreakdownByMethod. Kết quả hoặc ngoại lệ
  //   của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Ánh xạ các cột của dòng SQL hiện tại sang đối tượng Java.
   *
   * @param rs dữ liệu rs dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm mapResultSetToPayment dùng để ánh xạ dòng ResultSet hiện tại thành
  // đối tượng Payment để trả về tầng gọi. Đầu vào: rs là rs. Chữ ký khai báo kết quả kiểu
  // Payment.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // HÀM HIỆN TẠI: mapResultSetToPayment(ResultSet rs)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Payment.java
  // TÌM HÀM   : setPaymentId(int paymentId)
  // TÌM HÀM   : setFolioId(int folioId)
  // TÌM HÀM   : setPaymentType(PaymentType paymentType)
  // TÌM HÀM   : setAmount(BigDecimal amount)
  // TÌM HÀM   : setPaymentMethod(PaymentMethod paymentMethod)
  // TÌM HÀM   : setGatewayRef(String gatewayRef)
  // TÌM HÀM   : setPaymentStatus(PaymentStatus paymentStatus)
  // TÌM HÀM   : setPaidAt(LocalDateTime paidAt)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : findByFolioId(java.sql.Connection conn,int folioId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: mapResultSetToPayment(ResultSet rs)
    // ĐẦU VÀO: ResultSet rs.
    // DATABASE: xem helper được gọi. Theo câu return và phép đọc/gán thực tế; kết quả quay về hàm
    // gọi. DAO không chuyển trang và không tạo HTML.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    // KẾT QUẢ TRONG RAM: Payment. Getter/setter nối cột SQL với trường Java; chưa phải frontend.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // [M5 3 - GIẢI THÍCH CODE] Tạo Payment mới và giữ trong biến payment. Đối tượng ban đầu chưa
    // chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
    //
    // --------------------------------------------------------------------------
    Payment payment = new Payment();
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "payment_id" của dòng SQL hiện tại (mã giao dịch thanh toán)
    //   đọc bằng getInt vào mã giao dịch thanh toán của đối tượng payment qua setPaymentId. Giá trị
    //   này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    payment.setPaymentId(rs.getInt("payment_id"));
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "folio_id" của dòng SQL hiện tại (mã hồ sơ chi phí (folio))
    //   đọc bằng getInt vào mã hồ sơ chi phí (folio) của đối tượng payment qua setFolioId. Giá trị
    //   này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    payment.setFolioId(rs.getInt("folio_id"));
    // [M5 3 - GIẢI THÍCH CODE] Gán enum PaymentType chuyển từ cột "payment_type" của dòng SQL hiện
    //   tại (loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền) đọc bằng getString để Java so
    //   sánh bằng trạng thái chuẩn vào loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền của
    //   đối tượng payment qua setPaymentType. Giá trị này được các bước sau đọc lại qua getter;
    //   setter chưa tự lưu SQL hay chuyển trang.
    payment.setPaymentType(PaymentType.fromDbValue(rs.getString("payment_type")));
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "amount" của dòng SQL hiện tại (số tiền) đọc bằng
    //   getBigDecimal vào số tiền của đối tượng payment qua setAmount. Giá trị này được các bước
    //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    payment.setAmount(rs.getBigDecimal("amount"));
    // [M5 3 - GIẢI THÍCH CODE] Gán enum PaymentMethod chuyển từ cột "payment_method" của dòng SQL
    //   hiện tại (phương thức thanh toán) đọc bằng getString để Java so sánh bằng trạng thái chuẩn
    //   vào phương thức thanh toán của đối tượng payment qua setPaymentMethod. Giá trị này được các
    //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    payment.setPaymentMethod(PaymentMethod.fromDbValue(rs.getString("payment_method")));
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "gateway_ref" của dòng SQL hiện tại (mã tham chiếu giao
    //   dịch) đọc bằng getString vào mã tham chiếu giao dịch của đối tượng payment qua
    //   setGatewayRef. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
    //   chuyển trang.
    payment.setGatewayRef(rs.getString("gateway_ref"));
    // [M5 3 - GIẢI THÍCH CODE] Gán enum PaymentStatus chuyển từ cột "payment_status" của dòng SQL
    //   hiện tại (trạng thái giao dịch) đọc bằng getString để Java so sánh bằng trạng thái chuẩn
    //   vào trạng thái giao dịch của đối tượng payment qua setPaymentStatus. Giá trị này được các
    //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    payment.setPaymentStatus(PaymentStatus.fromDbValue(rs.getString("payment_status")));
    // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột "paid_at" trong dòng ResultSet hiện tại (thời điểm
    //   thanh toán) đọc bằng getObject với kiểu java.time.LocalDateTime.class vào biến ts (giá trị
    //   thời gian đọc từ database). Giá trị được dùng bởi các dòng xử lý tiếp theo.
    java.time.LocalDateTime ts = rs.getObject("paid_at", java.time.LocalDateTime.class);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra giá trị thời gian đọc từ database (ts) đã có dữ liệu (khác
    //   null).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (ts != null) {
      // [M5 3 - GIẢI THÍCH CODE] Gán giá trị thời gian đọc từ database (ts) vào thời điểm thanh
      //   toán của đối tượng payment qua setPaidAt. Giá trị này được các bước sau đọc lại qua
      //   getter; setter chưa tự lưu SQL hay chuyển trang.
      payment.setPaidAt(ts);
    // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả đối tượng giao dịch thanh toán đang giữ trong payment cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return payment;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm mapResultSetToPayment. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp PaymentDaoImpl.
}
