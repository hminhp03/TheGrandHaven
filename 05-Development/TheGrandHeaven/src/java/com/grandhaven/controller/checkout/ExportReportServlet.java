/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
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
 * FILE       : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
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

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.OccupancyReportResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.OccupancyReportResponse;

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

// [M5 3 - GIẢI THÍCH CODE] Nạp java.io.OutputStream để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.io.OutputStream;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.LocalDate để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.time.LocalDate;

// [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đăng ký Servlet với container; các URL trong
//   annotation quyết định nơi nhận request. Dòng 2 của khối code: Đặt tên đăng ký của Servlet theo
//   giá trị cấu hình. Dòng 3 của khối code: Khai báo các URL của Servlet để request được đưa vào
//   doGet hoặc doPost theo phương thức HTTP. Dòng 4 của khối code: Khai báo lớp
//   ExportReportServlet. extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của thành
//   phần.
/**
 * ExportReportServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC25
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Controller cho việc xuất báo cáo công suất sử dụng Villa và chuyên viên trị liệu.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : ExportReportServlet.java
 * MỞ FILE    : src/java/com/grandhaven/service/AnalyticsService.java
 * TÌM HÀM    : getMonthlyOccupancyAndUtilizationReport
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet(
    name = "ExportReportServlet",
    urlPatterns = {"/admin/report", "/admin/export-report", "/admin/reports/export-monthly", "/checkout/report"})

public class ExportReportServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên. UC25: report.jsp có hai thao tác dùng cùng kỳ tháng và năm. Xem báo cáo
  //   forward sang report.jsp với DTO report. Khi có format=xlsx, chỉ đường tạo workbook và
  //   Content-Disposition để chứng minh trình duyệt tải file.
  private static final java.util.logging.Logger LOGGER =
      // [M5 3 - GIẢI THÍCH CODE] Gọi getLogger() trên Logger với các đối số của dòng này; kết quả
      //   hoặc tác động được dùng theo câu lệnh bao quanh.
      java.util.logging.Logger.getLogger(ExportReportServlet.class.getName());

  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private final AnalyticsService analyticsService;

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo ExportReportServlet. Các tham số trong chữ
  //   ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo ExportReportServlet với cấu hình hoặc các thành phần được truyền vào.
   */
  public ExportReportServlet() {
    // [M5 3 - GIẢI THÍCH CODE] Đưa đối tượng AnalyticsServiceImpl mới, chưa được ghi xuống database
    //   vào trường this.analyticsService của đối tượng hiện tại (giá trị analyticsService). this
    //   phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới
    //   ghi database.
    this.analyticsService = new AnalyticsServiceImpl();
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo ExportReportServlet. Các tham số trong chữ
  //   ký là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo ExportReportServlet với cấu hình hoặc các thành phần được truyền vào.
   *
   * @param analyticsService dữ liệu analyticsService dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
  // HÀM HIỆN TẠI: ExportReportServlet(AnalyticsService analyticsService)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public ExportReportServlet(AnalyticsService analyticsService) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa analyticsService vào trường this.analyticsService của đối tượng
    //   hiện tại (giá trị analyticsService). this phân biệt field với tham số trùng tên.
    //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    this.analyticsService = analyticsService;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Nhận tháng, năm và format. Nếu format=xlsx hoặc dùng URL xuất tháng,
  //   hàm tạo byte workbook và gửi file tải xuống. Nếu chỉ xem, hàm đặt report vào request rồi
  //   forward sang report.jsp. Tháng/năm sai bị trả lỗi trước khi truy vấn.
  /**
   * Nhận yêu cầu GET, lấy dữ liệu và trả trang hoặc kết quả theo URL chức năng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em dùng cùng doGet cho xem báo cáo và tải Excel. Servlet đọc month, year, kiểm tra kỳ rồi gọi
   * getMonthlyOccupancyAndUtilizationReport. Nếu format=xlsx, exportReportToXlsx tạo mảng byte,
   * Content-Disposition đặt tên tệp và OutputStream gửi nội dung xuống trình duyệt. Với nhánh xem
   * trên web, report được gắn vào request và forward report.jsp. Đây là lý do hai nút có kết quả
   * hiển thị khác nhau.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws ServletException nếu xảy ra lỗi khi thực hiện thao tác
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
  // HÀM HIỆN TẠI: doGet(HttpServletRequest request,HttpServletResponse response)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/AnalyticsService.java
  // TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
  // TÌM HÀM   : exportReportToXlsx(OccupancyReportResponse report)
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
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Xem báo cáo hoặc Xuất Excel cho tháng/năm.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Kỳ sai báo lỗi; Service kiểm Admin. Chỉ nhánh if thực tế đang demo.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Đọc month/year/format; mặc định kỳ hiện tại; month 1-12, year 2000-2100;
    // gọi Service lấy OccupancyReportResponse.
    // DỮ LIỆU RA / MÀN HÌNH: Preview: request report/selectedYear/selectedMonth rồi forward
    // report.jsp. Export: exportReportToXlsx -> byte[]; header attachment và OutputStream.write gửi
    // file, không forward JSP.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/ExportReportServlet.java — doGet(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/AnalyticsService.java
    // TÌM HÀM : getMonthlyOccupancyAndUtilizationReport
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
    //
    // MỞ FILE : src/java/com/grandhaven/service/AnalyticsService.java
    // TÌM HÀM : exportReportToXlsx
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: exportReportToXlsx(OccupancyReportResponse report)
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến now kiểu LocalDate rồi nhận giá trị từ biểu thức bên
    // phải. Biến giữ thời điểm hiện tại theo múi giờ được cấu hình. Lấy ngày hiện tại ở Việt Nam
    // để chọn tháng và năm mặc định.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // LƯU Ý      : Nếu vừa bấm Xem báo cáo.
    // ĐANG XEM   : ExportReportServlet.java / doGet()
    // MỞ FILE    : src/java/com/grandhaven/service/AnalyticsService.java
    // TÌM HÀM    : getMonthlyOccupancyAndUtilizationReport
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước. Nếu vừa bấm Xuất file Excel.
    // Đang xem ExportReportServlet.java / doGet(). Mở file src/java/com/grandhaven/service/AnalyticsService.java.
    // Trong file đó, Ctrl+F gõ exportReportToXlsx. Chọn dòng khai báo hàm có
    // public/private/protected. Tại hàm này, chỉ chữ ký hàm, tham số đầu vào và kiểu
    // trả về; đọc comment ngay phía trên hàm. Đọc xong, theo M5 4 tại hàm vừa mở để
    // đi thêm một bước
    //
    // --------------------------------------------------------------------------
    LocalDate now = LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến year kiểu int rồi nhận giá trị từ biểu thức bên phải.
    //   Biến giữ năm báo cáo được chọn.
    int year = now.getYear();

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến month kiểu int rồi nhận giá trị từ biểu thức bên phải.
    //   Biến giữ tháng báo cáo được chọn.
    int month = now.getMonthValue();

    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP year (năm báo cáo) và giữ trong biến yearStr. Trình
    //   duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các dòng kiểm tra/chuyển kiểu
    //   sau đó quyết định có được xử lý tiếp.
    String yearStr = request.getParameter("year");
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP month (tháng báo cáo) và giữ trong biến monthStr.
    //   Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null. Các dòng kiểm
    //   tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    String monthStr = request.getParameter("month");
    // [M5 3 - GIẢI THÍCH CODE] Đọc tham số HTTP format (định dạng đầu ra, xlsx chọn tải Excel) và
    //   giữ trong biến format. Trình duyệt gửi dưới dạng String; nếu thiếu, getParameter trả null.
    //   Các dòng kiểm tra/chuyển kiểu sau đó quyết định có được xử lý tiếp.
    String format = request.getParameter("format");

    // [M5 3 - GIẢI THÍCH CODE] Đặt năm báo cáo (year) vào request với tên selectedYear (năm đang
    //   chọn trên form báo cáo). Khi forward, JSP đọc bằng ${selectedYear} hoặc
    //   ${selectedYear.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
    //   database.
    request.setAttribute("selectedYear", year);
    // [M5 3 - GIẢI THÍCH CODE] Đặt tháng báo cáo (month) vào request với tên selectedMonth (tháng
    //   đang chọn trên form báo cáo). Khi forward, JSP đọc bằng ${selectedMonth} hoặc
    //   ${selectedMonth.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
    //   database.
    request.setAttribute("selectedMonth", month);
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doGet. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra yearStr đã có dữ liệu (khác null) và không thỏa điều kiện
      //   yearStr sau khi bỏ khoảng trắng ở hai đầu rỗng.  Nếu sai, bỏ qua nhánh này và tiếp tục
      //   theo code bên dưới.
      if (yearStr != null && !yearStr.trim().isEmpty()) {
        // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
        //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
        //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
        year = Integer.parseInt(yearStr.trim());
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra monthStr đã có dữ liệu (khác null) và không thỏa điều
      //   kiện monthStr sau khi bỏ khoảng trắng ở hai đầu rỗng.  Nếu sai, bỏ qua nhánh này và tiếp
      //   tục theo code bên dưới.
      if (monthStr != null && !monthStr.trim().isEmpty()) {
        // [M5 3 - GIẢI THÍCH CODE] Chuyển mã hoặc số sao từ chuỗi HTTP sang int để gọi tầng Java.
        //   trim/strip nếu có loại khoảng trắng hai đầu. Chuỗi không đúng số hoặc vượt giới hạn int
        //   gây NumberFormatException, được catch phía dưới để hiện lỗi thay vì xử lý sai hồ sơ.
        month = Integer.parseInt(monthStr.trim());
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Năm phải từ 2000 đến 2100; nếu điều kiện có month thì tháng phải
      //   từ 1 đến 12. Ngoài giới hạn sẽ ném lỗi để form báo kỳ không hợp lệ, chưa truy vấn dữ
      //   liệu.
      // [M5 2 - LUỒNG PHỤ]
      //   Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Servlet giới hạn tháng 1
      //   đến 12 và năm 2000 đến 2100. Đầu vào khác định dạng số cũng được bắt khi parseInt. Với
      //   IllegalArgumentException, nhánh catch đặt HTTP 400, gắn errorMessage và forward
      //   report.jsp. Mở tiếp AnalyticsServiceImpl.getMonthlyOccupancyAndUtilizationReport để xem
      //   kiểm tra tại tầng nghiệp vụ. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua
      //   nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if
      //   bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để
      //   giải thích phản hồi. Ví dụ cụ thể: Năm 1999 bị chặn; năm 2026 nằm trong khoảng năm được
      //   phép, còn tháng vẫn phải hợp lệ.
      if (year < 2000 || year > 2100 || month < 1 || month > 12) {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Chọn
        // tháng 1–12 và năm 2000–2100.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
        // trong nhánh này không chạy.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM  : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
        // HÀM HIỆN TẠI: doGet(HttpServletRequest request,HttpServletResponse response)
        // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
        // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/service/AnalyticsService.java
        // TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
        // TÌM HÀM   : exportReportToXlsx(OccupancyReportResponse report)
        // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
        // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh khác.
        //
        // LƯU Ý      : Hàm gọi phía ngoài nhận lỗi để phản hồi hoặc rollback transaction.
        //
        // --------------------------------------------------------------------------
        throw new IllegalArgumentException("Chọn tháng 1–12 và năm 2000–2100.");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Đặt năm báo cáo (year) vào request với tên selectedYear (năm đang
      //   chọn trên form báo cáo). Khi forward, JSP đọc bằng ${selectedYear} hoặc
      //   ${selectedYear.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("selectedYear", year);
      // [M5 3 - GIẢI THÍCH CODE] Đặt tháng báo cáo (month) vào request với tên selectedMonth (tháng
      //   đang chọn trên form báo cáo). Khi forward, JSP đọc bằng ${selectedMonth} hoặc
      //   ${selectedMonth.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("selectedMonth", month);
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến period kiểu java.time.YearMonth rồi nhận giá trị từ
      //   biểu thức bên phải. Biến giữ giá trị period. UC25: Back navigation returns to UC24 for
      //   exactly the same calendar month. Tạo đối tượng kỳ báo cáo để lấy ngày đầu và cuối tháng.
      java.time.YearMonth period = java.time.YearMonth.of(year, month);
      // [M5 3 - GIẢI THÍCH CODE] Đặt period.atDay(1) vào request với tên revenueStart (ngày đầu
      //   tháng của liên kết doanh thu). Khi forward, JSP đọc bằng ${revenueStart} hoặc
      //   ${revenueStart.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("revenueStart", period.atDay(1));
      // [M5 3 - GIẢI THÍCH CODE] Đặt period.atEndOfMonth() vào request với tên revenueEnd (ngày
      //   cuối tháng của liên kết doanh thu). Khi forward, JSP đọc bằng ${revenueEnd} hoặc
      //   ${revenueEnd.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("revenueEnd", period.atEndOfMonth());
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến report kiểu OccupancyReportResponse để giữ giá trị
      //   report. Dấu = bắt đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc
      //   đến dấu chấm phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời
      //   gọi trả về.
      OccupancyReportResponse report =
          // --------------------------------------------------------------------------
          // [M5 3 - GIẢI THÍCH CODE] Service lấy số đêm và số phút của tháng, tính Occupancy và
          // Utilization rồi trả DTO. Tổng công suất khu dùng tổng tử chia tổng mẫu để đúng khi số
          // đêm khả dụng của các villa khác nhau. Các đối số trong lời gọi bên dưới phải khớp thứ
          // tự tham số của hàm.
          //
          // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
          //
          // ĐANG XEM   : ExportReportServlet.java / doGet()
          // MỞ FILE    : src/java/com/grandhaven/service/AnalyticsService.java
          // TÌM HÀM    : getMonthlyOccupancyAndUtilizationReport
          // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
          // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên
          // hàm
          // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
          //
          // --------------------------------------------------------------------------
          analyticsService.getMonthlyOccupancyAndUtilizationReport(
              // [M5 1 - LUỒNG CHÍNH]
              //   Em dùng session đã tồn tại để lấy tài khoản hoặc chuyển thông báo. Tham số false
              //   giữ yêu cầu dùng phiên hiện tại.
              year, month, (Integer) request.getSession(false).getAttribute("accountId"));

      // [M5 3 - GIẢI THÍCH CODE] Nếu format là xlsx hoặc request dùng URL xuất tháng, hàm trả file
      //   Excel thay cho HTML. Nó tạo workbook, đặt kiểu file và Content-Disposition, ghi byte vào
      //   response rồi return để không forward sang report.jsp.
      if ("xlsx".equalsIgnoreCase(format)

          // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
          //   đúng; nhánh if phía trên xử lý kết quả đó.
          || request.getServletPath().equals("/admin/reports/export-monthly")) {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Chuyển DTO báo cáo đã lấy theo kỳ thành byte workbook. Servlet
        // dùng các byte này cho response tải xuống; thao tác không tự thay đổi tháng/năm đã chọn.
        // Các đối số trong lời gọi bên dưới phải khớp thứ tự tham số của hàm.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : ExportReportServlet.java / doGet()
        // MỞ FILE    : src/java/com/grandhaven/service/AnalyticsService.java
        // TÌM HÀM    : exportReportToXlsx
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        byte[] workbook = analyticsService.exportReportToXlsx(report);
        // [M5 3 - GIẢI THÍCH CODE] Khai báo kiểu nội dung response. Với MIME của xlsx, các byte
        //   phía sau được nhận là workbook Excel; với HTML/JSON thì trình duyệt xử lý theo kiểu
        //   tương ứng.
        response.setContentType(
            // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
            //   đang viết nhiều dòng; dấu cộng nối với phần trước.
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        // [M5 3 - GIẢI THÍCH CODE] Gán giá trị cố định "UTF-8" vào giá trị characterEncoding của
        //   đối tượng response qua setCharacterEncoding. Giá trị này được các bước sau đọc lại qua
        //   getter; setter chưa tự lưu SQL hay chuyển trang.
        response.setCharacterEncoding("UTF-8");

        // [M5 3 - GIẢI THÍCH CODE] Khai báo biến filename kiểu String rồi nhận giá trị từ biểu thức
        //   bên phải. Biến giữ giá trị filename.
        String filename = String.format("Occupancy_Utilization_Report_%d_%02d.xlsx", year, month);
        // [M5 3 - GIẢI THÍCH CODE] Đặt header Content-Disposition với attachment và tên file .xlsx.
        //   Đây là thông tin để trình duyệt tải báo cáo xuống thay vì coi nội dung là trang HTML.
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc
        //   ResultSet được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. Mở tài nguyên cho bước
        //   hiện tại. Java tự đóng tài nguyên khi rời khối try.
        try (OutputStream os = response.getOutputStream()) {
          // [M5 3 - GIẢI THÍCH CODE] Ghi mảng byte workbook vào luồng response gửi về trình duyệt.
          //   Byte được tạo từ dữ liệu báo cáo cùng tháng/năm, không phải file Excel đang mở sẵn
          //   trên máy.
          os.write(workbook);
          // [M5 3 - GIẢI THÍCH CODE] Đẩy phần byte báo cáo còn trong bộ đệm của response ra phía
          //   trình duyệt trước khi luồng được đóng.
          os.flush();
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }
        // [M5 3 - GIẢI THÍCH CODE] Em kết thúc hàm tại đây vì nhánh hiện tại đã hoàn tất phản hồi
        //   hoặc thao tác. Các nhánh phía sau không chạy tiếp.
        return;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }

      // [M5 3 - GIẢI THÍCH CODE] Đặt report vào request với tên report (giá trị report). Khi
      //   forward, JSP đọc bằng ${report} hoặc ${report.thuocTinh}. setAttribute chỉ truyền dữ liệu
      //   cho trang, không ghi vào database.
      request.setAttribute("report", report);
      // [M5 3 - GIẢI THÍCH CODE] Đặt
      //   java.time.ZonedDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy
      //   HH:mm:ss")) vào request với tên reportGeneratedAt (thời điểm tạo báo cáo để hiển thị).
      //   Khi forward, JSP đọc bằng ${reportGeneratedAt} hoặc ${reportGeneratedAt.thuocTinh}.
      //   setAttribute chỉ truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("reportGeneratedAt", java.time.ZonedDateTime.now(
              // [M5 3 - GIẢI THÍCH CODE] Gọi of() trên ZoneId với các đối số của dòng này; kết quả
              //   hoặc tác động được dùng theo câu lệnh bao quanh.
              java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
          // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng format() trên kết quả phần
          //   biểu thức phía trước.
          .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
      // [M5 3 - GIẢI THÍCH CODE] Đặt năm báo cáo (year) vào request với tên selectedYear (năm đang
      //   chọn trên form báo cáo). Khi forward, JSP đọc bằng ${selectedYear} hoặc
      //   ${selectedYear.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("selectedYear", year);
      // [M5 3 - GIẢI THÍCH CODE] Đặt tháng báo cáo (month) vào request với tên selectedMonth (tháng
      //   đang chọn trên form báo cáo). Khi forward, JSP đọc bằng ${selectedMonth} hoặc
      //   ${selectedMonth.thuocTinh}. setAttribute chỉ truyền dữ liệu cho trang, không ghi vào
      //   database.
      request.setAttribute("selectedMonth", month);
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/report.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/report.jsp").forward(request, response);

    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi quyền truy cập tại catch (SecurityException e). Các lệnh trong khối này
    //   quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (SecurityException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (IllegalArgumentException
    //   e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn
    //   hình.
    } catch (IllegalArgumentException e) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Chọn tháng 1–12 và năm 2000–2100." vào
      //   request với tên errorMessage (thông báo lỗi hiển thị trên trang). Khi forward, JSP đọc
      //   bằng ${errorMessage} hoặc ${errorMessage.thuocTinh}. setAttribute chỉ truyền dữ liệu cho
      //   trang, không ghi vào database.
      request.setAttribute("errorMessage", "Chọn tháng 1–12 và năm 2000–2100.");
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/report.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/report.jsp").forward(request, response);
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception e). Các lệnh
    //   trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception e) {
      // [M5 3 - GIẢI THÍCH CODE] Em ghi lỗi vào log máy chủ để truy nguyên lỗi xử lý. Thông báo trả
      //   cho giao diện được đặt riêng ở các lệnh phía sau.
      LOGGER.log(java.util.logging.Level.SEVERE, "UC25 monthly report failed", e);
      // [M5 3 - GIẢI THÍCH CODE] Đặt mã HTTP theo hằng hoặc số trong lời gọi: 403 là thiếu quyền,
      //   400 là đầu vào không hợp lệ, 500 là lỗi server. sendError gửi phản hồi lỗi; setStatus chỉ
      //   đặt mã để các dòng tiếp theo còn có thể dựng trang thông báo.
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      // [M5 3 - GIẢI THÍCH CODE] Đặt giá trị cố định "Không thể tạo báo cáo. Vui lòng thử lại hoặc
      //   kiểm tra log máy chủ." vào request với tên errorMessage (thông báo lỗi hiển thị trên
      //   trang). Khi forward, JSP đọc bằng ${errorMessage} hoặc ${errorMessage.thuocTinh}.
      //   setAttribute chỉ truyền dữ liệu cho trang, không ghi vào database.
      request.setAttribute("errorMessage", "Không thể tạo báo cáo. Vui lòng thử lại hoặc kiểm tra log máy chủ.");
      // [M5 3 - GIẢI THÍCH CODE] Forward tới /views/checkout/report.jsp để server dựng HTML trong
      //   cùng request. Các thuộc tính invoice/report/dashboard hoặc thông báo vừa setAttribute vẫn
      //   được giữ cho JSP; URL trình duyệt không tự đổi bởi forward.
      request.getRequestDispatcher("/views/checkout/report.jsp").forward(request, response);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doGet. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
