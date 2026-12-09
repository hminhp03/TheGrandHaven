package com.grandhaven.dto;

import com.grandhaven.constant.RoleName;

/**
 * ============================================================================
 * ĐỐI TƯỢNG XÁC THỰC NGƯỜI DÙNG THAO TÁC BUỒNG PHÒNG (SECURITY ACTOR DTO)
 * ============================================================================
 * Layer   : Security DTO
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26–UC30
 * BR      : BR-03 (Kiểm tra phân quyền tối thiểu RBAC)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đại diện cho nhân viên đang tương tác với hệ thống buồng phòng (ID, vai trò, quyền hạn).
 * - Đóng gói các hàm kiểm tra quyền tiện lợi: isHousekeeper(), isMaintenance(), isManager(), canWrite().
 * ============================================================================
 */
public final class HousekeepingActor {
    private final int accountId;
    private final RoleName role;

    public HousekeepingActor(int accountId, RoleName role) {
        if (accountId <= 0 || role == null) {
            throw new IllegalArgumentException("A valid account and role are required");
        }
        this.accountId = accountId;
        this.role = role;
    }

    public int getAccountId() { return accountId; }
    public RoleName getRole() { return role; }
    public boolean isManager() { return role == RoleName.ADMIN || role == RoleName.MANAGER; }
    public boolean isSupervisor() { return isManager() || role == RoleName.RECEPTIONIST; }
    public boolean isHousekeeper() { return role == RoleName.HOUSEKEEPER; }
    public boolean isMaintenance() { return role == RoleName.MAINTENANCE; }
    public boolean isMaintenanceStaff() { return role == RoleName.MAINTENANCE; }
    public boolean canAssign() { return isSupervisor(); }
    public boolean isCanAssign() { return canAssign(); }
    /** Ghi minibar / giặt là: Housekeeper và Admin/Manager; Lễ tân chỉ xem (nhóm chốt 11/11/2026). */
    public boolean canWrite() { return role == RoleName.HOUSEKEEPER || isManager(); }
    public boolean isCanWrite() { return canWrite(); }
    public boolean canView() {
        return canWrite() || role == RoleName.RECEPTIONIST || role == RoleName.MAINTENANCE;
    }
}
