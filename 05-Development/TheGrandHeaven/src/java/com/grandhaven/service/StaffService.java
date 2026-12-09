package com.grandhaven.service;

import com.grandhaven.dto.response.StaffAccountDto;
import java.util.List;

/**
 * Dịch vụ quản lý nhân viên và phân quyền theo vai trò (UC03).
 *
 * Layer: Service
 * Module: 1
 * UC: UC03
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public interface StaffService {
    List<StaffAccountDto> searchStaff(String role, Boolean isActive, String query) throws Exception;
    void createStaff(String fullName, String email, String phone, String roleName, int operatorId) throws Exception;
    void updateStaff(int accountId, String fullName, String email, String phone, String roleName, int operatorId) throws Exception;
    void toggleStaffStatus(int targetAccountId, boolean isActive, int operatorId) throws Exception;

    long[] getReceptionKpis(boolean month);

    long[] getHousekeepingKpis(boolean month);

    long[] getSpaKpis(boolean month);
}
