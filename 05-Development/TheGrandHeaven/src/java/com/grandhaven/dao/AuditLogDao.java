/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/AuditLogDao.java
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
 * FILE       : src/java/com/grandhaven/dao/AuditLogDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm insert; countRecentEvents.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.dao;

import com.grandhaven.model.AuditLog;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * DAO Interface cho bảng audit_log.
 * Layer: DAO
 * Module: 1
 * UC: UC02, UC05
 * BR: BR-05
 *
 * @author TheGrandHaven Team
 */
public interface AuditLogDao {
    /** Inserts an audit entry in its own connection. */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng insert khai báo tên chức năng, dữ liệu đầu vào và kiểu kết
    // quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở AuditLogDaoImpl.java và tìm
    // đúng hàm insert để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
    // transaction của Service.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/AuditLogDao.java
    // HÀM HIỆN TẠI: insert(AuditLog auditLog)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : insert(AuditLog auditLog)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    void insert(AuditLog auditLog) throws SQLException;

    /** Inserts an audit entry in the caller's transaction so it commits or rolls back with the business change. */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng insert khai báo tên chức năng, dữ liệu đầu vào và kiểu kết
    // quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở AuditLogDaoImpl.java và tìm
    // đúng hàm insert để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
    // transaction của Service.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/AuditLogDao.java
    // HÀM HIỆN TẠI: insert(Connection connection,AuditLog auditLog)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : insert(Connection connection,AuditLog auditLog)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: insert(Connection connection,AuditLog auditLog) là hợp đồng nhận
    // Connection connection,AuditLog auditLog và trả void. Interface chưa chạy nghiệp vụ/SQL; đối
    // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM : insert
    // CHỌN ĐÚNG THAM SỐ: insert(Connection connection,AuditLog auditLog)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    void insert(Connection connection, AuditLog auditLog) throws SQLException;

    /** Counts audit events of one account and entity since a given time. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/AuditLogDao.java
    // HÀM HIỆN TẠI: countRecentEvents(Connection connection,int accountId,String entity,String event,LocalDateTime since)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/AuditLogDaoImpl.java
    // TÌM HÀM   : countRecentEvents(Connection connection,int accountId,String entity,String event,LocalDateTime since)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int countRecentEvents(Connection connection, int accountId, String entity,
            String event, LocalDateTime since) throws SQLException;
}
