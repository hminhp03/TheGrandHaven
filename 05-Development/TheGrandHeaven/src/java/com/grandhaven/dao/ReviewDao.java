/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/ReviewDao.java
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
 * FILE       : src/java/com/grandhaven/dao/ReviewDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm findByBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt ReviewDao vào com.grandhaven.dao, để Java nhận diện đúng tên đầy đủ
//   và tầng chứa lớp.
package com.grandhaven.dao;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.model.Review để dùng kiểu dữ liệu hoặc hợp đồng
//   Review trong các khai báo và lời gọi phía dưới.
import com.grandhaven.model.Review;

// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;

/**
 * ReviewDao khai báo các thao tác truy cập dữ liệu.
 *
 * <p>Layer: DAO
 *
 * <p>Module: 5
 *
 * <p>UC: UC23
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * DAO Interface cho bảng review trong resort.sql.
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Interface ReviewDao là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   findByBookingId, insert, existsByBookingId, getAverageRating. Nó quy định dữ liệu nhận vào và
//   kết quả trả ra, chưa thực hiện nghiệp vụ hoặc SQL. Lớp ReviewDaoImpl triển khai các hàm cùng
//   tên; vì vậy cần mở Impl để giải thích kết quả được tạo thế nào.
public interface ReviewDao {

  /**
   * Đọc bản ghi theo mã kỳ nghỉ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: Service gọi insert để ghi review rồi dùng findByBookingId khi trang GET lại. Mở
   * ReviewDaoImpl để chỉ câu INSERT, SELECT và cách gán Booking ID.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : ReviewDao.java / findByBookingId()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
   * TÌM HÀM    : findByBookingId
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByBookingId dùng để đọc đánh giá đã lưu theo booking để hiển
  //   thị hoặc kiểm tra trùng. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  //   biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  Review findByBookingId(int bookingId) throws SQLException;

  /**
   * Đọc bản ghi theo mã kỳ nghỉ.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : ReviewDao.java / findByBookingId()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
   * TÌM HÀM    : findByBookingId
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByBookingId dùng để đọc đánh giá đã lưu theo booking để hiển
  // thị hoặc kiểm tra trùng. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findByBookingId(java.sql.Connection conn,int bookingId) là hợp đồng
  // nhận java.sql.Connection conn,int bookingId và trả Review. Interface chưa chạy nghiệp vụ/SQL;
  // đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM : findByBookingId
  // CHỌN ĐÚNG THAM SỐ: findByBookingId(java.sql.Connection conn,int bookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  Review findByBookingId(java.sql.Connection conn, int bookingId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : ReviewDao.java / insert()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM    : insert
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Ghi dữ liệu vào bảng qua PreparedStatement và Connection được chọn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Insert.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : ReviewDao.java / insert()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
   * TÌM HÀM    : insert
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param review dữ liệu review dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // [M5 3 - GIẢI THÍCH CODE] Hợp đồng insert khai báo tên chức năng, dữ liệu đầu vào và kiểu kết
  //   quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở ReviewDaoImpl.java và tìm đúng
  //   hàm insert để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
  //   transaction của Service.
  void insert(Review review) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : ReviewDao.java / insert()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM    : insert
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Ghi dữ liệu vào bảng qua PreparedStatement và Connection được chọn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Insert.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: Overload nhận Connection dùng chung với bước kiểm tra booking và ghi audit trong
   * transaction của ReviewServiceImpl.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : ReviewDao.java / insert()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
   * TÌM HÀM    : insert
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param review dữ liệu review dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hợp đồng insert khai báo tên chức năng, dữ liệu đầu vào và kiểu kết
  // quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở ReviewDaoImpl.java và tìm đúng
  // hàm insert để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
  // transaction của Service.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: insert(java.sql.Connection conn,Review review) là hợp đồng nhận
  // java.sql.Connection conn,Review review và trả void. Interface chưa chạy nghiệp vụ/SQL; đối
  // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM : insert
  // CHỌN ĐÚNG THAM SỐ: insert(Connection conn,Review review)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void insert(java.sql.Connection conn, Review review) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : ReviewDao.java / existsByBookingId()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM    : existsByBookingId
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Kiểm tra kỳ nghỉ đã có bản ghi đánh giá hay chưa.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Exists by booking id.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi existsByBookingId. Kiểm tra booking đã có đánh giá để ngăn gửi lần nữa.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : ReviewDao.java / existsByBookingId()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
   * TÌM HÀM    : existsByBookingId
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // [M5 3 - GIẢI THÍCH CODE] Hàm existsByBookingId dùng để kiểm tra booking đã có đánh giá hay
  //   chưa. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được
  //   tính, lấy từ DAO hay ghi xuống database.
  boolean existsByBookingId(int bookingId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : ReviewDao.java / existsByBookingId()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM    : existsByBookingId
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Kiểm tra kỳ nghỉ đã có bản ghi đánh giá hay chưa.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Exists by booking id.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi existsByBookingId. Kiểm tra booking đã có đánh giá để ngăn gửi lần nữa.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : ReviewDao.java / existsByBookingId()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
   * TÌM HÀM    : existsByBookingId
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm existsByBookingId dùng để kiểm tra booking đã có đánh giá hay
  // chưa. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được
  // tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: existsByBookingId(java.sql.Connection conn,int bookingId) là hợp đồng
  // nhận java.sql.Connection conn,int bookingId và trả boolean. Interface chưa chạy nghiệp vụ/SQL;
  // đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM : existsByBookingId
  // CHỌN ĐÚNG THAM SỐ: existsByBookingId(java.sql.Connection conn,int bookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  boolean existsByBookingId(java.sql.Connection conn, int bookingId) throws SQLException;

  /**
   * Đọc trường averageRating của đối tượng hiện tại.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : ReviewDao.java / getAverageRating()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
   * TÌM HÀM    : getAverageRating
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @return averageRating của đối tượng hiện tại
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // [M5 3 - GIẢI THÍCH CODE] Hàm getAverageRating dùng để tính điểm sao trung bình từ bảng review.
  //   Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được tính,
  //   lấy từ DAO hay ghi xuống database.
  double getAverageRating() throws SQLException;
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp ReviewDao.
}
