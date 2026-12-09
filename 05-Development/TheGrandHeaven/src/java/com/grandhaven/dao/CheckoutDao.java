/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/CheckoutDao.java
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
 * FILE       : src/java/com/grandhaven/dao/CheckoutDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm requireRole; lockRoom; findGuestProfile.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt CheckoutDao vào com.grandhaven.dao, để Java nhận diện đúng tên đầy
//   đủ và tầng chứa lớp.
package com.grandhaven.dao;

// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;

// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;

/**
 * CheckoutDao khai báo các thao tác truy cập dữ liệu.
 *
 * <p>Layer: DAO
 *
 * <p>Module: 5
 *
 * <p>UC: UC21, UC22, UC23, UC24, UC25
 *
 * <p>BR: BR-02, BR-03
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Interface CheckoutDao là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   requireRole, lockRoom, findGuestProfile, findCheckoutTime, finishBooking, awardLoyalty. Nó quy
//   định dữ liệu nhận vào và kết quả trả ra, chưa thực hiện nghiệp vụ hoặc SQL. Lớp CheckoutDaoImpl
//   triển khai các hàm cùng tên; vì vậy cần mở Impl để giải thích kết quả được tạo thế nào.
public interface CheckoutDao {

  /**
   * Kiểm tra tài khoản active và vai trò được phép bằng truy vấn SQL.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC21/UC22/UC23 — Hợp đồng cho các truy vấn nghiệp vụ checkout dùng chung Connection. Mở
   * CheckoutDaoImpl để chỉ khóa hồ sơ, sửa dòng phí, tra attempt, cập nhật booking tổng hoặc tìm
   * giờ checkout của phòng cuối.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Require role.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi requireRole. Kiểm tra tài khoản có vai trò được phép. Không đạt điều kiện thì luồng dừng
   * bằng lỗi quyền.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / requireRole()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : requireRole
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param accountId mã tài khoản thực hiện thao tác
   * @param role dữ liệu role dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm requireRole dùng để kiểm tra tài khoản đang hoạt động và có vai
  // trò được phép thực hiện thao tác. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: requireRole(Connection conn,int accountId,String role) là hợp đồng
  // nhận Connection conn,int accountId,String role và trả void. Interface chưa chạy nghiệp vụ/SQL;
  // đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : requireRole
  // CHỌN ĐÚNG THAM SỐ: requireRole(Connection conn,int accountId,String role)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void requireRole(Connection conn, int accountId, String role) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutDao.java / lockRoom()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM    : lockRoom
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Khóa dữ liệu phòng trong transaction trước khi kiểm tra hoặc ghi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Lock room.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi lockRoom. Khóa dữ liệu phòng trong transaction để các yêu cầu quyết toán cùng phòng được
   * kiểm soát.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / lockRoom()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : lockRoom
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm lockRoom dùng để đọc và khóa booking, phòng đặt và folio để phối
  // hợp các thao tác checkout trong transaction. Đọc các tham số để xác định dữ liệu đầu vào; các
  // dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: lockRoom(Connection conn,int roomBookingId) là hợp đồng nhận
  // Connection conn,int roomBookingId và trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng
  // Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : lockRoom
  // CHỌN ĐÚNG THAM SỐ: lockRoom(Connection conn,int roomBookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void lockRoom(Connection conn, int roomBookingId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutDao.java / findGuestProfile()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM    : findGuestProfile
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Thực hiện bước findGuestProfile của CheckoutDao.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi findGuestProfile. Kiểm tra quyền của tài khoản đối với booking và lấy mã hồ sơ khách
   * tương ứng.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / findGuestProfile()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : findGuestProfile
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param accountId mã tài khoản thực hiện thao tác
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGuestProfile dùng để xác minh booking thuộc tài khoản khách và
  // lấy mã hồ sơ khách đó. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findGuestProfile(Connection conn,int accountId,int bookingId) là hợp
  // đồng nhận Connection conn,int accountId,int bookingId và trả int. Interface chưa chạy nghiệp
  // vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : findGuestProfile
  // CHỌN ĐÚNG THAM SỐ: findGuestProfile(Connection conn,int accountId,int bookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  int findGuestProfile(Connection conn, int accountId, int bookingId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutDao.java / findCheckoutTime()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM    : findCheckoutTime
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Đọc thời điểm đã trả hết phòng để kiểm tra điều kiện đánh giá.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi findCheckoutTime. Đọc thời điểm checkout của booking để kiểm tra điều kiện gửi đánh giá.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / findCheckoutTime()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : findCheckoutTime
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
  // [M5 3 - GIẢI THÍCH CODE] Hàm findCheckoutTime dùng để lấy thời điểm checkout cuối cùng khi toàn
  // bộ phòng trong booking đã trả. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
  // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findCheckoutTime(Connection conn,int bookingId) là hợp đồng nhận
  // Connection conn,int bookingId và trả java.time.LocalDateTime. Interface chưa chạy nghiệp
  // vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : findCheckoutTime
  // CHỌN ĐÚNG THAM SỐ: findCheckoutTime(Connection conn,int bookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  java.time.LocalDateTime findCheckoutTime(Connection conn, int bookingId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutDao.java / finishBooking()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM    : finishBooking
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Thực hiện bước finishBooking của CheckoutDao.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Finish booking.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi finishBooking. Kiểm tra và xử lý hoàn tất booking tổng sau bước trả phòng.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / finishBooking()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : finishBooking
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
  // [M5 3 - GIẢI THÍCH CODE] Hàm finishBooking dùng để chuyển booking tổng sang Checked-Out khi
  // không còn phòng chưa trả. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: finishBooking(Connection conn,int bookingId) là hợp đồng nhận
  // Connection conn,int bookingId và trả boolean. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl
  // được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : finishBooking
  // CHỌN ĐÚNG THAM SỐ: finishBooking(Connection conn,int bookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  boolean finishBooking(Connection conn, int bookingId) throws SQLException;

  /**
   * Thực hiện bước awardLoyalty của CheckoutDao.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Adds the configured loyalty award to the owner of a completed booking.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi awardLoyalty. Ghi nhận điểm theo điều kiện hoàn tất kỳ nghỉ trong transaction.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / awardLoyalty()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : awardLoyalty
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param connection kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @param points dữ liệu points dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm awardLoyalty dùng để cộng điểm thành viên cho chủ booking đã hoàn
  // tất. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được
  // tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: awardLoyalty(Connection connection,int bookingId,int points) là hợp
  // đồng nhận Connection connection,int bookingId,int points và trả void. Interface chưa chạy
  // nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : awardLoyalty
  // CHỌN ĐÚNG THAM SỐ: awardLoyalty(Connection connection,int bookingId,int points)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void awardLoyalty(Connection connection, int bookingId, int points) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutDao.java / updateLineItem()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM    : updateLineItem
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Cập nhật dòng phí theo cả mã folio và mã dòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Update line item.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / updateLineItem()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : updateLineItem
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   * @param lineItemId mã dòng phí cần điều chỉnh
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateLineItem dùng để cập nhật số tiền của đúng dòng phí thuộc
  // đúng folio. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
  // được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateLineItem(Connection conn,int folioId,int
  // lineItemId,java.math.BigDecimal amount) là hợp đồng nhận Connection conn,int folioId,int
  // lineItemId,java.math.BigDecimal amount và trả void. Interface chưa chạy nghiệp vụ/SQL; đối
  // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : updateLineItem
  // CHỌN ĐÚNG THAM SỐ: updateLineItem(Connection conn,int folioId,int lineItemId,BigDecimal amount)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void updateLineItem(Connection conn, int folioId, int lineItemId, java.math.BigDecimal amount)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutDao.java / requireNoGatewayPayment()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM    : requireNoGatewayPayment
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Kiểm tra các lần quyết toán đang chờ hoặc cần tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Require no gateway payment.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi requireNoGatewayPayment. Kiểm tra hồ sơ còn giao dịch cổng thanh toán đang vướng trước
   * khi tạo hoặc thay đổi lần quyết toán.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / requireNoGatewayPayment()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : requireNoGatewayPayment
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm requireNoGatewayPayment dùng để chặn thao tác khi đang có quyết
  // toán Pending hoặc Pending Reconciliation. Đọc các tham số để xác định dữ liệu đầu vào; các
  // dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: requireNoGatewayPayment(Connection conn,int folioId) là hợp đồng nhận
  // Connection conn,int folioId và trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được
  // khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : requireNoGatewayPayment
  // CHỌN ĐÚNG THAM SỐ: requireNoGatewayPayment(Connection conn,int folioId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void requireNoGatewayPayment(Connection conn, int folioId) throws SQLException;

  /**
   * Tìm lần thanh toán VNPay theo mã tham chiếu.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / findGatewayPayment()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : findGatewayPayment
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param reference mã tham chiếu của giao dịch
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGatewayPayment dùng để tìm giao dịch quyết toán VNPay theo mã
  // tham chiếu và khóa bản ghi để kiểm tra. Đọc các tham số để xác định dữ liệu đầu vào; các dòng
  // bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findGatewayPayment(Connection conn,String reference) là hợp đồng nhận
  // Connection conn,String reference và trả com.grandhaven.dto.request.PaymentRequest. Interface
  // chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : findGatewayPayment
  // CHỌN ĐÚNG THAM SỐ: findGatewayPayment(Connection conn,String reference)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  com.grandhaven.dto.request.PaymentRequest findGatewayPayment(Connection conn, String reference)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutDao.java / findFinalPayment()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM    : findFinalPayment
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Tìm lần quyết toán theo mã tham chiếu và phương thức.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Finds one final-settlement payment by its internal reference while retaining a row lock.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / findFinalPayment()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : findFinalPayment
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Chỉ câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param reference mã tham chiếu của giao dịch
   * @param paymentMethod phương thức thu tiền của lần giao dịch
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm findFinalPayment dùng để tìm giao dịch quyết toán theo mã tham
  // chiếu cùng phương thức thanh toán. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findFinalPayment(Connection conn,String reference,String
  // paymentMethod) là hợp đồng nhận Connection conn,String reference,String paymentMethod và trả
  // com.grandhaven.dto.request.PaymentRequest. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl
  // được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : findFinalPayment
  // CHỌN ĐÚNG THAM SỐ: findFinalPayment(Connection conn,String reference,String paymentMethod)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  com.grandhaven.dto.request.PaymentRequest findFinalPayment(
      // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chữ ký hàm findFinalPayment: Connection conn, String
      //   reference, String paymentMethod) throws SQLException. Các tham số truyền vào cùng lời
      //   gọi, chưa có SQL được chạy ở đây.
      Connection conn, String reference, String paymentMethod) throws SQLException;

  /**
   * Ghi trạng thái mới của lần thanh toán VNPay.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Update gateway payment.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / updateGatewayPayment()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : updateGatewayPayment
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param reference mã tham chiếu của giao dịch
   * @param status dữ liệu status dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateGatewayPayment dùng để cập nhật trạng thái giao dịch VNPay
  // còn chờ và thời điểm thanh toán. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateGatewayPayment(Connection conn,String reference,String status)
  // là hợp đồng nhận Connection conn,String reference,String status và trả void. Interface chưa
  // chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : updateGatewayPayment
  // CHỌN ĐÚNG THAM SỐ: updateGatewayPayment(Connection conn,String reference,String status)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void updateGatewayPayment(Connection conn, String reference, String status) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : CheckoutDao.java / updateFinalPaymentStatus()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM    : updateFinalPaymentStatus
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Ghi trạng thái mới của lần quyết toán theo tham chiếu.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / updateFinalPaymentStatus()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : updateFinalPaymentStatus
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param reference mã tham chiếu của giao dịch
   * @param paymentMethod phương thức thu tiền của lần giao dịch
   * @param status dữ liệu status dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm updateFinalPaymentStatus dùng để cập nhật trạng thái lần quyết
  // toán theo đúng tham chiếu và phương thức. Đọc các tham số để xác định dữ liệu đầu vào; các
  // dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateFinalPaymentStatus(Connection conn,String reference,String
  // paymentMethod,String status) là hợp đồng nhận Connection conn,String reference,String
  // paymentMethod,String status và trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được
  // khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : updateFinalPaymentStatus
  // CHỌN ĐÚNG THAM SỐ: updateFinalPaymentStatus(Connection conn,String reference,String paymentMethod,String status)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  void updateFinalPaymentStatus(
      // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chữ ký hàm updateFinalPaymentStatus: Connection conn,
      //   String reference, String paymentMethod, String status) throws SQLException. Các tham số
      //   truyền vào cùng lời gọi, chưa có SQL được chạy ở đây.
      Connection conn, String reference, String paymentMethod, String status) throws SQLException;

  /**
   * Thực hiện bước findGuestEmail của CheckoutDao.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : CheckoutDao.java / findGuestEmail()
   * MỞ FILE    : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
   * TÌM HÀM    : findGuestEmail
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
  // [M5 3 - GIẢI THÍCH CODE] Hàm findGuestEmail dùng để đọc địa chỉ email của chủ booking để gửi
  // tóm tắt sau checkout. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết
  // kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findGuestEmail(Connection conn,int bookingId) là hợp đồng nhận
  // Connection conn,int bookingId và trả String. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl
  // được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
  // TÌM HÀM : findGuestEmail
  // CHỌN ĐÚNG THAM SỐ: findGuestEmail(Connection conn,int bookingId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  String findGuestEmail(Connection conn, int bookingId) throws SQLException;
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp CheckoutDao.
}
