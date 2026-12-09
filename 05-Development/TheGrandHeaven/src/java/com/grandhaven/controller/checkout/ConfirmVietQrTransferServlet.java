/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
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
 * FILE       : src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
 * VAI TRÒ    : Servlet nhận request, gọi Service và chọn trang hoặc chuyển hướng.
 * BẮT ĐẦU    : Ctrl+F tìm doPost.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.controller.checkout để Java và
//   NetBeans xác định tên đầy đủ của lớp.
package com.grandhaven.controller.checkout;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.CheckoutService để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.service.CheckoutService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.impl.CheckoutServiceImpl để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.service.impl.CheckoutServiceImpl;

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

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.http.HttpSession để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import jakarta.servlet.http.HttpSession;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.io.IOException để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.io.IOException;

// [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đăng ký Servlet với container; các URL trong
//   annotation quyết định nơi nhận request. Dòng 2 của khối code: Khai báo lớp
//   ConfirmVietQrTransferServlet. extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của
//   thành phần.
/**
 * ConfirmVietQrTransferServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC22
 *
 * <p>BR: BR-02, BR-03, BR-07
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Confirms a verified VietQR bank transfer before completing checkout.
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Flow: browser → this servlet → CheckoutService.confirmVietQrTransfer() → payment/folio.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : ConfirmVietQrTransferServlet.java
 * MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
 * TÌM HÀM    : confirmVietQrTransfer
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet("/checkout/vietqr/confirm")

public class ConfirmVietQrTransferServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC22: Nút Lễ tân xác nhận đã nhận đủ tiền gửi form từ vietqr.jsp vào
  //   doPost. Chỉ roomBookingId, reference và bankReference. Reference là mã hệ thống cấp,
  //   bankReference là mã ngân hàng do lễ tân nhập sau khi đối chiếu. Sau khi Service xác nhận,
  //   redirect đến /checkout/summary. Nếu xác nhận lỗi, quay lại invoice để lễ tân xem thông báo.
  private final CheckoutService checkoutService;

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo ConfirmVietQrTransferServlet. Các tham số
  //   trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo ConfirmVietQrTransferServlet với cấu hình hoặc các thành phần được truyền vào.
   */
  public ConfirmVietQrTransferServlet() {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm this bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    this(new CheckoutServiceImpl());
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo ConfirmVietQrTransferServlet. Các tham số
  //   trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo ConfirmVietQrTransferServlet với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param checkoutService dữ liệu checkoutService dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
  // HÀM HIỆN TẠI: ConfirmVietQrTransferServlet(CheckoutService checkoutService)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public ConfirmVietQrTransferServlet(CheckoutService checkoutService) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa checkoutService vào trường this.checkoutService của đối tượng
    //   hiện tại (giá trị checkoutService). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.checkoutService = checkoutService;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đánh dấu hàm thực hiện hoặc ghi đè hợp đồng của
  //   interface/lớp cha. Dòng 2 của khối code: Khai báo hàm doPost với phạm vi truy cập và kiểu trả
  //   về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Nhận dữ liệu gửi từ form và điều phối thao tác theo nhánh yêu cầu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Completes checkout only after an authorized receptionist supplies the bank reference.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * BR-03: the checkout filter restricts this endpoint to Receptionist before this method. BR-07:
   * payment, folio and checkout state are settled atomically by the service.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận mã phòng, mã tham chiếu hệ thống và mã ngân hàng từ vietqr.jsp. Servlet chuyển các giá
   * trị tới confirmVietQrTransfer cùng tài khoản lễ tân. Service kiểm tra và cập nhật dữ liệu. Chỉ
   * sau khi lời gọi thành công, Servlet redirect sang /checkout/summary. Khi xảy ra lỗi, thông báo
   * được chuyển về hóa đơn để người dùng kiểm tra.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java
  // HÀM HIỆN TẠI: doPost(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
  // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  //
  // --------------------------------------------------------------------------
  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC22: bấm Lễ tân xác nhận đã nhận đủ tiền.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Lễ tân chỉ xác nhận sau đối chiếu tiền thực nhận.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc roomBookingId, reference, bankReference; gọi
    // CheckoutService.confirmVietQrTransfer cùng accountId phiên đăng nhập.
    // DỮ LIỆU RA / MÀN HÌNH: Thành công redirect Summary để GET đọc folio Paid; lỗi theo catch quay
    // hóa đơn và thông báo.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/ConfirmVietQrTransferServlet.java — doPost(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM : confirmVietQrTransfer
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: confirmVietQrTransfer(int roomBookingId,String reference,String
    // bankReference,int accountId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : confirmVietQrTransfer
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: confirmVietQrTransfer(int roomBookingId,String reference,String
    // bankReference,int accountId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP roomBookingId (mã của từng phòng đặt) và giữ trong
    // biến roomBookingId. Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các
    // dòng kiểm tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // LƯU Ý      : Nếu vừa bấm Lễ tân xác nhận đã nhận đủ tiền.
    // ĐANG XEM   : ConfirmVietQrTransferServlet.java / doPost()
    // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM    : confirmVietQrTransfer
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    String roomBookingId = request.getParameter("roomBookingId");
    // [M5 1 - LUỒNG CHÍNH]
    //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ yêu
    //   cầu dùng phiên hiện tại.
    HttpSession session = request.getSession(false);
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doPost. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra session chưa có dữ liệu (null) hoặc
      //   session.getAttribute("accountId") chưa có dữ liệu (null).  Nếu sai, bỏ qua nhánh này và
      //   tiếp tục theo code bên dưới.
      if (session == null || session.getAttribute("accountId") == null) {
        // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
        //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus
        //   chỉ đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
        //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
        return;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }

      // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
      //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
      //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
      int roomId = Integer.parseInt(roomBookingId);
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến accountId kiểu int rồi nhận giá trị từ biểu thức bên
      //   phải. Biến giữ mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử. Truy cập
      //   session để lấy tài khoản hiện tại hoặc đọc thông báo giữa các request.
      int accountId = (Integer) session.getAttribute("accountId");
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Service đối chiếu mã lần QR, chứng từ, đúng phòng, trạng thái
      // Pending và tiền hiện tại. Hợp lệ mới đổi payment Completed, hoàn tất checkout và lưu
      // audit tham chiếu ngân hàng. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số
      // của hàm.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : ConfirmVietQrTransferServlet.java / doPost()
      // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
      // TÌM HÀM    : confirmVietQrTransfer
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      checkoutService.confirmVietQrTransfer(
          // [M5 3 - GIẢI THÍCH CODE] Em đọc tham số reference từ request, tức mã tham chiếu của lần
          //   giao dịch. Giá trị từ HTTP là chuỗi; các bước chuyển kiểu và kiểm tra bên dưới quyết
          //   định có được xử lý tiếp.
          roomId, request.getParameter("reference"), request.getParameter("bankReference"), accountId);
      // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
      //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần
      //   chuyển hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
      response.sendRedirect(request.getContextPath() + "/checkout/summary?roomBookingId=" + roomId);
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (IllegalArgumentException |
    //   IllegalStateException exception). Các lệnh trong khối này quyết định rollback, trả mã HTTP
    //   hoặc đưa thông báo ra màn hình.
    } catch (IllegalArgumentException | IllegalStateException exception) {
      // [M5 3 - GIẢI THÍCH CODE] Gán "checkoutError", exception.getMessage() vào giá trị attribute
      //   của đối tượng session qua setAttribute. Giá trị này được các bước sau đọc lại qua getter;
      //   setter chưa tự lưu SQL hay chuyển trang.
      session.setAttribute("checkoutError", exception.getMessage());
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception exception). Các
    //   lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception exception) {
      // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "checkoutError", "Không thể xác nhận chuyển
      //   khoản." vào giá trị attribute của đối tượng session qua setAttribute. Giá trị này được
      //   các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      session.setAttribute("checkoutError", "Không thể xác nhận chuyển khoản.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
    //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần chuyển
    //   hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
    response.sendRedirect(request.getContextPath() + "/checkout/invoice?roomBookingId=" + roomBookingId);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doPost. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
