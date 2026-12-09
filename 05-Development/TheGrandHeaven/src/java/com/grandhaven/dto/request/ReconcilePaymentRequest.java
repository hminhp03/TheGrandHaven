/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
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
 * FILE       : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getAccountId; setAccountId; getRoomBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.dto.request để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.dto.request;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.ReconciliationOutcome để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.constant.ReconciliationOutcome;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp ReconcilePaymentRequest. extends hoặc implements, nếu có,
//   xác định lớp cha và hợp đồng của thành phần.
/**
 * ReconcilePaymentRequest mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Request
 *
 * <p>Module: 5
 *
 * <p>UC: UC22
 *
 * <p>BR: BR-03
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Receptionist confirmation of a bank-verified transaction outcome. Layer: DTO Request. Module: 5.
 * UC: UC22. BR: BR-03.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : ReconcilePaymentRequest.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
 * TÌM HÀM    : reconcilePayment
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
public class ReconcilePaymentRequest {
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi
  // lịch sử. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : ReconcilePaymentRequest.java
  // GIỮ FILE   : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // TÌM HÀM    : getOutcome
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  private int accountId;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả
  //   phòng. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
  private int roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã tham chiếu dùng nối callback với lần thanh toán đã
  //   lưu. Giá trị của trường được đọc và gán qua các phương thức của đối tượng. Trường này giữ mã
  //   tham chiếu của lần thanh toán đang kiểm tra. Giá trị của trường được đọc và gán qua các
  //   phương thức của đối tượng.
  private String gatewayReference;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ kết quả đã xác minh của lần tra soát. Giá trị của
  //   trường được đọc và gán qua các phương thức của đối tượng.
  private ReconciliationOutcome outcome;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã chứng từ phục vụ truy vết kết quả tra soát. Giá trị
  //   của trường được đọc và gán qua các phương thức của đối tượng.
  private String evidenceReference;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số tiền lễ tân đã xác minh trong bước tra soát. Giá trị
  //   của trường được đọc và gán qua các phương thức của đối tượng.
  private BigDecimal confirmedAmount;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ cờ xác nhận đã đối chiếu kết quả với ngân hàng. Giá trị
  //   của trường được đọc và gán qua các phương thức của đối tượng.
  private boolean bankVerified;

  // [M5 3 - GIẢI THÍCH CODE] Getter getAccountId trả mã tài khoản đang có trong đối tượng. Nó không
  //   tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường accountId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử
   */
  public int getAccountId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getAccountId() là getter cho accountId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN CHỈ: câu gọi getAccountId và biến nhận/cấp giá trị accountId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã tài khoản đang giữ trong accountId cho bên gọi. Khi đây là
    // getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để
    // dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return accountId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getAccountId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setAccountId nhận tham số accountId rồi gán vào trường
  //   this.accountId (mã tài khoản). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải
  //   truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường accountId của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param accountId mã tài khoản thực hiện thao tác
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: setAccountId(int accountId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setAccountId(int accountId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setAccountId(int accountId) là setter cho accountId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM : doPost
    // CẦN CHỈ: câu gọi setAccountId và biến nhận/cấp giá trị accountId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : retryUnpaidSandboxPayment
    // CẦN CHỈ: câu gọi setAccountId và biến nhận/cấp giá trị accountId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã tài khoản (accountId) vào trường this.accountId của đối tượng
    // hiện tại (mã tài khoản). this phân biệt field với tham số trùng tên. Setter/constructor chỉ
    // đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.accountId = accountId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setAccountId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getRoomBookingId trả mã của từng phòng đặt đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Trả về mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường roomBookingId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: getRoomBookingId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getRoomBookingId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getRoomBookingId() là getter cho roomBookingId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN CHỈ: câu gọi getRoomBookingId và biến nhận/cấp giá trị roomBookingId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã của từng phòng đặt đang giữ trong roomBookingId cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getRoomBookingId. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setRoomBookingId nhận tham số roomBookingId rồi gán vào trường
  //   this.roomBookingId (mã của từng phòng đặt). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường roomBookingId của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param roomBookingId mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: setRoomBookingId(int roomBookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setRoomBookingId(int roomBookingId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setRoomBookingId(int roomBookingId) là setter cho roomBookingId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM : doPost
    // CẦN CHỈ: câu gọi setRoomBookingId và biến nhận/cấp giá trị roomBookingId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : retryUnpaidSandboxPayment
    // CẦN CHỈ: câu gọi setRoomBookingId và biến nhận/cấp giá trị roomBookingId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã của từng phòng đặt (roomBookingId) vào trường
    // this.roomBookingId của đối tượng hiện tại (mã của từng phòng đặt). this phân biệt field với
    // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.roomBookingId = roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setRoomBookingId. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getGatewayReference trả mã tham chiếu của lần thanh toán đang
  //   kiểm tra đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
  //   DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về mã tham chiếu của lần thanh toán đang kiểm tra.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường gatewayReference để DAO, Service hoặc phần dựng kết quả đọc theo luồng
   * đang xử lý.
   *
   * @return mã tham chiếu của lần thanh toán đang kiểm tra
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: getGatewayReference()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getGatewayReference() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getGatewayReference() là getter cho gatewayReference.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN CHỈ: câu gọi getGatewayReference và biến nhận/cấp giá trị gatewayReference.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã tham chiếu của lần thanh toán đang kiểm tra đang giữ trong
    // gatewayReference cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    // Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return gatewayReference;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getGatewayReference. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setGatewayReference nhận tham số gatewayReference rồi gán vào
  //   trường this.gatewayReference (mã tham chiếu của lần thanh toán đang kiểm tra). Đây là đổi đối
  //   tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã tham chiếu của lần thanh toán đang kiểm tra.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường gatewayReference của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param gatewayReference mã tham chiếu của lần thanh toán đang kiểm tra
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: setGatewayReference(String gatewayReference)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setGatewayReference(String gatewayReference) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setGatewayReference(String gatewayReference) là setter cho
    // gatewayReference.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM : doPost
    // CẦN CHỈ: câu gọi setGatewayReference và biến nhận/cấp giá trị gatewayReference.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : retryUnpaidSandboxPayment
    // CẦN CHỈ: câu gọi setGatewayReference và biến nhận/cấp giá trị gatewayReference.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã tham chiếu của lần thanh toán đang kiểm tra
    // (gatewayReference) vào trường this.gatewayReference của đối tượng hiện tại (mã tham chiếu
    // của lần thanh toán đang kiểm tra). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.gatewayReference = gatewayReference;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setGatewayReference. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getOutcome trả kết quả đã xác minh của lần tra soát đang có
  //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  //   liệu trước đó.
  /**
   * Trả về kết quả đã xác minh của lần tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường outcome để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử lý.
   *
   * @return kết quả đã xác minh của lần tra soát
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: getOutcome()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public ReconciliationOutcome getOutcome() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getOutcome() là getter cho outcome.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN CHỈ: câu gọi getOutcome và biến nhận/cấp giá trị outcome.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả kết quả đã xác minh của lần tra soát đang giữ trong outcome cho
    // bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return outcome;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getOutcome. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setOutcome nhận tham số outcome rồi gán vào trường this.outcome
  //   (kết quả đã xác minh của lần tra soát). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán kết quả đã xác minh của lần tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường outcome của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param outcome kết quả đã xác minh của lần tra soát
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: setOutcome(ReconciliationOutcome outcome)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setOutcome(ReconciliationOutcome outcome) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setOutcome(ReconciliationOutcome outcome) là setter cho outcome.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM : doPost
    // CẦN CHỈ: câu gọi setOutcome và biến nhận/cấp giá trị outcome.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : retryUnpaidSandboxPayment
    // CẦN CHỈ: câu gọi setOutcome và biến nhận/cấp giá trị outcome.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa kết quả đã xác minh của lần tra soát (outcome) vào trường
    // this.outcome của đối tượng hiện tại (kết quả đã xác minh của lần tra soát). this phân biệt
    // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.outcome = outcome;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setOutcome. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getEvidenceReference trả mã chứng từ phục vụ truy vết kết quả
  //   tra soát đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
  //   DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về mã chứng từ phục vụ truy vết kết quả tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường evidenceReference để DAO, Service hoặc phần dựng kết quả đọc theo luồng
   * đang xử lý.
   *
   * @return mã chứng từ phục vụ truy vết kết quả tra soát
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: getEvidenceReference()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getEvidenceReference() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getEvidenceReference() là getter cho evidenceReference.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN CHỈ: câu gọi getEvidenceReference và biến nhận/cấp giá trị evidenceReference.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã chứng từ phục vụ truy vết kết quả tra soát đang giữ trong
    // evidenceReference cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    // Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return evidenceReference;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getEvidenceReference. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setEvidenceReference nhận tham số evidenceReference rồi gán vào
  //   trường this.evidenceReference (mã chứng từ phục vụ truy vết kết quả tra soát). Đây là đổi đối
  //   tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã chứng từ phục vụ truy vết kết quả tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường evidenceReference của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param evidenceReference mã chứng từ phục vụ truy vết kết quả tra soát
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: setEvidenceReference(String evidenceReference)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setEvidenceReference(String evidenceReference) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setEvidenceReference(String evidenceReference) là setter cho
    // evidenceReference.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM : doPost
    // CẦN CHỈ: câu gọi setEvidenceReference và biến nhận/cấp giá trị evidenceReference.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : retryUnpaidSandboxPayment
    // CẦN CHỈ: câu gọi setEvidenceReference và biến nhận/cấp giá trị evidenceReference.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã chứng từ phục vụ truy vết kết quả tra soát
    // (evidenceReference) vào trường this.evidenceReference của đối tượng hiện tại (mã chứng từ
    // phục vụ truy vết kết quả tra soát). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.evidenceReference = evidenceReference;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setEvidenceReference. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getConfirmedAmount trả số tiền lễ tân đã xác minh trong bước
  //   tra soát đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
  //   DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về số tiền lễ tân đã xác minh trong bước tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường confirmedAmount để DAO, Service hoặc phần dựng kết quả đọc theo luồng
   * đang xử lý.
   *
   * @return số tiền lễ tân đã xác minh trong bước tra soát
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: getConfirmedAmount()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getConfirmedAmount() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getConfirmedAmount() là getter cho confirmedAmount.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN CHỈ: câu gọi getConfirmedAmount và biến nhận/cấp giá trị confirmedAmount.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả số tiền lễ tân đã xác minh trong bước tra soát đang giữ trong
    // confirmedAmount cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    // Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return confirmedAmount;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getConfirmedAmount. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setConfirmedAmount nhận tham số confirmedAmount rồi gán vào
  //   trường this.confirmedAmount (số tiền lễ tân đã xác minh trong bước tra soát). Đây là đổi đối
  //   tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán số tiền lễ tân đã xác minh trong bước tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường confirmedAmount của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param confirmedAmount số tiền lễ tân đã xác minh trong bước tra soát
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: setConfirmedAmount(BigDecimal confirmedAmount)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setConfirmedAmount(BigDecimal confirmedAmount) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setConfirmedAmount(BigDecimal confirmedAmount) là setter cho
    // confirmedAmount.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM : doPost
    // CẦN CHỈ: câu gọi setConfirmedAmount và biến nhận/cấp giá trị confirmedAmount.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : retryUnpaidSandboxPayment
    // CẦN CHỈ: câu gọi setConfirmedAmount và biến nhận/cấp giá trị confirmedAmount.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa số tiền lễ tân đã xác minh trong bước tra soát (confirmedAmount)
    // vào trường this.confirmedAmount của đối tượng hiện tại (số tiền lễ tân đã xác minh trong
    // bước tra soát). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ
    // nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.confirmedAmount = confirmedAmount;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setConfirmedAmount. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter isBankVerified trả xác nhận đã kiểm tra kết quả với ngân hàng
  //   đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã
  //   gán dữ liệu trước đó.
  /**
   * Trả về cờ xác nhận đã đối chiếu kết quả với ngân hàng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường bankVerified để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return cờ xác nhận đã đối chiếu kết quả với ngân hàng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: isBankVerified()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public boolean isBankVerified() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: isBankVerified() là getter cho bankVerified.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : reconcilePayment
    // CẦN CHỈ: câu gọi isBankVerified và biến nhận/cấp giá trị bankVerified.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả xác nhận đã kiểm tra kết quả với ngân hàng đang giữ trong
    // bankVerified cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    // Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return bankVerified;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm isBankVerified. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setBankVerified nhận tham số bankVerified rồi gán vào trường
  //   this.bankVerified (xác nhận đã kiểm tra kết quả với ngân hàng). Đây là đổi đối tượng trong bộ
  //   nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán cờ xác nhận đã đối chiếu kết quả với ngân hàng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường bankVerified của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param bankVerified cờ xác nhận đã đối chiếu kết quả với ngân hàng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/request/ReconcilePaymentRequest.java
  // HÀM HIỆN TẠI: setBankVerified(boolean bankVerified)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setBankVerified(boolean bankVerified) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setBankVerified(boolean bankVerified) là setter cho bankVerified.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM : doPost
    // CẦN CHỈ: câu gọi setBankVerified và biến nhận/cấp giá trị bankVerified.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : retryUnpaidSandboxPayment
    // CẦN CHỈ: câu gọi setBankVerified và biến nhận/cấp giá trị bankVerified.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa xác nhận đã kiểm tra kết quả với ngân hàng (bankVerified) vào
    // trường this.bankVerified của đối tượng hiện tại (xác nhận đã kiểm tra kết quả với ngân
    // hàng). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java;
    // cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.bankVerified = bankVerified;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setBankVerified. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
