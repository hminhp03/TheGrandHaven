/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/response/ReviewResponse.java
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
 * FILE       : src/java/com/grandhaven/dto/response/ReviewResponse.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getStarRating; setStarRating; getReviewText.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.dto.response để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.dto.response;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp ReviewResponse. extends hoặc implements, nếu có, xác định
//   lớp cha và hợp đồng của thành phần.
/**
 * ReviewResponse mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Response
 *
 * <p>Module: 5
 *
 * <p>UC: UC23
 *
 * <p>BR: BR-03
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : ReviewResponse.java
 * MỞ FILE    : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
 * TÌM HÀM    : doGet
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang demo
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
public class ReviewResponse {
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số sao đánh giá, phải nằm trong khoảng 1 đến 5. Giá trị
  // của trường được đọc và gán qua các phương thức của đối tượng. UC23: Số sao đã lưu. review.jsp
  // dùng để vẽ phần sao được chọn.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : ReviewResponse.java
  // GIỮ FILE   : src/java/com/grandhaven/dto/response/ReviewResponse.java
  // TÌM HÀM    : getStarRating
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  private int starRating;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ nội dung nhận xét do khách gửi. Giá trị của trường được
  //   đọc và gán qua các phương thức của đối tượng. UC23: Nội dung đã lưu, được đưa lại vào trang
  //   khi khách mở Review stay.
  private String reviewText;

  // [M5 3 - GIẢI THÍCH CODE] Getter getStarRating trả điểm sao khách chọn đang có trong đối tượng.
  //   Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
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
  public int getStarRating() {
    // [M5 3 - GIẢI THÍCH CODE] Trả điểm sao khách chọn đang giữ trong starRating cho bên gọi. Khi
    //   đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    //   về để dựng phản hồi.
    return starRating;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getStarRating. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setStarRating nhận tham số starRating rồi gán vào trường
  //   this.starRating (điểm sao khách chọn). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán số sao đánh giá, phải nằm trong khoảng 1 đến 5.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường starRating của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/ReviewResponse.java
  // HÀM HIỆN TẠI: setStarRating(int value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : getReviewByBookingId(int bookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setStarRating(int value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật starRating bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    starRating = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setStarRating. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getReviewText trả nội dung nhận xét của khách đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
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
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/ReviewResponse.java
  // HÀM HIỆN TẠI: getReviewText()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/review.jsp
  // TỪ KHÓA   : reviewText (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getReviewText() {
    // [M5 3 - GIẢI THÍCH CODE] Trả nội dung nhận xét của khách đang giữ trong reviewText cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return reviewText;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getReviewText. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setReviewText nhận tham số reviewText rồi gán vào trường
  //   this.reviewText (nội dung nhận xét của khách). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán nội dung nhận xét do khách gửi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường reviewText của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/ReviewResponse.java
  // HÀM HIỆN TẠI: setReviewText(String value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : getReviewByBookingId(int bookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setReviewText(String value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật reviewText bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    reviewText = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setReviewText. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
