package com.grandhaven.spa.support;

import java.io.Serializable;

/**
 * SpaCurrentUser — người dùng hiện tại theo góc nhìn của Module 3.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-03
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Khi merge: đọc thẳng {@code SessionUser} của Module 1.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAuth.current() → [SpaCurrentUser] → SpaAccessFilter / XxxServlet → xxx.jsp (spaUser)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaCurrentUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int accountId;
    private final String role;
    private final Integer guestProfileId;
    private final String fullName;

    /**
     * Tạo người dùng hiện tại.
     *
     * @param accountId      {@code account_id}
     * @param role           tên role đã chuẩn hoá ({@link SpaRoles})
     * @param guestProfileId hồ sơ khách; {@code null} với nhân viên
     * @param fullName       họ tên hiển thị
     */
    public SpaCurrentUser(int accountId, String role, Integer guestProfileId, String fullName) {
        this.accountId = accountId;
        this.role = role;
        this.guestProfileId = guestProfileId;
        this.fullName = fullName;
    }

    /** {@code account_id} của người dùng đang đăng nhập. */
    public int getAccountId() {
        return accountId;
    }

    /** Tên enum: GUEST / THERAPIST / RECEPTIONIST / MANAGER. */
    public String getRole() {
        return role;
    }

    /** {@code guest_profile_id} của khách; {@code null} với nhân viên. */
    public Integer getGuestProfileId() {
        return guestProfileId;
    }

    /** Họ tên hiển thị trên header. */
    public String getFullName() {
        return fullName;
    }

    /** Nhãn vai trò theo ngôn ngữ đang chọn. */
    public String getRoleLabel() {
        return SpaRoles.label(role);
    }

    /** Có phải vai trò khách ({@link SpaRoles#GUEST}) không. */
    public boolean isGuest() {
        return SpaRoles.GUEST.equals(role);
    }

    /** Có phải vai trò therapist ({@link SpaRoles#THERAPIST}) không. */
    public boolean isTherapist() {
        return SpaRoles.THERAPIST.equals(role);
    }

    /** Có phải vai trò lễ tân ({@link SpaRoles#RECEPTIONIST}) không. */
    public boolean isReceptionist() {
        return SpaRoles.RECEPTIONIST.equals(role);
    }

    /** Có phải vai trò quản lý ({@link SpaRoles#MANAGER}) không. */
    public boolean isManager() {
        return SpaRoles.MANAGER.equals(role);
    }

    /** Chữ cái đầu để hiển thị avatar tròn trên header. */
    public String getInitial() {
        if (fullName == null || fullName.isBlank()) {
            return "?";
        }
        return fullName.trim().substring(0, 1).toUpperCase();
    }
}
