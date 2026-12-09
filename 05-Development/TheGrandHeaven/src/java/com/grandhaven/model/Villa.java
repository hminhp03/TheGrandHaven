/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/model/Villa.java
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
 * FILE       : src/java/com/grandhaven/model/Villa.java
 * VAI TRÒ    : Model chứa dữ liệu Java; setter chưa tự ghi database.
 * BẮT ĐẦU    : Ctrl+F tìm getVillaId; setVillaId; getVillaCategoryId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt Villa vào com.grandhaven.model, để Java nhận diện đúng tên đầy đủ và
//   tầng chứa lớp.
package com.grandhaven.model;

/**
 * Thực thể ánh xạ bảng [villa], lưu thông tin định danh và trạng thái vận hành của villa vật lý.
 * 
 * Layer: Model
 * Module: 2
 * UC: UC08, UC09
 * BR: Data BR #11, #13, #14
 * @author Phan Hải Minh
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp Villa ánh xạ dữ liệu bảng villa; các field/getter/setter
//   chưa tự ghi SQL.
public class Villa {
// Khóa villa vật lý và FK villa_category_id xác định villa thuộc nhóm sản phẩm nào.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private villaId kiểu int để giữ mã villa. DAO dùng
    //   getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int villaId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private villaCategoryId kiểu int để giữ mã loại
    //   villa. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int villaCategoryId;
// Mã phòng hiển thị tại quầy; hai trạng thái dưới đây phục vụ hai bộ phận vận hành riêng biệt.
// Trạng thái lễ tân phản ánh trống/đang ở/đến/trả hoặc bị khóa dịch vụ.
// Trạng thái buồng phòng phản ánh Clean/Dirty và là điều kiện để có thể giao khách.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private villaNumber kiểu String để giữ số villa hiển
    //   thị. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private String villaNumber;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private frontDeskStatus kiểu String để giữ trạng
    //   thái villa ở bộ phận lễ tân. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp
    //   lệ hay lưu database.
    private String frontDeskStatus;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private housekeepingStatus kiểu String để giữ trạng
    //   thái vệ sinh villa. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private String housekeepingStatus;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private notes kiểu String để giữ ghi chú. DAO dùng
    //   getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private String notes;
// Cờ ngừng khai thác; không xóa bản ghi villa để giữ lịch sử room_booking tham chiếu.
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private active kiểu boolean để giữ cờ villa còn được
    //   sử dụng. Khởi tạo bằng true (đúng). DAO dùng getter/setter để ánh xạ; field chưa tự kiểm
    //   tra hợp lệ hay lưu database.
    private boolean active = true;

    /**
     * Tạo đối tượng villa bằng constructor.
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng Villa để các bước sau điền dữ liệu.
    // Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định
    // hoặc giá trị khởi tạo đã khai báo.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: Villa()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public Villa() {}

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
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: getVillaId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : update(Villa villa)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getVillaId() { return villaId; }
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
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: setVillaId(int villaId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setVillaId(int villaId) { this.villaId = villaId; }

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
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: getVillaCategoryId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : insert(Villa villa)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : update(Villa villa)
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
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: setVillaCategoryId(int villaCategoryId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    /**
     * Trả về số villa hiển thị đang lưu trong đối tượng java.
     * @return số villa hiển thị
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getVillaNumber trả số villa hiển thị đang có trong đối tượng.
    // Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển
    // trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: getVillaNumber()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : insert(Villa villa)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : update(Villa villa)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getVillaNumber() { return villaNumber; }
    /**
     * Gán số villa hiển thị cho đối tượng java, chưa ghi database.
     * @param villaNumber số villa hiển thị
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setVillaNumber nhận tham số villaNumber rồi gán vào trường
    // this.villaNumber (số villa hiển thị). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng
    // trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: setVillaNumber(String villaNumber)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }

    /**
     * Trả về trạng thái villa ở bộ phận lễ tân đang lưu trong đối tượng java.
     * @return trạng thái villa ở bộ phận lễ tân
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getFrontDeskStatus trả trạng thái villa ở bộ phận lễ tân đang
    // có trong đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại
    // tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: getFrontDeskStatus()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getFrontDeskStatus() { return frontDeskStatus; }
    /**
     * Gán trạng thái villa ở bộ phận lễ tân cho đối tượng java, chưa ghi database.
     * @param frontDeskStatus trạng thái villa ở bộ phận lễ tân
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setFrontDeskStatus nhận tham số frontDeskStatus rồi gán vào
    // trường this.frontDeskStatus (trạng thái villa ở bộ phận lễ tân). Phép gán cũng nằm trên
    // dòng này. Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến
    // DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: setFrontDeskStatus(String frontDeskStatus)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setFrontDeskStatus(String frontDeskStatus) { this.frontDeskStatus = frontDeskStatus; }

    /**
     * Trả về trạng thái vệ sinh villa đang lưu trong đối tượng java.
     * @return trạng thái vệ sinh villa
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getHousekeepingStatus trả trạng thái vệ sinh villa đang có
    // trong đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại
    // tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: getHousekeepingStatus()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getHousekeepingStatus() { return housekeepingStatus; }
    /**
     * Gán trạng thái vệ sinh villa cho đối tượng java, chưa ghi database.
     * @param housekeepingStatus trạng thái vệ sinh villa
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setHousekeepingStatus nhận tham số housekeepingStatus rồi gán
    // vào trường this.housekeepingStatus (trạng thái vệ sinh villa). Phép gán cũng nằm trên dòng
    // này. Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO
    // có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: setHousekeepingStatus(String housekeepingStatus)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setHousekeepingStatus(String housekeepingStatus) { this.housekeepingStatus = housekeepingStatus; }

    /**
     * Đọc cờ cờ villa còn được sử dụng đang lưu trong đối tượng java.
     * @return cờ villa còn được sử dụng
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter isActive trả cờ villa còn được sử dụng đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: isActive()
    // DỮ LIỆU   : Đây là getter/setter, không gửi HTTP và không gọi DAO.
    // MỞ JSP    : web/views/booking/my-bookings.jsp
    // TỪ KHÓA   : active (tìm biểu thức EL hoặc phần tử dùng dữ liệu).
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public boolean isActive() { return active; }
    /**
     * Gán cờ villa còn được sử dụng cho đối tượng java, chưa ghi database.
     * @param active cờ villa còn được sử dụng
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setActive nhận tham số active rồi gán vào trường this.active
    // (cờ villa còn được sử dụng). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ
    // nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: setActive(boolean active)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setActive(boolean active) { this.active = active; }

    /**
     * Trả về ghi chú đang lưu trong đối tượng java.
     * @return ghi chú
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getNotes trả ghi chú đang có trong đối tượng. Cả khai báo và
    // return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang; DAO/Service
    // đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: getNotes()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : insert(Villa villa)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : update(Villa villa)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getNotes() { return notes; }
    /**
     * Gán ghi chú cho đối tượng java, chưa ghi database.
     * @param notes ghi chú
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setNotes nhận tham số notes rồi gán vào trường this.notes
    // (ghi chú). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ nhớ; khi cần lưu,
    // Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/Villa.java
    // HÀM HIỆN TẠI: setNotes(String notes)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : mapRow(ResultSet rs)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setNotes(String notes) { this.notes = notes; }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp Villa.
}
