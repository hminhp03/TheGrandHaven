package com.grandhaven.dto.response;

import com.grandhaven.util.SpaI18n;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * SpaCancelInfo — AI ĐÃ HUỶ một buổi spa, vai trò, lý do (gói B, SYNC [S22]).
 *
 * <p>Hai cách hiển thị:
 * <ul>
 *   <li>Cho KHÁCH ({@link #getGuestLabel()}): chỉ câu trung tính theo mã lý do — không bao giờ lộ ghi chú riêng của
 *       therapist hay lý do tự nhập của nhân viên (có thể chứa thông tin sức khoẻ — BR-03).</li>
 *   <li>Cho NHÂN VIÊN ({@link #getStaffLabel()}): câu theo mã + lý do tự nhập của lễ tân / Admin.</li>
 * </ul>
 * Ghi chú riêng của therapist (mã hoá) không nằm trong lớp này; chỉ therapist / Admin đọc qua luồng riêng.
 *
 * <p>Layer:   DTO (giá trị)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC14, UC15
 * <p>BR:      BR-03, BR-07
 * <p>Actor:   Guest, Spa Therapist, Receptionist, Admin
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session.cancelled_* / cancel_*) → SpaSessionDaoImpl → [SpaCancelInfo] → GuestSessionRow
 *     → SpaMapper → SpaSessionResponse → itinerary.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaCancelInfo {

    public static final String GUEST = "GUEST";
    public static final String RECEPTION = "RECEPTION";
    public static final String THERAPIST = "THERAPIST";
    public static final String ADMIN = "ADMIN";

    public static final String GUEST_REQUEST = "GUEST_REQUEST";
    public static final String THERAPIST_UNAVAILABLE = "THERAPIST_UNAVAILABLE";
    public static final String UNSAFE_TO_PERFORM = "UNSAFE_TO_PERFORM";
    public static final String OPERATIONAL_ISSUE = "OPERATIONAL_ISSUE";
    public static final String OUTCOME_CORRECTION = "OUTCOME_CORRECTION";
    public static final String OTHER = "OTHER";

    /** Mã lý do therapist chọn được khi huỷ buổi của mình. */
    public static final Set<String> THERAPIST_CODES = Set.of(THERAPIST_UNAVAILABLE, UNSAFE_TO_PERFORM,
            OPERATIONAL_ISSUE, OTHER);
    /** Mã lý do lễ tân / Admin chọn được khi huỷ (thêm "theo yêu cầu của khách"). */
    public static final Set<String> STAFF_CODES = Set.of(GUEST_REQUEST, THERAPIST_UNAVAILABLE, UNSAFE_TO_PERFORM,
            OPERATIONAL_ISSUE, OTHER);

    private static final SpaCancelInfo NONE = new SpaCancelInfo(null, null, null, null, null);

    private final String role;
    private final String reasonCode;
    private final String reasonText;
    private final String actorName;
    private final LocalDateTime cancelledAt;

    private SpaCancelInfo(String role, String reasonCode, String reasonText, String actorName,
            LocalDateTime cancelledAt) {
        this.role = blankToNull(role);
        this.reasonCode = blankToNull(reasonCode);
        this.reasonText = blankToNull(reasonText);
        this.actorName = blankToNull(actorName);
        this.cancelledAt = cancelledAt;
    }

    /** Chưa huỷ, hoặc buổi cũ không có dữ liệu người huỷ. */
    public static SpaCancelInfo none() {
        return NONE;
    }

    /**
     * @param role        {@link #GUEST}, {@link #RECEPTION}, {@link #THERAPIST}, {@link #ADMIN}
     * @param reasonCode  mã lý do (danh sách cố định)
     * @param reasonText  lý do tự nhập của lễ tân / Admin ({@code null} nếu không có)
     * @param actorName   tên tài khoản đã huỷ
     * @param cancelledAt lúc huỷ
     */
    public static SpaCancelInfo of(String role, String reasonCode, String reasonText, String actorName,
            LocalDateTime cancelledAt) {
        if (blankToNull(role) == null) {
            return NONE;
        }
        return new SpaCancelInfo(role, reasonCode, reasonText, actorName, cancelledAt);
    }

    /**
     * Bản cho KHÁCH: chỉ giữ vai trò, mã lý do và lúc huỷ — bỏ lý do tự nhập và tên nhân viên (chi tiết nội bộ).
     *
     * @return thông tin huỷ không còn chi tiết nội bộ
     */
    public SpaCancelInfo forGuest() {
        return role == null ? NONE : new SpaCancelInfo(role, reasonCode, null, null, cancelledAt);
    }

    /** Có dữ liệu người huỷ. */
    public boolean isKnown() {
        return role != null;
    }

    /** Phía spa huỷ (therapist / lễ tân / Admin) — khách cần được báo trên lịch trình. */
    public boolean isBySpa() {
        return role != null && !GUEST.equals(role);
    }

    public String getRole() {
        return role;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public String getReasonText() {
        return reasonText;
    }

    public String getActorName() {
        return actorName;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    /** Câu cho KHÁCH — trung tính theo mã lý do (không có chi tiết nội bộ); rỗng khi không rõ. */
    public String getGuestLabel() {
        return reasonCode == null ? "" : SpaI18n.t("cancel.guest." + reasonCode);
    }

    /** Câu cho NHÂN VIÊN — nhãn mã lý do, kèm lý do tự nhập nếu có. */
    public String getStaffLabel() {
        if (reasonCode == null) {
            return "";
        }
        String label = SpaI18n.t("cancel.reason." + reasonCode);
        return reasonText == null ? label : label + " — " + reasonText;
    }

    /** Người huỷ, vd "Trị liệu viên Maya", "Lễ tân Rita", "Admin · Boss", "Khách"; rỗng khi không rõ. */
    public String getByLabel() {
        if (role == null) {
            return "";
        }
        String name = actorName == null ? "" : actorName;
        switch (role) {
            case THERAPIST:
                return SpaI18n.t("outcome.by.therapist", name);
            case RECEPTION:
                return SpaI18n.t("outcome.by.reception", name);
            case ADMIN:
                return SpaI18n.t("outcome.by.admin", name);
            default:
                return SpaI18n.t("cancel.by.guest");
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public String toString() {
        return "SpaCancelInfo[" + role + ", " + reasonCode + ", " + actorName + ", " + cancelledAt + "]";
    }
}
