/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/controller/checkout/VnpayNotificationServlet.java
 * VAI TRÒ: Servlet nhận HTTP, gọi Service, setAttribute và forward/redirect.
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
 * FILE       : src/java/com/grandhaven/controller/checkout/VnpayNotificationServlet.java
 * VAI TRÒ    : Servlet nhận request, gọi Service và chọn trang hoặc chuyển hướng.
 * BẮT ĐẦU    : Ctrl+F tìm doGet.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.controller.checkout để Java và
//   NetBeans xác định tên đầy đủ của lớp.
package com.grandhaven.controller.checkout;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.CheckoutService để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.service.CheckoutService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.PaymentService để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import com.grandhaven.service.PaymentService;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.impl.CheckoutServiceImpl để các dòng dưới
//   dùng được kiểu hoặc thành phần này.
import com.grandhaven.service.impl.CheckoutServiceImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp com.grandhaven.service.impl.PaymentServiceImpl để các dòng dưới dùng
//   được kiểu hoặc thành phần này.
import com.grandhaven.service.impl.PaymentServiceImpl;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.annotation.WebServlet để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import jakarta.servlet.annotation.WebServlet;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.http.HttpServlet để các dòng dưới dùng được kiểu
//   hoặc thành phần này.
import jakarta.servlet.http.HttpServlet;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.http.HttpServletRequest để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import jakarta.servlet.http.HttpServletRequest;

// [M5 3 - GIẢI THÍCH CODE] Nạp jakarta.servlet.http.HttpServletResponse để các dòng dưới dùng được
//   kiểu hoặc thành phần này.
import jakarta.servlet.http.HttpServletResponse;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.io.IOException để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.io.IOException;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.Map để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.Map;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.TreeMap để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.util.TreeMap;

// [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đăng ký Servlet với container; các URL trong
//   annotation quyết định nơi nhận request. Dòng 2 của khối code: Khai báo lớp
//   VnpayNotificationServlet. extends hoặc implements, nếu có, xác định lớp cha và hợp đồng của
//   thành phần.
/**
 * VnpayNotificationServlet điều phối request, dữ liệu và trang kết quả của Module 5.
 *
 * <p>Layer: Controller
 *
 * <p>Module: 5
 *
 * <p>UC: UC22
 *
 * <p>BR: BR-02
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : VnpayNotificationServlet.java
 * MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
 * TÌM HÀM    : handleVnpayNotification
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author Module 5 Team
 */
@WebServlet("/payments/vnpay/ipn")

public class VnpayNotificationServlet extends HttpServlet {
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng CheckoutServiceImpl và giữ ở biến service. Các lệnh
  //   ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại. UC22: Endpoint nhận
  //   IPN từ VNPay và chuyển tham số xuống CheckoutServiceImpl.handleVnpayNotification. Chỉ lời gọi
  //   Service rồi phần dựng mã phản hồi cho cổng. Để giải thích số tiền và trạng thái được kiểm tra
  //   ở đâu, mở handler trong Service.
  private final CheckoutService service = new CheckoutServiceImpl();
  // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng PaymentServiceImpl và giữ ở biến
  //   bookingPaymentService. Các lệnh ngay sau điền dữ liệu hoặc dùng đối tượng này trong bước xử
  //   lý hiện tại.
  private final PaymentService bookingPaymentService = new PaymentServiceImpl();

  // [M5 3 - GIẢI THÍCH CODE] Dòng 1 của khối code: Đánh dấu hàm thực hiện hoặc ghi đè hợp đồng của
  //   interface/lớp cha. Dòng 2 của khối code: Khai báo hàm doGet với phạm vi truy cập và kiểu trả
  //   về ghi trong dòng. Các tham số trong chữ ký là dữ liệu bên gọi truyền vào. Dòng 3 của khối
  //   code: Khai báo kiểu ngoại lệ mà hàm có thể chuyển cho tầng gọi xử lý.
  /**
   * Nhận yêu cầu GET, lấy dữ liệu và trả trang hoặc kết quả theo URL chức năng.
   *
   * @param request dữ liệu yêu cầu của thao tác hiện tại
   * @param response đối tượng phản hồi cho bên gọi
   * @throws IOException nếu xảy ra lỗi khi thực hiện thao tác
   */
  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws IOException {
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 1 - LUỒNG CHÍNH]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: UC22: IPN từ VNPay, khác nút người dùng trên web.
    //
    // [M5 2 - LUỒNG PHỤ]
    //
    // KIỂM TRA: Không trình bày BK là quyết toán Module 5.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // DỮ LIỆU VÀO / XỬ LÝ: Gom tham số vnp_ không trùng. Prefix BK chuyển thanh toán booking M2;
    // nhánh checkout gọi CheckoutService.handleVnpayNotification.
    // DỮ LIỆU RA / MÀN HÌNH: Trả JSON RspCode/Message cho gateway, không forward JSP. RspCode 00
    // không đủ để suy ra mọi trường hợp đã checkout; phải xem trạng thái thực tế.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM: src/java/com/grandhaven/controller/checkout/VnpayNotificationServlet.java — doGet(HttpServletRequest request,HttpServletResponse response)
    // MỞ FILE : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM : handleVnpayNotification
    // CHỌN HÀM: khớp đúng tham số với câu gọi đang chỉ; các khai báo trong file:
    // KHAI BÁO THẬT: handleVnpayNotification(Map<String, String> parameters)
    //
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng TreeMap<> và giữ ở biến values. Các lệnh ngay sau
    // điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : VnpayNotificationServlet.java / doGet()
    // MỞ FILE    : src/java/com/grandhaven/service/CheckoutService.java
    // TÌM HÀM    : handleVnpayNotification
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : chữ ký hàm, tham số đầu vào và kiểu trả về; đọc comment ngay phía trên hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    Map<String, String> values = new TreeMap<>();

    // [M5 3 - GIẢI THÍCH CODE] Khai báo biến code kiểu String rồi nhận giá trị từ biểu thức bên
    //   phải. Biến giữ giá trị code.
    String code = "99";
    // [M5 3 - GIẢI THÍCH CODE] Mở nhóm xử lý của hàm doGet. Nếu một lệnh trong nhóm ném ngoại lệ,
    //   Java bỏ các lệnh còn lại và chuyển tới catch có kiểu lỗi phù hợp phía dưới; thành công thì
    //   đi tiếp sau try/catch.
    try {
      // [M5 3 - GIẢI THÍCH CODE] Duyệt các phần tử hoặc lặp theo điều kiện trong khai báo. Biến
      //   vòng lặp đại diện dữ liệu được xử lý ở lượt hiện tại. Duyệt tham số IPN và chỉ giữ trường
      //   VNPay có đúng một giá trị.
      for (Map.Entry<String, String[]> e : request.getParameterMap().entrySet()) {
        // [M5 3 - GIẢI THÍCH CODE] Kiểm tra không thỏa điều kiện e.getKey().startsWith("vnp_") hoặc
        //   e.getValue().length khác 1.  Nếu sai, bỏ qua nhánh này và tiếp tục theo code bên dưới.
        if (!e.getKey().startsWith("vnp_") || e.getValue().length != 1)
          // [M5 3 - GIẢI THÍCH CODE]  Tầng gọi bắt ngoại lệ để trả lỗi; các câu lệnh sau throw
          //   trong nhánh này không chạy.
          throw new IllegalArgumentException();
        // [M5 3 - GIẢI THÍCH CODE] Gọi put() trên values với các đối số của dòng này; kết quả hoặc
        //   tác động được dùng theo câu lệnh bao quanh. Đưa giá trị duy nhất vào map để service xác
        //   minh chữ ký trên bộ tham số rõ ràng.
        values.put(e.getKey(), e.getValue()[0]);
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
      // [M5 3 - GIẢI THÍCH CODE] Kiểm tra values.getOrDefault("vnp_TxnRef", "").startsWith("BK").
      //   Nếu sai, chạy nhánh else: { code = service.handleVnpayNotification(values); }.
      if (values.getOrDefault("vnp_TxnRef", "").startsWith("BK")) {
        // [M5 3 - GIẢI THÍCH CODE] Gọi handleVnpayCallback() trên bookingPaymentService với các đối
        //   số của dòng này; kết quả hoặc tác động được dùng theo câu lệnh bao quanh.
        bookingPaymentService.handleVnpayCallback(values);
        // [M5 3 - GIẢI THÍCH CODE] Cập nhật code bằng giá trị hoặc biểu thức bên phải để dùng ở
        //   bước sau.
        code = "00";
      // [M5 3 - GIẢI THÍCH CODE] Kết thúc nhánh trước và chạy nhánh else khi điều kiện if tương ứng
      //   không đúng. Chạy nhánh này nếu điều kiện ngay trước đó không thỏa.
      } else {
        // [M5 3 - GIẢI THÍCH CODE] Em gọi handleVnpayNotification. Kiểm tra kết quả có chữ ký và
        //   đối chiếu giao dịch trước khi cập nhật thanh toán. UC22: VNPay gọi IPN từ máy chủ.
        //   Service kiểm tra chữ ký, tra attempt, đối chiếu số tiền và ghi kết quả. Servlet trả mã
        //   phản hồi cho cổng.
        code = service.handleVnpayNotification(values);
      // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm
      //   vi bên ngoài khối vừa kết thúc.
      }
    // [M5 2 - LUỒNG PHỤ]
    //   Luồng phụ bắt lỗi cơ sở dữ liệu hoặc xử lý đang chạy tại catch (Exception ignored). Các
    //   lệnh trong khối này quyết định rollback, trả mã HTTP hoặc đưa thông báo ra màn hình.
    } catch (Exception ignored) {
    // [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi
    //   bên ngoài khối vừa kết thúc. VNPay retries IPN; never acknowledge uncommitted work.
    }
    // [M5 3 - GIẢI THÍCH CODE] Khai báo kiểu nội dung response. Với MIME của xlsx, các byte phía
    //   sau được nhận là workbook Excel; với HTML/JSON thì trình duyệt xử lý theo kiểu tương ứng.
    response.setContentType("application/json;charset=UTF-8");
    // [M5 3 - GIẢI THÍCH CODE] Truyền tiếp đối số vào lời gọi đang mở. Vị trí từng đối số phải khớp
    //   thứ tự tham số trong chữ ký hàm.
    response
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng getWriter() trên kết quả phần
        //   biểu thức phía trước.
        .getWriter()
        // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chuỗi phương thức bằng write() trên kết quả phần biểu
        //   thức phía trước. Đưa giá trị vào kết quả đang dựng hoặc áp dụng điều kiện lọc trên tập
        //   kết quả.
        .write(
            // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu thức
            //   đang viết nhiều dòng; dấu cộng nối với phần trước.
            "{\"RspCode\":\""
                // [M5 3 - GIẢI THÍCH CODE] Hoàn thiện biểu thức viết nhiều dòng. Các toán tử, đối
                //   số và dấu ngoặc ở đây nối với các dòng liền kề để tạo thành câu lệnh đầy đủ.
                + code
                // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                + "\",\"Message\":\""
                // [M5 3 - GIẢI THÍCH CODE] Gọi hàm equals bằng các đối số đang truyền. Xem chữ ký
                //   cùng tên và phần truy vết hiện có để nối kết quả với bên gọi.
                + ("00".equals(code) ? "Confirm Success" : "Check payment status")
                // [M5 3 - GIẢI THÍCH CODE] Bổ sung phần chuỗi vào thông báo, phản hồi hoặc biểu
                //   thức đang viết nhiều dòng; dấu cộng nối với phần trước.
                + "\"}");
  // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm doGet. Kết quả hoặc ngoại lệ của lần gọi đã được
  //   quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
  }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
