/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/CheckoutSummaryServlet.java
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
 * FILE       : src/java/com/grandhaven/controller/checkout/CheckoutSummaryServlet.java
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
//   CheckoutSummaryServlet. extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của thành
//   phần.
/**
 * CheckoutSummaryServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC22
 *
 * <p>BR: BR-02, BR-13
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Controller hiển thị màn hình xác nhận hoàn tất trả phòng (Checkout Summary Receipt).
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : CheckoutSummaryServlet.java
 * MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
 * TÌM HÀM    : generateConsolidatedInvoice
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet(
    name = "CheckoutSummaryServlet",
    urlPatterns = {"/checkout/summary", "/reception/checkout/summary"})

public class CheckoutSummaryServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC22: URL /checkout/summary được mở sau nhánh quyết toán thành công.
  //   doGet dùng Room Booking ID trong URL mới để đọc lại folio. Chỉ điều kiện Paid trước lệnh
  //   forward đến summary.jsp, tức Departure complete.

  private final CheckoutService checkoutService;

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo CheckoutSummaryServlet. Các tham số trong
  //   chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo CheckoutSummaryServlet với cấu hình hoặc các thành phần được truyền vào.
   */
  public CheckoutSummaryServlet() {
    // [M5 3 - GIẢI THÍCH CODE] Đưa đối tượng CheckoutServiceImpl mới, chưa được ghi xuống database
    //   vào trường this.checkoutService của đối tượng hiện tại (giá trị checkoutService). this phân
    //   biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    //   database.
    this.checkoutService = new CheckoutServiceImpl();
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo CheckoutSummaryServlet. Các tham số trong
  //   chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo CheckoutSummaryServlet với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param checkoutService dữ liệu checkoutService dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/CheckoutSummaryServlet.java
  // HÀM HIỆN TẠI: CheckoutSummaryServlet(CheckoutService checkoutService)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public CheckoutSummaryServlet(CheckoutService checkoutService) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa checkoutService vào trường this.checkoutService của đối tượng
    //   hiện tại (giá trị checkoutService). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.checkoutService = checkoutService;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đánh dấu hàm thực hiện hoặc ghi đè hợp đồng của
  //   interface/lớp cha. Dòng 2 của khối code: Khai báo hàm doGet với phạm vi truy cập và kiểu trả
  //   về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 3 của khối
  //   code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * Nhận yêu cầu GET, lấy dữ liệu và trả trang hoặc kết quả theo URL chức năng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Sau khi hoàn tất trả phòng, trình duyệt GET trang biên nhận với roomBookingId. Em gọi Service
   * đọc lại hóa đơn và kiểm tra trạng thái trước khi đưa invoice vào request. Khi folio Paid,
   * Servlet forward summary.jsp. Vì trang đọc dữ liệu sau cập nhật nên biên nhận phản ánh hồ sơ vừa
   * quyết toán.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws ServletException nếu xảy ra lỗi khi thực hiện thao tác
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/CheckoutSummaryServlet.java
  // HÀM HIỆN TẠI: doGet(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/CheckoutService.java
  // TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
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
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Màn hình kết quả được GET sau checkout.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Nếu không tải được, theo catch hiển thị lỗi; không dùng dữ liệu cũ từ request POST.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc mã phòng; gọi generateConsolidatedInvoice để lấy dữ liệu hiện tại;
    // đặt invoice và forward summary.jsp theo code bên dưới.
    // DỮ LIỆU RA / MÀN HÌNH: GET mới -> DAO đọc dữ liệu đã commit -> DTO invoice -> JSP hiển thị
    // trạng thái/số dư. Forward không tự thu tiền.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/CheckoutSummaryServlet.java — doGet(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/CheckoutService.java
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
    // ĐANG XEM   : CheckoutSummaryServlet.java / doGet()
    // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM    : generateConsolidatedInvoice
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    String roomBookingIdStr = request.getParameter("roomBookingId");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã phòng dạng chuỗi từ HTTP (roomBookingIdStr) chưa có dữ
    //   liệu (null) hoặc mã phòng dạng chuỗi từ HTTP (roomBookingIdStr) sau khi bỏ khoảng trắng ở
    //   hai đầu rỗng.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (roomBookingIdStr == null || roomBookingIdStr.trim().isEmpty()) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(400, "Thiếu mã phòng đặt.");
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
          // ĐANG XEM   : CheckoutSummaryServlet.java / doGet()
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
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện trạng thái hồ sơ chi phí đọc từ
      //   invoice bằng getFolioStatus() bằng FolioStatus.PAID.  Nếu sai, bỏ qua nhánh này và tiếp
      //   tục theo code bên dưới.
      if (!FolioStatus.PAID.equals(invoice.getFolioStatus())) {
        // [M5 3 - GIẢI THÍCH CODE] Gửi redirect để trình duyệt tạo một request GET mới tới địa chỉ
        //   trong lời gọi. getContextPath giữ đúng ứng dụng đang chạy. Các thông báo cần qua lần
        //   chuyển hướng được giữ trong session; request cũ không được mang nguyên sang trang mới.
        response.sendRedirect(
            // [M5 3 - GIẢI THÍCH CODE] Gọi getContextPath() trên request với các đối số của dòng
            //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            request.getContextPath() + "/checkout/invoice?roomBookingId=" + roomBookingId);
        // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
        //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
        return;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Đặt hóa đơn tổng hợp của phòng (invoice) vào request với tên
      //   invoice (hóa đơn tổng hợp của phòng). Khi forward, JSP đọc bằng ${invoice} hoặc
      //   ${invoice.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("invoice", invoice);
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã của từng phòng đặt (roomBookingId) vào request với tên
      //   roomBookingId (mã của từng phòng đặt). Khi forward, JSP đọc bằng ${roomBookingId} hoặc
      //   ${roomBookingId.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("roomBookingId", roomBookingId);
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/summary.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/summary.jsp").forward(request, response);

    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception e). Các lệnh
    //   trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Không thể tải biên nhận trả phòng." vào
      //   request với tên errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc
      //   bằng ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", "Không thể tải biên nhận trả phòng.");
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
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
