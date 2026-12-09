package com.grandhaven.spa.support.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * SpaAccountDao — tra cứu tài khoản phục vụ {@code SpaAuth} (khi session của Module 1 bản cũ không có
 * {@code guestProfileId}) và trang đăng nhập thử.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15 (xác định người dùng hiện tại cho mọi màn hình spa)
 * <p>BR:      BR-03 (chỉ dùng qua {@code SpaAccountService})
 * <p>Actor:   Guest, Spa Therapist, Receptionist, Manager
 *
 * <p>Bản TẠM của Module 3 — xoá khi merge (SessionUser của Module 1 đã có đủ).
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAuth / DevLoginServlet → SpaAccountServiceImpl → [SpaAccountDao]
 *       → DB (account, account_role, role, guest_profile)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface SpaAccountDao {

    /**
     * Tìm {@code guest_profile_id} của một tài khoản (BR-03: xác định hồ sơ khách cho bước phân quyền).
     *
     * @param accountId mã tài khoản
     * @return mã hồ sơ khách, hoặc {@code null} nếu tài khoản không có hồ sơ khách
     * @throws SQLException khi lỗi truy vấn database
     */
    Integer findGuestProfileId(int accountId) throws SQLException;

    /**
     * Tìm họ tên hiển thị của một tài khoản.
     *
     * @param accountId mã tài khoản
     * @return họ tên, hoặc {@code null} nếu không tìm thấy tài khoản
     * @throws SQLException khi lỗi truy vấn database
     */
    String findFullName(int accountId) throws SQLException;

    /**
     * Tài khoản active có role Guest / Spa Therapist / Receptionist / Admin / Manager — cho trang đăng nhập thử.
     *
     * @return danh sách tài khoản, sắp theo role rồi {@code account_id}; rỗng nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    List<DevAccountRow> findDevLoginAccounts() throws SQLException;

    /**
     * Một tài khoản đăng nhập thử theo id, cùng điều kiện với {@link #findDevLoginAccounts()}.
     *
     * @param accountId mã tài khoản được chọn trên trang đăng nhập thử
     * @return tài khoản, hoặc {@code null} nếu không active hoặc không có role được phép
     * @throws SQLException khi lỗi truy vấn database
     */
    DevAccountRow findDevLoginAccount(int accountId) throws SQLException;
}
