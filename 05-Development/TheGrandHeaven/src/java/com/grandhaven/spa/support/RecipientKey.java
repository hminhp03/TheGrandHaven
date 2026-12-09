package com.grandhaven.spa.support;

/**
 * RecipientKey — "khoá người dùng liệu trình" gộp hai loại người nhận vào MỘT số nguyên.
 *
 * <ul>
 *   <li><b>Dương</b>: {@code guest_profile_id} của một tài khoản trong phòng (người đặt phòng hoặc thành viên đã
 *       gắn phòng) — có đăng nhập, có thể có hồ sơ sức khoẻ.</li>
 *   <li><b>Âm</b>: {@code -declaration_id} của một khách lưu trú chỉ có tên trong bản khai lưu trú
 *       ({@code residence_declaration}, M2) — không có tài khoản, không có hồ sơ sức khoẻ.</li>
 * </ul>
 *
 * <p>Dùng một khoá để các luồng "theo người nhận" (tìm giờ, kiểm tra chồng lấn, đổi lịch) không phải rẽ nhánh ở
 * từng chỗ; chỉ lớp ghi/đọc DB mới tách khoá thành hai cột ({@code recipient_guest_profile_id} /
 * {@code recipient_declaration_id}). Số {@code 0} = không có người nhận.
 *
 * <p>Layer:   Support
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12
 * <p>BR:      BR-01, BR-03
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / SpaBookingEngine / SpaSessionDaoImpl → [RecipientKey] ↔ spa_session
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class RecipientKey {

    private RecipientKey() {
    }

    /** Khoá của tài khoản có hồ sơ khách. */
    public static int ofProfile(int guestProfileId) {
        return guestProfileId;
    }

    /** Khoá của khách chỉ có bản khai lưu trú. */
    public static int ofDeclaration(int declarationId) {
        return -declarationId;
    }

    /** Ghép từ hai cột của {@code spa_session} (cột không dùng là {@code 0}). */
    public static int of(int guestProfileId, int declarationId) {
        return declarationId > 0 ? -declarationId : guestProfileId;
    }

    /**
     * Khoá này có phải của khách chỉ có bản khai lưu trú không.
     *
     * @param key khoá người dùng liệu trình
     * @return {@code true} nếu khoá âm (bản khai lưu trú)
     */
    public static boolean isDeclaration(int key) {
        return key < 0;
    }

    /** {@code guest_profile_id} nếu khoá là tài khoản, ngược lại {@code 0}. */
    public static int profileId(int key) {
        return key > 0 ? key : 0;
    }

    /** {@code declaration_id} nếu khoá là khách chỉ có tên, ngược lại {@code 0}. */
    public static int declarationId(int key) {
        return key < 0 ? -key : 0;
    }
}
