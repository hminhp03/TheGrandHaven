package com.grandhaven.dao;

import com.grandhaven.model.ConsentRecord;
import java.sql.SQLException;

import java.sql.Connection;

/**
 * DAO Interface cho bảng consent_record.
 * Layer: DAO
 * Module: 1
 * UC: UC02, UC05
 * BR: BR-04
 *
 * @author TheGrandHaven Team
 */
public interface ConsentRecordDao {
    void insert(ConsentRecord record) throws SQLException;
    void insert(Connection conn, ConsentRecord record) throws SQLException;
    boolean hasConsented(int guestProfileId, String consentType) throws SQLException;
    ConsentRecord findLatestConsent(int guestProfileId, String consentType) throws SQLException;
}
