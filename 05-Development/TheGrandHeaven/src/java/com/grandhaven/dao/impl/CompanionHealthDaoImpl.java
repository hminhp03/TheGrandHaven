package com.grandhaven.dao.impl;

import com.grandhaven.dao.CompanionHealthDao;
import com.grandhaven.model.HealthProfile;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO implementation cho hồ sơ sức khỏe nhập hộ ({@code health_profile.declaration_id}, {@code consent_record.declaration_id}).
 * Cần chạy SYNC [S20] của resort.sql trước.
 *
 * <p>Layer: DAO
 * <p>Module: 1
 * <p>UC: UC02, UC05
 * <p>BR: BR-03, BR-04
 *
 * @author TheGrandHaven Team
 */
public class CompanionHealthDaoImpl implements CompanionHealthDao {

    private static final String SQL_FIND =
            "SELECT health_profile_id, declaration_id, entered_by_account_id, data_category, condition_name, severity, "
          + "       notes_encrypted, consent_given, consent_timestamp "
          + "FROM health_profile WHERE declaration_id = ? AND is_deleted = 0 ORDER BY health_profile_id";

    @Override
    public List<HealthProfile> findByDeclaration(int declarationId) throws SQLException {
        List<HealthProfile> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND)) {
            ps.setInt(1, declarationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HealthProfile hp = new HealthProfile();
                    hp.setHealthProfileId(rs.getInt("health_profile_id"));
                    hp.setDeclarationId(rs.getInt("declaration_id"));
                    hp.setEnteredByAccountId(rs.getInt("entered_by_account_id"));
                    hp.setDataCategory(rs.getString("data_category"));
                    hp.setConditionName(rs.getString("condition_name"));
                    hp.setSeverity(rs.getString("severity"));
                    hp.setNotesEncrypted(rs.getString("notes_encrypted"));
                    hp.setConsentGiven(rs.getBoolean("consent_given"));
                    Timestamp ts = rs.getTimestamp("consent_timestamp");
                    hp.setConsentTimestamp(ts == null ? null : ts.toLocalDateTime());
                    list.add(hp);
                }
            }
        }
        return list;
    }

    @Override
    public Map<Integer, Integer> countByDeclarations(Collection<Integer> declarationIds) throws SQLException {
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        if (declarationIds == null || declarationIds.isEmpty()) {
            return counts;
        }
        String sql = "SELECT declaration_id, COUNT(*) AS n FROM health_profile WHERE is_deleted = 0 "
                + "AND declaration_id IN (" + placeholders(declarationIds.size()) + ") GROUP BY declaration_id";
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, declarationIds);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    counts.put(rs.getInt("declaration_id"), rs.getInt("n"));
                }
            }
        }
        return counts;
    }

    @Override
    public int deleteByDeclaration(Connection conn, int declarationId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM health_profile WHERE declaration_id = ?")) {
            ps.setInt(1, declarationId);
            return ps.executeUpdate();
        }
    }

    @Override
    public int deleteByDeclarationAndCategory(Connection conn, int declarationId, String dataCategory) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM health_profile WHERE declaration_id = ? AND data_category = ?")) {
            ps.setInt(1, declarationId);
            ps.setString(2, dataCategory);
            return ps.executeUpdate();
        }
    }

    @Override
    public int updatePhysicalConsent(Connection conn, int declarationId, boolean consented, LocalDateTime at)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE health_profile SET consent_given = ?, consent_timestamp = ? "
                + "WHERE declaration_id = ? AND data_category = N'PHYSICAL_CONDITION' AND is_deleted = 0")) {
            ps.setBoolean(1, consented);
            ps.setTimestamp(2, Timestamp.valueOf(at));
            ps.setInt(3, declarationId);
            return ps.executeUpdate();
        }
    }

    @Override
    public int deleteItem(Connection conn, int declarationId, int healthProfileId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM health_profile WHERE health_profile_id = ? AND declaration_id = ?")) {
            ps.setInt(1, healthProfileId);
            ps.setInt(2, declarationId);
            return ps.executeUpdate();
        }
    }

    @Override
    public void insert(Connection conn, HealthProfile hp) throws SQLException {
        String sql = "INSERT INTO health_profile "
                + "(guest_profile_id, declaration_id, entered_by_account_id, data_category, condition_name, severity, "
                + " notes_encrypted, consent_given, consent_timestamp, is_deleted) "
                + "VALUES (NULL, ?, ?, ?, ?, ?, ?, ?, ?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hp.getDeclarationId());
            ps.setInt(2, hp.getEnteredByAccountId());
            ps.setString(3, hp.getDataCategory());
            ps.setString(4, hp.getConditionName());
            ps.setString(5, hp.getSeverity());
            ps.setString(6, hp.getNotesEncrypted() != null ? hp.getNotesEncrypted() : "");
            ps.setBoolean(7, hp.isConsentGiven());
            ps.setTimestamp(8, hp.getConsentTimestamp() != null ? Timestamp.valueOf(hp.getConsentTimestamp()) : null);
            ps.executeUpdate();
        }
    }

    @Override
    public void insertConsent(Connection conn, int declarationId, int givenByAccountId, String consentType,
            boolean consented, LocalDateTime at, String ipAddress) throws SQLException {
        String sql = "INSERT INTO consent_record "
                + "(guest_profile_id, declaration_id, given_by_account_id, consent_type, is_consented, consent_timestamp, ip_address) "
                + "VALUES (NULL, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, declarationId);
            ps.setInt(2, givenByAccountId);
            ps.setString(3, consentType);
            ps.setBoolean(4, consented);
            ps.setTimestamp(5, at != null ? Timestamp.valueOf(at) : null);
            ps.setString(6, ipAddress);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Integer> findDeclarationIdsByBooking(Connection conn, int bookingId) throws SQLException {
        String sql = "SELECT rd.declaration_id FROM residence_declaration rd "
                + "JOIN room_booking rb ON rb.room_booking_id = rd.room_booking_id "
                + "WHERE rb.booking_id = ? ORDER BY rd.declaration_id";
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    @Override
    public int deleteByDeclarations(Connection conn, Collection<Integer> declarationIds) throws SQLException {
        if (declarationIds == null || declarationIds.isEmpty()) {
            return 0;
        }
        String sql = "DELETE FROM health_profile WHERE declaration_id IN (" + placeholders(declarationIds.size()) + ")";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, declarationIds);
            return ps.executeUpdate();
        }
    }

    @Override
    public Map<Integer, Integer> bookingIdsByRoom(Collection<Integer> roomBookingIds) throws SQLException {
        Map<Integer, Integer> out = new LinkedHashMap<>();
        if (roomBookingIds == null || roomBookingIds.isEmpty()) {
            return out;
        }
        String sql = "SELECT room_booking_id, booking_id FROM room_booking WHERE room_booking_id IN ("
                + placeholders(roomBookingIds.size()) + ")";
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, roomBookingIds);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.put(rs.getInt("room_booking_id"), rs.getInt("booking_id"));
                }
            }
        }
        return out;
    }

    @Override
    public Map<Integer, DataSummary> summarizeByBooking(Collection<Integer> bookingIds) throws SQLException {
        Map<Integer, DataSummary> out = new LinkedHashMap<>();
        if (bookingIds == null || bookingIds.isEmpty()) {
            return out;
        }
        String sql = "SELECT rb.booking_id, COUNT(*) AS n, COUNT(DISTINCT hp.declaration_id) AS guests "
                + "FROM health_profile hp "
                + "JOIN residence_declaration rd ON rd.declaration_id = hp.declaration_id "
                + "JOIN room_booking rb ON rb.room_booking_id = rd.room_booking_id "
                + "WHERE hp.is_deleted = 0 AND rb.booking_id IN (" + placeholders(bookingIds.size()) + ") "
                + "GROUP BY rb.booking_id";
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, bookingIds);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.put(rs.getInt("booking_id"), new DataSummary(rs.getInt("n"), rs.getInt("guests")));
                }
            }
        }
        return out;
    }

    @Override
    public List<DataHolder> findDataHolders(Collection<Integer> bookingIds) throws SQLException {
        List<DataHolder> out = new ArrayList<>();
        if (bookingIds == null || bookingIds.isEmpty()) {
            return out;
        }
        String sql = "SELECT rb.booking_id, rd.declaration_id, rd.guest_name, COUNT(*) AS n "
                + "FROM health_profile hp "
                + "JOIN residence_declaration rd ON rd.declaration_id = hp.declaration_id "
                + "JOIN room_booking rb ON rb.room_booking_id = rd.room_booking_id "
                + "WHERE hp.is_deleted = 0 AND rb.booking_id IN (" + placeholders(bookingIds.size()) + ") "
                + "GROUP BY rb.booking_id, rd.declaration_id, rd.guest_name "
                + "ORDER BY rb.booking_id, rd.declaration_id";
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, bookingIds);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new DataHolder(rs.getInt("booking_id"), rs.getInt("declaration_id"),
                            rs.getString("guest_name"), rs.getInt("n")));
                }
            }
        }
        return out;
    }

    private static String placeholders(int count) {
        return String.join(",", java.util.Collections.nCopies(count, "?"));
    }

    private static void bind(PreparedStatement ps, Collection<Integer> ids) throws SQLException {
        int index = 1;
        for (Integer id : ids) {
            ps.setInt(index++, id);
        }
    }
}
