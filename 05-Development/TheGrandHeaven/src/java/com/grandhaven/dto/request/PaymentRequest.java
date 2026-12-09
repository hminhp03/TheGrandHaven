/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dto/request/PaymentRequest.java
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
 * FILE       : src/java/com/grandhaven/dto/request/PaymentRequest.java
 * VAI TRÒ    : DTO mang dữ liệu giữa các tầng và giao diện.
 * BẮT ĐẦU    : Ctrl+F tìm getApplicationContextPath; setApplicationContextPath; getBookingIds.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt lớp vào package com.grandhaven.dto.request để Java và NetBeans xác
//   định tên đầy đủ của lớp.
package com.grandhaven.dto.request;

// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.ArrayList để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.util.ArrayList;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.util.List để các dòng dưới dùng được kiểu hoặc thành phần này.
import java.util.List;
// [M5 3 - GIẢI THÍCH CODE] Nạp java.math.BigDecimal để các dòng dưới dùng được kiểu hoặc thành phần
//   này.
import java.math.BigDecimal;

// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp PaymentRequest. extends hoặc implements, nếu có, xác định
//   lớp cha và hợp đồng của thành phần.
/**
 * PaymentRequest mang dữ liệu giữa các bước xử lý và hiển thị.
 *
 * <p>Layer: DTO Request
 *
 * <p>Module: 2
 *
 * <p>UC: UC07
 *
 * <p>BR: Không có
 *
 *
 * <p>[M5 1 - LUỒNG CHÍNH]
 * Dữ liệu form của bước thanh toán. Trường thẻ chỉ phục vụ lời gọi cổng thanh toán mô phỏng, không
 * được lưu hoặc ghi log.
 *
 *
 * <p>[M5 4 - FILE VÀ HÀM MỞ TIẾP]
 * ĐANG XEM   : PaymentRequest.java
 * MỞ FILE    : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
 * TÌM HÀM    : validateSettlement
 * CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
 * CẦN ĐỌC    : Đọc M5 1 để nói nghiệp vụ, M5 2 để nói điều kiện lỗi; chỉ các câu lệnh dưới M5 3
 * SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
 *
 * @author TheGrandHaven Team
 */
public class PaymentRequest {
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Em tạo đối tượng ArrayList<> và giữ ở biến bookingIds. Các lệnh ngay
    // sau điền dữ liệu hoặc dùng đối tượng này trong bước xử lý hiện tại.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : PaymentRequest.java
    // GIỮ FILE   : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // TÌM HÀM    : getAmount
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : trường dữ liệu hoặc getter/setter đang dùng; đọc lời giải thích ngay tại hàm
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    private List<Integer> bookingIds = new ArrayList<>();
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: option mang giá trị option. Thứ tự này
    //   phải khớp lời gọi.
    private String option;          // DEPOSIT | FULL
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: method mang giá trị method. Thứ tự này
    //   phải khớp lời gọi.
    private String method;          // CREDIT_CARD | BANK_TRANSFER
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: cardHolder mang giá trị cardHolder. Thứ
    //   tự này phải khớp lời gọi.
    private String cardHolder;
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: cardNumber mang giá trị cardNumber. Thứ
    //   tự này phải khớp lời gọi.
    private String cardNumber;
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: cardExpiry mang giá trị cardExpiry. Thứ
    //   tự này phải khớp lời gọi.
    private String cardExpiry;      // MM/YY
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: cardCvv mang giá trị cardCvv. Thứ tự này
    //   phải khớp lời gọi.
    private String cardCvv;
    // [M5 3 - GIẢI THÍCH CODE] Tiếp tục danh sách tham số: applicationContextPath mang giá trị
    //   applicationContextPath. Thứ tự này phải khớp lời gọi.
    private String applicationContextPath;

    // [M5 3 - GIẢI THÍCH CODE] Getter getApplicationContextPath trả đường dẫn gốc của ứng dụng web
    //   đang có trong đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính
    //   lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường applicationContextPath của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường applicationContextPath để DAO, Service hoặc phần dựng kết quả đọc theo
     * luồng đang xử lý.
     *
     * @return applicationContextPath của đối tượng hiện tại
     */
    public String getApplicationContextPath() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getApplicationContextPath() là getter cho applicationContextPath.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : startVnpayPayment
      // CẦN CHỈ: câu gọi getApplicationContextPath và biến nhận/cấp giá trị applicationContextPath.
      //
      // --------------------------------------------------------------------------
 return applicationContextPath; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setApplicationContextPath nhận tham số applicationContextPath
    //   rồi gán vào trường this.applicationContextPath (đường dẫn gốc của ứng dụng web). Đây là đổi
    //   đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    //   INSERT/UPDATE.
    /**
     * Gán trường applicationContextPath của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường applicationContextPath của đối tượng. Khi lưu
     * dữ liệu, Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param applicationContextPath dữ liệu applicationContextPath dùng trong bước xử lý
     * này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setApplicationContextPath(String applicationContextPath)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setApplicationContextPath(String applicationContextPath) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setApplicationContextPath(String applicationContextPath) là
      // setter cho applicationContextPath.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM : doPost
      // CẦN CHỈ: câu gọi setApplicationContextPath và biến nhận/cấp giá trị applicationContextPath.
      //
      // [M5 3 - GIẢI THÍCH CODE] Đưa đường dẫn gốc của ứng dụng web (applicationContextPath) vào
      // trường this.applicationContextPath của đối tượng hiện tại (đường dẫn gốc của ứng dụng
      // web). this phân biệt field với tham số trùng tên. Setter/constructor chỉ đổi bộ nhớ
      // Java; cần DAO mới ghi database.
      //
      // --------------------------------------------------------------------------
        this.applicationContextPath = applicationContextPath;
    // [M5 3 - GIẢI THÍCH CODE] Khép phần thân hàm setApplicationContextPath. Kết quả hoặc ngoại lệ
    //   của lần gọi đã được quyết định bởi các nhánh return/throw và câu lệnh trong hàm này.
    }

    // [M5 3 - GIẢI THÍCH CODE] Getter getBookingIds trả giá trị bookingIds đang có trong đối tượng.
    //   Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    //   trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường bookingIds của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường bookingIds để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return bookingIds của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getBookingIds()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public List<Integer> getBookingIds() { return bookingIds; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setBookingIds nhận tham số bookingIds rồi gán vào trường
    //   this.bookingIds (giá trị bookingIds). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng
    //   trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường bookingIds của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường bookingIds của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param bookingIds dữ liệu bookingIds dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setBookingIds(List<Integer> bookingIds)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setBookingIds(List<Integer> bookingIds) { this.bookingIds = bookingIds; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getOption trả giá trị option đang có trong đối tượng. Cả khai
    //   báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    //   DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường option của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường option để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
     *
     * @return option của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getOption()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : option (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ JSP    : web/views/checkout/dashboard.jsp
    // TỪ KHÓA   : option (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getOption() { return option; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setOption nhận tham số option rồi gán vào trường this.option
    //   (giá trị option). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ nhớ; khi
    //   cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường option của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường option của đối tượng. Khi lưu dữ liệu, Service
     * chuyển đối tượng tới DAO tương ứng.
     *
     * @param option dữ liệu option dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setOption(String option)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : option (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ JSP    : web/views/checkout/dashboard.jsp
    // TỪ KHÓA   : option (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setOption(String option) { this.option = option; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getMethod trả giá trị method đang có trong đối tượng. Cả khai
    //   báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    //   DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường method của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường method để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
     *
     * @return method của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getMethod()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : method (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ JSP    : web/views/checkout/dashboard.jsp
    // TỪ KHÓA   : method (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getMethod() { return method; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setMethod nhận tham số method rồi gán vào trường this.method
    //   (giá trị method). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ nhớ; khi
    //   cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường method của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường method của đối tượng. Khi lưu dữ liệu, Service
     * chuyển đối tượng tới DAO tương ứng.
     *
     * @param method dữ liệu method dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setMethod(String method)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : method (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ JSP    : web/views/checkout/dashboard.jsp
    // TỪ KHÓA   : method (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setMethod(String method) { this.method = method; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getCardHolder trả giá trị cardHolder đang có trong đối tượng.
    //   Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    //   trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường cardHolder của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường cardHolder để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return cardHolder của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getCardHolder()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getCardHolder() { return cardHolder; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setCardHolder nhận tham số cardHolder rồi gán vào trường
    //   this.cardHolder (giá trị cardHolder). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng
    //   trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường cardHolder của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường cardHolder của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param cardHolder dữ liệu cardHolder dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setCardHolder(String cardHolder)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCardHolder(String cardHolder) { this.cardHolder = cardHolder; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getCardNumber trả giá trị cardNumber đang có trong đối tượng.
    //   Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    //   trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường cardNumber của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường cardNumber để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return cardNumber của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getCardNumber()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getCardNumber() { return cardNumber; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setCardNumber nhận tham số cardNumber rồi gán vào trường
    //   this.cardNumber (giá trị cardNumber). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng
    //   trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường cardNumber của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường cardNumber của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param cardNumber dữ liệu cardNumber dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setCardNumber(String cardNumber)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getCardExpiry trả giá trị cardExpiry đang có trong đối tượng.
    //   Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    //   trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường cardExpiry của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường cardExpiry để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return cardExpiry của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getCardExpiry()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getCardExpiry() { return cardExpiry; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setCardExpiry nhận tham số cardExpiry rồi gán vào trường
    //   this.cardExpiry (giá trị cardExpiry). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng
    //   trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường cardExpiry của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường cardExpiry của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param cardExpiry dữ liệu cardExpiry dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setCardExpiry(String cardExpiry)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCardExpiry(String cardExpiry) { this.cardExpiry = cardExpiry; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getCardCvv trả giá trị cardCvv đang có trong đối tượng. Cả
    //   khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    //   DAO/Service đã gán dữ liệu trước đó.
    /**
     * Đọc trường cardCvv của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường cardCvv để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
     *
     * @return cardCvv của đối tượng hiện tại
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getCardCvv()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getCardCvv() { return cardCvv; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setCardCvv nhận tham số cardCvv rồi gán vào trường
    //   this.cardCvv (giá trị cardCvv). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong
    //   bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán trường cardCvv của đối tượng hiện tại.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường cardCvv của đối tượng. Khi lưu dữ liệu, Service
     * chuyển đối tượng tới DAO tương ứng.
     *
     * @param cardCvv dữ liệu cardCvv dùng trong bước xử lý này
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setCardCvv(String cardCvv)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCardCvv(String cardCvv) { this.cardCvv = cardCvv; }

    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã hồ sơ chi phí, dùng để nối các dòng phí và giao
    //   dịch thanh toán. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
    //   UC22: Hồ sơ chi phí được quyết toán. Service đối chiếu với hóa đơn của phòng.
    private int folioId;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã tài khoản đang thao tác, dùng kiểm tra quyền và
    //   ghi lịch sử. Giá trị của trường được đọc và gán qua các phương thức của đối tượng. UC22: ID
    //   tài khoản thao tác để gắn với xử lý quyết toán.
    private int accountId;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần
    //   trả phòng. Giá trị của trường được đọc và gán qua các phương thức của đối tượng. UC22: ID
    //   phòng đặt đi cùng yêu cầu xử lý trả phòng.
    private int roomBookingId;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ trạng thái của lần giao dịch. Giá trị của trường được
    //   đọc và gán qua các phương thức của đối tượng.
    private String paymentStatus;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ số tiền của thao tác hoặc giao dịch đang xử lý. Giá
    //   trị của trường được đọc và gán qua các phương thức của đối tượng. UC22: Số tiền yêu cầu.
    //   Service kiểm tra lại với số dư hóa đơn trước khi xử lý. Số tiền lấy từ form. Service đọc
    //   lại hóa đơn và đối chiếu số tiền khi xử lý quyết toán.
    private BigDecimal amount;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ phương thức thu tiền của lần giao dịch. Giá trị của
    //   trường được đọc và gán qua các phương thức của đối tượng. UC22: Phương thức quyết toán,
    //   dùng để chọn luồng VNPay hoặc VietQR khi có số tiền cần thu.
    private String paymentMethod;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc
    //   hoàn tiền. Giá trị của trường được đọc và gán qua các phương thức của đối tượng.
    private String paymentType;
    // [M5 3 - GIẢI THÍCH CODE] Trường này giữ mã tham chiếu để đối chiếu kết quả thanh toán. Giá
    //   trị của trường được đọc và gán qua các phương thức của đối tượng. UC22: Mã tham chiếu để
    //   truy lại lần giao dịch tương ứng.
    private String gatewayRef;

    // [M5 3 - GIẢI THÍCH CODE] Getter getFolioId trả mã hồ sơ chi phí (folio) đang có trong đối
    //   tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    //   chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Trả về mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường folioId để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
     *
     * @return mã hồ sơ chi phí, dùng để nối các dòng phí và giao dịch thanh toán
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getFolioId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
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
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : handleVnpayNotification
      // CẦN CHỈ: câu gọi getFolioId và biến nhận/cấp giá trị folioId.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : validateSettlement
      // CẦN CHỈ: câu gọi getFolioId và biến nhận/cấp giá trị folioId.
      //
      // --------------------------------------------------------------------------
 return folioId; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setFolioId nhận tham số folioId rồi gán vào trường
    //   this.folioId (mã hồ sơ chi phí (folio)). Phép gán cũng nằm trên dòng này. Đây là đổi đối
    //   tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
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
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setFolioId(int folioId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findGatewayPayment(Connection conn,String reference)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
      // TÌM HÀM : findGatewayPayment
      // CẦN CHỈ: câu gọi setFolioId và biến nhận/cấp giá trị folioId.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM : doPost
      // CẦN CHỈ: câu gọi setFolioId và biến nhận/cấp giá trị folioId.
      //
      // --------------------------------------------------------------------------
 this.folioId = folioId; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getAccountId trả mã tài khoản đang có trong đối tượng. Cả
    //   khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    //   DAO/Service đã gán dữ liệu trước đó.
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
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getAccountId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : startVietQrTransfer(PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getAccountId() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getAccountId() là getter cho accountId.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM : doPost
      // CẦN CHỈ: câu gọi getAccountId và biến nhận/cấp giá trị accountId.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : startVnpayPayment
      // CẦN CHỈ: câu gọi getAccountId và biến nhận/cấp giá trị accountId.
      //
      // --------------------------------------------------------------------------
 return accountId; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setAccountId nhận tham số accountId rồi gán vào trường
    //   this.accountId (mã tài khoản). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong
    //   bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán mã tài khoản đang thao tác, dùng kiểm tra quyền và ghi lịch sử.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường accountId của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param accountId mã tài khoản thực hiện thao tác
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setAccountId(int accountId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : handleVnpayNotification
      // CẦN CHỈ: câu gọi setAccountId và biến nhận/cấp giá trị accountId.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM : doPost
      // CẦN CHỈ: câu gọi setAccountId và biến nhận/cấp giá trị accountId.
      //
      // --------------------------------------------------------------------------
 this.accountId = accountId; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getRoomBookingId trả mã của từng phòng đặt đang có trong đối
    //   tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    //   chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Trả về mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường roomBookingId để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return mã của từng phòng đặt, dùng để chọn đúng hồ sơ cần trả phòng
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getRoomBookingId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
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
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : handleVnpayNotification
      // CẦN CHỈ: câu gọi getRoomBookingId và biến nhận/cấp giá trị roomBookingId.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : reconcilePayment
      // CẦN CHỈ: câu gọi getRoomBookingId và biến nhận/cấp giá trị roomBookingId.
      //
      // --------------------------------------------------------------------------
 return roomBookingId; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setRoomBookingId nhận tham số roomBookingId rồi gán vào
    //   trường this.roomBookingId (mã của từng phòng đặt). Phép gán cũng nằm trên dòng này. Đây là
    //   đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    //   INSERT/UPDATE.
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
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setRoomBookingId(int roomBookingId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findGatewayPayment(Connection conn,String reference)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
      // TÌM HÀM : findGatewayPayment
      // CẦN CHỈ: câu gọi setRoomBookingId và biến nhận/cấp giá trị roomBookingId.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
      // TÌM HÀM : findFinalPayment
      // CẦN CHỈ: câu gọi setRoomBookingId và biến nhận/cấp giá trị roomBookingId.
      //
      // --------------------------------------------------------------------------
 this.roomBookingId = roomBookingId; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getPaymentStatus trả trạng thái giao dịch đang có trong đối
    //   tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    //   chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Trả về trạng thái của lần giao dịch.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường paymentStatus để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return trạng thái của lần giao dịch
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getPaymentStatus()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : handleVnpayNotification(Map<String, String> params)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getPaymentStatus() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPaymentStatus() là getter cho paymentStatus.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : handleVnpayNotification
      // CẦN CHỈ: câu gọi getPaymentStatus và biến nhận/cấp giá trị paymentStatus.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : reconcilePayment
      // CẦN CHỈ: câu gọi getPaymentStatus và biến nhận/cấp giá trị paymentStatus.
      //
      // --------------------------------------------------------------------------
 return paymentStatus; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setPaymentStatus nhận tham số paymentStatus rồi gán vào
    //   trường this.paymentStatus (trạng thái giao dịch). Phép gán cũng nằm trên dòng này. Đây là
    //   đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    //   INSERT/UPDATE.
    /**
     * Gán trạng thái của lần giao dịch.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường paymentStatus của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param paymentStatus trạng thái của lần giao dịch
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setPaymentStatus(String paymentStatus)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findGatewayPayment(Connection conn,String reference)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setPaymentStatus(String paymentStatus) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPaymentStatus(String paymentStatus) là setter cho
      // paymentStatus.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
      // TÌM HÀM : findGatewayPayment
      // CẦN CHỈ: câu gọi setPaymentStatus và biến nhận/cấp giá trị paymentStatus.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
      // TÌM HÀM : findFinalPayment
      // CẦN CHỈ: câu gọi setPaymentStatus và biến nhận/cấp giá trị paymentStatus.
      //
      // --------------------------------------------------------------------------
 this.paymentStatus = paymentStatus; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getAmount trả số tiền đang có trong đối tượng. Cả khai báo và
    //   return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service
    //   đã gán dữ liệu trước đó.
    /**
     * Trả về số tiền của thao tác hoặc giao dịch đang xử lý.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường amount để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang xử
     * lý.
     *
     * @return số tiền của thao tác hoặc giao dịch đang xử lý
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getAmount()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : validateSettlement(Connection connection,PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public BigDecimal getAmount() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getAmount() là getter cho amount.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : handleVnpayNotification
      // CẦN CHỈ: câu gọi getAmount và biến nhận/cấp giá trị amount.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : validateSettlement
      // CẦN CHỈ: câu gọi getAmount và biến nhận/cấp giá trị amount.
      //
      // --------------------------------------------------------------------------
 return amount; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setAmount nhận tham số amount rồi gán vào trường this.amount
    //   (số tiền). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
    //   Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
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
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setAmount(BigDecimal amount)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findGatewayPayment(Connection conn,String reference)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
      // TÌM HÀM : findGatewayPayment
      // CẦN CHỈ: câu gọi setAmount và biến nhận/cấp giá trị amount.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM : doPost
      // CẦN CHỈ: câu gọi setAmount và biến nhận/cấp giá trị amount.
      //
      // --------------------------------------------------------------------------
 this.amount = amount; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getPaymentMethod trả phương thức thanh toán đang có trong đối
    //   tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    //   chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Trả về phương thức thu tiền của lần giao dịch.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường paymentMethod để DAO, Service hoặc phần dựng kết quả đọc theo luồng
     * đang xử lý.
     *
     * @return phương thức thu tiền của lần giao dịch
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getPaymentMethod()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getPaymentMethod() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getPaymentMethod() là getter cho paymentMethod.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM : doPost
      // CẦN CHỈ: câu gọi getPaymentMethod và biến nhận/cấp giá trị paymentMethod.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : payment
      // CẦN CHỈ: câu gọi getPaymentMethod và biến nhận/cấp giá trị paymentMethod.
      //
      // --------------------------------------------------------------------------
 return paymentMethod; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setPaymentMethod nhận tham số paymentMethod rồi gán vào
    //   trường this.paymentMethod (phương thức thanh toán). Phép gán cũng nằm trên dòng này. Đây là
    //   đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    //   INSERT/UPDATE.
    /**
     * Gán phương thức thu tiền của lần giao dịch.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường paymentMethod của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param paymentMethod phương thức thu tiền của lần giao dịch
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setPaymentMethod(String paymentMethod)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findGatewayPayment(Connection conn,String reference)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setPaymentMethod(String paymentMethod) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPaymentMethod(String paymentMethod) là setter cho
      // paymentMethod.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
      // TÌM HÀM : findGatewayPayment
      // CẦN CHỈ: câu gọi setPaymentMethod và biến nhận/cấp giá trị paymentMethod.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM : doPost
      // CẦN CHỈ: câu gọi setPaymentMethod và biến nhận/cấp giá trị paymentMethod.
      //
      // --------------------------------------------------------------------------
 this.paymentMethod = paymentMethod; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getPaymentType trả loại giao dịch như đặt trước, quyết toán
    //   hoặc hoàn tiền đang có trong đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không
    //   tự SELECT, tính lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Trả về loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc hoàn tiền.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường paymentType để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc hoàn tiền
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getPaymentType()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/invoice.jsp
    // TỪ KHÓA   : paymentType (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getPaymentType() { return paymentType; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setPaymentType nhận tham số paymentType rồi gán vào trường
    //   this.paymentType (loại giao dịch như đặt trước, quyết toán hoặc hoàn tiền). Phép gán cũng
    //   nằm trên dòng này. Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối
    //   tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc hoàn tiền.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường paymentType của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param paymentType loại nghiệp vụ của giao dịch, ví dụ quyết toán hoặc hoàn tiền
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setPaymentType(String paymentType)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/invoice.jsp
    // TỪ KHÓA   : paymentType (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
    // [M5 3 - GIẢI THÍCH CODE] Getter getGatewayRef trả mã tham chiếu giao dịch đang có trong đối
    //   tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    //   chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    /**
     * Trả về mã tham chiếu để đối chiếu kết quả thanh toán.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em trả giá trị trường gatewayRef để DAO, Service hoặc phần dựng kết quả đọc theo luồng đang
     * xử lý.
     *
     * @return mã tham chiếu để đối chiếu kết quả thanh toán
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: getGatewayRef()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : processFinalPaymentAndCheckout(PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : payment(PaymentRequest request,String type,String status)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : startVietQrTransfer(PaymentRequest request,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getGatewayRef() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getGatewayRef() là getter cho gatewayRef.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : startVnpayPayment
      // CẦN CHỈ: câu gọi getGatewayRef và biến nhận/cấp giá trị gatewayRef.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : payment
      // CẦN CHỈ: câu gọi getGatewayRef và biến nhận/cấp giá trị gatewayRef.
      //
      // --------------------------------------------------------------------------
 return gatewayRef; }
    // [M5 3 - GIẢI THÍCH CODE] Setter setGatewayRef nhận tham số gatewayRef rồi gán vào trường
    //   this.gatewayRef (mã tham chiếu giao dịch). Phép gán cũng nằm trên dòng này. Đây là đổi đối
    //   tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    /**
     * Gán mã tham chiếu để đối chiếu kết quả thanh toán.
     *
     *
     * <p>[M5 1 - LUỒNG CHÍNH]
     * Em nhận giá trị từ tầng gọi và gán vào trường gatewayRef của đối tượng. Khi lưu dữ liệu,
     * Service chuyển đối tượng tới DAO tương ứng.
     *
     * @param gatewayRef mã tham chiếu để đối chiếu kết quả thanh toán
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dto/request/PaymentRequest.java
    // HÀM HIỆN TẠI: setGatewayRef(String gatewayRef)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
    // TÌM HÀM   : doPost(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findGatewayPayment(Connection conn,String reference)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
    // TÌM HÀM   : findFinalPayment(Connection conn,String reference,String paymentMethod)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : startVnpayPayment(PaymentRequest request,int roomBookingId,String clientIp,String bankCode)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setGatewayRef(String gatewayRef) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setGatewayRef(String gatewayRef) là setter cho gatewayRef.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/CheckoutDaoImpl.java
      // TÌM HÀM : findGatewayPayment
      // CẦN CHỈ: câu gọi setGatewayRef và biến nhận/cấp giá trị gatewayRef.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/controller/checkout/ProcessPaymentServlet.java
      // TÌM HÀM : doPost
      // CẦN CHỈ: câu gọi setGatewayRef và biến nhận/cấp giá trị gatewayRef.
      //
      // --------------------------------------------------------------------------
 this.gatewayRef = gatewayRef; }
// [M5 3 - GIẢI THÍCH CODE] Đóng khối đang mở. Các lệnh sau dấu này được thực hiện theo phạm vi bên
//   ngoài khối vừa kết thúc.
}
