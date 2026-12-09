package com.grandhaven.dao.impl;

import com.grandhaven.dao.GuestProfileDao;
import com.grandhaven.model.GuestProfile;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Cài đặt truy cập dữ liệu hồ sơ khách.
 *
 * Layer: DAO
 * Module: 1
 * UC: UC01, UC02, UC05
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class GuestProfileDaoImpl implements GuestProfileDao {

    @Override
    public int findIdByAccountId(Connection conn, int accountId) throws SQLException {
        String sql = "SELECT guest_profile_id FROM guest_profile WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    @Override
    public int insert(Connection conn, int accountId) throws SQLException {
        String sql = "INSERT INTO guest_profile (account_id) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, accountId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Could not create guest profile for account " + accountId);
    }

    @Override
    public GuestProfile findByAccountId(int accountId) throws SQLException {
        String sql = "SELECT * FROM guest_profile WHERE account_id = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public GuestProfile findById(int guestProfileId) throws SQLException {
        String sql = "SELECT * FROM guest_profile WHERE guest_profile_id = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public int insert(GuestProfile profile) throws SQLException {
        String sql = "INSERT INTO guest_profile (account_id, date_of_birth, gender, nationality, id_number, id_type, id_data_encrypted, loyalty_points) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, profile.getAccountId());
            ps.setDate(2, profile.getDateOfBirth() != null ? Date.valueOf(profile.getDateOfBirth()) : null);
            ps.setString(3, profile.getGender());
            ps.setString(4, profile.getNationality());
            ps.setString(5, profile.getIdNumber());
            ps.setString(6, profile.getIdType());
            ps.setString(7, profile.getIdDataEncrypted());
            ps.setInt(8, profile.getLoyaltyPoints());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean hasActiveBookings(int guestProfileId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM booking WHERE guest_profile_id = ? " +
                     "AND booking_status IN ('Pending', 'Confirmed', 'Checked-In')";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private GuestProfile mapRow(ResultSet rs) throws SQLException {
        GuestProfile p = new GuestProfile();
        p.setGuestProfileId(rs.getInt("guest_profile_id"));
        p.setAccountId(rs.getInt("account_id"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            p.setDateOfBirth(dob.toLocalDate());
        }
        p.setGender(rs.getString("gender"));
        p.setNationality(rs.getString("nationality"));
        p.setIdNumber(rs.getString("id_number"));
        p.setIdType(rs.getString("id_type"));
        p.setIdDataEncrypted(rs.getString("id_data_encrypted"));
        p.setLoyaltyPoints(rs.getInt("loyalty_points"));
        return p;
    }

    @Override
    public Integer findIdByAccountId(int accountId) throws SQLException {
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT guest_profile_id FROM guest_profile WHERE account_id = ?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }
}
