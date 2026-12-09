package com.grandhaven.dao.impl;

import com.grandhaven.dao.AccountPrivacyDao;
import com.grandhaven.dto.response.AccountDataResponse;
import com.grandhaven.model.Account;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Truy vấn dữ liệu của tài khoản theo danh sách trường được phép. Dịch vụ quản lý giao dịch.
 *
 * Layer: DAO. Module: 1. UC: UC01, UC05. BR: BR-03, BR-05.
 * @author TheGrandHaven Team
 */
public class AccountPrivacyDaoImpl implements AccountPrivacyDao {
    @Override
    public Account lockAccount(Connection connection, int accountId) throws SQLException {
        // BR-03: Chỉ truy cập tài khoản đang hoạt động được xác định từ phiên đã xác thực.
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT account_id, password_hash, account_type FROM account WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE account_id = ? AND is_active = 1")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { return null; }
                Account account = new Account();
                account.setAccountId(rs.getInt("account_id"));
                account.setPasswordHash(rs.getString("password_hash"));
                account.setAccountType(rs.getString("account_type"));
                return account;
            }
        }
    }

    @Override
    public boolean hasStaffRole(Connection connection, int accountId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM account_role ar JOIN role r ON r.role_id = ar.role_id "
                + "WHERE ar.account_id = ? AND LOWER(r.role_name) <> 'guest'")) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public boolean hasOutstandingStay(Connection connection, int accountId) throws SQLException {
        // BR-05: Khóa các kỳ lưu trú có tài khoản là chủ hoặc thành viên đến khi giao dịch xóa hoàn tất.
        String sql = "SELECT 1 FROM guest_profile gp JOIN booking b ON "
                + "(b.guest_profile_id = gp.guest_profile_id OR EXISTS "
                + "(SELECT 1 FROM room_booking rbm JOIN room_booking_member m "
                + "ON m.room_booking_id = rbm.room_booking_id WHERE rbm.booking_id = b.booking_id "
                + "AND m.guest_profile_id = gp.guest_profile_id)) WHERE gp.account_id = ? AND "
                + "(b.booking_status IN ('Pending','Confirmed','Checked-In') OR EXISTS "
                + "(SELECT 1 FROM room_booking rb WHERE rb.booking_id = b.booking_id AND rb.status = 'Checked-In') "
                + "OR EXISTS (SELECT 1 FROM room_booking rb JOIN folio f ON f.room_booking_id = rb.room_booking_id "
                + "WHERE rb.booking_id = b.booking_id AND (f.folio_status <> 'Paid' OR COALESCE(f.balance_due,0) <> 0)) "
                + "OR EXISTS (SELECT 1 FROM booking_payment bp WHERE bp.booking_id = b.booking_id "
                + "AND bp.payment_status = 'Pending') OR EXISTS "
                + "(SELECT 1 FROM room_booking rb JOIN folio f ON f.room_booking_id = rb.room_booking_id "
                + "JOIN payment p ON p.folio_id = f.folio_id WHERE rb.booking_id = b.booking_id "
                + "AND p.payment_status IN ('Pending','Pending Reconciliation')))";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public AccountDataResponse exportData(Connection connection, int accountId) throws SQLException {
        // BR-03: Giới hạn cột được xuất và lọc theo chủ sở hữu để loại thông tin bí mật và dữ liệu khách khác.
        String sql = "SELECT '1' AS schemaVersion, SYSUTCDATETIME() AS exportedAtUtc, "
                + "JSON_QUERY(COALESCE((SELECT a.account_id, a.full_name, a.email, a.phone, a.account_type, "
                + "a.is_verified, a.is_active, a.created_at, a.updated_at FROM account a WHERE a.account_id = ? "
                + "AND a.is_active = 1 FOR JSON PATH, WITHOUT_ARRAY_WRAPPER),'{}')) AS account, "
                + "JSON_QUERY(COALESCE((SELECT gp.guest_profile_id, gp.date_of_birth, gp.gender, gp.nationality, gp.loyalty_points "
                + "FROM guest_profile gp WHERE gp.account_id = ? FOR JSON PATH),'[]')) AS guestProfile, "
                + "JSON_QUERY(COALESCE((SELECT b.booking_id, b.package_id, "
                + "(SELECT rp.package_name FROM retreat_package rp WHERE rp.package_id=b.package_id) AS package_name, "
                + "(SELECT STRING_AGG(vc.category_name, N', ') FROM room_booking rb JOIN villa_category vc "
                + "ON vc.villa_category_id=rb.villa_category_id WHERE rb.booking_id=b.booking_id) AS villa_categories, "
                + "(SELECT STRING_AGG(COALESCE(rb.assigned_villa_number,v.villa_number), N', ') FROM room_booking rb "
                + "LEFT JOIN villa v ON v.villa_id=rb.villa_id WHERE rb.booking_id=b.booking_id) AS assigned_villas, "
                + "b.check_in_date, b.check_out_date, "
                + "b.booking_status, b.total_cost, b.tax_amount, b.service_charge_amount, b.guest_count, b.created_at "
                + "FROM booking b JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id "
                + "WHERE gp.account_id = ? ORDER BY b.booking_id FOR JSON PATH),'[]')) AS bookings, "
                + "JSON_QUERY(COALESCE((SELECT bp.booking_payment_id, bp.booking_id, bp.payment_option, bp.payment_method, "
                + "bp.amount, bp.payment_status, bp.paid_at FROM booking_payment bp JOIN booking b "
                + "ON b.booking_id = bp.booking_id JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id "
                + "WHERE gp.account_id = ? FOR JSON PATH),'[]')) AS bookingPayments, "
                + "JSON_QUERY(COALESCE((SELECT f.folio_id, f.room_booking_id, f.balance_due, f.folio_status, f.generated_at "
                + "FROM folio f JOIN room_booking rb ON rb.room_booking_id = f.room_booking_id "
                + "JOIN booking b ON b.booking_id = rb.booking_id JOIN guest_profile gp "
                + "ON gp.guest_profile_id = b.guest_profile_id WHERE gp.account_id = ? FOR JSON PATH),'[]')) AS folios, "
                + "JSON_QUERY(COALESCE((SELECT p.payment_id, p.folio_id, p.payment_type, p.amount, p.payment_method, "
                + "p.payment_status, p.paid_at FROM payment p JOIN folio f ON f.folio_id = p.folio_id "
                + "JOIN room_booking rb ON rb.room_booking_id = f.room_booking_id JOIN booking b "
                + "ON b.booking_id = rb.booking_id JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id "
                + "WHERE gp.account_id = ? FOR JSON PATH),'[]')) AS payments, "
                + "JSON_QUERY(COALESCE((SELECT cr.consent_type, cr.is_consented, cr.consent_timestamp FROM consent_record cr "
                + "JOIN guest_profile gp ON gp.guest_profile_id = cr.guest_profile_id "
                + "WHERE gp.account_id = ? FOR JSON PATH),'[]')) AS consents FOR JSON PATH, WITHOUT_ARRAY_WRAPPER";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 7; i++) { ps.setInt(i, accountId); }
            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder json = new StringBuilder();
                while (rs.next()) { json.append(rs.getString(1)); }
                AccountDataResponse result = new AccountDataResponse();
                result.setJson(json.toString());
                return result;
            }
        }
    }

    @Override
    public void eraseData(Connection connection, int accountId, String erasedEmail) throws SQLException {
        // BR-05: Xóa vĩnh viễn dữ liệu sức khỏe và thông tin nhận dạng hồ sơ, đồng thời giữ lịch sử giấy tờ.
        execute(connection, "DELETE hp FROM health_profile hp JOIN guest_profile gp "
                + "ON gp.guest_profile_id = hp.guest_profile_id WHERE gp.account_id = ?", accountId);
        execute(connection, "UPDATE cr SET is_consented = 0, ip_address = NULL FROM consent_record cr "
                + "JOIN guest_profile gp ON gp.guest_profile_id = cr.guest_profile_id WHERE gp.account_id = ?", accountId);
        execute(connection, "UPDATE guest_profile SET date_of_birth = NULL, gender = NULL, nationality = NULL, "
                + "id_number = NULL, id_type = NULL, id_data_encrypted = NULL, loyalty_points = 0 WHERE account_id = ?", accountId);
        execute(connection, "DELETE FROM account_token WHERE account_id = ?", accountId);
        execute(connection, "DELETE FROM account_sso_identity WHERE account_id = ?", accountId);
        execute(connection, "DELETE FROM account_role WHERE account_id = ?", accountId);
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE account SET full_name = N'Deleted account', email = ?, phone = NULL, password_hash = NULL, "
                + "is_active = 0, is_verified = 0, failed_login_count = 0, locked_until = NULL, "
                + "updated_at = SYSDATETIME() WHERE account_id = ? AND is_active = 1")) {
            ps.setString(1, erasedEmail);
            ps.setInt(2, accountId);
            if (ps.executeUpdate() != 1) { throw new SQLException("Account erasure did not affect one row"); }
        }
    }

    @Override
    public void audit(Connection connection, int accountId, String action) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO audit_log (account_id, action, entity_affected, details) VALUES (?, ?, 'account', ?)")) {
            ps.setInt(1, accountId);
            ps.setString(2, action);
            ps.setString(3, "DELETE".equals(action) ? "Self-service account erasure; historical documents retained"
                    : "Self-service account data export; credentials and health data excluded");
            ps.executeUpdate();
        }
    }

    private void execute(Connection connection, String sql, int accountId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.executeUpdate();
        }
    }
}
