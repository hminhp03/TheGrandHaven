/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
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
 * FILE       : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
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

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.RevenueDashboardResponse để các dòng
//   dưới dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.RevenueDashboardResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.AnalyticsService để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.service.AnalyticsService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.impl.AnalyticsServiceImpl để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.service.impl.AnalyticsServiceImpl;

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
//   RevenueDashboardServlet. extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của
//   thành phần.
/**
 * RevenueDashboardServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC24
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Controller cho Dashboard báo cáo doanh thu tổng hợp.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : RevenueDashboardServlet.java
 * MỞ FILE    : src/java/com/grandhaven/service/AnalyticsService.java
 * TÌM HÀM    : getRevenueDashboardData
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet(
    name = "RevenueDashboardServlet",
    urlPatterns = {"/admin/revenue-dashboard", "/admin/analytics/revenue", "/checkout/dashboard"})

public class RevenueDashboardServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC24: Form lọc trong dashboard.jsp gửi start, end và category. Chỉ lời
  //   gọi Service lấy dữ liệu theo ngày, rồi removeIf thu hẹp dòng chi tiết khi có category.
  //   Servlet forward cùng DTO để JSP hiện dashboard.
  private static final java.util.logging.Logger LOGGER =
      // [M5 3 - GIẢI THÍCH CODE] Gọi getLogger() trên Logger với các đối số của dòng này; kết quả
      //   hoặc tác động được dùng theo câu lệnh bao quanh.
      java.util.logging.Logger.getLogger(RevenueDashboardServlet.class.getName());

  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final AnalyticsService analyticsService;

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo RevenueDashboardServlet. Các tham số trong
  //   chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo RevenueDashboardServlet với cấu hình hoặc các thành phần được truyền vào.
   */
  public RevenueDashboardServlet() {
    // [M5 3 - GIẢI THÍCH CODE] Đưa đối tượng AnalyticsServiceImpl mới, chưa được ghi xuống database
    //   vào trường this.analyticsService của đối tượng hiện tại (giá trị analyticsService). this
    //   phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới
    //   ghi database.
    this.analyticsService = new AnalyticsServiceImpl();
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo RevenueDashboardServlet. Các tham số trong
  //   chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo RevenueDashboardServlet với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param analyticsService dữ liệu analyticsService dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // HÀM HIỆN TẠI: RevenueDashboardServlet(AnalyticsService analyticsService)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public RevenueDashboardServlet(AnalyticsService analyticsService) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa analyticsService vào trường this.analyticsService của đối tượng
    //   hiện tại (giá trị analyticsService). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.analyticsService = analyticsService;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Nhận bộ lọc start, end và category. Hàm kiểm tra khoảng ngày, gọi
  //   AnalyticsService lấy báo cáo, sau đó chỉ lọc danh sách entries nếu chọn nhóm hợp lệ. Các tổng
  //   đã tính theo kỳ vẫn được giữ; dashboard được forward sang dashboard.jsp.
  /**
   * Nhận yêu cầu GET, lấy dữ liệu và trả trang hoặc kết quả theo URL chức năng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận start, end và category từ bộ lọc Dashboard. getRevenueDashboardData trả về DTO báo cáo
   * theo khoảng ngày. Khi có category, removeIf giữ các dòng entries thuộc nhóm đã chọn. Cuối cùng
   * setAttribute dashboard và forward dashboard.jsp để hiện số liệu. Việc lọc category ở đây tác
   * động danh sách chi tiết, còn tổng báo cáo đã được Service lấy theo ngày.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws ServletException nếu xảy ra lỗi khi thực hiện thao tác
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // HÀM HIỆN TẠI: doGet(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/AnalyticsService.java
  // TÌM HÀM   : getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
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
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Mở doanh thu hoặc bấm Lọc doanh thu / xem chi tiết.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Ngày sai -> 400; không quyền -> 403; lỗi dữ liệu có thông báo.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc start/end; mặc định Jan 1 năm nay và hôm nay; kiểm thứ tự/tối đa 5
    // năm. Gọi AnalyticsService. Nhận DTO rồi mới lọc entries theo category M2/M3/M4/M6.
    // DỮ LIỆU RA / MÀN HÌNH: setAttribute dashboard/startDate/endDate/category -> forward
    // dashboard.jsp. Ngày đổi tổng/biểu đồ; category chỉ lọc entries, không đổi tổng và các tập dữ
    // liệu biểu đồ.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java — doGet(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/AnalyticsService.java
    // TÌM HÀM : getRevenueDashboardData
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
    //
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doGet. Nếu một lệnh trong nhóm ném ngoại lệ,
    // Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    // đi tiếp sau try/catch.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // LƯU Ý      : Nếu vừa bấm Lọc doanh thu / xem chi tiết.
    // ĐANG XEM   : RevenueDashboardServlet.java / doGet()
    // MỞ FILE    : src/java/com/grandhaven/service/AnalyticsService.java
    // TÌM HÀM    : getRevenueDashboardData
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    try {
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến today kiểu java.time.LocalDate rồi nhận giá trị từ
      //   biểu thức bên phải. Biến giữ giá trị today. Dùng múi giờ Việt Nam để xác định ngày mặc
      //   định của bộ lọc.
      java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
      // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP start (ngày bắt đầu kỳ) và giữ trong biến
      //   startValue. Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các dòng
      //   kiểm tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
      String startValue = request.getParameter("start"), endValue = request.getParameter("end");
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến start kiểu java.time.LocalDate để giữ ngày bắt đầu
      //   kỳ. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến
      //   dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời gọi
      //   trả về.
      java.time.LocalDate start =
          // [M5 3 - GIẢI THÍCH CODE] Cập nhật startValue bằng giá trị hoặc biểu thức bên phải để
          //   dùng ở bước sau.
          startValue == null || startValue.isBlank()
              // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện của biểu thức
              //   ba ngôi phía trước đúng.
              ? today.withDayOfYear(1)
              // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hai chấm khi điều kiện của biểu
              //   thức ba ngôi phía trước không đúng.
              : java.time.LocalDate.parse(startValue);
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến end kiểu java.time.LocalDate để giữ mốc kết thúc kỳ.
      //   Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến dấu
      //   chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời gọi trả
      //   về.
      java.time.LocalDate end =
          // [M5 3 - GIẢI THÍCH CODE] Cập nhật endValue bằng giá trị hoặc biểu thức bên phải để dùng
          //   ở bước sau.
          endValue == null || endValue.isBlank() ? today : java.time.LocalDate.parse(endValue);
      // [M5 3 - GIẢI THÍCH CODE] Đặt ngày bắt đầu kỳ (start) vào request với tên startDate (ngày
      //   bắt đầu lọc doanh thu). Khi forward, JSP đọc bằng ${startDate} hoặc
      //   ${startDate.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("startDate", start);
      // [M5 3 - GIẢI THÍCH CODE] Đặt mốc kết thúc kỳ (end) vào request với tên endDate (ngày kết
      //   thúc lọc doanh thu). Khi forward, JSP đọc bằng ${endDate} hoặc ${endDate.thuocTinh}.
      //   setAttribute chỉ truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("endDate", end);
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra khoảng lọc có ngày đầu/ngày cuối, ngày cuối không trước
      //   ngày đầu và không vượt quá 5 năm tính từ ngày đầu. Vi phạm thì dừng bằng lỗi trước khi
      //   lấy doanh thu; hợp lệ mới gọi DAO.
      if (end.isBefore(start) || end.isAfter(start.plusYears(5))) {
        // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Invalid
        //   revenue date range". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
        //   nhánh này không chạy.
        throw new IllegalArgumentException("Invalid revenue date range");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Đặt năm báo cáo đọc từ end bằng getYear() vào request với tên
      //   reportYear (năm dùng liên kết sang báo cáo). Khi forward, JSP đọc bằng ${reportYear} hoặc
      //   ${reportYear.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("reportYear", end.getYear());
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị monthValue đọc từ end bằng getMonthValue() vào request
      //   với tên reportMonth (tháng dùng liên kết sang báo cáo). Khi forward, JSP đọc bằng
      //   ${reportMonth} hoặc ${reportMonth.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang,
      //   không ghi vào database.
      request.setAttribute("reportMonth", end.getMonthValue());
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến dashboard kiểu RevenueDashboardResponse để giữ giá
      //   trị dashboard. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần
      //   đọc đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi
      //   lời gọi trả về.
      RevenueDashboardResponse dashboard =
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Service kiểm quyền Admin và khoảng ngày rồi DAO tổng hợp doanh
          // thu folio Paid theo checkout thực tế. DTO trả về chứa các tổng, nhóm, biểu đồ và
          // entries; category ở Servlet lọc phần entries sau bước này. Các đối số trong lời gọi
          // bên dưới phải khớp thứ tự tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : RevenueDashboardServlet.java / doGet()
          // MỞ FILE    : src/java/com/grandhaven/service/AnalyticsService.java
          // TÌM HÀM    : getRevenueDashboardData
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên
          // hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          analyticsService.getRevenueDashboardData(
              // [M5 1 - LUỒNG CHÍNH]
              //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false
              //   giữ yêu cầu dùng phiên hiện tại.
              (Integer) request.getSession(false).getAttribute("accountId"), start, end);
      // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP category (mã nhóm dùng lọc bảng chi tiết doanh
      //   thu) và giữ trong biến category. Trình duyệt gửi dưới dạng String; nếu thiếu,
      //   getParameter trả null. Các dòng kiểm tra/chuyển kiểu sau đó quyết định có được xử lý
      //   tiếp.
      String category = request.getParameter("category");
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã nhóm dùng lọc bảng chi tiết doanh thu (category) đã có
      //   dữ liệu (khác null) và java.util.Set.of("M2", "M3", "M4", "M6").contains(category).  Nếu
      //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
      if (category != null && java.util.Set.of("M2", "M3", "M4", "M6").contains(category))
        // [M5 3 - GIẢI THÍCH CODE] Em loại các dòng chi tiết có nhóm không khớp category. Thao tác
        //   này lọc entries trong DTO đã lấy theo ngày để dựng bảng chi tiết. Predicate giữ các
        //   dòng chi tiết có sourceModule trùng category. Bước này diễn ra trên danh sách entries
        //   sau khi lấy báo cáo theo ngày. Chỉ chỗ setAttribute dashboard để nối với JSP.
        dashboard.getEntries().removeIf(entry -> !category.equals(entry.getSourceModule()));
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã nhóm dùng lọc bảng chi tiết doanh thu (category) vào
      //   request với tên category (mã nhóm dùng lọc bảng chi tiết doanh thu). Khi forward, JSP đọc
      //   bằng ${category} hoặc ${category.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang,
      //   không ghi vào database.
      request.setAttribute("category", category);
      // [M5 3 - GIẢI THÍCH CODE] Đặt dashboard vào request với tên dashboard (giá trị dashboard).
      //   Khi forward, JSP đọc bằng ${dashboard} hoặc ${dashboard.thuocTinh}. setAttribute chỉ
      //   truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("dashboard", dashboard);
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/dashboard.jsp để server dựng HTML
      //   trong cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa
      //   setAttribute vẫn được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/dashboard.jsp").forward(request, response);

    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi quyền truy cập tại catch (SecurityException e). Các lệnh trong khối này
    //   quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (SecurityException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (IllegalArgumentException |
    //   java.time.DateTimeException e). Các lệnh trong khối này quyết định rollback, trả mã HTTP
    //   hoặc đưa thông báo ra màn hình.
    } catch (IllegalArgumentException | java.time.DateTimeException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Khoảng ngày không hợp lệ. Ngày kết thúc phải
      //   từ ngày bắt đầu và trong phạm vi 5 năm." vào request với tên errorMessage (thông báo lỗi
      //   hiển thị trên trang). Khi forward, JSP đọc bằng ${errorMessage} hoặc
      //   ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute(
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          "errorMessage", "Khoảng ngày không hợp lệ. Ngày kết thúc phải từ ngày bắt đầu và trong phạm vi 5 năm.");
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/dashboard.jsp để server dựng HTML
      //   trong cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa
      //   setAttribute vẫn được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/dashboard.jsp").forward(request, response);
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception e). Các lệnh
    //   trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception e) {
      // [M5 3 - GIẢI THÍCH CODE] Em ghi lỗi vào log máy chủ để truy nguyên lỗi xử lý. Thông báo trả
      //   cho giao diện được đặt riêng ở các lệnh phía sau.
      LOGGER.log(java.util.logging.Level.SEVERE, "UC24 revenue dashboard failed", e);
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Không thể tải doanh thu. Vui lòng thử lại
      //   hoặc kiểm tra log máy chủ." vào request với tên errorMessage (thông báo lỗi hiển thị trên
      //   trang). Khi forward, JSP đọc bằng ${errorMessage} hoặc ${errorMessage.thuocTinh}.
      //   setAttribute chỉ truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("errorMessage", "Không thể tải doanh thu. Vui lòng thử lại hoặc kiểm tra log máy chủ.");
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/dashboard.jsp để server dựng HTML
      //   trong cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa
      //   setAttribute vẫn được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/dashboard.jsp").forward(request, response);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doGet. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
