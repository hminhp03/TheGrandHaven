/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
 * VAI TRÒ: Servlet nhận HTTP, gọi Service, setAttribute và forward/redirect.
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
 * FILE       : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
 * VAI TRÒ    : Servlet nhận request, gọi Service và chọn trang hoặc chuyển hướng.
 * BẮT ĐẦU    : Ctrl+F tìm doGet; doPost.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.controller.checkout để Java và
//   NetBeans xác định tên đầy đủ của lớp.
package com.grandhaven.controller.checkout;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.request.ReviewRequest để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dto.request.ReviewRequest;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.ReviewResponse để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.ReviewResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.ReviewService để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.service.ReviewService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.impl.ReviewServiceImpl để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.service.impl.ReviewServiceImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.ServletException để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import jakarta.servlet.ServletException;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.annotation.WebServlet để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import jakarta.servlet.annotation.WebServlet;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.http.HttpServlet để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import jakarta.servlet.http.HttpServlet;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.http.HttpServletRequest để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import jakarta.servlet.http.HttpServletRequest;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.http.HttpServletResponse để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import jakarta.servlet.http.HttpServletResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.io.IOException để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.io.IOException;

// [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đăng ký Servlet với container; các URL trong
//   annotation quyết định nơi nhận request. Dòng 2 của khối code: Đặt tên đăng ký của Servlet theo
//   giá trị cấu hình. Dòng 3 của khối code: Khai báo các URL của Servlet để request được đưa vào
//   doGet hoặc doPost theo phương thức HTTP. Dòng 4 của khối code: Khai báo lớp
//   SubmitReviewServlet. extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của thành
//   phần.
/**
 * SubmitReviewServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC23
 *
 * <p>BR: BR-03
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : SubmitReviewServlet.java
 * MỞ FILE    : src/java/com/grandhaven/service/ReviewService.java
 * TÌM HÀM    : getReviewByBookingId
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet(
    name = "SubmitReviewServlet",
    urlPatterns = {"/checkout/review", "/guest/reviews/new", "/guest/reviews/submit"})

public class SubmitReviewServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC23: my-bookings.jsp mở Review stay bằng GET. review.jsp gửi đánh giá
  //   bằng POST. doGet đọc Booking ID và gắn cờ alreadyReviewed. JSP dùng cờ để hiện form hoặc
  //   review đã lưu. doPost đọc số sao, nhận xét và tài khoản session, gọi Service lưu rồi redirect
  //   về GET để hiển thị dữ liệu vừa ghi.
  private final ReviewService reviewService;

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo SubmitReviewServlet. Các tham số trong chữ
  //   ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo SubmitReviewServlet với cấu hình hoặc các thành phần được truyền vào.
   */
  public SubmitReviewServlet() {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm this bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    this(new ReviewServiceImpl());
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo SubmitReviewServlet. Các tham số trong chữ
  //   ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo SubmitReviewServlet với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param service dữ liệu service dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // HÀM HIỆN TẠI: SubmitReviewServlet(ReviewService service)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public SubmitReviewServlet(ReviewService service) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật reviewService bằng giá trị hoặc biểu thức bên phải để dùng
    //   ở bước sau.
    reviewService = service;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Mở form đánh giá theo bookingId. Service kiểm tra quyền sở hữu và đọc
  //   đánh giá cũ; Servlet gắn existingReview cùng alreadyReviewed để JSP quyết định hiện form hay
  //   kết quả đã lưu.
  /**
   * Nhận yêu cầu GET, lấy dữ liệu và trả trang hoặc kết quả theo URL chức năng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận bookingId từ liên kết Review stay. ReviewService kiểm tra quyền của khách và đọc đánh
   * giá theo booking. Servlet gắn existingReview và alreadyReviewed vào request rồi forward
   * review.jsp. JSP dùng các thuộc tính này để hiển thị form nhập hoặc số sao và nhận xét đã lưu.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws ServletException nếu xảy ra lỗi khi thực hiện thao tác
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // HÀM HIỆN TẠI: doGet(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/ReviewService.java
  // TÌM HÀM   : getReviewByBookingId(int bookingId,int accountId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : actor(HttpServletRequest request)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  //
  // --------------------------------------------------------------------------
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Guest mở Review stay hoặc link email.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Đổi bookingId URL vẫn bị kiểm backend.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc bookingId/accountId, Service kiểm quyền sở hữu và tìm đánh giá hiện
    // có. Xem các setAttribute/forward thật bên dưới.
    // DỮ LIỆU RA / MÀN HÌNH: Đã có thì hiển thị review; chưa có thì mở form. GET không INSERT.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java — doGet(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/ReviewService.java
    // TÌM HÀM : getReviewByBookingId
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: getReviewByBookingId(int bookingId,int accountId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP bookingId (mã lượt đặt tổng) và giữ trong biến id.
    // Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các dòng kiểm
    // tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    //
    // --------------------------------------------------------------------------
    String id = request.getParameter("bookingId");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã bản ghi vừa tạo (id) chưa có dữ liệu (null) hoặc mã bản
    //   ghi vừa tạo (id) rỗng hoặc chỉ có khoảng trắng. Nếu đúng, chuyển xử lý sang
    //   /views/checkout/review.jsp trong cùng request. Nếu sai, bỏ qua nhánh này và tiếp tục theo
    //   code bên dưới.
    if (id == null || id.isBlank()) {
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/review.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/review.jsp").forward(request, response);
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doGet. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {

      // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
      //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
      //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
      int bookingId = Integer.parseInt(id);
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Kiểm quyền khách sở hữu booking rồi đọc review đã lưu. Kết quả
      // null nghĩa là chưa có đánh giá; Servlet dùng kết quả để quyết định JSP hiện form hay nhận
      // xét đã gửi. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của hàm.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : SubmitReviewServlet.java / doGet()
      // MỞ FILE    : src/java/com/grandhaven/service/ReviewService.java
      // TÌM HÀM    : getReviewByBookingId
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      ReviewResponse existing = reviewService.getReviewByBookingId(bookingId, actor(request));
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã lượt đặt tổng (bookingId) vào request với tên bookingId (mã
      //   lượt đặt tổng). Khi forward, JSP đọc bằng ${bookingId} hoặc ${bookingId.thuocTinh}.
      //   setAttribute chỉ truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("bookingId", bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Đặt existing vào request với tên existingReview (đánh giá đã lưu
      //   của kỳ nghỉ). Khi forward, JSP đọc bằng ${existingReview} hoặc
      //   ${existingReview.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("existingReview", existing);
      // [M5 3 - GIẢI THÍCH CODE] Đặt existing != null vào request với tên alreadyReviewed (cờ kỳ
      //   nghỉ đã có đánh giá). Khi forward, JSP đọc bằng ${alreadyReviewed} hoặc
      //   ${alreadyReviewed.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("alreadyReviewed", existing != null);
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi quyền truy cập tại catch (SecurityException e). Các lệnh trong khối này
    //   quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (SecurityException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(403);
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi chuyển chuỗi đầu vào sang số tại catch (NumberFormatException e). Các
    //   lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (NumberFormatException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Mã đặt phòng không hợp lệ." vào request với
      //   tên errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc bằng
      //   ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", "Mã đặt phòng không hợp lệ.");
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception e). Các lệnh
    //   trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Không thể tải đánh giá." vào request với tên
      //   errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc bằng
      //   ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", "Không thể tải đánh giá.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/review.jsp để server dựng HTML trong
    //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
    //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
    request.getRequestDispatcher("/views/checkout/review.jsp").forward(request, response);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doGet. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Nút Gửi đánh giá đưa bookingId, starRating và reviewText vào đây.
  //   Servlet tạo ReviewRequest gắn tài khoản trong session, gọi submitReview rồi redirect về trang
  //   đánh giá. Nếu bị từ chối, errorMessage được forward cùng bookingId để khách sửa.
  /**
   * Nhận dữ liệu gửi từ form và điều phối thao tác theo nhánh yêu cầu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận bookingId, starRating và reviewText khi khách bấm Gửi đánh giá. Các giá trị được đặt
   * vào ReviewRequest cùng tài khoản thao tác rồi chuyển tới submitReview. Service kiểm tra điều
   * kiện và lưu. Thành công thì redirect tới trang GET Review stay, giúp trang đọc lại đánh giá vừa
   * lưu. Lỗi thì form hiển thị thông báo để khách biết bước cần xử lý.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws ServletException nếu xảy ra lỗi khi thực hiện thao tác
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // HÀM HIỆN TẠI: doPost(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : actor(HttpServletRequest request)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/service/ReviewService.java
  // TÌM HÀM   : submitReview(ReviewRequest request)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  //
  // --------------------------------------------------------------------------
  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Bấm Gửi đánh giá.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Chọn sao bằng JavaScript chưa lưu DB; POST/Service mới quyết định.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc bookingId, starRating, reviewText; dựng ReviewRequest cùng
    // accountId; gọi ReviewService.submitReview.
    // DỮ LIỆU RA / MÀN HÌNH: Thành công redirect GET đọc lại review đã lưu; lỗi theo catch giữ dữ
    // liệu/thông báo trên form.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java — doPost(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/ReviewService.java
    // TÌM HÀM : submitReview
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: submitReview(ReviewRequest request)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/ReviewServiceImpl.java
    // TÌM HÀM : submitReview
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: submitReview(ReviewRequest request)
    //
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP bookingId (mã lượt đặt tổng) và giữ trong biến id.
    // Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các dòng kiểm
    // tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // LƯU Ý      : Nếu vừa bấm Gửi đánh giá.
    // ĐANG XEM   : SubmitReviewServlet.java / doPost()
    // MỞ FILE    : src/java/com/grandhaven/service/ReviewService.java
    // TÌM HÀM    : submitReview
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    String id = request.getParameter("bookingId");
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doPost. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {

      // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
      //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
      //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
      int bookingId = Integer.parseInt(id);
      // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ReviewRequest và giữ ở biến dto. Các lệnh ngay
      //   sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
      ReviewRequest dto = new ReviewRequest();
      // [M5 3 - GIẢI THÍCH CODE] Gán actor(request) vào mã tài khoản của đối tượng dto qua
      //   setAccountId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
      //   hay chuyển trang.
      dto.setAccountId(actor(request));
      // [M5 3 - GIẢI THÍCH CODE] Gán mã lượt đặt tổng (bookingId) vào mã lượt đặt tổng của đối
      //   tượng dto qua setBookingId. Giá trị này được các bước sau đọc lại qua getter; setter chưa
      //   tự lưu SQL hay chuyển trang.
      dto.setBookingId(bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
      //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
      //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
      dto.setStarRating(Integer.parseInt(request.getParameter("starRating")));
      // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi tham số reviewText gửi từ trình duyệt (nội dung nhận xét
      //   của khách) vào nội dung nhận xét của khách của đối tượng dto qua setReviewText. Giá trị
      //   này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      dto.setReviewText(request.getParameter("reviewText"));
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Service kiểm nội dung, quyền chủ booking, checkout toàn kỳ, hạn 30
      // ngày và trùng đánh giá. Review cùng audit được lưu trong transaction; lỗi sẽ rollback và
      // trả về nhánh thông báo. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của
      // hàm.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : SubmitReviewServlet.java / doPost()
      // MỞ FILE    : src/java/com/grandhaven/service/ReviewService.java
      // TÌM HÀM    : submitReview
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      reviewService.submitReview(dto);
      // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
      //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần
      //   chuyển hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
      response.sendRedirect(request.getContextPath() + "/guest/reviews/new?bookingId=" + bookingId);
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi quyền truy cập tại catch (SecurityException e). Các lệnh trong khối này
    //   quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (SecurityException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(403);
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi chuyển chuỗi đầu vào sang số tại catch (NumberFormatException e). Các
    //   lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (NumberFormatException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Mã đặt phòng hoặc số sao không hợp lệ." vào
      //   request với tên errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc
      //   bằng ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", "Mã đặt phòng hoặc số sao không hợp lệ.");
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (IllegalArgumentException |
    //   IllegalStateException e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa
    //   thông báo ra màn hình.
    } catch (IllegalArgumentException | IllegalStateException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị message đọc từ e bằng getMessage() vào request với tên
      //   errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc bằng
      //   ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", e.getMessage());
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception e). Các lệnh
    //   trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Không thể lưu đánh giá. Vui lòng thử lại."
      //   vào request với tên errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP
      //   đọc bằng ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu
      //   cho trang, không ghi vào database.
      request.setAttribute("errorMessage", "Không thể lưu đánh giá. Vui lòng thử lại.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Đặt mã bản ghi vừa tạo (id) vào request với tên bookingId (mã lượt
    //   đặt tổng). Khi forward, JSP đọc bằng ${bookingId} hoặc ${bookingId.thuocTinh}. setAttribute
    //   chỉ truyền dữ liệu cho trang, không ghi vào database.
    request.setAttribute("bookingId", id);
    // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/review.jsp để server dựng HTML trong
    //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
    //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
    request.getRequestDispatcher("/views/checkout/review.jsp").forward(request, response);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doPost. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm actor với phạm vi truy cập và kiểu trả về ghi trong dòng.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước actor của SubmitReviewServlet.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // HÀM HIỆN TẠI: actor(HttpServletRequest request)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/SubmitReviewServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private int actor(HttpServletRequest request) {
    // [M5 1 - LUỒNG CHÍNH]
    //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ yêu
    //   cầu dùng phiên hiện tại.
    return (Integer) request.getSession(false).getAttribute("accountId");
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm actor. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
