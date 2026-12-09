/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/model/RoomBooking.java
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
 * FILE       : src/java/com/grandhaven/model/RoomBooking.java
 * VAI TRÒ    : Model chứa dữ liệu Java; setter chưa tự ghi database.
 * BẮT ĐẦU    : Ctrl+F tìm getRoomBookingId; setRoomBookingId; getBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt RoomBooking vào com.grandhaven.model, để Java nhận diện đúng tên đầy
//   đủ và tầng chứa lớp.
package com.grandhaven.model;

// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDateTime để mang thời điểm có ngày và giờ.
import java.time.LocalDateTime;

/**
 * Thực thể ánh xạ bảng [room_booking], liên kết booking với loại villa và villa vật lý khi nhận phòng.
 * 
 * Layer: Model
 * Module: 2
 * UC: UC07, UC08, UC10
 * BR: Data BR #11
 * @author Phan Hải Minh
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp RoomBooking ánh xạ dữ liệu bảng room_booking; các
//   field/getter/setter chưa tự ghi SQL.
public class RoomBooking {
// PK của suất lưu trú; booking_id nối tới booking và villa_category_id ghi loại khách đã đặt.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private roomBookingId kiểu int để giữ mã của từng
    //   phòng đặt. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private int roomBookingId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private bookingId kiểu int để giữ mã lượt đặt tổng.
    //   DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int bookingId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private villaCategoryId kiểu int để giữ mã loại
    //   villa. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int villaCategoryId;
    /** Villa vật lý; null cho tới khi lễ tân gán villa lúc check-in. */
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private villaId kiểu Integer để giữ mã villa. DAO
    //   dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private Integer villaId;
// Bản chụp số phòng được giao để hiển thị/lưu lịch sử cùng FK villa_id.
// Thời điểm thực nhận/trả phòng, khác với ngày dự kiến check_in_date/check_out_date trong booking.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private assignedVillaNumber kiểu String để giữ số
    //   villa đã phân cho phòng đặt. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp
    //   lệ hay lưu database.
    private String assignedVillaNumber;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private checkInActual kiểu LocalDateTime để giữ thời
    //   điểm nhận phòng thực tế. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ
    //   hay lưu database.
    private LocalDateTime checkInActual;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private checkOutActual kiểu LocalDateTime để giữ
    //   thời điểm trả phòng thực tế. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp
    //   lệ hay lưu database.
    private LocalDateTime checkOutActual;
// Trạng thái của từng suất ở (Reserved, Checked-In, Checked-Out), không phải trạng thái thanh toán booking.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private status kiểu String để giữ trạng thái đang xử
    //   lý. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private String status;

    /**
     * Tạo đối tượng roombooking bằng constructor.
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng RoomBooking để các bước sau điền dữ
    // liệu. Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc
    // định hoặc giá trị khởi tạo đã khai báo.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: RoomBooking()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public RoomBooking() {}

    /**
     * Trả về mã của từng phòng đặt đang lưu trong đối tượng java.
     * @return mã của từng phòng đặt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getRoomBookingId trả mã của từng phòng đặt đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: getRoomBookingId()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/checkout/invoice.jsp
    // TỪ KHÓA   : roomBookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ JSP    : web/views/checkout/summary.jsp
    // TỪ KHÓA   : roomBookingId (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getRoomBookingId() { return roomBookingId; }
    /**
     * Gán mã của từng phòng đặt cho đối tượng java, chưa ghi database.
     * @param roomBookingId mã của từng phòng đặt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setRoomBookingId nhận tham số roomBookingId rồi gán vào
    // trường this.roomBookingId (mã của từng phòng đặt). Phép gán cũng nằm trên dòng này. Đây là
    // đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: setRoomBookingId(int roomBookingId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CẦN CHỈ: câu gọi setRoomBookingId và biến nhận/cấp giá trị roomBookingId.
      //
      // --------------------------------------------------------------------------
 this.roomBookingId = roomBookingId; }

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
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: getBookingId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
    // TÌM HÀM   : getFolios(int accountId,Integer roomBookingId)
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
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : complete
      // CẦN CHỈ: câu gọi getBookingId và biến nhận/cấp giá trị bookingId.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN CHỈ: câu gọi getBookingId và biến nhận/cấp giá trị bookingId.
      //
      // --------------------------------------------------------------------------
 return bookingId; }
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
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: setBookingId(int bookingId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CẦN CHỈ: câu gọi setBookingId và biến nhận/cấp giá trị bookingId.
      //
      // --------------------------------------------------------------------------
 this.bookingId = bookingId; }

    /**
     * Trả về mã loại villa đang lưu trong đối tượng java.
     * @return mã loại villa
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getVillaCategoryId trả mã loại villa đang có trong đối tượng.
    // Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    // trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: getVillaCategoryId()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getVillaCategoryId() { return villaCategoryId; }
    /**
     * Gán mã loại villa cho đối tượng java, chưa ghi database.
     * @param villaCategoryId mã loại villa
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setVillaCategoryId nhận tham số villaCategoryId rồi gán vào
    // trường this.villaCategoryId (mã loại villa). Phép gán cũng nằm trên dòng này. Đây là đổi
    // đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: setVillaCategoryId(int villaCategoryId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setVillaCategoryId(int villaCategoryId) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setVillaCategoryId(int villaCategoryId) là setter cho
      // villaCategoryId.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CẦN CHỈ: câu gọi setVillaCategoryId và biến nhận/cấp giá trị villaCategoryId.
      //
      // --------------------------------------------------------------------------
 this.villaCategoryId = villaCategoryId; }

    /**
     * Trả về mã villa đang lưu trong đối tượng java.
     * @return mã villa
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getVillaId trả mã villa đang có trong đối tượng. Cả khai báo
    // và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    // DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: getVillaId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public Integer getVillaId() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getVillaId() là getter cho villaId.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : complete
      // CẦN CHỈ: câu gọi getVillaId và biến nhận/cấp giá trị villaId.
      //
      // --------------------------------------------------------------------------
 return villaId; }
    /**
     * Gán mã villa cho đối tượng java, chưa ghi database.
     * @param villaId mã villa
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setVillaId nhận tham số villaId rồi gán vào trường
    // this.villaId (mã villa). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ
    // nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: setVillaId(Integer villaId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setVillaId(Integer villaId) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setVillaId(Integer villaId) là setter cho villaId.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CẦN CHỈ: câu gọi setVillaId và biến nhận/cấp giá trị villaId.
      //
      // --------------------------------------------------------------------------
 this.villaId = villaId; }

    /**
     * Trả về số villa đã phân cho phòng đặt đang lưu trong đối tượng java.
     * @return số villa đã phân cho phòng đặt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getAssignedVillaNumber trả số villa đã phân cho phòng đặt
    // đang có trong đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính
    // lại tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: getAssignedVillaNumber()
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
    public String getAssignedVillaNumber() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getAssignedVillaNumber() là getter cho assignedVillaNumber.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN CHỈ: câu gọi getAssignedVillaNumber và biến nhận/cấp giá trị assignedVillaNumber.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/GuestFolioServiceImpl.java
      // TÌM HÀM : getFolios
      // CẦN CHỈ: câu gọi getAssignedVillaNumber và biến nhận/cấp giá trị assignedVillaNumber.
      //
      // --------------------------------------------------------------------------
 return assignedVillaNumber; }
    /**
     * Gán số villa đã phân cho phòng đặt cho đối tượng java, chưa ghi database.
     * @param assignedVillaNumber số villa đã phân cho phòng đặt
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setAssignedVillaNumber nhận tham số assignedVillaNumber rồi
    // gán vào trường this.assignedVillaNumber (số villa đã phân cho phòng đặt). Phép gán cũng nằm
    // trên dòng này. Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối
    // tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: setAssignedVillaNumber(String assignedVillaNumber)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setAssignedVillaNumber(String assignedVillaNumber) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setAssignedVillaNumber(String assignedVillaNumber) là setter cho
      // assignedVillaNumber.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CẦN CHỈ: câu gọi setAssignedVillaNumber và biến nhận/cấp giá trị assignedVillaNumber.
      //
      // --------------------------------------------------------------------------
 this.assignedVillaNumber = assignedVillaNumber; }

    /**
     * Trả về thời điểm nhận phòng thực tế đang lưu trong đối tượng java.
     * @return thời điểm nhận phòng thực tế
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getCheckInActual trả thời điểm nhận phòng thực tế đang có
    // trong đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại
    // tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: getCheckInActual()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public LocalDateTime getCheckInActual() { return checkInActual; }
    /**
     * Gán thời điểm nhận phòng thực tế cho đối tượng java, chưa ghi database.
     * @param checkInActual thời điểm nhận phòng thực tế
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setCheckInActual nhận tham số checkInActual rồi gán vào
    // trường this.checkInActual (thời điểm nhận phòng thực tế). Phép gán cũng nằm trên dòng này.
    // Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: setCheckInActual(LocalDateTime checkInActual)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCheckInActual(LocalDateTime checkInActual) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setCheckInActual(LocalDateTime checkInActual) là setter cho
      // checkInActual.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CẦN CHỈ: câu gọi setCheckInActual và biến nhận/cấp giá trị checkInActual.
      //
      // --------------------------------------------------------------------------
 this.checkInActual = checkInActual; }

    /**
     * Trả về thời điểm trả phòng thực tế đang lưu trong đối tượng java.
     * @return thời điểm trả phòng thực tế
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getCheckOutActual trả thời điểm trả phòng thực tế đang có
    // trong đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại
    // tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: getCheckOutActual()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public LocalDateTime getCheckOutActual() { return checkOutActual; }
    /**
     * Gán thời điểm trả phòng thực tế cho đối tượng java, chưa ghi database.
     * @param checkOutActual thời điểm trả phòng thực tế
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setCheckOutActual nhận tham số checkOutActual rồi gán vào
    // trường this.checkOutActual (thời điểm trả phòng thực tế). Phép gán cũng nằm trên dòng này.
    // Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có
    // INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: setCheckOutActual(LocalDateTime checkOutActual)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setCheckOutActual(LocalDateTime checkOutActual) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setCheckOutActual(LocalDateTime checkOutActual) là setter cho
      // checkOutActual.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CẦN CHỈ: câu gọi setCheckOutActual và biến nhận/cấp giá trị checkOutActual.
      //
      // --------------------------------------------------------------------------
 this.checkOutActual = checkOutActual; }

    /**
     * Trả về trạng thái đang xử lý đang lưu trong đối tượng java.
     * @return trạng thái đang xử lý
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getStatus trả trạng thái đang xử lý đang có trong đối tượng.
    // Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    // trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: getStatus()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : summary(Connection connection,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getStatus() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getStatus() là getter cho status.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : summary
      // CẦN CHỈ: câu gọi getStatus và biến nhận/cấp giá trị status.
      //
      // --------------------------------------------------------------------------
 return status; }
    /**
     * Gán trạng thái đang xử lý cho đối tượng java, chưa ghi database.
     * @param status trạng thái đang xử lý
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setStatus nhận tham số status rồi gán vào trường this.status
    // (trạng thái đang xử lý). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ
    // nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/RoomBooking.java
    // HÀM HIỆN TẠI: setStatus(String status)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setStatus(String status) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setStatus(String status) là setter cho status.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/RoomBookingDaoImpl.java
      // TÌM HÀM : mapRow
      // CẦN CHỈ: câu gọi setStatus và biến nhận/cấp giá trị status.
      //
      // --------------------------------------------------------------------------
 this.status = status; }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp RoomBooking.
}
