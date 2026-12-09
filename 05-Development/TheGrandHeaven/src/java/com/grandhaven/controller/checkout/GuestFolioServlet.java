/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/GuestFolioServlet.java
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
 * FILE       : src/java/com/grandhaven/controller/checkout/GuestFolioServlet.java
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

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.GuestFolioService để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.service.GuestFolioService;
// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.impl.GuestFolioServiceImpl để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.service.impl.GuestFolioServiceImpl;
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
// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.http.HttpSession để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import jakarta.servlet.http.HttpSession;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.io.IOException để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.io.IOException;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.logging.Level để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.util.logging.Level;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.logging.Logger để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.util.logging.Logger;

// [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đăng ký Servlet với container; các URL trong
//   annotation quyết định nơi nhận request. Dòng 2 của khối code: Khai báo lớp GuestFolioServlet.
//   extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của thành phần.
/**
 * GuestFolioServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC21
 *
 * <p>BR: BR-03, BR-07
 *
 * @author Module 5 Team
 */
@WebServlet("/guest/folio")
public class GuestFolioServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm getLogger với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  private static final Logger LOGGER = Logger.getLogger(GuestFolioServlet.class.getName());
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng GuestFolioServiceImpl và giữ ở biến folioService. Các
  //   lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
  private final GuestFolioService folioService = new GuestFolioServiceImpl();

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đánh dấu hàm thực hiện hoặc ghi đè hợp đồng của
  //   interface/lớp cha. Dòng 2 của khối code: Khai báo hàm doGet với phạm vi truy cập và kiểu trả
  //   về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 3 của khối
  //   code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * Nhận yêu cầu GET, lấy dữ liệu và trả trang hoặc kết quả theo URL chức năng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Displays ledger DTOs for the signed-in guest; this endpoint never settles a payment.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws ServletException nếu xảy ra lỗi khi thực hiện thao tác
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/GuestFolioServlet.java
  // HÀM HIỆN TẠI: doGet(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/GuestFolioService.java
  // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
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
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Luồng làm thêm: Guest xem Folio của tôi.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Sai mã/không quyền bị từ chối theo catch.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm session; mã phòng tùy chọn; folioService.getFolios(accountId,
    // roomId); đặt attribute folios.
    // DỮ LIỆU RA / MÀN HÌNH: forward /WEB-INF/views/guest/folio.jsp; giao diện lặp dữ liệu được
    // phép xem.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/GuestFolioServlet.java — doGet(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/GuestFolioService.java
    // TÌM HÀM : getFolios
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: getFolios(int accountId,Integer roomBookingId)
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false giữ yêu
    // cầu dùng phiên hiện tại.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : GuestFolioServlet.java / doGet()
    // MỞ FILE    : src/java/com/grandhaven/service/GuestFolioService.java
    // TÌM HÀM    : getFolios
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    HttpSession session = request.getSession(false);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra session chưa có dữ liệu (null) hoặc không thỏa điều kiện
    //   session.getAttribute("accountId") instanceof Integer.  Nếu sai, bỏ qua nhánh này và tiếp
    //   tục theo code bên dưới.
    if (session == null || !(session.getAttribute("accountId") instanceof Integer)) {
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
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doGet. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {
      // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP roomBookingId (mã của từng phòng đặt) và giữ
      //   trong biến value. Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các
      //   dòng kiểm tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
      String value = request.getParameter("roomBookingId");
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến roomId kiểu Integer rồi nhận giá trị từ biểu thức
      //   bên phải. Biến giữ giá trị roomId.
      Integer roomId = value == null || value.isBlank() ? null : Integer.valueOf(value.trim());
      // [M5 3 - GIẢI THÍCH CODE] Đặt
      //   folioService.getFolios((Integer)session.getAttribute("accountId"), roomId) vào request
      //   với tên folios (giá trị folios). Khi forward, JSP đọc bằng ${folios} hoặc
      //   ${folios.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("folios", folioService.getFolios(
          // [M5 3 - GIẢI THÍCH CODE] Gọi getAttribute() trên session với các đối số của dòng này;
          //   kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          (Integer) session.getAttribute("accountId"), roomId));
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi quyền truy cập tại catch (SecurityException exception). Các lệnh trong
    //   khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (SecurityException exception) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (IllegalArgumentException
    //   exception). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra
    //   màn hình.
    } catch (IllegalArgumentException exception) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã phòng đặt không hợp lệ.");
      // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
      //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
      return;
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception exception). Các
    //   lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception exception) {
      // [M5 3 - GIẢI THÍCH CODE] Em ghi lỗi vào log máy chủ để truy nguyên lỗi xử lý. Thông báo trả
      //   cho giao diện được đặt riêng ở các lệnh phía sau.
      LOGGER.log(Level.SEVERE, "Guest folio could not be loaded", exception);
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Không thể tải hồ sơ chi phí. Vui lòng thử lại
      //   sau." vào request với tên errorMessage (thông báo lỗi hiển thị trên trang). Khi forward,
      //   JSP đọc bằng ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ
      //   liệu cho trang, không ghi vào database.
      request.setAttribute("errorMessage", "Không thể tải hồ sơ chi phí. Vui lòng thử lại sau.");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "folio" vào request với tên portalActive (giá
    //   trị portalActive). Khi forward, JSP đọc bằng ${portalActive} hoặc
    //   ${portalActive.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
    //   database.
    request.setAttribute("portalActive", "folio");
    // [M5 3 - GIẢI THÍCH CODE] Forward tới /WEB-INF/views/guest/folio.jsp để server dựng HTML trong
    //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
    //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
    request.getRequestDispatcher("/WEB-INF/views/guest/folio.jsp").forward(request, response);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doGet. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
