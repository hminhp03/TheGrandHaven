/**
 * Hạ tầng TẠM của Module 3 — dùng khi project chưa có Module 1 / 2 / 5 bản mới.
 *
 * <p>Layer:   Filter, Controller, Utility, DTO, Exception (+ DAO trong {@code dao})
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-03, BR-07, Data BR #5
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Mọi class trong package này là bản thay thế tạm cho hợp đồng của module khác (TS §8.2, §11.1):
 * <ul>
 *   <li>{@code BusinessException}, {@code SpaCrypto}, {@code SpaRoles}, {@code SpaAuth}, {@code SpaCsrf},
 *       {@code SpaAccessFilter}, {@code DevLoginServlet} → thay bằng {@code com.grandhaven.exception.BusinessException},
 *       {@code EncryptionUtil}, {@code RoleName}, {@code SessionUser}, {@code CsrfTokens}, {@code AuthFilter} /
 *       {@code CsrfFilter} của Module 1 khi merge.</li>
 *   <li>{@code dao.*} (interface + bản JDBC tạm *Impl) → DAO của Module 1 (master data, {@code health_profile}, {@code audit_log}),
 *       Module 2 ({@code RoomBookingDao}) và Module 5 ({@code FolioDao}, {@code FolioLineItemDao}).
 *       Chữ ký method giống TS §8.2 để khi merge chỉ cần đổi {@code import}.</li>
 * </ul>
 * Khi merge: xoá package này, sửa import trong code Module 3, chuyển các câu SQL ở {@code dao.impl} cho chủ module
 * tương ứng (DEP-M3-4, DEP-M3-7, DEP-M3-9). Đồng thời xoá {@code spa.devLogin.enabled} trong {@code web.xml}
 * và {@code views/spa/dev-login.jsp}.
 *
 * @author Võ Quang Trường
 */
package com.grandhaven.spa.support;
