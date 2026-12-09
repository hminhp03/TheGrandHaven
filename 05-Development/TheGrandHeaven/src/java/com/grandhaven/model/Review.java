/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/model/Review.java
 * VAI TRÒ: Model/DTO giữ dữ liệu trong RAM; getter/setter không tự SELECT/UPDATE.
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
 * FILE       : src/java/com/grandhaven/model/Review.java
 * VAI TRÒ    : Model chứa dữ liệu Java; setter chưa tự ghi database.
 * BẮT ĐẦU    : Ctrl+F tìm getReviewId; setReviewId; getGuestProfileId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt Review vào com.grandhaven.model, để Java nhận diện đúng tên đầy đủ
//   và tầng chứa lớp.
package com.grandhaven.model;

// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDateTime để mang thời điểm có ngày và giờ.
import java.time.LocalDateTime;

/**
 * Review ánh xạ dữ liệu nghiệp vụ giữa DAO và Service.
 *
 * <p>Layer: Model
 *
 * <p>Module: 5
 *
 * <p>UC: UC23
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Em dùng Review để mang mã khách, booking, số sao và nhận xét tới DAO. Service kiểm tra nghiệp vụ
 * trước khi tạo dữ liệu lưu. ReviewDaoImpl gán các trường của model vào INSERT. Khi mở lại Review
 * stay, dữ liệu đã lưu được đọc và chuyển thành ReviewResponse cho JSP hiển thị.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : Review.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
 * TÌM HÀM    : submitReview
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp Review ánh xạ dữ liệu bảng review; các field/getter/setter
//   chưa tự ghi SQL.
public class Review {
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : Review.java
  // MỞ FILE    : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM    : submitReview
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private reviewId kiểu int để giữ mã đánh giá. DAO dùng
  // getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  //
  // --------------------------------------------------------------------------
  private int reviewId; // ← review_id (PK)
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private guestProfileId kiểu int để giữ mã hồ sơ khách.
  //   DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private int guestProfileId; // ← guest_profile_id (FK → guest_profile)
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private bookingId kiểu int để giữ mã lượt đặt tổng.
  //   DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private int bookingId; // ← booking_id (FK → booking, UNIQUE)
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private starRating kiểu int để giữ điểm sao khách
  //   chọn. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
  private int starRating; // ← star_rating (1-5)
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private reviewText kiểu String để giữ nội dung nhận
  //   xét của khách. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
  //   database.
  private String reviewText; // ← review_text
  // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private submittedAt kiểu LocalDateTime để giữ thời
  //   điểm gửi đánh giá. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
  //   database.
  private LocalDateTime submittedAt;

  /**
   * Khởi tạo Review với cấu hình hoặc các thành phần được truyền vào.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * ← submitted_at
   */
  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng Review để các bước sau điền dữ liệu. Nếu
  //   thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định hoặc giá
  //   trị khởi tạo đã khai báo.
  public Review() {}

  /**
   * Đọc trường reviewId của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường reviewId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return reviewId của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getReviewId trả mã đánh giá đang có trong đối tượng. Nó không
  // tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: getReviewId()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getReviewId() {
    // [M5 3 - GIẢI THÍCH CODE] Trả mã đánh giá đang giữ trong reviewId cho bên gọi. Khi đây là
    //   getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để
    //   dựng phản hồi.
    return reviewId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getReviewId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán trường reviewId của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường reviewId của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param reviewId dữ liệu reviewId dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setReviewId nhận tham số reviewId rồi gán vào trường
  // this.reviewId (mã đánh giá). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải
  // truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: setReviewId(int reviewId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Review review)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : mapResultSetToReview(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setReviewId(int reviewId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setReviewId(int reviewId) là setter cho reviewId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi setReviewId và biến nhận/cấp giá trị reviewId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : mapResultSetToReview
    // CẦN CHỈ: câu gọi setReviewId và biến nhận/cấp giá trị reviewId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã đánh giá (reviewId) vào trường this.reviewId của đối tượng
    // hiện tại (mã đánh giá). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
    // đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.reviewId = reviewId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setReviewId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về mã hồ sơ khách gắn với kỳ nghỉ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường guestProfileId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return mã hồ sơ khách gắn với kỳ nghỉ
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getGuestProfileId trả mã hồ sơ khách đang có trong đối tượng.
  // Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: getGuestProfileId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Review review)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getGuestProfileId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getGuestProfileId() là getter cho guestProfileId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getGuestProfileId và biến nhận/cấp giá trị guestProfileId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã hồ sơ khách đang giữ trong guestProfileId cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return guestProfileId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getGuestProfileId. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán mã hồ sơ khách gắn với kỳ nghỉ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường guestProfileId của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param guestProfileId mã hồ sơ khách gắn với kỳ nghỉ
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setGuestProfileId nhận tham số guestProfileId rồi gán vào
  // trường this.guestProfileId (mã hồ sơ khách). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: setGuestProfileId(int guestProfileId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : mapResultSetToReview(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setGuestProfileId(int guestProfileId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setGuestProfileId(int guestProfileId) là setter cho guestProfileId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN CHỈ: câu gọi setGuestProfileId và biến nhận/cấp giá trị guestProfileId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : mapResultSetToReview
    // CẦN CHỈ: câu gọi setGuestProfileId và biến nhận/cấp giá trị guestProfileId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã hồ sơ khách (guestProfileId) vào trường this.guestProfileId
    // của đối tượng hiện tại (mã hồ sơ khách). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.guestProfileId = guestProfileId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setGuestProfileId. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường bookingId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getBookingId trả mã lượt đặt tổng đang có trong đối tượng. Nó
  // không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: getBookingId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Review review)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getBookingId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getBookingId() là getter cho bookingId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getBookingId và biến nhận/cấp giá trị bookingId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã lượt đặt tổng đang giữ trong bookingId cho bên gọi. Khi đây
    // là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về
    // để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return bookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getBookingId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường bookingId của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setBookingId nhận tham số bookingId rồi gán vào trường
  // this.bookingId (mã lượt đặt tổng). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  // phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: setBookingId(int bookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : mapResultSetToReview(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setBookingId(int bookingId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setBookingId(int bookingId) là setter cho bookingId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN CHỈ: câu gọi setBookingId và biến nhận/cấp giá trị bookingId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : mapResultSetToReview
    // CẦN CHỈ: câu gọi setBookingId và biến nhận/cấp giá trị bookingId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã lượt đặt tổng (bookingId) vào trường this.bookingId của đối
    // tượng hiện tại (mã lượt đặt tổng). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.bookingId = bookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setBookingId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về số sao đánh giá, phải nằm trong khoảng 1 đến 5.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường starRating để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return số sao đánh giá, phải nằm trong khoảng 1 đến 5
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getStarRating trả điểm sao khách chọn đang có trong đối tượng.
  // Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: getStarRating()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Review review)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : getReviewByBookingId(int bookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getStarRating() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getStarRating() là getter cho starRating.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getStarRating và biến nhận/cấp giá trị starRating.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : getReviewByBookingId
    // CẦN CHỈ: câu gọi getStarRating và biến nhận/cấp giá trị starRating.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả điểm sao khách chọn đang giữ trong starRating cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return starRating;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getStarRating. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán số sao đánh giá, phải nằm trong khoảng 1 đến 5.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường starRating của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param starRating số sao đánh giá, phải nằm trong khoảng 1 đến 5
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setStarRating nhận tham số starRating rồi gán vào trường
  // this.starRating (điểm sao khách chọn). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: setStarRating(int starRating)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : mapResultSetToReview(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setStarRating(int starRating) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setStarRating(int starRating) là setter cho starRating.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN CHỈ: câu gọi setStarRating và biến nhận/cấp giá trị starRating.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : mapResultSetToReview
    // CẦN CHỈ: câu gọi setStarRating và biến nhận/cấp giá trị starRating.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa điểm sao khách chọn (starRating) vào trường this.starRating của
    // đối tượng hiện tại (điểm sao khách chọn). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.starRating = starRating;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setStarRating. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về nội dung nhận xét do khách gửi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường reviewText để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return nội dung nhận xét do khách gửi
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getReviewText trả nội dung nhận xét của khách đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: getReviewText()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Review review)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : getReviewByBookingId(int bookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getReviewText() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getReviewText() là getter cho reviewText.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getReviewText và biến nhận/cấp giá trị reviewText.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : getReviewByBookingId
    // CẦN CHỈ: câu gọi getReviewText và biến nhận/cấp giá trị reviewText.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả nội dung nhận xét của khách đang giữ trong reviewText cho bên
    // gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    // liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return reviewText;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getReviewText. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán nội dung nhận xét do khách gửi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường reviewText của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param reviewText nội dung nhận xét do khách gửi
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setReviewText nhận tham số reviewText rồi gán vào trường
  // this.reviewText (nội dung nhận xét của khách). Đây là đổi đối tượng trong bộ nhớ; khi cần
  // lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: setReviewText(String reviewText)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : mapResultSetToReview(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setReviewText(String reviewText) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setReviewText(String reviewText) là setter cho reviewText.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN CHỈ: câu gọi setReviewText và biến nhận/cấp giá trị reviewText.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : mapResultSetToReview
    // CẦN CHỈ: câu gọi setReviewText và biến nhận/cấp giá trị reviewText.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa nội dung nhận xét của khách (reviewText) vào trường
    // this.reviewText của đối tượng hiện tại (nội dung nhận xét của khách). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.reviewText = reviewText;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setReviewText. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Trả về thời điểm khách gửi đánh giá.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường submittedAt để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return thời điểm khách gửi đánh giá
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Getter getSubmittedAt trả thời điểm gửi đánh giá đang có trong đối
  // tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  // đó.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: getSubmittedAt()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : insert(Connection conn,Review review)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public LocalDateTime getSubmittedAt() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getSubmittedAt() là getter cho submittedAt.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : insert
    // CẦN CHỈ: câu gọi getSubmittedAt và biến nhận/cấp giá trị submittedAt.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả thời điểm gửi đánh giá đang giữ trong submittedAt cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return submittedAt;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getSubmittedAt. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * Gán thời điểm khách gửi đánh giá.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường submittedAt của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param submittedAt thời điểm khách gửi đánh giá
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Setter setSubmittedAt nhận tham số submittedAt rồi gán vào trường
  // this.submittedAt (thời điểm gửi đánh giá). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/model/Review.java
  // HÀM HIỆN TẠI: setSubmittedAt(LocalDateTime submittedAt)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
  // TÌM HÀM   : mapResultSetToReview(ResultSet rs)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setSubmittedAt(LocalDateTime submittedAt) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setSubmittedAt(LocalDateTime submittedAt) là setter cho
    // submittedAt.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN CHỈ: câu gọi setSubmittedAt và biến nhận/cấp giá trị submittedAt.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/ReviewDaoImpl.java
    // TÌM HÀM : mapResultSetToReview
    // CẦN CHỈ: câu gọi setSubmittedAt và biến nhận/cấp giá trị submittedAt.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa thời điểm gửi đánh giá (submittedAt) vào trường this.submittedAt
    // của đối tượng hiện tại (thời điểm gửi đánh giá). this phân biệt field với tham số trùng
    // tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.submittedAt = submittedAt;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setSubmittedAt. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp Review.
}
