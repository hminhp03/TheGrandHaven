/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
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
 * FILE       : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getYear; setYear; getMonth.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.dto.response để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.dto.response;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.ArrayList để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.util.ArrayList;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.List để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.List;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp OccupancyReportResponse. extends hoặc implements, nếu có,
//   xác định lớp cha và hợp đồng của thành phần.
/**
 * OccupancyReportResponse mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Response
 *
 * <p>Module: 5
 *
 * <p>UC: UC25
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : OccupancyReportResponse.java
 * MỞ FILE    : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
 * TÌM HÀM    : doGet
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang demo
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
public class OccupancyReportResponse {
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ năm báo cáo được chọn. Giá trị của trường được đọc và
  // gán qua các phương thức của đối tượng.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : OccupancyReportResponse.java
  // GIỮ FILE   : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // TÌM HÀM    : getVillaOccupancyList
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  private int year;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tháng báo cáo được chọn. Giá trị của trường được đọc và
  //   gán qua các phương thức của đối tượng.
  private int month;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng số villa trong kết quả báo cáo. Giá trị của trường
  //   được đọc và gán qua các phương thức của đối tượng.
  private int totalVillas;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ công suất toàn khu theo tổng số đêm. Giá trị của trường
  //   được đọc và gán qua các phương thức của đối tượng. UC25: Tỷ lệ toàn khu bằng tổng số đêm có
  //   khách chia tổng số đêm khả dụng, nhân 100.
  private double overallOccupancyRate;

  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ArrayList<> và giữ ở biến villaOccupancyList. Các
  //   lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại. UC25: Các dòng
  //   theo villa được dùng trong report.jsp và sheet Villa Occupancy.
  private List<VillaOccupancyItem> villaOccupancyList = new ArrayList<>();
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ArrayList<> và giữ ở biến therapistUtilizationList.
  //   Các lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại. UC25: Các
  //   dòng theo chuyên viên được dùng trong report.jsp và sheet Therapist Utilization.
  private List<TherapistUtilizationItem> therapistUtilizationList = new ArrayList<>();

  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng OccupancyReportResponse để các bước sau
  //   điền dữ liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị
  //   mặc định hoặc giá trị khởi tạo đã khai báo.
  /**
   * Khởi tạo OccupancyReportResponse với cấu hình hoặc các thành phần được truyền vào.
   */
  public OccupancyReportResponse() {}

  // [M5 3 - GIẢI THÍCH CODE] Getter getYear trả năm báo cáo đang có trong đối tượng. Nó không tự
  //   SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về năm báo cáo được chọn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường year để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return năm báo cáo được chọn
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: getYear()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getYear() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getYear() là getter cho year.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/ReportWorkbook.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi getYear và biến nhận/cấp giá trị year.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả năm báo cáo đang giữ trong year cho bên gọi. Khi đây là getter
    // Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để dựng
    // phản hồi.
    //
    // --------------------------------------------------------------------------
    return year;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getYear. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setYear nhận tham số year rồi gán vào trường this.year (năm báo
  //   cáo). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO
  //   có INSERT/UPDATE.
  /**
   * Gán năm báo cáo được chọn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường year của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param year năm báo cáo được chọn
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: setYear(int year)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setYear(int year) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setYear(int year) là setter cho year.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findMonthlyMetrics
    // CẦN CHỈ: câu gọi setYear và biến nhận/cấp giá trị year.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa năm báo cáo (year) vào trường this.year của đối tượng hiện tại
    // (năm báo cáo). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ
    // nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.year = year;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setYear. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getMonth trả tháng báo cáo đang có trong đối tượng. Nó không tự
  //   SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về tháng báo cáo được chọn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường month để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return tháng báo cáo được chọn
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: getMonth()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getMonth() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getMonth() là getter cho month.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/ReportWorkbook.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi getMonth và biến nhận/cấp giá trị month.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tháng báo cáo đang giữ trong month cho bên gọi. Khi đây là
    // getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để
    // dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return month;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getMonth. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setMonth nhận tham số month rồi gán vào trường this.month
  //   (tháng báo cáo). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối
  //   tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán tháng báo cáo được chọn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường month của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param month tháng báo cáo được chọn
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: setMonth(int month)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setMonth(int month) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setMonth(int month) là setter cho month.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findMonthlyMetrics
    // CẦN CHỈ: câu gọi setMonth và biến nhận/cấp giá trị month.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tháng báo cáo (month) vào trường this.month của đối tượng hiện
    // tại (tháng báo cáo). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi
    // bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.month = month;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setMonth. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalVillas trả tổng số villa trong báo cáo đang có trong
  //   đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
  //   trước đó.
  /**
   * Trả về tổng số villa trong kết quả báo cáo.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalVillas để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return tổng số villa trong kết quả báo cáo
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: getTotalVillas()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getTotalVillas() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalVillas() là getter cho totalVillas.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/ReportWorkbook.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi getTotalVillas và biến nhận/cấp giá trị totalVillas.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng số villa trong báo cáo đang giữ trong totalVillas cho bên
    // gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    // liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalVillas;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalVillas. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalVillas nhận tham số totalVillas rồi gán vào trường
  //   this.totalVillas (tổng số villa trong báo cáo). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán tổng số villa trong kết quả báo cáo.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalVillas của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalVillas tổng số villa trong kết quả báo cáo
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: setTotalVillas(int totalVillas)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalVillas(int totalVillas) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalVillas(int totalVillas) là setter cho totalVillas.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findMonthlyMetrics
    // CẦN CHỈ: câu gọi setTotalVillas và biến nhận/cấp giá trị totalVillas.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng số villa trong báo cáo (totalVillas) vào trường
    // this.totalVillas của đối tượng hiện tại (tổng số villa trong báo cáo). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalVillas = totalVillas;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalVillas. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getOverallOccupancyRate trả công suất toàn khu theo tổng số đêm
  //   đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã
  //   gán dữ liệu trước đó.
  /**
   * Trả về công suất toàn khu theo tổng số đêm.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường overallOccupancyRate để DAO, Service hoặc phần dựng kết quả đọc theo
   * luồng đang xử lý.
   *
   * @return công suất toàn khu theo tổng số đêm
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: getOverallOccupancyRate()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public double getOverallOccupancyRate() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getOverallOccupancyRate() là getter cho overallOccupancyRate.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/ReportWorkbook.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi getOverallOccupancyRate và biến nhận/cấp giá trị overallOccupancyRate.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả công suất toàn khu theo tổng số đêm đang giữ trong
    // overallOccupancyRate cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết
    // quả Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return overallOccupancyRate;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getOverallOccupancyRate. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setOverallOccupancyRate nhận tham số overallOccupancyRate rồi
  //   gán vào trường this.overallOccupancyRate (công suất toàn khu theo tổng số đêm). Đây là đổi
  //   đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán công suất toàn khu theo tổng số đêm.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường overallOccupancyRate của đối tượng. Khi lưu dữ
   * liệu, Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param overallOccupancyRate công suất toàn khu theo tổng số đêm
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: setOverallOccupancyRate(double overallOccupancyRate)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setOverallOccupancyRate(double overallOccupancyRate) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setOverallOccupancyRate(double overallOccupancyRate) là setter cho
    // overallOccupancyRate.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM : getMonthlyOccupancyAndUtilizationReport
    // CẦN CHỈ: câu gọi setOverallOccupancyRate và biến nhận/cấp giá trị overallOccupancyRate.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa công suất toàn khu theo tổng số đêm (overallOccupancyRate) vào
    // trường this.overallOccupancyRate của đối tượng hiện tại (công suất toàn khu theo tổng số
    // đêm). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java;
    // cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.overallOccupancyRate = overallOccupancyRate;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setOverallOccupancyRate. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getVillaOccupancyList trả danh sách số đêm sử dụng và khả dụng
  //   của villa đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
  //   DAO/Service đã gán dữ liệu trước đó.
  /**
   * Đọc trường villaOccupancyList của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường villaOccupancyList để DAO, Service hoặc phần dựng kết quả đọc theo luồng
   * đang xử lý.
   *
   * @return villaOccupancyList của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: getVillaOccupancyList()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public List<VillaOccupancyItem> getVillaOccupancyList() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getVillaOccupancyList() là getter cho villaOccupancyList.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/ReportWorkbook.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi getVillaOccupancyList và biến nhận/cấp giá trị villaOccupancyList.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM : getMonthlyOccupancyAndUtilizationReport
    // CẦN CHỈ: câu gọi getVillaOccupancyList và biến nhận/cấp giá trị villaOccupancyList.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả danh sách số đêm sử dụng và khả dụng của villa đang giữ trong
    // villaOccupancyList cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    // Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return villaOccupancyList;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getVillaOccupancyList. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setVillaOccupancyList nhận tham số villaOccupancyList rồi gán
  //   vào trường this.villaOccupancyList (danh sách số đêm sử dụng và khả dụng của villa). Đây là
  //   đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
  //   INSERT/UPDATE.
  /**
   * Gán trường villaOccupancyList của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường villaOccupancyList của đối tượng. Khi lưu dữ
   * liệu, Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param villaOccupancyList dữ liệu villaOccupancyList dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: setVillaOccupancyList(List<VillaOccupancyItem> villaOccupancyList)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setVillaOccupancyList(List<VillaOccupancyItem> villaOccupancyList) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setVillaOccupancyList(List<VillaOccupancyItem> villaOccupancyList)
    // là setter cho villaOccupancyList.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findMonthlyMetrics
    // CẦN CHỈ: câu gọi setVillaOccupancyList và biến nhận/cấp giá trị villaOccupancyList.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa danh sách số đêm sử dụng và khả dụng của villa
    // (villaOccupancyList) vào trường this.villaOccupancyList của đối tượng hiện tại (danh sách
    // số đêm sử dụng và khả dụng của villa). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.villaOccupancyList = villaOccupancyList;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setVillaOccupancyList. Kết quả hoặc ngoại lệ của
  //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTherapistUtilizationList trả danh sách số phút sử dụng và
  //   khả dụng của chuyên viên đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay
  //   chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Đọc trường therapistUtilizationList của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường therapistUtilizationList để DAO, Service hoặc phần dựng kết quả đọc theo
   * luồng đang xử lý.
   *
   * @return therapistUtilizationList của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: getTherapistUtilizationList()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public List<TherapistUtilizationItem> getTherapistUtilizationList() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTherapistUtilizationList() là getter cho
    // therapistUtilizationList.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/ReportWorkbook.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi getTherapistUtilizationList và biến nhận/cấp giá trị
    // therapistUtilizationList.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM : getMonthlyOccupancyAndUtilizationReport
    // CẦN CHỈ: câu gọi getTherapistUtilizationList và biến nhận/cấp giá trị
    // therapistUtilizationList.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả danh sách số phút sử dụng và khả dụng của chuyên viên đang giữ
    // trong therapistUtilizationList cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu
    // là kết quả Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return therapistUtilizationList;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTherapistUtilizationList. Kết quả hoặc ngoại lệ
  //   của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTherapistUtilizationList nhận tham số
  //   therapistUtilizationList rồi gán vào trường this.therapistUtilizationList (danh sách số phút
  //   sử dụng và khả dụng của chuyên viên). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  //   phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường therapistUtilizationList của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường therapistUtilizationList của đối tượng. Khi lưu
   * dữ liệu, Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param therapistUtilizationList dữ liệu therapistUtilizationList dùng trong bước xử lý
   * này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // HÀM HIỆN TẠI: setTherapistUtilizationList(List<TherapistUtilizationItem> therapistUtilizationList)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTherapistUtilizationList(List<TherapistUtilizationItem> therapistUtilizationList) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTherapistUtilizationList(List<TherapistUtilizationItem>
    // therapistUtilizationList) là setter cho therapistUtilizationList.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : findMonthlyMetrics
    // CẦN CHỈ: câu gọi setTherapistUtilizationList và biến nhận/cấp giá trị
    // therapistUtilizationList.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa danh sách số phút sử dụng và khả dụng của chuyên viên
    // (therapistUtilizationList) vào trường this.therapistUtilizationList của đối tượng hiện tại
    // (danh sách số phút sử dụng và khả dụng của chuyên viên). this phân biệt field với tham số
    // trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.therapistUtilizationList = therapistUtilizationList;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTherapistUtilizationList. Kết quả hoặc ngoại lệ
  //   của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo lớp VillaOccupancyItem. extends hoặc implements, nếu có, xác
  //   định lớp cha và hợp đồng của thành phần.
  /**
   * OccupancyReportResponse mang dữ liệu giữa các bước xử lý và hiển thị.
   *
   * <p>Layer: DTO Response
   *
   * <p>Module: 5
   *
   * <p>UC: Không có
   *
   * <p>BR: Không có
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * --- Inner class: Villa Occupancy Item ---
   *
   * @author Module 5 Team
   */
  public static class VillaOccupancyItem {
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: villaId mang giá trị villaId. Thứ tự này
    //   phải khớp lời gọi.
    private int villaId;
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: villaNumber mang giá trị villaNumber.
    //   Thứ tự này phải khớp lời gọi.
    private String villaNumber;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số đêm villa có khách trong kỳ. Giá trị của trường
    //   được đọc và gán qua các phương thức của đối tượng. UC25: Số đêm có khách của villa trong kỳ
    //   báo cáo.
    private int occupiedDays;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số đêm villa khả dụng trong kỳ. Giá trị của trường
    //   được đọc và gán qua các phương thức của đối tượng. UC25: Số đêm khả dụng của villa trong
    //   kỳ, dùng làm mẫu số công suất.
    private int totalDays;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tỷ lệ số đêm có khách trên số đêm khả dụng. Giá trị
    //   của trường được đọc và gán qua các phương thức của đối tượng.
    private double occupancyRate;

    // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng OccupancyReportResponse để các bước
    //   sau điền dữ liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng
    //   giá trị mặc định hoặc giá trị khởi tạo đã khai báo.
    /**
     * Khởi tạo OccupancyReportResponse với cấu hình hoặc các thành phần được truyền vào.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: VillaOccupancyItem()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public VillaOccupancyItem() {}

    // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng OccupancyReportResponse để các bước
    //   sau điền dữ liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng
    //   giá trị mặc định hoặc giá trị khởi tạo đã khai báo.
    /**
     * Khởi tạo OccupancyReportResponse với cấu hình hoặc các thành phần được truyền vào.
     *
     * @param villaId dữ liệu villaId dùng trong bước xử lý này
     * @param villaNumber dữ liệu villaNumber dùng trong bước xử lý này
     * @param occupiedDays số đêm villa có khách trong kỳ
     * @param totalDays số đêm villa khả dụng trong kỳ
     * @param occupancyRate tỷ lệ số đêm có khách trên số đêm khả dụng
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: VillaOccupancyItem(int villaId,String villaNumber,int occupiedDays,int totalDays,double occupancyRate)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public VillaOccupancyItem(
        int villaId, String villaNumber, int occupiedDays, int totalDays, double occupancyRate) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa mã villa (villaId) vào trường this.villaId của đối tượng hiện
      //   tại (mã villa). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ
      //   nhớ Java; cần DAO mới ghi database.
      this.villaId = villaId;
      // [M5 3 - GIẢI THÍCH CODE] Đưa số villa hiển thị (villaNumber) vào trường this.villaNumber
      //   của đối tượng hiện tại (số villa hiển thị). this phân biệt field với tham số trùng tên.
      //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
      this.villaNumber = villaNumber;
      // [M5 3 - GIẢI THÍCH CODE] Đưa số đêm villa có khách trong kỳ (occupiedDays) vào trường
      //   this.occupiedDays của đối tượng hiện tại (số đêm villa có khách trong kỳ). this phân biệt
      //   field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      //   database.
      this.occupiedDays = occupiedDays;
      // [M5 3 - GIẢI THÍCH CODE] Đưa số đêm villa khả dụng trong kỳ (totalDays) vào trường
      //   this.totalDays của đối tượng hiện tại (số đêm villa khả dụng trong kỳ). this phân biệt
      //   field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      //   database.
      this.totalDays = totalDays;
      // [M5 3 - GIẢI THÍCH CODE] Đưa tỷ lệ số đêm có khách trên số đêm khả dụng (occupancyRate) vào
      //   trường this.occupancyRate của đối tượng hiện tại (tỷ lệ số đêm có khách trên số đêm khả
      //   dụng). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
      //   Java; cần DAO mới ghi database.
      this.occupancyRate = occupancyRate;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getVillaId trả mã villa đang có trong đối tượng. Nó không tự
    //   SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường villaId của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường villaId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
     *
     * @return villaId của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getVillaId()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : villaId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getVillaId() {
      // [M5 3 - GIẢI THÍCH CODE] Trả mã villa đang giữ trong villaId cho bên gọi. Khi đây là getter
      //   Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để dựng
      //   phản hồi.
      return villaId;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getVillaId. Kết quả hoặc ngoại lệ của lần gọi đã
    //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setVillaId nhận tham số villaId rồi gán vào trường
    //   this.villaId (mã villa). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải
    //   truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường villaId của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường villaId của đối tượng. Khi lưu dữ liệu, Service
     * chuyển đối tượng tới DAO tương ứng.
     *
     * @param villaId dữ liệu villaId dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setVillaId(int villaId)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : villaId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setVillaId(int villaId) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa mã villa (villaId) vào trường this.villaId của đối tượng hiện
      //   tại (mã villa). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ
      //   nhớ Java; cần DAO mới ghi database.
      this.villaId = villaId;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setVillaId. Kết quả hoặc ngoại lệ của lần gọi đã
    //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getVillaNumber trả số villa hiển thị đang có trong đối tượng.
    //   Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường villaNumber của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường villaNumber để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return villaNumber của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getVillaNumber()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : villaNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ JSP    : web/views/checkout/dashboard.jsp
    // TỪ KHÓA   : villaNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getVillaNumber() {
      // [M5 3 - GIẢI THÍCH CODE] Trả số villa hiển thị đang giữ trong villaNumber cho bên gọi. Khi
      //   đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
      //   trả về để dựng phản hồi.
      return villaNumber;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getVillaNumber. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setVillaNumber nhận tham số villaNumber rồi gán vào trường
    //   this.villaNumber (số villa hiển thị). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
    //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường villaNumber của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường villaNumber của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param villaNumber dữ liệu villaNumber dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setVillaNumber(String villaNumber)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : villaNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ JSP    : web/views/checkout/dashboard.jsp
    // TỪ KHÓA   : villaNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setVillaNumber(String villaNumber) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa số villa hiển thị (villaNumber) vào trường this.villaNumber
      //   của đối tượng hiện tại (số villa hiển thị). this phân biệt field với tham số trùng tên.
      //   Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
      this.villaNumber = villaNumber;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setVillaNumber. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getOccupiedDays trả số đêm villa có khách trong kỳ đang có
    //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
    //   liệu trước đó.
    /**
     * Trả về số đêm villa có khách trong kỳ.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường occupiedDays để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return số đêm villa có khách trong kỳ
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getOccupiedDays()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : occupiedDays (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getOccupiedDays() {
      // [M5 3 - GIẢI THÍCH CODE] Trả số đêm villa có khách trong kỳ đang giữ trong occupiedDays cho
      //   bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
      //   dùng dữ liệu trả về để dựng phản hồi.
      return occupiedDays;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getOccupiedDays. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setOccupiedDays nhận tham số occupiedDays rồi gán vào trường
    //   this.occupiedDays (số đêm villa có khách trong kỳ). Đây là đổi đối tượng trong bộ nhớ; khi
    //   cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán số đêm villa có khách trong kỳ.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường occupiedDays của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param occupiedDays số đêm villa có khách trong kỳ
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setOccupiedDays(int occupiedDays)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : occupiedDays (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setOccupiedDays(int occupiedDays) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa số đêm villa có khách trong kỳ (occupiedDays) vào trường
      //   this.occupiedDays của đối tượng hiện tại (số đêm villa có khách trong kỳ). this phân biệt
      //   field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      //   database.
      this.occupiedDays = occupiedDays;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setOccupiedDays. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getTotalDays trả số đêm villa khả dụng trong kỳ đang có trong
    //   đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
    //   trước đó.
    /**
     * Trả về số đêm villa khả dụng trong kỳ.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường totalDays để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
     *
     * @return số đêm villa khả dụng trong kỳ
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getTotalDays()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : totalDays (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getTotalDays() {
      // [M5 3 - GIẢI THÍCH CODE] Trả số đêm villa khả dụng trong kỳ đang giữ trong totalDays cho
      //   bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
      //   dùng dữ liệu trả về để dựng phản hồi.
      return totalDays;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalDays. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setTotalDays nhận tham số totalDays rồi gán vào trường
    //   this.totalDays (số đêm villa khả dụng trong kỳ). Đây là đổi đối tượng trong bộ nhớ; khi cần
    //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán số đêm villa khả dụng trong kỳ.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường totalDays của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param totalDays số đêm villa khả dụng trong kỳ
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setTotalDays(int totalDays)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : totalDays (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setTotalDays(int totalDays) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa số đêm villa khả dụng trong kỳ (totalDays) vào trường
      //   this.totalDays của đối tượng hiện tại (số đêm villa khả dụng trong kỳ). this phân biệt
      //   field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      //   database.
      this.totalDays = totalDays;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalDays. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getOccupancyRate trả tỷ lệ số đêm có khách trên số đêm khả
    //   dụng đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
    //   DAO/Service đã gán dữ liệu trước đó.
    /**
     * Trả về tỷ lệ số đêm có khách trên số đêm khả dụng.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường occupancyRate để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return tỷ lệ số đêm có khách trên số đêm khả dụng
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getOccupancyRate()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : occupancyRate (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public double getOccupancyRate() {
      // [M5 3 - GIẢI THÍCH CODE] Trả tỷ lệ số đêm có khách trên số đêm khả dụng đang giữ trong
      //   occupancyRate cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
      //   Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
      return occupancyRate;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getOccupancyRate. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setOccupancyRate nhận tham số occupancyRate rồi gán vào
    //   trường this.occupancyRate (tỷ lệ số đêm có khách trên số đêm khả dụng). Đây là đổi đối
    //   tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán tỷ lệ số đêm có khách trên số đêm khả dụng.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường occupancyRate của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param occupancyRate tỷ lệ số đêm có khách trên số đêm khả dụng
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setOccupancyRate(double occupancyRate)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : occupancyRate (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setOccupancyRate(double occupancyRate) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa tỷ lệ số đêm có khách trên số đêm khả dụng (occupancyRate) vào
      //   trường this.occupancyRate của đối tượng hiện tại (tỷ lệ số đêm có khách trên số đêm khả
      //   dụng). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
      //   Java; cần DAO mới ghi database.
      this.occupancyRate = occupancyRate;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setOccupancyRate. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }
  // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
  //   bên ngoài khối vừa kết thúc.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo lớp TherapistUtilizationItem. extends hoặc implements, nếu
  //   có, xác định lớp cha và hợp đồng của thành phần.
  /**
   * OccupancyReportResponse mang dữ liệu giữa các bước xử lý và hiển thị.
   *
   * <p>Layer: DTO Response
   *
   * <p>Module: 5
   *
   * <p>UC: Không có
   *
   * <p>BR: Không có
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * --- Inner class: Therapist Utilization Item ---
   *
   * @author Module 5 Team
   */
  public static class TherapistUtilizationItem {
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: therapistAccountId mang giá trị
    //   therapistAccountId. Thứ tự này phải khớp lời gọi.
    private int therapistAccountId;
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: therapistName mang giá trị
    //   therapistName. Thứ tự này phải khớp lời gọi.
    private String therapistName;
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: completedSessions mang giá trị
    //   completedSessions. Thứ tự này phải khớp lời gọi.
    private int completedSessions;
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: totalSlots mang giá trị totalSlots. Thứ
    //   tự này phải khớp lời gọi.
    private int totalSlots;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng số phút của các ca đã hoàn tất trong kỳ. Giá trị
    //   của trường được đọc và gán qua các phương thức của đối tượng. UC25: Số phút của các ca đã
    //   hoàn tất, dùng làm tử số utilization.
    private int completedMinutes;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng số phút khả dụng theo lịch trong kỳ. Giá trị của
    //   trường được đọc và gán qua các phương thức của đối tượng. UC25: Số phút theo lịch khả dụng,
    //   dùng làm mẫu số utilization.
    private int availableMinutes;

    // [M5 3 - GIẢI THÍCH CODE] Getter getCompletedMinutes trả tổng phút Spa đã hoàn tất đang có
    //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
    //   liệu trước đó.
    /**
     * Trả về tổng số phút của các ca đã hoàn tất trong kỳ.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường completedMinutes để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return tổng số phút của các ca đã hoàn tất trong kỳ
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getCompletedMinutes()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : completedMinutes (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getCompletedMinutes() {
      // [M5 3 - GIẢI THÍCH CODE] Trả tổng phút Spa đã hoàn tất đang giữ trong completedMinutes cho
      //   bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
      //   dùng dữ liệu trả về để dựng phản hồi.
      return completedMinutes;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getCompletedMinutes. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setCompletedMinutes nhận tham số completedMinutes rồi gán vào
    //   trường this.completedMinutes (tổng phút Spa đã hoàn tất). Đây là đổi đối tượng trong bộ
    //   nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán tổng số phút của các ca đã hoàn tất trong kỳ.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường completedMinutes của đối tượng. Khi lưu dữ
     * liệu, Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param value dữ liệu value dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setCompletedMinutes(int value)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCompletedMinutes(int value) {
      // [M5 3 - GIẢI THÍCH CODE] Cập nhật completedMinutes bằng giá trị hoặc biểu thức bên phải để
      //   dùng ở bước sau.
      completedMinutes = value;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setCompletedMinutes. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getAvailableMinutes trả tổng phút lịch làm việc khả dụng đang
    //   có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán
    //   dữ liệu trước đó.
    /**
     * Trả về tổng số phút khả dụng theo lịch trong kỳ.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường availableMinutes để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return tổng số phút khả dụng theo lịch trong kỳ
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getAvailableMinutes()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : availableMinutes (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getAvailableMinutes() {
      // [M5 3 - GIẢI THÍCH CODE] Trả tổng phút lịch làm việc khả dụng đang giữ trong
      //   availableMinutes cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
      //   Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
      return availableMinutes;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAvailableMinutes. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setAvailableMinutes nhận tham số availableMinutes rồi gán vào
    //   trường this.availableMinutes (tổng phút lịch làm việc khả dụng). Đây là đổi đối tượng trong
    //   bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán tổng số phút khả dụng theo lịch trong kỳ.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường availableMinutes của đối tượng. Khi lưu dữ
     * liệu, Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param value dữ liệu value dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setAvailableMinutes(int value)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setAvailableMinutes(int value) {
      // [M5 3 - GIẢI THÍCH CODE] Cập nhật availableMinutes bằng giá trị hoặc biểu thức bên phải để
      //   dùng ở bước sau.
      availableMinutes = value;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAvailableMinutes. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tỷ lệ phút ca hoàn tất trên phút khả dụng. Giá trị
    //   của trường được đọc và gán qua các phương thức của đối tượng.
    private double utilizationRate;

    // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng OccupancyReportResponse để các bước
    //   sau điền dữ liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng
    //   giá trị mặc định hoặc giá trị khởi tạo đã khai báo.
    /**
     * Khởi tạo OccupancyReportResponse với cấu hình hoặc các thành phần được truyền vào.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: TherapistUtilizationItem()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public TherapistUtilizationItem() {}

    // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng OccupancyReportResponse để các bước
    //   sau điền dữ liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng
    //   giá trị mặc định hoặc giá trị khởi tạo đã khai báo.
    /**
     * Khởi tạo OccupancyReportResponse với cấu hình hoặc các thành phần được truyền vào.
     *
     * @param therapistAccountId dữ liệu therapistAccountId dùng trong bước xử lý này
     * @param therapistName dữ liệu therapistName dùng trong bước xử lý này
     * @param completedSessions dữ liệu completedSessions dùng trong bước xử lý này
     * @param totalSlots dữ liệu totalSlots dùng trong bước xử lý này
     * @param utilizationRate tỷ lệ phút ca hoàn tất trên phút khả dụng
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: TherapistUtilizationItem(int therapistAccountId,String therapistName,int completedSessions,int totalSlots,double utilizationRate)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public TherapistUtilizationItem(
        int therapistAccountId,
        String therapistName,
        int completedSessions,
        int totalSlots,
        double utilizationRate) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa mã tài khoản chuyên viên Spa (therapistAccountId) vào trường
      //   this.therapistAccountId của đối tượng hiện tại (mã tài khoản chuyên viên Spa). this phân
      //   biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      //   database.
      this.therapistAccountId = therapistAccountId;
      // [M5 3 - GIẢI THÍCH CODE] Đưa tên chuyên viên Spa (therapistName) vào trường
      //   this.therapistName của đối tượng hiện tại (tên chuyên viên Spa). this phân biệt field với
      //   tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
      this.therapistName = therapistName;
      // [M5 3 - GIẢI THÍCH CODE] Đưa số ca Spa đã hoàn tất (completedSessions) vào trường
      //   this.completedSessions của đối tượng hiện tại (số ca Spa đã hoàn tất). this phân biệt
      //   field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      //   database.
      this.completedSessions = completedSessions;
      // [M5 3 - GIẢI THÍCH CODE] Đưa totalSlots vào trường this.totalSlots của đối tượng hiện tại
      //   (giá trị totalSlots). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
      //   đổi bộ nhớ Java; cần DAO mới ghi database.
      this.totalSlots = totalSlots;
      // [M5 3 - GIẢI THÍCH CODE] Đưa tỷ lệ phút ca hoàn tất trên phút khả dụng (utilizationRate)
      //   vào trường this.utilizationRate của đối tượng hiện tại (tỷ lệ phút ca hoàn tất trên phút
      //   khả dụng). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
      //   Java; cần DAO mới ghi database.
      this.utilizationRate = utilizationRate;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm <init>. Kết quả hoặc ngoại lệ của lần gọi đã được
    //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getTherapistAccountId trả mã tài khoản chuyên viên Spa đang
    //   có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán
    //   dữ liệu trước đó.
    /**
     * Đọc trường therapistAccountId của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường therapistAccountId để DAO, Service hoặc phần dựng kết quả đọc theo
     * luồng đang xử lý.
     *
     * @return therapistAccountId của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getTherapistAccountId()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : therapistAccountId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getTherapistAccountId() {
      // [M5 3 - GIẢI THÍCH CODE] Trả mã tài khoản chuyên viên Spa đang giữ trong therapistAccountId
      //   cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet
      //   sẽ dùng dữ liệu trả về để dựng phản hồi.
      return therapistAccountId;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTherapistAccountId. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setTherapistAccountId nhận tham số therapistAccountId rồi gán
    //   vào trường this.therapistAccountId (mã tài khoản chuyên viên Spa). Đây là đổi đối tượng
    //   trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường therapistAccountId của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường therapistAccountId của đối tượng. Khi lưu dữ
     * liệu, Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param therapistAccountId dữ liệu therapistAccountId dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setTherapistAccountId(int therapistAccountId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setTherapistAccountId(int therapistAccountId) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTherapistAccountId(int therapistAccountId) là setter cho
      // therapistAccountId.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
      // TÌM HÀM : findMonthlyMetrics
      // CẦN CHỈ: câu gọi setTherapistAccountId và biến nhận/cấp giá trị therapistAccountId.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa mã tài khoản chuyên viên Spa (therapistAccountId) vào trường
      // this.therapistAccountId của đối tượng hiện tại (mã tài khoản chuyên viên Spa). this phân
      // biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      // database.
      //
      // --------------------------------------------------------------------------
      this.therapistAccountId = therapistAccountId;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTherapistAccountId. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getTherapistName trả tên chuyên viên Spa đang có trong đối
    //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
    //   đó.
    /**
     * Đọc trường therapistName của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường therapistName để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return therapistName của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getTherapistName()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : therapistName (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getTherapistName() {
      // [M5 3 - GIẢI THÍCH CODE] Trả tên chuyên viên Spa đang giữ trong therapistName cho bên gọi.
      //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
      //   liệu trả về để dựng phản hồi.
      return therapistName;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTherapistName. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setTherapistName nhận tham số therapistName rồi gán vào
    //   trường this.therapistName (tên chuyên viên Spa). Đây là đổi đối tượng trong bộ nhớ; khi cần
    //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường therapistName của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường therapistName của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param therapistName dữ liệu therapistName dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setTherapistName(String therapistName)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setTherapistName(String therapistName) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTherapistName(String therapistName) là setter cho
      // therapistName.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
      // TÌM HÀM : findMonthlyMetrics
      // CẦN CHỈ: câu gọi setTherapistName và biến nhận/cấp giá trị therapistName.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa tên chuyên viên Spa (therapistName) vào trường
      // this.therapistName của đối tượng hiện tại (tên chuyên viên Spa). this phân biệt field với
      // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
      //
      // --------------------------------------------------------------------------
      this.therapistName = therapistName;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTherapistName. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getCompletedSessions trả số ca Spa đã hoàn tất đang có trong
    //   đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
    //   trước đó.
    /**
     * Đọc trường completedSessions của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường completedSessions để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return completedSessions của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getCompletedSessions()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getCompletedSessions() {
      // [M5 3 - GIẢI THÍCH CODE] Trả số ca Spa đã hoàn tất đang giữ trong completedSessions cho bên
      //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng
      //   dữ liệu trả về để dựng phản hồi.
      return completedSessions;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getCompletedSessions. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setCompletedSessions nhận tham số completedSessions rồi gán
    //   vào trường this.completedSessions (số ca Spa đã hoàn tất). Đây là đổi đối tượng trong bộ
    //   nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường completedSessions của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường completedSessions của đối tượng. Khi lưu dữ
     * liệu, Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param completedSessions dữ liệu completedSessions dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setCompletedSessions(int completedSessions)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM   : findMonthlyMetrics(Connection conn,int year,int month)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCompletedSessions(int completedSessions) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setCompletedSessions(int completedSessions) là setter cho
      // completedSessions.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
      // TÌM HÀM : findMonthlyMetrics
      // CẦN CHỈ: câu gọi setCompletedSessions và biến nhận/cấp giá trị completedSessions.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa số ca Spa đã hoàn tất (completedSessions) vào trường
      // this.completedSessions của đối tượng hiện tại (số ca Spa đã hoàn tất). this phân biệt
      // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
      // database.
      //
      // --------------------------------------------------------------------------
      this.completedSessions = completedSessions;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setCompletedSessions. Kết quả hoặc ngoại lệ của
    //   lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getTotalSlots trả giá trị totalSlots đang có trong đối tượng.
    //   Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường totalSlots của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường totalSlots để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return totalSlots của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getTotalSlots()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getTotalSlots() {
      // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
      //   khớp thứ tự tham số trong chữ ký hàm.
      return totalSlots;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalSlots. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setTotalSlots nhận tham số totalSlots rồi gán vào trường
    //   this.totalSlots (giá trị totalSlots). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
    //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường totalSlots của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường totalSlots của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param totalSlots dữ liệu totalSlots dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setTotalSlots(int totalSlots)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setTotalSlots(int totalSlots) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa totalSlots vào trường this.totalSlots của đối tượng hiện tại
      //   (giá trị totalSlots). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
      //   đổi bộ nhớ Java; cần DAO mới ghi database.
      this.totalSlots = totalSlots;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalSlots. Kết quả hoặc ngoại lệ của lần gọi
    //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getUtilizationRate trả tỷ lệ phút ca hoàn tất trên phút khả
    //   dụng đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
    //   DAO/Service đã gán dữ liệu trước đó.
    /**
     * Trả về tỷ lệ phút ca hoàn tất trên phút khả dụng.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường utilizationRate để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return tỷ lệ phút ca hoàn tất trên phút khả dụng
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: getUtilizationRate()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : utilizationRate (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public double getUtilizationRate() {
      // [M5 3 - GIẢI THÍCH CODE] Trả tỷ lệ phút ca hoàn tất trên phút khả dụng đang giữ trong
      //   utilizationRate cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
      //   Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
      return utilizationRate;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getUtilizationRate. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Setter setUtilizationRate nhận tham số utilizationRate rồi gán vào
    //   trường this.utilizationRate (tỷ lệ phút ca hoàn tất trên phút khả dụng). Đây là đổi đối
    //   tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán tỷ lệ phút ca hoàn tất trên phút khả dụng.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường utilizationRate của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param utilizationRate tỷ lệ phút ca hoàn tất trên phút khả dụng
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // HÀM HIỆN TẠI: setUtilizationRate(double utilizationRate)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/report.jsp
    // TỪ KHÓA   : utilizationRate (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/ExportReportServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setUtilizationRate(double utilizationRate) {
      // [M5 3 - GIẢI THÍCH CODE] Đưa tỷ lệ phút ca hoàn tất trên phút khả dụng (utilizationRate)
      //   vào trường this.utilizationRate của đối tượng hiện tại (tỷ lệ phút ca hoàn tất trên phút
      //   khả dụng). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
      //   Java; cần DAO mới ghi database.
      this.utilizationRate = utilizationRate;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setUtilizationRate. Kết quả hoặc ngoại lệ của lần
    //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }
  // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
  //   bên ngoài khối vừa kết thúc.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
