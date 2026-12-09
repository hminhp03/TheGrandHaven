package com.grandhaven.spa.support.dao;

import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * SpaAccountDaoImpl — bản TẠM tra cứu tài khoản cho {@code SpaAuth} và trang đăng nhập thử. Xoá khi merge.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-03
 * <p>Actor:   Guest, Spa Therapist, Receptionist, Manager
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAccountServiceImpl → [SpaAccountDaoImpl] → DB (account, account_role, role, guest_profile)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaAccountDaoImpl implements SpaAccountDao {

    private static final String DEV_COLUMNS =
            "SELECT a.account_id, a.full_name, a.email, r.role_name, gp.guest_profile_id "
            + "FROM account a "
            + "JOIN account_role ar ON ar.account_id = a.account_id "
            + "JOIN role r ON r.role_id = ar.role_id "
            + "LEFT JOIN guest_profile gp ON gp.account_id = a.account_id "
            + "WHERE a.is_active = 1 "
            + "  AND r.role_name IN (N'Guest', N'Spa Therapist', N'Receptionist', N'Admin', N'Manager') ";

    @Override
    public Integer findGuestProfileId(int accountId) throws SQLException {
        // BR-03: hồ sơ khách của tài khoản — dùng cho bước phân quyền vai trò Guest
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT guest_profile_id FROM guest_profile WHERE account_id = ?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    @Override
    public String findFullName(int accountId) throws SQLException {
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT full_name FROM account WHERE account_id = ?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    @Override
    public List<DevAccountRow> findDevLoginAccounts() throws SQLException {
        List<DevAccountRow> out = new ArrayList<>();
        // BR-03: chỉ tài khoản active có role được phép (lọc trong DEV_COLUMNS)
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(DEV_COLUMNS
                        + "ORDER BY CASE r.role_name WHEN N'Guest' THEN 1 WHEN N'Spa Therapist' THEN 2 "
                        + "WHEN N'Receptionist' THEN 3 ELSE 4 END, a.account_id");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(map(rs));
            }
        }
        return out;
    }

    @Override
    public DevAccountRow findDevLoginAccount(int accountId) throws SQLException {
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(DEV_COLUMNS + "AND a.account_id = ?")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private static DevAccountRow map(ResultSet rs) throws SQLException {
        int rawGuestProfileId = rs.getInt("guest_profile_id");
        Integer guestProfileId = rs.wasNull() ? null : rawGuestProfileId;
        return new DevAccountRow(rs.getInt("account_id"), rs.getString("full_name"), rs.getString("email"),
                rs.getString("role_name"), guestProfileId);
    }
}
