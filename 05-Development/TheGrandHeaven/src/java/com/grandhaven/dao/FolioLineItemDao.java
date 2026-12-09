/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/FolioLineItemDao.java
 * VAI TRÒ: DAO interface: hợp đồng; mở Impl cùng hàm để thấy SQL.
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
 * FILE       : src/java/com/grandhaven/dao/FolioLineItemDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm findByFolioId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt FolioLineItemDao vào com.grandhaven.dao, để Java nhận diện đúng tên
//   đầy đủ và tầng chứa lớp.
package com.grandhaven.dao;

// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.model.FolioLineItem để dùng kiểu dữ liệu hoặc hợp
//   đồng FolioLineItem trong các khai báo và lời gọi phía dưới.
import com.grandhaven.model.FolioLineItem;
// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.List để khai báo danh sách có thứ tự.
import java.util.List;
// [M5 3 - GIẢI THÍCH CODE] Import java.util.Map để khai báo ánh xạ khóa và giá trị.
import java.util.Map;

/**
 * Data access operations for central Folio and folio line items.
 * Layer: DAO
 * Module: 6 (Integration with Module 5 Folio)
 * UC: UC28, UC30
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 * @since v1.0
 */
// [M5 3 - GIẢI THÍCH CODE] Interface FolioLineItemDao là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   insert, insertM4Charge, findByFolioId, delete, sumAmountByFolioIdAndModule,
//   getRevenueBreakdownByModule. Nó quy định dữ liệu nhận vào và kết quả trả ra, chưa thực hiện
//   nghiệp vụ hoặc SQL. Lớp FolioLineItemDaoImpl triển khai các hàm cùng tên; vì vậy cần mở Impl để
//   giải thích kết quả được tạo thế nào.
public interface FolioLineItemDao {
    /**
     * Inserts a new line item into folio_line_item table.
     * Returns generated line_item_id.
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng insert khai báo tên chức năng, dữ liệu đầu vào và kiểu kết
    // quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở FolioLineItemDaoImpl.java và
    // tìm đúng hàm insert để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
    // transaction của Service.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioLineItemDao.java
    // HÀM HIỆN TẠI: insert(Connection connection,FolioLineItem item)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int insert(Connection connection, FolioLineItem item) throws SQLException;

    /** Inserts a Module 4 charge using the schema's fixed source_module value. */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm insertM4Charge dùng để ghi dòng phí có nguồn M4 và nhận lại mã
    // dòng phí vừa tạo. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết
    // kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioLineItemDao.java
    // HÀM HIỆN TẠI: insertM4Charge(Connection connection,FolioLineItem item)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : insertM4Charge(Connection connection,FolioLineItem item)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int insertM4Charge(Connection connection, FolioLineItem item) throws SQLException;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : FolioLineItemDao.java / findByFolioId()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM    : findByFolioId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    /** Module 5: reads line items within an existing transaction. */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng
    // hợp hoặc hiển thị hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
    // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findByFolioId(Connection connection,int folioId) là hợp đồng nhận
    // Connection connection,int folioId và trả List<FolioLineItem>. Interface chưa chạy nghiệp
    // vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM : findByFolioId
    // CHỌN ĐÚNG THAM SỐ: findByFolioId(Connection connection,int folioId)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    List<FolioLineItem> findByFolioId(Connection connection, int folioId) throws SQLException;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : FolioLineItemDao.java / findByFolioId()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM    : findByFolioId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    /** Module 5: reads line items using a DAO-managed connection. */
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByFolioId dùng để lấy các bản ghi thuộc đúng folio để tổng
    //   hợp hoặc hiển thị hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
    //   cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    List<FolioLineItem> findByFolioId(int folioId) throws SQLException;

    /** Module 5: deletes a line item in the caller's transaction. */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm delete dùng để xóa đúng dòng phí theo mã truyền vào. Đọc các
    // tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ
    // DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioLineItemDao.java
    // HÀM HIỆN TẠI: delete(Connection connection,int lineItemId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : delete(Connection connection,int lineItemId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    void delete(Connection connection, int lineItemId) throws SQLException;

    /** BR-07: totals charges by source module. */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm sumAmountByFolioIdAndModule dùng để cộng tiền các dòng phí theo
    // folio và module phát sinh. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
    // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioLineItemDao.java
    // HÀM HIỆN TẠI: sumAmountByFolioIdAndModule(int folioId,String sourceModule)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : sumAmountByFolioIdAndModule(int folioId,String sourceModule)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    BigDecimal sumAmountByFolioIdAndModule(int folioId, String sourceModule) throws SQLException;

    /** UC24: revenue by source module for paid folios. */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm getRevenueBreakdownByModule dùng để tổng hợp phí theo module từ
    // folio đã Paid. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết
    // quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioLineItemDao.java
    // HÀM HIỆN TẠI: getRevenueBreakdownByModule()
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : getRevenueBreakdownByModule()
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    Map<String, BigDecimal> getRevenueBreakdownByModule() throws SQLException;

    /**
     * Updates folio total_minibar, total_laundry, and balance_due.
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateFolioTotals dùng để cộng khoản minibar và giặt ủi vào tổng
    // phí cùng số dư lưu ở folio. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới
    // cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioLineItemDao.java
    // HÀM HIỆN TẠI: updateFolioTotals(Connection connection,int folioId,BigDecimal minibarDelta,BigDecimal laundryDelta)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioLineItemDaoImpl.java
    // TÌM HÀM   : updateFolioTotals(Connection connection,int folioId,BigDecimal minibarDelta,BigDecimal laundryDelta)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    void updateFolioTotals(Connection connection, int folioId, BigDecimal minibarDelta, BigDecimal laundryDelta) throws SQLException;
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp FolioLineItemDao.
}
