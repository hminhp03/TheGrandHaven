/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/dao/VillaDao.java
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
 * FILE       : src/java/com/grandhaven/dao/VillaDao.java
 * VAI TRÒ    : DAO interface khai báo thao tác dữ liệu; xem DaoImpl để đọc SQL.
 * BẮT ĐẦU    : Ctrl+F tìm updateStatusForCheckout.
 * M5 1       : Đọc để nói luồng chính.
 * M5 2       : Đọc để nói luồng phụ và validate.
 * M5 3       : Lời giải thích cho dòng hoặc đoạn code ngay bên dưới.
 * M5 4       : Xem MỞ FILE, TÌM HÀM và CẦN CHỈ để mở bước tiếp theo.
 * CÁCH ĐỌC   : Đọc comment, chỉ câu lệnh thật, rồi theo M5 4 đi tiếp.
 */

package com.grandhaven.dao;

import com.grandhaven.dto.request.VillaFilter;
import com.grandhaven.dto.response.EligibleVillaResponse;
import com.grandhaven.dto.response.VillaBoardResponse;
import com.grandhaven.dto.response.VillaHistoryRowResponse;
import com.grandhaven.dto.response.VillaTileResponse;
import com.grandhaven.dto.response.VillaInventoryPage;
import com.grandhaven.model.Villa;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * VillaDao — Module 2 sở hữu trạng thái front desk.
 *
 * <p>Layer: DAO · Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú · UC: UC07, UC08, UC09
 * <p>BR: BR-09, Data BR #11, #14 · ADR: ADR-M2-002, ADR-M2-006
 *
 * @version 1.0
 * @author Phan Hải Minh
 */
public interface VillaDao {

    /**
     * Số suất còn trống theo loại villa cho khoảng [checkIn, checkOut). Chỉ đọc, không khoá.
     * Số suất = số villa resort sở hữu của loại đó (đang khai thác, không Out of Order / Out of Service)
     * trừ số suất đã bán trong cùng đêm đông nhất. Villa vật lý chưa được gán lúc đặt phòng.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: countAvailableByCategory(LocalDate checkIn,LocalDate checkOut)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countAvailableByCategory(LocalDate checkIn,LocalDate checkOut)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    java.util.Map<Integer, Integer> countAvailableByCategory(LocalDate checkIn, LocalDate checkOut)
            throws SQLException;

    /**
     * Khóa dòng loại villa trong transaction đặt phòng, dùng làm mutex để hai khách
     * không thể cùng giữ suất cuối cùng của một loại.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: lockCategory(Connection conn,int categoryId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : lockCategory(Connection conn,int categoryId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    void lockCategory(Connection conn, int categoryId) throws SQLException;

    /**
     * Số suất còn trống của một loại villa cho [checkIn, checkOut), tính cả các room_booking vừa ghi
     * trong cùng transaction.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: countFreeSlots(Connection conn,int categoryId,LocalDate checkIn,LocalDate checkOut)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countFreeSlots(Connection conn,int categoryId,LocalDate checkIn,LocalDate checkOut)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int countFreeSlots(Connection conn, int categoryId, LocalDate checkIn, LocalDate checkOut)
            throws SQLException;

    /**
     * Kiểm tra villa vật lý có được gán cho room_booking khác trùng khoảng ngày hay không.
     * Villa chỉ được gán ở check-in nên booking chưa nhận phòng chưa gắn với một villa cụ thể.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: hasOverlap(Connection conn,int villaId,LocalDateTime now,LocalDate checkIn,LocalDate checkOut,Integer excludeRoomBookingId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : hasOverlap(Connection conn,int villaId,LocalDateTime now,LocalDate checkIn,LocalDate checkOut,Integer excludeRoomBookingId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    boolean hasOverlap(Connection conn, int villaId, LocalDateTime now,
                       LocalDate checkIn, LocalDate checkOut,
                       Integer excludeRoomBookingId) throws SQLException;

    /**
     * Tìm villa vật lý lễ tân có thể gán lúc check-in: đúng loại đã đặt, đang khai thác,
     * trạng thái Vacant + Clean và chưa có khách lưu trú.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findEligibleForCheckIn(int categoryId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findEligibleForCheckIn(int categoryId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<EligibleVillaResponse> findEligibleForCheckIn(int categoryId) throws SQLException;

    /**
     * Chuyển front_desk_status sang Occupied khi giao villa cho khách.
     * @return số dòng được cập nhật (0 nghĩa là trạng thái đã đổi trước đó)
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: occupy(Connection conn,int villaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : occupy(Connection conn,int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int occupy(Connection conn, int villaId) throws SQLException;

    /**
     * Đổi front_desk_status theo bảng chuyển trạng thái ADR-M2-006.
     * @return số dòng được cập nhật (0 nghĩa là thao tác so sánh-cập nhật thất bại)
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: compareAndSetFrontDesk(Connection conn,int villaId,String fromStatus,String toStatus)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : compareAndSetFrontDesk(Connection conn,int villaId,String fromStatus,String toStatus)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int compareAndSetFrontDesk(Connection conn, int villaId,
                               String fromStatus, String toStatus) throws SQLException;

    /**
     * Đổi housekeeping_status giữa Clean và Dirty theo giá trị hiện tại.
     * @return số dòng được cập nhật (0 nghĩa là trạng thái đã thay đổi đồng thời)
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: compareAndSetHousekeeping(Connection conn,int villaId,String fromStatus,String toStatus)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : compareAndSetHousekeeping(Connection conn,int villaId,String fromStatus,String toStatus)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int compareAndSetHousekeeping(Connection conn, int villaId,
                                  String fromStatus, String toStatus) throws SQLException;

    /** Module 5: giải phóng villa và chuyển sang Dirty trong transaction check-out. */
    // --------------------------------------------------------------------------
    // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
    // --------------------------------------------------------------------------
    //
    // [M5 3 - GIẢI THÍCH CODE] Hàm updateStatusForCheckout dùng để đưa villa vừa trả về
    // front_desk_status Vacant và housekeeping_status Dirty. Đọc các tham số để xác định dữ liệu
    // đầu vào; các dòng bên dưới cho biết kết quả được tính, lấy từ DAO hay ghi xuống database.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: updateStatusForCheckout(Connection conn,int villaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : updateStatusForCheckout(Connection conn,int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // [M5 3 - GIẢI THÍCH CODE]
    //
    // ĐIỂM TRÌNH BÀY VIEW ↔ DB: updateStatusForCheckout(Connection conn,int villaId) là hợp đồng
    // nhận Connection conn,int villaId và trả void. Interface chưa chạy nghiệp vụ/SQL; đối tượng
    // Impl được khởi tạo ở nơi khai báo dependency mới thực hiện.
    //
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // MỞ FILE : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM : updateStatusForCheckout
    // CHỌN ĐÚNG THAM SỐ: updateStatusForCheckout(Connection conn,int villaId)
    // CHIỀU VỀ: Kết quả quay về câu gọi tại ServiceImpl/Servlet. Giữa interface và Impl không có
    // một HTTP request mới.
    //
    // --------------------------------------------------------------------------
    void updateStatusForCheckout(Connection conn, int villaId) throws SQLException;

    /**
     * Q-BOARD: villa board của lễ tân (UC09). Tile được lọc theo {@code filter}
     * nhưng bộ đếm theo trạng thái luôn tính trên toàn bộ villa đang khai thác.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findBoard(VillaFilter filter)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findBoard(VillaFilter filter)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    VillaBoardResponse findBoard(VillaFilter filter) throws SQLException;

    /** UC04: tìm kiếm, lọc và phân trang danh sách villa cho màn quản trị. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: searchInventory(VillaFilter filter)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : searchInventory(VillaFilter filter)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    VillaInventoryPage searchInventory(VillaFilter filter) throws SQLException;

    /** @return villa_id mới */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: insert(Villa villa)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : insert(Villa villa)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int insert(Villa villa) throws SQLException;

    /** Cập nhật loại, tầng, ghi chú (không đụng trạng thái vận hành). */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: update(Villa villa)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : update(Villa villa)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    void update(Villa villa) throws SQLException;

    /** Kiểm tra số villa đã được bản ghi villa khác sử dụng hay chưa. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: existsByNumber(String villaNumber,int excludeVillaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : existsByNumber(String villaNumber,int excludeVillaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    boolean existsByNumber(String villaNumber, int excludeVillaId) throws SQLException;

    /** Bật hoặc tắt trạng thái khai thác của villa. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: setActive(int villaId,boolean active)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : setActive(int villaId,boolean active)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    void setActive(int villaId, boolean active) throws SQLException;

    /**
     * Mức ảnh hưởng khi ngừng khai thác villa: khách đang ở villa này (Checked-In) cộng số suất đã bán của loại
     * vượt quá sức chứa còn lại của loại sau khi bỏ villa này.
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: countOpenBookings(int villaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countOpenBookings(int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int countOpenBookings(int villaId) throws SQLException;

    /** Lấy tên khách đang ở villa; trả null nếu villa hiện không có khách. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findCheckedInGuestName(Connection conn,int villaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findCheckedInGuestName(Connection conn,int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    String findCheckedInGuestName(Connection conn, int villaId) throws SQLException;

    /** Lấy ngày trả phòng của booking đang ở villa; trả null nếu villa chưa có khách. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findCheckedInCheckOut(Connection conn,int villaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findCheckedInCheckOut(Connection conn,int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    java.time.LocalDate findCheckedInCheckOut(Connection conn, int villaId) throws SQLException;

    /** Chuyển villa Occupied sang Departure nếu booking đang ở đó có ngày trả phòng hôm nay. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: markDepartures(Connection conn,LocalDate today)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : markDepartures(Connection conn,LocalDate today)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int markDepartures(Connection conn, LocalDate today) throws SQLException;

    /**
     * Data BR #15: với mỗi loại villa có booking Confirmed đến trong {@code today}, đánh dấu số villa Vacant cần
     * chuẩn bị thành Expected Arrival (ưu tiên Clean rồi theo số villa). Villa được chọn theo loại vì chỉ gán cụ thể
     * khi check-in; các villa đã Expected Arrival được tính vào số lượng cần chuẩn bị.
     *
     * @return number of villas changed
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: markExpectedArrivals(Connection conn,LocalDate today)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : markExpectedArrivals(Connection conn,LocalDate today)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int markExpectedArrivals(Connection conn, LocalDate today) throws SQLException;

    /**
     * Trả villa Expected Arrival về Vacant nếu không còn booking Confirmed trong {@code today} cần chuẩn bị
     * (khách đã check-in nơi khác, bị hủy/no-show hoặc cờ thuộc ngày trước); ưu tiên giữ các villa Clean.
     *
     * @return number of villas released
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: releaseExpectedArrivals(Connection conn,LocalDate today)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : releaseExpectedArrivals(Connection conn,LocalDate today)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int releaseExpectedArrivals(Connection conn, LocalDate today) throws SQLException;

    /** Tìm villa theo ID. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findById(int villaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findById(int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    Villa findById(int villaId) throws SQLException;

    /** UC09: villa còn maintenance_report chưa Resolved. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: hasOpenMaintenance(Connection conn,int villaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : hasOpenMaintenance(Connection conn,int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    boolean hasOpenMaintenance(Connection conn, int villaId) throws SQLException;

    /** Đếm số villa Vacant + Clean, chưa có khách, theo từng loại ngay lúc truy vấn. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: countEligibleByCategory()
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countEligibleByCategory()
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    Map<Integer, Integer> countEligibleByCategory() throws SQLException;

    /**
     * Lấy các villa đang khai thác thuộc một loại, kèm khả năng gán ngay và lý do không đủ điều kiện
     * (dọn phòng, bảo trì hoặc đang có khách).
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findCategoryVillas(int categoryId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findCategoryVillas(int categoryId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<EligibleVillaResponse> findCategoryVillas(int categoryId) throws SQLException;

    /** Lấy một ô villa trên bảng trạng thái; trả null nếu không tồn tại hoặc đã ngừng khai thác. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findTile(int villaId)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findTile(int villaId)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    VillaTileResponse findTile(int villaId) throws SQLException;

    /** Lấy villa đang khai thác cần chú ý vì bảo trì, bẩn hoặc đang trong trạng thái trả phòng. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findAttentionVillas()
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findAttentionVillas()
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<VillaTileResponse> findAttentionVillas() throws SQLException;

    /** Lấy các kỳ lưu trú gần nhất của villa, sắp xếp mới nhất trước. */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: findHistory(int villaId,int limit)
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : findHistory(int villaId,int limit)
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    List<VillaHistoryRowResponse> findHistory(int villaId, int limit) throws SQLException;

    /** Trả tổng số villa đang khai thác và số villa đang có khách (Occupied hoặc Departure). */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: countOccupancy()
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countOccupancy()
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    int[] countOccupancy() throws SQLException;

    /**
     * Đếm villa đang khai thác theo cặp trạng thái lễ tân/dọn phòng; khóa có dạng
     * {@code "Vacant|Clean"}, {@code "Occupied|Dirty"}…
     */
    // --------------------------------------------------------------------------
    // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
    //
    // ĐANG XEM  : src/java/com/grandhaven/dao/VillaDao.java
    // HÀM HIỆN TẠI: countStatusMatrix()
    // MỞ FILE   : src/java/com/grandhaven/dao/impl/VillaDaoImpl.java
    // TÌM HÀM   : countStatusMatrix()
    // CÁCH TÌM  : Ctrl+F tên hàm; chọn khai báo đúng tham số, bỏ qua kết quả trong comment.
    // CẦN CHỈ   : Đây là hợp đồng. Mở Impl cùng hàm để đọc phần thực thi; interface chưa chạy
    // SQL/nghiệp vụ.
    //
    // --------------------------------------------------------------------------
    Map<String, Integer> countStatusMatrix() throws SQLException;
}
