package com.grandhaven.dto.response;

import com.grandhaven.util.SpaI18n;

/**
 * SpaBookedBy — NGƯỜI ĐẶT LỊCH của một buổi spa, để hiển thị dòng "Đặt bởi" ở mọi màn hình có chi tiết buổi.
 *
 * <p>Ba trường hợp (Q25):
 * <ul>
 *   <li>Khách đặt: người đặt là một người đang ở CHÍNH phòng đó — có tài khoản hoặc khách đi cùng chỉ có tên trong
 *       bản khai — khách chọn trong danh sách người ở phòng. Nếu người đặt khác chủ tài khoản đã bấm đặt (vd máy người
 *       kia trục trặc) thì ghi thêm "qua tài khoản …" để truy vết.</li>
 *   <li>Lễ tân đặt ở màn lễ tân: "Lễ tân &lt;tên&gt;".</li>
 *   <li>Buổi cũ không có dữ liệu: "Không rõ".</li>
 * </ul>
 *
 * <p>Layer:   DTO (giá trị)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC13, UC15
 * <p>BR:      Q25 (người đặt lịch), BR-03 (chỉ có tên — không có dữ liệu sức khoẻ)
 * <p>Actor:   Guest, Spa Therapist, Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session.booked_by_*) → SpaSessionDaoImpl → [SpaBookedBy] → GuestSessionRow / TherapistSessionRow /
 *   StaySessionRow → SpaMapper → SpaSessionResponse / TherapistSessionResponse / StaySessionDto → JSP (getLabel)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaBookedBy {

    private static final SpaBookedBy UNKNOWN = new SpaBookedBy(null, null, false, false);

    private final String personName;
    private final String accountName;
    private final boolean staff;
    private final boolean viaOtherAccount;

    private SpaBookedBy(String personName, String accountName, boolean staff, boolean viaOtherAccount) {
        this.personName = blankToNull(personName);
        this.accountName = blankToNull(accountName);
        this.staff = staff;
        this.viaOtherAccount = viaOtherAccount;
    }

    /** Buổi cũ / không có dữ liệu người đặt. */
    public static SpaBookedBy unknown() {
        return UNKNOWN;
    }

    /**
     * @param personName      tên người đặt (người ở phòng: tài khoản hoặc khách chỉ có tên), {@code null} nếu không có
     * @param accountName     tên tài khoản thực sự bấm đặt, {@code null} nếu không rõ
     * @param staffAccount    tài khoản bấm đặt là nhân viên (lễ tân)
     * @param viaOtherAccount người đặt không phải chủ tài khoản đã bấm đặt
     */
    public static SpaBookedBy of(String personName, String accountName, boolean staffAccount,
            boolean viaOtherAccount) {
        if (blankToNull(personName) == null && blankToNull(accountName) == null) {
            return UNKNOWN;
        }
        return new SpaBookedBy(personName, accountName, staffAccount, viaOtherAccount);
    }

    /** Lễ tân (hoặc nhân viên) đặt ở màn lễ tân — không gắn người nào trong phòng. */
    public boolean isStaff() {
        return staff && personName == null;
    }

    /** Có dữ liệu người đặt. */
    public boolean isKnown() {
        return personName != null || accountName != null;
    }

    /** Tên người đặt (người ở phòng) — rỗng khi lễ tân đặt hoặc không rõ. */
    public String getPersonName() {
        return personName;
    }

    /** Tên tài khoản đã bấm đặt. */
    public String getAccountName() {
        return accountName;
    }

    /** Người đặt khác chủ tài khoản đã bấm đặt (đặt từ máy / tài khoản của người khác trong phòng). */
    public boolean isViaOtherAccount() {
        return personName != null && accountName != null && viaOtherAccount && !staff;
    }

    /** Dòng hiển thị theo ngôn ngữ đang chọn, vd "Lan Anh", "Lan Anh (qua tài khoản Minh)", "Lễ tân Robert". */
    public String getLabel() {
        if (isStaff()) {
            return SpaI18n.t("bookedBy.staff", accountName);
        }
        if (personName != null) {
            return isViaOtherAccount() ? SpaI18n.t("bookedBy.via", personName, accountName) : personName;
        }
        if (accountName != null) {
            return accountName;
        }
        return SpaI18n.t("bookedBy.unknown");
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    public String toString() {
        return "SpaBookedBy[" + personName + ", " + accountName + ", staff=" + staff + ", via=" + viaOtherAccount
                + "]";
    }
}
