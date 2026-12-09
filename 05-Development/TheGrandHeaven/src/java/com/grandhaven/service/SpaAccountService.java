package com.grandhaven.service;

import com.grandhaven.spa.support.dao.DevAccountRow;
import java.util.List;

/**
 * SpaAccountService — tra cứu thông tin tài khoản cho Module 3 (người dùng hiện tại, trang đăng nhập thử).
 *
 * <p>Bản TẠM của Module 3: tầng Controller / Filter gọi Service này thay vì gọi thẳng {@code SpaAccountDao}
 * (Coding Convention §6.1, ADR-001 rule 1). Xoá khi merge — {@code SessionUser} của Module 1 đã có đủ thông tin.
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1)
 * <p>UC:      UC11–UC15 (xác định người dùng hiện tại cho mọi màn hình spa)
 * <p>BR:      BR-03 (RBAC — cung cấp vai trò / hồ sơ khách cho bước phân quyền)
 * <p>Actor:   Guest, Spa Therapist, Receptionist, Manager
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAccessFilter / SpaCatalogServlet → SpaAuth.current() → [SpaAccountService] → SpaAccountDao → DB (account)
 *   DevLoginServlet → [SpaAccountService] → SpaAccountDao → DB (account, account_role, role, guest_profile)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface SpaAccountService {

    /**
     * Tìm {@code guest_profile_id} của một tài khoản.
     *
     * @param accountId mã tài khoản đang đăng nhập
     * @return mã hồ sơ khách, hoặc {@code null} nếu tài khoản không có hồ sơ khách
     * @throws com.grandhaven.spa.support.BusinessException M3-017 khi lỗi database
     */
    Integer getGuestProfileIdByAccountId(int accountId);

    /**
     * Tìm họ tên hiển thị của một tài khoản.
     *
     * @param accountId mã tài khoản đang đăng nhập
     * @return họ tên, hoặc {@code null} nếu không tìm thấy
     * @throws com.grandhaven.spa.support.BusinessException M3-017 khi lỗi database
     */
    String getFullNameByAccountId(int accountId);

    /**
     * Danh sách tài khoản cho trang đăng nhập thử (chỉ dùng khi dev).
     *
     * @return các tài khoản active có role Guest / Spa Therapist / Receptionist / Admin / Manager
     * @throws com.grandhaven.spa.support.BusinessException M3-017 khi lỗi database
     */
    List<DevAccountRow> getDevLoginAccounts();

    /**
     * Một tài khoản cho trang đăng nhập thử (chỉ dùng khi dev).
     *
     * @param accountId mã tài khoản được chọn trên trang đăng nhập thử
     * @return tài khoản, hoặc {@code null} nếu không hợp lệ
     * @throws com.grandhaven.spa.support.BusinessException M3-017 khi lỗi database
     */
    DevAccountRow getDevLoginAccountById(int accountId);
}
