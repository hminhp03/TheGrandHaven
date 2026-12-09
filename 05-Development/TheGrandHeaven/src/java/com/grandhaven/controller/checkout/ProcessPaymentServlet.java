/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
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
 * FILE       : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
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

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.request.PaymentRequest để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dto.request.PaymentRequest;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.VietQrTransferResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.VietQrTransferResponse;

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

// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.net.URLEncoder để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.net.URLEncoder;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.nio.charset.StandardCharsets để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import java.nio.charset.StandardCharsets;

// [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đăng ký Servlet với container; các URL trong
//   annotation quyết định nơi nhận request. Dòng 2 của khối code: Đặt tên đăng ký của Servlet theo
//   giá trị cấu hình. Dòng 3 của khối code: Khai báo các URL của Servlet để request được đưa vào
//   doGet hoặc doPost theo phương thức HTTP. Dòng 4 của khối code: Khai báo lớp
//   ProcessPaymentServlet. extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của thành
//   phần.
/**
 * ProcessPaymentServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC22
 *
 * <p>BR: BR-02, BR-03
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : ProcessPaymentServlet.java
 * MỞ FILE    : src/java/com/grandhaven/dto/request/PaymentRequest.java
 * TÌM HÀM    : getAmount
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Chỉ trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet(
    name = "ProcessPaymentServlet",
    urlPatterns = {"/checkout/payment", "/reception/checkout/process", "/checkout/process"})

public class ProcessPaymentServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC22: Nút xác nhận trong invoice.jsp gửi POST /checkout/payment vào
  //   doPost. Chỉ paymentMethod trong DTO. NO_PAYMENT_REQUIRED đọc lại số dư 0 rồi sang summary.
  //   BANK_TRANSFER_QR gắn transfer và forward đến vietqr.jsp. Với CREDIT_CARD, Service trả URL đã
  //   ký để sendRedirect chuyển sang VNPay. Lời gọi tạo URL là bước khởi tạo, kết quả khoản thu
  //   được đối chiếu khi có callback.
  private final CheckoutService checkoutService;

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo ProcessPaymentServlet. Các tham số trong
  //   chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo ProcessPaymentServlet với cấu hình hoặc các thành phần được truyền vào.
   */
  public ProcessPaymentServlet() {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm this bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi.
    this(new CheckoutServiceImpl());
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo ProcessPaymentServlet. Các tham số trong
  //   chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo ProcessPaymentServlet với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param service dữ liệu service dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // HÀM HIỆN TẠI: ProcessPaymentServlet(CheckoutService service)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public ProcessPaymentServlet(CheckoutService service) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật checkoutService bằng giá trị hoặc biểu thức bên phải để
    //   dùng ở bước sau.
    checkoutService = service;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Nút xác nhận quyết toán gửi roomBookingId, folioId, amount và
  //   paymentMethod vào đây. Hàm tạo PaymentRequest rồi phân nhánh: NO_PAYMENT_REQUIRED hoàn tất số
  //   dư 0; BANK_TRANSFER_QR mở vietqr.jsp; CREDIT_CARD tạo URL và chuyển sang VNPay. Dữ liệu tiền
  //   vẫn phải được Service đối chiếu lại với folio.
  /**
   * Nhận dữ liệu gửi từ form và điều phối thao tác theo nhánh yêu cầu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận POST từ form quyết toán của invoice.jsp. Servlet đọc mã phòng, folio, số tiền và phương
   * thức vào PaymentRequest. Nhánh số dư 0 gọi completeZeroBalanceCheckout rồi redirect sang biên
   * nhận. Nhánh BANK_TRANSFER_QR gọi startVietQrTransfer và forward vietqr.jsp với transfer. Nhánh
   * thẻ gọi startVnpayPayment và sendRedirect đến URL VNPay do Service tạo. Đây là nơi chứng minh
   * vì sao mỗi phương thức mở màn hình khác nhau.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws jakarta.servlet.ServletException nếu xảy ra lỗi khi thực hiện thao tác
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // HÀM HIỆN TẠI: doPost(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
  // TÌM HÀM   : completeZeroBalanceCheckout(int roomBookingId,int accountId)
  // TÌM HÀM   : startVietQrTransfer(PaymentRequest request,int roomBookingId)
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // TÌM HÀM   : resolveVnpayBankCode(String paymentMethod)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  //
  // --------------------------------------------------------------------------
  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws jakarta.servlet.ServletException, IOException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC22: hoàn tất số dư 0 hoặc xác nhận trong hộp quyết toán.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Hidden input không được tin tuyệt đối: backend kiểm lại số tiền/folio/trạng thái;
    // lỗi đặt checkoutError và quay invoice.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Nhận roomBookingId, folioId, amount, paymentMethod và dựng
    // PaymentRequest. NO_PAYMENT_REQUIRED -> completeZeroBalanceCheckout; BANK_TRANSFER_QR ->
    // startVietQrTransfer; CREDIT_CARD qua resolveVnpayBankCode -> startVnpayPayment.
    // DỮ LIỆU RA / MÀN HÌNH: Số dư 0: redirect Summary. QR: setAttribute transfer/roomBookingId và
    // forward vietqr.jsp. VNPay: Service trả URL rồi sendRedirect ra cổng. Các return tách ba
    // nhánh.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java — doPost(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM : completeZeroBalanceCheckout
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: completeZeroBalanceCheckout(int roomBookingId,int accountId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM : startVietQrTransfer
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: startVietQrTransfer(PaymentRequest request,int roomBookingId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM : startVnpayPayment
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp)
    // KHAI BÁO THẬT: startVnpayPayment(PaymentRequest request,int roomBookingId,String
    // clientIp,String bankCode)
    //
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP roomBookingId (mã của từng phòng đặt) và giữ trong
    // biến roomValue. Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các
    // dòng kiểm tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // LƯU Ý      : Nếu vừa bấm Hoàn tất trả phòng — đã thanh toán đủ.
    // ĐANG XEM   : ProcessPaymentServlet.java / doPost()
    // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM    : completeZeroBalanceCheckout
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước. Nếu vừa bấm Xác nhận thu tiền /
    // chuyển VNPay. Đang xem ProcessPaymentServlet.java / doPost(). Mở file
    // CheckoutService.java. Trong file đó, Ctrl+F gõ startVnpayPayment. Chọn dòng
    // khai báo hàm có public/private/protected. Tại hàm này, chỉ chữ ký hàm, tham số
    // đầu vào và kiểu trả về; đọc comment ngay phía trên hàm. Đọc xong, theo M5 4
    // tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    String roomValue = request.getParameter("roomBookingId");
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doPost. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã phòng dạng chuỗi từ form quyết toán (roomValue) chưa
      //   có dữ liệu (null) hoặc chuỗi tham số folioId gửi từ trình duyệt (mã hồ sơ chi phí
      //   (folio)) chưa có dữ liệu (null) hoặc chuỗi tham số amount gửi từ trình duyệt (số tiền)
      //   chưa có dữ liệu (null). Nếu đúng, dừng nhánh bằng IllegalArgumentException với thông báo
      //   "Thiếu thông tin quyết toán.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
      // [M5 2 - LUỒNG PHỤ]
      //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Servlet yêu cầu các tham số
      //   roomBookingId, folioId và amount phải có trước khi tạo PaymentRequest. Chuỗi mã được
      //   chuyển bằng Integer.parseInt, tiền bằng BigDecimal; lỗi chuyển số được catch riêng và đưa
      //   checkoutError về invoice.jsp. Service tiếp tục kiểm tra dữ liệu theo hồ sơ thực tế trong
      //   validateSettlement. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh báo
      //   lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới
      //   đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích
      //   phản hồi. Ví dụ cụ thể: Thiếu folioId/amount hoặc mã phòng không đổi được sang số khiến
      //   Servlet trả lỗi về hóa đơn.
      if (roomValue == null
          // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
          //   đúng; nhánh if phía trên xử lý kết quả đó. Đọc tham số từ JSP gửi qua form hoặc URL.
          //   folioId mang mã folio dùng để xác định nhóm phí và khoản thu.
          || request.getParameter("folioId") == null
          // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
          //   đúng; nhánh if phía trên xử lý kết quả đó. Đọc tham số từ JSP gửi qua form hoặc URL.
          //   amount mang số tiền giao dịch.
          || request.getParameter("amount") == null)
        // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Thiếu
        //   thông tin quyết toán.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
        //   nhánh này không chạy.
        throw new IllegalArgumentException("Thiếu thông tin quyết toán.");

      // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
      //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
      //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
      int roomId = Integer.parseInt(roomValue);
      // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng PaymentRequest và giữ ở biến dto. Các lệnh ngay
      //   sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
      PaymentRequest dto = new PaymentRequest();
      // [M5 3 - GIẢI THÍCH CODE] Gán giá trị contextPath đọc từ request bằng getContextPath() vào
      //   đường dẫn gốc của ứng dụng web của đối tượng dto qua setApplicationContextPath. Giá trị
      //   này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      dto.setApplicationContextPath(request.getContextPath());
      // [M5 1 - LUỒNG CHÍNH]
      //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ yêu
      //   cầu dùng phiên hiện tại.
      dto.setAccountId((Integer) request.getSession(false).getAttribute("accountId"));
      // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
      //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
      //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
      dto.setFolioId(Integer.parseInt(request.getParameter("folioId")));
      // [M5 3 - GIẢI THÍCH CODE] Chuyển số tiền từ chuỗi sang BigDecimal để tính bằng số thập phân.
      //   Bước này mới kiểm được cách biểu diễn số; Service còn kiểm dấu, tối đa 2 chữ số thập phân
      //   và so tiền với Balance Due trước khi quyết toán.
      dto.setAmount(new BigDecimal(request.getParameter("amount")));
      // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi tham số paymentMethod gửi từ trình duyệt (phương thức
      //   thanh toán) vào phương thức thanh toán của đối tượng dto qua setPaymentMethod. Giá trị
      //   này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      dto.setPaymentMethod(request.getParameter("paymentMethod"));
      // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi tham số gatewayRef gửi từ trình duyệt (mã tham chiếu
      //   giao dịch) vào mã tham chiếu giao dịch của đối tượng dto qua setGatewayRef. Giá trị này
      //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      dto.setGatewayRef(request.getParameter("gatewayRef"));
      // [M5 3 - GIẢI THÍCH CODE] Phương thức NO_PAYMENT_REQUIRED chọn nhánh đã thanh toán đủ. Hàm
      //   gọi completeZeroBalanceCheckout để server kiểm số dư đúng bằng 0, rồi redirect sang trang
      //   summary của phòng. Giá trị hidden trên form không tự quyết định được checkout.
      if ("NO_PAYMENT_REQUIRED".equals(dto.getPaymentMethod())) {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Server đọc lại số dư và yêu cầu đúng bằng 0, folio đã chốt và
        // phòng đủ điều kiện. Khi đạt mới cập nhật trả phòng; không tin riêng giá trị hidden mà
        // trình duyệt gửi. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của hàm.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : ProcessPaymentServlet.java / doPost()
        // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
        // TÌM HÀM    : completeZeroBalanceCheckout
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutService.completeZeroBalanceCheckout(roomId, dto.getAccountId());
        // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
        //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần
        //   chuyển hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
        response.sendRedirect(request.getContextPath() + "/checkout/summary?roomBookingId=" + roomId);
        // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
        //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
        return;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Phương thức BANK_TRANSFER_QR chọn luồng chuyển khoản. Service tạo
      //   lần Pending và dữ liệu QR; Servlet đặt transfer vào request rồi forward sang vietqr.jsp.
      //   return chặn chạy tiếp sang nhánh VNPay.
      if ("BANK_TRANSFER_QR".equals(dto.getPaymentMethod())) {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Service kiểm hóa đơn, lưu lần chuyển khoản Pending và tạo dữ
        // liệu QR. DTO trả về được Servlet đặt dưới tên transfer để vietqr.jsp dựng ảnh và thông
        // tin chuyển tiền. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của hàm.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : ProcessPaymentServlet.java / doPost()
        // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
        // TÌM HÀM    : startVietQrTransfer
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        VietQrTransferResponse transfer = checkoutService.startVietQrTransfer(dto, roomId);
        // [M5 3 - GIẢI THÍCH CODE] Đặt thông tin QR và lần chuyển khoản (transfer) vào request với
        //   tên transfer (thông tin QR và lần chuyển khoản). Khi forward, JSP đọc bằng ${transfer}
        //   hoặc ${transfer.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
        //   database.
        request.setAttribute("transfer", transfer);
        // [M5 3 - GIẢI THÍCH CODE] Đặt mã phòng đang xử lý (roomId) vào request với tên
        //   roomBookingId (mã của từng phòng đặt). Khi forward, JSP đọc bằng ${roomBookingId} hoặc
        //   ${roomBookingId.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
        //   database.
        request.setAttribute("roomBookingId", roomId);
        // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/vietqr.jsp để server dựng HTML trong
        //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute
        //   vẫn được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
        request.getRequestDispatcher("/views/checkout/vietqr.jsp").forward(request, response);
        // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
        //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
        return;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến bankCode kiểu String rồi nhận giá trị từ biểu thức
      //   bên phải. Biến giữ giá trị bankCode. Ánh xạ lựa chọn trên form sang cấu hình kênh thanh
      //   toán của VNPay. UC22: Với thẻ, service trả URL thanh toán. sendRedirect bên dưới chuyển
      //   trình duyệt ra cổng VNPay.
      String bankCode = resolveVnpayBankCode(dto.getPaymentMethod());
      // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
      //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần
      //   chuyển hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
      response.sendRedirect(
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Service kiểm hóa đơn rồi tạo giao dịch Pending và URL có chữ
          // ký của VNPay. URL được redirect cho khách chọn/thực hiện thanh toán; chỉ tạo URL chưa
          // làm phòng Checked-Out. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của
          // hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : ProcessPaymentServlet.java / doPost()
          // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
          // TÌM HÀM    : startVnpayPayment
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên
          // hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutService.startVnpayPayment(dto, roomId, request.getRemoteAddr(), bankCode));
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
      // [M5 3 - GIẢI THÍCH CODE] Lưu thông báo hoặc kết quả tạm trong session hiện có để lần GET
      //   sau redirect đọc được. false không tạo session mới; Servlet đang làm việc với phiên đã
      //   đăng nhập. Đây là dữ liệu thông báo giữa hai request, không phải cập nhật hóa đơn SQL.
      request
          // [M5 1 - LUỒNG CHÍNH]
          //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ
          //   yêu cầu dùng phiên hiện tại. Truy cập session để lấy tài khoản hiện tại hoặc đọc
          //   thông báo giữa các request.
          .getSession(false)
          // [M5 3 - GIẢI THÍCH CODE] Lưu thông báo hoặc kết quả tạm trong session hiện có để lần
          //   GET sau redirect đọc được. false không tạo session mới; Servlet đang làm việc với
          //   phiên đã đăng nhập. Đây là dữ liệu thông báo giữa hai request, không phải cập nhật
          //   hóa đơn SQL.
          .setAttribute("checkoutError", "Mã hồ sơ hoặc số tiền không hợp lệ.");
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (IllegalArgumentException |
    //   IllegalStateException e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa
    //   thông báo ra màn hình.
    } catch (IllegalArgumentException | IllegalStateException e) {
      // [M5 3 - GIẢI THÍCH CODE] Lưu thông báo hoặc kết quả tạm trong session hiện có để lần GET
      //   sau redirect đọc được. false không tạo session mới; Servlet đang làm việc với phiên đã
      //   đăng nhập. Đây là dữ liệu thông báo giữa hai request, không phải cập nhật hóa đơn SQL.
      request.getSession(false).setAttribute("checkoutError", e.getMessage());
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception e). Các lệnh
    //   trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception e) {
      // [M5 3 - GIẢI THÍCH CODE] Lưu thông báo hoặc kết quả tạm trong session hiện có để lần GET
      //   sau redirect đọc được. false không tạo session mới; Servlet đang làm việc với phiên đã
      //   đăng nhập. Đây là dữ liệu thông báo giữa hai request, không phải cập nhật hóa đơn SQL.
      request
          // [M5 1 - LUỒNG CHÍNH]
          //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ
          //   yêu cầu dùng phiên hiện tại. Truy cập session để lấy tài khoản hiện tại hoặc đọc
          //   thông báo giữa các request.
          .getSession(false)
          // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng setAttribute() trên kết quả
          //   phần biểu thức phía trước.
          .setAttribute(
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước.
              "checkoutError",
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước.
              "Không thể ghi nhận thanh toán. Hãy kiểm tra trạng thái hóa đơn trước khi thử lại.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
    //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần chuyển
    //   hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
    response.sendRedirect(
        // [M5 3 - GIẢI THÍCH CODE] Gọi getContextPath() trên request với các đối số của dòng này;
        //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
        request.getContextPath()
            // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
            //   đang viết nhiều dòng; dấu cộng nối với phần trước.
            + "/checkout/invoice?roomBookingId="
            // [M5 3 - GIẢI THÍCH CODE] Gọi encode() trên URLEncoder với các đối số của dòng này;
            //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            + URLEncoder.encode(roomValue == null ? "" : roomValue, StandardCharsets.UTF_8));
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doPost. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm resolveVnpayBankCode với phạm vi truy cập và kiểu trả về
  //   ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước resolveVnpayBankCode của ProcessPaymentServlet.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Lets VNPay display the card methods enabled for the merchant, including domestic ATM cards.
   *
   *
   * <p>[M5 2 - LUỒNG PHỤ]
   * Luồng phụ phương thức không hợp lệ. Sau khi tách nhánh NO_PAYMENT_REQUIRED và BANK_TRANSFER_QR
   * ở doPost, hàm này chỉ chấp nhận CREDIT_CARD. Giá trị được ánh xạ sang cấu hình để cổng VNPay tự
   * hiển thị kênh ngân hàng hoặc thẻ. Giá trị khác gây IllegalArgumentException, được doPost đưa
   * vào checkoutError rồi quay về hóa đơn.
   *
   * @param paymentMethod phương thức thu tiền của lần giao dịch
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // HÀM HIỆN TẠI: resolveVnpayBankCode(String paymentMethod)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private String resolveVnpayBankCode(String paymentMethod) {
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra phương thức thanh toán (paymentMethod) bằng giá trị cố định
    //   "CREDIT_CARD". Nếu đúng, trả VnpayGateway.GATEWAY_SELECTION_BANK_CODE rồi kết thúc hàm. Nếu
    //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    // [M5 2 - LUỒNG PHỤ]
    //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Sau khi doPost đã tách nhánh
    //   NO_PAYMENT_REQUIRED và BANK_TRANSFER_QR, hàm này chấp nhận CREDIT_CARD để đi VNPay. Giá trị
    //   khác gây lỗi phương thức không hợp lệ, được doPost hiển thị lại trên hóa đơn. Mở tiếp
    //   CheckoutServiceImpl.startVnpayPayment để chỉ kiểm tra số dư dương. Trường hợp hợp lệ: Nếu
    //   điều kiện đúng, hàm trả mã kênh VNPay tương ứng. Trường hợp bị chặn: Nếu không khớp
    //   CREDIT_CARD ở hàm này, bước throw bên dưới báo phương thức không hợp lệ. Ví dụ cụ thể:
    //   CREDIT_CARD được ánh xạ sang cấu hình VNPay; giá trị phương thức lạ đi tới lỗi phương thức.
    if ("CREDIT_CARD".equals(paymentMethod)) return VnpayGateway.GATEWAY_SELECTION_BANK_CODE;
    // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Phương thức
    //   thanh toán không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
    //   nhánh này không chạy.
    throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ.");
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm resolveVnpayBankCode. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
