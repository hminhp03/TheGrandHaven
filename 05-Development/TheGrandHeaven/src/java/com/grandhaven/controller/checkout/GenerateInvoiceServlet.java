/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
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
 * FILE       : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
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

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.ReconciliationOutcome để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.constant.ReconciliationOutcome;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.request.ReconcilePaymentRequest để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.request.ReconcilePaymentRequest;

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
//   GenerateInvoiceServlet. extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của thành
//   phần.
/**
 * GenerateInvoiceServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC21
 *
 * <p>BR: BR-02, BR-07
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Controller cho việc tạo hóa đơn tổng hợp khi trả phòng (Consolidated Invoice).
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : GenerateInvoiceServlet.java
 * MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
 * TÌM HÀM    : generateConsolidatedInvoice
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet(
    name = "GenerateInvoiceServlet",
    urlPatterns = {"/checkout/invoice", "/reception/checkout/invoice", "/checkout"})

public class GenerateInvoiceServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC21: invoice.jsp → Look up invoice → doGet → generateConsolidatedInvoice
  //   → forward về invoice.jsp. Chỉ getParameter("roomBookingId") và setAttribute("invoice",
  //   invoice). Mã phòng đi xuống Service, DTO hóa đơn quay về JSP để hiển thị Balance Due. Với Lưu
  //   điều chỉnh hoặc Chốt số dư, chỉ doPost và tham số action. Sau xử lý, redirect về hóa đơn với
  //   mã phòng để GET lại số phí hoặc trạng thái mới.

  private final CheckoutService checkoutService;

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo GenerateInvoiceServlet. Các tham số trong
  //   chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo GenerateInvoiceServlet với cấu hình hoặc các thành phần được truyền vào.
   */
  public GenerateInvoiceServlet() {
    // [M5 3 - GIẢI THÍCH CODE] Đưa đối tượng CheckoutServiceImpl mới, chưa được ghi xuống database
    //   vào trường this.checkoutService của đối tượng hiện tại (giá trị checkoutService). this phân
    //   biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    //   database.
    this.checkoutService = new CheckoutServiceImpl();
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo GenerateInvoiceServlet. Các tham số trong
  //   chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo GenerateInvoiceServlet với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param checkoutService dữ liệu checkoutService dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // HÀM HIỆN TẠI: GenerateInvoiceServlet(CheckoutService checkoutService)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public GenerateInvoiceServlet(CheckoutService checkoutService) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa checkoutService vào trường this.checkoutService của đối tượng
    //   hiện tại (giá trị checkoutService). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.checkoutService = checkoutService;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Lễ tân bấm Look up invoice thì hàm này nhận GET. Hàm đọc
  //   roomBookingId, gọi generateConsolidatedInvoice, đặt DTO vào request tên invoice và forward về
  //   invoice.jsp. Mã nhập sai được bắt ở catch để trang hiện errorMessage.
  /**
   * Nhận yêu cầu GET, lấy dữ liệu và trả trang hoặc kết quả theo URL chức năng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận yêu cầu tra hóa đơn tại doGet. roomBookingId được đọc từ tham số URL và chuyển thành số
   * để gọi generateConsolidatedInvoice cùng tài khoản thao tác. Kết quả là FolioSummaryResponse,
   * được đặt vào request tên invoice. forward chuyển xử lý sang invoice.jsp và giữ dữ liệu request,
   * nên trang đọc được các khoản phí, số dư và cờ điều kiện trả phòng.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws ServletException nếu xảy ra lỗi khi thực hiện thao tác
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // HÀM HIỆN TẠI: doGet(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
  // TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : isSandboxEndpoint()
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
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC21: nhập mã phòng đặt và bấm Look up invoice.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không có ID thì chỉ mở form. ID sai/lỗi dữ liệu: errorMessage và forward, không
    // checkout.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc roomBookingId từ URL, đổi thành int; lấy accountId từ session. Gọi
    // checkoutService.generateConsolidatedInvoice với hai mã đó.
    // DỮ LIỆU RA / MÀN HÌNH: FolioSummaryResponse trả về được đặt vào request tên invoice. forward
    // giữ request để invoice.jsp đọc invoice.balanceDue/lineItems/folioStatus, render HTML cho
    // browser. Database không gửi Model Java thẳng lên frontend.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java — doGet(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM : generateConsolidatedInvoice
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: generateConsolidatedInvoice(int roomBookingId,int accountId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : generateConsolidatedInvoice
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: generateConsolidatedInvoice(int roomBookingId,int accountId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP roomBookingId (mã của từng phòng đặt) và giữ trong
    // biến roomBookingIdStr. Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null.
    // Các dòng kiểm tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // LƯU Ý      : Nếu vừa bấm Look up invoice.
    // ĐANG XEM   : GenerateInvoiceServlet.java / doGet()
    // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM    : generateConsolidatedInvoice
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    String roomBookingIdStr = request.getParameter("roomBookingId");
    // [M5 3 - GIẢI THÍCH CODE] Nếu chưa có roomBookingId hoặc chuỗi chỉ có khoảng trắng, đây là lần
    //   mở form ban đầu. Hàm forward về invoice.jsp và return để dừng; chưa gọi Service lấy hóa
    //   đơn. Có mã thì đi xuống parseInt và tra cứu.
    if (roomBookingIdStr == null || roomBookingIdStr.trim().isEmpty()) {
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/invoice.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/invoice.jsp").forward(request, response);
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
      int roomBookingId = Integer.parseInt(roomBookingIdStr.trim());

      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến invoice kiểu FolioSummaryResponse để giữ hóa đơn
      //   tổng hợp của phòng. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng
      //   dưới; cần đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm
      //   sau khi lời gọi trả về.
      FolioSummaryResponse invoice =
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Nhận mã phòng và tài khoản để đọc lại hóa đơn qua
          // CheckoutServiceImpl. Kết quả DTO gồm phí, tiền đã ghi nhận, Balance Due và cờ điều
          // kiện checkout; Servlet gắn kết quả vào request tên invoice. Các đối số trong lời gọi
          // bên dưới phải khớp thứ tự tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : GenerateInvoiceServlet.java / doGet()
          // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
          // TÌM HÀM    : generateConsolidatedInvoice
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên
          // hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          checkoutService.generateConsolidatedInvoice(
              // [M5 1 - LUỒNG CHÍNH]
              //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false
              //   giữ yêu cầu dùng phiên hiện tại.
              roomBookingId, (Integer) request.getSession(false).getAttribute("accountId"));
      // [M5 3 - GIẢI THÍCH CODE] Đặt hóa đơn tổng hợp của phòng (invoice) vào request với tên
      //   invoice (hóa đơn tổng hợp của phòng). Khi forward, JSP đọc bằng ${invoice} hoặc
      //   ${invoice.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("invoice", invoice);
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị sandboxEndpoint đọc từ VnpayGateway bằng
      //   isSandboxEndpoint() vào request với tên sandboxPaymentRetryEnabled (cờ bật chức năng thử
      //   lại ở Sandbox). Khi forward, JSP đọc bằng ${sandboxPaymentRetryEnabled} hoặc
      //   ${sandboxPaymentRetryEnabled.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không
      //   ghi vào database.
      request.setAttribute("sandboxPaymentRetryEnabled", VnpayGateway.isSandboxEndpoint());

      // [M5 1 - LUỒNG CHÍNH]
      //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ yêu
      //   cầu dùng phiên hiện tại.
      //
      // [M5 3 - GIẢI THÍCH CODE] UC21: Đọc thông báo của lần POST trước rồi xóa khỏi session để
      //   thông báo chỉ hiện một lần.
      Object flash = request.getSession(false).getAttribute("checkoutMessage");
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra flash đã có dữ liệu (khác null).  Nếu sai, bỏ qua nhánh
      //   này và tiếp tục theo code bên dưới.
      if (flash != null) {
        // [M5 3 - GIẢI THÍCH CODE] Đặt flash vào request với tên successMessage (thông báo thao tác
        //   thành công). Khi forward, JSP đọc bằng ${successMessage} hoặc
        //   ${successMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
        //   database.
        request.setAttribute("successMessage", flash);
        // [M5 1 - LUỒNG CHÍNH]
        //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ
        //   yêu cầu dùng phiên hiện tại.
        request.getSession(false).removeAttribute("checkoutMessage");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 1 - LUỒNG CHÍNH]
      //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ yêu
      //   cầu dùng phiên hiện tại.
      if (request.getSession(false).getAttribute("checkoutError") != null) {
        // [M5 3 - GIẢI THÍCH CODE] Đặt request.getSession(false).getAttribute("checkoutError") vào
        //   request với tên errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc
        //   bằng ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu
        //   cho trang, không ghi vào database.
        request.setAttribute(
            // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
            //   đang viết nhiều dòng; dấu cộng nối với phần trước. Truy cập session để lấy tài
            //   khoản hiện tại hoặc đọc thông báo giữa các request.
            "errorMessage", request.getSession(false).getAttribute("checkoutError"));
        // [M5 1 - LUỒNG CHÍNH]
        //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ
        //   yêu cầu dùng phiên hiện tại.
        request.getSession(false).removeAttribute("checkoutError");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }

      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/invoice.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/invoice.jsp").forward(request, response);

    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi chuyển chuỗi đầu vào sang số tại catch (NumberFormatException e). Các
    //   lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (NumberFormatException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt "Mã phòng đặt không hợp lệ: " + roomBookingIdStr vào request
      //   với tên errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc bằng
      //   ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", "Mã phòng đặt không hợp lệ: " + roomBookingIdStr);
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/invoice.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/invoice.jsp").forward(request, response);
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (IllegalArgumentException
    //   e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn
    //   hình.
    } catch (IllegalArgumentException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị message đọc từ e bằng getMessage() vào request với tên
      //   errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc bằng
      //   ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", e.getMessage());
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/invoice.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/invoice.jsp").forward(request, response);
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception e). Các lệnh
    //   trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Không thể tải hóa đơn." vào request với tên
      //   errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc bằng
      //   ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", "Không thể tải hóa đơn.");
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/invoice.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/invoice.jsp").forward(request, response);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doGet. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm nhận POST của các nút chốt hóa đơn, sửa phí, thử lại Sandbox và
  //   tra soát. Tham số action chọn đúng nhánh; mỗi nhánh gọi Service tương ứng. Sau xử lý, thông
  //   báo được giữ trong session rồi redirect về hóa đơn của phòng.
  /**
   * Nhận dữ liệu gửi từ form và điều phối thao tác theo nhánh yêu cầu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận các thao tác thay đổi hóa đơn tại doPost. Giá trị action từ trường ẩn quyết định gọi
   * điều chỉnh dòng phí, chốt số dư, mở lại Sandbox hoặc tra soát. Mỗi nhánh gọi hàm Service phù
   * hợp bằng mã phòng và dữ liệu thao tác. Sau xử lý, Servlet redirect về hóa đơn để GET lại dữ
   * liệu. Em tìm finalizeInvoice, adjustLineItem, retryUnpaidSandboxPayment hoặc reconcilePayment
   * để chứng minh nhánh vừa demo.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // HÀM HIỆN TẠI: doPost(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // TÌM HÀM   : adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int accountId)
  // TÌM HÀM   : reconcilePayment(com.grandhaven.dto.request.ReconcilePaymentRequest request)
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  //
  // --------------------------------------------------------------------------
  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws IOException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC21: nút điều chỉnh/chốt; UC22: nút tra soát.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Lỗi tham số hoặc nghiệp vụ chuyển thành checkoutError; không coi cứ submit là cập
    // nhật thành công.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc action chọn nhánh: adjust -> adjustLineItem; finalize ->
    // finalizeInvoice; reconcile -> dựng ReconcilePaymentRequest rồi reconcilePayment; retrySandbox
    // -> retryUnpaidSandboxPayment. Một lần bấm chỉ chạy nhánh được chọn.
    // DỮ LIỆU RA / MÀN HÌNH: Thông báo được giữ tạm trong session; sendRedirect về invoice kèm
    // roomBookingId. Browser gửi GET mới, doGet đọc lại database và đặt invoice để hiện tiền/trạng
    // thái mới. Request cũ không tự đi theo redirect.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java — doPost(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : adjustLineItem
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: adjustLineItem(int roomBookingId,int lineItemId,BigDecimal amount,int
    // accountId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : finalizeInvoice
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: finalizeInvoice(int roomBookingId,int accountId)
    //
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP roomBookingId (mã của từng phòng đặt) và giữ trong
    // biến id. Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các dòng kiểm
    // tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // LƯU Ý      : Nếu vừa bấm Xác nhận hóa đơn với khách & chốt số dư.
    // ĐANG XEM   : GenerateInvoiceServlet.java / doPost()
    // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM    : finalizeInvoice
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước. Nếu vừa bấm Lưu điều chỉnh. Đang
    // xem GenerateInvoiceServlet.java / doPost(). Mở file src/java/com/grandhaven/service/CheckoutService.java.
    // Trong file đó, Ctrl+F gõ adjustLineItem. Chọn dòng khai báo hàm có
    // public/private/protected. Tại hàm này, chỉ chữ ký hàm, tham số đầu vào và kiểu
    // trả về; đọc comment ngay phía trên hàm. Đọc xong, theo M5 4 tại hàm vừa mở để
    // đi thêm một bước. Nếu vừa bấm Mở lại thanh toán Sandbox. Đang xem
    // GenerateInvoiceServlet.java / doPost(). Mở file src/java/com/grandhaven/service/CheckoutService.java. Trong
    // file đó, Ctrl+F gõ retryUnpaidSandboxPayment. Chọn dòng khai báo hàm có
    // public/private/protected. Tại hàm này, chỉ chữ ký hàm, tham số đầu vào và kiểu
    // trả về; đọc comment ngay phía trên hàm. Đọc xong, theo M5 4 tại hàm vừa mở để
    // đi thêm một bước. Nếu vừa bấm Lưu kết quả tra soát. Đang xem
    // GenerateInvoiceServlet.java / doPost(). Mở file src/java/com/grandhaven/service/CheckoutService.java. Trong
    // file đó, Ctrl+F gõ reconcilePayment. Chọn dòng khai báo hàm có
    // public/private/protected. Tại hàm này, chỉ chữ ký hàm, tham số đầu vào và kiểu
    // trả về; đọc comment ngay phía trên hàm. Đọc xong, theo M5 4 tại hàm vừa mở để
    // đi thêm một bước. Nếu vừa bấm Xác nhận chưa thu tiền và mở lại hóa đơn. Đang
    // xem GenerateInvoiceServlet.java / doPost(). Mở file src/java/com/grandhaven/service/CheckoutService.java.
    // Trong file đó, Ctrl+F gõ reconcilePayment. Chọn dòng khai báo hàm có
    // public/private/protected. Tại hàm này, chỉ chữ ký hàm, tham số đầu vào và kiểu
    // trả về; đọc comment ngay phía trên hàm. Đọc xong, theo M5 4 tại hàm vừa mở để
    // đi thêm một bước
    //
    // --------------------------------------------------------------------------
    String id = request.getParameter("roomBookingId");
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doPost. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {

      // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
      //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
      //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
      int roomId = Integer.parseInt(id);
      // [M5 1 - LUỒNG CHÍNH]
      //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ yêu
      //   cầu dùng phiên hiện tại.
      int actor = (Integer) request.getSession(false).getAttribute("accountId");
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra chuỗi tham số action gửi từ trình duyệt (loại thao tác
      //   trong nhật ký) bằng giá trị cố định "retrySandbox".  Nếu sai, bỏ qua nhánh này và tiếp
      //   tục theo code bên dưới.
      if ("retrySandbox".equals(request.getParameter("action"))) {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Em gọi retryUnpaidSandboxPayment. Kiểm tra lần Sandbox được khai
        // báo chưa thu tiền trước khi mở lại hồ sơ để thử thanh toán.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : GenerateInvoiceServlet.java / doPost()
        // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
        // TÌM HÀM    : retryUnpaidSandboxPayment
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutService.retryUnpaidSandboxPayment(
            // [M5 3 - GIẢI THÍCH CODE] Em đọc tham số gatewayReference từ request, tức mã tham
            //   chiếu dùng nối callback với lần thanh toán đã lưu. Giá trị từ HTTP là chuỗi; các
            //   bước chuyển kiểu và kiểm tra bên dưới quyết định có được xử lý tiếp. Em đọc tham số
            //   gatewayReference từ request, tức mã tham chiếu của lần thanh toán đang kiểm tra.
            //   Giá trị từ HTTP là chuỗi; các bước chuyển kiểu và kiểm tra bên dưới quyết định có
            //   được xử lý tiếp.
            roomId, request.getParameter("gatewayReference"), actor,
            // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
            //   đang viết nhiều dòng; dấu cộng nối với phần trước. Đọc tham số từ JSP gửi qua form
            //   hoặc URL. confirmedUnpaid mang confirmedUnpaid.
            "on".equals(request.getParameter("confirmedUnpaid")));
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra chuỗi tham số action gửi từ trình duyệt (loại thao tác
      //   trong nhật ký) bằng giá trị cố định "adjust".  Nếu sai, bỏ qua nhánh này và tiếp tục theo
      //   code bên dưới.
      } else if ("adjust".equals(request.getParameter("action"))) {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
        // trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
        // gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : GenerateInvoiceServlet.java / doPost()
        // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
        // TÌM HÀM    : adjustLineItem
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutService.adjustLineItem(
            // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số
            //   phải khớp thứ tự tham số trong chữ ký hàm.
            roomId,
            // [M5 3 - GIẢI THÍCH CODE] Em đọc tham số lineItemId từ request, tức giá trị lineItemId
            //   được truyền giữa các bước của hàm hiện tại. Giá trị từ HTTP là chuỗi; các bước
            //   chuyển kiểu và kiểm tra bên dưới quyết định có được xử lý tiếp.
            Integer.parseInt(request.getParameter("lineItemId")),
            // [M5 3 - GIẢI THÍCH CODE] Em đọc tham số adjustedAmount từ request, tức giá trị
            //   adjustedAmount được truyền giữa các bước của hàm hiện tại. Giá trị từ HTTP là
            //   chuỗi; các bước chuyển kiểu và kiểm tra bên dưới quyết định có được xử lý tiếp.
            new java.math.BigDecimal(request.getParameter("adjustedAmount")),
            // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. actor mang mã tài
            //   khoản thực hiện thao tác. Vị trí từng đối số phải khớp thứ tự tham số trong chữ ký
            //   hàm.
            actor);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra chuỗi tham số action gửi từ trình duyệt (loại thao tác
      //   trong nhật ký) bằng giá trị cố định "reconcile".  Nếu sai, bỏ qua nhánh này và tiếp tục
      //   theo code bên dưới.
      } else if ("reconcile".equals(request.getParameter("action"))) {
        // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ReconcilePaymentRequest và giữ ở biến
        //   reconciliation. Các lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý
        //   hiện tại.
        ReconcilePaymentRequest reconciliation = new ReconcilePaymentRequest();
        // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản đang thực hiện thao tác (actor) vào mã tài
        //   khoản của đối tượng reconciliation qua setAccountId. Giá trị này được các bước sau đọc
        //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        reconciliation.setAccountId(actor);
        // [M5 3 - GIẢI THÍCH CODE] Gán mã phòng đang xử lý (roomId) vào mã của từng phòng đặt của
        //   đối tượng reconciliation qua setRoomBookingId. Giá trị này được các bước sau đọc lại
        //   qua getter; setter chưa tự lưu SQL hay chuyển trang.
        reconciliation.setRoomBookingId(roomId);
        // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi tham số gatewayReference gửi từ trình duyệt (mã tham
        //   chiếu của lần thanh toán đang kiểm tra) vào mã tham chiếu của lần thanh toán đang kiểm
        //   tra của đối tượng reconciliation qua setGatewayReference. Giá trị này được các bước sau
        //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        reconciliation.setGatewayReference(request.getParameter("gatewayReference"));
        // [M5 3 - GIẢI THÍCH CODE] Gán
        //   ReconciliationOutcome.valueOf(request.getParameter("outcome")) vào kết quả đã xác minh
        //   của lần tra soát của đối tượng reconciliation qua setOutcome. Giá trị này được các bước
        //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        reconciliation.setOutcome(ReconciliationOutcome.valueOf(request.getParameter("outcome")));
        // [M5 3 - GIẢI THÍCH CODE] Gán chuỗi tham số evidenceReference gửi từ trình duyệt (mã chứng
        //   từ phục vụ truy vết kết quả tra soát) vào mã chứng từ phục vụ truy vết kết quả tra soát
        //   của đối tượng reconciliation qua setEvidenceReference. Giá trị này được các bước sau
        //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        reconciliation.setEvidenceReference(request.getParameter("evidenceReference"));
        // [M5 3 - GIẢI THÍCH CODE] Chuyển số tiền từ chuỗi sang BigDecimal để tính bằng số thập
        //   phân. Bước này mới kiểm được cách biểu diễn số; Service còn kiểm dấu, tối đa 2 chữ số
        //   thập phân và so tiền với Balance Due trước khi quyết toán.
        reconciliation.setConfirmedAmount(
            // [M5 3 - GIẢI THÍCH CODE] Em đọc tham số confirmedAmount từ request, tức số tiền lễ
            //   tân đã xác minh trong bước tra soát. Giá trị từ HTTP là chuỗi; các bước chuyển kiểu
            //   và kiểm tra bên dưới quyết định có được xử lý tiếp.
            new java.math.BigDecimal(request.getParameter("confirmedAmount")));
        // [M5 3 - GIẢI THÍCH CODE] Gán "on".equals(request.getParameter("bankVerified")) vào xác
        //   nhận đã kiểm tra kết quả với ngân hàng của đối tượng reconciliation qua
        //   setBankVerified. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
        //   SQL hay chuyển trang.
        reconciliation.setBankVerified("on".equals(request.getParameter("bankVerified")));
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Em gọi reconcilePayment. Đối chiếu chứng từ, mã lần thu và số
        // tiền đã xác minh để cập nhật trạng thái giao dịch.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : GenerateInvoiceServlet.java / doPost()
        // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
        // TÌM HÀM    : reconcilePayment
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutService.reconcilePayment(reconciliation);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra chuỗi tham số action gửi từ trình duyệt (loại thao tác
      //   trong nhật ký) bằng giá trị cố định "finalize".  Nếu sai, chạy nhánh else: throw new
      //   IllegalArgumentException("Thao tác không hợp lệ.");.
      } else if ("finalize".equals(request.getParameter("action"))) {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Gọi xử lý chốt hóa đơn: Service kiểm lại điều kiện, ghi các
        // tổng/số dư và trạng thái Finalized qua DAO. Đây là xác nhận hóa đơn với khách, chưa ghi
        // nhận thanh toán thành công. Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số
        // của hàm.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : GenerateInvoiceServlet.java / doPost()
        // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
        // TÌM HÀM    : finalizeInvoice
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutService.finalizeInvoice(roomId, actor);
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Thao tác
      //   không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong nhánh này
      //   không chạy.
      } else throw new IllegalArgumentException("Thao tác không hợp lệ.");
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
              "checkoutMessage",
              // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
              //   đang viết nhiều dòng; dấu cộng nối với phần trước. Đọc tham số từ JSP gửi qua
              //   form hoặc URL. action mang action.
              "retrySandbox".equals(request.getParameter("action"))
                  // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm
                  //   điều kiện đúng; nhánh if phía trên xử lý kết quả đó. Đọc tham số từ JSP gửi
                  //   qua form hoặc URL. action mang action.
                  || ("reconcile".equals(request.getParameter("action"))
                      // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan
                      //   phải cùng đúng; nếu một vế sai thì nhóm AND không đạt. Đọc tham số từ JSP
                      //   gửi qua form hoặc URL. outcome mang outcome.
                      && ReconciliationOutcome.NOT_RECEIVED.name().equals(request.getParameter("outcome")))
                  // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện của biểu
                  //   thức ba ngôi phía trước đúng.
                  ? "Đã xác nhận lần thanh toán trước chưa thu tiền. Hãy kiểm tra và chốt lại hóa đơn để thanh toán lại."
                  // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hai chấm khi điều kiện của
                  //   biểu thức ba ngôi phía trước không đúng.
                  : "Đã cập nhật hóa đơn. Vui lòng kiểm tra số dư trước khi thu/hoàn tiền.");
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
      request.getSession(false).setAttribute("checkoutError", "Không thể cập nhật hóa đơn.");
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
            + java.net.URLEncoder.encode(
                // [M5 3 - GIẢI THÍCH CODE] Cập nhật id bằng giá trị hoặc biểu thức bên phải để dùng
                //   ở bước sau.
                id == null ? "" : id, java.nio.charset.StandardCharsets.UTF_8));
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doPost. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
