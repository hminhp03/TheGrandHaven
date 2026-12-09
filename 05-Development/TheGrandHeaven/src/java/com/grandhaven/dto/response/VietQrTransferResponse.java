/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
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
 * FILE       : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getReference; setReference; getBankCode.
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

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp VietQrTransferResponse. extends hoặc implements, nếu có,
//   xác định lớp cha và hợp đồng của thành phần.
/**
 * VietQrTransferResponse mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Response
 *
 * <p>Module: 2, 5
 *
 * <p>UC: UC07, UC22
 *
 * <p>BR: Data BR #14
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * DTO chỉ chứa dữ liệu cần thiết để hiển thị trang thanh toán VietQR qua tài khoản ngân hàng.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : VietQrTransferResponse.java
 * MỞ FILE    : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
 * TÌM HÀM    : doPost
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang demo
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
public class VietQrTransferResponse {
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã tham chiếu của lần giao dịch. Giá trị của trường
  // được đọc và gán qua các phương thức của đối tượng. UC22: Mã lần chuyển khoản. Form xác nhận
  // gửi mã này cùng mã giao dịch ngân hàng.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : VietQrTransferResponse.java
  // GIỮ FILE   : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // TÌM HÀM    : getReference
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  private String reference;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: bankCode mang giá trị bankCode. Thứ tự này
  //   phải khớp lời gọi.
  private String bankCode;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: accountNumber mang giá trị accountNumber.
  //   Thứ tự này phải khớp lời gọi.
  private String accountNumber;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: accountName mang giá trị accountName. Thứ
  //   tự này phải khớp lời gọi.
  private String accountName;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số tiền của thao tác hoặc giao dịch đang xử lý. Giá trị
  //   của trường được đọc và gán qua các phương thức của đối tượng. UC22: Số tiền cần chuyển do
  //   Service xác định sau khi kiểm tra hóa đơn.
  private BigDecimal amount;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ địa chỉ ảnh QR để trang thanh toán hiển thị. Giá trị
  //   của trường được đọc và gán qua các phương thức của đối tượng. UC22: URL ảnh mã QR để
  //   vietqr.jsp hiển thị cho khách quét.
  private String imageUrl;

  // [M5 3 - GIẢI THÍCH CODE] Getter getReference trả mã tham chiếu cần đối chiếu đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Trả về mã tham chiếu của lần giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường reference để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return mã tham chiếu của lần giao dịch
   */
  public String getReference() {
    // [M5 3 - GIẢI THÍCH CODE] Trả mã tham chiếu cần đối chiếu đang giữ trong reference cho bên
    //   gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    //   liệu trả về để dựng phản hồi.
    return reference;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getReference. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setReference nhận tham số reference rồi gán vào trường
  //   this.reference (mã tham chiếu cần đối chiếu). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã tham chiếu của lần giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường reference của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param reference mã tham chiếu của giao dịch
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: setReference(String reference)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setReference(String reference) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setReference(String reference) là setter cho reference.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/VietQrGateway.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi setReference và biến nhận/cấp giá trị reference.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã tham chiếu cần đối chiếu (reference) vào trường
    // this.reference của đối tượng hiện tại (mã tham chiếu cần đối chiếu). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.reference = reference;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setReference. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getBankCode trả mã kênh thanh toán VNPay đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường bankCode của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường bankCode để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return bankCode của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: getBankCode()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/vietqr.jsp
  // TỪ KHÓA   : bankCode (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getBankCode() {
    // [M5 3 - GIẢI THÍCH CODE] Trả mã kênh thanh toán VNPay đang giữ trong bankCode cho bên gọi.
    //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    //   trả về để dựng phản hồi.
    return bankCode;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getBankCode. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setBankCode nhận tham số bankCode rồi gán vào trường
  //   this.bankCode (mã kênh thanh toán VNPay). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường bankCode của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường bankCode của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param bankCode mã kênh ngân hàng của VNPay
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: setBankCode(String bankCode)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setBankCode(String bankCode) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setBankCode(String bankCode) là setter cho bankCode.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/VietQrGateway.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi setBankCode và biến nhận/cấp giá trị bankCode.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã kênh thanh toán VNPay (bankCode) vào trường this.bankCode của
    // đối tượng hiện tại (mã kênh thanh toán VNPay). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.bankCode = bankCode;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setBankCode. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getAccountNumber trả giá trị accountNumber đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường accountNumber của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường accountNumber để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return accountNumber của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: getAccountNumber()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/vietqr.jsp
  // TỪ KHÓA   : accountNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getAccountNumber() {
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm.
    return accountNumber;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAccountNumber. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setAccountNumber nhận tham số accountNumber rồi gán vào trường
  //   this.accountNumber (giá trị accountNumber). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường accountNumber của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường accountNumber của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param accountNumber dữ liệu accountNumber dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: setAccountNumber(String accountNumber)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setAccountNumber(String accountNumber) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setAccountNumber(String accountNumber) là setter cho accountNumber.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/VietQrGateway.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi setAccountNumber và biến nhận/cấp giá trị accountNumber.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa accountNumber vào trường this.accountNumber của đối tượng hiện
    // tại (giá trị accountNumber). this phân biệt field với tham số trùng tên. Setter/constructor
    // chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.accountNumber = accountNumber;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAccountNumber. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getAccountName trả giá trị accountName đang có trong đối tượng.
  //   Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Đọc trường accountName của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường accountName để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return accountName của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: getAccountName()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/vietqr.jsp
  // TỪ KHÓA   : accountName (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getAccountName() {
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm.
    return accountName;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAccountName. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setAccountName nhận tham số accountName rồi gán vào trường
  //   this.accountName (giá trị accountName). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường accountName của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường accountName của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param accountName dữ liệu accountName dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: setAccountName(String accountName)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setAccountName(String accountName) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setAccountName(String accountName) là setter cho accountName.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/VietQrGateway.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi setAccountName và biến nhận/cấp giá trị accountName.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa accountName vào trường this.accountName của đối tượng hiện tại
    // (giá trị accountName). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
    // đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.accountName = accountName;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAccountName. Kết quả hoặc ngoại lệ của lần gọi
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
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: getAmount()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/booking/my-bookings.jsp
  // TỪ KHÓA   : amount (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : amount (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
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
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: setAmount(BigDecimal amount)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setAmount(BigDecimal amount) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setAmount(BigDecimal amount) là setter cho amount.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/VietQrGateway.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi setAmount và biến nhận/cấp giá trị amount.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa số tiền (amount) vào trường this.amount của đối tượng hiện tại
    // (số tiền). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
    // Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.amount = amount;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAmount. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getImageUrl trả địa chỉ ảnh QR để trang thanh toán hiển thị
  //   đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã
  //   gán dữ liệu trước đó.
  /**
   * Trả về địa chỉ ảnh QR để trang thanh toán hiển thị.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường imageUrl để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return địa chỉ ảnh QR để trang thanh toán hiển thị
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: getImageUrl()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/vietqr.jsp
  // TỪ KHÓA   : imageUrl (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getImageUrl() {
    // [M5 3 - GIẢI THÍCH CODE] Trả địa chỉ ảnh QR để trang thanh toán hiển thị đang giữ trong
    //   imageUrl cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service,
    //   Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    return imageUrl;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getImageUrl. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setImageUrl nhận tham số imageUrl rồi gán vào trường
  //   this.imageUrl (địa chỉ ảnh QR để trang thanh toán hiển thị). Đây là đổi đối tượng trong bộ
  //   nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán địa chỉ ảnh QR để trang thanh toán hiển thị.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường imageUrl của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param imageUrl địa chỉ ảnh QR để trang thanh toán hiển thị
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/VietQrTransferResponse.java
  // HÀM HIỆN TẠI: setImageUrl(String imageUrl)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setImageUrl(String imageUrl) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setImageUrl(String imageUrl) là setter cho imageUrl.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/VietQrGateway.java
    // TÌM HÀM : create
    // CẦN CHỈ: câu gọi setImageUrl và biến nhận/cấp giá trị imageUrl.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa địa chỉ ảnh QR để trang thanh toán hiển thị (imageUrl) vào
    // trường this.imageUrl của đối tượng hiện tại (địa chỉ ảnh QR để trang thanh toán hiển thị).
    // this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO
    // mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.imageUrl = imageUrl;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setImageUrl. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
