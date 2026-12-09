/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/model/AuditLog.java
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
 * FILE       : src/java/com/grandhaven/model/AuditLog.java
 * VAI TRÒ    : Model chứa dữ liệu Java; setter chưa tự ghi database.
 * BẮT ĐẦU    : Ctrl+F tìm getLogId; setLogId; getAccountId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt AuditLog vào com.grandhaven.model, để Java nhận diện đúng tên đầy đủ
//   và tầng chứa lớp.
package com.grandhaven.model;

// [M5 3 - GIẢI THÍCH CODE] Import java.time.LocalDateTime để mang thời điểm có ngày và giờ.
import java.time.LocalDateTime;

/**
 * Entity mapping bảng [audit_log] trong resort.sql.
 * Layer: Model
 * Module: 1
 * UC: UC05
 * BR: BR-05
 *
 * @author TheGrandHaven Team
 */
// [M5 3 - GIẢI THÍCH CODE] Khai báo lớp AuditLog ánh xạ dữ liệu bảng audit_log; các
//   field/getter/setter chưa tự ghi SQL.
public class AuditLog {
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private logId kiểu int để giữ mã nhật ký kiểm toán.
    //   DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int logId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private accountId kiểu int để giữ mã tài khoản. DAO
    //   dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private int accountId;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private action kiểu String để giữ loại thao tác
    //   trong nhật ký. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private String action;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private entityAffected kiểu String để giữ đối tượng
    //   dữ liệu chịu tác động. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay
    //   lưu database.
    private String entityAffected;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private timestamp kiểu LocalDateTime để giữ thời
    //   điểm ghi nhật ký. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu
    //   database.
    private LocalDateTime timestamp;
    // [M5 3 - GIẢI THÍCH CODE] Khai báo trường private details kiểu String để giữ chi tiết thao
    //   tác. DAO dùng getter/setter để ánh xạ; field chưa tự kiểm tra hợp lệ hay lưu database.
    private String details;

    /**
     * Tạo đối tượng auditlog bằng constructor.
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Constructor tạo một đối tượng AuditLog để các bước sau điền dữ liệu.
    // Nếu thân rỗng, nó chưa kiểm tra nghiệp vụ hoặc lưu SQL; các field dùng giá trị mặc định
    // hoặc giá trị khởi tạo đã khai báo.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: AuditLog()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public AuditLog() {}

    /**
     * Trả về mã nhật ký kiểm toán đang lưu trong đối tượng java.
     * @return mã nhật ký kiểm toán
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getLogId trả mã nhật ký kiểm toán đang có trong đối tượng. Cả
    // khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    // DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: getLogId()
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public int getLogId() { return logId; }
    /**
     * Gán mã nhật ký kiểm toán cho đối tượng java, chưa ghi database.
     * @param logId mã nhật ký kiểm toán
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setLogId nhận tham số logId rồi gán vào trường this.logId (mã
    // nhật ký kiểm toán). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong bộ nhớ; khi
    // cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: setLogId(int logId)
    // KẾT THÚC  : Hàm này không gọi tiếp một hàm dự án đã xác định; không có bước DAO/Servlet tự
    // động phía sau.
    // MỞ LẠI LUỒNG: Nếu cần chọn lại một nút demo, về điểm vào sau (không phải lời gọi từ getter này):
    // MỞ FILE   : src/java/com/grandhaven/controller/checkout/GenerateInvoiceServlet.java
    // TÌM HÀM   : doGet(HttpServletRequest request,HttpServletResponse response)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setLogId(int logId) { this.logId = logId; }

    /**
     * Trả về mã tài khoản đang lưu trong đối tượng java.
     * @return mã tài khoản
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getAccountId trả mã tài khoản đang có trong đối tượng. Cả
    // khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    // DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: getAccountId()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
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
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
      // TÌM HÀM : insert
      // CẦN CHỈ: câu gọi getAccountId và biến nhận/cấp giá trị accountId.
      //
      // --------------------------------------------------------------------------
 return accountId; }
    /**
     * Gán mã tài khoản cho đối tượng java, chưa ghi database.
     * @param accountId mã tài khoản
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setAccountId nhận tham số accountId rồi gán vào trường
    // this.accountId (mã tài khoản). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong
    // bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: setAccountId(int accountId)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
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
      // TÌM HÀM : notifyGuest
      // CẦN CHỈ: câu gọi setAccountId và biến nhận/cấp giá trị accountId.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : audit
      // CẦN CHỈ: câu gọi setAccountId và biến nhận/cấp giá trị accountId.
      //
      // --------------------------------------------------------------------------
 this.accountId = accountId; }

    /**
     * Trả về loại thao tác trong nhật ký đang lưu trong đối tượng java.
     * @return loại thao tác trong nhật ký
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getAction trả loại thao tác trong nhật ký đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: getAction()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getAction() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getAction() là getter cho action.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
      // TÌM HÀM : insert
      // CẦN CHỈ: câu gọi getAction và biến nhận/cấp giá trị action.
      //
      // --------------------------------------------------------------------------
 return action; }
    /**
     * Gán loại thao tác trong nhật ký cho đối tượng java, chưa ghi database.
     * @param action loại thao tác trong nhật ký
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setAction nhận tham số action rồi gán vào trường this.action
    // (loại thao tác trong nhật ký). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng trong
    // bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: setAction(String action)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setAction(String action) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setAction(String action) là setter cho action.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : notifyGuest
      // CẦN CHỈ: câu gọi setAction và biến nhận/cấp giá trị action.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : audit
      // CẦN CHỈ: câu gọi setAction và biến nhận/cấp giá trị action.
      //
      // --------------------------------------------------------------------------
 this.action = action; }

    /**
     * Trả về đối tượng dữ liệu chịu tác động đang lưu trong đối tượng java.
     * @return đối tượng dữ liệu chịu tác động
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getEntityAffected trả đối tượng dữ liệu chịu tác động đang có
    // trong đối tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại
    // tiền hay chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: getEntityAffected()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getEntityAffected() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getEntityAffected() là getter cho entityAffected.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
      // TÌM HÀM : insert
      // CẦN CHỈ: câu gọi getEntityAffected và biến nhận/cấp giá trị entityAffected.
      //
      // --------------------------------------------------------------------------
 return entityAffected; }
    /**
     * Gán đối tượng dữ liệu chịu tác động cho đối tượng java, chưa ghi database.
     * @param entityAffected đối tượng dữ liệu chịu tác động
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setEntityAffected nhận tham số entityAffected rồi gán vào
    // trường this.entityAffected (đối tượng dữ liệu chịu tác động). Phép gán cũng nằm trên dòng
    // này. Đây là đổi đối tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO
    // có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: setEntityAffected(String entityAffected)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setEntityAffected(String entityAffected) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setEntityAffected(String entityAffected) là setter cho
      // entityAffected.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : notifyGuest
      // CẦN CHỈ: câu gọi setEntityAffected và biến nhận/cấp giá trị entityAffected.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : audit
      // CẦN CHỈ: câu gọi setEntityAffected và biến nhận/cấp giá trị entityAffected.
      //
      // --------------------------------------------------------------------------
 this.entityAffected = entityAffected; }

    /**
     * Trả về thời điểm ghi nhật ký đang lưu trong đối tượng java.
     * @return thời điểm ghi nhật ký
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getTimestamp trả thời điểm ghi nhật ký đang có trong đối
    // tượng. Cả khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay
    // chuyển trang; DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: getTimestamp()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public LocalDateTime getTimestamp() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getTimestamp() là getter cho timestamp.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
      // TÌM HÀM : insert
      // CẦN CHỈ: câu gọi getTimestamp và biến nhận/cấp giá trị timestamp.
      //
      // --------------------------------------------------------------------------
 return timestamp; }
    /**
     * Gán thời điểm ghi nhật ký cho đối tượng java, chưa ghi database.
     * @param timestamp thời điểm ghi nhật ký
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setTimestamp nhận tham số timestamp rồi gán vào trường
    // this.timestamp (thời điểm ghi nhật ký). Phép gán cũng nằm trên dòng này. Đây là đổi đối
    // tượng trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: setTimestamp(LocalDateTime timestamp)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setTimestamp(LocalDateTime timestamp) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setTimestamp(LocalDateTime timestamp) là setter cho timestamp.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : notifyGuest
      // CẦN CHỈ: câu gọi setTimestamp và biến nhận/cấp giá trị timestamp.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : audit
      // CẦN CHỈ: câu gọi setTimestamp và biến nhận/cấp giá trị timestamp.
      //
      // --------------------------------------------------------------------------
 this.timestamp = timestamp; }

    /**
     * Trả về chi tiết thao tác đang lưu trong đối tượng java.
     * @return chi tiết thao tác
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Getter getDetails trả chi tiết thao tác đang có trong đối tượng. Cả
    // khai báo và return nằm trên cùng dòng; Nó không tự SELECT, tính lại tiền hay chuyển trang;
    // DAO/Service đã gán dữ liệu trước đó.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: getDetails()
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public String getDetails() {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: getDetails() là getter cho details.
      // DỮ LIỆU RA: return giá trị đang có trong đối tượng. Getter không tự SELECT; với DTO đặt
      // trong request, JSP có thể đọc getter tương ứng qua EL.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
      // TÌM HÀM : insert
      // CẦN CHỈ: câu gọi getDetails và biến nhận/cấp giá trị details.
      //
      // --------------------------------------------------------------------------
 return details; }
    /**
     * Gán chi tiết thao tác cho đối tượng java, chưa ghi database.
     * @param details chi tiết thao tác
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Setter setDetails nhận tham số details rồi gán vào trường
    // this.details (chi tiết thao tác). Phép gán cũng nằm trên dòng này. Đây là đổi đối tượng
    // trong bộ nhớ; khi cần lưu, Service phải truyền đối tượng đến DAO có INSERT/UPDATE.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/model/AuditLog.java
    // HÀM HIỆN TẠI: setDetails(String details)
    // QUAY VỀ   : Chọn nơi đã gọi đúng hàm này trong luồng vừa demo:
    // QUAY FILE   : src/java/com/grandhaven/service/impl/AnalyticsServiceImpl.java
    // TÌM HÀM   : audit(Connection conn,int accountId,String action,String entity,int id)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : reconcilePayment(ReconcilePaymentRequest request,boolean sandboxRetry)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : complete(Connection connection,int roomBookingId,int folioId,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // QUAY FILE   : src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
    // TÌM HÀM   : confirmVietQrTransfer(int roomBookingId,String reference,String bankReference,int accountId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    //
    // --------------------------------------------------------------------------
    public void setDetails(String details) {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: setDetails(String details) là setter cho details.
      // DỮ LIỆU VÀO: tham số gán vào đối tượng ở RAM. Chưa UPDATE; muốn lưu, Service phải gọi DAO.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : notifyGuest
      // CẦN CHỈ: câu gọi setDetails và biến nhận/cấp giá trị details.
      //
      // QUAY VỀ FILE: src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java
      // TÌM HÀM : audit
      // CẦN CHỈ: câu gọi setDetails và biến nhận/cấp giá trị details.
      //
      // --------------------------------------------------------------------------
 this.details = details; }
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp AuditLog.
}
