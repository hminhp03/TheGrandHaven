package com.grandhaven.spa.support;

import java.util.Locale;

/**
 * SpaRoles — tên role dùng trong Module 3 (Q9, L14).
 *
 * <p>Session có thể lưu role theo hai kiểu: tên enum ({@code "THERAPIST"} — Module 1 bản mới) hoặc tên trong DB
 * ({@code "Spa Therapist"} — Module 1 bản cũ). {@link #normalize(String)} đưa cả hai về tên enum.
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-03
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Khi merge: thay bằng {@code RoleName} bản mới của Module 1.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (role.role_name) / session → [SpaRoles].normalize() → SpaAuth → SpaAccessFilter.requiredRoles()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaRoles {

    public static final String GUEST = "GUEST";
    public static final String THERAPIST = "THERAPIST";
    public static final String RECEPTIONIST = "RECEPTIONIST";
    public static final String MANAGER = "MANAGER";

    /** {@code RoleName.THERAPIST.toDbValue()} — tên role trong bảng {@code role}. */
    public static final String THERAPIST_DB = "Spa Therapist";

    private SpaRoles() {
    }

    /**
     * Đưa role về tên enum; role không liên quan Module 3 (Chef, Housekeeper…) → giữ nguyên chữ hoa;
     * {@code null}/rỗng → {@code null}.
     */
    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String upperRole = raw.trim().toUpperCase(Locale.ROOT);
        switch (upperRole) {
            case "GUEST":
                return GUEST;
            case "THERAPIST":
            case "SPA THERAPIST":
                return THERAPIST;
            case "RECEPTIONIST":
                return RECEPTIONIST;
            case "MANAGER":
            case "ADMIN":
                return MANAGER;
            default:
                return upperRole;
        }
    }

    /** Tên role trong DB tương ứng tên enum (Q9: MANAGER → "Admin"). */
    public static String toDbValue(String role) {
        if (role == null) {
            return null;
        }
        switch (role) {
            case GUEST:
                return "Guest";
            case THERAPIST:
                return THERAPIST_DB;
            case RECEPTIONIST:
                return "Receptionist";
            case MANAGER:
                return "Admin";
            default:
                return role;
        }
    }

    /** Nhãn vai trò theo ngôn ngữ đang chọn (khoá {@code role.<ROLE>}). */
    public static String label(String role) {
        if (role == null) {
            return "";
        }
        switch (role) {
            case GUEST:
            case THERAPIST:
            case RECEPTIONIST:
            case MANAGER:
                return com.grandhaven.util.SpaI18n.t("role." + role);
            default:
                return role;
        }
    }
}
