/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/util/ReportWorkbook.java
 * VAI TRÒ: Thành phần dùng chung; chỉ giải thích đúng hàm mà Module 5 gọi.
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
 * FILE       : src/java/com/grandhaven/util/ReportWorkbook.java
 * VAI TRÒ    : Công cụ hỗ trợ tính tiền, cổng thanh toán hoặc báo cáo của Module 5.
 * BẮT ĐẦU    : Ctrl+F tìm create; sheet; safe.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.util để Java và NetBeans xác định tên
//   đầy đủ của lớp.
package com.grandhaven.util;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.OccupancyReportResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.OccupancyReportResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.io.ByteArrayOutputStream để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import java.io.ByteArrayOutputStream;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.io.IOException để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.io.IOException;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.nio.charset.StandardCharsets để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import java.nio.charset.StandardCharsets;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.ArrayList để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.util.ArrayList;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.List để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.List;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.zip.ZipEntry để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.util.zip.ZipEntry;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.zip.ZipOutputStream để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import java.util.zip.ZipOutputStream;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp ReportWorkbook. extends hoặc implements, nếu có, xác định
//   lớp cha và hợp đồng của thành phần.
/**
 * ReportWorkbook hỗ trợ tính toán, xuất báo cáo hoặc tích hợp thanh toán của Module 5.
 *
 * <p>Layer: Utility
 *
 * <p>Module: 5
 *
 * <p>UC: UC25
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Minimal OOXML workbook writer without an external spreadsheet dependency. Layer: Utility Module:
 * 5 UC: UC25 BR: Không có
 *
 * @author Module 5 Team
 */
public final class ReportWorkbook {
  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo ReportWorkbook. Các tham số trong chữ ký
  //   là dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo ReportWorkbook với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/ReportWorkbook.java
  // HÀM HIỆN TẠI: ReportWorkbook()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private ReportWorkbook() {}

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm create với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * UC25 — Tạo workbook Excel từ dữ liệu báo cáo công suất.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: Tạo tệp XLSX trong bộ nhớ với ba sheet để servlet có thể gửi trực tiếp cho trình duyệt.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: Cùng dữ liệu báo cáo tháng được ghi vào Summary, Villa Occupancy và Therapist
   * Utilization. Servlet dùng mảng byte trả về làm nội dung tệp xlsx.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC25: Dựng ba sheet từ DTO báo cáo. Byte trả về được Servlet ghi vào HTTP response của nút Xuất
   * Excel.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : ReportWorkbook.java / create()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
   * TÌM HÀM    : exportReportToXlsx
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param report dữ liệu báo cáo đã tổng hợp
   * @return nội dung workbook để Servlet gửi xuống trình duyệt
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  public static byte[] create(OccupancyReportResponse report) throws IOException {
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ArrayList<> và giữ ở biến summary. Các lệnh ngay
    // sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : ReportWorkbook.java / create()
    // MỞ FILE    : src/java/com/grandhaven/dto/response/OccupancyReportResponse.java
    // TÌM HÀM    : getVillaOccupancyList
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    List<List<Object>> summary = new ArrayList<>();
    // [M5 3 - GIẢI THÍCH CODE] Gọi add() trên summary với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    summary.add(List.of("The Grand Haven", "Monthly operations report"));
    // [M5 3 - GIẢI THÍCH CODE] Gọi add() trên summary với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    summary.add(List.of("Period", String.format("%04d-%02d", report.getYear(), report.getMonth())));
    // [M5 3 - GIẢI THÍCH CODE] Gọi add() trên summary với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    summary.add(List.of("Total villas", report.getTotalVillas()));
    // [M5 3 - GIẢI THÍCH CODE] Gọi add() trên summary với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    summary.add(List.of("Occupancy (%)", report.getOverallOccupancyRate()));
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ArrayList<> và giữ ở biến villas. Các lệnh ngay sau
    //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    List<List<Object>> villas = new ArrayList<>();
    // [M5 3 - GIẢI THÍCH CODE] Gọi add() trên villas với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    villas.add(List.of("Villa ID", "Villa", "Occupied nights", "Available nights", "Occupancy (%)"));
    // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến vòng
    //   lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt dữ liệu theo điều kiện lặp. Thân
    //   vòng lặp xử lý từng phần tử hoặc dòng.
    for (var villa : report.getVillaOccupancyList()) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi add() trên villas với các đối số của dòng này; kết quả hoặc
      //   tác động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp
      //   dụng điều kiện lọc trên tập kết quả.
      villas.add(List.of(villa.getVillaId(), safe(villa.getVillaNumber()), villa.getOccupiedDays(),
          // [M5 3 - GIẢI THÍCH CODE] Gọi getTotalDays() trên villa với các đối số của dòng này; kết
          //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
          villa.getTotalDays(), villa.getOccupancyRate()));
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ArrayList<> và giữ ở biến therapists. Các lệnh ngay
    //   sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    List<List<Object>> therapists = new ArrayList<>();
    // [M5 3 - GIẢI THÍCH CODE] Gọi add() trên therapists với các đối số của dòng này; kết quả hoặc
    //   tác động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng
    //   điều kiện lọc trên tập kết quả.
    therapists.add(List.of("Account ID", "Therapist", "Completed minutes", "Available minutes",
        // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
        //   viết nhiều dòng; dấu cộng nối với phần trước.
        "Utilization (%)"));
    // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến vòng
    //   lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt dữ liệu theo điều kiện lặp. Thân
    //   vòng lặp xử lý từng phần tử hoặc dòng.
    for (var therapist : report.getTherapistUtilizationList()) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi add() trên therapists với các đối số của dòng này; kết quả
      //   hoặc tác động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc
      //   áp dụng điều kiện lọc trên tập kết quả.
      therapists.add(List.of(therapist.getTherapistAccountId(), safe(therapist.getTherapistName()),
          // [M5 3 - GIẢI THÍCH CODE] Gọi getCompletedMinutes() trên therapist với các đối số của
          //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          therapist.getCompletedMinutes(), therapist.getAvailableMinutes(),
          // [M5 3 - GIẢI THÍCH CODE] Gọi getUtilizationRate() trên therapist với các đối số của
          //   dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
          therapist.getUtilizationRate()));
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Mở try có tài nguyên; Connection, PreparedStatement hoặc ResultSet
    //   được khai báo trong ngoặc sẽ tự đóng khi ra khỏi khối. Em tạo đối tượng
    //   ByteArrayOutputStream và giữ ở biến output. Các lệnh ngay sau điền dữ liệu hoặc dùng đối
    //   tượng này trong bước xử lý hiện tại.
    try (ByteArrayOutputStream output = new ByteArrayOutputStream();
         // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ZipOutputStream và giữ ở biến zip. Các lệnh
         //   ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
         ZipOutputStream zip = new ZipOutputStream(output, StandardCharsets.UTF_8)) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm entry bằng các đối số đang truyền. Xem chữ ký cùng tên và
      //   phần truy vết hiện có để nối kết quả với bên gọi.
      entry(zip, "[Content_Types].xml", "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Override PartName=\"/xl/worksheets/sheet2.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Override PartName=\"/xl/worksheets/sheet3.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/></Types>");
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm entry bằng các đối số đang truyền. Xem chữ ký cùng tên và
      //   phần truy vết hiện có để nối kết quả với bên gọi.
      entry(zip, "_rels/.rels", "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "</Relationships>");
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm entry bằng các đối số đang truyền. Xem chữ ký cùng tên và
      //   phần truy vết hiện có để nối kết quả với bên gọi.
      entry(zip, "xl/workbook.xml", "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<sheet name=\"Summary\" sheetId=\"1\" r:id=\"rId1\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<sheet name=\"Villa Occupancy\" sheetId=\"2\" r:id=\"rId2\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<sheet name=\"Therapist Utilization\" sheetId=\"3\" r:id=\"rId3\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "</sheets></workbook>");
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm entry bằng các đối số đang truyền. Xem chữ ký cùng tên và
      //   phần truy vết hiện có để nối kết quả với bên gọi.
      entry(zip, "xl/_rels/workbook.xml.rels", "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet2.xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Relationship Id=\"rId3\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet3.xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<Relationship Id=\"rId4\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "</Relationships>");
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm entry bằng các đối số đang truyền. Xem chữ ký cùng tên và
      //   phần truy vết hiện có để nối kết quả với bên gọi.
      entry(zip, "xl/styles.xml", "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font></fonts>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<fill><patternFill patternType=\"gray125\"/></fill>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF2C4A3E\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<bgColor indexed=\"64\"/></patternFill></fill></fills>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<cellXfs count=\"3\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<xf numFmtId=\"2\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/></cellXfs>"
          // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
          //   viết nhiều dòng; dấu cộng nối với phần trước.
          + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>");
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm sheet bằng các đối số đang truyền. Xem chữ ký cùng tên và
      //   phần truy vết hiện có để nối kết quả với bên gọi.
      sheet(zip, 1, summary);
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm sheet bằng các đối số đang truyền. Xem chữ ký cùng tên và
      //   phần truy vết hiện có để nối kết quả với bên gọi.
      sheet(zip, 2, villas);
      // [M5 3 - GIẢI THÍCH CODE] Gọi hàm sheet bằng các đối số đang truyền. Xem chữ ký cùng tên và
      //   phần truy vết hiện có để nối kết quả với bên gọi.
      sheet(zip, 3, therapists);
      // [M5 3 - GIẢI THÍCH CODE] Gọi finish() trên zip với các đối số của dòng này; kết quả hoặc
      //   tác động được dùng theo câu lệnh bao quanh.
      zip.finish();
      // [M5 3 - GIẢI THÍCH CODE] Gọi toByteArray() trên output với các đối số của dòng này; kết quả
      //   hoặc tác động được dùng theo câu lệnh bao quanh. Trả output.toByteArray() về tầng gọi rồi
      //   kết thúc hàm ở nhánh này.
      return output.toByteArray();
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm create. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm sheet với phạm vi truy cập và kiểu trả về ghi trong dòng.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước sheet của ReportWorkbook.
   *
   * @param zip dữ liệu zip dùng trong bước xử lý này
   * @param id mã bản ghi được xử lý
   * @param rows dữ liệu rows dùng trong bước xử lý này
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/ReportWorkbook.java
  // HÀM HIỆN TẠI: sheet(ZipOutputStream zip,int id,List<List<Object>> rows)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : escape(String value)
  // TÌM HÀM   : safe(Object value)
  // TÌM HÀM   : entry(ZipOutputStream zip,String name,String xml)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private static void sheet(ZipOutputStream zip, int id, List<List<Object>> rows) throws IOException {
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng StringBuilder và giữ ở biến xml. Các lệnh ngay sau
    //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    StringBuilder xml = new StringBuilder("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
        // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
        //   viết nhiều dòng; dấu cộng nối với phần trước.
        + "<sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" "
        // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
        //   viết nhiều dòng; dấu cộng nối với phần trước.
        + "activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews><cols>"
        // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
        //   viết nhiều dòng; dấu cộng nối với phần trước.
        + "<col min=\"1\" max=\"1\" width=\"18\" customWidth=\"1\"/>"
        // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
        //   viết nhiều dòng; dấu cộng nối với phần trước.
        + "<col min=\"2\" max=\"2\" width=\"35\" customWidth=\"1\"/>"
        // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
        //   viết nhiều dòng; dấu cộng nối với phần trước.
        + "<col min=\"3\" max=\"5\" width=\"23\" customWidth=\"1\"/></cols><sheetData>");
    // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến vòng
    //   lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt dữ liệu theo điều kiện lặp. Thân
    //   vòng lặp xử lý từng phần tử hoặc dòng.
    for (int row = 0; row < rows.size(); row++) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi append() trên xml với các đối số của dòng này; kết quả hoặc
      //   tác động được dùng theo câu lệnh bao quanh.
      xml.append("<row r=\"").append(row + 1).append("\">");
      // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến
      //   vòng lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt dữ liệu theo điều kiện lặp.
      //   Thân vòng lặp xử lý từng phần tử hoặc dòng.
      for (int col = 0; col < rows.get(row).size(); col++) {
        // [M5 3 - GIẢI THÍCH CODE] Khai báo biến value kiểu Object rồi nhận giá trị từ biểu thức
        //   bên phải. Biến giữ giá trị value.
        Object value = rows.get(row).get(col);

        // [M5 3 - GIẢI THÍCH CODE] Khai báo biến ref kiểu String rồi nhận giá trị từ biểu thức bên
        //   phải. Biến giữ giá trị ref.
        String ref = "" + (char) ('A' + col) + (row + 1);
        // [M5 3 - GIẢI THÍCH CODE] Gọi append() trên xml với các đối số của dòng này; kết quả hoặc
        //   tác động được dùng theo câu lệnh bao quanh.
        xml.append("<c r=\"").append(ref).append("\" s=\"")
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng append() trên kết quả phần
            //   biểu thức phía trước.
            .append(row == 0 ? 1 : value instanceof Double ? 2 : 0).append('"');
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra value instanceof Number.  Nếu sai, chạy nhánh else: {
        //   xml.append(" t=\"inlineStr\"><is><t
        //   xml:space=\"preserve\">").append(escape(safe(value))).append("</t></is></c>"); }.
        if (value instanceof Number) {
          // [M5 3 - GIẢI THÍCH CODE] Gọi append() trên xml với các đối số của dòng này; kết quả
          //   hoặc tác động được dùng theo câu lệnh bao quanh.
          xml.append("><v>").append(value).append("</v></c>");
        // [M5 3 - GIẢI THÍCH CODE] Kết thúc nhánh trước và chạy nhánh else khi điều kiện if tương
        //   ứng không đúng. Chạy nhánh này nếu điều kiện ngay trước đó không thỏa.
        } else {
          // [M5 3 - GIẢI THÍCH CODE] Gọi append() trên xml với các đối số của dòng này; kết quả
          //   hoặc tác động được dùng theo câu lệnh bao quanh.
          xml.append(" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
              // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng append() trên kết quả phần
              //   biểu thức phía trước.
              .append(escape(safe(value))).append("</t></is></c>");
        // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
        //   vi bên ngoài khối vừa kết thúc.
        }
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Gọi append() trên xml với các đối số của dòng này; kết quả hoặc
      //   tác động được dùng theo câu lệnh bao quanh.
      xml.append("</row>");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gọi append() trên xml với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh.
    xml.append("</sheetData>");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã bản ghi vừa tạo (id) lớn hơn 1.  Nếu sai, bỏ qua nhánh
    //   này và tiếp tục theo code bên dưới.
    if (id > 1) {
      // [M5 3 - GIẢI THÍCH CODE] Gọi append() trên xml với các đối số của dòng này; kết quả hoặc
      //   tác động được dùng theo câu lệnh bao quanh.
      xml.append("<autoFilter ref=\"A1:E").append(rows.size()).append("\"/>");
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gọi append() trên xml với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh.
    xml.append("</worksheet>");
    // [M5 3 - GIẢI THÍCH CODE] Gọi toString() trên xml với các đối số của dòng này; kết quả hoặc
    //   tác động được dùng theo câu lệnh bao quanh.
    entry(zip, "xl/worksheets/sheet" + id + ".xml", xml.toString());
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm sheet. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm safe với phạm vi truy cập và kiểu trả về ghi trong dòng.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước safe của ReportWorkbook.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/ReportWorkbook.java
  // HÀM HIỆN TẠI: safe(Object value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : sheet(ZipOutputStream zip,int id,List<List<Object>> rows)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private static String safe(Object value) {
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến value kiểu return rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị value. Trả value == null ? "" : value.toString() về tầng gọi rồi kết
    //   thúc hàm ở nhánh này.
    return value == null ? "" : value.toString();
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm safe. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm escape với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước escape của ReportWorkbook.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/ReportWorkbook.java
  // HÀM HIỆN TẠI: escape(String value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : sheet(ZipOutputStream zip,int id,List<List<Object>> rows)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private static String escape(String value) {
    // [M5 3 - GIẢI THÍCH CODE] Gọi replaceAll() trên value với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh. Trả
    //   value.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "") về tầng gọi rồi kết thúc hàm ở
    //   nhánh này.
    return value.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "")
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng replace() trên kết quả phần biểu
        //   thức phía trước.
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng replace() trên kết quả phần biểu
        //   thức phía trước.
        .replace("\"", "&quot;").replace("'", "&apos;");
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm escape. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm entry với phạm vi truy cập và kiểu trả về ghi trong dòng.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước entry của ReportWorkbook.
   *
   * @param zip dữ liệu zip dùng trong bước xử lý này
   * @param name dữ liệu name dùng trong bước xử lý này
   * @param xml dữ liệu xml dùng trong bước xử lý này
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/ReportWorkbook.java
  // HÀM HIỆN TẠI: entry(ZipOutputStream zip,String name,String xml)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : create(OccupancyReportResponse report)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/ReportWorkbook.java
  // TÌM HÀM   : sheet(ZipOutputStream zip,int id,List<List<Object>> rows)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private static void entry(ZipOutputStream zip, String name, String xml) throws IOException {
    // [M5 3 - GIẢI THÍCH CODE] Gọi putNextEntry() trên zip với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh.
    zip.putNextEntry(new ZipEntry(name));
    // [M5 3 - GIẢI THÍCH CODE] Gọi write() trên zip với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    zip.write(("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" + xml)
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng getBytes() trên kết quả phần
        //   biểu thức phía trước.
        .getBytes(StandardCharsets.UTF_8));
    // [M5 3 - GIẢI THÍCH CODE] Gọi closeEntry() trên zip với các đối số của dòng này; kết quả hoặc
    //   tác động được dùng theo câu lệnh bao quanh.
    zip.closeEntry();
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm entry. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
