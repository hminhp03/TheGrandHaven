package com.grandhaven.filter;

import com.grandhaven.constant.RoleName;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * ============================================================================
 * BỘ LỌC AN NINH VÀ XÁC THỰC PHÂN QUYỀN BUỒNG PHÒNG (FILTER LAYER)
 * ============================================================================
 * Layer   : Filter (Tầng lọc phân quyền thứ nhất - First-tier Security)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26–UC30
 * BR      : BR-03 (Phân quyền tối thiểu RBAC kiểm tra ở 2 tầng: Filter + SQL WHERE)
 * Khai báo: Đăng ký trong web.xml (Coding-Convention §6.7: Filter không dùng @WebFilter)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Bảo vệ mọi URL pattern thuộc tiền tố /housekeeping/ (mọi đường dẫn con):
 *   1. Kiểm tra Session đăng nhập hợp lệ (chống Unauthenticated Access).
 *   2. Kiểm tra vai trò (Role): Chỉ các vai trò nhân viên liên quan (Housekeeper,
 *      Maintenance Staff, Receptionist, Manager, Admin) mới được phép truy cập.
 *   3. Điều hướng người dùng chưa đăng nhập về trang đăng nhập hệ thống (/auth/login).
 * ============================================================================
 */
public class HousekeepingAuthFilter implements Filter {
    @Override
    public void doFilter(jakarta.servlet.ServletRequest servletRequest,
            jakarta.servlet.ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        HttpSession session = request.getSession(false);
        if (session == null || !isStaff(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean isStaff(Object value) {
        if (value instanceof RoleName) {
            RoleName role = (RoleName) value;
            return role == RoleName.HOUSEKEEPER || role == RoleName.RECEPTIONIST
                    || role == RoleName.ADMIN || role == RoleName.MANAGER
                    || role == RoleName.MAINTENANCE;
        }
        if (value instanceof String) {
            for (RoleName role : RoleName.values()) {
                if ((role == RoleName.HOUSEKEEPER || role == RoleName.RECEPTIONIST
                        || role == RoleName.ADMIN || role == RoleName.MANAGER
                        || role == RoleName.MAINTENANCE)
                        && (role.name().equalsIgnoreCase((String) value)
                        || role.getDbName().equalsIgnoreCase((String) value))) {
                    return true;
                }
            }
        }
        return false;
    }
}
