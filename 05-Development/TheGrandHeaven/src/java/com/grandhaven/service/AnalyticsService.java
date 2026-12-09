/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/service/AnalyticsService.java
 * VAI TRÒ: Service interface: hợp đồng nghiệp vụ, Impl thực hiện.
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
 * FILE       : src/java/com/grandhaven/service/AnalyticsService.java
 * VAI TRÒ    : Service interface khai báo chức năng; xem lớp Impl để đọc xử lý thật.
 * BẮT ĐẦU    : Ctrl+F tìm getMonthlyOccupancyAndUtilizationReport.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.service để Java và NetBeans xác định
//   tên đầy đủ của lớp.
package com.grandhaven.service;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.OccupancyReportResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.OccupancyReportResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.RevenueDashboardResponse để các dòng
//   dưới dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.RevenueDashboardResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.sql.SQLException để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.sql.SQLException;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.LocalDate để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.time.LocalDate;

// [M5 3 - GIẢI THÍCH CODE] Interface AnalyticsService là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   getRevenueDashboardData, getMonthlyOccupancyAndUtilizationReport, exportReportToXlsx. Nó quy
//   định dữ liệu nhận vào và kết quả trả ra, chưa thực hiện nghiệp vụ hoặc SQL. Lớp
//   AnalyticsServiceImpl triển khai các hàm cùng tên; vì vậy cần mở Impl để giải thích kết quả được
//   tạo thế nào.
/**
 * AnalyticsService khai báo các thao tác nghiệp vụ mà Servlet sử dụng.
 *
 * <p>Layer: Service
 *
 * <p>Module: 5
 *
 * <p>UC: UC24, UC25
 *
 * <p>BR: BR-03
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Em dùng interface này cho báo cáo Module 5. getRevenueDashboardData nhận ngày đầu và ngày cuối;
 * getMonthlyOccupancyAndUtilizationReport nhận kỳ tháng; exportReportToXlsx trả nội dung tệp dạng
 * byte. AnalyticsServiceImpl thực hiện tính toán và gọi DAO trước khi trả dữ liệu cho Servlet.
 *
 * @author Module 5 Team
 */
public interface AnalyticsService {

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm getRevenueDashboardData dùng để Kiểm tra quyền và khoảng ngày rồi
  // lấy báo cáo doanh thu cho Dashboard. Đọc các tham số để xác định dữ liệu đầu vào; các dòng
  // bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : AnalyticsService.java / getRevenueDashboardData()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM    : getRevenueDashboardData
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC24 — Kiểm tra khoảng ngày và lấy dữ liệu Dashboard doanh thu.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC24/UC25 — Hợp đồng báo cáo từ controller tới AnalyticsServiceImpl. getRevenueDashboardData
   * nhận khoảng ngày. getMonthlyOccupancyAndUtilizationReport nhận tháng và năm. exportReportToXlsx
   * chuyển kết quả đã tính thành byte để tải xuống.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC24: Servlet truyền tài khoản Admin và hai mốc ngày. DTO trả tổng doanh thu, dữ liệu biểu đồ
   * và các dòng chi tiết.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Nhận khoảng ngày Admin chọn. Implementation tra theo thời điểm checkout thực tế và trả tổng
   * doanh thu cùng các dòng chi tiết.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi getRevenueDashboardData. Kiểm tra quyền và khoảng ngày rồi lấy báo cáo doanh thu cho
   * Dashboard.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : AnalyticsService.java / getRevenueDashboardData()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
   * TÌM HÀM    : getRevenueDashboardData
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param accountId mã tài khoản thực hiện thao tác
   * @param start ngày bắt đầu khoảng lọc
   * @param end ngày cuối khoảng lọc
   * @return UC24 — Kiểm tra khoảng ngày và lấy dữ liệu Dashboard doanh thu
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
  // là hợp đồng nhận int accountId,LocalDate start,LocalDate end và trả RevenueDashboardResponse.
  // Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới
  // thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM : getRevenueDashboardData
  // CHỌN ĐÚNG THAM SỐ: getRevenueDashboardData(int accountId,LocalDate start,LocalDate end)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  RevenueDashboardResponse getRevenueDashboardData(int accountId, LocalDate start, LocalDate end)
      throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm getMonthlyOccupancyAndUtilizationReport dùng để Lấy số đêm và số
  // phút trong kỳ rồi tính công suất villa và tỷ lệ sử dụng chuyên viên. Đọc các tham số để xác
  // định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống
  // database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : AnalyticsService.java / getMonthlyOccupancyAndUtilizationReport()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM    : getMonthlyOccupancyAndUtilizationReport
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC25 — Tổng hợp công suất villa và mức sử dụng chuyên viên theo tháng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: Tháng và năm chọn kỳ. Implementation lấy số đêm và số phút rồi tính tỷ lệ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Nhận tháng và năm. DTO trả về có công suất villa tính theo đêm và mức sử dụng chuyên viên tính
   * theo phút.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi getMonthlyOccupancyAndUtilizationReport. Lấy số đêm và số phút trong kỳ rồi tính công
   * suất villa và tỷ lệ sử dụng chuyên viên.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : AnalyticsService.java / getMonthlyOccupancyAndUtilizationReport()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
   * TÌM HÀM    : getMonthlyOccupancyAndUtilizationReport
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param year năm báo cáo được chọn
   * @param month tháng báo cáo được chọn
   * @param accountId mã tài khoản thực hiện thao tác
   * @return UC25 — Tổng hợp công suất villa và mức sử dụng chuyên viên theo tháng
   * @throws SQLException nếu thao tác cơ sở dữ liệu thất bại
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getMonthlyOccupancyAndUtilizationReport(int year,int month,int
  // accountId) là hợp đồng nhận int year,int month,int accountId và trả OccupancyReportResponse.
  // Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới
  // thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM : getMonthlyOccupancyAndUtilizationReport
  // CHỌN ĐÚNG THAM SỐ: getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  OccupancyReportResponse getMonthlyOccupancyAndUtilizationReport(

      int year, int month, int accountId) throws SQLException;

  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Hàm exportReportToXlsx dùng để Chuyển DTO báo cáo thành mảng byte
  // workbook để Servlet gửi tệp xuống trình duyệt. Đọc các tham số để xác định dữ liệu đầu vào;
  // các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : AnalyticsService.java / exportReportToXlsx()
  // MỞ FILE    : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM    : exportReportToXlsx
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  /**
   * UC25 — Chuyển dữ liệu báo cáo thành nội dung tệp Excel.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Export report to xlsx.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: Nhận số liệu báo cáo đã tính và trả mảng byte để Servlet ghi thành tệp tải về.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em gọi exportReportToXlsx. Chuyển DTO báo cáo thành mảng byte workbook để Servlet gửi tệp xuống
   * trình duyệt.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : AnalyticsService.java / exportReportToXlsx()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
   * TÌM HÀM    : exportReportToXlsx
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param report dữ liệu báo cáo đã tổng hợp
   * @return nội dung workbook để Servlet gửi xuống trình duyệt
   * @throws java.io.IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
  // --------------------------------------------------------------------------
  //
  // [M5 3 - GIẢI THÍCH CODE]
  //
  // ĐIỂM TRÌNH BÀY VIEW ↔ DB: exportReportToXlsx(OccupancyReportResponse report) là hợp đồng nhận
  // OccupancyReportResponse report và trả byte[]. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl
  // được khởi tạo ở nơi khai báo dependency mới thực hiện.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // MỞ FILE : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
  // TÌM HÀM : exportReportToXlsx
  // CHỌN ĐÚNG THAM SỐ: exportReportToXlsx(OccupancyReportResponse report)
  // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có một
  // HTTP request mới.
  //
  // --------------------------------------------------------------------------
  byte[] exportReportToXlsx(OccupancyReportResponse report) throws java.io.IOException;
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
