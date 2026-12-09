/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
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
 * FILE       : src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
 * VAI TRÒ    : Servlet nhận request, gọi Service và chọn trang hoặc chuyển hướng.
 * BẮT ĐẦU    : Ctrl+F tìm doGet.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.controller.checkout để Java và
//   NetBeans xác định tên đầy đủ của lớp.
package com.grandhaven.controller.checkout;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.FolioStatus để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.constant.FolioStatus;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.FolioSummaryResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.FolioSummaryResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.CheckoutService để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.service.CheckoutService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.impl.CheckoutServiceImpl để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.service.impl.CheckoutServiceImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.VnpayGateway để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.util.VnpayGateway;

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

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.Map để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.Map;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.TreeMap để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.util.TreeMap;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.logging.Level để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.util.logging.Level;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.logging.Logger để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.util.logging.Logger;

// [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đăng ký Servlet với container; các URL trong
//   annotation quyết định nơi nhận request. Dòng 2 của khối code: Khai báo lớp VnpayReturnServlet.
//   extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của thành phần.
/**
 * VnpayReturnServlet điều phối request, dữ liệu và trang kết quả của Module 5.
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
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : VnpayReturnServlet.java
 * MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
 * TÌM HÀM    : handleVnpaySandboxReturn
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet("/payments/vnpay/return")

public class VnpayReturnServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm getLogger với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. UC22: Browser return đưa trình
  //   duyệt từ VNPay về ứng dụng. Với Sandbox, chỉ lời gọi handleVnpaySandboxReturn. Sau xác minh,
  //   folio Paid đi đến trang biên nhận. Folio chưa Paid quay về hóa đơn. IPN là request riêng từ
  //   cổng thanh toán. Mở VnpayNotificationServlet để chỉ đường gọi handler tương ứng.
  private static final Logger LOGGER = Logger.getLogger(VnpayReturnServlet.class.getName());
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng CheckoutServiceImpl và giữ ở biến checkoutService.
  //   Các lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
  private final CheckoutService checkoutService = new CheckoutServiceImpl();

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đánh dấu hàm thực hiện hoặc ghi đè hợp đồng của
  //   interface/lớp cha. Dòng 2 của khối code: Khai báo hàm doGet với phạm vi truy cập và kiểu trả
  //   về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 3 của khối
  //   code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * Nhận yêu cầu GET, lấy dữ liệu và trả trang hoặc kết quả theo URL chức năng.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws IOException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Browser quay lại từ VNPay.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Phân biệt return ở browser với thông báo IPN.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: BK đi luồng booking; GH với Sandbox mới gọi handleSandboxReturn. Nhánh
    // còn lại hiển thị hướng dẫn kiểm tra xác nhận, không tự tin dữ liệu browser để checkout.
    // DỮ LIỆU RA / MÀN HÌNH: Sandbox có thể redirect Summary nếu folio Paid, hoặc invoice nếu chưa
    // Paid. Production return thông thường không đồng nghĩa đã xử lý IPN.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java — doGet(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
    // TÌM HÀM : handleSandboxReturn
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: handleSandboxReturn(HttpServletRequest request,HttpServletResponse response)
    //
    // MỞ FILE : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM : handleVnpaySandboxReturn
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: handleVnpaySandboxReturn(Map<String, String> parameters,int accountId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "Cache-Control", "no-store" vào giá trị header
    // của đối tượng response qua setHeader. Giá trị này được các bước sau đọc lại qua getter;
    // setter chưa tự lưu SQL hay chuyển trang.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : VnpayReturnServlet.java / doGet()
    // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM    : handleVnpaySandboxReturn
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    response.setHeader("Cache-Control", "no-store");
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP vnp_TxnRef (giá trị vnp_TxnRef) và giữ trong biến
    //   transactionReference. Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null.
    //   Các dòng kiểm tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    String transactionReference = request.getParameter("vnp_TxnRef");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra transactionReference đã có dữ liệu (khác null) và
    //   transactionReference.startsWith("BK").  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
    //   dưới.
    if (transactionReference != null && transactionReference.startsWith("BK")) {

      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến query kiểu String rồi nhận giá trị từ biểu thức bên
      //   phải. Biến giữ giá trị query.
      String query = request.getQueryString();
      // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
      //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần
      //   chuyển hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
      response.sendRedirect(
          // [M5 3 - GIẢI THÍCH CODE] Gọi getContextPath() trên request với các đối số của dòng này;
          //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          request.getContextPath()
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước.
              + "/booking/vnpay/return"
              // [M5 3 - GIẢI THÍCH CODE] Gọi isBlank() trên query với các đối số của dòng này; kết
              //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
              + (query == null || query.isBlank() ? "" : "?" + query));
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra transactionReference đã có dữ liệu (khác null) và
    //   transactionReference.startsWith("GH") và giá trị sandboxEndpoint đọc từ VnpayGateway bằng
    //   isSandboxEndpoint().  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (transactionReference != null && transactionReference.startsWith("GH")

        // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
        //   đúng; nếu một vế sai thì nhóm AND không đạt.
        && VnpayGateway.isSandboxEndpoint()) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm handleSandboxReturn bằng các đối số đang truyền. Xem chữ
      //   ký cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
      handleSandboxReturn(request, response);
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Khai báo kiểu nội dung response. Với MIME của xlsx, các byte phía
    //   sau được nhận là workbook Excel; với HTML/JSON thì trình duyệt xử lý theo kiểu tương ứng.
    response.setContentType("text/html;charset=UTF-8");
    // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "Cache-Control", "no-store" vào giá trị header
    //   của đối tượng response qua setHeader. Giá trị này được các bước sau đọc lại qua getter;
    //   setter chưa tự lưu SQL hay chuyển trang.
    response.setHeader("Cache-Control", "no-store");
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm.
    response
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng getWriter() trên kết quả phần
        //   biểu thức phía trước.
        .getWriter()
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng write() trên kết quả phần biểu
        //   thức phía trước. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều kiện lọc trên tập
        //   kết quả.
        .write(
            // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
            //   đang viết nhiều dòng; dấu cộng nối với phần trước.
            "<!doctype html><html lang=\"vi\"><meta charset=\"UTF-8\"><title>VNPay</title><h1>Đã"
                // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                + " trở về từ VNPay</h1><p>Vui lòng nhờ lễ tân tải lại hóa đơn để kiểm tra kết quả"
                // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                + " xác nhận từ ngân hàng. Nếu đang chờ đối soát, không thanh toán"
                // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                + " lại.</p></html>");
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doGet. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo hàm handleSandboxReturn với phạm vi
  //   truy cập và kiểu trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền
  //   vào. Dòng 2 của khối code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * Thực hiện bước handleSandboxReturn của VnpayReturnServlet.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
  // HÀM HIỆN TẠI: handleSandboxReturn(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
  // TÌM HÀM   : handleVnpaySandboxReturn(Map<String, String> parameters,int accountId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private void handleSandboxReturn(HttpServletRequest request, HttpServletResponse response)
      throws IOException {
    // [M5 1 - LUỒNG CHÍNH]
    //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ yêu
    //   cầu dùng phiên hiện tại.
    //
    // [M5 3 - GIẢI THÍCH CODE] BR-03: only a logged-in operator may confirm a Sandbox checkout
    //   browser return.
    var session = request.getSession(false);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra session chưa có dữ liệu (null) hoặc không thỏa điều kiện
    //   session.getAttribute("accountId") instanceof Integer accountId.  Nếu sai, bỏ qua nhánh này
    //   và tiếp tục theo code bên dưới.
    if (session == null || !(session.getAttribute("accountId") instanceof Integer accountId)) {
      // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
      //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần
      //   chuyển hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
      response.sendRedirect(request.getContextPath() + "/auth/login");
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng TreeMap<> và giữ ở biến parameters. Các lệnh ngay
    //   sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    Map<String, String> parameters = new TreeMap<>();
    // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến vòng
    //   lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt dữ liệu theo điều kiện lặp. Thân
    //   vòng lặp xử lý từng phần tử hoặc dòng.
    for (var entry : request.getParameterMap().entrySet()) {
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra entry.getKey().startsWith("vnp_").  Nếu sai, bỏ qua nhánh
      //   này và tiếp tục theo code bên dưới.
      if (entry.getKey().startsWith("vnp_")) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra entry.getValue().length khác 1.  Nếu sai, bỏ qua nhánh
        //   này và tiếp tục theo code bên dưới.
        if (entry.getValue().length != 1) {
          // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu
          //   quyền, 400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi;
          //   setStatus chỉ đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
          response.sendError(400, "Tham số VNPay bị trùng.");
          // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
          //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
          return;
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }
        // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên parameters với các đối số của dòng này; kết quả
        //   hoặc tác động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc
        //   áp dụng điều kiện lọc trên tập kết quả.
        parameters.put(entry.getKey(), entry.getValue()[0]);
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm handleSandboxReturn. Nếu một lệnh trong nhóm
    //   ném ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới;
    //   thành công thì đi tiếp sau try/catch.
    try {
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Em gọi handleVnpaySandboxReturn. Kiểm tra kết quả và phiên thao
      // tác khi trình duyệt quay về từ Sandbox. UC22: Xác minh kết quả quay về trong Sandbox. Sau
      // đó Servlet dựa vào folio Paid để chọn trang biên nhận hoặc trả về hóa đơn. Đây là đường
      // trình duyệt quay về từ Sandbox. Theo đoạn điều hướng bên dưới, folio Paid dẫn tới trang
      // biên nhận; trường hợp còn lại quay về hóa đơn để xem tình trạng.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : VnpayReturnServlet.java / handleSandboxReturn()
      // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
      // TÌM HÀM    : handleVnpaySandboxReturn
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      FolioSummaryResponse invoice = checkoutService.handleVnpaySandboxReturn(parameters, accountId);

      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến paid kiểu boolean rồi nhận giá trị từ biểu thức bên
      //   phải. Biến giữ giá trị paid.
      boolean paid = FolioStatus.PAID.equals(invoice.getFolioStatus());
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện tổng tiền thu ròng của các giao dịch
      //   Completed (paid).  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
      if (!paid) session.setAttribute("checkoutError", invoice.isGatewayPending()
          // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện của biểu thức ba
          //   ngôi phía trước đúng.
          ? "Giao dịch cần đối soát. Không thanh toán lại; kiểm tra số dư và dịch vụ trước khi xử lý."
          // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hai chấm khi điều kiện của biểu thức
          //   ba ngôi phía trước không đúng.
          : "VNPay chưa hoàn tất thanh toán. Vui lòng kiểm tra lại hóa đơn.");
      // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
      //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần
      //   chuyển hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
      response.sendRedirect(request.getContextPath()
          // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và
          //   dấu ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
          + (paid ? "/checkout/summary" : "/checkout/invoice")
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "?roomBookingId=" + invoice.getRoomBookingId());
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi quyền truy cập tại catch (SecurityException exception). Các lệnh trong
    //   khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (SecurityException exception) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(403, "Giao dịch không thuộc tài khoản lễ tân hiện tại.");
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (IllegalArgumentException |
    //   IllegalStateException exception). Các lệnh trong khối này quyết định rollback, trả mã HTTP
    //   hoặc đưa thông báo ra màn hình.
    } catch (IllegalArgumentException | IllegalStateException exception) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(400, exception.getMessage());
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception exception). Các
    //   lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception exception) {
      // [M5 3 - GIẢI THÍCH CODE] Em ghi lỗi vào log máy chủ để truy nguyên lỗi xử lý. Thông báo trả
      //   cho giao diện được đặt riêng ở các lệnh phía sau.
      LOGGER.log(Level.SEVERE, "Sandbox checkout return could not be applied", exception);
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(500, "Không thể xác nhận giao dịch. Không thanh toán lại; tải lại URL kết quả để kiểm tra.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm handleSandboxReturn. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
