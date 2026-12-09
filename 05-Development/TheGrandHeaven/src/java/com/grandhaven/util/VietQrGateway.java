/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/util/VietQrGateway.java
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
 * FILE       : src/java/com/grandhaven/util/VietQrGateway.java
 * VAI TRÒ    : Công cụ hỗ trợ tính tiền, cổng thanh toán hoặc báo cáo của Module 5.
 * BẮT ĐẦU    : Ctrl+F tìm create; setting; encode.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.util để Java và NetBeans xác định tên
//   đầy đủ của lớp.
package com.grandhaven.util;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.dto.response.VietQrTransferResponse để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.dto.response.VietQrTransferResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.net.URLEncoder để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.net.URLEncoder;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.nio.charset.StandardCharsets để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import java.nio.charset.StandardCharsets;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp VietQrGateway. extends hoặc implements, nếu có, xác định
//   lớp cha và hợp đồng của thành phần.
/**
 * VietQrGateway hỗ trợ tính toán, xuất báo cáo hoặc tích hợp thanh toán của Module 5.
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
 * Tạo URL ảnh VietQR động từ thông tin tài khoản nhận được cấu hình khi triển khai.
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Bảo mật: thông tin người nhận lấy từ biến môi trường triển khai, không lưu trong mã nguồn.
 *
 * @author Module 5 Team
 */
public final class VietQrGateway {
  // [M5 3 - GIẢI THÍCH CODE] Khai báo constructor để tạo VietQrGateway. Các tham số trong chữ ký là
  //   dữ liệu bên gọi truyền vào.
  /**
   * Khởi tạo VietQrGateway với cấu hình hoặc các thành phần được truyền vào.
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VietQrGateway.java
  // HÀM HIỆN TẠI: VietQrGateway()
  // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự động
  // phía sau.
  // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
  // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
  // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private VietQrGateway() {}

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm create với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước create của VietQrGateway.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Tạo dữ liệu QR với số tiền VND chính xác và nội dung chuyển khoản riêng cho giao dịch.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Tạo dữ liệu hiển thị ảnh VietQR từ cấu hình tài khoản, số tiền và mã giao dịch. Xác nhận
   * đã nhận tiền diễn ra ở bước riêng.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * UC22: Tạo dữ liệu QR cho reference và số tiền quyết toán. Dữ liệu được forward vào vietqr.jsp
   * để khách nhìn và quét mã.
   *
   * @param reference mã tham chiếu của giao dịch
   * @param amount số tiền của thao tác hoặc giao dịch đang xử lý
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VietQrGateway.java
  // HÀM HIỆN TẠI: create(String reference,BigDecimal amount)
  // ĐI TIẾP   : Theo đúng câu lệnh của nhánh đang demo; các mục dưới không bắt buộc chạy hết.
  // BƯỚC 1 / MỞ FILE: src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : setting(String key,String pattern)
  // TÌM HÀM   : encode(String value)
  // CẦN CHỈ   : Đặt con trỏ tại lời gọi thật trong hàm hiện tại, rồi mở khai báo cùng tên/tham số.
  // ĐỌC XONG  : Quay lại hàm hiện tại, tiếp tục câu lệnh sau lời gọi; không tự chuyển sang nhánh
  // khác.
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  //
  // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
  // TÌM HÀM   : startVietQrTransfer(PaymentRequest request,int roomBookingId)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  public static VietQrTransferResponse create(String reference, BigDecimal amount) {
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra mã tham chiếu cần đối chiếu (reference) chưa có dữ liệu
    //   (null) hoặc không thỏa điều kiện mã tham chiếu cần đối chiếu (reference) khớp mẫu định dạng
    //   được ghi trong matches. Nếu đúng, dừng nhánh bằng IllegalArgumentException với thông báo
    //   "Mã QR chuyển khoản không hợp lệ.". Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên
    //   dưới.
    if (reference == null || !reference.matches("VQR[0-9]+R[0-9]+X(?:[a-f0-9]{15,24}|[a-f0-9]{32})"))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Mã QR
      //   chuyển khoản không hợp lệ.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
      //   trong nhánh này không chạy.
      throw new IllegalArgumentException("Mã QR chuyển khoản không hợp lệ.");
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra số tiền (amount) chưa có dữ liệu (null) hoặc dấu của số
    //   tiền (amount) (-1 âm, 0 bằng 0, 1 dương) không vượt quá 0 hoặc số chữ số sau dấu thập phân
    //   của amount.stripTrailingZeros() lớn hơn 0. Nếu đúng, dừng nhánh bằng
    //   IllegalArgumentException với thông báo "Số tiền QR phải là số nguyên dương theo VND.". Nếu
    //   sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
    if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 0)
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalArgumentException với thông báo "Số tiền QR
      //   phải là số nguyên dương theo VND.". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau
      //   throw trong nhánh này không chạy.
      throw new IllegalArgumentException("Số tiền QR phải là số nguyên dương theo VND.");

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến bank kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị bank.
    String bank = setting("VIETQR_BANK_CODE", "[A-Za-z0-9]{2,20}");

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến account kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị account.
    String account = setting("VIETQR_ACCOUNT_NUMBER", "[0-9]{6,30}");

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến owner kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị owner.
    String owner = setting("VIETQR_ACCOUNT_NAME", "[\\p{L} .'-]{2,120}");
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng VietQrTransferResponse và giữ ở biến result. Các
    //   lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    VietQrTransferResponse result = new VietQrTransferResponse();
    // [M5 3 - GIẢI THÍCH CODE] Gán mã tham chiếu cần đối chiếu (reference) vào mã tham chiếu cần
    //   đối chiếu của đối tượng result qua setReference. Giá trị này được các bước sau đọc lại qua
    //   getter; setter chưa tự lưu SQL hay chuyển trang.
    result.setReference(reference);
    // [M5 3 - GIẢI THÍCH CODE] Gán bank vào mã kênh thanh toán VNPay của đối tượng result qua
    //   setBankCode. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay
    //   chuyển trang.
    result.setBankCode(bank);
    // [M5 3 - GIẢI THÍCH CODE] Gán account vào giá trị accountNumber của đối tượng result qua
    //   setAccountNumber. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    result.setAccountNumber(account);
    // [M5 3 - GIẢI THÍCH CODE] Gán owner vào giá trị accountName của đối tượng result qua
    //   setAccountName. Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL
    //   hay chuyển trang.
    result.setAccountName(owner);
    // [M5 3 - GIẢI THÍCH CODE] Gán số tiền (amount) vào số tiền của đối tượng result qua setAmount.
    //   Giá trị này được các bước sau đọc lại qua getter; setter chưa tự lưu SQL hay chuyển trang.
    result.setAmount(amount);
    // [M5 3 - GIẢI THÍCH CODE] Gán "https://img.vietqr.io/image/" + bank + "-" + account +
    //   "-compact2.png?amount=" + amount.toBigIntegerExact() + "&addInfo=" + encode(reference) +
    //   "&accountName=" + encode(owner) vào địa chỉ ảnh QR để trang thanh toán hiển thị của đối
    //   tượng result qua setImageUrl. Giá trị này được các bước sau đọc lại qua getter; setter chưa
    //   tự lưu SQL hay chuyển trang.
    result.setImageUrl(
        // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức đang
        //   viết nhiều dòng; dấu cộng nối với phần trước.
        "https://img.vietqr.io/image/"
            // [M5 3 - GIẢI THÍCH CODE] Gọi toBigIntegerExact() trên amount với các đối số của dòng
            //   này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
            + bank + "-" + account + "-compact2.png?amount=" + amount.toBigIntegerExact()
            // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
            //   đang viết nhiều dòng; dấu cộng nối với phần trước.
            + "&addInfo=" + encode(reference) + "&accountName=" + encode(owner));
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm. Trả result về tầng gọi rồi kết thúc hàm ở nhánh này.
    return result;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm create. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm setting với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước setting của VietQrGateway.
   *
   *
   * <p>[M5 1 - LUỒNG CHÍNH]
   * Đọc và kiểm tra biến môi trường bắt buộc, chỉ được cấu hình khi triển khai.
   *
   * @param key dữ liệu key dùng trong bước xử lý này
   * @param pattern dữ liệu pattern dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VietQrGateway.java
  // HÀM HIỆN TẠI: setting(String key,String pattern)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private static String setting(String key, String pattern) {

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến value kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị value.
    String value = System.getenv(key);
    // [M5 3 - GIẢI THÍCH CODE] Kiểm tra value chưa có dữ liệu (null) hoặc không thỏa điều kiện
    //   value khớp mẫu định dạng được ghi trong matches. Nếu đúng, dừng nhánh bằng
    //   IllegalStateException với thông báo "Thiếu hoặc sai cấu hình ". Nếu sai, bỏ qua nhánh này
    //   và tiếp tục theo code bên dưới.
    if (value == null || !value.matches(pattern))
      // [M5 3 - GIẢI THÍCH CODE] dừng nhánh bằng IllegalStateException với thông báo "Thiếu hoặc
      //   sai cấu hình ". Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw trong nhánh này
      //   không chạy.
      throw new IllegalStateException("Thiếu hoặc sai cấu hình " + key + ".");
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm. Trả value về tầng gọi rồi kết thúc hàm ở nhánh này.
    return value;
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setting. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }

  // [M5 3 - GIẢI THÍCH CODE] Khai báo hàm encode với phạm vi truy cập và kiểu trả về ghi trong
  //   dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào.
  /**
   * Thực hiện bước encode của VietQrGateway.
   *
   * @param value dữ liệu value dùng trong bước xử lý này
   * @return dữ liệu hoặc kết quả chuyển cho bước gọi
   */
  // --------------------------------------------------------------------------
  // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
  //
  // ĐANG XEM  : src/java/com/grandhaven/util/VietQrGateway.java
  // HÀM HIỆN TẠI: encode(String value)
  // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
  // QUAY FILE   : src/java/com/grandhaven/util/VietQrGateway.java
  // TÌM HÀM   : create(String reference,BigDecimal amount)
  // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
  //
  // --------------------------------------------------------------------------
  private static String encode(String value) {
    // [M5 3 - GIẢI THÍCH CODE] Gọi encode() trên URLEncoder với các đối số của dòng này; kết quả
    //   hoặc tác động được dùng theo câu lệnh bao quanh. Trả URLEncoder.encode(value,
    //   StandardCharsets.UTF_8) về tầng gọi rồi kết thúc hàm ở nhánh này.
    return URLEncoder.encode(value, StandardCharsets.UTF_8);
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm encode. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
