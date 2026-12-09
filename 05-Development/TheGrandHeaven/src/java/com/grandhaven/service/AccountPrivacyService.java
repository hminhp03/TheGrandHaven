package com.grandhaven.service;

import com.grandhaven.dto.response.AccountDataResponse;
import java.sql.SQLException;

/**
 * Xuất thông tin và xóa tài khoản sau khi xác minh danh tính.
 *
 * Layer: Service. Module: 1. UC: UC01, UC05. BR: BR-03, BR-05.
 * @author TheGrandHaven Team
 */
public interface AccountPrivacyService {
    AccountDataResponse exportData(int accountId, String password) throws SQLException;
    void deleteAccount(int accountId, String password, boolean confirmed) throws SQLException;
}
