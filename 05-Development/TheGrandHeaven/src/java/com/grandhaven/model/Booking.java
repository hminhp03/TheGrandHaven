/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/model/Booking.java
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
 * FILE       : src/java/com/grandhaven/model/Booking.java
 * VAI TRÒ    : Model chứa dữ liệu Java; setter chưa tự ghi database.
 * BẮT ĐẦU    : Ctrl+F tìm getBookingId; setBookingId; getGuestProfileId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt Booking vào com.grandhaven.model, để Java nhận diện đúng tên đầy đủ
//   và tầng chứa lớp.
package com.grandhaven.model;

// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;
// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDate để mang ngày không kèm giờ.
import java.time.LocalDate;
// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDateTime để mang thời điểm có ngày và giờ.
import java.time.LocalDateTime;

/**
 * Thực thể ánh xạ bảng [booking] trong resort.sql, lưu kỳ nghỉ và trạng thái booking của khách.
 * 
 * Layer: Model
 * Module: 2
 * UC: UC07, UC08, UC10
 * BR: Data BR #8, #14
 * @author Phan Hải Minh
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp Booking ánh xạ dữ liệu bảng booking; các
//   field/getter/setter chưa tự ghi SQL.
public class Booking {
// Khóa booking và các FK lần lượt nối tới guest_profile và retreat_package; packageId có thể biểu diễn gói cơ bản theo mapping DAO.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private bookingId kiểu int để giữ mã lượt đặt tổng.
    //   DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int bookingId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private guestProfileId kiểu int để giữ mã hồ sơ
    //   khách. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int guestProfileId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private packageId kiểu int để giữ mã gói nghỉ dưỡng.
    //   DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int packageId;
// Khoảng lưu trú dùng ngày checkout loại trừ: số đêm = checkOutDate - checkInDate.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private checkInDate kiểu LocalDate để giữ ngày nhận
    //   phòng dự kiến. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private LocalDate checkInDate;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private checkOutDate kiểu LocalDate để giữ ngày trả
    //   phòng dự kiến. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private LocalDate checkOutDate;
// Trạng thái nghiệp vụ của booking (Pending/Confirmed/Checked-In/...), phải khớp giá trị DB.
// Tổng tiền và các cấu phần tiền dùng BigDecimal để ánh xạ DECIMAL, tránh sai số kiểu dấu phẩy động.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private bookingStatus kiểu String để giữ trạng thái
    //   lượt đặt tổng. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private String bookingStatus;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private totalCost kiểu BigDecimal để giữ tổng giá
    //   trị lượt đặt. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private BigDecimal totalCost;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private taxAmount kiểu BigDecimal để giữ tiền thuế.
    //   Khởi tạo bằng số tiền 0 dưới dạng BigDecimal. DAO dùng getter/setter để ánh xạ; field chưa
    //   tự kiểm tra hợp lệ hay lưu database.
    private BigDecimal taxAmount = BigDecimal.ZERO;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private serviceChargeAmount kiểu BigDecimal để giữ
    //   phí phục vụ. Khởi tạo bằng số tiền 0 dưới dạng BigDecimal. DAO dùng getter/setter để ánh
    //   xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private BigDecimal serviceChargeAmount = BigDecimal.ZERO;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private createdAt kiểu LocalDateTime để giữ thời
    //   điểm tạo lượt đặt. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private LocalDateTime createdAt;
    
// Các trường mở rộng của bảng booking được migration M2-MIG-001 bổ sung cho sức chứa và dữ liệu đặt chỗ.
// guestCount hỗ trợ kiểm tra max_occupancy và đối chiếu số residence_declaration khi check-in.
// Mã hiển thị có thể được dựng từ booking_id; không nhất thiết là cột riêng trong schema.
// Nội dung yêu cầu/khách đi cùng gắn với booking, không thay thế khai báo pháp lý ở residence_declaration.
    // Các trường mở rộng được bổ sung bởi migration M2-MIG-001 (DEP-M2-1).
    //
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private guestCount kiểu int để giữ số khách. Khởi
    //   tạo bằng giá trị 1. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private int guestCount = 1;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private bookingCode kiểu String để giữ mã đặt phòng
    //   hiển thị. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private String bookingCode;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private specialRequest kiểu String để giữ yêu cầu
    //   đặc biệt. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private String specialRequest;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private guestDetails kiểu String để giữ thông tin
    //   các khách lưu trú. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private String guestDetails;

    /**
     * Tạo đối tượng booking bằng constructor.
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng Booking để các bước sau điền dữ liệu.
    // Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định
    // hoặc giá trị khởi tạo đã khai báo.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: Booking()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public Booking() {}

    /**
     * Trả về mã lượt đặt tổng đang lưu trong đối tượng java.
     * @return mã lượt đặt tổng
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getBookingId trả mã lượt đặt tổng đang có trong đối tượng. Cả
    // khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    // DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getBookingId()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : bookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ JSP    : web/views/checkout/invoice.jsp
    // TỪ KHÓA   : bookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getBookingId() { return bookingId; }
    /**
     * Gán mã lượt đặt tổng cho đối tượng java, chưa ghi database.
     * @param bookingId mã lượt đặt tổng
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setBookingId nhận tham số bookingId rồi gán vào trường
    // this.bookingId (mã lượt đặt tổng). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng
    // trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setBookingId(int bookingId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setBookingId và biến nhận/cấp giá trị bookingId.
      //
      // --------------------------------------------------------------------------
 this.bookingId = bookingId; }

    /**
     * Trả về mã hồ sơ khách đang lưu trong đối tượng java.
     * @return mã hồ sơ khách
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getGuestProfileId trả mã hồ sơ khách đang có trong đối tượng.
    // Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    // trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getGuestProfileId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getGuestProfileId() { return guestProfileId; }
    /**
     * Gán mã hồ sơ khách cho đối tượng java, chưa ghi database.
     * @param guestProfileId mã hồ sơ khách
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setGuestProfileId nhận tham số guestProfileId rồi gán vào
    // trường this.guestProfileId (mã hồ sơ khách). Phép gán cũng nằm trên dòng này. Đây là đổi
    // đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setGuestProfileId(int guestProfileId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setGuestProfileId(int guestProfileId) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setGuestProfileId(int guestProfileId) là setter cho
      // guestProfileId.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setGuestProfileId và biến nhận/cấp giá trị guestProfileId.
      //
      // --------------------------------------------------------------------------
 this.guestProfileId = guestProfileId; }

    /**
     * Trả về mã gói nghỉ dưỡng đang lưu trong đối tượng java.
     * @return mã gói nghỉ dưỡng
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getPackageId trả mã gói nghỉ dưỡng đang có trong đối tượng.
    // Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    // trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getPackageId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getPackageId() { return packageId; }
    /**
     * Gán mã gói nghỉ dưỡng cho đối tượng java, chưa ghi database.
     * @param packageId mã gói nghỉ dưỡng
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setPackageId nhận tham số packageId rồi gán vào trường
    // this.packageId (mã gói nghỉ dưỡng). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng
    // trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setPackageId(int packageId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setPackageId(int packageId) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setPackageId(int packageId) là setter cho packageId.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setPackageId và biến nhận/cấp giá trị packageId.
      //
      // --------------------------------------------------------------------------
 this.packageId = packageId; }

    /**
     * Trả về ngày nhận phòng dự kiến đang lưu trong đối tượng java.
     * @return ngày nhận phòng dự kiến
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getCheckInDate trả ngày nhận phòng dự kiến đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getCheckInDate()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public LocalDate getCheckInDate() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getCheckInDate() là getter cho checkInDate.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN CHỈ: câu gọi getCheckInDate và biến nhận/cấp giá trị checkInDate.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
      // TÌM HÀM : getFolios
      // CẦN CHỈ: câu gọi getCheckInDate và biến nhận/cấp giá trị checkInDate.
      //
      // --------------------------------------------------------------------------
 return checkInDate; }
    /**
     * Gán ngày nhận phòng dự kiến cho đối tượng java, chưa ghi database.
     * @param checkInDate ngày nhận phòng dự kiến
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setCheckInDate nhận tham số checkInDate rồi gán vào trường
    // this.checkInDate (ngày nhận phòng dự kiến). Phép gán cũng nằm trên dòng này. Đây là đổi đối
    // tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setCheckInDate(LocalDate checkInDate)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setCheckInDate và biến nhận/cấp giá trị checkInDate.
      //
      // --------------------------------------------------------------------------
 this.checkInDate = checkInDate; }

    /**
     * Trả về ngày trả phòng dự kiến đang lưu trong đối tượng java.
     * @return ngày trả phòng dự kiến
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getCheckOutDate trả ngày trả phòng dự kiến đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getCheckOutDate()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public LocalDate getCheckOutDate() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getCheckOutDate() là getter cho checkOutDate.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN CHỈ: câu gọi getCheckOutDate và biến nhận/cấp giá trị checkOutDate.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
      // TÌM HÀM : getFolios
      // CẦN CHỈ: câu gọi getCheckOutDate và biến nhận/cấp giá trị checkOutDate.
      //
      // --------------------------------------------------------------------------
 return checkOutDate; }
    /**
     * Gán ngày trả phòng dự kiến cho đối tượng java, chưa ghi database.
     * @param checkOutDate ngày trả phòng dự kiến
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setCheckOutDate nhận tham số checkOutDate rồi gán vào trường
    // this.checkOutDate (ngày trả phòng dự kiến). Phép gán cũng nằm trên dòng này. Đây là đổi đối
    // tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setCheckOutDate(LocalDate checkOutDate)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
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
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setCheckOutDate(LocalDate checkOutDate) là setter cho
      // checkOutDate.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setCheckOutDate và biến nhận/cấp giá trị checkOutDate.
      //
      // --------------------------------------------------------------------------
 this.checkOutDate = checkOutDate; }

    /**
     * Trả về trạng thái lượt đặt tổng đang lưu trong đối tượng java.
     * @return trạng thái lượt đặt tổng
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getBookingStatus trả trạng thái lượt đặt tổng đang có trong
    // đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getBookingStatus()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getBookingStatus() { return bookingStatus; }
    /**
     * Gán trạng thái lượt đặt tổng cho đối tượng java, chưa ghi database.
     * @param bookingStatus trạng thái lượt đặt tổng
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setBookingStatus nhận tham số bookingStatus rồi gán vào
    // trường this.bookingStatus (trạng thái lượt đặt tổng). Phép gán cũng nằm trên dòng này. Đây
    // là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setBookingStatus(String bookingStatus)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setBookingStatus(String bookingStatus) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setBookingStatus(String bookingStatus) là setter cho
      // bookingStatus.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setBookingStatus và biến nhận/cấp giá trị bookingStatus.
      //
      // --------------------------------------------------------------------------
 this.bookingStatus = bookingStatus; }

    /**
     * Trả về tổng giá trị lượt đặt đang lưu trong đối tượng java.
     * @return tổng giá trị lượt đặt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getTotalCost trả tổng giá trị lượt đặt đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getTotalCost()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public BigDecimal getTotalCost() { return totalCost; }
    /**
     * Gán tổng giá trị lượt đặt cho đối tượng java, chưa ghi database.
     * @param totalCost tổng giá trị lượt đặt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setTotalCost nhận tham số totalCost rồi gán vào trường
    // this.totalCost (tổng giá trị lượt đặt). Phép gán cũng nằm trên dòng này. Đây là đổi đối
    // tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setTotalCost(BigDecimal totalCost)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setTotalCost(BigDecimal totalCost) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTotalCost(BigDecimal totalCost) là setter cho totalCost.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setTotalCost và biến nhận/cấp giá trị totalCost.
      //
      // --------------------------------------------------------------------------
 this.totalCost = totalCost; }

    /**
     * Trả về tiền thuế đang lưu trong đối tượng java.
     * @return tiền thuế
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getTaxAmount trả tiền thuế đang có trong đối tượng. Cả khai
    // báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    // DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getTaxAmount()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public BigDecimal getTaxAmount() { return taxAmount; }
    /**
     * Gán tiền thuế cho đối tượng java, chưa ghi database.
     * @param taxAmount tiền thuế
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setTaxAmount nhận tham số taxAmount rồi gán vào trường
    // this.taxAmount (tiền thuế). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ
    // nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setTaxAmount(BigDecimal taxAmount)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setTaxAmount(BigDecimal taxAmount) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTaxAmount(BigDecimal taxAmount) là setter cho taxAmount.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setTaxAmount và biến nhận/cấp giá trị taxAmount.
      //
      // --------------------------------------------------------------------------
 this.taxAmount = taxAmount; }

    /**
     * Trả về phí phục vụ đang lưu trong đối tượng java.
     * @return phí phục vụ
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getServiceChargeAmount trả phí phục vụ đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getServiceChargeAmount()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public BigDecimal getServiceChargeAmount() { return serviceChargeAmount; }
    /**
     * Gán phí phục vụ cho đối tượng java, chưa ghi database.
     * @param serviceChargeAmount phí phục vụ
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setServiceChargeAmount nhận tham số serviceChargeAmount rồi
    // gán vào trường this.serviceChargeAmount (phí phục vụ). Phép gán cũng nằm trên dòng này. Đây
    // là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setServiceChargeAmount(BigDecimal serviceChargeAmount)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setServiceChargeAmount(BigDecimal serviceChargeAmount) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setServiceChargeAmount(BigDecimal serviceChargeAmount) là setter
      // cho serviceChargeAmount.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setServiceChargeAmount và biến nhận/cấp giá trị serviceChargeAmount.
      //
      // --------------------------------------------------------------------------
 this.serviceChargeAmount = serviceChargeAmount; }



    /**
     * Trả về thời điểm tạo lượt đặt đang lưu trong đối tượng java.
     * @return thời điểm tạo lượt đặt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getCreatedAt trả thời điểm tạo lượt đặt đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getCreatedAt()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : createdAt (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public LocalDateTime getCreatedAt() { return createdAt; }
    /**
     * Gán thời điểm tạo lượt đặt cho đối tượng java, chưa ghi database.
     * @param createdAt thời điểm tạo lượt đặt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setCreatedAt nhận tham số createdAt rồi gán vào trường
    // this.createdAt (thời điểm tạo lượt đặt). Phép gán cũng nằm trên dòng này. Đây là đổi đối
    // tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setCreatedAt(LocalDateTime createdAt)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int bookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCreatedAt(LocalDateTime createdAt) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setCreatedAt(LocalDateTime createdAt) là setter cho createdAt.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
      // TÌM HÀM : findById
      // CẦN CHỈ: câu gọi setCreatedAt và biến nhận/cấp giá trị createdAt.
      //
      // --------------------------------------------------------------------------
 this.createdAt = createdAt; }

    /**
     * Trả về số khách đang lưu trong đối tượng java.
     * @return số khách
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getGuestCount trả số khách đang có trong đối tượng. Cả khai
    // báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    // DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getGuestCount()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getGuestCount() { return guestCount; }
    /**
     * Gán số khách cho đối tượng java, chưa ghi database.
     * @param guestCount số khách
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setGuestCount nhận tham số guestCount rồi gán vào trường
    // this.guestCount (số khách). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ
    // nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setGuestCount(int guestCount)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : guestCount (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

    /**
     * Trả về mã đặt phòng hiển thị đang lưu trong đối tượng java.
     * @return mã đặt phòng hiển thị
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getBookingCode trả mã đặt phòng hiển thị đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getBookingCode()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : bookingCode (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getBookingCode() { return bookingCode; }
    /**
     * Gán mã đặt phòng hiển thị cho đối tượng java, chưa ghi database.
     * @param bookingCode mã đặt phòng hiển thị
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setBookingCode nhận tham số bookingCode rồi gán vào trường
    // this.bookingCode (mã đặt phòng hiển thị). Phép gán cũng nằm trên dòng này. Đây là đổi đối
    // tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setBookingCode(String bookingCode)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : bookingCode (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }


    /**
     * Trả về yêu cầu đặc biệt đang lưu trong đối tượng java.
     * @return yêu cầu đặc biệt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getSpecialRequest trả yêu cầu đặc biệt đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getSpecialRequest()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getSpecialRequest() { return specialRequest; }
    /**
     * Gán yêu cầu đặc biệt cho đối tượng java, chưa ghi database.
     * @param specialRequest yêu cầu đặc biệt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setSpecialRequest nhận tham số specialRequest rồi gán vào
    // trường this.specialRequest (yêu cầu đặc biệt). Phép gán cũng nằm trên dòng này. Đây là đổi
    // đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setSpecialRequest(String specialRequest)
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : specialRequest (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setSpecialRequest(String specialRequest) { this.specialRequest = specialRequest; }
    /**
     * Trả về thông tin các khách lưu trú đang lưu trong đối tượng java.
     * @return thông tin các khách lưu trú
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getGuestDetails trả thông tin các khách lưu trú đang có trong
    // đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: getGuestDetails()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/BookingDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Booking b)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getGuestDetails() { return guestDetails; }
    /**
     * Gán thông tin các khách lưu trú cho đối tượng java, chưa ghi database.
     * @param guestDetails thông tin các khách lưu trú
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setGuestDetails nhận tham số guestDetails rồi gán vào trường
    // this.guestDetails (thông tin các khách lưu trú). Phép gán cũng nằm trên dòng này. Đây là
    // đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Booking.java
    // HÀM HIỆN TẠI: setGuestDetails(String guestDetails)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setGuestDetails(String guestDetails) { this.guestDetails = guestDetails; }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp Booking.
}
