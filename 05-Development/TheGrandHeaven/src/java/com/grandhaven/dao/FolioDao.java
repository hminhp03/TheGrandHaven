/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/FolioDao.java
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
 * FILE       : src/java/com/grandhaven/dao/FolioDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm findByRoomBookingId.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

// [M5 3 - GIẢI THÍCH CODE] Đặt FolioDao vào com.grandhaven.dao, để Java nhận diện đúng tên đầy đủ
//   và tầng chứa lớp.
package com.grandhaven.dao;

// [M5 3 - GIẢI THÍCH CODE] Import java.math.BigDecimal để tính và lưu tiền bằng số thập phân, tránh
//   sai số của double.
import java.math.BigDecimal;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.Connection để truy cập kết nối JDBC dùng cho truy vấn
//   hoặc transaction.
import java.sql.Connection;
// [M5 3 - GIẢI THÍCH CODE] Import java.sql.SQLException để chuyển lỗi JDBC lên tầng gọi.
import java.sql.SQLException;
// [M5 3 - GIẢI THÍCH CODE] Import com.grandhaven.model.Folio để dùng kiểu dữ liệu hoặc hợp đồng
//   Folio trong các khai báo và lời gọi phía dưới.
import com.grandhaven.model.Folio;

/**
 * DAO Interface for table {@code folio}: the guest folio opened for a stay (UC08 hands it to Module 5 / 6).
 *
 * <p>Layer: DAO
 * <p>Module: 2, 5, 6
 * <p>UC: UC08, UC28, UC30
 * <p>BR: BR-07, BR-10
 *
 * @author The Grand Haven Team
 */
// [M5 3 - GIẢI THÍCH CODE] Interface FolioDao là hợp đồng mà tầng gọi sử dụng, gồm các hàm
//   openIfAbsent, findById, findByRoomBookingId, insert, update, updateStatus. Nó quy định dữ liệu
//   nhận vào và kết quả trả ra, chưa thực hiện nghiệp vụ hoặc SQL. Lớp FolioDaoImpl triển khai các
//   hàm cùng tên; vì vậy cần mở Impl để giải thích kết quả được tạo thế nào.
public interface FolioDao {

    /**
     * Opens the folio of a stay when it has none yet (one folio per stay, {@code UQ_folio_room_booking}).
     *
     * @param bookingPaid what the guest already paid for the booking (deposit and/or balance)
     * @param balanceDue  what is still owed for the package when the folio opens
     * @return the rows inserted: 1 when the folio was opened, 0 when the stay already had one
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm openIfAbsent dùng để tạo folio Open cho phòng khi chưa tồn tại
    // hồ sơ phí. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
    // được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: openIfAbsent(Connection conn,int roomBookingId,BigDecimal packageCost,BigDecimal bookingPaid,BigDecimal balanceDue)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : openIfAbsent(Connection conn,int roomBookingId,BigDecimal packageCost,BigDecimal bookingPaid,BigDecimal balanceDue)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int openIfAbsent(Connection conn, int roomBookingId, BigDecimal packageCost, BigDecimal bookingPaid,
            // [M5 3 - GIẢI THÍCH CODE] Tiếp tục chữ ký hàm openIfAbsent: BigDecimal balanceDue)
            //   throws SQLException. Các tham số truyền vào cùng lời gọi, chưa có SQL được chạy ở
            //   đây.
            BigDecimal balanceDue) throws SQLException;

    /**
     * Đọc folio theo khóa chính để lấy thông tin phục vụ luồng đang gọi.
     * @param folioId mã hồ sơ chi phí (folio)
     * @return kết quả dữ liệu theo kiểu Folio của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng findById khai báo tên chức năng, dữ liệu đầu vào và kiểu
    // kết quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở FolioDaoImpl.java và tìm
    // đúng hàm findById để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
    // transaction của Service.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: findById(int folioId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : findById(int folioId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    Folio findById(int folioId) throws SQLException;

    /**
     * Đọc folio theo khóa chính để lấy thông tin phục vụ luồng đang gọi.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param folioId mã hồ sơ chi phí (folio)
     * @return kết quả dữ liệu theo kiểu Folio của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng findById khai báo tên chức năng, dữ liệu đầu vào và kiểu
    // kết quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở FolioDaoImpl.java và tìm
    // đúng hàm findById để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
    // transaction của Service.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: findById(Connection conn,int folioId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : findById(Connection conn,int folioId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    Folio findById(Connection conn, int folioId) throws SQLException;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : FolioDao.java / findByRoomBookingId()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM    : findByRoomBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    /**
     * Đọc folio của đúng phòng đặt để lập hóa đơn.
     * @param roomBookingId mã của từng phòng đặt
     * @return kết quả dữ liệu theo kiểu Folio của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByRoomBookingId dùng để đọc folio của đúng phòng đặt để lập
    //   hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
    //   được tính, lấy từ DAO hay ghi xuống database.
    Folio findByRoomBookingId(int roomBookingId) throws SQLException;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : FolioDao.java / findByRoomBookingId()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM    : findByRoomBookingId
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    /**
     * Đọc folio của đúng phòng đặt để lập hóa đơn.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param roomBookingId mã của từng phòng đặt
     * @return kết quả dữ liệu theo kiểu Folio của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm findByRoomBookingId dùng để đọc folio của đúng phòng đặt để lập
    // hóa đơn. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho biết kết quả
    // được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: findByRoomBookingId(Connection conn,int roomBookingId) là hợp đồng
    // nhận Connection conn,int roomBookingId và trả Folio. Interface chưa chạy nghiệp vụ/SQL; đối
    // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : findByRoomBookingId
    // CHỌN ĐÚNG THAM SỐ: findByRoomBookingId(Connection conn,int roomBookingId)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    Folio findByRoomBookingId(Connection conn, int roomBookingId) throws SQLException;

    /**
     * Ghi folio vào database bằng dữ liệu đối tượng truyền vào.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param folio đối tượng hồ sơ chi phí
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng insert khai báo tên chức năng, dữ liệu đầu vào và kiểu kết
    // quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở FolioDaoImpl.java và tìm đúng
    // hàm insert để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
    // transaction của Service.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: insert(Connection conn,Folio folio)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : insert(Connection conn,Folio folio)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    void insert(Connection conn, Folio folio) throws SQLException;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : FolioDao.java / update()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM    : update
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    /**
     * Cập nhật bản ghi folio bằng dữ liệu đối tượng truyền vào.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param folio đối tượng hồ sơ chi phí
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hợp đồng update khai báo tên chức năng, dữ liệu đầu vào và kiểu kết
    // quả để tầng gọi sử dụng. Dòng này chưa có xử lý hay SQL; mở FolioDaoImpl.java và tìm đúng
    // hàm update để chứng minh cách thực hiện. Connection nếu có giúp các DAO dùng chung
    // transaction của Service.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: update(Connection conn,Folio folio) là hợp đồng nhận Connection
    // conn,Folio folio và trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng Impl được khởi tạo
    // ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : update
    // CHỌN ĐÚNG THAM SỐ: update(Connection conn,Folio folio)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    void update(Connection conn, Folio folio) throws SQLException;

    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM   : FolioDao.java / updateStatus()
    // MỞ FILE    : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM    : updateStatus
    // CHỌN DÒNG  : dòng khai báo hàm, bỏ qua kết quả nằm trong comment
    // CẦN CHỈ    : câu SQL, điều kiện WHERE, lệnh gán dấu hỏi và executeQuery/executeUpdate
    // SAU ĐÓ     : theo M5 4 tại hàm vừa mở để đi thêm một bước
    //
    // --------------------------------------------------------------------------
    /**
     * Ghi trạng thái mới vào bản ghi được xác định bằng mã truyền vào.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param folioId mã hồ sơ chi phí (folio)
     * @param newStatus trạng thái mới cần lưu
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatus dùng để ghi trạng thái mới vào bản ghi được xác
    // định bằng mã truyền vào. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
    // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateStatus(Connection conn,int folioId,String newStatus) là hợp
    // đồng nhận Connection conn,int folioId,String newStatus và trả void. Interface chưa chạy
    // nghiệp vụ/SQL; đối tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : updateStatus
    // CHỌN ĐÚNG THAM SỐ: updateStatus(Connection conn,int folioId,String newStatus)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    void updateStatus(Connection conn, int folioId, String newStatus) throws SQLException;

    /**
     * Kiểm tra phòng còn ca spa scheduled hoặc pending payment.
     * @param roomBookingId mã của từng phòng đặt
     * @return kết quả dữ liệu theo kiểu boolean của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingSpaOrders dùng để kiểm tra phòng còn ca Spa Scheduled
    // hoặc Pending Payment. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
    // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: hasPendingSpaOrders(int roomBookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : hasPendingSpaOrders(int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    boolean hasPendingSpaOrders(int roomBookingId) throws SQLException;

    /**
     * Kiểm tra phòng còn ca spa scheduled hoặc pending payment.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param roomBookingId mã của từng phòng đặt
     * @return kết quả dữ liệu theo kiểu boolean của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingSpaOrders dùng để kiểm tra phòng còn ca Spa Scheduled
    // hoặc Pending Payment. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên dưới cho
    // biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: hasPendingSpaOrders(Connection conn,int roomBookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : hasPendingSpaOrders(Connection conn,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: hasPendingSpaOrders(Connection conn,int roomBookingId) là hợp đồng
    // nhận Connection conn,int roomBookingId và trả boolean. Interface chưa chạy nghiệp vụ/SQL; đối
    // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : hasPendingSpaOrders
    // CHỌN ĐÚNG THAM SỐ: hasPendingSpaOrders(Connection conn,int roomBookingId)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    boolean hasPendingSpaOrders(Connection conn, int roomBookingId) throws SQLException;

    /**
     * Kiểm tra phòng còn đơn ăn uống chưa đủ điều kiện hoàn tất checkout.
     * @param roomBookingId mã của từng phòng đặt
     * @return kết quả dữ liệu theo kiểu boolean của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingFbOrders dùng để kiểm tra phòng còn đơn ăn uống chưa
    // đủ điều kiện hoàn tất checkout. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
    // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: hasPendingFbOrders(int roomBookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : hasPendingFbOrders(int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    boolean hasPendingFbOrders(int roomBookingId) throws SQLException;

    /**
     * Kiểm tra phòng còn đơn ăn uống chưa đủ điều kiện hoàn tất checkout.
     * @param conn kết nối JDBC do tầng gọi truyền vào
     * @param roomBookingId mã của từng phòng đặt
     * @return kết quả dữ liệu theo kiểu boolean của thao tác này
     * @throws SQLException nếu thao tác JDBC thất bại
     */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm hasPendingFbOrders dùng để kiểm tra phòng còn đơn ăn uống chưa
    // đủ điều kiện hoàn tất checkout. Đọc các tham số để xác định dữ liệu đầu vào; các dòng bên
    // dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: hasPendingFbOrders(Connection conn,int roomBookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : hasPendingFbOrders(Connection conn,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: hasPendingFbOrders(Connection conn,int roomBookingId) là hợp đồng
    // nhận Connection conn,int roomBookingId và trả boolean. Interface chưa chạy nghiệp vụ/SQL; đối
    // tượng Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM : hasPendingFbOrders
    // CHỌN ĐÚNG THAM SỐ: hasPendingFbOrders(Connection conn,int roomBookingId)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    boolean hasPendingFbOrders(Connection conn, int roomBookingId) throws SQLException;

    /** Khoá và lấy folio Open của room_booking trong transaction của caller (M4). */
    // --------------------------------------------------------------------------
    // [M5 3 - GIẢI THÍCH CODE] Hàm findOpenByRoomBookingForUpdate dùng để lấy và khóa folio Open để
    // cập nhật phí trong cùng transaction. Đọc các tham số để xác định dữ liệu đầu vào; các dòng
    // bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/FolioDao.java
    // HÀM HIỆN TẠI: findOpenByRoomBookingForUpdate(Connection conn,int roomBookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/FolioDaoImpl.java
    // TÌM HÀM   : findOpenByRoomBookingForUpdate(Connection conn,int roomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    Integer findOpenByRoomBookingForUpdate(Connection conn, int roomBookingId) throws SQLException;
// [M5 3 - GIẢI THÍCH CODE] Đóng lớp FolioDao.
}
