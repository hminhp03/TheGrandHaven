package com.grandhaven.dao.impl;

import com.grandhaven.dao.ConsentRecordDao;
import com.grandhaven.model.ConsentRecord;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Cài đặt {@link ConsentRecordDao} cho bảng {@code consent_record}.
 *
 * Layer: DAO
 * Module: 1
 * UC: UC02
 * BR: BR-04 (explicit consent is recorded with time and IP)
 * @author The Grand Haven Team
 */
public class ConsentRecordDaoImpl implements ConsentRecordDao {

    @Override
    public void insert(ConsentRecord record) throws SQLException {
        String sql = "INSERT INTO consent_record (guest_profile_id, consent_type, is_consented, consent_timestamp, ip_address) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, record.getGuestProfileId());
            ps.setString(2, record.getConsentType());
            ps.setBoolean(3, record.isConsented());
            ps.setTimestamp(4, record.getConsentTimestamp() != null ? Timestamp.valueOf(record.getConsentTimestamp()) : null);
            ps.setString(5, record.getIpAddress());
            ps.executeUpdate();
        }
    }

    @Override
    public void insert(Connection conn, ConsentRecord record) throws SQLException {
        String sql = "INSERT INTO consent_record (guest_profile_id, consent_type, is_consented, consent_timestamp, ip_address) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, record.getGuestProfileId());
            ps.setString(2, record.getConsentType());
            ps.setBoolean(3, record.isConsented());
            ps.setTimestamp(4, record.getConsentTimestamp() != null ? Timestamp.valueOf(record.getConsentTimestamp()) : null);
            ps.setString(5, record.getIpAddress());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean hasConsented(int guestProfileId, String consentType) throws SQLException {
        String sql = "SELECT TOP 1 is_consented FROM consent_record " +
                     "WHERE guest_profile_id = ? AND consent_type = ? " +
                     "ORDER BY consent_timestamp DESC";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestProfileId);
            ps.setString(2, consentType);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("is_consented");
                }
            }
        }
        return false;
    }

    @Override
    public ConsentRecord findLatestConsent(int guestProfileId, String consentType) throws SQLException {
        String sql = "SELECT TOP 1 consent_id, guest_profile_id, consent_type, is_consented, consent_timestamp, ip_address " +
                     "FROM consent_record " +
                     "WHERE guest_profile_id = ? AND consent_type = ? " +
                     "ORDER BY consent_timestamp DESC";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestProfileId);
            ps.setString(2, consentType);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ConsentRecord cr = new ConsentRecord();
                    cr.setConsentId(rs.getInt("consent_id"));
                    cr.setGuestProfileId(rs.getInt("guest_profile_id"));
                    cr.setConsentType(rs.getString("consent_type"));
                    cr.setConsented(rs.getBoolean("is_consented"));
                    Timestamp ts = rs.getTimestamp("consent_timestamp");
                    if (ts != null) cr.setConsentTimestamp(ts.toLocalDateTime());
                    cr.setIpAddress(rs.getString("ip_address"));
                    return cr;
                }
            }
        }
        return null;
    }
}
