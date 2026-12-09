/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/request/ReviewRequest.java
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
 * FILE       : src/java/com/grandhaven/dto/request/ReviewRequest.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getAccountId; setAccountId; getGuestProfileId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.dto.request để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.dto.request;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp ReviewRequest. extends hoặc implements, nếu có, xác định
//   lớp cha và hợp đồng của thành phần.
/**
 * ReviewRequest mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Request
 *
 * <p>Module: 5
 *
 * <p>UC: UC23
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : ReviewRequest.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
 * TÌM HÀM    : submitReview
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
public class ReviewRequest {
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã hồ sơ khách gắn với kỳ nghỉ. Giá trị của trường được
  // đọc và gán qua các phương thức của đối tượng. UC23: ID hồ sơ khách dùng để kiểm tra booking
  // thuộc đúng khách gửi đánh giá.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : ReviewRequest.java
  // GIỮ FILE   : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // TÌM HÀM    : getStarRating
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  private int guestProfileId;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi
  //   lịch sử. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
  private int accountId;

  // [M5 3 - GIẢI THÍCH CODE] Getter getAccountId trả mã tài khoản đang có trong đối tượng. Nó không
  //   tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường accountId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử
   */
  public int getAccountId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getAccountId() là getter cho accountId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CẦN CHỈ: câu gọi getAccountId và biến nhận/cấp giá trị accountId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã tài khoản đang giữ trong accountId cho bên gọi. Khi đây là
    // getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để
    // dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return accountId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAccountId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setAccountId nhận tham số accountId rồi gán vào trường
  //   this.accountId (mã tài khoản). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải
  //   truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường accountId của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: setAccountId(int value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setAccountId(int value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật accountId bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    accountId = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAccountId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá
  //   theo booking. Giá trị của trường được đọc và gán qua các phương thức của đối tượng. UC23: ID
  //   cả kỳ nghỉ nhận từ form review.jsp. Service kiểm tra trạng thái các phòng thuộc booking.
  private int bookingId;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số sao đánh giá, phải nằm trong khoảng 1 đến 5. Giá trị
  //   của trường được đọc và gán qua các phương thức của đối tượng. UC23: Số sao từ trường ẩn của
  //   form. Service kiểm tra khoảng 1–5.
  private int starRating;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ nội dung nhận xét do khách gửi. Giá trị của trường được
  //   đọc và gán qua các phương thức của đối tượng. UC23: Nội dung người dùng nhập. Service kiểm
  //   tra trước khi ghi review.
  private String reviewText;

  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng ReviewRequest để các bước sau điền dữ
  //   liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định
  //   hoặc giá trị khởi tạo đã khai báo.
  /**
   * Khởi tạo ReviewRequest với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: ReviewRequest()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public ReviewRequest() {}

  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng ReviewRequest để các bước sau điền dữ
  //   liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định
  //   hoặc giá trị khởi tạo đã khai báo.
  /**
   * Khởi tạo ReviewRequest với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param guestProfileId mã hồ sơ khách gắn với kỳ nghỉ
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @param starRating số sao đánh giá, phải nằm trong khoảng 1 đến 5
   * @param reviewText nội dung nhận xét do khách gửi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: ReviewRequest(int guestProfileId,int bookingId,int starRating,String reviewText)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public ReviewRequest(int guestProfileId, int bookingId, int starRating, String reviewText) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã hồ sơ khách (guestProfileId) vào trường this.guestProfileId
    //   của đối tượng hiện tại (mã hồ sơ khách). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.guestProfileId = guestProfileId;
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã lượt đặt tổng (bookingId) vào trường this.bookingId của đối
    //   tượng hiện tại (mã lượt đặt tổng). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.bookingId = bookingId;
    // [M5 3 - GIẢI THÍCH CODE] Đưa điểm sao khách chọn (starRating) vào trường this.starRating của
    //   đối tượng hiện tại (điểm sao khách chọn). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.starRating = starRating;
    // [M5 3 - GIẢI THÍCH CODE] Đưa nội dung nhận xét của khách (reviewText) vào trường
    //   this.reviewText của đối tượng hiện tại (nội dung nhận xét của khách). this phân biệt field
    //   với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.reviewText = reviewText;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getGuestProfileId trả mã hồ sơ khách đang có trong đối tượng.
  //   Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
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
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: getGuestProfileId()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getGuestProfileId() {
    // [M5 3 - GIẢI THÍCH CODE] Trả mã hồ sơ khách đang giữ trong guestProfileId cho bên gọi. Khi
    //   đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    //   về để dựng phản hồi.
    return guestProfileId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getGuestProfileId. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setGuestProfileId nhận tham số guestProfileId rồi gán vào
  //   trường this.guestProfileId (mã hồ sơ khách). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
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
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: setGuestProfileId(int guestProfileId)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setGuestProfileId(int guestProfileId) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã hồ sơ khách (guestProfileId) vào trường this.guestProfileId
    //   của đối tượng hiện tại (mã hồ sơ khách). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.guestProfileId = guestProfileId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setGuestProfileId. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getBookingId trả mã lượt đặt tổng đang có trong đối tượng. Nó
  //   không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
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
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: getBookingId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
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

  // [M5 3 - GIẢI THÍCH CODE] Setter setBookingId nhận tham số bookingId rồi gán vào trường
  //   this.bookingId (mã lượt đặt tổng). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  //   phải truyền đối tượng đến DAO có INSERT/UPDATE.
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
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: setBookingId(int bookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
    // TÌM HÀM : doPost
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
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: getStarRating()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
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
   * @param starRating số sao đánh giá, phải nằm trong khoảng 1 đến 5
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: setStarRating(int starRating)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
    // TÌM HÀM : doPost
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
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: getReviewText()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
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
   * @param reviewText nội dung nhận xét do khách gửi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReviewRequest.java
  // HÀM HIỆN TẠI: setReviewText(String reviewText)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
    // TÌM HÀM : doPost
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
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
