/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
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
 * FILE       : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getBalanceDue; setBalanceDue.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.dto.response để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.dto.response;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.constant.FolioStatus để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.constant.FolioStatus;
// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.FolioLineItem để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import com.grandhaven.model.FolioLineItem;
// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.model.Payment để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import com.grandhaven.model.Payment;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.LocalDate để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.time.LocalDate;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.ArrayList để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.util.ArrayList;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.List để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.List;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp FolioSummaryResponse. extends hoặc implements, nếu có, xác
//   định lớp cha và hợp đồng của thành phần.
/**
 * FolioSummaryResponse mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Response
 *
 * <p>Module: 5
 *
 * <p>UC: UC21, UC22
 *
 * <p>BR: BR-02, BR-07
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : FolioSummaryResponse.java
 * MỞ FILE    : src/java/com/grandhaven/util/FolioCalculator.java
 * TÌM HÀM    : calculate
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Chỉ trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : FolioSummaryResponse.java
 * MỞ FILE    : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
 * TÌM HÀM    : doGet
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc tham số từ form, lời gọi Service và lệnh forward/redirect ở nhánh đang demo
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
public class FolioSummaryResponse {
  // --------------------------------------------------------------------------
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch
  // thanh toán. Giá trị của trường được đọc và gán qua các phương thức của đối tượng. UC21: ID hồ
  // sơ chi phí dùng để tìm các dòng phí và giao dịch gắn với hóa đơn.
  //
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM   : FolioSummaryResponse.java
  // GIỮ FILE   : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // TÌM HÀM    : getBalanceDue
  // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
  // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
  // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
  //
  // --------------------------------------------------------------------------
  private int folioId;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả
  //   phòng. Giá trị của trường được đọc và gán qua các phương thức của đối tượng. UC21: ID của
  //   từng phòng trong kỳ nghỉ. URL tra hóa đơn dùng ID này.
  private int roomBookingId;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá
  //   theo booking. Giá trị của trường được đọc và gán qua các phương thức của đối tượng. UC23: ID
  //   của cả kỳ nghỉ. Luồng đánh giá dùng ID này để kiểm tra các phòng thuộc booking.
  private int bookingId;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: guestName mang giá trị guestName. Thứ tự
  //   này phải khớp lời gọi.
  private String guestName;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: villaNumber mang giá trị villaNumber. Thứ
  //   tự này phải khớp lời gọi.
  private String villaNumber;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: checkInDate mang giá trị checkInDate. Thứ
  //   tự này phải khớp lời gọi.
  private LocalDate checkInDate;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: checkOutDate mang giá trị checkOutDate.
  //   Thứ tự này phải khớp lời gọi.
  private LocalDate checkOutDate;

  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ chi phí gói nghỉ dưỡng của hồ sơ. Giá trị của trường
  //   được đọc và gán qua các phương thức của đối tượng.
  private BigDecimal totalPackageCost = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng phí Spa phát sinh. Giá trị của trường được đọc và
  //   gán qua các phương thức của đối tượng.
  private BigDecimal totalExtraSpa = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng phí ăn uống phát sinh. Giá trị của trường được đọc
  //   và gán qua các phương thức của đối tượng.
  private BigDecimal totalExtraFb = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng phí minibar. Giá trị của trường được đọc và gán
  //   qua các phương thức của đối tượng.
  private BigDecimal totalMinibar = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng phí giặt ủi. Giá trị của trường được đọc và gán
  //   qua các phương thức của đối tượng.
  private BigDecimal totalLaundry = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng chi phí phải tính trên hóa đơn. Giá trị của trường
  //   được đọc và gán qua các phương thức của đối tượng. UC21: Tổng các khoản phải thu đã được
  //   FolioCalculator tổng hợp theo dòng phí.
  private BigDecimal totalCharges = BigDecimal.ZERO;

  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ phần tiền đặt trước. Giá trị của trường được đọc và gán
  //   qua các phương thức của đối tượng. UC21: Phần tiền cọc đã ghi nhận, được tách riêng để hiển
  //   thị khi đối chiếu hóa đơn.
  private BigDecimal depositPaid = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: pointOfUsePaid mang giá trị
  //   pointOfUsePaid. Thứ tự này phải khớp lời gọi. UC21: Phần thanh toán tại điểm sử dụng dịch vụ,
  //   được tách riêng trên hóa đơn.
  private BigDecimal pointOfUsePaid = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ tổng tiền đã ghi nhận sau khi xét loại và trạng thái
  //   giao dịch. Giá trị của trường được đọc và gán qua các phương thức của đối tượng. UC21: Tổng
  //   tiền được FolioCalculator tính là đã thanh toán.
  private BigDecimal totalPaid = BigDecimal.ZERO;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số dư còn phải quyết toán, bằng tổng phí trừ tiền đã
  //   trả khi bộ tính tổng hợp hóa đơn. Giá trị của trường được đọc và gán qua các phương thức của
  //   đối tượng. UC21–22 — Số dư bằng totalCharges trừ totalPaid. invoice.jsp đọc qua
  //   invoice.balanceDue. FolioCalculator đưa kết quả tổng phí trừ tổng đã trả vào DTO. Servlet đặt
  //   DTO dưới tên invoice nên JSP đọc được invoice.balanceDue.
  private BigDecimal balanceDue = BigDecimal.ZERO;

  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ trạng thái Open, Finalized hoặc Paid của hồ sơ. Giá trị
  //   của trường được đọc và gán qua các phương thức của đối tượng.
  private FolioStatus folioStatus;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ cờ báo dịch vụ Spa còn vướng điều kiện trả phòng. Giá
  //   trị của trường được đọc và gán qua các phương thức của đối tượng. UC21: Cờ để invoice.jsp chỉ
  //   ra vướng mắc từ dịch vụ Spa.
  private boolean hasPendingSpa;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ cờ báo đơn ăn uống còn vướng điều kiện trả phòng. Giá
  //   trị của trường được đọc và gán qua các phương thức của đối tượng. UC21: Cờ để invoice.jsp chỉ
  //   ra vướng mắc từ dịch vụ ăn uống.
  private boolean hasPendingFb;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ kết quả kiểm tra trạng thái phòng và dịch vụ để xác
  //   định có thể trả phòng. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
  //   UC21: Kết quả kiểm tra điều kiện trả phòng tại thời điểm tải hóa đơn. Service kiểm tra lại
  //   khi nhận thao tác.
  private boolean canCheckout;
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ cờ báo lần quyết toán đang chờ xử lý hoặc cần tra soát.
  //   Giá trị của trường được đọc và gán qua các phương thức của đối tượng. UC22: Cờ báo hồ sơ còn
  //   giao dịch cần kiểm tra trước khi tiếp tục thu tiền.
  private boolean gatewayPending;

  // [M5 3 - GIẢI THÍCH CODE] Getter isGatewayPending trả cờ báo lần quyết toán đang chờ xử lý hoặc
  //   cần tra soát đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
  //   DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về cờ báo lần quyết toán đang chờ xử lý hoặc cần tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường gatewayPending để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return cờ báo lần quyết toán đang chờ xử lý hoặc cần tra soát
   */
  public boolean isGatewayPending() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: isGatewayPending() là getter cho gatewayPending.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
    // TÌM HÀM : handleSandboxReturn
    // CẦN CHỈ: câu gọi isGatewayPending và biến nhận/cấp giá trị gatewayPending.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả cờ báo lần quyết toán đang chờ xử lý hoặc cần tra soát đang giữ
    // trong gatewayPending cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết
    // quả Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return gatewayPending;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm isGatewayPending. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setGatewayPending nhận tham số gatewayPending rồi gán vào
  //   trường this.gatewayPending (cờ báo lần quyết toán đang chờ xử lý hoặc cần tra soát). Đây là
  //   đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
  //   INSERT/UPDATE.
  /**
   * Gán cờ báo lần quyết toán đang chờ xử lý hoặc cần tra soát.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường gatewayPending của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setGatewayPending(boolean value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setGatewayPending(boolean value) {
    // [M5 3 - GIẢI THÍCH CODE] Cập nhật gatewayPending bằng giá trị hoặc biểu thức bên phải để dùng
    //   ở bước sau.
    gatewayPending = value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setGatewayPending. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ danh sách các dòng phí thuộc hồ sơ. Giá trị của trường
  //   được đọc và gán qua các phương thức của đối tượng. UC21: Các dòng phí để JSP hiển thị chi
  //   tiết từng khoản trong hóa đơn.
  private List<FolioLineItem> lineItems = new ArrayList<>();
  // [M5 3 - GIẢI THÍCH CODE] Trường này giữ danh sách giao dịch gắn với hồ sơ. Giá trị của trường
  //   được đọc và gán qua các phương thức của đối tượng. UC21–22 — Danh sách giao dịch phục vụ tính
  //   và đối chiếu số tiền đã trả.
  private List<Payment> payments = new ArrayList<>();

  // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng FolioSummaryResponse để các bước sau
  //   điền dữ liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị
  //   mặc định hoặc giá trị khởi tạo đã khai báo.
  /**
   * Khởi tạo FolioSummaryResponse với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: FolioSummaryResponse()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public FolioSummaryResponse() {}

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
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getFolioId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : generateConsolidatedInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getFolioId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getFolioId() là getter cho folioId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getFolioId và biến nhận/cấp giá trị folioId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : generateConsolidatedInvoice
    // CẦN CHỈ: câu gọi getFolioId và biến nhận/cấp giá trị folioId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã hồ sơ chi phí (folio) đang giữ trong folioId cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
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
   * @param folioId mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setFolioId(int folioId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setFolioId(int folioId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setFolioId(int folioId) là setter cho folioId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setFolioId và biến nhận/cấp giá trị folioId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã hồ sơ chi phí (folio) (folioId) vào trường this.folioId của
    // đối tượng hiện tại (mã hồ sơ chi phí (folio)). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.folioId = folioId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setFolioId. Kết quả hoặc ngoại lệ của lần gọi đã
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
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getRoomBookingId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
  // TÌM HÀM   : handleSandboxReturn(HttpServletRequest request,HttpServletResponse response)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
    // TÌM HÀM : handleSandboxReturn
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
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setRoomBookingId(int roomBookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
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
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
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

  // [M5 3 - GIẢI THÍCH CODE] Getter getBookingId trả mã lượt đặt tổng đang có trong đối tượng. Nó
  //   không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường bookingId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getBookingId()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public int getBookingId() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getBookingId() là getter cho bookingId.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : confirmVietQrTransfer
    // CẦN CHỈ: câu gọi getBookingId và biến nhận/cấp giá trị bookingId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả mã lượt đặt tổng đang giữ trong bookingId cho bên gọi. Khi đây
    // là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về
    // để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return bookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getBookingId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setBookingId nhận tham số bookingId rồi gán vào trường
  //   this.bookingId (mã lượt đặt tổng). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  //   phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường bookingId của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param bookingId mã kỳ nghỉ tổng, dùng để kiểm tra các phòng và đánh giá theo booking
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setBookingId(int bookingId)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
  // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setBookingId(int bookingId) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setBookingId(int bookingId) là setter cho bookingId.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi setBookingId và biến nhận/cấp giá trị bookingId.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM : getFolios
    // CẦN CHỈ: câu gọi setBookingId và biến nhận/cấp giá trị bookingId.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa mã lượt đặt tổng (bookingId) vào trường this.bookingId của đối
    // tượng hiện tại (mã lượt đặt tổng). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.bookingId = bookingId;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setBookingId. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getGuestName trả giá trị guestName đang có trong đối tượng. Nó
  //   không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Đọc trường guestName của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường guestName để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return guestName của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getGuestName()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public String getGuestName() {
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm.
    return guestName;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getGuestName. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setGuestName nhận tham số guestName rồi gán vào trường
  //   this.guestName (giá trị guestName). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  //   phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường guestName của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường guestName của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param guestName dữ liệu guestName dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setGuestName(String guestName)
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setGuestName(String guestName) {
    // [M5 3 - GIẢI THÍCH CODE] Đưa guestName vào trường this.guestName của đối tượng hiện tại (giá
    //   trị guestName). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ
    //   nhớ Java; cần DAO mới ghi database.
    this.guestName = guestName;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setGuestName. Kết quả hoặc ngoại lệ của lần gọi đã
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
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getVillaNumber()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/booking/my-bookings.jsp
  // TỪ KHÓA   : villaNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ JSP    : web/views/checkout/dashboard.jsp
  // TỪ KHÓA   : villaNumber (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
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
   * @param villaNumber dữ liệu villaNumber dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setVillaNumber(String villaNumber)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
  // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setVillaNumber(String villaNumber) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setVillaNumber(String villaNumber) là setter cho villaNumber.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi setVillaNumber và biến nhận/cấp giá trị villaNumber.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM : getFolios
    // CẦN CHỈ: câu gọi setVillaNumber và biến nhận/cấp giá trị villaNumber.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa số villa hiển thị (villaNumber) vào trường this.villaNumber của
    // đối tượng hiện tại (số villa hiển thị). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.villaNumber = villaNumber;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setVillaNumber. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getCheckInDate trả ngày nhận phòng dự kiến đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường checkInDate của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường checkInDate để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return checkInDate của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getCheckInDate()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : checkInDate (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public LocalDate getCheckInDate() {
    // [M5 3 - GIẢI THÍCH CODE] Trả ngày nhận phòng dự kiến đang giữ trong checkInDate cho bên gọi.
    //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    //   trả về để dựng phản hồi.
    return checkInDate;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getCheckInDate. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setCheckInDate nhận tham số checkInDate rồi gán vào trường
  //   this.checkInDate (ngày nhận phòng dự kiến). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường checkInDate của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường checkInDate của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param checkInDate dữ liệu checkInDate dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setCheckInDate(LocalDate checkInDate)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
  // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setCheckInDate(LocalDate checkInDate) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setCheckInDate(LocalDate checkInDate) là setter cho checkInDate.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi setCheckInDate và biến nhận/cấp giá trị checkInDate.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM : getFolios
    // CẦN CHỈ: câu gọi setCheckInDate và biến nhận/cấp giá trị checkInDate.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa ngày nhận phòng dự kiến (checkInDate) vào trường
    // this.checkInDate của đối tượng hiện tại (ngày nhận phòng dự kiến). this phân biệt field với
    // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.checkInDate = checkInDate;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setCheckInDate. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getCheckOutDate trả ngày trả phòng dự kiến đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường checkOutDate của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường checkOutDate để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return checkOutDate của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getCheckOutDate()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : checkOutDate (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public LocalDate getCheckOutDate() {
    // [M5 3 - GIẢI THÍCH CODE] Trả ngày trả phòng dự kiến đang giữ trong checkOutDate cho bên gọi.
    //   Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    //   trả về để dựng phản hồi.
    return checkOutDate;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getCheckOutDate. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setCheckOutDate nhận tham số checkOutDate rồi gán vào trường
  //   this.checkOutDate (ngày trả phòng dự kiến). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường checkOutDate của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường checkOutDate của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param checkOutDate dữ liệu checkOutDate dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setCheckOutDate(LocalDate checkOutDate)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
  // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setCheckOutDate(LocalDate checkOutDate) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setCheckOutDate(LocalDate checkOutDate) là setter cho checkOutDate.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi setCheckOutDate và biến nhận/cấp giá trị checkOutDate.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM : getFolios
    // CẦN CHỈ: câu gọi setCheckOutDate và biến nhận/cấp giá trị checkOutDate.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa ngày trả phòng dự kiến (checkOutDate) vào trường
    // this.checkOutDate của đối tượng hiện tại (ngày trả phòng dự kiến). this phân biệt field với
    // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.checkOutDate = checkOutDate;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setCheckOutDate. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalPackageCost trả tổng chi phí gói nghỉ dưỡng đang có
  //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  //   liệu trước đó.
  /**
   * Trả về chi phí gói nghỉ dưỡng của hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalPackageCost để DAO, Service hoặc phần dựng kết quả đọc theo luồng
   * đang xử lý.
   *
   * @return chi phí gói nghỉ dưỡng của hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getTotalPackageCost()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalPackageCost() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalPackageCost() là getter cho totalPackageCost.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getTotalPackageCost và biến nhận/cấp giá trị totalPackageCost.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalPackageCost và biến nhận/cấp giá trị totalPackageCost.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng chi phí gói nghỉ dưỡng đang giữ trong totalPackageCost cho
    // bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalPackageCost;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalPackageCost. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalPackageCost nhận tham số totalPackageCost rồi gán vào
  //   trường this.totalPackageCost (tổng chi phí gói nghỉ dưỡng). Đây là đổi đối tượng trong bộ
  //   nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán chi phí gói nghỉ dưỡng của hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalPackageCost của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalPackageCost chi phí gói nghỉ dưỡng của hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setTotalPackageCost(BigDecimal totalPackageCost)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalPackageCost(BigDecimal totalPackageCost) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalPackageCost(BigDecimal totalPackageCost) là setter cho
    // totalPackageCost.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setTotalPackageCost và biến nhận/cấp giá trị totalPackageCost.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng chi phí gói nghỉ dưỡng (totalPackageCost) vào trường
    // this.totalPackageCost của đối tượng hiện tại (tổng chi phí gói nghỉ dưỡng). this phân biệt
    // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.totalPackageCost = totalPackageCost;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalPackageCost. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalExtraSpa trả tổng phí Spa phát sinh đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Trả về tổng phí Spa phát sinh.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalExtraSpa để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng phí Spa phát sinh
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getTotalExtraSpa()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalExtraSpa() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalExtraSpa() là getter cho totalExtraSpa.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getTotalExtraSpa và biến nhận/cấp giá trị totalExtraSpa.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalExtraSpa và biến nhận/cấp giá trị totalExtraSpa.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng phí Spa phát sinh đang giữ trong totalExtraSpa cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalExtraSpa;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalExtraSpa. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalExtraSpa nhận tham số totalExtraSpa rồi gán vào trường
  //   this.totalExtraSpa (tổng phí Spa phát sinh). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán tổng phí Spa phát sinh.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalExtraSpa của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalExtraSpa tổng phí Spa phát sinh
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setTotalExtraSpa(BigDecimal totalExtraSpa)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalExtraSpa(BigDecimal totalExtraSpa) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalExtraSpa(BigDecimal totalExtraSpa) là setter cho
    // totalExtraSpa.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setTotalExtraSpa và biến nhận/cấp giá trị totalExtraSpa.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng phí Spa phát sinh (totalExtraSpa) vào trường
    // this.totalExtraSpa của đối tượng hiện tại (tổng phí Spa phát sinh). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalExtraSpa = totalExtraSpa;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalExtraSpa. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalExtraFb trả tổng phí ăn uống phát sinh đang có trong
  //   đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
  //   trước đó.
  /**
   * Trả về tổng phí ăn uống phát sinh.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalExtraFb để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng phí ăn uống phát sinh
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getTotalExtraFb()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalExtraFb() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalExtraFb() là getter cho totalExtraFb.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getTotalExtraFb và biến nhận/cấp giá trị totalExtraFb.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalExtraFb và biến nhận/cấp giá trị totalExtraFb.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng phí ăn uống phát sinh đang giữ trong totalExtraFb cho bên
    // gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ
    // liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalExtraFb;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalExtraFb. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalExtraFb nhận tham số totalExtraFb rồi gán vào trường
  //   this.totalExtraFb (tổng phí ăn uống phát sinh). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán tổng phí ăn uống phát sinh.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalExtraFb của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalExtraFb tổng phí ăn uống phát sinh
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setTotalExtraFb(BigDecimal totalExtraFb)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalExtraFb(BigDecimal totalExtraFb) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalExtraFb(BigDecimal totalExtraFb) là setter cho
    // totalExtraFb.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setTotalExtraFb và biến nhận/cấp giá trị totalExtraFb.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng phí ăn uống phát sinh (totalExtraFb) vào trường
    // this.totalExtraFb của đối tượng hiện tại (tổng phí ăn uống phát sinh). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalExtraFb = totalExtraFb;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalExtraFb. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalMinibar trả tổng phí minibar đang có trong đối tượng.
  //   Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về tổng phí minibar.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalMinibar để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng phí minibar
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getTotalMinibar()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalMinibar() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalMinibar() là getter cho totalMinibar.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getTotalMinibar và biến nhận/cấp giá trị totalMinibar.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalMinibar và biến nhận/cấp giá trị totalMinibar.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng phí minibar đang giữ trong totalMinibar cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalMinibar;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalMinibar. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalMinibar nhận tham số totalMinibar rồi gán vào trường
  //   this.totalMinibar (tổng phí minibar). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  //   phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán tổng phí minibar.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalMinibar của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalMinibar tổng phí minibar
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setTotalMinibar(BigDecimal totalMinibar)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalMinibar(BigDecimal totalMinibar) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalMinibar(BigDecimal totalMinibar) là setter cho
    // totalMinibar.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setTotalMinibar và biến nhận/cấp giá trị totalMinibar.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng phí minibar (totalMinibar) vào trường this.totalMinibar của
    // đối tượng hiện tại (tổng phí minibar). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalMinibar = totalMinibar;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalMinibar. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalLaundry trả tổng phí giặt ủi đang có trong đối tượng.
  //   Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về tổng phí giặt ủi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalLaundry để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng phí giặt ủi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getTotalLaundry()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalLaundry() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalLaundry() là getter cho totalLaundry.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getTotalLaundry và biến nhận/cấp giá trị totalLaundry.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalLaundry và biến nhận/cấp giá trị totalLaundry.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng phí giặt ủi đang giữ trong totalLaundry cho bên gọi. Khi
    // đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả
    // về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalLaundry;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalLaundry. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalLaundry nhận tham số totalLaundry rồi gán vào trường
  //   this.totalLaundry (tổng phí giặt ủi). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service
  //   phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán tổng phí giặt ủi.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalLaundry của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalLaundry tổng phí giặt ủi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setTotalLaundry(BigDecimal totalLaundry)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalLaundry(BigDecimal totalLaundry) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalLaundry(BigDecimal totalLaundry) là setter cho
    // totalLaundry.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setTotalLaundry và biến nhận/cấp giá trị totalLaundry.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng phí giặt ủi (totalLaundry) vào trường this.totalLaundry của
    // đối tượng hiện tại (tổng phí giặt ủi). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalLaundry = totalLaundry;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalLaundry. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalCharges trả tổng chi phí phải tính trên hóa đơn đang có
  //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  //   liệu trước đó.
  /**
   * Trả về tổng chi phí phải tính trên hóa đơn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalCharges để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return tổng chi phí phải tính trên hóa đơn
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getTotalCharges()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalCharges() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTotalCharges() là getter cho totalCharges.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getTotalCharges và biến nhận/cấp giá trị totalCharges.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi getTotalCharges và biến nhận/cấp giá trị totalCharges.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng chi phí phải tính trên hóa đơn đang giữ trong totalCharges
    // cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return totalCharges;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalCharges. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalCharges nhận tham số totalCharges rồi gán vào trường
  //   this.totalCharges (tổng chi phí phải tính trên hóa đơn). Đây là đổi đối tượng trong bộ nhớ;
  //   khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán tổng chi phí phải tính trên hóa đơn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalCharges của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalCharges tổng chi phí phải tính trên hóa đơn
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setTotalCharges(BigDecimal totalCharges)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalCharges(BigDecimal totalCharges) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalCharges(BigDecimal totalCharges) là setter cho
    // totalCharges.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setTotalCharges và biến nhận/cấp giá trị totalCharges.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng chi phí phải tính trên hóa đơn (totalCharges) vào trường
    // this.totalCharges của đối tượng hiện tại (tổng chi phí phải tính trên hóa đơn). this phân
    // biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.totalCharges = totalCharges;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalCharges. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getDepositPaid trả tiền trả trước đang lưu trong hồ sơ đang có
  //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  //   liệu trước đó.
  /**
   * Trả về phần tiền đặt trước.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường depositPaid để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return phần tiền đặt trước
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getDepositPaid()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getDepositPaid() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getDepositPaid() là getter cho depositPaid.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : finalizeInvoice
    // CẦN CHỈ: câu gọi getDepositPaid và biến nhận/cấp giá trị depositPaid.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả tiền trả trước đang lưu trong hồ sơ đang giữ trong depositPaid
    // cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return depositPaid;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getDepositPaid. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setDepositPaid nhận tham số depositPaid rồi gán vào trường
  //   this.depositPaid (tiền trả trước đang lưu trong hồ sơ). Đây là đổi đối tượng trong bộ nhớ;
  //   khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán phần tiền đặt trước.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường depositPaid của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param depositPaid phần tiền đặt trước
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setDepositPaid(BigDecimal depositPaid)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setDepositPaid(BigDecimal depositPaid) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setDepositPaid(BigDecimal depositPaid) là setter cho depositPaid.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setDepositPaid và biến nhận/cấp giá trị depositPaid.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tiền trả trước đang lưu trong hồ sơ (depositPaid) vào trường
    // this.depositPaid của đối tượng hiện tại (tiền trả trước đang lưu trong hồ sơ). this phân
    // biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.depositPaid = depositPaid;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setDepositPaid. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getPointOfUsePaid trả tổng tiền đã trả tại nơi sử dụng dịch vụ
  //   đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã
  //   gán dữ liệu trước đó.
  /**
   * Đọc trường pointOfUsePaid của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường pointOfUsePaid để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return pointOfUsePaid của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getPointOfUsePaid()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : pointOfUsePaid (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getPointOfUsePaid() {
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng tiền đã trả tại nơi sử dụng dịch vụ đang giữ trong
    //   pointOfUsePaid cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    //   Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    return pointOfUsePaid;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getPointOfUsePaid. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setPointOfUsePaid nhận tham số pointOfUsePaid rồi gán vào
  //   trường this.pointOfUsePaid (tổng tiền đã trả tại nơi sử dụng dịch vụ). Đây là đổi đối tượng
  //   trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trường pointOfUsePaid của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường pointOfUsePaid của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param pointOfUsePaid dữ liệu pointOfUsePaid dùng trong bước xử lý này
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setPointOfUsePaid(BigDecimal pointOfUsePaid)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setPointOfUsePaid(BigDecimal pointOfUsePaid) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPointOfUsePaid(BigDecimal pointOfUsePaid) là setter cho
    // pointOfUsePaid.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setPointOfUsePaid và biến nhận/cấp giá trị pointOfUsePaid.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng tiền đã trả tại nơi sử dụng dịch vụ (pointOfUsePaid) vào
    // trường this.pointOfUsePaid của đối tượng hiện tại (tổng tiền đã trả tại nơi sử dụng dịch
    // vụ). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java;
    // cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.pointOfUsePaid = pointOfUsePaid;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setPointOfUsePaid. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getTotalPaid trả tổng tiền đã ghi nhận sau khi xét loại và
  //   trạng thái giao dịch đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển
  //   trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về tổng tiền đã ghi nhận sau khi xét loại và trạng thái giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường totalPaid để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return tổng tiền đã ghi nhận sau khi xét loại và trạng thái giao dịch
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getTotalPaid()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getTotalPaid() {
    // [M5 3 - GIẢI THÍCH CODE] Trả tổng tiền đã ghi nhận sau khi xét loại và trạng thái giao dịch
    //   đang giữ trong totalPaid cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là
    //   kết quả Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    return totalPaid;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getTotalPaid. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setTotalPaid nhận tham số totalPaid rồi gán vào trường
  //   this.totalPaid (tổng tiền đã ghi nhận sau khi xét loại và trạng thái giao dịch). Đây là đổi
  //   đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán tổng tiền đã ghi nhận sau khi xét loại và trạng thái giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường totalPaid của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param totalPaid tổng tiền đã ghi nhận sau khi xét loại và trạng thái giao dịch
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setTotalPaid(BigDecimal totalPaid)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setTotalPaid(BigDecimal totalPaid) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalPaid(BigDecimal totalPaid) là setter cho totalPaid.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setTotalPaid và biến nhận/cấp giá trị totalPaid.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa tổng tiền đã ghi nhận sau khi xét loại và trạng thái giao dịch
    // (totalPaid) vào trường this.totalPaid của đối tượng hiện tại (tổng tiền đã ghi nhận sau khi
    // xét loại và trạng thái giao dịch). this phân biệt field với tham số trùng tên.
    // Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.totalPaid = totalPaid;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setTotalPaid. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getBalanceDue trả số dư còn phải quyết toán đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó. Phép tính số dư nằm ở FolioCalculator.calculate, còn getter chỉ lấy kết quả để tầng gọi
  //   sử dụng.
  /**
   * Trả về số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ tính tổng hợp hóa đơn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường balanceDue để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ tính tổng hợp
   * hóa đơn
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getBalanceDue()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : finalizeInvoice(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : completeZeroBalanceCheckout(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public BigDecimal getBalanceDue() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getBalanceDue() là getter cho balanceDue.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getBalanceDue và biến nhận/cấp giá trị balanceDue.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : startVnpayPayment
    // CẦN CHỈ: câu gọi getBalanceDue và biến nhận/cấp giá trị balanceDue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả số dư còn phải quyết toán đang giữ trong balanceDue cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return balanceDue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getBalanceDue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter isBalanceSettled trả giá trị balanceSettled đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Đọc trường balanceSettled của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường balanceSettled để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return balanceSettled của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: isBalanceSettled()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : balanceSettled (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public boolean isBalanceSettled() {
    // [M5 3 - GIẢI THÍCH CODE] Gọi compareTo() trên balanceDue với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh.
    return balanceDue != null && balanceDue.compareTo(BigDecimal.ZERO) == 0;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm isBalanceSettled. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setBalanceDue nhận tham số balanceDue rồi gán vào trường
  //   this.balanceDue (số dư còn phải quyết toán). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ tính tổng hợp hóa đơn.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường balanceDue của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param balanceDue số dư còn phải quyết toán, bằng tổng phí trừ tiền đã trả khi bộ tính
   * tổng hợp hóa đơn
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setBalanceDue(BigDecimal balanceDue)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setBalanceDue(BigDecimal balanceDue) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setBalanceDue(BigDecimal balanceDue) là setter cho balanceDue.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setBalanceDue và biến nhận/cấp giá trị balanceDue.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa số dư còn phải quyết toán (balanceDue) vào trường
    // this.balanceDue của đối tượng hiện tại (số dư còn phải quyết toán). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.balanceDue = balanceDue;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setBalanceDue. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getFolioStatus trả trạng thái hồ sơ chi phí đang có trong đối
  //   tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước
  //   đó.
  /**
   * Trả về trạng thái Open, Finalized hoặc Paid của hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường folioStatus để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return trạng thái Open, Finalized hoặc Paid của hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getFolioStatus()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/CheckoutSummaryServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
  // TÌM HÀM   : handleSandboxReturn(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : completeZeroBalanceCheckout(int roomBookingId,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public FolioStatus getFolioStatus() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getFolioStatus() là getter cho folioStatus.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
    // TÌM HÀM : handleSandboxReturn
    // CẦN CHỈ: câu gọi getFolioStatus và biến nhận/cấp giá trị folioStatus.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : validateSettlement
    // CẦN CHỈ: câu gọi getFolioStatus và biến nhận/cấp giá trị folioStatus.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả trạng thái hồ sơ chi phí đang giữ trong folioStatus cho bên gọi.
    // Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu
    // trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return folioStatus;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getFolioStatus. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setFolioStatus nhận tham số folioStatus rồi gán vào trường
  //   this.folioStatus (trạng thái hồ sơ chi phí). Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
  //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán trạng thái Open, Finalized hoặc Paid của hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường folioStatus của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param folioStatus trạng thái Open, Finalized hoặc Paid của hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setFolioStatus(FolioStatus folioStatus)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setFolioStatus(FolioStatus folioStatus) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setFolioStatus(FolioStatus folioStatus) là setter cho folioStatus.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setFolioStatus và biến nhận/cấp giá trị folioStatus.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa trạng thái hồ sơ chi phí (folioStatus) vào trường
    // this.folioStatus của đối tượng hiện tại (trạng thái hồ sơ chi phí). this phân biệt field
    // với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.folioStatus = folioStatus;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setFolioStatus. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter isHasPendingSpa trả cờ báo dịch vụ Spa còn vướng điều kiện trả
  //   phòng đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
  //   DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về cờ báo dịch vụ Spa còn vướng điều kiện trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường hasPendingSpa để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return cờ báo dịch vụ Spa còn vướng điều kiện trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: isHasPendingSpa()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public boolean isHasPendingSpa() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: isHasPendingSpa() là getter cho hasPendingSpa.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi isHasPendingSpa và biến nhận/cấp giá trị hasPendingSpa.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả cờ báo dịch vụ Spa còn vướng điều kiện trả phòng đang giữ trong
    // hasPendingSpa cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    // Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return hasPendingSpa;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm isHasPendingSpa. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setHasPendingSpa nhận tham số hasPendingSpa rồi gán vào trường
  //   this.hasPendingSpa (cờ báo dịch vụ Spa còn vướng điều kiện trả phòng). Đây là đổi đối tượng
  //   trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán cờ báo dịch vụ Spa còn vướng điều kiện trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường hasPendingSpa của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param hasPendingSpa cờ báo dịch vụ Spa còn vướng điều kiện trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setHasPendingSpa(boolean hasPendingSpa)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setHasPendingSpa(boolean hasPendingSpa) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setHasPendingSpa(boolean hasPendingSpa) là setter cho
    // hasPendingSpa.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi setHasPendingSpa và biến nhận/cấp giá trị hasPendingSpa.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa cờ báo dịch vụ Spa còn vướng điều kiện trả phòng (hasPendingSpa)
    // vào trường this.hasPendingSpa của đối tượng hiện tại (cờ báo dịch vụ Spa còn vướng điều
    // kiện trả phòng). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ
    // nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.hasPendingSpa = hasPendingSpa;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setHasPendingSpa. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter isHasPendingFb trả cờ báo đơn ăn uống còn vướng điều kiện trả
  //   phòng đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang;
  //   DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về cờ báo đơn ăn uống còn vướng điều kiện trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường hasPendingFb để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
   * xử lý.
   *
   * @return cờ báo đơn ăn uống còn vướng điều kiện trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: isHasPendingFb()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public boolean isHasPendingFb() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: isHasPendingFb() là getter cho hasPendingFb.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi isHasPendingFb và biến nhận/cấp giá trị hasPendingFb.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả cờ báo đơn ăn uống còn vướng điều kiện trả phòng đang giữ trong
    // hasPendingFb cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả
    // Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return hasPendingFb;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm isHasPendingFb. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setHasPendingFb nhận tham số hasPendingFb rồi gán vào trường
  //   this.hasPendingFb (cờ báo đơn ăn uống còn vướng điều kiện trả phòng). Đây là đổi đối tượng
  //   trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán cờ báo đơn ăn uống còn vướng điều kiện trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường hasPendingFb của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param hasPendingFb cờ báo đơn ăn uống còn vướng điều kiện trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setHasPendingFb(boolean hasPendingFb)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setHasPendingFb(boolean hasPendingFb) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setHasPendingFb(boolean hasPendingFb) là setter cho hasPendingFb.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi setHasPendingFb và biến nhận/cấp giá trị hasPendingFb.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa cờ báo đơn ăn uống còn vướng điều kiện trả phòng (hasPendingFb)
    // vào trường this.hasPendingFb của đối tượng hiện tại (cờ báo đơn ăn uống còn vướng điều kiện
    // trả phòng). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
    // Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.hasPendingFb = hasPendingFb;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setHasPendingFb. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter isCanCheckout trả kết quả kiểm tra trạng thái phòng và dịch vụ
  //   để xác định có thể trả phòng đang có trong đối tượng. Nó không tự SELECT, tính lại tiền hay
  //   chuyển trang; DAO/Service đã gán dữ liệu trước đó.
  /**
   * Trả về kết quả kiểm tra trạng thái phòng và dịch vụ để xác định có thể trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường canCheckout để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return kết quả kiểm tra trạng thái phòng và dịch vụ để xác định có thể trả phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: isCanCheckout()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : requireReady(FolioSummaryResponse invoiceSummary)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public boolean isCanCheckout() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: isCanCheckout() là getter cho canCheckout.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : requireReady
    // CẦN CHỈ: câu gọi isCanCheckout và biến nhận/cấp giá trị canCheckout.
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : confirmVietQrTransfer
    // CẦN CHỈ: câu gọi isCanCheckout và biến nhận/cấp giá trị canCheckout.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả kết quả kiểm tra trạng thái phòng và dịch vụ để xác định có thể
    // trả phòng đang giữ trong canCheckout cho bên gọi. Khi đây là getter Model, nó chỉ đọc bộ
    // nhớ; nếu là kết quả Service, Servlet sẽ dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return canCheckout;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm isCanCheckout. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setCanCheckout nhận tham số canCheckout rồi gán vào trường
  //   this.canCheckout (kết quả kiểm tra trạng thái phòng và dịch vụ để xác định có thể trả phòng).
  //   Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
  //   INSERT/UPDATE.
  /**
   * Gán kết quả kiểm tra trạng thái phòng và dịch vụ để xác định có thể trả phòng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường canCheckout của đối tượng. Khi lưu dữ liệu,
   * Service chuyển đối tượng tới DAO tương ứng.
   *
   * @param canCheckout kết quả kiểm tra trạng thái phòng và dịch vụ để xác định có thể trả
   * phòng
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setCanCheckout(boolean canCheckout)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setCanCheckout(boolean canCheckout) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setCanCheckout(boolean canCheckout) là setter cho canCheckout.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi setCanCheckout và biến nhận/cấp giá trị canCheckout.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa kết quả kiểm tra trạng thái phòng và dịch vụ để xác định có thể
    // trả phòng (canCheckout) vào trường this.canCheckout của đối tượng hiện tại (kết quả kiểm
    // tra trạng thái phòng và dịch vụ để xác định có thể trả phòng). this phân biệt field với
    // tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi database.
    //
    // --------------------------------------------------------------------------
    this.canCheckout = canCheckout;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setCanCheckout. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getLineItems trả danh sách các dòng phí thuộc hồ sơ đang có
  //   trong đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ
  //   liệu trước đó.
  /**
   * Trả về danh sách các dòng phí thuộc hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường lineItems để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return danh sách các dòng phí thuộc hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getLineItems()
  // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
  // MỞ JSP    : web/views/checkout/invoice.jsp
  // TỪ KHÓA   : lineItems (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public List<FolioLineItem> getLineItems() {
    // [M5 3 - GIẢI THÍCH CODE] Trả danh sách các dòng phí thuộc hồ sơ đang giữ trong lineItems cho
    //   bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    //   dùng dữ liệu trả về để dựng phản hồi.
    return lineItems;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getLineItems. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setLineItems nhận tham số lineItems rồi gán vào trường
  //   this.lineItems (danh sách các dòng phí thuộc hồ sơ). Đây là đổi đối tượng trong bộ nhớ; khi
  //   cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán danh sách các dòng phí thuộc hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường lineItems của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param lineItems danh sách các dòng phí thuộc hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setLineItems(List<FolioLineItem> lineItems)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setLineItems(List<FolioLineItem> lineItems) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setLineItems(List<FolioLineItem> lineItems) là setter cho
    // lineItems.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setLineItems và biến nhận/cấp giá trị lineItems.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa danh sách các dòng phí thuộc hồ sơ (lineItems) vào trường
    // this.lineItems của đối tượng hiện tại (danh sách các dòng phí thuộc hồ sơ). this phân biệt
    // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.lineItems = lineItems;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setLineItems. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Getter getPayments trả danh sách giao dịch gắn với hồ sơ đang có trong
  //   đối tượng. Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu
  //   trước đó.
  /**
   * Trả về danh sách giao dịch gắn với hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em trả giá trị trường payments để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
   * lý.
   *
   * @return danh sách giao dịch gắn với hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: getPayments()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : summary(Connection connection,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public List<Payment> getPayments() {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPayments() là getter cho payments.
    // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt trong
    // request, JSP có thể đọc getter tương ứng qua EL.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM : summary
    // CẦN CHỈ: câu gọi getPayments và biến nhận/cấp giá trị payments.
    //
    // [M5 3 - GIẢI THÍCH CODE] Trả danh sách giao dịch gắn với hồ sơ đang giữ trong payments cho
    // bên gọi. Khi đây là getter Model, nó chỉ đọc bộ nhớ; nếu là kết quả Service, Servlet sẽ
    // dùng dữ liệu trả về để dựng phản hồi.
    //
    // --------------------------------------------------------------------------
    return payments;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm getPayments. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Setter setPayments nhận tham số payments rồi gán vào trường
  //   this.payments (danh sách giao dịch gắn với hồ sơ). Đây là đổi đối tượng trong bộ nhớ; khi cần
  //   lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
  /**
   * Gán danh sách giao dịch gắn với hồ sơ.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Em nhận giá trị từ tầng gọi và gán vào trường payments của đối tượng. Khi lưu dữ liệu, Service
   * chuyển đối tượng tới DAO tương ứng.
   *
   * @param payments danh sách giao dịch gắn với hồ sơ
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/dto/response/FolioSummaryResponse.java
  // HÀM HIỆN TẠI: setPayments(List<Payment> payments)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/FolioCalculator.java
  // TÌM HÀM   : calculate(Folio folio,List<FolioLineItem> items,List<Payment> payments)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public void setPayments(List<Payment> payments) {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPayments(List<Payment> payments) là setter cho payments.
    // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // QUAY VỀ FILE: src/java/com/grandhaven/util/FolioCalculator.java
    // TÌM HÀM : calculate
    // CẦN CHỈ: câu gọi setPayments và biến nhận/cấp giá trị payments.
    //
    // [M5 3 - GIẢI THÍCH CODE] Đưa danh sách giao dịch gắn với hồ sơ (payments) vào trường
    // this.payments của đối tượng hiện tại (danh sách giao dịch gắn với hồ sơ). this phân biệt
    // field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ Java; cần DAO mới ghi
    // database.
    //
    // --------------------------------------------------------------------------
    this.payments = payments;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setPayments. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
