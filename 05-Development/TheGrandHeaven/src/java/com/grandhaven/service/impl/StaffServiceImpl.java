package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.StaffKpiDao;
import com.grandhaven.dao.impl.AccountDaoImpl;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.StaffKpiDaoImpl;
import com.grandhaven.dto.response.StaffAccountDto;
import com.grandhaven.model.AuditLog;
import com.grandhaven.service.StaffService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Xử lý quản lý nhân viên và gán vai trò (UC03).
 *
 * Layer: Service
 * Module: 1
 * UC: UC03
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public class StaffServiceImpl implements StaffService {

    private final AccountDao accountDao;
    private static final Logger LOGGER = Logger.getLogger(StaffServiceImpl.class.getName());

    private final AuditLogDao auditLogDao;
    private final StaffKpiDao staffKpiDao = new StaffKpiDaoImpl();

    public StaffServiceImpl() {
        this(new AccountDaoImpl(), new AuditLogDaoImpl());
    }

    StaffServiceImpl(AccountDao accountDao, AuditLogDao auditLogDao) {
        this.accountDao = accountDao;
        this.auditLogDao = auditLogDao;
    }

    @Override
    public List<StaffAccountDto> searchStaff(String role, Boolean isActive, String query) throws Exception {
        return accountDao.searchStaff(role, isActive, query);
    }

    @Override
    // Đọc hiểu: Kiểm tra tên và email trước khi tạo nhân viên, gán vai trò và ghi audit.
    public void createStaff(String fullName, String email, String phone, String roleName, int operatorId) throws Exception {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Họ và tên nhân viên không được để trống.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống.");
        }


        if (accountDao.existsByEmail(email.trim().toLowerCase())) {
            throw new IllegalArgumentException("Email này đã được sử dụng bởi một tài khoản khác.");
        }

        int newAccountId = accountDao.createStaffAccount(fullName.trim(), email.trim().toLowerCase(), phone, roleName);


        AuditLog audit = new AuditLog();
        audit.setAccountId(operatorId);
        audit.setAction("CREATE");
        audit.setEntityAffected("account");
        audit.setTimestamp(LocalDateTime.now());
        audit.setDetails("{\"event\":\"StaffCreated\",\"newAccountId\":" + newAccountId + ",\"role\":\"" + roleName + "\"}");
        auditLogDao.insert(audit);
    }

    @Override
    // Đọc hiểu: Kiểm tra email trùng và bảo vệ quản trị viên cuối cùng trước khi cập nhật nhân viên.
    public void updateStaff(int accountId, String fullName, String email, String phone, String roleName, int operatorId) throws Exception {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Họ và tên nhân viên không được để trống.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống.");
        }


        if (accountDao.existsByEmailAndExcludeId(email.trim().toLowerCase(), accountId)) {
            throw new IllegalArgumentException("Email này đã được sử dụng bởi một tài khoản khác.");
        }


        String currentRole = accountDao.getRoleName(accountId);
        if (("Admin".equalsIgnoreCase(currentRole) || "Manager".equalsIgnoreCase(currentRole))
                && (!"Admin".equalsIgnoreCase(roleName) && !"Manager".equalsIgnoreCase(roleName))) {
            int otherAdmins = accountDao.countActiveManagersExcept(accountId);
            if (otherAdmins <= 0) {
                throw new IllegalStateException("Không thể đổi vai trò của Quản lý Hệ thống (Admin) cuối cùng.");
            }
        }

        accountDao.updateStaffAccount(accountId, fullName.trim(), email.trim().toLowerCase(), phone, roleName);


        AuditLog audit = new AuditLog();
        audit.setAccountId(operatorId);
        audit.setAction("UPDATE");
        audit.setEntityAffected("account");
        audit.setTimestamp(LocalDateTime.now());
        audit.setDetails("{\"event\":\"StaffUpdated\",\"targetAccountId\":" + accountId + ",\"role\":\"" + roleName + "\"}");
        auditLogDao.insert(audit);
    }

    @Override
    // Đọc hiểu: Chặn tự vô hiệu hóa và bảo vệ quản trị viên cuối cùng trước khi đổi trạng thái.
    public void toggleStaffStatus(int targetAccountId, boolean isActive, int operatorId) throws Exception {

        if (targetAccountId == operatorId && !isActive) {
            throw new IllegalStateException("Bạn không thể tự vô hiệu hóa tài khoản của chính mình.");
        }


        if (!isActive) {
            String role = accountDao.getRoleName(targetAccountId);
            if ("Admin".equalsIgnoreCase(role) || "Manager".equalsIgnoreCase(role)) {
                int otherAdmins = accountDao.countActiveManagersExcept(targetAccountId);
                if (otherAdmins <= 0) {
                    throw new IllegalStateException("Không thể vô hiệu hóa Quản lý Hệ thống (Admin) cuối cùng.");
                }
            }
        }

        accountDao.toggleStaffStatus(targetAccountId, isActive);


        AuditLog audit = new AuditLog();
        audit.setAccountId(operatorId);
        audit.setAction("UPDATE");
        audit.setEntityAffected("account");
        audit.setTimestamp(LocalDateTime.now());
        audit.setDetails("{\"event\":\"StaffStatusChanged\",\"targetAccountId\":" + targetAccountId + ",\"isActive\":" + isActive + "}");
        auditLogDao.insert(audit);
    }

    @Override
    public long[] getReceptionKpis(boolean month) {
        try {
            return staffKpiDao.countReceptionKpis(month);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC03: reception overview numbers unavailable", e);
            return new long[4];
        }
    }

    @Override
    public long[] getHousekeepingKpis(boolean month) {
        try {
            return staffKpiDao.countHousekeepingKpis(month);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC03: housekeeping overview numbers unavailable", e);
            return new long[4];
        }
    }

    @Override
    public long[] getSpaKpis(boolean month) {
        try {
            return staffKpiDao.countSpaKpis(month);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC03: spa overview numbers unavailable", e);
            return new long[3];
        }
    }
}
