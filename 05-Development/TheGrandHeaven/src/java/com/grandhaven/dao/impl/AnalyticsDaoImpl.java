/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
 * VAI TRÒ: DAOImpl: JDBC/SQL trả ResultSet -> Model/DTO hoặc kết quả ghi về Service.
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
 * FILE       : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
 * VAI TRÒ    : DAOImpl thực hiện SQL, gán tham số và ánh xạ kết quả.
 * BẮT ĐẦU    : Ctrl+F tìm findRevenue; findMonthlyMetrics.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt AnalyticsDaoImpl vào com.grandhaven.dao.impl, để Java nhận diện đúng
//   tên đầy đủ và tầng chứa lớp.
package com.grandhaven.dao.impl;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dao.AnalyticsDao để dùng kiểu dữ liệu hoặc hợp
//   đồng AnalyticsDao trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dao.AnalyticsDao;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dto.response.OccupancyReportResponse để dùng kiểu
//   dữ liệu hoặc hợp đồng OccupancyReportResponse trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dto.response.OccupancyReportResponse;

// [M5 3 - GIẢI THÍCH CODE] Import
//   com.grandhaven.dto.response.OccupancyReportResponse.TherapistUtilizationItem để dùng kiểu dữ
//   liệu hoặc hợp đồng TherapistUtilizationItem trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dto.response.OccupancyReportResponse.TherapistUtilizationItem;

// [M5 3 - GIẢI THÍCH CODE] Import
//   com.grandhaven.dto.response.OccupancyReportResponse.VillaOccupancyItem để dùng kiểu dữ liệu
//   hoặc hợp đồng VillaOccupancyItem trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dto.response.OccupancyReportResponse.VillaOccupancyItem;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dto.response.RevenueDashboardResponse để dùng kiểu
//   dữ liệu hoặc hợp đồng RevenueDashboardResponse trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dto.response.RevenueDashboardResponse;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dto.response.RevenueEntryResponse để dùng kiểu dữ
//   liệu hoặc hợp đồng RevenueEntryResponse trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dto.response.RevenueEntryResponse;

// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;

// [M5 3 - GIẢI THÍCH CODE] Import java.sql.PreparedStatement để chuẩn bị SQL và gán dữ liệu vào dấu
//   hỏi.
import java.sql.PreparedStatement;

// [M5 3 - GIẢI THÍCH CODE] Import java.sql.ResultSet để đọc các dòng kết quả truy vấn.
import java.sql.ResultSet;

// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;

// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDate để mang ngày không kèm giờ.
import java.time.LocalDate;

// [M5 3 - GIẢI THÍCH CODE] Import java.time.YearMonth để duyệt các tháng trong khoảng thống kê.
import java.time.YearMonth;

// [M5 3 - GIẢI THÍCH CODE] Import java.util.ArrayList để tạo danh sách kết quả.
import java.util.ArrayList;

// [M5 3 - GIẢI THÍCH CODE] Import java.util.LinkedHashMap để giữ thứ tự chèn của tháng hoặc phương
//   thức khi thống kê.
import java.util.LinkedHashMap;

/**
 * AnalyticsDaoImpl thực hiện truy vấn và ghi dữ liệu theo hợp đồng DAO.
 *
 * <p>Layer: DAO
 *
 * <p>Module: 5
 *
 * <p>UC: UC24, UC25
 *
 * <p>BR: BR-03
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : AnalyticsDaoImpl.java
 * MỞ FILE    : src/java/com/grandhaven/dto/response/RevenueDashboardResponse.java
 * TÌM HÀM    : getTotalRevenue
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Chỉ trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp AnalyticsDaoImpl triển khai các thao tác DAO; Service gọi
//   qua interface tương ứng.
public class AnalyticsDaoImpl implements AnalyticsDao {

  /**
   * Thực hiện bước dates của AnalyticsDaoImpl.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC24: findRevenue lọc folio Paid theo check_out_actual. dates truyền cận trên bằng ngày cuối
   * cộng một ngày để bao gồm trọn ngày cuối.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: findMonthlyMetrics có truy vấn số đêm villa và truy vấn số phút Spa. Service dùng các
   * tổng này để tính tỷ lệ.
   *
   * @param ps dữ liệu ps dùng trong bước xử lý này
   * @param start ngày bắt đầu khoảng lọc
   * @param end ngày cuối khoảng lọc
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // [M5 3 - GIẢI THÍCH CODE] Hàm dates dùng để gán cận đầu kỳ và đầu ngày sau ngày kết thúc để lọc
  //   trọn ngày cuối. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết
  //   quả được tính, lấy từ DAO hay ghi xuống database.
  private void dates(PreparedStatement ps, LocalDate start, LocalDate end) throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: dates(PreparedStatement ps,LocalDate start,LocalDate end)
    // ĐẦU VÀO: PreparedStatement ps,LocalDate start,LocalDate end.
    // DATABASE: xem helper được gọi. Theo câu return và phép đọc/gán thực tế; kết quả quay về hàm
    // gọi. DAO không chuyển trang và không tạo HTML.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // [M5 3 - GIẢI THÍCH CODE] Gán ngày bắt đầu kỳ (start) vào tham số ? thứ 1 bằng ps.setObject.
    // Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
    //
    // --------------------------------------------------------------------------
    ps.setObject(1, start);
    // [M5 3 - GIẢI THÍCH CODE] Gán đầu ngày sau ngày kết thúc, làm cận trên loại trừ vào tham số ?
    //   thứ 2 bằng ps.setObject. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
    ps.setObject(2, end.plusDays(1));
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm dates. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * UC24 — Đọc doanh thu theo hóa đơn Paid và thời điểm checkout thực tế.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC24: Doanh thu dùng folio Paid và thời điểm check_out_actual của phòng đặt. Cận trên SQL là
   * đầu ngày kế tiếp để bao gồm toàn bộ ngày kết thúc do Admin chọn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em lấy dữ liệu doanh thu theo khoảng ngày Servlet truyền xuống. SQL dùng folio Paid và
   * check_out_actual của phòng. Cận trái bao gồm ngày đầu, cận phải dùng đầu ngày sau ngày cuối để
   * lấy đủ ngày kết thúc. ResultSet được đọc để tạo các tổng và dòng chi tiết trong
   * RevenueDashboardResponse. DTO đi qua Service về Dashboard, nên em dùng điều kiện SQL ở đây để
   * giải thích ngày nào được đưa vào báo cáo.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param start ngày bắt đầu khoảng lọc
   * @param end ngày cuối khoảng lọc
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findRevenue dùng để đọc folio Paid theo ngày checkout thực tế và
  // tổng hợp doanh thu cùng dữ liệu đánh giá. Đọc các tham số để xác định dữ liệu đầu vào; các
  // dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // HÀM HIỆN TẠI: findRevenue(Connection conn,LocalDate start,LocalDate end)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : dates(PreparedStatement ps,LocalDate start,LocalDate end)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findRevenue dùng để đọc folio Paid theo ngày checkout thực tế và
  //   tổng hợp doanh thu cùng dữ liệu đánh giá. Đầu vào: conn là kết nối JDBC do tầng gọi truyền
  //   vào; start là ngày bắt đầu kỳ; end là mốc kết thúc kỳ. Chữ ký khai báo kết quả kiểu
  //   RevenueDashboardResponse.
  public RevenueDashboardResponse findRevenue(Connection conn, LocalDate start, LocalDate end)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findRevenue(Connection conn,LocalDate start,LocalDate end)
    // ĐẦU VÀO: Connection conn,LocalDate start,LocalDate end.
    // DATABASE: folio, room_booking, payment, review. executeQuery trả ResultSet. rs.next() xác
    // định có dòng; getter JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng
    // return/null/list của nhánh bên dưới; kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    // KẾT QUẢ TRONG RAM: RevenueDashboardResponse, RevenueEntryResponse. Getter/setter nối cột SQL
    // với trường Java; chưa phải frontend.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
    // TÌM HÀM : dates
    // CHỌN ĐÚNG THAM SỐ: dates(PreparedStatement ps,LocalDate start,LocalDate end)
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM : getRevenueDashboardData
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : AnalyticsDaoImpl.java / findRevenue()
    // MỞ FILE    : src/java/com/grandhaven/dao/AnalyticsDao.java
    // TÌM HÀM    : findRevenue
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Tạo RevenueDashboardResponse mới và giữ trong biến r. Đối tượng ban
    // đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
    //
    // --------------------------------------------------------------------------
    RevenueDashboardResponse r = new RevenueDashboardResponse();
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    //   Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    //   mới thực thi trên database.
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT'; bắt đầu hoặc tiếp tục danh sách dữ liệu cần
        //   SELECT.
        "SELECT"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL
            //   'f.folio_id,rb.assigned_villa_number,rb.check_out_actual,COALESCE(f.total_package_cost,0)';
            //   COALESCE dùng giá trị dự phòng khi dữ liệu NULL. các cột/alias: folio_id là mã hồ
            //   sơ chi phí (folio); assigned_villa_number là số villa đã phân cho phòng đặt;
            //   check_out_actual là thời điểm trả phòng thực tế; total_package_cost là tổng chi phí
            //   gói nghỉ dưỡng.
            + " f.folio_id,rb.assigned_villa_number,rb.check_out_actual,COALESCE(f.total_package_cost,0)"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'AS rooms,COALESCE(f.total_extra_spa,0) AS
            //   spa,COALESCE(f.total_extra_fb,0) AS'; COALESCE dùng giá trị dự phòng khi dữ liệu
            //   NULL. các cột/alias: rooms là doanh thu phòng/gói; total_extra_spa là tổng phí Spa
            //   phát sinh; spa là doanh thu Spa; total_extra_fb là tổng phí ăn uống phát sinh.
            + " AS rooms,COALESCE(f.total_extra_spa,0) AS spa,COALESCE(f.total_extra_fb,0) AS"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'fb,COALESCE(f.total_minibar,0) AS
            //   minibar,COALESCE(f.total_laundry,0) AS laundry'; COALESCE dùng giá trị dự phòng khi
            //   dữ liệu NULL. các cột/alias: fb là doanh thu ăn uống; total_minibar là tổng phí
            //   minibar; total_laundry là tổng phí giặt ủi.
            + " fb,COALESCE(f.total_minibar,0) AS minibar,COALESCE(f.total_laundry,0) AS laundry"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'FROM folio f JOIN room_booking rb ON
            //   rb.room_booking_id=f.room_booking_id WHERE'; các cột/alias: room_booking_id là mã
            //   của từng phòng đặt.
            + " FROM folio f JOIN room_booking rb ON rb.room_booking_id=f.room_booking_id WHERE"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "f.folio_status=N'Paid' AND rb.check_out_actual>=?
            //   AND rb.check_out_actual<? ORDER"; chỉ lấy folio đã Paid. lọc theo checkout thực tế
            //   với cận đầu bao gồm, cận cuối loại trừ. các cột/alias: folio_status là trạng thái
            //   hồ sơ chi phí; check_out_actual là thời điểm trả phòng thực tế.
            + " f.folio_status=N'Paid' AND rb.check_out_actual>=? AND rb.check_out_actual<? ORDER"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'BY rb.check_out_actual,f.folio_id'; các cột/alias:
            //   check_out_actual là thời điểm trả phòng thực tế; folio_id là mã hồ sơ chi phí
            //   (folio).
            + " BY rb.check_out_actual,f.folio_id";
    // [M5 3 - GIẢI THÍCH CODE] Tạo ArrayList<RevenueEntryResponse> mới và giữ trong biến entries.
    //   Danh sách/map ban đầu rỗng, sẽ được điền từ các dòng SQL.
    var entries = new ArrayList<RevenueEntryResponse>();

    // [M5 3 - GIẢI THÍCH CODE] Tạo LinkedHashMap<String, BigDecimal> mới và giữ trong biến monthly.
    //   Danh sách/map ban đầu rỗng, sẽ được điền từ các dòng SQL.
    var monthly = new LinkedHashMap<String, BigDecimal>();
    // [M5 3 - GIẢI THÍCH CODE] Khởi tạo vòng lặp từ tháng chứa ngày đầu kỳ, để báo cáo có cả những
    //   tháng chưa phát sinh doanh thu.
    for (YearMonth ym = YearMonth.from(start);
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục vòng lặp khi tháng ym chưa vượt quá tháng chứa ngày
        //   cuối kỳ; bao gồm cả tháng cuối.
        !ym.isAfter(YearMonth.from(end));
        // [M5 3 - GIẢI THÍCH CODE] Thân vòng lặp đưa tháng ym hiện tại vào map monthly với số tiền
        //   0; sau mỗi lượt, phần cập nhật ym.plusMonths(1) chuyển sang tháng kế tiếp.
        ym = ym.plusMonths(1)) monthly.put(ym.toString(), BigDecimal.ZERO);
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi dates để gán hai dấu ? đầu bằng ngày bắt đầu và đầu ngày sau
      //   ngày cuối. Hàm dùng chung cận ngày cho các truy vấn doanh thu/đánh giá.
      dates(ps, start, end);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next() thành
        //   công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
        while (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng của doanh thu phòng và gói nghỉ dưỡng đọc từ r bằng
          //   getPackageRevenue() và cột "rooms" của dòng SQL hiện tại đọc bằng getBigDecimal vào
          //   doanh thu phòng và gói nghỉ dưỡng của đối tượng r qua setPackageRevenue. Giá trị này
          //   được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          r.setPackageRevenue(r.getPackageRevenue().add(rs.getBigDecimal("rooms")));
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng của doanh thu Spa đọc từ r bằng getSpaRevenue() và
          //   cột "spa" của dòng SQL hiện tại đọc bằng getBigDecimal vào doanh thu Spa của đối
          //   tượng r qua setSpaRevenue. Giá trị này được các bước sau đọc lại qua getter; setter
          //   chưa tự lưu SQL hay chuyển trang.
          r.setSpaRevenue(r.getSpaRevenue().add(rs.getBigDecimal("spa")));
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng của doanh thu ăn uống đọc từ r bằng getFbRevenue() và
          //   cột "fb" của dòng SQL hiện tại đọc bằng getBigDecimal vào doanh thu ăn uống của đối
          //   tượng r qua setFbRevenue. Giá trị này được các bước sau đọc lại qua getter; setter
          //   chưa tự lưu SQL hay chuyển trang.
          r.setFbRevenue(r.getFbRevenue().add(rs.getBigDecimal("fb")));
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng của doanh thu minibar đọc từ r bằng
          //   getMinibarRevenue() và cột "minibar" của dòng SQL hiện tại (tổng phí minibar) đọc
          //   bằng getBigDecimal vào doanh thu minibar của đối tượng r qua setMinibarRevenue. Giá
          //   trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
          //   trang.
          r.setMinibarRevenue(r.getMinibarRevenue().add(rs.getBigDecimal("minibar")));
          // [M5 3 - GIẢI THÍCH CODE] Gán tổng của doanh thu giặt ủi đọc từ r bằng
          //   getLaundryRevenue() và cột "laundry" của dòng SQL hiện tại (tổng phí giặt ủi) đọc
          //   bằng getBigDecimal vào doanh thu giặt ủi của đối tượng r qua setLaundryRevenue. Giá
          //   trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển
          //   trang.
          r.setLaundryRevenue(r.getLaundryRevenue().add(rs.getBigDecimal("laundry")));

          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến ym kiểu String để giữ giá trị ym. Dấu = bắt đầu
          //   nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến dấu chấm phẩy
          //   mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời gọi trả về.
          String ym =
              // [M5 3 - GIẢI THÍCH CODE] Lấy năm và tháng từ check_out_actual của dòng SQL, làm
              //   khóa nhóm doanh thu theo tháng.
              YearMonth.from(rs.getObject("check_out_actual", java.time.LocalDateTime.class))
                  // [M5 3 - GIẢI THÍCH CODE] Đổi YearMonth thành chuỗi năm-tháng để dùng cùng định
                  //   dạng khóa trong map monthly.
                  .toString();

          // [M5 3 - GIẢI THÍCH CODE] Khai báo biến amount kiểu BigDecimal để giữ số tiền. Dấu = bắt
          //   đầu nhận kết quả của biểu thức/lời gọi trải ở các dòng dưới; cần đọc đến dấu chấm
          //   phẩy mới đủ một câu lệnh. Biến này sẽ được dùng tiếp trong hàm sau khi lời gọi trả
          //   về.
          BigDecimal amount =
              // [M5 3 - GIẢI THÍCH CODE] Đọc số tiền từ cột ResultSet để làm giá trị đầu của biểu
              //   thức cộng; các dòng .add phía sau cộng các nhóm còn lại.
              rs.getBigDecimal("rooms")
                  // [M5 3 - GIẢI THÍCH CODE] Cộng thêm cột "spa" của dòng SQL hiện tại đọc bằng
                  //   getBigDecimal vào tổng tiền đang ghép bằng BigDecimal. add trả một giá trị
                  //   mới; kết quả tiếp tục được cộng hoặc gán ở lời gọi bao ngoài.
                  .add(rs.getBigDecimal("spa"))
                  // [M5 3 - GIẢI THÍCH CODE] Cộng thêm cột "fb" của dòng SQL hiện tại đọc bằng
                  //   getBigDecimal vào tổng tiền đang ghép bằng BigDecimal. add trả một giá trị
                  //   mới; kết quả tiếp tục được cộng hoặc gán ở lời gọi bao ngoài.
                  .add(rs.getBigDecimal("fb"))
                  // [M5 3 - GIẢI THÍCH CODE] Cộng thêm cột "minibar" của dòng SQL hiện tại (tổng
                  //   phí minibar) đọc bằng getBigDecimal vào tổng tiền đang ghép bằng BigDecimal.
                  //   add trả một giá trị mới; kết quả tiếp tục được cộng hoặc gán ở lời gọi bao
                  //   ngoài.
                  .add(rs.getBigDecimal("minibar"))
                  // [M5 3 - GIẢI THÍCH CODE] Cộng thêm cột "laundry" của dòng SQL hiện tại (tổng
                  //   phí giặt ủi) đọc bằng getBigDecimal vào tổng tiền đang ghép bằng BigDecimal.
                  //   add trả một giá trị mới; kết quả tiếp tục được cộng hoặc gán ở lời gọi bao
                  //   ngoài.
                  .add(rs.getBigDecimal("laundry"));
          // [M5 3 - GIẢI THÍCH CODE] Ghi vào map monthly: khóa là ym, giá trị là kết quả cộng
          //   monthly.getOrDefault(ym, BigDecimal.ZERO) với số tiền (amount) bằng BigDecimal.add.
          //   Cộng vào doanh thu tháng đã có, dùng 0 khi khóa chưa tồn tại.
          monthly.put(ym, monthly.getOrDefault(ym, BigDecimal.ZERO).add(amount));
          // [M5 3 - GIẢI THÍCH CODE] Tạo RevenueEntryResponse mới và giữ trong biến entry. Đối
          //   tượng ban đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
          RevenueEntryResponse entry = new RevenueEntryResponse();
          // [M5 3 - GIẢI THÍCH CODE] Gán cột "folio_id" của dòng SQL hiện tại (mã hồ sơ chi phí
          //   (folio)) đọc bằng getInt vào mã hồ sơ chi phí (folio) của đối tượng entry qua
          //   setFolioId. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
          //   hay chuyển trang.
          entry.setFolioId(rs.getInt("folio_id"));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột "assigned_villa_number" của dòng SQL hiện tại (số
          //   villa đã phân cho phòng đặt) đọc bằng getString vào số villa hiển thị của đối tượng
          //   entry qua setVillaNumber. Giá trị này được các bước sau đọc lại qua getter; setter
          //   chưa tự lưu SQL hay chuyển trang.
          entry.setVillaNumber(rs.getString("assigned_villa_number"));
          // [M5 3 - GIẢI THÍCH CODE] Gán số tiền (amount) vào số tiền của đối tượng entry qua
          //   setAmount. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
          //   hay chuyển trang.
          entry.setAmount(amount);
          // [M5 3 - GIẢI THÍCH CODE] Thêm entry vào danh sách entries. Mỗi lần lặp đóng góp một
          //   phần tử để trả về Service.
          entries.add(entry);
        // [M5 3 - GIẢI THÍCH CODE] Đóng một lượt xử lý dòng SQL; vòng lặp kiểm tra next() ở lượt
        //   tiếp theo.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gán tổng của tổng của tổng của tổng của doanh thu phòng và gói nghỉ
    //   dưỡng đọc từ r bằng getPackageRevenue() và doanh thu Spa đọc từ r bằng getSpaRevenue() và
    //   doanh thu ăn uống đọc từ r bằng getFbRevenue() và doanh thu minibar đọc từ r bằng
    //   getMinibarRevenue() và doanh thu giặt ủi đọc từ r bằng getLaundryRevenue() vào tổng doanh
    //   thu các nhóm của đối tượng r qua setTotalRevenue. Giá trị này được các bước sau đọc lại qua
    //   getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setTotalRevenue(
        // [M5 3 - GIẢI THÍCH CODE] Lấy doanh thu phòng/gói làm số đầu của tổng doanh thu; các dòng
        //   sau cộng Spa, F&B, minibar và giặt ủi.
        r.getPackageRevenue()
            // [M5 3 - GIẢI THÍCH CODE] Cộng thêm doanh thu Spa đọc từ r bằng getSpaRevenue() vào
            //   tổng tiền đang ghép bằng BigDecimal. add trả một giá trị mới; kết quả tiếp tục được
            //   cộng hoặc gán ở lời gọi bao ngoài.
            .add(r.getSpaRevenue())
            // [M5 3 - GIẢI THÍCH CODE] Cộng thêm doanh thu ăn uống đọc từ r bằng getFbRevenue() vào
            //   tổng tiền đang ghép bằng BigDecimal. add trả một giá trị mới; kết quả tiếp tục được
            //   cộng hoặc gán ở lời gọi bao ngoài.
            .add(r.getFbRevenue())
            // [M5 3 - GIẢI THÍCH CODE] Cộng thêm doanh thu minibar đọc từ r bằng
            //   getMinibarRevenue() vào tổng tiền đang ghép bằng BigDecimal. add trả một giá trị
            //   mới; kết quả tiếp tục được cộng hoặc gán ở lời gọi bao ngoài.
            .add(r.getMinibarRevenue())
            // [M5 3 - GIẢI THÍCH CODE] Cộng thêm doanh thu giặt ủi đọc từ r bằng
            //   getLaundryRevenue() vào tổng tiền đang ghép bằng BigDecimal. add trả một giá trị
            //   mới; kết quả tiếp tục được cộng hoặc gán ở lời gọi bao ngoài.
            .add(r.getLaundryRevenue()));
    // [M5 3 - GIẢI THÍCH CODE] Xóa các dòng tổng hợp tạm khỏi entries trước khi nạp lại chi tiết từ
    //   folio_line_item; các tổng doanh thu trong r vẫn được giữ.
    entries.clear();

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến details kiểu String để ghép câu SQL ở các dòng tiếp
    //   theo. Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và
    //   executeQuery/executeUpdate mới thực thi trên database.
    String details =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT
        //   f.folio_id,rb.assigned_villa_number,li.source_module,li.description,li.amount FROM';
        //   các cột/alias: folio_id là mã hồ sơ chi phí (folio); assigned_villa_number là số villa
        //   đã phân cho phòng đặt; source_module là module phát sinh khoản phí.
        "SELECT f.folio_id,rb.assigned_villa_number,li.source_module,li.description,li.amount FROM"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'folio_line_item li JOIN folio f ON
            //   f.folio_id=li.folio_id JOIN room_booking rb ON'; các cột/alias: folio_id là mã hồ
            //   sơ chi phí (folio).
            + " folio_line_item li JOIN folio f ON f.folio_id=li.folio_id JOIN room_booking rb ON"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "rb.room_booking_id=f.room_booking_id WHERE
            //   f.folio_status=N'Paid' AND"; chỉ lấy folio đã Paid. các cột/alias: room_booking_id
            //   là mã của từng phòng đặt; folio_status là trạng thái hồ sơ chi phí.
            + " rb.room_booking_id=f.room_booking_id WHERE f.folio_status=N'Paid' AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'rb.check_out_actual>=? AND rb.check_out_actual<?
            //   UNION ALL SELECT'; UNION ALL ghép thêm dòng dự phòng chi phí gói. lọc theo checkout
            //   thực tế với cận đầu bao gồm, cận cuối loại trừ. các cột/alias: check_out_actual là
            //   thời điểm trả phòng thực tế.
            + " rb.check_out_actual>=? AND rb.check_out_actual<? UNION ALL SELECT"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL
            //   "f.folio_id,rb.assigned_villa_number,N'M2',N'Package"; các cột/alias: folio_id là
            //   mã hồ sơ chi phí (folio); assigned_villa_number là số villa đã phân cho phòng đặt.
            + " f.folio_id,rb.assigned_villa_number,N'M2',N'Package"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "snapshot',COALESCE(f.total_package_cost,0) FROM
            //   folio f JOIN room_booking rb ON"; COALESCE dùng giá trị dự phòng khi dữ liệu NULL.
            //   các cột/alias: total_package_cost là tổng chi phí gói nghỉ dưỡng.
            + " snapshot',COALESCE(f.total_package_cost,0) FROM folio f JOIN room_booking rb ON"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "rb.room_booking_id=f.room_booking_id WHERE
            //   f.folio_status=N'Paid' AND"; chỉ lấy folio đã Paid. các cột/alias: room_booking_id
            //   là mã của từng phòng đặt; folio_status là trạng thái hồ sơ chi phí.
            + " rb.room_booking_id=f.room_booking_id WHERE f.folio_status=N'Paid' AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'rb.check_out_actual>=? AND rb.check_out_actual<?
            //   AND NOT EXISTS(SELECT 1 FROM'; NOT EXISTS chỉ cho qua khi truy vấn con không tìm
            //   thấy dòng. lọc theo checkout thực tế với cận đầu bao gồm, cận cuối loại trừ. các
            //   cột/alias: check_out_actual là thời điểm trả phòng thực tế.
            + " rb.check_out_actual>=? AND rb.check_out_actual<? AND NOT EXISTS(SELECT 1 FROM"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "folio_line_item li WHERE li.folio_id=f.folio_id
            //   AND li.source_module=N'M2')"; các cột/alias: folio_id là mã hồ sơ chi phí (folio);
            //   source_module là module phát sinh khoản phí.
            + " folio_line_item li WHERE li.folio_id=f.folio_id AND li.source_module=N'M2')";
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ details trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(details)) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi dates để gán hai dấu ? đầu bằng ngày bắt đầu và đầu ngày sau
      //   ngày cuối. Hàm dùng chung cận ngày cho các truy vấn doanh thu/đánh giá.
      dates(ps, start, end);
      // [M5 3 - GIẢI THÍCH CODE] Gán ngày bắt đầu kỳ (start) vào tham số ? thứ 3 bằng ps.setObject.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(3, start);
      // [M5 3 - GIẢI THÍCH CODE] Gán đầu ngày sau ngày kết thúc, làm cận trên loại trừ vào tham số
      //   ? thứ 4 bằng ps.setObject. Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(4, end.plusDays(1));
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next() thành
        //   công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
        while (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Tạo RevenueEntryResponse mới và giữ trong biến entry. Đối
          //   tượng ban đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
          RevenueEntryResponse entry = new RevenueEntryResponse();
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 1 của dòng SQL hiện tại đọc bằng getInt vào mã hồ sơ
          //   chi phí (folio) của đối tượng entry qua setFolioId. Giá trị này được các bước sau đọc
          //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          entry.setFolioId(rs.getInt(1));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 2 của dòng SQL hiện tại đọc bằng getString vào số
          //   villa hiển thị của đối tượng entry qua setVillaNumber. Giá trị này được các bước sau
          //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          entry.setVillaNumber(rs.getString(2));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 3 của dòng SQL hiện tại đọc bằng getString vào module
          //   phát sinh khoản phí của đối tượng entry qua setSourceModule. Giá trị này được các
          //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          entry.setSourceModule(rs.getString(3));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 4 của dòng SQL hiện tại đọc bằng getString vào nội
          //   dung mô tả khoản phí của đối tượng entry qua setDescription. Giá trị này được các
          //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          entry.setDescription(rs.getString(4));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 5 của dòng SQL hiện tại đọc bằng getBigDecimal vào số
          //   tiền của đối tượng entry qua setAmount. Giá trị này được các bước sau đọc lại qua
          //   getter; setter chưa tự lưu SQL hay chuyển trang.
          entry.setAmount(rs.getBigDecimal(5));
          // [M5 3 - GIẢI THÍCH CODE] Thêm entry vào danh sách entries. Mỗi lần lặp đóng góp một
          //   phần tử để trả về Service.
          entries.add(entry);
        // [M5 3 - GIẢI THÍCH CODE] Đóng một lượt xử lý dòng SQL; vòng lặp kiểm tra next() ở lượt
        //   tiếp theo.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gán danh sách các dòng chi tiết doanh thu (entries) vào danh sách
    //   các dòng chi tiết doanh thu của đối tượng r qua setEntries. Giá trị này được các bước sau
    //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setEntries(entries);
    // [M5 3 - GIẢI THÍCH CODE] Gán map lưu tổng doanh thu theo năm-tháng (monthly) vào doanh thu
    //   nhóm theo tháng của đối tượng r qua setMonthlyRevenue. Giá trị này được các bước sau đọc
    //   lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setMonthlyRevenue(monthly);

    // [M5 3 - GIẢI THÍCH CODE] Tạo LinkedHashMap<String, BigDecimal> mới và giữ trong biến methods.
    //   Danh sách/map ban đầu rỗng, sẽ được điền từ các dòng SQL.
    var methods = new LinkedHashMap<String, BigDecimal>();
    // [M5 3 - GIẢI THÍCH CODE] Bắt đầu try-with-resources cho PreparedStatement; phần khởi tạo nằm
    //   ở dòng tiếp theo và statement tự đóng khi rời khối.
    try (PreparedStatement ps =
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ câu SQL ở các dòng kế tiếp trên
        //   kết nối hiện tại. Dữ liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú
        //   pháp SQL.
        conn.prepareStatement(
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "SELECT p.payment_method,SUM(CASE WHEN
            //   p.payment_type=N'Refund' THEN -p.amount ELSE"; SUM cộng các giá trị hoặc các cờ 0/1
            //   trong nhóm. Refund được đưa vào tổng tiền với dấu âm. các cột/alias: payment_method
            //   là phương thức thanh toán; payment_type là loại giao dịch như đặt trước, quyết toán
            //   hoặc hoàn tiền.
            "SELECT p.payment_method,SUM(CASE WHEN p.payment_type=N'Refund' THEN -p.amount ELSE"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'p.amount END) AS amount FROM payment p JOIN
                //   folio f ON f.folio_id=p.folio_id'; các cột/alias: folio_id là mã hồ sơ chi phí
                //   (folio).
                + " p.amount END) AS amount FROM payment p JOIN folio f ON f.folio_id=p.folio_id"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'JOIN room_booking rb ON
                //   rb.room_booking_id=f.room_booking_id WHERE'; các cột/alias: room_booking_id là
                //   mã của từng phòng đặt.
                + " JOIN room_booking rb ON rb.room_booking_id=f.room_booking_id WHERE"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL "f.folio_status=N'Paid' AND
                //   p.payment_status=N'Completed' AND"; chỉ lấy folio đã Paid. đối chiếu trạng thái
                //   Completed của dữ liệu tương ứng. các cột/alias: folio_status là trạng thái hồ
                //   sơ chi phí; payment_status là trạng thái giao dịch.
                + " f.folio_status=N'Paid' AND p.payment_status=N'Completed' AND"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'rb.check_out_actual>=? AND
                //   rb.check_out_actual<? GROUP BY p.payment_method'; lọc theo checkout thực tế với
                //   cận đầu bao gồm, cận cuối loại trừ. các cột/alias: check_out_actual là thời
                //   điểm trả phòng thực tế; payment_method là phương thức thanh toán.
                + " rb.check_out_actual>=? AND rb.check_out_actual<? GROUP BY p.payment_method")) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi dates để gán hai dấu ? đầu bằng ngày bắt đầu và đầu ngày sau
      //   ngày cuối. Hàm dùng chung cận ngày cho các truy vấn doanh thu/đánh giá.
      dates(ps, start, end);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next() thành
        //   công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó. Dòng này đồng thời đưa khóa và
        //   số tiền vào map.
        while (rs.next()) methods.put(rs.getString(1), rs.getBigDecimal(2));
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gán map lưu tiền theo phương thức (methods) vào doanh thu nhóm theo
    //   phương thức thanh toán của đối tượng r qua setRevenueByMethod. Giá trị này được các bước
    //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setRevenueByMethod(methods);
    // [M5 3 - GIẢI THÍCH CODE] Bắt đầu try-with-resources cho PreparedStatement; phần khởi tạo nằm
    //   ở dòng tiếp theo và statement tự đóng khi rời khối.
    try (PreparedStatement ps =
        // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ câu SQL ở các dòng kế tiếp trên
        //   kết nối hiện tại. Dữ liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú
        //   pháp SQL.
        conn.prepareStatement(
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT COALESCE(AVG(CAST(star_rating AS
            //   DECIMAL(10,2))),0),COUNT(*) FROM review WHERE'; COUNT(*) đếm các dòng thỏa điều
            //   kiện. AVG tính điểm trung bình. COALESCE dùng giá trị dự phòng khi dữ liệu NULL.
            //   các cột/alias: star_rating là điểm sao khách chọn.
            "SELECT COALESCE(AVG(CAST(star_rating AS DECIMAL(10,2))),0),COUNT(*) FROM review WHERE"
                // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'submitted_at>=? AND submitted_at<?'; các
                //   cột/alias: submitted_at là thời điểm gửi đánh giá.
                + " submitted_at>=? AND submitted_at<?")) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi dates để gán hai dấu ? đầu bằng ngày bắt đầu và đầu ngày sau
      //   ngày cuối. Hàm dùng chung cận ngày cho các truy vấn doanh thu/đánh giá.
      dates(ps, start, end);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra rs.next().  Nếu sai, bỏ qua nhánh này và tiếp tục theo
        //   code bên dưới.
        if (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 1 của dòng SQL hiện tại đọc bằng getDouble vào điểm
          //   đánh giá trung bình của đối tượng r qua setAverageRating. Giá trị này được các bước
          //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          r.setAverageRating(rs.getDouble(1));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 2 của dòng SQL hiện tại đọc bằng getInt vào số lượng
          //   đánh giá trong kỳ của đối tượng r qua setTotalReviews. Giá trị này được các bước sau
          //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          r.setTotalReviews(rs.getInt(2));
        // [M5 3 - GIẢI THÍCH CODE] Đóng nhánh if; tiếp tục sau điều kiện.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Trả đối tượng kết quả đã điền dữ liệu cho hàm gọi. Không có câu SQL
    //   mới được thực thi bởi return này.
    return r;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findRevenue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  /**
   * UC25 — Đọc số đêm villa và số phút chuyên viên trong kỳ báo cáo.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: Trả số đêm villa và số phút của therapist trong kỳ. AnalyticsServiceImpl tính tỷ lệ từ
   * các số liệu này trước khi hiển thị hoặc xuất Excel.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * DAO nhận kỳ báo cáo rồi truy vấn dữ liệu đêm theo villa và phút theo chuyên viên. Khi chỉ SQL,
   * mở nhóm WITH days cho villa, rồi tìm DATEDIFF(minute cho Spa.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận year và month để xác định kỳ báo cáo. Nhóm truy vấn villa đọc các đêm có khách và đêm
   * khả dụng trong kỳ, có xét khoảng bảo trì. Nhóm chuyên viên đọc phút ca hoàn tất và phút lịch
   * khả dụng. DAO đặt số liệu vào OccupancyReportResponse; AnalyticsServiceImpl dùng percentage để
   * tính tỷ lệ. report.jsp và bước tạo workbook đọc kết quả của báo cáo này.
   *
   * @param conn kết nối dùng chung với transaction hiện tại
   * @param year năm báo cáo được chọn
   * @param month tháng báo cáo được chọn
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm findMonthlyMetrics dùng để đọc số đêm villa và số phút chuyên viên
  // trong tháng để Service tính tỷ lệ. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // HÀM HIỆN TẠI: findMonthlyMetrics(Connection conn,int year,int month)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
  // TÌM HÀM   : setYear(int year)
  // TÌM HÀM   : setMonth(int month)
  // TÌM HÀM   : setVillaOccupancyList(List<VillaOccupancyItem> villaOccupancyList)
  // TÌM HÀM   : setTotalVillas(int totalVillas)
  // TÌM HÀM   : setTherapistAccountId(int therapistAccountId)
  // TÌM HÀM   : setTherapistName(String therapistName)
  // TÌM HÀM   : setCompletedMinutes(int value)
  // TÌM HÀM   : setAvailableMinutes(int value)
  // TÌM HÀM   : setCompletedSessions(int completedSessions)
  // TÌM HÀM   : setTherapistUtilizationList(List<TherapistUtilizationItem> therapistUtilizationList)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM   : getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  // SQL/MODEL : Chỉ PreparedStatement, tham số ?, executeQuery/executeUpdate; nếu có mapper, mở
  // mapper rồi getter/setter được gọi. Kết quả trở về nơi gọi trên, DAO không tự chuyển trang.
  //
  // --------------------------------------------------------------------------
  @Override
  // [M5 3 - GIẢI THÍCH CODE] Hàm findMonthlyMetrics dùng để đọc số đêm villa và số phút chuyên viên
  //   trong tháng để Service tính tỷ lệ. Đầu vào: conn là kết nối JDBC do tầng gọi truyền vào; year
  //   là năm báo cáo; month là tháng báo cáo. Chữ ký khai báo kết quả kiểu OccupancyReportResponse.
  public OccupancyReportResponse findMonthlyMetrics(Connection conn, int year, int month)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findMonthlyMetrics(Connection conn,int year,int month)
    // ĐẦU VÀO: Connection conn,int year,int month.
    // DATABASE: days, villa, maintenance_report, room_booking, booking, account, spa_session,
    // therapist_schedule, account_role. executeQuery trả ResultSet. rs.next() xác định có dòng;
    // getter JDBC đọc cột rồi gán Model/DTO hoặc giá trị trả về. Đọc đúng return/null/list của
    // nhánh bên dưới; kết quả quay lại Service, không tự gửi sang JSP.
    // CẦN CHỈ: SQL, dấu ?, các lệnh setInt/setString/setBigDecimal, executeQuery/executeUpdate và
    // return. Truyền giá trị cho ? để lọc/cập nhật đúng bản ghi.
    // KẾT QUẢ TRONG RAM: OccupancyReportResponse, VillaOccupancyItem, TherapistUtilizationItem.
    // Getter/setter nối cột SQL với trường Java; chưa phải frontend.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM : getMonthlyOccupancyAndUtilizationReport
    // CẦN GIẢI THÍCH: dữ liệu DAO được gán vào biến/DTO nào, hoặc sau cập nhật hàm gọi làm bước gì.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : AnalyticsDaoImpl.java / findMonthlyMetrics()
    // MỞ FILE    : src/java/com/grandhaven/dao/AnalyticsDao.java
    // TÌM HÀM    : findMonthlyMetrics
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký thao tác dữ liệu; comment ở đây sẽ dẫn sang DAOImpl cùng tên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // [M5 3 - GIẢI THÍCH CODE] Tạo ngày đầu tháng báo cáo và mốc đầu tháng kế tiếp. Các truy vấn
    // dùng khoảng [start, end), nên không tính nhầm sang tháng sau.
    //
    // --------------------------------------------------------------------------
    LocalDate start = LocalDate.of(year, month, 1), end = start.plusMonths(1);
    // [M5 3 - GIẢI THÍCH CODE] Tạo OccupancyReportResponse mới và giữ trong biến r. Đối tượng ban
    //   đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
    OccupancyReportResponse r = new OccupancyReportResponse();
    // [M5 3 - GIẢI THÍCH CODE] Gán năm báo cáo (year) vào năm báo cáo của đối tượng r qua setYear.
    //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setYear(year);
    // [M5 3 - GIẢI THÍCH CODE] Gán tháng báo cáo (month) vào tháng báo cáo của đối tượng r qua
    //   setMonth. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
    //   chuyển trang.
    r.setMonth(month);
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến sql kiểu String để ghép câu SQL ở các dòng tiếp theo.
    //   Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và executeQuery/executeUpdate
    //   mới thực thi trên database.
    String sql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WITH days AS (SELECT CAST(? AS date) AS d UNION ALL
        //   SELECT DATEADD(day,1,d) FROM days'; UNION ALL ghép thêm dòng dự phòng chi phí gói.
        //   DATEADD dịch mốc ngày để dựng kỳ hoặc kiểm tra giao nhau.
        "WITH days AS (SELECT CAST(? AS date) AS d UNION ALL SELECT DATEADD(day,1,d) FROM days"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WHERE DATEADD(day,1,d)<CAST(? AS date)) SELECT
            //   v.villa_id,v.villa_number,SUM(CASE'; SUM cộng các giá trị hoặc các cờ 0/1 trong
            //   nhóm. DATEADD dịch mốc ngày để dựng kỳ hoặc kiểm tra giao nhau. các cột/alias:
            //   villa_id là mã villa; villa_number là số villa hiển thị.
            + " WHERE DATEADD(day,1,d)<CAST(? AS date)) SELECT v.villa_id,v.villa_number,SUM(CASE"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'WHEN o.ooo=0 AND stay.occupied=1 THEN 1 ELSE 0
            //   END) AS occupied,SUM(CASE WHEN'; SUM cộng các giá trị hoặc các cờ 0/1 trong nhóm.
            //   các cột/alias: occupied là số đêm có khách.
            + " WHEN o.ooo=0 AND stay.occupied=1 THEN 1 ELSE 0 END) AS occupied,SUM(CASE WHEN"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'o.ooo=0 THEN 1 ELSE 0 END) AS available FROM villa
            //   v CROSS JOIN days CROSS'; các cột/alias: available là số đêm villa khả dụng.
            + " o.ooo=0 THEN 1 ELSE 0 END) AS available FROM villa v CROSS JOIN days CROSS"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'APPLY(SELECT CASE WHEN EXISTS(SELECT 1 FROM
            //   maintenance_report m WHERE'; EXISTS kiểm tra có dữ liệu phù hợp.
            + " APPLY(SELECT CASE WHEN EXISTS(SELECT 1 FROM maintenance_report m WHERE"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "m.villa_id=v.villa_id AND m.impact_level=N'OOO'
            //   AND"; xác định villa ngừng khai thác do bảo trì để loại ngày không khả dụng. các
            //   cột/alias: villa_id là mã villa; impact_level là mức ảnh hưởng bảo trì.
            + " m.villa_id=v.villa_id AND m.impact_level=N'OOO' AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'm.reported_at<DATEADD(day,1,days.d) AND
            //   (m.resolved_at IS NULL OR'; DATEADD dịch mốc ngày để dựng kỳ hoặc kiểm tra giao
            //   nhau. các cột/alias: reported_at là thời điểm báo bảo trì; resolved_at là thời điểm
            //   xử lý xong bảo trì.
            + " m.reported_at<DATEADD(day,1,days.d) AND (m.resolved_at IS NULL OR"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'm.resolved_at>days.d)) THEN 1 ELSE 0 END AS ooo) o
            //   CROSS APPLY(SELECT CASE WHEN'; các cột/alias: resolved_at là thời điểm xử lý xong
            //   bảo trì.
            + " m.resolved_at>days.d)) THEN 1 ELSE 0 END AS ooo) o CROSS APPLY(SELECT CASE WHEN"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'EXISTS(SELECT 1 FROM room_booking rb JOIN booking
            //   b ON b.booking_id=rb.booking_id'; EXISTS kiểm tra có dữ liệu phù hợp. các
            //   cột/alias: booking_id là mã lượt đặt tổng.
            + " EXISTS(SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id=rb.booking_id"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "WHERE rb.villa_id=v.villa_id AND rb.status
            //   IN(N'Checked-In',N'Checked-Out') AND"; các cột/alias: villa_id là mã villa.
            + " WHERE rb.villa_id=v.villa_id AND rb.status IN(N'Checked-In',N'Checked-Out') AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL
            //   'CAST(COALESCE(rb.check_in_actual,CAST(b.check_in_date AS datetime2)) AS'; COALESCE
            //   dùng giá trị dự phòng khi dữ liệu NULL. các cột/alias: check_in_actual là thời điểm
            //   nhận phòng thực tế; check_in_date là ngày nhận phòng dự kiến.
            + " CAST(COALESCE(rb.check_in_actual,CAST(b.check_in_date AS datetime2)) AS"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'date)<=days.d AND
            //   CAST(COALESCE(rb.check_out_actual,CASE WHEN'; COALESCE dùng giá trị dự phòng khi dữ
            //   liệu NULL. các cột/alias: check_out_actual là thời điểm trả phòng thực tế.
            + " date)<=days.d AND CAST(COALESCE(rb.check_out_actual,CASE WHEN"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "rb.status=N'Checked-In' THEN SYSDATETIME() ELSE
            //   CAST(b.check_out_date AS datetime2)"; SYSDATETIME lấy thời gian hiện tại của SQL
            //   Server. các cột/alias: check_out_date là ngày trả phòng dự kiến.
            + " rb.status=N'Checked-In' THEN SYSDATETIME() ELSE CAST(b.check_out_date AS datetime2)"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'END) AS date)>days.d) THEN 1 ELSE 0 END AS
            //   occupied) stay GROUP BY'; các cột/alias: occupied là số đêm có khách.
            + " END) AS date)>days.d) THEN 1 ELSE 0 END AS occupied) stay GROUP BY"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'v.villa_id,v.villa_number ORDER BY v.villa_number
            //   OPTION(MAXRECURSION 31)'; giới hạn số bước đệ quy để dựng tối đa 31 ngày trong
            //   tháng. các cột/alias: villa_id là mã villa; villa_number là số villa hiển thị.
            + " v.villa_id,v.villa_number ORDER BY v.villa_number OPTION(MAXRECURSION 31)";
    // [M5 3 - GIẢI THÍCH CODE] Tạo ArrayList<VillaOccupancyItem> mới và giữ trong biến villas. Danh
    //   sách/map ban đầu rỗng, sẽ được điền từ các dòng SQL.
    var villas = new ArrayList<VillaOccupancyItem>();
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ sql trên kết nối hiện tại. Dữ liệu
    //   được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL. try-with-resources tự
    //   đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán ngày bắt đầu kỳ (start) vào tham số ? thứ 1 bằng ps.setObject.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(1, start);
      // [M5 3 - GIẢI THÍCH CODE] Gán mốc kết thúc kỳ (end) vào tham số ? thứ 2 bằng ps.setObject.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(2, end);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next() thành
        //   công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
        while (rs.next())
          // [M5 3 - GIẢI THÍCH CODE] Bắt đầu thêm một phần tử vào danh sách villas; constructor của
          //   phần tử nằm ở dòng kế tiếp.
          villas.add(
              // [M5 3 - GIẢI THÍCH CODE] Tạo dòng báo cáo villa: cột 1 là mã, cột 2 là số villa,
              //   cột 3 là đêm có khách, cột 4 là đêm khả dụng; tỷ lệ ban đầu 0 để Service tính
              //   sau.
              new VillaOccupancyItem(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4), 0));
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gán danh sách dòng công suất villa (villas) vào danh sách số đêm sử
    //   dụng và khả dụng của villa của đối tượng r qua setVillaOccupancyList. Giá trị này được các
    //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setVillaOccupancyList(villas);
    // [M5 3 - GIẢI THÍCH CODE] Gán villas.size() vào tổng số villa trong báo cáo của đối tượng r
    //   qua setTotalVillas. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu
    //   SQL hay chuyển trang.
    r.setTotalVillas(villas.size());
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến therapistSql kiểu String để ghép câu SQL ở các dòng
    //   tiếp theo. Chỉ tạo chuỗi tại đây; prepareStatement gán cấu trúc truy vấn và
    //   executeQuery/executeUpdate mới thực thi trên database.
    String therapistSql =
        // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SELECT'; bắt đầu hoặc tiếp tục danh sách dữ liệu cần
        //   SELECT.
        "SELECT"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL
            //   'a.account_id,a.full_name,COALESCE(s.minutes,0),COALESCE(t.minutes,0),COALESCE(s.sessions,0)';
            //   COALESCE dùng giá trị dự phòng khi dữ liệu NULL. các cột/alias: account_id là mã
            //   tài khoản; full_name là họ tên.
            + " a.account_id,a.full_name,COALESCE(s.minutes,0),COALESCE(t.minutes,0),COALESCE(s.sessions,0)"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'FROM account a OUTER APPLY(SELECT
            //   SUM(DATEDIFF(minute,start_time,end_time)) AS'; SUM cộng các giá trị hoặc các cờ 0/1
            //   trong nhóm. DATEDIFF tính số phút giữa giờ bắt đầu và giờ kết thúc. các cột/alias:
            //   start_time là giờ bắt đầu; end_time là giờ kết thúc.
            + " FROM account a OUTER APPLY(SELECT SUM(DATEDIFF(minute,start_time,end_time)) AS"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'minutes,COUNT(*) AS sessions FROM spa_session
            //   WHERE'; COUNT(*) đếm các dòng thỏa điều kiện.
            + " minutes,COUNT(*) AS sessions FROM spa_session WHERE"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "therapist_account_id=a.account_id AND
            //   session_status=N'Completed' AND"; đối chiếu trạng thái Completed của dữ liệu tương
            //   ứng. các cột/alias: therapist_account_id là mã tài khoản chuyên viên Spa;
            //   account_id là mã tài khoản; session_status là trạng thái ca Spa.
            + " therapist_account_id=a.account_id AND session_status=N'Completed' AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'session_date>=? AND session_date<?) s OUTER
            //   APPLY(SELECT'; các cột/alias: session_date là ngày thực hiện Spa.
            + " session_date>=? AND session_date<?) s OUTER APPLY(SELECT"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'SUM(DATEDIFF(minute,start_time,end_time)) AS
            //   minutes FROM therapist_schedule WHERE'; SUM cộng các giá trị hoặc các cờ 0/1 trong
            //   nhóm. DATEDIFF tính số phút giữa giờ bắt đầu và giờ kết thúc. các cột/alias:
            //   start_time là giờ bắt đầu; end_time là giờ kết thúc.
            + " SUM(DATEDIFF(minute,start_time,end_time)) AS minutes FROM therapist_schedule WHERE"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'therapist_account_id=a.account_id AND
            //   is_available=1 AND work_date>=? AND'; các cột/alias: therapist_account_id là mã tài
            //   khoản chuyên viên Spa; account_id là mã tài khoản; is_available là cờ lịch còn khả
            //   dụng; work_date là ngày làm việc.
            + " therapist_account_id=a.account_id AND is_available=1 AND work_date>=? AND"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL 'work_date<?) t WHERE EXISTS(SELECT 1 FROM
            //   account_role ar JOIN [role] role ON'; EXISTS kiểm tra có dữ liệu phù hợp. các
            //   cột/alias: work_date là ngày làm việc.
            + " work_date<?) t WHERE EXISTS(SELECT 1 FROM account_role ar JOIN [role] role ON"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "role.role_id=ar.role_id WHERE
            //   ar.account_id=a.account_id AND role.role_name=N'Spa"; các cột/alias: account_id là
            //   mã tài khoản; role_name là tên vai trò.
            + " role.role_id=ar.role_id WHERE ar.account_id=a.account_id AND role.role_name=N'Spa"
            // [M5 3 - GIẢI THÍCH CODE] Phần SQL "Therapist') ORDER BY a.full_name"; các cột/alias:
            //   full_name là họ tên.
            + " Therapist') ORDER BY a.full_name";
    // [M5 3 - GIẢI THÍCH CODE] Tạo ArrayList<TherapistUtilizationItem> mới và giữ trong biến
    //   therapists. Danh sách/map ban đầu rỗng, sẽ được điền từ các dòng SQL.
    var therapists = new ArrayList<TherapistUtilizationItem>();
    // [M5 3 - GIẢI THÍCH CODE] Chuẩn bị PreparedStatement từ therapistSql trên kết nối hiện tại. Dữ
    //   liệu được gán vào ? bằng các lệnh set, giúp tách dữ liệu khỏi cú pháp SQL.
    //   try-with-resources tự đóng statement khi rời khối.
    try (PreparedStatement ps = conn.prepareStatement(therapistSql)) {
      // [M5 3 - GIẢI THÍCH CODE] Gán ngày bắt đầu kỳ (start) vào tham số ? thứ 1 bằng ps.setObject.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(1, start);
      // [M5 3 - GIẢI THÍCH CODE] Gán mốc kết thúc kỳ (end) vào tham số ? thứ 2 bằng ps.setObject.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(2, end);
      // [M5 3 - GIẢI THÍCH CODE] Gán ngày bắt đầu kỳ (start) vào tham số ? thứ 3 bằng ps.setObject.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(3, start);
      // [M5 3 - GIẢI THÍCH CODE] Gán mốc kết thúc kỳ (end) vào tham số ? thứ 4 bằng ps.setObject.
      //   Thứ tự phải khớp các dấu ? trong câu SQL đang chuẩn bị.
      ps.setObject(4, end);
      // [M5 3 - GIẢI THÍCH CODE] Chạy SELECT và nhận ResultSet. Con trỏ ban đầu chưa ở dòng dữ
      //   liệu; next() mới di chuyển đến dòng đầu. Khối try tự đóng ResultSet.
      try (ResultSet rs = ps.executeQuery()) {
        // [M5 3 - GIẢI THÍCH CODE] Lặp qua từng dòng ResultSet còn tồn tại; mỗi lần next() thành
        //   công, phần thân đọc hoặc cộng dữ liệu của đúng dòng đó.
        while (rs.next()) {
          // [M5 3 - GIẢI THÍCH CODE] Tạo TherapistUtilizationItem mới và giữ trong biến t. Đối
          //   tượng ban đầu chưa chứa dữ liệu của dòng SQL; các setter tiếp theo sẽ điền giá trị.
          TherapistUtilizationItem t = new TherapistUtilizationItem();
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 1 của dòng SQL hiện tại đọc bằng getInt vào mã tài
          //   khoản chuyên viên Spa của đối tượng t qua setTherapistAccountId. Giá trị này được các
          //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          t.setTherapistAccountId(rs.getInt(1));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 2 của dòng SQL hiện tại đọc bằng getString vào tên
          //   chuyên viên Spa của đối tượng t qua setTherapistName. Giá trị này được các bước sau
          //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          t.setTherapistName(rs.getString(2));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 3 của dòng SQL hiện tại đọc bằng getInt vào tổng phút
          //   Spa đã hoàn tất của đối tượng t qua setCompletedMinutes. Giá trị này được các bước
          //   sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          t.setCompletedMinutes(rs.getInt(3));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 4 của dòng SQL hiện tại đọc bằng getInt vào tổng phút
          //   lịch làm việc khả dụng của đối tượng t qua setAvailableMinutes. Giá trị này được các
          //   bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          t.setAvailableMinutes(rs.getInt(4));
          // [M5 3 - GIẢI THÍCH CODE] Gán cột 5 của dòng SQL hiện tại đọc bằng getInt vào số ca Spa
          //   đã hoàn tất của đối tượng t qua setCompletedSessions. Giá trị này được các bước sau
          //   đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
          t.setCompletedSessions(rs.getInt(5));
          // [M5 3 - GIẢI THÍCH CODE] Thêm t vào danh sách therapists. Mỗi lần lặp đóng góp một phần
          //   tử để trả về Service.
          therapists.add(t);
        // [M5 3 - GIẢI THÍCH CODE] Đóng một lượt xử lý dòng SQL; vòng lặp kiểm tra next() ở lượt
        //   tiếp theo.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự
      //   động.
      }
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối try; tài nguyên JDBC khai báo trong try được đóng tự động.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gán danh sách dòng sử dụng chuyên viên (therapists) vào danh sách số
    //   phút sử dụng và khả dụng của chuyên viên của đối tượng r qua setTherapistUtilizationList.
    //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    r.setTherapistUtilizationList(therapists);
    // [M5 3 - GIẢI THÍCH CODE] Trả đối tượng kết quả đã điền dữ liệu cho hàm gọi. Không có câu SQL
    //   mới được thực thi bởi return này.
    return r;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm findMonthlyMetrics. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp AnalyticsDaoImpl.
}
