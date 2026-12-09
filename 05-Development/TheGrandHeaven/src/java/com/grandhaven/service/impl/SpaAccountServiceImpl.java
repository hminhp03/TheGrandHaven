package com.grandhaven.service.impl;

import com.grandhaven.service.SpaAccountService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.dao.DevAccountRow;
import com.grandhaven.spa.support.dao.SpaAccountDao;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SpaAccountServiceImpl — cài đặt {@link SpaAccountService}: gọi {@code SpaAccountDao}, đổi {@code SQLException}
 * thành {@code BusinessException("M3-017")} để tầng Controller không phải import {@code java.sql}.
 *
 * <p>Bản TẠM của Module 3 — xoá khi merge cùng {@code SpaAccountDao}.
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1)
 * <p>UC:      UC11–UC15 (xác định người dùng hiện tại cho mọi màn hình spa)
 * <p>BR:      BR-03 (RBAC — cung cấp vai trò / hồ sơ khách cho bước phân quyền)
 * <p>Actor:   Guest, Spa Therapist, Receptionist, Manager
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAuth / DevLoginServlet → [SpaAccountServiceImpl] → SpaAccountDao → DB (account)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaAccountServiceImpl implements SpaAccountService {

    private static final Logger LOGGER = Logger.getLogger(SpaAccountServiceImpl.class.getName());
    private static final String DB_ERROR = "M3-017";

    private final SpaAccountDao accountDao;

    /**
     * Tạo Service với DAO cho trước (constructor injection — ADR-M3-005).
     *
     * @param accountDao DAO tra cứu tài khoản (bản JDBC thật hoặc bản giả khi test)
     */
    public SpaAccountServiceImpl(SpaAccountDao accountDao) {
        this.accountDao = accountDao;
    }

    @Override
    public Integer getGuestProfileIdByAccountId(int accountId) {
        try {
            // BR-03 (RBAC): hồ sơ khách quyết định khách chỉ thấy dữ liệu của mình
            return accountDao.findGuestProfileId(accountId);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "M3 cannot read guest_profile_id for accountId=" + accountId, e);
            throw new BusinessException(DB_ERROR);
        }
    }

    @Override
    public String getFullNameByAccountId(int accountId) {
        try {
            return accountDao.findFullName(accountId);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "M3 cannot read full_name for accountId=" + accountId, e);
            throw new BusinessException(DB_ERROR);
        }
    }

    @Override
    public List<DevAccountRow> getDevLoginAccounts() {
        try {
            return accountDao.findDevLoginAccounts();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "M3 dev login cannot list accounts", e);
            throw new BusinessException(DB_ERROR);
        }
    }

    @Override
    public DevAccountRow getDevLoginAccountById(int accountId) {
        try {
            return accountDao.findDevLoginAccount(accountId);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "M3 dev login failed for accountId=" + accountId, e);
            throw new BusinessException(DB_ERROR);
        }
    }
}
