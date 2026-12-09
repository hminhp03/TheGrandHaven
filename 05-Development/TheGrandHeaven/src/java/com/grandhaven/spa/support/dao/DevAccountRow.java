package com.grandhaven.spa.support.dao;

/**
 * DevAccountRow — tài khoản hiển thị trên trang đăng nhập thử (chỉ dev).
 *
 * <p>Layer:   Model
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      Không có
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Bản TẠM của Module 3 — chỉ phục vụ {@code DevLoginServlet}, xoá khi merge.
 * Khi merge đổi import sang DAO thật của module chủ.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAccountDaoImpl ↔ [DevAccountRow] ↔ DB (account, account_role, role, guest_profile)
 *   [DevAccountRow] → SpaAccountService → DevLoginServlet → dev-login.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record DevAccountRow(int accountId, String fullName, String email, String roleName, Integer guestProfileId) {
}
