package com.grandhaven.service;

import com.grandhaven.dto.request.OutcomeCorrectionRequest;
import com.grandhaven.dto.request.SessionStatusRequest;
import com.grandhaven.dto.request.StaffCancelRequest;
import com.grandhaven.dto.response.SessionDetailResponse;
import com.grandhaven.dto.response.TherapistSessionResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * TherapistSessionService — therapist xem lịch ngày + ghi chú sức khoẻ thể chất (UC13), đánh dấu Completed / No-Show
 * (UC14).
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13, UC14
 * <p>BR:      BR-03; Data BR #2, #3, #4, #5
 * <p>Actor:   Spa Therapist
 *
 * <p>ADR: ADR-M3-003, ADR-M3-005
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [TherapistScheduleServlet / SessionDetailServlet / MarkSessionStatusServlet]
 *     → TherapistSessionService.method() → SpaSessionDao, HealthProfileDao, AuditLogDao
 *     → DB (spa_session, health_profile, audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface TherapistSessionService {

    /**
     * UC13 bước 1: phiên Scheduled / Completed / No-Show của therapist trong ngày (Q-DAILY). BR-03: chỉ phiên của
     * chính therapist.
     *
     * @param therapistAccountId tài khoản therapist đang đăng nhập (lấy từ session)
     * @param date               ngày cần xem; {@code null} = hôm nay
     * @return các phiên của therapist trong ngày
     * @throws com.grandhaven.spa.support.BusinessException M3-017 khi lỗi database
     */
    List<TherapistSessionResponse> getDailySchedule(int therapistAccountId, LocalDate date);

    /**
     * UC13 / BR-03: danh sách phiên vận hành cho Admin giám sát toàn bộ Therapist.
     * Không trả hồ sơ sức khỏe hoặc ghi chú riêng tư.
     */
    List<TherapistSessionResponse> getDailyScheduleForAdmin(int adminAccountId, LocalDate date);

    /**
     * UC13 bước 2–5. Chỉ phiên của therapist, mọi ngày (BR-03: chỉ xem PHYSICAL_CONDITION đã đồng ý của người mình trị liệu).
     * Đọc hồ sơ + ghi audit READ trên CÙNG connection.
     *
     * @param therapistAccountId tài khoản therapist đang đăng nhập (lấy từ session)
     * @param sessionId          mã phiên
     * @return chi tiết phiên kèm ghi chú sức khoẻ thể chất đã giải mã
     * @throws com.grandhaven.spa.support.BusinessException M3-003
     */
    SessionDetailResponse getSessionDetail(int therapistAccountId, int sessionId);

    /** UC13: Admin xem chi tiết vận hành của phiên Therapist trong workspace được uỷ quyền. */
    SessionDetailResponse getSessionDetailForAdmin(int adminAccountId, int sessionId);

    /**
     * UC14 + AF14-1 (CAS) — đánh dấu Completed / No-Show, chỉ từ giờ bắt đầu, chỉ phiên của chính therapist (BR-03).
     *
     * @param therapistAccountId tài khoản therapist đang đăng nhập (lấy từ session)
     * @param request            mã phiên và trạng thái mới (Completed hoặc No-Show)
     * @return phiên sau khi cập nhật trạng thái
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-003, M3-009
     */
    TherapistSessionResponse markSessionStatus(int therapistAccountId, SessionStatusRequest request);

    /**
     * UC14 / gói A: Admin đóng buổi Completed / No-Show trong workspace Therapist — chỉ từ GIỜ KẾT THÚC (đề phòng
     * therapist vắng), audit theo Admin, ghi người đóng {@code ADMIN}.
     *
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-003, M3-009, M3-021 (chưa tới giờ kết thúc)
     */
    TherapistSessionResponse markSessionStatusForAdmin(int adminAccountId, SessionStatusRequest request);

    /**
     * Gói A: Admin hiệu chỉnh kết quả của buổi ĐÃ ĐÓNG — Completed ↔ No-Show, hoặc chuyển thành Cancelled (hoàn credit;
     * buổi trả phí ghi dòng phí âm). Bắt buộc lý do; có audit.
     *
     * @param adminAccountId Admin đang đăng nhập
     * @param request        mã buổi, trạng thái mới, lý do
     * @return buổi sau khi hiệu chỉnh ({@code Cancelled} → trạng thái huỷ, không còn người đóng)
     * @throws com.grandhaven.spa.support.BusinessException M3-001 (thiếu lý do / trạng thái sai), M3-002, M3-003,
     *                                                      M3-009 (buổi chưa đóng / đã đổi trước), M3-011
     */
    TherapistSessionResponse correctOutcomeForAdmin(int adminAccountId, OutcomeCorrectionRequest request);

    /**
     * Gói B: therapist huỷ buổi CỦA MÌNH (đến hết giờ kết thúc) khi không thể thực hiện — lý do chọn từ danh sách cố
     * định, ghi chú riêng tuỳ chọn (mã hoá). Hoàn đủ: buổi trong gói trả lại hạn mức, buổi trả phí ghi dòng phí âm.
     *
     * @throws com.grandhaven.spa.support.BusinessException M3-001 (lý do sai), M3-003, M3-009, M3-011, M3-022 (đã qua
     *                                                      giờ kết thúc)
     */
    void cancelByTherapist(int therapistAccountId, StaffCancelRequest request);

    /**
     * Gói B: Admin huỷ buổi Scheduled (đến hết giờ kết thúc) trong workspace Therapist — lý do (mã + câu tự nhập) bắt
     * buộc. Sau giờ kết thúc dùng {@link #correctOutcomeForAdmin}.
     *
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-003, M3-009, M3-011, M3-022
     */
    void cancelForAdmin(int adminAccountId, StaffCancelRequest request);

    /**
     * Gói B: buổi Scheduled chưa kết thúc của một therapist (cảnh báo khi Admin khoá tài khoản therapist). Lỗi đọc trả
     * danh sách rỗng để không chặn thao tác quản trị.
     */
    List<TherapistSessionResponse> findUpcomingForTherapist(int therapistAccountId);
}
