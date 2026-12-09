package com.grandhaven.dto.response;

import com.grandhaven.util.SpaFormat;
import com.grandhaven.util.SpaI18n;
import java.time.LocalDateTime;

/**
 * SpaOutcome — AI ĐÃ ĐÓNG một buổi spa ({@code Completed} / {@code No-Show}), lúc nào, bằng cách nào; để hiện dòng
 * "Đóng bởi" và thông báo hiệu chỉnh trên các màn hình nhân viên.
 *
 * <p>Ba nguồn (gói A, chốt 2026-11-02; bỏ tự đóng 2026-11-03 — buổi luôn do một người đóng):
 * <ul>
 *   <li>{@code THERAPIST} — therapist được phân công đóng (từ giờ bắt đầu).</li>
 *   <li>{@code RECEPTION} / {@code ADMIN} — lễ tân / Admin đóng (từ giờ kết thúc), đề phòng therapist vắng.</li>
 * </ul>
 * Admin hiệu chỉnh kết quả đã đóng → nguồn {@code ADMIN} kèm lý do hiệu chỉnh.
 *
 * <p>Layer:   DTO (giá trị)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14, UC15
 * <p>BR:      BR-02 (buổi chưa đóng chặn check-out), BR-03 (không có dữ liệu sức khoẻ)
 * <p>Actor:   Spa Therapist, Receptionist, Admin
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session.outcome_*) → SpaSessionDaoImpl → [SpaOutcome] → TherapistSessionRow / StaySessionRow
 *     → SpaMapper → TherapistSessionResponse / StaySessionDto → JSP (getLabel, getNotice)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaOutcome {

    public static final String THERAPIST = "THERAPIST";
    public static final String RECEPTION = "RECEPTION";
    public static final String ADMIN = "ADMIN";

    private static final SpaOutcome NONE = new SpaOutcome(null, null, null, null);

    private final String source;
    private final String actorName;
    private final LocalDateTime recordedAt;
    private final String correctionReason;

    private SpaOutcome(String source, String actorName, LocalDateTime recordedAt, String correctionReason) {
        this.source = blankToNull(source);
        this.actorName = blankToNull(actorName);
        this.recordedAt = recordedAt;
        this.correctionReason = blankToNull(correctionReason);
    }

    /** Chưa đóng, hoặc buổi cũ không có dữ liệu. */
    public static SpaOutcome none() {
        return NONE;
    }

    /**
     * @param source           nguồn đóng ({@link #THERAPIST}, {@link #RECEPTION}, {@link #ADMIN})
     * @param actorName        tên tài khoản đã đóng
     * @param recordedAt       lúc đóng
     * @param correctionReason lý do Admin hiệu chỉnh ({@code null} nếu không hiệu chỉnh)
     */
    public static SpaOutcome of(String source, String actorName, LocalDateTime recordedAt, String correctionReason) {
        if (blankToNull(source) == null) {
            return NONE;
        }
        return new SpaOutcome(source.trim(), actorName, recordedAt, correctionReason);
    }

    /** Có dữ liệu người đóng. */
    public boolean isKnown() {
        return source != null;
    }

    /** Admin đã hiệu chỉnh kết quả (có lý do). */
    public boolean isCorrected() {
        return ADMIN.equals(source) && correctionReason != null;
    }

    public String getSource() {
        return source;
    }

    public String getActorName() {
        return actorName;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public String getCorrectionReason() {
        return correctionReason;
    }

    /** Dòng "Đóng bởi" theo ngôn ngữ đang chọn; chuỗi rỗng khi không rõ. */
    public String getLabel() {
        if (source == null) {
            return "";
        }
        String name = actorName == null ? "" : actorName;
        switch (source) {
            case RECEPTION:
                return SpaI18n.t("outcome.by.reception", name);
            case ADMIN:
                return SpaI18n.t("outcome.by.admin", name);
            default:
                return SpaI18n.t("outcome.by.therapist", name);
        }
    }

    /** Giờ đóng, vd "11:52 · 21/10/2026"; rỗng khi không có. */
    public String getRecordedLabel() {
        return recordedAt == null ? "" : SpaFormat.time(recordedAt) + " · " + SpaFormat.date(recordedAt.toLocalDate());
    }

    /** Thông báo cho nhân viên khi Admin đã hiệu chỉnh kết quả; rỗng khi không có gì cần báo. */
    public String getNotice() {
        if (isCorrected()) {
            return SpaI18n.t("outcome.correctedNotice", correctionReason);
        }
        return "";
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public String toString() {
        return "SpaOutcome[" + source + ", " + actorName + ", " + recordedAt + ", " + correctionReason + "]";
    }
}
