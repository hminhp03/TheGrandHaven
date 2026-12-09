package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.ConsentRecordDao;
import com.grandhaven.dao.GuestProfileDao;
import com.grandhaven.dao.HealthProfileDao;
import com.grandhaven.dao.impl.AccountDaoImpl;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.ConsentRecordDaoImpl;
import com.grandhaven.dao.impl.GuestProfileDaoImpl;
import com.grandhaven.dao.impl.HealthProfileDaoImpl;
import com.grandhaven.model.Account;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.ConsentRecord;
import com.grandhaven.model.GuestProfile;
import com.grandhaven.service.DataDeletionService;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.PasswordHasher;

import java.sql.Connection;
import java.time.LocalDateTime;

/**
 * Xử lý nghiệp vụ xóa dữ liệu theo UC05.
 *
 * Layer: Service
 * Module: 1
 * UC: UC05
 * BR: Decree 356/2025 Article 6
 * @author TheGrandHaven Team
 */
public class DataDeletionServiceImpl implements DataDeletionService {

    private final HealthProfileDao healthProfileDao = new HealthProfileDaoImpl();
    private final AuditLogDao auditLogDao = new AuditLogDaoImpl();
    private final ConsentRecordDao consentRecordDao = new ConsentRecordDaoImpl();
    private final GuestProfileDao guestProfileDao = new GuestProfileDaoImpl();
    private final AccountDao accountDao = new AccountDaoImpl();

    @Override
    public int findGuestProfileId(int accountId) throws Exception {
        GuestProfile guestProfile = guestProfileDao.findByAccountId(accountId);
        return guestProfile == null ? 0 : guestProfile.getGuestProfileId();
    }

    @Override
    public boolean checkDeletionEligibility(int guestProfileId) throws Exception {

        return !guestProfileDao.hasActiveBookings(guestProfileId);
    }

    @Override
    // Đọc hiểu: Xác nhận mật khẩu và điều kiện lưu trú rồi xóa hồ sơ, ghi thu hồi consent và audit cùng giao dịch.
    public void permanentDelete(int guestProfileId, int accountId, String confirmedPassword) throws Exception {

        Account account = accountDao.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }

        if (account.getPasswordHash() != null && !account.getPasswordHash().isEmpty()) {
            if (confirmedPassword == null || !PasswordHasher.verify(confirmedPassword, account.getPasswordHash())) {
                throw new IllegalArgumentException("Mật khẩu xác nhận không chính xác.");
            }
        }


        if (!checkDeletionEligibility(guestProfileId)) {
            throw new IllegalStateException("Không thể xóa dữ liệu: Quý khách vẫn còn kỳ nghỉ đang hoạt động hoặc sắp diễn ra.");
        }

        Connection conn = null;
        try {
            conn = DbContext.getConnection();
            conn.setAutoCommit(false);


            int rows = healthProfileDao.hardDeleteByGuestProfileId(conn, guestProfileId);


            ConsentRecord withdrawalRecord = new ConsentRecord();
            withdrawalRecord.setGuestProfileId(guestProfileId);
            withdrawalRecord.setConsentType("HEALTH_DATA_DELETION");
            withdrawalRecord.setConsented(false);
            withdrawalRecord.setConsentTimestamp(LocalDateTime.now());
            withdrawalRecord.setIpAddress("RightToDeletion-Purge");
            consentRecordDao.insert(conn, withdrawalRecord);


            AuditLog log = new AuditLog();
            log.setAccountId(accountId);
            log.setAction("DELETE");
            log.setEntityAffected("health_profile");
            log.setTimestamp(LocalDateTime.now());
            log.setDetails("{\"event\":\"HealthDataPurged\",\"rowsDeleted\":" + rows + ",\"law\":\"Decree_356_2025\"}");
            auditLogDao.insert(conn, log);

            conn.commit();
        } catch (Exception e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}
