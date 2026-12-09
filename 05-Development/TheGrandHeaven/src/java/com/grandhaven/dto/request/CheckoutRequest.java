/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/request/CheckoutRequest.java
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
 * FILE       : src/java/com/grandhaven/dto/request/CheckoutRequest.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getBookingId; setBookingId; getRoomBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.dto.request để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.dto.request;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp CheckoutRequest. extends hoặc implements, nếu có, xác định
//   lớp cha và hợp đồng của thành phần.
/**
 * CheckoutRequest mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Request
 *
 * <p>Module: 5
 *
 * <p>UC: UC21, UC22
 *
 * <p>BR: BR-02
 *
 * @author Module 5 Team
 */
public class CheckoutRequest {

  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá
  //   theo booking. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
  private int bookingId;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả
  //   phòng. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
  private int roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: notes mang giá trị notes. Thứ tự này phải
  //   khớp lời gọi.
  private String notes;

  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng CheckoutRequest để các bước sau điền dữ
  //   liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định
  //   hoặc giá trị khởi tạo đã khai báo.
  /**
   * Khởi tạo CheckoutRequest với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/CheckoutRequest.java
  // HÀM HIỆN TẠI: CheckoutRequest()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public CheckoutRequest() {}

  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng CheckoutRequest để các bước sau điền dữ
  //   liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định
  //   hoặc giá trị khởi tạo đã khai báo.
  /**
   * Khởi tạo CheckoutRequest với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/CheckoutRequest.java
  // HÀM HIỆN TẠI: CheckoutRequest(int bookingId,int roomBookingId)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public CheckoutRequest(int bookingId, int roomBookingId) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã lượt đặt tổng (bookingId) vào trường this.bookingId của đối
    //   tượng hiện tại (mã lượt đặt tổng). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.bookingId = bookingId;
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã của từng phòng đặt (roomBookingId) vào trường
    //   this.roomBookingId của đối tượng hiện tại (mã của từng phòng đặt). this phân biệt field với
    //   tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.roomBookingId = roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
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
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/CheckoutRequest.java
  // HÀM HIỆN TẠI: getBookingId()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/booking/my-bookings.jsp
  // TỪ KHÓA   : bookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : bookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getBookingId() {
    // [M5 3 - GIẢI THÍCH CODE] Trả mã lượt đặt tổng đang giữ trong bookingId cho bên gọi. Khi đây
    //   là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về
    //   để dựng phản hồi.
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
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/CheckoutRequest.java
  // HÀM HIỆN TẠI: setBookingId(int bookingId)
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/booking/my-bookings.jsp
  // TỪ KHÓA   : bookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : bookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setBookingId(int bookingId) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã lượt đặt tổng (bookingId) vào trường this.bookingId của đối
    //   tượng hiện tại (mã lượt đặt tổng). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.bookingId = bookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setBookingId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getRoomBookingId trả mã của từng phòng đặt đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Trả về mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường roomBookingId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/CheckoutRequest.java
  // HÀM HIỆN TẠI: getRoomBookingId()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : roomBookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/summary.jsp
  // TỪ KHÓA   : roomBookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getRoomBookingId() {
    // [M5 3 - GIẢI THÍCH CODE] Trả mã của từng phòng đặt đang giữ trong roomBookingId cho bên gọi.
    //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    //   trả về để dựng phản hồi.
    return roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getRoomBookingId. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setRoomBookingId nhận tham số roomBookingId rồi gán vào trường
  //   this.roomBookingId (mã của từng phòng đặt). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường roomBookingId của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/CheckoutRequest.java
  // HÀM HIỆN TẠI: setRoomBookingId(int roomBookingId)
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : roomBookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/summary.jsp
  // TỪ KHÓA   : roomBookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setRoomBookingId(int roomBookingId) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã của từng phòng đặt (roomBookingId) vào trường
    //   this.roomBookingId của đối tượng hiện tại (mã của từng phòng đặt). this phân biệt field với
    //   tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.roomBookingId = roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setRoomBookingId. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getNotes trả ghi chú đang có trong đối tượng. Nó không tự
  //   SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Đọc trường notes của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường notes để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return notes của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/CheckoutRequest.java
  // HÀM HIỆN TẠI: getNotes()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getNotes() {
    // [M5 3 - GIẢI THÍCH CODE] Trả ghi chú đang giữ trong notes cho bên gọi. Khi đây là getter
    //   Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để dựng
    //   phản hồi.
    return notes;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getNotes. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setNotes nhận tham số notes rồi gán vào trường this.notes (ghi
  //   chú). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO
  //   có INSERT/UPDATE.
  /**
   * Gán trường notes của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường notes của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param notes dữ liệu notes dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/CheckoutRequest.java
  // HÀM HIỆN TẠI: setNotes(String notes)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setNotes(String notes) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa ghi chú (notes) vào trường this.notes của đối tượng hiện tại
    //   (ghi chú). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
    //   Java; cần DAO mới ghi database.
    this.notes = notes;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setNotes. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
