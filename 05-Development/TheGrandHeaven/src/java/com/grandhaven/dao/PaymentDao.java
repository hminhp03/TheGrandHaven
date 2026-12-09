/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/PaymentDao.java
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
 * FILE       : src/java/com/grandhaven/dao/PaymentDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm findByFolioId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt PaymentDao vào com.grandhaven.dao, để Java nhận diện đúng tên đầy đủ
//   và tầng chứa lớp.
package com.grandhaven.dao;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.model.Payment để dùng kiểu dữ liệu hoặc hợp đồng
//   Payment trong các khai báo và lời gọi phía dưới.
import com.grandhaven.model.Payment;
// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.List để khai báo danh sách có thứ tự.
import java.util.List;

/**
 * DAO Interface cho bảng payment trong resort.sql.
 *
 * <p>Layer: DAO
 *
 * <p>Module: 5 — Consolidated Checkout &amp; Analytics
 *
 * <p>UC: UC22, UC24
 *
 * <p>BR: Không có
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Interface PaymentDao là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   findByFolioId, sumCompletedPaymentsByFolioId, insert, getTotalSettledRevenue,
//   getRevenueBreakdownByMethod. Nó quy định dữ liệu nhận vào và kết quả trả ra, chưa thực hiện
//   nghiệp vụ hoặc SQL. Lớp PaymentDaoImpl triển khai các hàm cùng tên; vì vậy cần mở Impl để giải
//   thích kết quả được tạo thế nào.
public interface PaymentDao {
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : PaymentDao.java / findByFolioId()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM    : findByFolioId
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------

  /**
   * Find by folio id.
   *
   * @param folioId folio id
   * @return the requested value or operation result
   * @throws SQLException if validation, persistence or the requested operation fails
   */
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng hợp
  //   hoặc hiển thị hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  //   biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  List<Payment> findByFolioId(int folioId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : PaymentDao.java / findByFolioId()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM    : findByFolioId
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Find by folio id.
   *
   * @param conn conn
   * @param folioId folio id
   * @return the requested value or operation result
   * @throws SQLException if validation, persistence or the requested operation fails
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng hợp
  // hoặc hiển thị hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findByFolioId(java.sql.Connection conn,int folioId) là hợp đồng nhận
  // java.sql.Connection conn,int folioId và trả List<Payment>. Interface chưa chạy nghiệp vụ/SQL;
  // đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM : findByFolioId
  // CHỌN ĐÚNG THAM SỐ: findByFolioId(java.sql.Connection conn,int folioId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  List<Payment> findByFolioId(java.sql.Connection conn, int folioId) throws SQLException;

  /**
   * Sum completed payments by folio id.
   *
   * @param folioId folio id
   * @return the requested value or operation result
   * @throws SQLException if validation, persistence or the requested operation fails
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm sumCompletedPaymentsByFolioId dùng để cộng amount của các payment
  // Completed thuộc một folio. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/PaymentDao.java
  // HÀM HIỆN TẠI: sumCompletedPaymentsByFolioId(int folioId)
  // MỞ FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : sumCompletedPaymentsByFolioId(int folioId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
  // SQL/nghiệp vụ.
  //
  // --------------------------------------------------------------------------
  BigDecimal sumCompletedPaymentsByFolioId(int folioId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : PaymentDao.java / insert()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM    : insert
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Insert.
   *
   * @param conn conn
   * @param payment payment
   * @throws SQLException if validation, persistence or the requested operation fails
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hợp đồng insert khai báo tên chức năng, dữ liệu đầu vào và kiểu kết
  // quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở PaymentDaoImpl.java và tìm đúng
  // hàm insert để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
  // transaction của Service.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: insert(Connection conn,Payment payment) là hợp đồng nhận Connection
  // conn,Payment payment và trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi
  // tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM : insert
  // CHỌN ĐÚNG THAM SỐ: insert(Connection conn,Payment payment)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void insert(Connection conn, Payment payment) throws SQLException;

  /** UC24: Tổng doanh thu đã quyết toán hoàn tất. */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm getTotalSettledRevenue dùng để cộng các giao dịch Completed thuộc
  // folio Paid và trừ khoản Refund. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/PaymentDao.java
  // HÀM HIỆN TẠI: getTotalSettledRevenue()
  // MỞ FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : getTotalSettledRevenue()
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
  // SQL/nghiệp vụ.
  //
  // --------------------------------------------------------------------------
  BigDecimal getTotalSettledRevenue() throws SQLException;

  /** UC24: Doanh thu theo phương thức thanh toán. */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm getRevenueBreakdownByMethod dùng để nhóm tiền thu ròng theo phương
  // thức, coi Refund là khoản trừ. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
  // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/PaymentDao.java
  // HÀM HIỆN TẠI: getRevenueBreakdownByMethod()
  // MỞ FILE   : src/java/com/grandhaven/dao/impl/PaymentDaoImpl.java
  // TÌM HÀM   : getRevenueBreakdownByMethod()
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
  // SQL/nghiệp vụ.
  //
  // --------------------------------------------------------------------------
  java.util.Map<String, BigDecimal> getRevenueBreakdownByMethod() throws SQLException;
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp PaymentDao.
}
