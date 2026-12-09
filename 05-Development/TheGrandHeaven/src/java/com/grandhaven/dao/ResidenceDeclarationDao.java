package com.grandhaven.dao;

import com.grandhaven.dto.response.DeclarationRowResponse;
import com.grandhaven.model.ResidenceDeclaration;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * ResidenceDeclarationDao — Module 2.
 * DAO chỉ nhận / trả chuỗi ĐÃ MÃ HÓA.
 *
 * <p>Layer: DAO · Module: 2 · UC: UC08 · BR: BR-06, Data BR #5
 *
 * @version 1.0
 * @author Phan Hải Minh
 */
public interface ResidenceDeclarationDao {

    /** Ghi khai báo; id_number_encrypted phải được mã hóa trước khi gọi DAO. */
    int insert(Connection conn, ResidenceDeclaration declaration) throws SQLException;

    /** Lấy khai báo với số giấy tờ vẫn ở dạng mã hóa; Service phải che/giải mã trước khi trả cho giao diện. */
    List<ResidenceDeclaration> findByRoomBooking(int roomBookingId) throws SQLException;

    /** Đếm số khai báo đã có của suất ở trong transaction hiện tại. */
    int countByRoomBooking(Connection conn, int roomBookingId) throws SQLException;

    /** Xóa khai báo trước check-in; trả 0 dòng nếu suất ở đã chuyển sang Checked-In. */
    int deleteBeforeCheckIn(Connection conn, int declarationId,
                            int roomBookingId) throws SQLException;

    /** Kiểm tra fingerprint giấy tờ đã được dùng cho người khác trong cùng suất ở chưa. */
    boolean existsInRoomBooking(Connection conn, int roomBookingId, String idNumberHash) throws SQLException;

    /**
     * Kiểm tra booking Confirmed/Checked-In khác có kỳ ở giao với [checkIn, checkOut) đã khai cùng giấy tờ chưa.
     * Hiện check-in không chặn một người ở nhiều villa; lễ tân chỉ nhận cảnh báo qua {@link #findRowsSharingDocument}.
     * Trả booking_id bị trùng hoặc null.
     */
    Integer findOverlappingBookingId(Connection conn, String idNumberHash, int excludeRoomBookingId,
                                     LocalDate checkIn, LocalDate checkOut) throws SQLException;

    /** Lấy dữ liệu cũ chỉ có ID và số giấy tờ mã hóa, chưa có fingerprint. */
    List<ResidenceDeclaration> findWithoutFingerprint(Connection conn) throws SQLException;

    /** Gắn fingerprint cho khai báo cũ; trả 0 nếu vi phạm chỉ mục duy nhất theo suất ở. */
    int setFingerprint(Connection conn, int declarationId, String idNumberHash) throws SQLException;

    // ===== Tra cứu khai báo đã có (UC08) — chỉ đọc =====

    /** Lấy một khai báo kèm thông tin kỳ ở; số giấy tờ vẫn mã hóa để Service che hoặc giải mã. */
    DeclarationRowResponse findRowById(Connection conn, int declarationId) throws SQLException;

    /**
     * Tìm khai báo ở các kỳ khác có fingerprint trùng với dòng hiện tại, mới nhất trước.
     * Dữ liệu cũ chưa có fingerprint sẽ không khớp.
     */
    List<DeclarationRowResponse> findRowsSharingDocument(Connection conn, int declarationId, int limit)
            throws SQLException;

    /** Tìm khai báo theo fingerprint, mới nhất trước; {@code idType} tùy chọn để lọc loại giấy tờ. */
    List<DeclarationRowResponse> findRowsByHash(Connection conn, String idNumberHash, String idType, int limit)
            throws SQLException;

    /**
     * Tìm room_booking có tên khách đã khai báo chứa chuỗi tìm kiếm để tìm người đi cùng trên bảng khách đến.
     * Tên chỉ dùng để tìm suất ở, không được xem là khóa định danh cá nhân.
     */
    Set<Integer> findRoomBookingIdsByGuestName(String text) throws SQLException;
}
