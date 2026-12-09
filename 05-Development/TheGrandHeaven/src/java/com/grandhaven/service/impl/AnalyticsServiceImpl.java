/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
 * VAI TRÒ: ServiceImpl: kiểm nghiệp vụ, transaction và phối hợp DAO, trả kết quả.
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
 * FILE       : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
 * VAI TRÒ    : ServiceImpl xử lý nghiệp vụ, kiểm tra điều kiện và điều phối DAO.
 * BẮT ĐẦU    : Ctrl+F tìm getMonthlyOccupancyAndUtilizationReport.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.service.impl để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.service.impl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.AnalyticsDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.AnalyticsDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.AuditLogDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.AuditLogDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.CheckoutDao để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.dao.CheckoutDao;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.AnalyticsDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.AnalyticsDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.AuditLogDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.AuditLogDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dao.impl.CheckoutDaoImpl để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.dao.impl.CheckoutDaoImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.OccupancyReportResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.OccupancyReportResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.RevenueDashboardResponse để các dòng
//   dưới dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.RevenueDashboardResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.AuditLog để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.AuditLog;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.AnalyticsService để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.service.AnalyticsService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.DbContext để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.util.DbContext;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.util.ReportWorkbook để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.util.ReportWorkbook;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.sql.Connection để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.sql.Connection;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.sql.SQLException để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.sql.SQLException;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.LocalDate để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.time.LocalDate;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.YearMonth để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.time.YearMonth;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp AnalyticsServiceImpl. extends hoặc implements, nếu có, xác
//   định lớp cha và hợp đồng của thành phần.
/**
 * AnalyticsServiceImpl kiểm tra nghiệp vụ và điều phối truy cập dữ liệu.
 *
 * <p>Layer: Service
 *
 * <p>Module: 5
 *
 * <p>UC: UC24, UC25
 *
 * <p>BR: BR-03
 *
 * @author Module 5 Team
 */
public class AnalyticsServiceImpl implements AnalyticsService {
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AuditLogDaoImpl và giữ ở biến auditLogDao. Các lệnh
  //   ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại. UC24:
  //   getRevenueDashboardData kiểm tra quyền, khoảng ngày rồi gọi AnalyticsDaoImpl.findRevenue.
  //   UC25: getMonthlyOccupancyAndUtilizationReport đọc số đêm và phút từ DAO. percentage chuyển
  //   mỗi cặp số thực tế và khả dụng thành tỷ lệ. exportReportToXlsx chuyển cùng DTO sang
  //   ReportWorkbook.
  private final AuditLogDao auditLogDao = new AuditLogDaoImpl();

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo hàm audit với phạm vi truy cập và kiểu
  //   trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 2 của
  //   khối code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * Thực hiện bước audit của AnalyticsServiceImpl.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param accountId mã tài khoản thực hiện thao tác
   * @param action dữ liệu action dùng trong bước xử lý này
   * @param entity dữ liệu entity dùng trong bước xử lý này
   * @param id mã bản ghi được xử lý
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // HÀM HIỆN TẠI: audit(Connection conn,int accountId,String action,String entity,int id)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/AuditLogDao.java
  // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private void audit(Connection conn, int accountId, String action, String entity, int id)
      throws SQLException {
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AuditLog và giữ ở biến log. Các lệnh ngay sau điền
    //   dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    AuditLog log = new AuditLog();
    // [M5 3 - GIẢI THÍCH CODE] Gán mã tài khoản (accountId) vào mã tài khoản của đối tượng log qua
    //   setAccountId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
    //   chuyển trang.
    log.setAccountId(accountId);
    // [M5 3 - GIẢI THÍCH CODE] Gán loại thao tác trong nhật ký (action) vào loại thao tác trong
    //   nhật ký của đối tượng log qua setAction. Giá trị này được các bước sau đọc lại qua getter;
    //   setter chưa tự lưu SQL hay chuyển trang.
    log.setAction(action);
    // [M5 3 - GIẢI THÍCH CODE] Gán entity vào đối tượng dữ liệu chịu tác động của đối tượng log qua
    //   setEntityAffected. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    log.setEntityAffected(entity);
    // [M5 3 - GIẢI THÍCH CODE] Gán java.time.LocalDateTime.now() vào thời điểm ghi nhật ký của đối
    //   tượng log qua setTimestamp. Giá trị này được các bước sau đọc lại qua getter; setter chưa
    //   tự lưu SQL hay chuyển trang.
    log.setTimestamp(java.time.LocalDateTime.now());
    // [M5 3 - GIẢI THÍCH CODE] Gán "Module 5; record=" + id vào chi tiết thao tác của đối tượng log
    //   qua setDetails. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    log.setDetails("Module 5; record=" + id);
    // [M5 3 - GIẢI THÍCH CODE] Gọi insert() trên auditLogDao với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh.
    auditLogDao.insert(conn, log);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm audit. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng AnalyticsDaoImpl và giữ ở biến analyticsDao. Các lệnh
  //   ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
  private final AnalyticsDao analyticsDao = new AnalyticsDaoImpl();
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng CheckoutDaoImpl và giữ ở biến checkoutDao. Các lệnh
  //   ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
  private final CheckoutDao checkoutDao = new CheckoutDaoImpl();

  // [M5 3 - GIẢI THÍCH CODE] Hàm yêu cầu khoảng ngày có thứ tự hợp lệ và không quá 5 năm. Sau kiểm
  //   quyền Admin, DAO đọc folio Paid theo ngày checkout thực tế. Báo cáo và audit đọc được xử lý
  //   trong transaction rồi trả DTO cho Servlet.
  /**
   * UC24 — Kiểm tra khoảng ngày và lấy dữ liệu Dashboard doanh thu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận khoảng ngày từ Servlet, kiểm tra quyền Admin và điều kiện đầu vào rồi gọi
   * analyticsDao.findRevenue. DAO trả các tổng và dòng chi tiết trong RevenueDashboardResponse. DTO
   * quay về Servlet, được đưa sang dashboard.jsp. Khi thầy hỏi số liệu lấy từ đâu, em mở
   * findRevenue và chỉ điều kiện Paid cùng check_out_actual trong SQL. Khai báo biến accountId để
   * giữ mã tài khoản để kiểm tra quyền.
   *
   * @param accountId mã tài khoản thực hiện thao tác
   * @param start ngày bắt đầu khoảng lọc
   * @param end ngày cuối khoảng lọc
   * @return UC24 — Kiểm tra khoảng ngày và lấy dữ liệu Dashboard doanh thu
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // HÀM HIỆN TẠI: getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireRole(Connection conn,int accountId,String role)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/AnalyticsDao.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public RevenueDashboardResponse getRevenueDashboardData(

      int accountId, LocalDate start, LocalDate end) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Admin xem doanh thu theo kỳ ngày.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Doanh thu không phải mọi payment theo paid_at: SQL dùng folio Paid và checkout thực
    // tế.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm ngày; mở Connection/transaction đọc nhất quán; requireRole Admin;
    // analyticsDao.findRevenue, audit và commit.
    // DỮ LIỆU RA / MÀN HÌNH: RevenueDashboardResponse chứa tổng, entries, biểu đồ -> Servlet
    // request dashboard -> JSP render.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java — getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
    // MỞ FILE : src/java/com/grandhaven/dao/AnalyticsDao.java
    // TÌM HÀM : findRevenue
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findRevenue(Connection conn,LocalDate start,LocalDate end)
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra khoảng lọc có ngày đầu/ngày cuối, ngày cuối không trước
    // ngày đầu và không vượt quá 5 năm tính từ ngày đầu. Vi phạm thì dừng bằng lỗi trước khi lấy
    // doanh thu; hợp lệ mới gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : AnalyticsServiceImpl.java / getRevenueDashboardData()
    // MỞ FILE    : src/java/com/grandhaven/dao/AnalyticsDao.java
    // TÌM HÀM    : findRevenue
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : hợp đồng truy vấn; sang AnalyticsDaoImpl cùng hàm để chỉ Paid và
    // check_out_actual
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Khoảng lọc phải có cả hai
    // ngày, ngày cuối không trước ngày đầu và không vượt quá mốc ngày đầu cộng 5 năm. Ví dụ chọn
    // ngày cuối sớm hơn ngày đầu bị từ chối trước DAO. Mở tiếp RevenueDashboardServlet.doGet để
    // chỉ nhánh thông báo về dashboard.jsp. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ,
    // bỏ qua nhánh báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện
    // if bên dưới đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để
    // giải thích phản hồi. Ví dụ cụ thể: Ngày kết thúc sớm hơn ngày bắt đầu hoặc khoảng quá 5 năm
    // đều bị từ chối.
    //
    // --------------------------------------------------------------------------
    if (start == null || end == null || end.isBefore(start) || end.isAfter(start.plusYears(5)))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Khoảng
      //   thời gian không hợp lệ hoặc quá 5 năm.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh
      //   sau throw trong nhánh này không chạy.
      throw new IllegalArgumentException("Khoảng thời gian không hợp lệ hoặc quá 5 năm.");
    // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc ResultSet
    //   được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. BR-03: Kiểm tra quyền Admin tại
    //   database rồi đọc doanh thu và ghi audit trong cùng transaction.
    try (Connection conn = DbContext.getConnection()) {
      // [M5 3 - GIẢI THÍCH CODE] Đặt mức cô lập transaction theo hằng được truyền vào. SERIALIZABLE
      //   dùng cho thao tác cần kiểm soát đồng thời chặt; REPEATABLE_READ dùng cho bước đọc báo
      //   cáo. Cấu hình áp dụng cho Connection hiện tại trước khi chạy nhóm DAO.
      conn.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
      // [M5 3 - GIẢI THÍCH CODE] Tắt chế độ tự commit trên kết nối. Các INSERT/UPDATE tiếp theo
      //   trên Connection này chờ commit chung; nếu có lỗi, rollback có thể hủy toàn bộ phần chưa
      //   commit.
      conn.setAutoCommit(false);
      // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm getRevenueDashboardData. Nếu một lệnh trong
      //   nhóm ném ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía
      //   dưới; thành công thì đi tiếp sau try/catch.
      try {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Em gọi requireRole. Kiểm tra tài khoản có vai trò được phép.
        // Không đạt điều kiện thì luồng dừng bằng lỗi quyền.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : AnalyticsServiceImpl.java / getRevenueDashboardData()
        // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
        // TÌM HÀM    : requireRole
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        checkoutDao.requireRole(conn, accountId, "Admin");
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] Khai báo biến report kiểu RevenueDashboardResponse rồi nhận giá
        // trị từ biểu thức bên phải. Biến giữ giá trị report. Lấy tổng doanh thu, phân nhóm,
        // thống kê tháng và các dòng chi tiết qua DAO. Sau khi kiểm tra quyền Admin,
        // implementation đưa ngày xuống DAO. Kết quả là DTO có tổng doanh thu, số liệu theo nhóm
        // và các dòng chi tiết.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM   : AnalyticsServiceImpl.java / getRevenueDashboardData()
        // MỞ FILE    : src/java/com/grandhaven/dao/AnalyticsDao.java
        // TÌM HÀM    : findRevenue
        // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
        // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
        // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
        //
        // --------------------------------------------------------------------------
        RevenueDashboardResponse report = analyticsDao.findRevenue(conn, start, end);
        // [M5 3 - GIẢI THÍCH CODE] Gọi hàm audit bằng các đối số đang truyền. Xem chữ ký cùng tên
        //   và phần truy vết hiện có để nối kết quả với bên gọi.
        audit(conn, accountId, "READ", "folio", 0);
        // [M5 3 - GIẢI THÍCH CODE] Chốt thành công các thay đổi đang chờ trên Connection này. Chỉ
        //   sau khi toàn bộ thao tác trong try đạt thì dữ liệu của transaction mới được ghi nhận
        //   chung.
        conn.commit();
        // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
        //   khớp thứ tự tham số trong chữ ký hàm. Trả dữ liệu báo cáo tháng về tầng gọi rồi kết
        //   thúc hàm ở nhánh này.
        return report;
      // [M5 2 - LUỒNG PHỤ]
      //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (SQLException |
      //   RuntimeException e). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa
      //   thông báo ra màn hình.
      } catch (SQLException | RuntimeException e) {
        // [M5 3 - GIẢI THÍCH CODE] Hủy các thay đổi chưa commit trên Connection hiện tại vì nhánh
        //   xử lý không đạt hoặc có lỗi. Các lệnh đã chạy trong transaction không được coi là hoàn
        //   tất.
        conn.rollback();
        // [M5 3 - GIẢI THÍCH CODE]  Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
        //   nhánh này không chạy.
        throw e;
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getRevenueDashboardData. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Nếu mẫu available không dương, hàm trả 0 để tránh chia cho 0. Nếu có
  //   mẫu, tính used nhân 100 chia available bằng BigDecimal, làm tròn 2 chữ số HALF_UP rồi trả
  //   double để hiển thị phần trăm.
  /**
   * UC25 — Tính tỷ lệ sử dụng với mẫu số khả dụng và làm tròn hai chữ số.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: Ratios use actual villa-nights and scheduled/completed therapist minutes.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Percentage.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: Chia số đêm có khách cho đêm khả dụng hoặc số phút ca hoàn tất cho phút theo lịch. Mẫu số
   * không dương trả về 0.
   *
   * @param used dữ liệu used dùng trong bước xử lý này
   * @param available dữ liệu available dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // HÀM HIỆN TẠI: percentage(long used,long available)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static double percentage(long used, long available) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Helper tỷ lệ Occupancy/Utilization.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Đơn vị phải cùng loại: đêm/đêm hoặc phút/phút.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: available <= 0 trả 0; còn lại used * 100 / available với BigDecimal, làm
    // tròn 2 chữ số HALF_UP.
    // DỮ LIỆU RA / MÀN HÌNH: Trả tỷ lệ để gán DTO; không UPDATE database, không dùng double cho
    // tiền.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java — percentage(long used,long available)
    //
    // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối số và dấu
    // ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ. UC25: Trả 0 nếu không có
    // công suất khả dụng. Các tỷ lệ còn lại được làm tròn đến hai chữ số thập phân.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : AnalyticsServiceImpl.java / percentage()
    // MỞ FILE    : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // TÌM HÀM    : getVillaOccupancyList
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    return available <= 0
        // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hỏi khi điều kiện của biểu thức ba
        //   ngôi phía trước đúng.
        ? 0
        // [M5 3 - GIẢI THÍCH CODE] Chọn giá trị phía sau dấu hai chấm khi điều kiện của biểu thức
        //   ba ngôi phía trước không đúng.
        : java.math.BigDecimal.valueOf(used)
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng multiply() trên kết quả phần
            //   biểu thức phía trước.
            .multiply(java.math.BigDecimal.valueOf(100))
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng divide() trên kết quả phần
            //   biểu thức phía trước.
            .divide(java.math.BigDecimal.valueOf(available), 2, java.math.RoundingMode.HALF_UP)
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng doubleValue() trên kết quả
            //   phần biểu thức phía trước.
            .doubleValue();
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm percentage. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] DAO trả số đêm villa và số phút chuyên viên của tháng. Service tính
  //   từng tỷ lệ bằng percentage. Công suất toàn khu dùng tổng đêm có khách chia tổng đêm khả dụng,
  //   không lấy trung bình đơn giản các phần trăm.
  /**
   * UC25 — Tổng hợp công suất villa và mức sử dụng chuyên viên theo tháng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: DAO lấy đêm villa và phút therapist. Service tính tỷ lệ để dùng chung cho web và xuất
   * Excel.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em lấy số liệu theo tháng và năm từ findMonthlyMetrics. Với villa, em cộng số đêm có khách và
   * số đêm khả dụng để tính công suất toàn khu, đồng thời tính tỷ lệ từng villa. Với chuyên viên,
   * em chia phút ca hoàn tất cho phút khả dụng. percentage nhân 100 và làm tròn hai chữ số. DTO
   * chứa kết quả để hiển thị web hoặc xuất Excel. Khai báo biến year để giữ năm báo cáo.
   *
   * @param year năm báo cáo được chọn
   * @param month tháng báo cáo được chọn
   * @param accountId mã tài khoản thực hiện thao tác
   * @return UC25 — Tổng hợp công suất villa và mức sử dụng chuyên viên theo tháng
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // HÀM HIỆN TẠI: getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/CheckoutDao.java
  // TÌM HÀM   : requireRole(Connection conn,int accountId,String role)
  //
  // BƯỚC 2 / MỞ FILE: src/java/com/grandhaven/dao/AnalyticsDao.java
  // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
  //
  // BƯỚC 3 / MỞ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : percentage(long used,long available)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public OccupancyReportResponse getMonthlyOccupancyAndUtilizationReport(

      int year, int month, int accountId) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Tính báo cáo công suất tháng được chọn.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Utilization dùng completedMinutes/availableMinutes, không nhầm với số ca.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Kiểm kỳ/Admin; AnalyticsDao.findMonthlyMetrics lấy đêm/phút. percentage
    // tính tỷ lệ từng villa/tổng và therapist.
    // DỮ LIỆU RA / MÀN HÌNH: DTO report -> Servlet -> request report -> report.jsp; hoặc
    // ReportWorkbook.create -> byte[] Excel.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java — getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
    // MỞ FILE : src/java/com/grandhaven/dao/AnalyticsDao.java
    // TÌM HÀM : findMonthlyMetrics
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: findMonthlyMetrics(Connection conn,int year,int month)
    //
    // MỞ FILE : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM : percentage
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: percentage(long used,long available)
    //
    // [M5 3 - GIẢI THÍCH CODE] Năm phải từ 2000 đến 2100; nếu điều kiện có month thì tháng phải từ
    // 1 đến 12. Ngoài giới hạn sẽ ném lỗi để form báo kỳ không hợp lệ, chưa truy vấn dữ liệu.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : AnalyticsServiceImpl.java / getMonthlyOccupancyAndUtilizationReport()
    // MỞ FILE    : src/java/com/grandhaven/dao/AnalyticsDao.java
    // TÌM HÀM    : findMonthlyMetrics
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : kỳ tháng/năm; sang DAOImpl cùng hàm để xem số đêm và số phút
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Validate tại điều kiện code ngay bên dưới. Kiểm tra và lý do: Service kiểm lại năm trong
    // khoảng 2000 đến 2100. Lệnh YearMonth.of ngay sau kiểm tra tính hợp lệ của tháng 1 đến 12.
    // Nhờ đó việc gọi Service vẫn cần kỳ hợp lệ. Mở tiếp ExportReportServlet.doGet để chỉ phản
    // hồi lỗi cho report.jsp. Trường hợp hợp lệ: Khi dữ liệu thỏa yêu cầu hợp lệ, bỏ qua nhánh
    // báo lỗi của if này và tiếp tục xử lý sau đó. Trường hợp bị chặn: Khi điều kiện if bên dưới
    // đúng, yêu cầu đi vào nhánh bị chặn; xem throw/return/rollback ngay sau if để giải thích
    // phản hồi. Ví dụ cụ thể: Năm 1999 bị chặn; năm 2026 nằm trong khoảng năm được phép, còn
    // tháng vẫn phải hợp lệ.
    //
    // --------------------------------------------------------------------------
    if (year < 2000 || year > 2100)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Năm báo
      //   cáo phải từ 2000 đến 2100.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
      //   trong nhánh này không chạy.
      throw new IllegalArgumentException("Năm báo cáo phải từ 2000 đến 2100.");
    // [M5 3 - GIẢI THÍCH CODE] Gọi of() trên YearMonth với các đối số của dòng này; kết quả hoặc
    //   tác động được dùng theo câu lệnh bao quanh. Kiểm tra tháng hợp lệ trước khi truy vấn SQL.
    YearMonth.of(year, month);
    // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc ResultSet
    //   được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. Mở tài nguyên cho bước hiện tại.
    //   Java tự đóng tài nguyên khi rời khối try.
    try (Connection conn = DbContext.getConnection()) {
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Em gọi requireRole. Kiểm tra tài khoản có vai trò được phép. Không
      // đạt điều kiện thì luồng dừng bằng lỗi quyền.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : AnalyticsServiceImpl.java / getMonthlyOccupancyAndUtilizationReport()
      // MỞ FILE    : src/java/com/grandhaven/dao/CheckoutDao.java
      // TÌM HÀM    : requireRole
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      checkoutDao.requireRole(conn, accountId, "Admin");
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến report kiểu OccupancyReportResponse rồi nhận giá trị
      // từ biểu thức bên phải. Biến giữ giá trị report. Đọc số đêm và số phút theo kỳ đã chọn để
      // tính các tỷ lệ.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM   : AnalyticsServiceImpl.java / getMonthlyOccupancyAndUtilizationReport()
      // MỞ FILE    : src/java/com/grandhaven/dao/AnalyticsDao.java
      // TÌM HÀM    : findMonthlyMetrics
      // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
      // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
      // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
      //
      // --------------------------------------------------------------------------
      OccupancyReportResponse report = analyticsDao.findMonthlyMetrics(conn, year, month);
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến used kiểu long rồi nhận giá trị từ biểu thức bên
      //   phải. Biến giữ tổng số đêm villa đã sử dụng để tính công suất toàn khu. Khởi tạo tổng đêm
      //   có khách và tổng đêm khả dụng để tính công suất của toàn khu.
      long used = 0, available = 0;
      // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến
      //   vòng lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Mỗi villa đóng góp số đêm sử dụng
      //   và khả dụng vào tổng toàn khu, đồng thời có tỷ lệ riêng.
      for (var villaMetric : report.getVillaOccupancyList()) {
        // [M5 3 - GIẢI THÍCH CODE] Cộng thêm vào used bằng giá trị hoặc biểu thức bên phải để dùng
        //   ở bước sau. Cộng số đêm có khách của villa hiện tại vào tử số toàn khu.
        used += villaMetric.getOccupiedDays();
        // [M5 3 - GIẢI THÍCH CODE] Cộng thêm vào available bằng giá trị hoặc biểu thức bên phải để
        //   dùng ở bước sau. Cộng số đêm khả dụng của villa hiện tại vào mẫu số toàn khu.
        available += villaMetric.getTotalDays();
        // [M5 3 - GIẢI THÍCH CODE] Gán percentage(villaMetric.getOccupiedDays(),
        //   villaMetric.getTotalDays()) vào tỷ lệ số đêm có khách trên số đêm khả dụng của đối
        //   tượng villaMetric qua setOccupancyRate. Giá trị này được các bước sau đọc lại qua
        //   getter; setter chưa tự lưu SQL hay chuyển trang.
        villaMetric.setOccupancyRate(
            // [M5 3 - GIẢI THÍCH CODE] Gọi getOccupiedDays() trên villaMetric với các đối số của
            //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            percentage(villaMetric.getOccupiedDays(), villaMetric.getTotalDays()));
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Gán percentage(used, available) vào công suất toàn khu theo tổng
      //   số đêm của đối tượng report qua setOverallOccupancyRate. Giá trị này được các bước sau
      //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
      report.setOverallOccupancyRate(percentage(used, available));
      // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến
      //   vòng lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Tính tỷ lệ riêng cho từng chuyên
      //   viên từ số phút hoàn tất và số phút khả dụng.
      for (var therapistMetric : report.getTherapistUtilizationList())
        // [M5 3 - GIẢI THÍCH CODE] Gán percentage(therapistMetric.getCompletedMinutes(),
        //   therapistMetric.getAvailableMinutes()) vào tỷ lệ phút ca hoàn tất trên phút khả dụng
        //   của đối tượng therapistMetric qua setUtilizationRate. Giá trị này được các bước sau đọc
        //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
        therapistMetric.setUtilizationRate(
            // [M5 3 - GIẢI THÍCH CODE] Gọi hàm percentage bằng các đối số đang truyền. Xem chữ ký
            //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
            percentage(
                // [M5 3 - GIẢI THÍCH CODE] Gọi getCompletedMinutes() trên therapistMetric với các
                //   đối số của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
                therapistMetric.getCompletedMinutes(), therapistMetric.getAvailableMinutes()));
      // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
      //   khớp thứ tự tham số trong chữ ký hàm. Trả dữ liệu báo cáo tháng về tầng gọi rồi kết thúc
      //   hàm ở nhánh này.
      return report;
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getMonthlyOccupancyAndUtilizationReport. Kết quả
  //   hoặc ngoại lệ của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm
  //   này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hàm exportReportToXlsx dùng để Chuyển DTO báo cáo thành mảng byte
  //   workbook để Servlet gửi tệp xuống trình duyệt. Đọc các tham số để xác định dữ liệu đầu vào;
  //   các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  /**
   * UC25 — Chuyển dữ liệu báo cáo thành nội dung tệp Excel.
   *
   * @param report dữ liệu báo cáo đã tổng hợp
   * @return nội dung workbook để Servlet gửi xuống trình duyệt
   * @throws java.io.IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // HÀM HIỆN TẠI: exportReportToXlsx(OccupancyReportResponse report)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  @Override
  public byte[] exportReportToXlsx(OccupancyReportResponse report) throws java.io.IOException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Xuất báo cáo đang xem.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Dùng report được truyền vào, không tự lấy một kỳ khác.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Chuyển OccupancyReportResponse tới ReportWorkbook.create tạo workbook và
    // byte[].
    // DỮ LIỆU RA / MÀN HÌNH: byte[] về ExportReportServlet -> header tải file -> response
    // OutputStream -> browser tải Excel.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java — exportReportToXlsx(OccupancyReportResponse report)
    // MỞ FILE : src/java/com/grandhaven/util/ReportWorkbook.java
    // TÌM HÀM : create
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: create(OccupancyReportResponse report)
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // Khi điều kiện không đạt, theo ngoại lệ tới catch trong ExportReportServlet.java → doGet()
    // để chỉ kết quả luồng phụ.
    //
    // [M5 3 - GIẢI THÍCH CODE] Gọi create() trên ReportWorkbook với các đối số của dòng này; kết
    // quả hoặc tác động được dùng theo câu lệnh bao quanh. Đưa cùng bộ dữ liệu báo cáo sang trình
    // tạo workbook để xuất Excel.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : AnalyticsServiceImpl.java / exportReportToXlsx()
    // MỞ FILE    : src/java/com/grandhaven/util/ReportWorkbook.java
    // TÌM HÀM    : create
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : dữ liệu report và các sheet. Sau đó quay ExportReportServlet.doGet, tìm
    // Content-Disposition và os.write
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    return ReportWorkbook.create(report);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm exportReportToXlsx. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
