package com.grandhaven.dao;

import com.grandhaven.dto.response.GuestSessionRow;
import com.grandhaven.dto.response.OccupiedInterval;
import com.grandhaven.dto.response.OverdueSessionRow;
import com.grandhaven.dto.response.StaySessionRow;
import com.grandhaven.dto.response.TherapistSessionRow;
import com.grandhaven.model.SpaSession;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * SpaSessionDao — Module 3 sở hữu bảng {@code spa_session}. KHÔNG có {@code delete()}: huỷ = chuyển Cancelled.
 * {@code insert} / {@code updateSchedule} / {@code cancelScheduled} CHỈ được gọi từ {@code SpaBookingEngine},
 * sau khi đã khoá theo ADR-M3-001.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-01, BR-02, BR-03
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.2, §5.2.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine / SpaSessionServiceImpl / ReceptionSpaServiceImpl / TherapistSessionServiceImpl
 *       / SpaAvailabilityServiceImpl / (Module 5: check-out) → [SpaSessionDao] → DB (spa_session)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface SpaSessionDao {

    /** BR-03: Rechecks the active Admin/Manager identity in the caller's transaction. */
    void requireAdminAccess(Connection conn, int accountId) throws SQLException;

    /** BR-01: Q-OVL-T — therapist đã có buổi chồng lấn chưa (gọi dưới khoá). */
    boolean existsOverlapForTherapist(Connection conn, int therapistAccountId, LocalDateTime start, LocalDateTime end,
            Integer excludeSessionId) throws SQLException;

    /** BR-01: Q-OVL-R — phòng trị liệu đã có buổi chồng lấn chưa (gọi dưới khoá). */
    boolean existsOverlapForRoom(Connection conn, int treatmentRoomId, LocalDateTime start, LocalDateTime end,
            Integer excludeSessionId) throws SQLException;

    /**
     * BR-01: phòng còn nhận được buổi mới không (gọi dưới khoá phòng). Phòng 1 chỗ giống
     * {@link #existsOverlapForRoom}; phòng nhiều chỗ nhận thêm buổi trùng giờ, cùng dịch vụ, cùng phòng villa.
     *
     * @param conn           kết nối của transaction đang giữ khoá
     * @param room           phòng trị liệu cần kiểm tra (có {@code capacity})
     * @param start          giờ bắt đầu buổi mới
     * @param end            giờ kết thúc buổi mới
     * @param excludeSessionId buổi đang đổi lịch, bỏ qua khi đếm; {@code null} khi đặt mới
     * @param roomBookingId  phòng villa của buổi mới
     * @param spaServiceId   dịch vụ của buổi mới
     * @return {@code true} nếu phòng nhận được buổi
     * @throws SQLException khi lỗi truy vấn database
     */
    default boolean isRoomAvailable(Connection conn, com.grandhaven.model.TreatmentRoom room, LocalDateTime start,
            LocalDateTime end, Integer excludeSessionId, int roomBookingId, int spaServiceId) throws SQLException {
        return !existsOverlapForRoom(conn, room.getTreatmentRoomId(), start, end, excludeSessionId);
    }

    /** BR-01: Q-OVL-G (I5) — người nhận đã có buổi chồng lấn chưa. */
    boolean existsOverlapForRecipient(Connection conn, int recipientGuestProfileId, LocalDateTime start,
            LocalDateTime end, Integer excludeSessionId) throws SQLException;

    /**
     * BR-01: Q-OVL-D (I5) — khách chỉ có bản khai lưu trú ({@code residence_declaration}) đã có buổi chồng lấn chưa.
     * Khách này không có tài khoản nên không có dòng {@code guest_profile} để khoá; {@code room_booking} đã bị khoá ở
     * bước 1 và mọi buổi của người này thuộc cùng phòng nên các lần đặt vẫn tuần tự.
     */
    boolean existsOverlapForDeclaration(Connection conn, int declarationId, LocalDateTime start, LocalDateTime end,
            Integer excludeSessionId) throws SQLException;

    /** UC12: Q-BLOCKING — các buổi Scheduled trong ngày để tính slot trống. */
    List<OccupiedInterval> findOccupyingByDate(LocalDate date, Integer excludeSessionId) throws SQLException;

    /** Q6: Q-CREDIT — số buổi trong gói phòng đã dùng (D3). */
    int countIncludedUsed(Connection conn, int roomBookingId) throws SQLException;

    /** Q6: Q-CREDIT-SVC — số buổi trong gói đã dùng theo dịch vụ. */
    int countIncludedUsedByService(Connection conn, int roomBookingId, int spaServiceId) throws SQLException;

    /**
     * Giới hạn khách tự đặt (RR-LH-1): số buổi chưa huỷ của một người nhận trong một ngày (cả buổi trong gói lẫn
     * buổi trả tiền; Scheduled / Completed / No-Show đều tính).
     *
     * @param conn             kết nối của transaction đang giữ khoá room_booking
     * @param recipientKey     khoá người nhận: {@code > 0} guest_profile_id, {@code < 0} −declaration_id
     * @param date             ngày diễn ra buổi ({@code session_date})
     * @param excludeSessionId buổi đang đổi lịch, bỏ qua khi đếm; {@code null} khi đặt mới
     * @return số buổi
     * @throws SQLException khi lỗi truy vấn database
     */
    int countRecipientSessionsOnDate(Connection conn, int recipientKey, LocalDate date, Integer excludeSessionId)
            throws SQLException;

    /**
     * Giới hạn khách tự huỷ (RR-LH-1): số buổi của phòng mà KHÁCH đã tự huỷ trong khoảng {@code [from, to)}
     * (tính theo lúc huỷ {@code cancelled_at}; lễ tân / therapist / Admin huỷ không tính).
     *
     * @param conn          kết nối của transaction đang giữ khoá room_booking
     * @param roomBookingId phòng villa
     * @param from          đầu khoảng (gồm)
     * @param to            cuối khoảng (không gồm)
     * @return số lần khách đã tự huỷ
     * @throws SQLException khi lỗi truy vấn database
     */
    int countGuestCancelsBetween(Connection conn, int roomBookingId, LocalDateTime from, LocalDateTime to)
            throws SQLException;

    /** Q-INSERT — CHỈ gọi từ SpaBookingEngine. @return session_id */
    int insert(Connection conn, SpaSession session) throws SQLException;

    /**
     * Liệu trình đôi (SYNC [S23]): gán {@code couple_group_id} cho một buổi — CHỈ gọi từ SpaBookingEngine, cùng
     * transaction với lúc ghi cặp.
     *
     * @param conn          kết nối của transaction đang giữ khoá
     * @param sessionId     buổi cần gán
     * @param coupleGroupId mã cặp ({@code session_id} của buổi thứ nhất)
     * @return số dòng cập nhật
     * @throws SQLException khi lỗi truy vấn database
     */
    int setCoupleGroup(Connection conn, int sessionId, int coupleGroupId) throws SQLException;

    /**
     * Liệu trình đôi (SYNC [S23]): buổi còn lại trong cùng cặp với buổi đã cho (mọi trạng thái).
     *
     * @param conn      kết nối đang dùng
     * @param sessionId một buổi của cặp
     * @return {@code session_id} của buổi kia; {@code null} khi buổi không thuộc cặp nào (buổi đơn / dòng cũ)
     * @throws SQLException khi lỗi truy vấn database
     */
    Integer findCouplePartnerId(Connection conn, int sessionId) throws SQLException;

    /**
     * BR-01 (liệu trình đôi): các buổi đang chiếm phòng ({@code Scheduled}) chồng lấn khoảng {@code [start, end)} —
     * gọi dưới khoá phòng. Cặp chỉ vào được phòng đôi khi phòng trống hẳn (trừ chính hai buổi của cặp khi đổi lịch).
     *
     * @param conn            kết nối của transaction đang giữ khoá
     * @param treatmentRoomId phòng trị liệu
     * @param start           giờ bắt đầu
     * @param end             giờ kết thúc (không tính)
     * @return {@code session_id} các buổi chồng lấn (rỗng khi phòng trống)
     * @throws SQLException khi lỗi truy vấn database
     */
    List<Integer> findRoomOverlapSessionIds(Connection conn, int treatmentRoomId, LocalDateTime start,
            LocalDateTime end) throws SQLException;

    /** AF11-2: Q-RESCHEDULE — CHỈ gọi từ SpaBookingEngine. @return số dòng */
    int updateSchedule(Connection conn, SpaSession session) throws SQLException;

    /**
     * UC14: Q-STATUS (CAS Scheduled → Completed / No-Show) do CHÍNH therapist được phân công; ghi người đóng
     * ({@code outcome_source = 'THERAPIST'}).
     *
     * @param recordedAt lúc đóng ({@code outcome_recorded_at})
     * @return số dòng
     */
    int updateStatusByTherapist(Connection conn, int sessionId, int therapistAccountId, String toDbValue,
            LocalDateTime completedAt, LocalDateTime recordedAt) throws SQLException;

    /**
     * Gói A: Q-CLOSE (CAS Scheduled → Completed / No-Show) do lễ tân / Admin; ghi người đóng.
     *
     * @param source {@code RECEPTION} hoặc {@code ADMIN}
     * @return số dòng
     */
    int closeScheduledByStaff(Connection conn, int sessionId, String toDbValue, LocalDateTime completedAt,
            LocalDateTime recordedAt, int byAccountId, String source) throws SQLException;

    /**
     * Gói A: Q-CORRECT — Admin hiệu chỉnh kết quả đã đóng Completed ↔ No-Show (CAS theo trạng thái cũ); ghi lý do.
     *
     * @return số dòng
     */
    int correctClosedOutcome(Connection conn, int sessionId, String fromDbValue, String toDbValue,
            LocalDateTime completedAt, LocalDateTime recordedAt, int adminAccountId, String reason)
            throws SQLException;

    /**
     * Gói A: Q-CORRECT-CANCEL — Admin chuyển buổi đã đóng thành {@code Cancelled} (CAS theo trạng thái cũ): xoá người
     * đóng / completed_at, ghi người huỷ ({@code ADMIN}, lý do {@code OUTCOME_CORRECTION}). CHỈ gọi từ SpaBookingEngine.
     *
     * @return số dòng
     */
    int cancelClosedByAdmin(Connection conn, int sessionId, String fromDbValue, LocalDateTime cancelledAt,
            int adminAccountId, String reason) throws SQLException;

    /**
     * Gói A: Q-OVERDUE — buổi {@code Scheduled} có {@code end_time <= endedAtOrBefore}, giờ kết thúc sớm nhất trước.
     * Trang lễ tân gọi với {@code now} để nhắc đóng buổi (buổi chưa đóng chặn check-out — BR-02).
     */
    List<OverdueSessionRow> findOverdueScheduled(LocalDateTime endedAtOrBefore) throws SQLException;

    /**
     * Gói A: Q-STAY-STARTED — buổi đã bắt đầu ({@code start_time <= now}) của phòng, chưa huỷ, mới nhất trước; kèm
     * trạng thái và người đóng (trang lễ tân, không có ghi chú — BR-03).
     */
    List<StaySessionRow> findStartedByRoomBooking(int roomBookingId, LocalDateTime now) throws SQLException;

    /**
     * L21 / gói B: Q-CANCEL (CAS Scheduled → Cancelled) — CHỈ gọi từ SpaBookingEngine. Ghi người huỷ, vai trò, lý do.
     *
     * @param role         {@code GUEST} | {@code RECEPTION} | {@code THERAPIST} | {@code ADMIN}
     * @param reasonCode   mã lý do (danh sách cố định)
     * @param reasonText   lý do tự nhập của lễ tân / Admin ({@code null} nếu không có)
     * @param noteEncrypted ghi chú riêng của therapist đã mã hoá ({@code null} nếu không có)
     * @return số dòng
     */
    int cancelScheduled(Connection conn, int sessionId, LocalDateTime cancelledAt, int byAccountId, String role,
            String reasonCode, String reasonText, String noteEncrypted) throws SQLException;

    /**
     * Gói B: Q-REASSIGN — đổi therapist của buổi, GIỮ nguyên giờ và phòng (CAS: còn Scheduled và đúng therapist cũ).
     * CHỈ gọi từ SpaBookingEngine sau khi đã khoá và kiểm tra ca / chồng lấn.
     *
     * @return số dòng
     */
    int updateTherapist(Connection conn, int sessionId, int fromTherapistAccountId, int toTherapistAccountId)
            throws SQLException;

    /**
     * Gói B: Q-THERAPIST-UPCOMING — buổi Scheduled chưa kết thúc ({@code end_time > now}) của một therapist, sớm nhất
     * trước (cảnh báo khi Admin khoá tài khoản therapist). Không có ghi chú / dữ liệu sức khoẻ.
     */
    List<TherapistSessionRow> findUpcomingForTherapist(int therapistAccountId, LocalDateTime now) throws SQLException;

    /** Đọc một phiên KHÔNG khoá (lấy room_booking_id trước khi khoá theo đúng thứ tự). */
    SpaSession findSessionById(Connection conn, int sessionId) throws SQLException;

    /** UC13 / BR-03: Q-DAILY — lịch trong ngày của chính therapist. */
    List<TherapistSessionRow> findDailyForTherapist(int therapistAccountId, LocalDate date) throws SQLException;

    /**
     * UC13 / BR-03: lịch điều phối trong ngày cho Admin giám sát trong không gian quản trị.
     * Chỉ trả dữ liệu vận hành của phiên; không trả ghi chú sức khỏe.
     */
    List<TherapistSessionRow> findDailyForAdmin(LocalDate date) throws SQLException;

    /** BR-03: Q-DETAIL; {@code null} nếu không phải phiên của therapist. */
    TherapistSessionRow findByIdAndTherapist(int sessionId, int therapistAccountId) throws SQLException;

    /** UC13 / BR-03: đọc một phiên trong không gian Therapist của Admin, chỉ dữ liệu vận hành. */
    TherapistSessionRow findByIdForAdmin(int sessionId) throws SQLException;

    /** UC11: Q-MY — buổi sắp tới của người nhận. */
    List<GuestSessionRow> findUpcomingByRecipient(int recipientGuestProfileId, LocalDateTime now) throws SQLException;

    /** UC11: Q-MY cho khách chỉ có bản khai lưu trú — buổi sắp tới của người đó. */
    List<GuestSessionRow> findUpcomingByDeclaration(int declarationId, LocalDateTime now) throws SQLException;

    /** UC11: Q-OWNER; {@code null} nếu không phải phiên của người nhận. */
    GuestSessionRow findByIdForRecipient(int sessionId, int recipientGuestProfileId) throws SQLException;

    /** UC15: như Q-OWNER nhưng không lọc người nhận — chỉ dùng cho lễ tân sau khi đã kiểm tra quyền. */
    GuestSessionRow findRowById(int sessionId) throws SQLException;

    /**
     * UC11: Q-ROOM-SESSIONS — mọi buổi chưa huỷ của cả phòng (đã xong, vắng mặt và sắp tới), gồm người dùng liệu trình.
     * Dùng cho lịch trình của gói; quyền xem đã được Service kiểm tra theo phòng.
     */
    List<GuestSessionRow> findByRoomBooking(int roomBookingId) throws SQLException;

    /** UC15: Q-STAY-SESSIONS — buổi sắp tới của cả phòng. */
    List<StaySessionRow> findUpcomingByRoomBooking(int roomBookingId, LocalDateTime now) throws SQLException;

    /**
     * Cho Module 5 (BR-02, DEP-M3-9): số buổi chưa xong ({@code Scheduled}) của phòng — Q-UNFINISHED.
     * Tên thống nhất thay cho findPendingSessionsByRoomBooking / countPendingSessions / countPendingSpaSessions.
     */
    int countUnfinishedByRoomBooking(Connection conn, int roomBookingId) throws SQLException;
}
