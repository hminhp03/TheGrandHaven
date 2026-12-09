/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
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
 * FILE       : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm findByBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt ReviewDaoImpl vào com.grandhaven.dao.impl, để Java nhận diện đúng
//   tên đầy đủ và tầng chứa lớp.
package com.grandhaven.dao.impl;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dao.ReviewDao để dùng kiểu dữ liệu hoặc hợp đồng
//   ReviewDao trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dao.ReviewDao;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.model.Review để dùng kiểu dữ liệu hoặc hợp đồng
//   Review trong các khai báo và lời gọi phía dưới.
import com.grandhaven.model.Review;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.util.DbContext để lấy kết nối database ở overload
//   tự mở kết nối.
import com.grandhaven.util.DbContext;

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
 * ReviewDaoImpl thực hiện truy vấn và ghi dữ liệu theo hợp đồng DAO.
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
 * Implementation of ReviewDao for table [review].
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : ReviewDaoImpl.java
 * MỞ FILE    : src/java/com/grandhaven/model/Review.java
 * TÌM HÀM    : getStarRating
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Chỉ trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : ReviewDaoImpl.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
 * TÌM HÀM    : submitReview
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp ReviewDaoImpl triển khai các thao tác DAO; Service gọi qua
//   interface tương ứng.
public class ReviewDaoImpl implements ReviewDao {

  /**
   * Đọc bản ghi theo mã kỳ nghỉ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: insert ghi một đánh giá. findByBookingId đọc lại theo Booking ID sau khi Servlet
   * redirect. Khi chỉ SQL, đi từ lần lượt các tham số hồ sơ khách, Booking ID, sao, nhận xét và
   * thời điểm gửi đến executeUpdate.
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByBookingId dùng để đọc đánh giá đã lưu theo booking để hiển
  //   thị hoặc kiểm tra trùng. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  //   biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByBookingId dùng để đọc đánh giá đã lưu theo booking để hiển
  //   thị hoặc kiểm tra trùng. Đầu vào: bookingId là mã lượt đặt tổng. Chữ ký khai báo kết quả kiểu
  //   Review.
  public Review findByBookingId(int bookingId) throws SQLException {
    // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này; try-with-resources
    //   đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối bên gọi truyền vào.
    try (Connection conn = DbContext.getConnection()) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi findByBookingId(conn, bookingId) và trả kết quả về bên gọi.
      //   Đây là chuyển sang overload dùng Connection để tái sử dụng phần SQL.
      return findByBookingId(conn, bookingId);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findByBookingId. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Đọc bản ghi theo mã kỳ nghỉ.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByBookingId dùng để đọc đánh giá đã lưu theo booking để hiển
  // thị hoặc kiểm tra trùng. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
  // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // HÀM HIỆN TẠI: findByBookingId(java.sql.Connection conn,int bookingId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : mapResultSetToReview(ResultSet rs)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : getReviewByBookingId(int bookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findByBookingId dùng để đọc đánh giá đã lưu theo booking để hiển
  //   thị hoặc kiểm tra trùng. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; bookingId là
  //   mã lượt đặt tổng. Chữ ký khai báo kết quả kiểu Review.
  public Review findByBookingId(java.sql.Connection conn, int bookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findByBookingId(java.sql.Connection conn,int bookingId)
    // ĐẦU VÀO: java.sql.Connection conn,int bookingId.
    // DATABASE: review. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC đọc cột
    // rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới; kết quả
    // quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : mapResultSetToReview
    // CHỌN ĐÚNG THAM SỐ: mapResultSetToReview(ResultSet rs)
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : getReviewByBookingId
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    // Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    // mới thực thi trên database.
    //
    // --------------------------------------------------------------------------
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT review_id, guest_profile_id, booking_id,
        //   star_rating,'; các cột/alias: review_id là mã đánh giá; guest_profile_id là mã hồ sơ
        //   khách; booking_id là mã lượt đặt tổng; star_rating là điểm sao khách chọn.
        "SELECT review_id, guest_profile_id, booking_id, star_rating, "
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'review_text, submitted_at FROM review WHERE
            //   booking_id = ?'; các cột/alias: review_text là nội dung nhận xét của khách;
            //   submitted_at là thời điểm gửi đánh giá; booking_id là mã lượt đặt tổng.
            + "review_text, submitted_at FROM review WHERE booking_id = ?";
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
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp tục theo
        //   code bên dưới.
        if (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Gọi mapResultSetToReview(rs) và trả kết quả về bên gọi. Hàm
          //   ánh xạ đọc cột của dòng ResultSet hiện tại thành đối tượng Java.
          return mapResultSetToReview(rs);
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả null, tức chưa có giá trị/không tìm thấy dữ liệu cho hàm gọi.
    //   Giá trị này báo không tìm thấy dữ liệu.
    return null;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findByBookingId. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Ghi dữ liệu vào bảng qua PreparedStatement và Connection được chọn.
   *
   * @param review dữ liệu review dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên dịch
  // kiểm tra đúng chữ ký.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // HÀM HIỆN TẠI: insert(Review review)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Review review)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm insert dùng để ghi review vào database bằng dữ liệu đối tượng
  //   truyền vào. Đầu vào: review là đối tượng đánh giá. Chữ ký khai báo kết quả kiểu void.
  public void insert(Review review) throws SQLException {
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : ReviewDaoImpl.java / insert()
    // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
    // TÌM HÀM    : insert
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Mở kết nối riêng từ DbContext cho overload này; try-with-resources
    // đóng kết nối khi kết thúc. Overload nhận Connection sẽ dùng kết nối bên gọi truyền vào.
    //
    // --------------------------------------------------------------------------
    try (Connection conn = DbContext.getConnection()) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi insert(conn, review) để chuyển sang overload nhận Connection;
      //   dữ liệu dùng cùng kết nối trong khối hiện tại.
      insert(conn, review);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm insert. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Ghi dữ liệu vào bảng qua PreparedStatement và Connection được chọn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC23: SQL lưu đánh giá theo Booking ID và hồ sơ khách. Sau redirect, GET đọc lại dòng này để
   * hiện số sao và nhận xét.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận model Review đã được Service kiểm tra. Câu INSERT liệt kê các cột của bảng review, rồi
   * PreparedStatement gán mã khách, booking, số sao và nhận xét vào các tham số theo đúng thứ tự.
   * executeUpdate ghi bản ghi. Transaction được Service commit sau bước lưu và audit, nên lần GET
   * tiếp theo có thể đọc và hiển thị đánh giá đã gửi.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param review dữ liệu review dùng trong bước xử lý này
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Đánh dấu hàm phía dưới triển khai hợp đồng interface; trình biên dịch
  // kiểm tra đúng chữ ký.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // HÀM HIỆN TẠI: insert(Connection conn,Review review)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Review.java
  // TÌM HÀM   : getGuestProfileId()
  // TÌM HÀM   : getBookingId()
  // TÌM HÀM   : getStarRating()
  // TÌM HÀM   : getReviewText()
  // TÌM HÀM   : getSubmittedAt()
  // TÌM HÀM   : setReviewId(int reviewId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm insert dùng để ghi review vào database bằng dữ liệu đối tượng
  //   truyền vào. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; review là đối tượng đánh
  //   giá. Chữ ký khai báo kết quả kiểu void.
  public void insert(Connection conn, Review review) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: insert(Connection conn,Review review)
    // ĐẦU VÀO: Connection conn,Review review.
    // DATABASE: review. executeUpdate ghi dữ liệu và trả số dòng ảnh hưởng; getGeneratedKeys, nếu
    // có, lấy khóa vừa tạo. Setter chưa phải UPDATE. Connection truyền vào thuộc transaction của
    // Service; DAO không tự commit toàn bộ nghiệp vụ.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : ReviewDaoImpl.java / insert()
    // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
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
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'INSERT INTO review (guest_profile_id, booking_id,
        //   star_rating,'; các cột/alias: guest_profile_id là mã hồ sơ khách; booking_id là mã lượt
        //   đặt tổng; star_rating là điểm sao khách chọn.
        "INSERT INTO review (guest_profile_id, booking_id, star_rating, "
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'review_text, submitted_at) VALUES (?, ?, ?, ?,
            //   ?)'; các cột/alias: review_text là nội dung nhận xét của khách; submitted_at là
            //   thời điểm gửi đánh giá.
            + "review_text, submitted_at) VALUES (?, ?, ?, ?, ?)";
    // [M5 3 - GIẢI THÍCH CODE] Bắt đầu try-with-resources cho PreparedStatement; phần khởi tạo nằm
    //   ở dòng tiếp theo và statement tự đóng khi rời khối.
    try (PreparedStatement ps =
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
        //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. Yêu cầu JDBC trả
        //   mã tự tăng sau INSERT.
        conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán mã hồ sơ khách đọc qua review.getGuestProfileId() vào tham số
      //   ? thứ 1 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(1, review.getGuestProfileId());
      // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng đọc qua review.getBookingId() vào tham số ?
      //   thứ 2 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(2, review.getBookingId());
      // [M5 3 - GIẢI THÍCH CODE] Gán điểm sao khách chọn đọc qua review.getStarRating() vào tham số
      //   ? thứ 3 bằng ps.setInt. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setInt(3, review.getStarRating());
      // [M5 3 - GIẢI THÍCH CODE] Gán nội dung nhận xét của khách đọc qua review.getReviewText() vào
      //   tham số ? thứ 4 bằng ps.setString. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn
      //   bị.
      ps.setString(4, review.getReviewText());
      // [M5 3 - GIẢI THÍCH CODE] Gán thời điểm gửi đánh giá đọc qua review.getSubmittedAt() vào
      //   tham số ? thứ 5 bằng ps.setObject. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn
      //   bị.
      ps.setObject(5, review.getSubmittedAt());
      // [M5 3 - GIẢI THÍCH CODE] Thực thi INSERT/UPDATE/DELETE đã chuẩn bị với các tham số vừa gán.
      //   Dòng này không chứa lệnh commit; việc commit phụ thuộc cấu hình Connection và transaction
      //   của tầng gọi.
      ps.executeUpdate();
      // [M5 3 - GIẢI THÍCH CODE] Đọc ResultSet chứa khóa tự tăng của lệnh INSERT vừa chạy;
      //   try-with-resources đóng ResultSet sau khi đọc xong.
      try (ResultSet rs = ps.getGeneratedKeys()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp tục theo
        //   code bên dưới.
        if (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 1 của dòng SQL hiện tại đọc bằng getInt vào mã đánh
          //   giá của đối tượng review qua setReviewId. Giá trị này được các bước sau đọc lại qua
          //   getter; setter chưa tự lưu SQL hay chuyển trang.
          review.setReviewId(rs.getInt(1));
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
   * Kiểm tra kỳ nghỉ đã có bản ghi đánh giá hay chưa.
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm existsByBookingId dùng để kiểm tra booking đã có đánh giá hay
  // chưa. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được
  // tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // HÀM HIỆN TẠI: existsByBookingId(int bookingId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : existsByBookingId(java.sql.Connection conn,int bookingId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm existsByBookingId dùng để kiểm tra booking đã có đánh giá hay
  //   chưa. Đầu vào: bookingId là mã lượt đặt tổng. Chữ ký khai báo kết quả kiểu boolean.
  public boolean existsByBookingId(int bookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : ReviewDaoImpl.java / existsByBookingId()
    // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
    // TÌM HÀM    : existsByBookingId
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
      // ĐANG XEM   : ReviewDaoImpl.java / existsByBookingId()
      // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
      // TÌM HÀM    : existsByBookingId
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // [M5 3 - GIẢI THÍCH CODE] Gọi existsByBookingId(conn, bookingId) và trả kết quả về bên gọi.
      // Đây là chuyển sang overload dùng Connection để tái sử dụng phần SQL.
      //
      // --------------------------------------------------------------------------
      return existsByBookingId(conn, bookingId);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm existsByBookingId. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Kiểm tra kỳ nghỉ đã có bản ghi đánh giá hay chưa.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm existsByBookingId dùng để kiểm tra booking đã có đánh giá hay
  // chưa. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được
  // tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // HÀM HIỆN TẠI: existsByBookingId(java.sql.Connection conn,int bookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm existsByBookingId dùng để kiểm tra booking đã có đánh giá hay
  //   chưa. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; bookingId là mã lượt đặt tổng.
  //   Chữ ký khai báo kết quả kiểu boolean.
  public boolean existsByBookingId(java.sql.Connection conn, int bookingId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: existsByBookingId(java.sql.Connection conn,int bookingId)
    // ĐẦU VÀO: java.sql.Connection conn,int bookingId.
    // DATABASE: review. executeQuery trả ResultSet. rs.next() xác định có dòng; getter JDBC đọc cột
    // rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của nhánh bên dưới; kết quả
    // quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : ReviewDaoImpl.java / existsByBookingId()
    // MỞ FILE    : src/java/com/grandhaven/dao/ReviewDao.java
    // TÌM HÀM    : existsByBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT COUNT(*) FROM review WHERE booking_id = ?';
    // COUNT(*) đếm các dòng thỏa điều kiện. các cột/alias: booking_id là mã lượt đặt tổng.
    //
    // --------------------------------------------------------------------------
    String sql = "SELECT COUNT(*) FROM review WHERE booking_id = ?";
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
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp tục theo
        //   code bên dưới.
        if (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Trả rs.getInt(1) > 0 về tầng gọi. Số đếm > 0 cho biết đã có
          //   bản ghi đánh giá.
          return rs.getInt(1) > 0;
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả false (sai) cho hàm gọi. Không có câu SQL mới được thực thi bởi
    //   return này.
    return false;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm existsByBookingId. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Đọc trường averageRating của đối tượng hiện tại.
   *
   * @return averageRating của đối tượng hiện tại
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm getAverageRating dùng để tính điểm sao trung bình từ bảng review.
  // Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được tính,
  // lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // HÀM HIỆN TẠI: getAverageRating()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : averageRating (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm getAverageRating dùng để tính điểm sao trung bình từ bảng review.
  //   Chữ ký khai báo kết quả kiểu double.
  public double getAverageRating() throws SQLException {

    // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT COALESCE(AVG(CAST(star_rating AS FLOAT)), 0.0) FROM
    //   review'; AVG tính điểm trung bình. COALESCE dùng giá trị dự phòng khi dữ liệu NULL. các
    //   cột/alias: star_rating là điểm sao khách chọn.
    String sql = "SELECT COALESCE(AVG(CAST(star_rating AS FLOAT)), 0.0) FROM review";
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
        //   getDouble về tầng gọi.
        return rs.getDouble(1);
      // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả giá trị 0.0 cho hàm gọi. Không có câu SQL mới được thực thi bởi
    //   return này.
    return 0.0;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAverageRating. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Ánh xạ các cột của dòng SQL hiện tại sang đối tượng Java.
   *
   * @param rs dữ liệu rs dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm mapResultSetToReview dùng để ánh xạ dòng ResultSet hiện tại thành
  // đối tượng Review để trả về tầng gọi. Đầu vào: rs là rs. Chữ ký khai báo kết quả kiểu Review.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // HÀM HIỆN TẠI: mapResultSetToReview(ResultSet rs)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/model/Review.java
  // TÌM HÀM   : setReviewId(int reviewId)
  // TÌM HÀM   : setGuestProfileId(int guestProfileId)
  // TÌM HÀM   : setBookingId(int bookingId)
  // TÌM HÀM   : setStarRating(int starRating)
  // TÌM HÀM   : setReviewText(String reviewText)
  // TÌM HÀM   : setSubmittedAt(LocalDateTime submittedAt)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : findByBookingId(java.sql.Connection conn,int bookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  private Review mapResultSetToReview(ResultSet rs) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: mapResultSetToReview(ResultSet rs)
    // ĐẦU VÀO: ResultSet rs.
    // DATABASE: xem helper được gọi. Theo câu return và phép đọc/gán thực tế; kết quả quay về hàm
    // gọi. DAO không chuyển trang và không tạo HTML.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    // KẾT QUẢ TRONG RAM: Review. Getter/setter nối cột SQL với trường Java; chưa phải frontend.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // [M5 3 - GIẢI THÍCH CODE] Tạo Review mới và giữ trong biến r. Đối tượng ban đầu chưa chứa dữ
    // liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
    //
    // --------------------------------------------------------------------------
    Review r = new Review();
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "review_id" của dòng SQL hiện tại (mã đánh giá) đọc bằng
    //   getInt vào mã đánh giá của đối tượng r qua setReviewId. Giá trị này được các bước sau đọc
    //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setReviewId(rs.getInt("review_id"));
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "guest_profile_id" của dòng SQL hiện tại (mã hồ sơ khách)
    //   đọc bằng getInt vào mã hồ sơ khách của đối tượng r qua setGuestProfileId. Giá trị này được
    //   các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setGuestProfileId(rs.getInt("guest_profile_id"));
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "booking_id" của dòng SQL hiện tại (mã lượt đặt tổng) đọc
    //   bằng getInt vào mã lượt đặt tổng của đối tượng r qua setBookingId. Giá trị này được các
    //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setBookingId(rs.getInt("booking_id"));
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "star_rating" của dòng SQL hiện tại (điểm sao khách chọn)
    //   đọc bằng getInt vào điểm sao khách chọn của đối tượng r qua setStarRating. Giá trị này được
    //   các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setStarRating(rs.getInt("star_rating"));
    // [M5 3 - GIẢI THÍCH CODE] Gán cột "review_text" của dòng SQL hiện tại (nội dung nhận xét của
    //   khách) đọc bằng getString vào nội dung nhận xét của khách của đối tượng r qua
    //   setReviewText. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
    //   chuyển trang.
    r.setReviewText(rs.getString("review_text"));
    // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cột "submitted_at" trong dòng ResultSet hiện tại (thời
    //   điểm gửi đánh giá) đọc bằng getObject với kiểu java.time.LocalDateTime.class vào biến ts
    //   (giá trị thời gian đọc từ database). Giá trị được dùng bởi các dòng xử lý tiếp theo.
    java.time.LocalDateTime ts = rs.getObject("submitted_at", java.time.LocalDateTime.class);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra giá trị thời gian đọc từ database (ts) đã có dữ liệu (khác
    //   null).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (ts != null) {
      // [M5 3 - GIẢI THÍCH CODE] Gán giá trị thời gian đọc từ database (ts) vào thời điểm gửi đánh
      //   giá của đối tượng r qua setSubmittedAt. Giá trị này được các bước sau đọc lại qua getter;
      //   setter chưa tự lưu SQL hay chuyển trang.
      r.setSubmittedAt(ts);
    // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả đối tượng kết quả đã điền dữ liệu cho hàm gọi. Không có câu SQL
    //   mới được thực thi bởi return này.
    return r;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm mapResultSetToReview. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp ReviewDaoImpl.
}
