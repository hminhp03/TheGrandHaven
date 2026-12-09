package com.grandhaven.dao;

import com.grandhaven.dto.response.AccountDataResponse;
import com.grandhaven.model.Account;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Truy cập dữ liệu phục vụ xuất thông tin và xóa tài khoản.
 *
 * Layer: DAO. Module: 1. UC: UC01, UC05. BR: BR-03, BR-05.
 * @author TheGrandHaven Team
 */
public interface AccountPrivacyDao {
    Account lockAccount(Connection connection, int accountId) throws SQLException;
    boolean hasStaffRole(Connection connection, int accountId) throws SQLException;
    boolean hasOutstandingStay(Connection connection, int accountId) throws SQLException;
    AccountDataResponse exportData(Connection connection, int accountId) throws SQLException;
    void eraseData(Connection connection, int accountId, String erasedEmail) throws SQLException;
    void audit(Connection connection, int accountId, String action) throws SQLException;
}
