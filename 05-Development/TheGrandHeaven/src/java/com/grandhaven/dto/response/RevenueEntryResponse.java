/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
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
 * FILE       : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getSourceModule; setSourceModule; getDescription.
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

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp RevenueEntryResponse. extends hoặc implements, nếu có, xác
//   định lớp cha và hợp đồng của thành phần.
/**
 * RevenueEntryResponse mang dữ liệu giữa các bước xử lý và hiển thị.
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
 * ĐANG XEM   : RevenueEntryResponse.java
 * MỞ FILE    : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
 * TÌM HÀM    : doGet
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang demo
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
public class RevenueEntryResponse {
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch
  // thanh toán. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : RevenueEntryResponse.java
  // GIỮ FILE   : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // TÌM HÀM    : getSourceModule
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  private int folioId;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: villaNumber mang giá trị villaNumber. Thứ
  //   tự này phải khớp lời gọi.
  private String villaNumber;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số tiền của thao tác hoặc giao dịch đang xử lý. Giá trị
  //   của trường được đọc và gán qua các phương thức của đối tượng.
  private BigDecimal amount;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: sourceModule mang giá trị sourceModule.
  //   Thứ tự này phải khớp lời gọi.
  private String sourceModule;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: description mang giá trị description. Thứ
  //   tự này phải khớp lời gọi.
  private String description;

  // [M5 3 - GIẢI THÍCH CODE] Getter getSourceModule trả module phát sinh khoản phí đang có trong
  //   đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
  //   trước đó.
  /**
   * Đọc trường sourceModule của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường sourceModule để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return sourceModule của đối tượng hiện tại
   */
  public String getSourceModule() {
    // [M5 3 - GIẢI THÍCH CODE] Trả module phát sinh khoản phí đang giữ trong sourceModule cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return sourceModule;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getSourceModule. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setSourceModule nhận tham số sourceModule rồi gán vào trường
  //   this.sourceModule (module phát sinh khoản phí). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường sourceModule của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường sourceModule của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: setSourceModule(String value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setSourceModule(String value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật sourceModule bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    sourceModule = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setSourceModule. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getDescription trả nội dung mô tả khoản phí đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường description của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường description để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return description của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: getDescription()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : description (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : description (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getDescription() {
    // [M5 3 - GIẢI THÍCH CODE] Trả nội dung mô tả khoản phí đang giữ trong description cho bên gọi.
    //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    //   trả về để dựng phản hồi.
    return description;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getDescription. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setDescription nhận tham số description rồi gán vào trường
  //   this.description (nội dung mô tả khoản phí). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường description của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường description của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: setDescription(String value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setDescription(String value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật description bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    description = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setDescription. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getFolioId trả mã hồ sơ chi phí (folio) đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Trả về mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường folioId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: getFolioId()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : folioId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : folioId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getFolioId() {
    // [M5 3 - GIẢI THÍCH CODE] Trả mã hồ sơ chi phí (folio) đang giữ trong folioId cho bên gọi. Khi
    //   đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    //   về để dựng phản hồi.
    return folioId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getFolioId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setFolioId nhận tham số folioId rồi gán vào trường this.folioId
  //   (mã hồ sơ chi phí (folio)). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải
  //   truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường folioId của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: setFolioId(int value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setFolioId(int value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật folioId bằng giá trị hoặc biểu thức bên phải để dùng ở bước
    //   sau.
    folioId = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setFolioId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getVillaNumber trả số villa hiển thị đang có trong đối tượng.
  //   Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Đọc trường villaNumber của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường villaNumber để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return villaNumber của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: getVillaNumber()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/booking/my-bookings.jsp
  // TỪ KHÓA   : villaNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : villaNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getVillaNumber() {
    // [M5 3 - GIẢI THÍCH CODE] Trả số villa hiển thị đang giữ trong villaNumber cho bên gọi. Khi
    //   đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    //   về để dựng phản hồi.
    return villaNumber;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getVillaNumber. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setVillaNumber nhận tham số villaNumber rồi gán vào trường
  //   this.villaNumber (số villa hiển thị). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  //   phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường villaNumber của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường villaNumber của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: setVillaNumber(String value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setVillaNumber(String value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật villaNumber bằng giá trị hoặc biểu thức bên phải để dùng ở
    //   bước sau.
    villaNumber = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setVillaNumber. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getAmount trả số tiền đang có trong đối tượng. Nó không tự
  //   SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về số tiền của thao tác hoặc giao dịch đang xử lý.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường amount để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return số tiền của thao tác hoặc giao dịch đang xử lý
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: getAmount()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/booking/my-bookings.jsp
  // TỪ KHÓA   : amount (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : amount (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/RevenueDashboardServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getAmount() {
    // [M5 3 - GIẢI THÍCH CODE] Trả số tiền đang giữ trong amount cho bên gọi. Khi đây là getter
    //   Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để dựng
    //   phản hồi.
    return amount;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAmount. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setAmount nhận tham số amount rồi gán vào trường this.amount
  //   (số tiền). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến
  //   DAO có INSERT/UPDATE.
  /**
   * Gán số tiền của thao tác hoặc giao dịch đang xử lý.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường amount của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/RevenueEntryResponse.java
  // HÀM HIỆN TẠI: setAmount(BigDecimal value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/dao/impl/AnalyticsDaoImpl.java
  // TÌM HÀM   : findRevenue(Connection conn,LocalDate start,LocalDate end)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setAmount(BigDecimal value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật amount bằng giá trị hoặc biểu thức bên phải để dùng ở bước
    //   sau.
    amount = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAmount. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
