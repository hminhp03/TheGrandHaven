/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/util/VnpayGateway.java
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
 * FILE       : src/java/com/grandhaven/util/VnpayGateway.java
 * VAI TRÒ    : Công cụ hỗ trợ tính tiền, cổng thanh toán hoặc báo cáo của Module 5.
 * BẮT ĐẦU    : Ctrl+F tìm isSandboxEndpoint; setting; createPaymentUrl.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.util để Java và NetBeans xác định tên
//   đầy đủ của lớp.
package com.grandhaven.util;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.net.URLEncoder để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.net.URLEncoder;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.net.URI để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.net.URI;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.net.URISyntaxException để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import java.net.URISyntaxException;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.nio.charset.StandardCharsets để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import java.nio.charset.StandardCharsets;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.security.MessageDigest để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import java.security.MessageDigest;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.ZoneId để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.time.ZoneId;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.ZonedDateTime để các dòng dưới dùng được kiểu hoặc thành
//   phần này.
import java.time.ZonedDateTime;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.time.format.DateTimeFormatter để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import java.time.format.DateTimeFormatter;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.Map để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.Map;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.TreeMap để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.util.TreeMap;

// [M5 3 - GIẢI THÍCH CODE] Nạp javax.crypto.Mac để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import javax.crypto.Mac;

// [M5 3 - GIẢI THÍCH CODE] Nạp javax.crypto.spec.SecretKeySpec để các dòng dưới dùng được kiểu hoặc
//   thành phần này.
import javax.crypto.spec.SecretKeySpec;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp VnpayGateway. extends hoặc implements, nếu có, xác định lớp
//   cha và hợp đồng của thành phần.
/**
 * VnpayGateway hỗ trợ tính toán, xuất báo cáo hoặc tích hợp thanh toán của Module 5.
 *
 * <p>Layer: Utility
 *
 * <p>Module: 2, 5
 *
 * <p>UC: UC07, UC22
 *
 * <p>BR: Data BR #14
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Tích hợp VNPay PAY 2.1.0 để tạo URL thanh toán và xác minh chữ ký callback cho booking/folio.
 * Layer: Utility — Module: 2, 5 — UC: UC07, UC22 — BR: Data BR #14
 *
 * @author Module 5 Team
 */
public final class VnpayGateway {
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: CREDIT_CARD_BANK_CODE mang giá trị
  //   CREDIT_CARD_BANK_CODE. Thứ tự này phải khớp lời gọi.
  public static final String CREDIT_CARD_BANK_CODE = "INTCARD";
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: QR_CODE_BANK_CODE mang giá trị
  //   QR_CODE_BANK_CODE. Thứ tự này phải khớp lời gọi.
  public static final String QR_CODE_BANK_CODE = "VNPAYQR";
  // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: GATEWAY_SELECTION_BANK_CODE mang giá trị
  //   GATEWAY_SELECTION_BANK_CODE. Thứ tự này phải khớp lời gọi. Để trống mã ngân hàng để VNPay
  //   hiển thị mọi phương thức được bật cho merchant.
  public static final String GATEWAY_SELECTION_BANK_CODE = "";

  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo VnpayGateway. Các tham số trong chữ ký là
  //   dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo VnpayGateway với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: VnpayGateway()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private VnpayGateway() {}

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm isSandboxEndpoint với phạm vi truy cập và kiểu trả về ghi
  //   trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Đọc trường sandboxEndpoint của đối tượng hiện tại.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Kiểm tra endpoint thanh toán có đúng môi trường Sandbox chính thức, không phải cổng production.
   *
   * @return sandboxEndpoint của đối tượng hiện tại
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: isSandboxEndpoint()
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/controller/checkout/VnpayReturnServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpaySandboxReturn(Map<String, String> params,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static boolean isSandboxEndpoint() {

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến endpoint kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị endpoint.
    String endpoint = System.getenv("VNPAY_PAYMENT_URL");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra endpoint chưa có dữ liệu (null) hoặc endpoint rỗng hoặc chỉ
    //   có khoảng trắng. Nếu đúng, trả true, tức điều kiện đúng rồi kết thúc hàm. Nếu sai, bỏ qua
    //   nhánh này và tiếp tục theo code bên dưới.
    if (endpoint == null || endpoint.isBlank()) return true;
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm isSandboxEndpoint. Nếu một lệnh trong nhóm ném
    //   ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành
    //   công thì đi tiếp sau try/catch.
    try {
      // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng URI và giữ ở biến uri. Các lệnh ngay sau điền dữ
      //   liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
      URI uri = new URI(endpoint);
      // [M5 3 - GIẢI THÍCH CODE] Em trả kết quả đọc từ getScheme cho tầng gọi. Đây là bước lấy dữ
      //   liệu từ đối tượng hiện tại để tiếp tục xử lý ở ngoài hàm.
      return "https".equalsIgnoreCase(uri.getScheme())

          // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
          //   đúng; nếu một vế sai thì nhóm AND không đạt.
          && "sandbox.vnpayment.vn".equalsIgnoreCase(uri.getHost())

          // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
          //   đúng; nếu một vế sai thì nhóm AND không đạt.
          && uri.getUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443)

          // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
          //   đúng; nếu một vế sai thì nhóm AND không đạt.
          && "/paymentv2/vpcpay.html".equals(uri.getPath());
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (URISyntaxException
    //   exception). Các lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra
    //   màn hình.
    } catch (URISyntaxException exception) {
      // [M5 3 - GIẢI THÍCH CODE] Em trả false cho tầng gọi để báo kết quả kiểm tra hoặc thao tác
      //   theo nhánh hiện tại.
      return false;
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm isSandboxEndpoint. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm setting với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước setting của VnpayGateway.
   *
   * @param name dữ liệu name dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: setting(String name)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : verify(Map<String, String> parameters)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private static String setting(String name) {

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến value kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị value.
    String value = System.getenv(name);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra value chưa có dữ liệu (null) hoặc value rỗng hoặc chỉ có
    //   khoảng trắng. Nếu đúng, dừng nhánh bằng IllegalStateException với thông báo "VNPay chưa
    //   được cấu hình đầy đủ.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (value == null || value.isBlank())
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "VNPay chưa
      //   được cấu hình đầy đủ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
      //   nhánh này không chạy.
      throw new IllegalStateException("VNPay chưa được cấu hình đầy đủ.");
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm. Trả value về tầng gọi rồi kết thúc hàm ở nhánh này.
    return value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setting. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm createPaymentUrl với phạm vi truy cập và kiểu trả về ghi
  //   trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Tạo URL có chữ ký cho lần thanh toán VNPay.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Tạo URL thanh toán VNPay với phương thức do VNPay tự chọn.
   *
   * @param reference mã tham chiếu của giao dịch
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @param ip dữ liệu ip dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: createPaymentUrl(String reference,BigDecimal amount,String ip)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static String createPaymentUrl(String reference, BigDecimal amount, String ip) {
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm createPaymentUrl bằng các đối số đang truyền. Xem chữ ký
    // cùng tên và phần truy vết hiện có để nối kết quả với bên gọi. Trả
    // createPaymentUrl(reference, amount, ip, GATEWAY_SELECTION_BANK_CODE) về tầng gọi rồi kết
    // thúc hàm ở nhánh này.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : VnpayGateway.java / createPaymentUrl()
    // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : startVnpayPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5
    // 3
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    return createPaymentUrl(reference, amount, ip, GATEWAY_SELECTION_BANK_CODE);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm createPaymentUrl. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo hàm createPaymentUrl với phạm vi truy
  //   cập và kiểu trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  //   Dòng 2 của khối code: Tiếp tục danh sách tham số: reference mang mã tham chiếu của lần giao
  //   dịch; amount mang số tiền của thao tác hoặc giao dịch đang xử lý; ip mang giá trị ip;
  //   bankCode mang giá trị bankCode. Thứ tự này phải khớp lời gọi.
  /**
   * Tạo URL có chữ ký cho lần thanh toán VNPay.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Tạo URL thanh toán cho một kênh VNPay được hỗ trợ.
   *
   * @param reference mã tham chiếu của giao dịch
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @param ip dữ liệu ip dùng trong bước xử lý này
   * @param bankCode mã kênh ngân hàng của VNPay
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static String createPaymentUrl(

      String reference, BigDecimal amount, String ip, String bankCode) {
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm createPaymentUrl bằng các đối số đang truyền. Xem chữ ký
    // cùng tên và phần truy vết hiện có để nối kết quả với bên gọi. Trả
    // createPaymentUrl(reference, amount, ip, bankCode, "Checkout folio " + reference) về tầng
    // gọi rồi kết thúc hàm ở nhánh này.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : VnpayGateway.java / createPaymentUrl()
    // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : startVnpayPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5
    // 3
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    return createPaymentUrl(reference, amount, ip, bankCode, "Checkout folio " + reference);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm createPaymentUrl. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo hàm createPaymentUrl với phạm vi truy
  //   cập và kiểu trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  //   Dòng 2 của khối code: Tiếp tục danh sách tham số: reference mang mã tham chiếu của lần giao
  //   dịch; amount mang số tiền của thao tác hoặc giao dịch đang xử lý; ip mang giá trị ip;
  //   bankCode mang giá trị bankCode; orderInfo mang giá trị orderInfo. Thứ tự này phải khớp lời
  //   gọi.
  /**
   * Tạo URL có chữ ký cho lần thanh toán VNPay.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Tạo URL thanh toán đã ký kèm mô tả đơn hàng do nơi gọi cung cấp.
   *
   * @param reference mã tham chiếu của giao dịch
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @param ip dữ liệu ip dùng trong bước xử lý này
   * @param bankCode mã kênh ngân hàng của VNPay
   * @param orderInfo dữ liệu orderInfo dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static String createPaymentUrl(

      String reference, BigDecimal amount, String ip, String bankCode, String orderInfo) {
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm createPaymentUrl bằng các đối số đang truyền. Xem chữ ký
    // cùng tên và phần truy vết hiện có để nối kết quả với bên gọi. Trả
    // createPaymentUrl(reference, amount, ip, bankCode, orderInfo, null) về tầng gọi rồi kết thúc
    // hàm ở nhánh này.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : VnpayGateway.java / createPaymentUrl()
    // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : startVnpayPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5
    // 3
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    return createPaymentUrl(reference, amount, ip, bankCode, orderInfo, null);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm createPaymentUrl. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Khai báo hàm createPaymentUrl với phạm vi truy
  //   cập và kiểu trả về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  //   Dòng 2 của khối code: Tiếp tục danh sách tham số: reference mang mã tham chiếu của lần giao
  //   dịch; amount mang số tiền của thao tác hoặc giao dịch đang xử lý; ip mang giá trị ip;
  //   bankCode mang giá trị bankCode; orderInfo mang giá trị orderInfo. Thứ tự này phải khớp lời
  //   gọi. Dòng 3 của khối code: Tiếp tục danh sách tham số: contextPath mang giá trị contextPath.
  //   Thứ tự này phải khớp lời gọi.
  /**
   * Tạo URL có chữ ký cho lần thanh toán VNPay.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Tạo URL thanh toán có chữ ký, dùng origin đã cấu hình và context triển khai thực tế.
   *
   * @param reference mã tham chiếu của giao dịch
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @param ip dữ liệu ip dùng trong bước xử lý này
   * @param bankCode mã kênh ngân hàng của VNPay
   * @param orderInfo dữ liệu orderInfo dùng trong bước xử lý này
   * @param contextPath dữ liệu contextPath dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : setting(String name)
  // TÌM HÀM   : returnUrlForContext(String configuredUrl,String contextPath)
  // TÌM HÀM   : canonical(Map<String, String> parameters)
  // TÌM HÀM   : sign(String text,String secret)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static String createPaymentUrl(

      String reference, BigDecimal amount, String ip, String bankCode, String orderInfo,

      String contextPath) {
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến selectedBankCode kiểu String rồi nhận giá trị từ biểu
    // thức bên phải. Biến giữ giá trị selectedBankCode.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : VnpayGateway.java / createPaymentUrl()
    // MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM    : startVnpayPayment
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5
    // 3
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    String selectedBankCode = bankCode == null ? GATEWAY_SELECTION_BANK_CODE : bankCode.trim();
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện selectedBankCode rỗng và không thỏa
    //   điều kiện selectedBankCode bằng CREDIT_CARD_BANK_CODE và không thỏa điều kiện
    //   selectedBankCode bằng QR_CODE_BANK_CODE. Nếu đúng, dừng nhánh bằng IllegalArgumentException
    //   với thông báo "Kênh thanh toán VNPay không hợp lệ.". Nếu sai, bỏ qua nhánh này và tiếp tục
    //   theo code bên dưới.
    if (!selectedBankCode.isEmpty()

        // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
        //   đúng; nếu một vế sai thì nhóm AND không đạt.
        && !CREDIT_CARD_BANK_CODE.equals(selectedBankCode)

        // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải cùng
        //   đúng; nếu một vế sai thì nhóm AND không đạt.
        && !QR_CODE_BANK_CODE.equals(selectedBankCode))
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Kênh thanh
      // toán VNPay không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
      // nhánh này không chạy.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
      // HÀM HIỆN TẠI: createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
      // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
      // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
      // TÌM HÀM   : setting(String name)
      // TÌM HÀM   : returnUrlForContext(String configuredUrl,String contextPath)
      // TÌM HÀM   : canonical(Map<String, String> parameters)
      // TÌM HÀM   : sign(String text,String secret)
      // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
      // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh khác.
      // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
      //
      // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
      // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
      //
      // LƯU Ý      : Hàm gọi phía ngoài nhận lỗi để phản hồi hoặc rollback transaction.
      //
      // --------------------------------------------------------------------------
      throw new IllegalArgumentException("Kênh thanh toán VNPay không hợp lệ.");
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng TreeMap<> và giữ ở biến params. Các lệnh ngay sau
    //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    Map<String, String> params = new TreeMap<>();
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến now kiểu ZonedDateTime rồi nhận giá trị từ biểu thức
    //   bên phải. Biến giữ thời điểm hiện tại theo múi giờ được cấu hình.
    ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến format kiểu DateTimeFormatter rồi nhận giá trị từ biểu
    //   thức bên phải. Biến giữ định dạng đầu ra, xlsx chọn tải Excel.
    DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_Version", "2.1.0");
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_Command", "pay");
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_TmnCode", setting("VNPAY_TMN_CODE"));
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_Amount", amount.movePointRight(2).toBigIntegerExact().toString());
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_CurrCode", "VND");
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_TxnRef", reference);
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_OrderInfo", orderInfo);
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_OrderType", "other");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện selectedBankCode rỗng.  Nếu sai, bỏ
    //   qua nhánh này và tiếp tục theo code bên dưới.
    if (!selectedBankCode.isEmpty()) params.put("vnp_BankCode", selectedBankCode);
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_Locale", "vn");
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_IpAddr", ip);
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_CreateDate", now.format(format));
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_ExpireDate", now.plusMinutes(15).format(format));
    // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên params với các đối số của dòng này; kết quả hoặc tác
    //   động được dùng theo câu lệnh bao quanh. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều
    //   kiện lọc trên tập kết quả.
    params.put("vnp_ReturnUrl", returnUrlForContext(setting("VNPAY_RETURN_URL"), contextPath));

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến query kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị query.
    String query = canonical(params);

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến endpoint kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị endpoint.
    String endpoint = System.getenv("VNPAY_PAYMENT_URL");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra endpoint chưa có dữ liệu (null) hoặc endpoint rỗng hoặc chỉ
    //   có khoảng trắng.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (endpoint == null || endpoint.isBlank())
      // [M5 3 - GIẢI THÍCH CODE] Cập nhật endpoint bằng giá trị hoặc biểu thức bên phải để dùng ở
      //   bước sau.
      endpoint = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện endpoint.startsWith("https://"). Nếu
    //   đúng, dừng nhánh bằng IllegalStateException với thông báo "VNPay URL phải dùng HTTPS.". Nếu
    //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (!endpoint.startsWith("https://"))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "VNPay URL
      //   phải dùng HTTPS.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong nhánh
      //   này không chạy.
      throw new IllegalStateException("VNPay URL phải dùng HTTPS.");
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm sign bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi. Trả endpoint + "?" + query +
    //   "&vnp_SecureHash=" + sign(query, setting("VNPAY_HASH_SECRET")) về tầng gọi rồi kết thúc hàm
    //   ở nhánh này.
    return endpoint + "?" + query + "&vnp_SecureHash=" + sign(query, setting("VNPAY_HASH_SECRET"));
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm createPaymentUrl. Kết quả hoặc ngoại lệ của lần gọi
  //   đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm returnUrlForContext với phạm vi truy cập và kiểu trả về
  //   ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước returnUrlForContext của VnpayGateway.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Giữ host callback đã cấu hình của merchant và điều chỉnh path theo context ứng dụng hiện tại.
   *
   * @param configuredUrl dữ liệu configuredUrl dùng trong bước xử lý này
   * @param contextPath dữ liệu contextPath dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: returnUrlForContext(String configuredUrl,String contextPath)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static String returnUrlForContext(String configuredUrl, String contextPath) {
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm returnUrlForContext. Nếu một lệnh trong nhóm
    //   ném ngoại lệ, Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới;
    //   thành công thì đi tiếp sau try/catch.
    try {
      // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng URI và giữ ở biến configured. Các lệnh ngay sau
      //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
      URI configured = new URI(configuredUrl.trim());
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện giá trị scheme đọc từ configured
      //   bằng getScheme() bằng giá trị cố định "http" và không thỏa điều kiện giá trị scheme đọc
      //   từ configured bằng getScheme() bằng giá trị cố định "https" hoặc giá trị host đọc từ
      //   configured bằng getHost() chưa có dữ liệu (null) hoặc giá trị userInfo đọc từ configured
      //   bằng getUserInfo() đã có dữ liệu (khác null) hoặc giá trị query đọc từ configured bằng
      //   getQuery() đã có dữ liệu (khác null) hoặc giá trị fragment đọc từ configured bằng
      //   getFragment() đã có dữ liệu (khác null). Nếu đúng, dừng nhánh bằng
      //   IllegalArgumentException với thông báo "Invalid return URL". Nếu sai, bỏ qua nhánh này và
      //   tiếp tục theo code bên dưới.
      if ((!"http".equalsIgnoreCase(configured.getScheme())

              // [M5 3 - GIẢI THÍCH CODE] Thêm điều kiện AND. Vế này và các vế AND liên quan phải
              //   cùng đúng; nếu một vế sai thì nhóm AND không đạt.
              && !"https".equalsIgnoreCase(configured.getScheme()))

          // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
          //   đúng; nhánh if phía trên xử lý kết quả đó.
          || configured.getHost() == null || configured.getUserInfo() != null

          // [M5 3 - GIẢI THÍCH CODE] Thêm trường hợp OR. Chỉ cần một vế OR đúng là nhóm điều kiện
          //   đúng; nhánh if phía trên xử lý kết quả đó.
          || configured.getQuery() != null || configured.getFragment() != null) {
        // --------------------------------------------------------------------------
        // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Invalid
        // return URL". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong nhánh này
        // không chạy.
        //
        // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
        //
        // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
        // HÀM HIỆN TẠI: returnUrlForContext(String configuredUrl,String contextPath)
        // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
        // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
        // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
        // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
        //
        // LƯU Ý      : Hàm gọi phía ngoài nhận lỗi để phản hồi hoặc rollback transaction. Em dừng
        // nhánh xử lý bằng ngoại lệ với thông báo “Invalid return URL”. Hàm gọi phía
        // ngoài nhận lỗi để phản hồi hoặc rollback transaction.
        //
        // --------------------------------------------------------------------------
        throw new IllegalArgumentException("Invalid return URL");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra contextPath chưa có dữ liệu (null). Nếu đúng, trả
      //   configured.toASCIIString() rồi kết thúc hàm. Nếu sai, bỏ qua nhánh này và tiếp tục theo
      //   code bên dưới.
      if (contextPath == null) return configured.toASCIIString();
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện contextPath khớp mẫu định dạng được
      //   ghi trong matches. Nếu đúng, dừng nhánh bằng IllegalArgumentException với thông báo
      //   "Invalid application context". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
      if (!contextPath.matches("(?:/[A-Za-z0-9._~-]+)*")) {
        // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Invalid
        //   application context". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
        //   nhánh này không chạy.
        throw new IllegalArgumentException("Invalid application context");
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Em trả kết quả đọc từ getScheme cho tầng gọi. Đây là bước lấy dữ
      //   liệu từ đối tượng hiện tại để tiếp tục xử lý ở ngoài hàm.
      return new URI(configured.getScheme(), null, configured.getHost(), configured.getPort(),
          // [M5 3 - GIẢI THÍCH CODE] Gọi hàm toASCIIString bằng các đối số đang truyền. Xem chữ ký
          //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
          contextPath + "/payments/vnpay/return", null, null).toASCIIString();
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi điều kiện hoặc trạng thái nghiệp vụ tại catch (URISyntaxException |
    //   IllegalArgumentException exception). Các lệnh trong khối này quyết định rollback, trả mã
    //   HTTP hoặc đưa thông báo ra màn hình.
    } catch (URISyntaxException | IllegalArgumentException exception) {
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "URL quay về
      //   VNPay không hợp lệ. Kiểm tra VNPAY_RETURN_URL.". Tầng gọi bắt ngoại lệ để trả lỗi; các
      //   câu lệnh sau throw trong nhánh này không chạy.
      throw new IllegalStateException("URL quay về VNPay không hợp lệ. Kiểm tra VNPAY_RETURN_URL.",
          // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số
          //   phải khớp thứ tự tham số trong chữ ký hàm.
          exception);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm returnUrlForContext. Kết quả hoặc ngoại lệ của lần
  //   gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm verify với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Kiểm tra merchant và chữ ký dữ liệu cổng thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Xác minh chữ ký callback bằng cấu hình merchant hiện tại.
   *
   * @param parameters các tham số cần ký hoặc xác minh
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: verify(Map<String, String> parameters)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : verify(Map<String, String> parameters,String merchant,String secret)
  // TÌM HÀM   : setting(String name)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpaySandboxReturn(Map<String, String> params,int accountId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static boolean verify(Map<String, String> parameters) {
    // [M5 3 - GIẢI THÍCH CODE] Gọi hàm verify bằng các đối số đang truyền. Xem chữ ký cùng tên và
    //   phần truy vết hiện có để nối kết quả với bên gọi. UC22: Xác minh callback bằng mã merchant
    //   và khóa ký cấu hình ở server. Kết quả được dùng trước khi cập nhật thanh toán.
    return verify(parameters, setting("VNPAY_TMN_CODE"), setting("VNPAY_HASH_SECRET"));
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm verify. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm verify với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Kiểm tra merchant và chữ ký dữ liệu cổng thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Xác minh chữ ký callback với mã merchant và secret được truyền vào.
   *
   *
   * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
   * ĐANG XEM   : VnpayGateway.java / verify()
   * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
   * TÌM HÀM    : handleVnpayNotification
   * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
   * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
   * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
   *
   * @param parameters các tham số cần ký hoặc xác minh
   * @param merchant dữ liệu merchant dùng trong bước xử lý này
   * @param secret dữ liệu secret dùng trong bước xử lý này
   * @return kết quả kiểm tra hoặc thao tác theo điều kiện trong hàm
   */
  public static boolean verify(Map<String, String> parameters, String merchant, String secret) {
    // [M5 2 - LUỒNG PHỤ]
    //   UC22: Validate — Mã merchant trong kết quả phải trùng cấu hình hệ thống. Khác nhau thì
    //   verify trả false; CheckoutServiceImpl.handleVnpayNotification trả mã 97 hoặc
    //   handleVnpaySandboxReturn báo lỗi chữ ký. Bước này chạy trước cập nhật kết quả giao dịch.
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện parameters.get("vnp_TmnCode") bằng
    //   merchant. Nếu đúng, trả false, tức điều kiện sai rồi kết thúc hàm. Nếu sai, bỏ qua nhánh
    //   này và tiếp tục theo code bên dưới.
    if (!merchant.equals(parameters.get("vnp_TmnCode"))) return false;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến actual kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị actual. UC22: Lấy chữ ký do VNPay gửi, rồi loại trường chữ ký khỏi
    //   dữ liệu đầu vào trước khi tự tính chữ ký đối chiếu.
    String actual = parameters.get("vnp_SecureHash");
    // [M5 2 - LUỒNG PHỤ]
    //   UC22: Validate — SecureHash phải tồn tại và là chuỗi hex đúng 128 ký tự theo biểu thức này.
    //   Sau kiểm tra định dạng, hàm còn tính lại chữ ký từ dữ liệu đã chuẩn hóa và so sánh. Đúng
    //   định dạng mới chỉ là điều kiện đầu tiên; kết quả xác minh được Service dùng để quyết định
    //   nhận callback.
    //
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra actual chưa có dữ liệu (null) hoặc không thỏa điều kiện
    //   actual khớp mẫu định dạng được ghi trong matches. Nếu đúng, trả false, tức điều kiện sai
    //   rồi kết thúc hàm. Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (actual == null || !actual.matches("[a-fA-F0-9]{128}")) return false;
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng TreeMap<> và giữ ở biến signed. Các lệnh ngay sau
    //   điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    Map<String, String> signed = new TreeMap<>(parameters);
    // [M5 3 - GIẢI THÍCH CODE] Gọi remove() trên signed với các đối số của dòng này; kết quả hoặc
    //   tác động được dùng theo câu lệnh bao quanh.
    signed.remove("vnp_SecureHash");
    // [M5 3 - GIẢI THÍCH CODE] Gọi remove() trên signed với các đối số của dòng này; kết quả hoặc
    //   tác động được dùng theo câu lệnh bao quanh.
    signed.remove("vnp_SecureHashType");

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến expected kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ số tiền kỳ vọng để so với kết quả đã xác minh.
    String expected = sign(canonical(signed), secret);
    // [M5 3 - GIẢI THÍCH CODE] Gọi isEqual() trên MessageDigest với các đối số của dòng này; kết
    //   quả hoặc tác động được dùng theo câu lệnh bao quanh. Trả MessageDigest.isEqual( về tầng gọi
    //   rồi kết thúc hàm ở nhánh này.
    return MessageDigest.isEqual(
        // [M5 3 - GIẢI THÍCH CODE] Gọi getBytes() trên expected với các đối số của dòng này; kết
        //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
        expected.getBytes(StandardCharsets.US_ASCII),
        // [M5 3 - GIẢI THÍCH CODE] Gọi toLowerCase() trên actual với các đối số của dòng này; kết
        //   quả hoặc tác động được dùng theo câu lệnh bao quanh.
        actual.toLowerCase(java.util.Locale.ROOT).getBytes(StandardCharsets.US_ASCII));
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm verify. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm canonical với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước canonical của VnpayGateway.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Sắp xếp và mã hóa tham số thành chuỗi chuẩn để ký/xác minh.
   *
   * @param parameters các tham số cần ký hoặc xác minh
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: canonical(Map<String, String> parameters)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : verify(Map<String, String> parameters,String merchant,String secret)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static String canonical(Map<String, String> parameters) {
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng StringBuilder và giữ ở biến query. Các lệnh ngay
    //   sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    StringBuilder query = new StringBuilder();
    // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến vòng
    //   lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt dữ liệu theo điều kiện lặp. Thân
    //   vòng lặp xử lý từng phần tử hoặc dòng.
    for (Map.Entry<String, String> e : new TreeMap<>(parameters).entrySet()) {
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra giá trị value đọc từ e bằng getValue() chưa có dữ liệu
      //   (null) hoặc giá trị value đọc từ e bằng getValue() rỗng. Nếu đúng, bỏ qua phần còn lại
      //   của lượt lặp và đọc phần tử kế tiếp. Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
      //   dưới.
      if (e.getValue() == null || e.getValue().isEmpty()) continue;
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra query.length() lớn hơn 0.  Nếu sai, bỏ qua nhánh này và
      //   tiếp tục theo code bên dưới.
      if (query.length() > 0) query.append('&');
      // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải
      //   khớp thứ tự tham số trong chữ ký hàm.
      query
          // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng append() trên kết quả phần
          //   biểu thức phía trước.
          .append(URLEncoder.encode(e.getKey(), StandardCharsets.US_ASCII))
          // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng append() trên kết quả phần
          //   biểu thức phía trước.
          .append('=')
          // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng append() trên kết quả phần
          //   biểu thức phía trước.
          .append(URLEncoder.encode(e.getValue(), StandardCharsets.US_ASCII));
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
    // [M5 3 - GIẢI THÍCH CODE] Gọi toString() trên query với các đối số của dòng này; kết quả hoặc
    //   tác động được dùng theo câu lệnh bao quanh. Trả query.toString() về tầng gọi rồi kết thúc
    //   hàm ở nhánh này.
    return query.toString();
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm canonical. Kết quả hoặc ngoại lệ của lần gọi đã
  //   được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm sign với phạm vi truy cập và kiểu trả về ghi trong dòng.
  //   Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Tạo chữ ký HMAC cho dữ liệu thanh toán.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Tạo chữ ký HMAC-SHA512 cho chuỗi tham số.
   *
   * @param text nội dung cần kiểm tra hoặc ký theo chức năng của hàm
   * @param secret dữ liệu secret dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
  // HÀM HIỆN TẠI: sign(String text,String secret)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
  // TÌM HÀM   : verify(Map<String, String> parameters,String merchant,String secret)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static String sign(String text, String secret) {
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm sign. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {
      // [M5 3 - GIẢI THÍCH CODE] Khai báo biến mac kiểu Mac rồi nhận giá trị từ biểu thức bên phải.
      //   Biến giữ giá trị mac.
      Mac mac = Mac.getInstance("HmacSHA512");
      // [M5 3 - GIẢI THÍCH CODE] Gọi init() trên mac với các đối số của dòng này; kết quả hoặc tác
      //   động được dùng theo câu lệnh bao quanh.
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
      // [M5 3 - GIẢI THÍCH CODE] Em trả kết quả đọc từ getBytes cho tầng gọi. Đây là bước lấy dữ
      //   liệu từ đối tượng hiện tại để tiếp tục xử lý ở ngoài hàm.
      return java.util.HexFormat.of().formatHex(mac.doFinal(text.getBytes(StandardCharsets.UTF_8)));
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi quyền truy cập tại catch (java.security.GeneralSecurityException e). Các
    //   lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (java.security.GeneralSecurityException e) {
      // --------------------------------------------------------------------------
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Không thể xác
      // thực chữ ký thanh toán.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong
      // nhánh này không chạy.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM  : src/java/com/grandhaven/util/VnpayGateway.java
      // HÀM HIỆN TẠI: sign(String text,String secret)
      // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
      // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
      // TÌM HÀM   : createPaymentUrl(String reference,BigDecimal amount,String ip,String bankCode,String orderInfo,String contextPath)
      // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
      //
      // QUAY FILE   : src/java/com/grandhaven/util/VnpayGateway.java
      // TÌM HÀM   : verify(Map<String, String> parameters,String merchant,String secret)
      // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
      //
      // LƯU Ý      : Hàm gọi phía ngoài nhận lỗi để phản hồi hoặc rollback transaction.
      //
      // --------------------------------------------------------------------------
      throw new IllegalStateException("Không thể xác thực chữ ký thanh toán.", e);
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc.
    }
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm sign. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
