/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
 * VAI TRÒ: Model/DTO giữ dữ liệu trong RAM; getter/setter không tự SELECT/UPDATE.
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
 * FILE       : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getMonthlyRevenue; setMonthlyRevenue; getEntries.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.dto.response để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.dto.response;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.HashMap để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.util.HashMap;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.Map để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.Map;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp RevenueDashboardResponse. extends hoặc implements, nếu có,
//   xác định lớp cha và hợp đồng của thành phần.
/**
 * RevenueDashboardResponse mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Response
 *
 * <p>Module: 5
 *
 * <p>UC: UC24
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : RevenueDashboardResponse.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
 * TÌM HÀM    : getRevenueDashboardData
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
public class RevenueDashboardResponse {
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: totalRevenue mang giá trị totalRevenue.
  // Thứ tự này phải khớp lời gọi. UC24: Tổng doanh thu dùng cho ô tổng quan trên dashboard.jsp.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : RevenueDashboardResponse.java
  // GIỮ FILE   : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // TÌM HÀM    : getTotalRevenue
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  private BigDecimal totalRevenue = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: packageRevenue mang giá trị
  //   packageRevenue. Thứ tự này phải khớp lời gọi.
  private BigDecimal packageRevenue = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: spaRevenue mang giá trị spaRevenue. Thứ tự
  //   này phải khớp lời gọi.
  private BigDecimal spaRevenue = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: fbRevenue mang giá trị fbRevenue. Thứ tự
  //   này phải khớp lời gọi.
  private BigDecimal fbRevenue = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: minibarRevenue mang giá trị
  //   minibarRevenue. Thứ tự này phải khớp lời gọi.
  private BigDecimal minibarRevenue = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: laundryRevenue mang giá trị
  //   laundryRevenue. Thứ tự này phải khớp lời gọi.
  private BigDecimal laundryRevenue = BigDecimal.ZERO;

  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng HashMap<> và giữ ở biến revenueByMethod. Các lệnh
  //   ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại. UC24: Tổng theo
  //   phương thức thanh toán, dùng cho bảng cơ cấu thanh toán.
  private Map<String, BigDecimal> revenueByMethod = new HashMap<>();
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng java.util.LinkedHashMap<> và giữ ở biến
  //   monthlyRevenue. Các lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện
  //   tại. UC24: Tổng theo tháng, dùng làm dữ liệu cho biểu đồ tháng.
  private java.util.Map<String, BigDecimal> monthlyRevenue = new java.util.LinkedHashMap<>();
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng java.util.ArrayList<> và giữ ở biến entries. Các lệnh
  //   ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại. UC24: Các dòng phí
  //   chi tiết. Servlet áp bộ lọc category lên danh sách để dựng bảng.
  private java.util.List<RevenueEntryResponse> entries = new java.util.ArrayList<>();

  // [M5 3 - GIẢI THÍCH CODE] Getter getMonthlyRevenue trả doanh thu nhóm theo tháng đang có trong
  //   đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
  //   trước đó.
  /**
   * Đọc trường monthlyRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường monthlyRevenue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return monthlyRevenue của đối tượng hiện tại
   */
  public java.util.Map<String, BigDecimal> getMonthlyRevenue() {
    // [M5 3 - GIẢI THÍCH CODE] Trả doanh thu nhóm theo tháng đang giữ trong monthlyRevenue cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return monthlyRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getMonthlyRevenue. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setMonthlyRevenue nhận tham số monthlyRevenue rồi gán vào
  //   trường this.monthlyRevenue (doanh thu nhóm theo tháng). Đây là đổi đối tượng trong bộ nhớ;
  //   khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường monthlyRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường monthlyRevenue của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setMonthlyRevenue(java.util.Map<String, BigDecimal> value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setMonthlyRevenue(java.util.Map<String, BigDecimal> value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật monthlyRevenue bằng giá trị hoặc biểu thức bên phải để dùng
    //   ở bước sau.
    monthlyRevenue = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setMonthlyRevenue. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getEntries trả danh sách các dòng chi tiết doanh thu đang có
  //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  //   liệu trước đó.
  /**
   * Đọc trường entries của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường entries để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return entries của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getEntries()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public java.util.List<RevenueEntryResponse> getEntries() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getEntries() là getter cho entries.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
    // TÌM HÀM : doGet
    // CẦN CHỈ: câu gọi getEntries và biến nhận/cấp giá trị entries.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả danh sách các dòng chi tiết doanh thu đang giữ trong entries cho
    // bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return entries;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getEntries. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setEntries nhận tham số entries rồi gán vào trường this.entries
  //   (danh sách các dòng chi tiết doanh thu). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường entries của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường entries của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setEntries(java.util.List<RevenueEntryResponse> value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setEntries(java.util.List<RevenueEntryResponse> value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật entries bằng giá trị hoặc biểu thức bên phải để dùng ở bước
    //   sau.
    entries = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setEntries. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện chữ ký hàm hoặc cấu hình annotation; dòng này đi cùng phần
  //   khai báo phía trên.
  private double averageRating;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: totalReviews mang giá trị totalReviews.
  //   Thứ tự này phải khớp lời gọi.
  private int totalReviews;

  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng RevenueDashboardResponse để các bước sau
  //   điền dữ liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị
  //   mặc định hoặc giá trị khởi tạo đã khai báo.
  /**
   * Khởi tạo RevenueDashboardResponse với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: RevenueDashboardResponse()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public RevenueDashboardResponse() {}

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalRevenue trả tổng doanh thu các nhóm đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường totalRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalRevenue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return totalRevenue của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getTotalRevenue()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : totalRevenue (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalRevenue() {
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng doanh thu các nhóm đang giữ trong totalRevenue cho bên gọi.
    //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    //   trả về để dựng phản hồi.
    return totalRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalRevenue. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalRevenue nhận tham số totalRevenue rồi gán vào trường
  //   this.totalRevenue (tổng doanh thu các nhóm). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường totalRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalRevenue của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalRevenue dữ liệu totalRevenue dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setTotalRevenue(BigDecimal totalRevenue)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalRevenue(BigDecimal totalRevenue) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalRevenue(BigDecimal totalRevenue) là setter cho
    // totalRevenue.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setTotalRevenue và biến nhận/cấp giá trị totalRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng doanh thu các nhóm (totalRevenue) vào trường
    // this.totalRevenue của đối tượng hiện tại (tổng doanh thu các nhóm). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalRevenue = totalRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalRevenue. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getPackageRevenue trả doanh thu phòng và gói nghỉ dưỡng đang có
  //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  //   liệu trước đó.
  /**
   * Đọc trường packageRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường packageRevenue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return packageRevenue của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getPackageRevenue()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getPackageRevenue() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPackageRevenue() là getter cho packageRevenue.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi getPackageRevenue và biến nhận/cấp giá trị packageRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả doanh thu phòng và gói nghỉ dưỡng đang giữ trong packageRevenue
    // cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return packageRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getPackageRevenue. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setPackageRevenue nhận tham số packageRevenue rồi gán vào
  //   trường this.packageRevenue (doanh thu phòng và gói nghỉ dưỡng). Đây là đổi đối tượng trong bộ
  //   nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường packageRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường packageRevenue của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param packageRevenue dữ liệu packageRevenue dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setPackageRevenue(BigDecimal packageRevenue)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setPackageRevenue(BigDecimal packageRevenue) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPackageRevenue(BigDecimal packageRevenue) là setter cho
    // packageRevenue.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setPackageRevenue và biến nhận/cấp giá trị packageRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa doanh thu phòng và gói nghỉ dưỡng (packageRevenue) vào trường
    // this.packageRevenue của đối tượng hiện tại (doanh thu phòng và gói nghỉ dưỡng). this phân
    // biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.packageRevenue = packageRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setPackageRevenue. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getSpaRevenue trả doanh thu Spa đang có trong đối tượng. Nó
  //   không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Đọc trường spaRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường spaRevenue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return spaRevenue của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getSpaRevenue()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getSpaRevenue() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getSpaRevenue() là getter cho spaRevenue.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi getSpaRevenue và biến nhận/cấp giá trị spaRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả doanh thu Spa đang giữ trong spaRevenue cho bên gọi. Khi đây là
    // getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để
    // dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return spaRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getSpaRevenue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setSpaRevenue nhận tham số spaRevenue rồi gán vào trường
  //   this.spaRevenue (doanh thu Spa). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải
  //   truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường spaRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường spaRevenue của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param spaRevenue dữ liệu spaRevenue dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setSpaRevenue(BigDecimal spaRevenue)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setSpaRevenue(BigDecimal spaRevenue) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setSpaRevenue(BigDecimal spaRevenue) là setter cho spaRevenue.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setSpaRevenue và biến nhận/cấp giá trị spaRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa doanh thu Spa (spaRevenue) vào trường this.spaRevenue của đối
    // tượng hiện tại (doanh thu Spa). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.spaRevenue = spaRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setSpaRevenue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getFbRevenue trả doanh thu ăn uống đang có trong đối tượng. Nó
  //   không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Đọc trường fbRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường fbRevenue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return fbRevenue của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getFbRevenue()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getFbRevenue() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getFbRevenue() là getter cho fbRevenue.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi getFbRevenue và biến nhận/cấp giá trị fbRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả doanh thu ăn uống đang giữ trong fbRevenue cho bên gọi. Khi đây
    // là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về
    // để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return fbRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getFbRevenue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setFbRevenue nhận tham số fbRevenue rồi gán vào trường
  //   this.fbRevenue (doanh thu ăn uống). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  //   phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường fbRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường fbRevenue của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param fbRevenue dữ liệu fbRevenue dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setFbRevenue(BigDecimal fbRevenue)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setFbRevenue(BigDecimal fbRevenue) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setFbRevenue(BigDecimal fbRevenue) là setter cho fbRevenue.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setFbRevenue và biến nhận/cấp giá trị fbRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa doanh thu ăn uống (fbRevenue) vào trường this.fbRevenue của đối
    // tượng hiện tại (doanh thu ăn uống). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.fbRevenue = fbRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setFbRevenue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getMinibarRevenue trả doanh thu minibar đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường minibarRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường minibarRevenue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return minibarRevenue của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getMinibarRevenue()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getMinibarRevenue() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getMinibarRevenue() là getter cho minibarRevenue.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi getMinibarRevenue và biến nhận/cấp giá trị minibarRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả doanh thu minibar đang giữ trong minibarRevenue cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return minibarRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getMinibarRevenue. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setMinibarRevenue nhận tham số minibarRevenue rồi gán vào
  //   trường this.minibarRevenue (doanh thu minibar). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường minibarRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường minibarRevenue của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param minibarRevenue dữ liệu minibarRevenue dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setMinibarRevenue(BigDecimal minibarRevenue)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setMinibarRevenue(BigDecimal minibarRevenue) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setMinibarRevenue(BigDecimal minibarRevenue) là setter cho
    // minibarRevenue.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setMinibarRevenue và biến nhận/cấp giá trị minibarRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa doanh thu minibar (minibarRevenue) vào trường
    // this.minibarRevenue của đối tượng hiện tại (doanh thu minibar). this phân biệt field với
    // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.minibarRevenue = minibarRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setMinibarRevenue. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getLaundryRevenue trả doanh thu giặt ủi đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường laundryRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường laundryRevenue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return laundryRevenue của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getLaundryRevenue()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getLaundryRevenue() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getLaundryRevenue() là getter cho laundryRevenue.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi getLaundryRevenue và biến nhận/cấp giá trị laundryRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả doanh thu giặt ủi đang giữ trong laundryRevenue cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return laundryRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getLaundryRevenue. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setLaundryRevenue nhận tham số laundryRevenue rồi gán vào
  //   trường this.laundryRevenue (doanh thu giặt ủi). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường laundryRevenue của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường laundryRevenue của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param laundryRevenue dữ liệu laundryRevenue dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setLaundryRevenue(BigDecimal laundryRevenue)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setLaundryRevenue(BigDecimal laundryRevenue) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setLaundryRevenue(BigDecimal laundryRevenue) là setter cho
    // laundryRevenue.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setLaundryRevenue và biến nhận/cấp giá trị laundryRevenue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa doanh thu giặt ủi (laundryRevenue) vào trường
    // this.laundryRevenue của đối tượng hiện tại (doanh thu giặt ủi). this phân biệt field với
    // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.laundryRevenue = laundryRevenue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setLaundryRevenue. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getRevenueByMethod trả doanh thu nhóm theo phương thức thanh
  //   toán đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service
  //   đã gán dữ liệu trước đó.
  /**
   * Đọc trường revenueByMethod của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường revenueByMethod để DAO, Service hoặc phần dựng kết quả đọc theo luồng
   * đang xử lý.
   *
   * @return revenueByMethod của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getRevenueByMethod()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : revenueByMethod (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public Map<String, BigDecimal> getRevenueByMethod() {
    // [M5 3 - GIẢI THÍCH CODE] Trả doanh thu nhóm theo phương thức thanh toán đang giữ trong
    //   revenueByMethod cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    //   Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    return revenueByMethod;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getRevenueByMethod. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setRevenueByMethod nhận tham số revenueByMethod rồi gán vào
  //   trường this.revenueByMethod (doanh thu nhóm theo phương thức thanh toán). Đây là đổi đối
  //   tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường revenueByMethod của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường revenueByMethod của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param revenueByMethod dữ liệu revenueByMethod dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setRevenueByMethod(Map<String, BigDecimal> revenueByMethod)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setRevenueByMethod(Map<String, BigDecimal> revenueByMethod) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setRevenueByMethod(Map<String, BigDecimal> revenueByMethod) là
    // setter cho revenueByMethod.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setRevenueByMethod và biến nhận/cấp giá trị revenueByMethod.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa doanh thu nhóm theo phương thức thanh toán (revenueByMethod) vào
    // trường this.revenueByMethod của đối tượng hiện tại (doanh thu nhóm theo phương thức thanh
    // toán). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java;
    // cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.revenueByMethod = revenueByMethod;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setRevenueByMethod. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getAverageRating trả điểm đánh giá trung bình đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường averageRating của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường averageRating để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return averageRating của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getAverageRating()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : averageRating (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public double getAverageRating() {
    // [M5 3 - GIẢI THÍCH CODE] Trả điểm đánh giá trung bình đang giữ trong averageRating cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return averageRating;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAverageRating. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setAverageRating nhận tham số averageRating rồi gán vào trường
  //   this.averageRating (điểm đánh giá trung bình). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường averageRating của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường averageRating của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param averageRating dữ liệu averageRating dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setAverageRating(double averageRating)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setAverageRating(double averageRating) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setAverageRating(double averageRating) là setter cho averageRating.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setAverageRating và biến nhận/cấp giá trị averageRating.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa điểm đánh giá trung bình (averageRating) vào trường
    // this.averageRating của đối tượng hiện tại (điểm đánh giá trung bình). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.averageRating = averageRating;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAverageRating. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalReviews trả số lượng đánh giá trong kỳ đang có trong
  //   đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
  //   trước đó.
  /**
   * Đọc trường totalReviews của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalReviews để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return totalReviews của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: getTotalReviews()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getTotalReviews() {
    // [M5 3 - GIẢI THÍCH CODE] Trả số lượng đánh giá trong kỳ đang giữ trong totalReviews cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return totalReviews;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalReviews. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalReviews nhận tham số totalReviews rồi gán vào trường
  //   this.totalReviews (số lượng đánh giá trong kỳ). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường totalReviews của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalReviews của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalReviews dữ liệu totalReviews dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
  // HÀM HIỆN TẠI: setTotalReviews(int totalReviews)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalReviews(int totalReviews) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalReviews(int totalReviews) là setter cho totalReviews.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findRevenue
    // CẦN CHỈ: câu gọi setTotalReviews và biến nhận/cấp giá trị totalReviews.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa số lượng đánh giá trong kỳ (totalReviews) vào trường
    // this.totalReviews của đối tượng hiện tại (số lượng đánh giá trong kỳ). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalReviews = totalReviews;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalReviews. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
