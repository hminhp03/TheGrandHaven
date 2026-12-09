/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/AnalyticsDao.java
 * VAI TRÒ: DAO interface: hợp đồng; mở Impl cùng hàm để thấy SQL.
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
 * FILE       : src/java/com/grandhaven/dao/AnalyticsDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm findRevenue; findMonthlyMetrics.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt AnalyticsDao vào com.grandhaven.dao, để Java nhận diện đúng tên đầy
//   đủ và tầng chứa lớp.
package com.grandhaven.dao;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dto.response.OccupancyReportResponse để dùng kiểu
//   dữ liệu hoặc hợp đồng OccupancyReportResponse trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dto.response.OccupancyReportResponse;
// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.dto.response.RevenueDashboardResponse để dùng kiểu
//   dữ liệu hoặc hợp đồng RevenueDashboardResponse trong các khai báo và lời gọi phía dưới.
import com.grandhaven.dto.response.RevenueDashboardResponse;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;
// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDate để mang ngày không kèm giờ.
import java.time.LocalDate;

/**
 * Layer: DAO. Module: 5. UC: UC24, UC25. BR: BR-03.
 *
 * @author Module 5 Team
 */
// [M5 3 - GIẢI THÍCH CODE] Interface AnalyticsDao là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   findRevenue, findMonthlyMetrics. Nó quy định dữ liệu nhận vào và kết quả trả ra, chưa thực hiện
//   nghiệp vụ hoặc SQL. Lớp AnalyticsDaoImpl triển khai các hàm cùng tên; vì vậy cần mở Impl để
//   giải thích kết quả được tạo thế nào.
public interface AnalyticsDao {
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : AnalyticsDao.java / findRevenue()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM    : findRevenue
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Find revenue.
   *
   * @param conn conn
   * @param start start
   * @param end end
   * @return the requested value or operation result
   * @throws SQLException if validation, persistence or the requested operation fails
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm findRevenue dùng để đọc folio Paid theo ngày checkout thực tế và
  // tổng hợp doanh thu cùng dữ liệu đánh giá. Đọc các tham số để xác định dữ liệu đầu vào; các
  // dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findRevenue(Connection conn,LocalDate start,LocalDate end) là hợp
  // đồng nhận Connection conn,LocalDate start,LocalDate end và trả RevenueDashboardResponse.
  // Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới
  // thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM : findRevenue
  // CHỌN ĐÚNG THAM SỐ: findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  RevenueDashboardResponse findRevenue(Connection conn, LocalDate start, LocalDate end)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : AnalyticsDao.java / findMonthlyMetrics()
  // MỞ FILE    : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM    : findMonthlyMetrics
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * Find monthly metrics.
   *
   * @param conn conn
   * @param year year
   * @param month month
   * @return the requested value or operation result
   * @throws SQLException if validation, persistence or the requested operation fails
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE] Hàm findMonthlyMetrics dùng để đọc số đêm villa và số phút chuyên viên
  // trong tháng để Service tính tỷ lệ. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
  // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findMonthlyMetrics(Connection conn,int year,int month) là hợp đồng
  // nhận Connection conn,int year,int month và trả OccupancyReportResponse. Interface chưa chạy
  // nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM : findMonthlyMetrics
  // CHỌN ĐÚNG THAM SỐ: findMonthlyMetrics(Connection conn,int year,int month)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  OccupancyReportResponse findMonthlyMetrics(Connection conn, int year, int month)
      // [M5 3 - GIẢI THÍCH CODE] Khai báo SQLException có thể được chuyển lên Service khi JDBC thất
      //   bại; dòng này không tự phát sinh lỗi.
      throws SQLException;
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp AnalyticsDao.
}
