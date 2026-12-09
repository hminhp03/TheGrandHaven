package com.grandhaven.dao.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dto.response.StaffAccountDto;
import com.grandhaven.model.Account;
import com.grandhaven.util.DbContext;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DAO Implementation cho bảng account.
 * Layer: DAO
 * Module: 1
 * UC: UC01, UC02
 * BR: BR-02 (lockout sau 5 lần sai)
 * @author TheGrandHaven Team
 */
public class AccountDaoImpl implements AccountDao {
    private static final Logger LOGGER = Logger.getLogger(AccountDaoImpl.class.getName());
    private static final AtomicBoolean MISSING_FAILED_LOGIN_COUNT_WARNING_LOGGED =
            new AtomicBoolean();

    @Override
    // Truy vấn bảng account theo email bằng tham số để tránh nối dữ liệu vào SQL.
    public Account findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM account WHERE email = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    // Tìm tài khoản theo email trước; sau đó hỗ trợ các định danh role/demo mà ứng dụng dùng.
    public Account findByEmailOrRoleName(String identifier) throws SQLException {
        if (identifier == null || identifier.isBlank()) {
            return null;
        }
        String trimmed = identifier.trim();

        Account byEmail = findByEmail(trimmed);
        if (byEmail != null) {
            return byEmail;
        }
        // Một số tài khoản demo bảo trì được tạo tự động nếu chưa tồn tại.
        if ("david@staff.com".equalsIgnoreCase(trimmed) || "maintenance@staff.com".equalsIgnoreCase(trimmed)) {
            return autoProvisionDemoMaintenance();
        }


        // Thử tìm theo tên role hoặc account_type, không phân biệt chữ hoa/thường.
        String sqlRole = "SELECT TOP 1 a.* FROM account a " +
                         "JOIN account_role ar ON a.account_id = ar.account_id " +
                         "JOIN role r ON ar.role_id = r.role_id " +
                         "WHERE LOWER(r.role_name) = LOWER(?) OR LOWER(a.account_type) = LOWER(?) " +
                         "ORDER BY a.account_id ASC";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlRole)) {
            ps.setString(1, trimmed);
            ps.setString(2, trimmed);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }


        // Tương thích với các nút đăng nhập demo cũ: tìm account theo định danh role.
        // // Chuyển chuỗi tìm kiếm thành chữ thường để so sánh không phân biệt hoa/thường.
        String lower = trimmed.toLowerCase();
        // Nếu nhập tên Admin
        if ("admin".equals(lower) || "administrator".equals(lower) || "system administrator".equals(lower)) {
           //  // Tìm tối đa một tài khoản có email hoặc họ tên chứa "admin".
            String sqlAdmin = "SELECT TOP 1 * FROM account WHERE LOWER(email) LIKE '%admin%' OR LOWER(full_name) LIKE '%admin%' ORDER BY account_id ASC";
           // // Mở kết nối, tạo câu truy vấn đã chuẩn bị và thực thi truy vấn.
            try (Connection conn = DbContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlAdmin);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // // Chuyển dòng dữ liệu hiện tại thành Account rồi trả về.
                    return mapRow(rs);
                }
            }
            // Nếu là guest
        } else if ("guest".equals(lower)) {
            String sqlGuest = "SELECT TOP 1 * FROM account WHERE LOWER(account_type) = 'guest' OR LOWER(email) LIKE '%guest%' ORDER BY account_id ASC";
            try (Connection conn = DbContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlGuest);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } else if (lower.contains("therapist") || lower.contains("spa")) {
            String sqlStaff = "SELECT TOP 1 * FROM account WHERE LOWER(full_name) LIKE '%therapist%' OR LOWER(email) LIKE '%therapist%' ORDER BY account_id ASC";
            try (Connection conn = DbContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlStaff);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } else if (lower.contains("reception")) {
            String sqlStaff = "SELECT TOP 1 * FROM account WHERE LOWER(full_name) LIKE '%reception%' OR LOWER(email) LIKE '%reception%' ORDER BY account_id ASC";
            try (Connection conn = DbContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlStaff);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } else if ("chef".equals(lower)) {
            String sqlStaff = "SELECT TOP 1 * FROM account WHERE LOWER(full_name) LIKE '%chef%' OR LOWER(email) LIKE '%chef%' ORDER BY account_id ASC";
            try (Connection conn = DbContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlStaff);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } else if (lower.contains("housekeep")) {
            String sqlStaff = "SELECT TOP 1 * FROM account WHERE LOWER(full_name) LIKE '%housekeep%' OR LOWER(email) LIKE '%housekeep%' ORDER BY account_id ASC";
            try (Connection conn = DbContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlStaff);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } else if (lower.contains("maint")) {
            String sqlStaff = "SELECT TOP 1 * FROM account WHERE LOWER(full_name) LIKE '%maint%' OR LOWER(email) LIKE '%maint%' ORDER BY account_id ASC";
            try (Connection conn = DbContext.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlStaff);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return autoProvisionDemoMaintenance();
        }

        return null;
    }

    @Override
    // Truy vấn tài khoản theo khóa chính account_id.
    public Account findById(int accountId) throws SQLException {
        String sql = "SELECT * FROM account WHERE account_id = ?";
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
    // Băm token đầu vào, rồi chỉ tìm token chưa dùng và còn hạn.
    public Account findByVerificationToken(String token) throws SQLException {
        String sql = "SELECT a.* FROM account a JOIN account_token t ON a.account_id = t.account_id WHERE t.token_hash = ? AND t.is_used = 0 AND t.expires_at > ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashToken(token));
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }



    @Override
    // Chuyển việc chèn tài khoản sang hàm dùng chung với chế độ đăng ký thông thường.
    public int insert(Account account) throws SQLException {
        return insert(account, false);
    }

    /** Thêm tài khoản đăng ký, trả về 0 nếu số điện thoại thuộc tài khoản khác. */
    @Override
    // Lưu tài khoản đăng ký và kiểm tra trùng số điện thoại ở lúc ghi.
    public int insertRegistration(Account account) throws SQLException {
        return insert(account, true);
    }

    // Thêm account; nếu là đăng ký thì chỉ INSERT khi số điện thoại chưa thuộc tài khoản khác.
    private int insert(Account account, boolean registration) throws SQLException {
        try (Connection conn = DbContext.getConnection()) {
            // Schema có thể khác nhau; chỉ thêm failed_login_count vào SQL nếu cột tồn tại.
            boolean hasFailedLoginCount = hasColumn(conn, "failed_login_count");
            // Số dấu ? phải khớp với các cột tùy chọn trong câu INSERT.
            String values = "?, ?, ?, ?, ?, ?, ?, ?"
                    + (hasFailedLoginCount ? ", ?" : "") + ", ?";
            // Đăng ký dùng INSERT ... SELECT để chỉ thêm nếu số điện thoại chưa thuộc account khác.
            // CHECK TRÙNG SĐT: NOT EXISTS so sánh phone đã trim với các account khác trước khi INSERT.
            // UPDLOCK/HOLDLOCK khóa lúc kiểm tra để hai request đồng thời không cùng nhận số đó.
            String sql = "INSERT INTO account (full_name, phone, email, password_hash, account_type, "
                    + "is_verified, is_active, created_at"
                    + (hasFailedLoginCount ? ", failed_login_count" : "")
                    + ", locked_until) "
                    + (registration
                            ? "SELECT " + values + " WHERE NULLIF(?, '') IS NULL OR NOT EXISTS ("
                                    + "SELECT 1 FROM account WITH (UPDLOCK, HOLDLOCK) "
                                    + "WHERE LTRIM(RTRIM(phone)) = ?)"
                            : "VALUES (" + values + ")");
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                // Gán tham số theo thứ tự các dấu ? xuất hiện trong SQL.
                ps.setString(1, account.getFullName());
                ps.setString(2, account.getPhone());
                ps.setString(3, account.getEmail());
                ps.setString(4, account.getPasswordHash());
                ps.setString(5, "Guest"); // account_type mặc định là Guest
                ps.setBoolean(6, account.isVerified());
                ps.setBoolean(7, account.isActive());
                ps.setTimestamp(8, Timestamp.valueOf(account.getCreatedAt() != null
                        ? account.getCreatedAt() : LocalDateTime.now()));
                // Vị trí tham số phụ thuộc vào việc schema có failed_login_count hay không.
                int parameterIndex = 9;
                if (hasFailedLoginCount) {
                    ps.setInt(parameterIndex++, account.getFailedLoginCount());
                } else {
                    warnMissingFailedLoginCount();
                }
                ps.setTimestamp(parameterIndex++, account.getLockedUntil() != null
                        ? Timestamp.valueOf(account.getLockedUntil()) : null);
                if (registration) {
                    // Hai giá trị cuối dùng cho điều kiện kiểm tra số điện thoại trống hoặc bị trùng.
                    ps.setString(parameterIndex++, account.getPhone());
                    ps.setString(parameterIndex, account.getPhone());
                }

                // Không có dòng nào được thêm thường có nghĩa số điện thoại đã được dùng.
                if (ps.executeUpdate() == 0) {
                    return 0;
                }
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        if (registration) {
            throw new SQLException("Registration insert did not return an account ID.");
        }
        return 0;
    }

    /** Cập nhật đăng ký chưa xác minh và kiểm tra chủ sở hữu số điện thoại trong cùng câu lệnh. */
    @Override
    // Chỉ cập nhật đăng ký chưa xác minh; trả false nếu không cập nhật được.
    public boolean updateRegistration(Account account) throws SQLException {
        // Cập nhật chỉ thành công nếu account_id đúng, email chưa xác minh và số điện thoại chưa bị dùng.
        // CHECK TRÙNG SĐT: NOT EXISTS tìm số đã trim trên account khác, loại trừ account_id đang cập nhật.
        // Cùng điều kiện này cũng chỉ cho cập nhật đúng tài khoản đang chưa xác minh.
        String sql = "UPDATE account SET full_name = ?, phone = ?, password_hash = ? "
                + "WHERE account_id = ? AND is_verified = 0 "
                + "AND (NULLIF(?, '') IS NULL OR NOT EXISTS ("
                + "SELECT 1 FROM account WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE LTRIM(RTRIM(phone)) = ? AND account_id <> ?))";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getFullName());
            ps.setString(2, account.getPhone());
            ps.setString(3, account.getPasswordHash());
            ps.setInt(4, account.getAccountId());
            ps.setString(5, account.getPhone());
            ps.setString(6, account.getPhone());
            ps.setInt(7, account.getAccountId());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    // Tìm role theo tên rồi ghi liên kết vào account_role.
    public void assignRole(int accountId, String roleName) throws SQLException {
        if (roleName == null || roleName.isBlank()) {
            return;
        }
        // Nếu tên role không tìm thấy, dùng role Guest mặc định.
        int roleId = 2; // Mặc định Guest
        String findRoleSql = "SELECT role_id FROM role WHERE LOWER(role_name) = LOWER(?)";
        try (Connection conn = DbContext.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(findRoleSql)) {
                ps.setString(1, roleName.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        roleId = rs.getInt("role_id");
                    }
                }
            }
            if (roleId == 2 && ("maintenance staff".equalsIgnoreCase(roleName) || "maintenance".equalsIgnoreCase(roleName))) {
                // Tạo role Maintenance Staff nếu chưa có role tương ứng trong database.
                String insertRoleSql = "INSERT INTO role (role_name, description, permissions) VALUES (N'Maintenance Staff', N'Facility & Equipment Maintenance', N'MAINTENANCE_OPERATIONS')";
                try (PreparedStatement psRole = conn.prepareStatement(insertRoleSql, Statement.RETURN_GENERATED_KEYS)) {
                    psRole.executeUpdate();
                    try (ResultSet rsRole = psRole.getGeneratedKeys()) {
                        if (rsRole.next()) {
                            roleId = rsRole.getInt(1);
                        }
                    }
                } catch (Exception ex) {
                    // Đây là bước hỗ trợ tùy chọn; ghi log nếu không tạo được role.
                    LOGGER.log(Level.WARNING, "UC01: optional account lookup failed", ex);
                }
            }
            // Xóa liên kết role hiện tại trước để không giữ đồng thời role cũ và mới.
            String deleteSql = "DELETE FROM account_role WHERE account_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                ps.setInt(1, accountId);
                ps.executeUpdate();
            }
            String insertSql = "INSERT INTO account_role (account_id, role_id) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, accountId);
                ps.setInt(2, roleId);
                ps.executeUpdate();
            }
        }
    }

    @Override
    // Kiểm tra tồn tại bằng email với PreparedStatement.
    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM account WHERE email = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    @Override
    // Đếm số lần đăng nhập thất bại trong khoảng thời gian được yêu cầu.
    public int countFailedAttempts(int accountId, LocalDateTime since) throws SQLException {
        try (Connection conn = DbContext.getConnection()) {
            // Nếu schema chưa có cột bộ đếm thì trả 0 và ghi cảnh báo một lần.
            if (!hasColumn(conn, "failed_login_count")) {
                warnMissingFailedLoginCount();
                return 0;
            }
            // Truy vấn hiện đọc bộ đếm hiện tại; tham số since chưa được dùng trong SQL.
            String sql = "SELECT failed_login_count FROM account WHERE account_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, accountId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        return 0;
    }

    @Override
    // Tăng bộ đếm đăng nhập sai và khóa tài khoản khi đạt ngưỡng trong thao tác DB.
    public LocalDateTime registerFailedLogin(int accountId, int maximumAttempts, int lockMinutes) throws SQLException {
        try (Connection conn = DbContext.getConnection()) {
            // Bộ đếm và thời điểm khóa được cập nhật trong một câu lệnh để xử lý đăng nhập đồng thời.
            // OUTPUT trả về locked_until sau cập nhật để Service biết tài khoản đã bị khóa chưa.
            String sql = "UPDATE account SET failed_login_count = CASE "
                    + "WHEN locked_until > SYSDATETIME() THEN failed_login_count "
                    + "WHEN locked_until IS NOT NULL THEN 1 ELSE failed_login_count + 1 END, "
                    + "locked_until = CASE WHEN locked_until > SYSDATETIME() THEN locked_until "
                    + "WHEN locked_until IS NULL AND failed_login_count + 1 >= ? "
                    + "THEN DATEADD(MINUTE, ?, SYSDATETIME()) ELSE NULL END "
                    + "OUTPUT inserted.locked_until WHERE account_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, maximumAttempts);
                ps.setInt(2, lockMinutes);
                ps.setInt(3, accountId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Account no longer exists");
                    return rs.getObject(1, LocalDateTime.class);
                }
            }
        }
    }

    @Override
    // Đặt lại bộ đếm lỗi nếu hiện không có khóa đăng nhập còn hiệu lực.
    public boolean resetLoginFailures(int accountId) throws SQLException {
        // WHERE ngăn yêu cầu đăng nhập đồng thời xóa một khóa vẫn còn hiệu lực.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE account SET failed_login_count = 0, "
                     + "locked_until = NULL WHERE account_id = ? "
                     + "AND (locked_until IS NULL OR locked_until <= SYSDATETIME())")) {
            ps.setInt(1, accountId);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    // Cập nhật các thông tin tài khoản được truyền vào model.
    public void update(Account account) throws SQLException {
        try (Connection conn = DbContext.getConnection()) {
            // Chỉ đưa failed_login_count vào UPDATE nếu cột tồn tại trong schema hiện tại.
            boolean hasFailedLoginCount = hasColumn(conn, "failed_login_count");
            String sql = "UPDATE account SET full_name=?, phone=?, email=?, password_hash=?, "
                    + "is_verified=?, is_active=?, "
                    + (hasFailedLoginCount ? "failed_login_count=?, " : "")
                    + "locked_until=? WHERE account_id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, account.getFullName());
                ps.setString(2, account.getPhone());
                ps.setString(3, account.getEmail());
                ps.setString(4, account.getPasswordHash());
                ps.setBoolean(5, account.isVerified());
                ps.setBoolean(6, account.isActive());
                // Vị trí tham số thay đổi nếu câu SQL có hoặc không có cột tùy chọn.
                int parameterIndex = 7;
                if (hasFailedLoginCount) {
                    ps.setInt(parameterIndex++, account.getFailedLoginCount());
                } else {
                    warnMissingFailedLoginCount();
                }
                ps.setTimestamp(parameterIndex++, account.getLockedUntil() != null
                        ? Timestamp.valueOf(account.getLockedUntil()) : null);
                ps.setInt(parameterIndex, account.getAccountId());
                ps.executeUpdate();
            }
        }
    }

    @Override
    // Lấy tên role đang gắn với tài khoản.
    public String getRoleName(int accountId) throws SQLException {
        // Ưu tiên lấy role đã liên kết trong account_role.
        String sql = "SELECT r.role_name FROM role r JOIN account_role ar ON r.role_id = ar.role_id WHERE ar.account_id = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role_name");
                }
            }
        }

        // Nếu chưa có role link, suy ra role tương thích từ tên/email của account cũ.
        Account acc = findById(accountId);
        if (acc != null) {
            String email = acc.getEmail() != null ? acc.getEmail().toLowerCase() : "";
            String name = acc.getFullName() != null ? acc.getFullName().toLowerCase() : "";
            if (email.contains("admin") || name.contains("admin")) {
                assignRoleQuietly(accountId, "Admin");
                return "Admin";
            }
            if (name.contains("therapist") || email.contains("therapist")) {
                assignRoleQuietly(accountId, "Spa Therapist");
                return "Spa Therapist";
            }
            if (name.contains("reception") || email.contains("reception")) {
                assignRoleQuietly(accountId, "Receptionist");
                return "Receptionist";
            }
            if (name.contains("chef") || email.contains("chef")) {
                assignRoleQuietly(accountId, "Chef");
                return "Chef";
            }
            if (name.contains("housekeep") || email.contains("housekeep")) {
                assignRoleQuietly(accountId, "Housekeeper");
                return "Housekeeper";
            }
            if (name.contains("maint") || email.contains("maint")) {
                assignRoleQuietly(accountId, "Maintenance Staff");
                return "Maintenance Staff";
            }
            if ("Staff".equalsIgnoreCase(acc.getAccountType())) {
                return "Staff";
            }
        }
        return "Guest";
    }

    // Tạo hoặc tìm tài khoản demo Maintenance và bảo đảm tài khoản được gắn role tương ứng.
    private Account autoProvisionDemoMaintenance() {
        // Thông tin tài khoản demo cố định dùng khi đăng nhập bằng định danh Maintenance.
        String email = "david@staff.com";
        String fullName = "David Maintenance";
        String hash = "$2a$10$xppMqm8mr3IROcv1D46ja.Z0Sht5jUNpVkWWtISB0dkrVTqajgl6m";
        try (Connection conn = DbContext.getConnection()) {
            // Tìm role bảo trì; nếu chưa có thì tạo role và lấy ID vừa sinh.
            int roleId = 0;
            String checkRoleSql = "SELECT role_id FROM role WHERE LOWER(role_name) = 'maintenance staff' OR LOWER(role_name) = 'maintenance'";
            try (PreparedStatement ps = conn.prepareStatement(checkRoleSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    roleId = rs.getInt(1);
                }
            }
            if (roleId == 0) {
                String insertRoleSql = "INSERT INTO role (role_name, description, permissions) VALUES (N'Maintenance Staff', N'Facility & Equipment Maintenance', N'MAINTENANCE_OPERATIONS')";
                try (PreparedStatement ps = conn.prepareStatement(insertRoleSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            roleId = rs.getInt(1);
                        }
                    }
                } catch (Exception ex) {
                    LOGGER.log(Level.WARNING, "UC01: optional account lookup failed", ex);
                }
            }

            // Nếu account demo đã có, đảm bảo role được gán rồi trả về account hiện tại.
            Account existing = findByEmail(email);
            if (existing != null) {
                if (roleId > 0) {
                    assignRoleQuietly(existing.getAccountId(), "Maintenance Staff");
                }
                return existing;
            }

            // Nếu chưa có account demo, thêm account rồi lấy account_id do database sinh.
            String insertAccSql = "INSERT INTO account (full_name, email, password_hash, phone, account_type, is_verified, is_active, created_at) " +
                                  "VALUES (?, ?, ?, ?, 'Staff', 1, 1, SYSDATETIME())";
            int newAccountId = 0;
            try (PreparedStatement ps = conn.prepareStatement(insertAccSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, fullName);
                ps.setString(2, email);
                ps.setString(3, hash);
                ps.setString(4, "0931112231");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        newAccountId = rs.getInt(1);
                    }
                }
            }
            // Tạo liên kết account_role chỉ khi cả account và role đều đã có ID hợp lệ.
            if (newAccountId > 0 && roleId > 0) {
                String linkRoleSql = "INSERT INTO account_role (account_id, role_id) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(linkRoleSql)) {
                    ps.setInt(1, newAccountId);
                    ps.setInt(2, roleId);
                    ps.executeUpdate();
                }
                return findById(newAccountId);
            }
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.WARNING, "Could not auto-provision demo maintenance account", e);
        }
        return null;
    }

    // Thử gán role nhưng chỉ ghi cảnh báo nếu thất bại, không làm gián đoạn luồng gọi.
    private void assignRoleQuietly(int accountId, String roleName) {
        try {
            // Thử gán role nhưng chỉ ghi cảnh báo nếu lỗi, không ném lỗi cho luồng gọi.
            assignRole(accountId, roleName);
        } catch (SQLException e) {
            LOGGER.log(java.util.logging.Level.WARNING, "Could not assign role " + roleName + " to account " + accountId, e);
        }
    }

    @Override
    // Lưu token đã băm, thời hạn và mục đích sử dụng của token.
    public void updateVerificationToken(int accountId, String token, LocalDateTime expiresAt) throws SQLException {
        // Gọi overload bên dưới với mục đích mặc định là xác minh email.
        updateVerificationToken(accountId, token, expiresAt, "EMAIL_VERIFICATION");
    }

    @Override
    // Lưu hash token, mục đích và hạn dùng vào account_token.
    public void updateVerificationToken(int accountId, String token, LocalDateTime expiresAt, String purpose) throws SQLException {
        // Chỉ lưu SHA-256 của token trong database; token nguyên bản được gửi trong email.
        String valPurpose = (purpose != null && !purpose.isBlank()) ? purpose : "EMAIL_VERIFICATION";
        String sql = "INSERT INTO account_token (account_id, token_hash, purpose, expires_at, created_at, is_used) VALUES (?, ?, ?, ?, ?, 0)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, hashToken(token));
            ps.setString(3, valPurpose);
            ps.setTimestamp(4, expiresAt != null ? Timestamp.valueOf(expiresAt) : null);
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        }
    }

    @Override
    // Đánh dấu tài khoản đã xác minh email.
    public void markAsVerified(int accountId) throws SQLException {
        String sql = "UPDATE account SET is_verified = 1 WHERE account_id = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.executeUpdate();
        }
    }

    @Override
    // Cập nhật thông tin mật khẩu đã được xử lý ở tầng Service.
    public void updatePasswordHash(int accountId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE account SET password_hash = ? WHERE account_id = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    @Override
    // Đánh dấu token cụ thể đã dùng để không thể xác minh lại bằng token đó.
    public void markTokenAsUsed(int accountId, String token) throws SQLException {
        String sql = "UPDATE account_token SET is_used = 1 WHERE account_id = ? AND token_hash = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, hashToken(token));
            ps.executeUpdate();
        }
    }

    // Chuyển một dòng ResultSet thành đối tượng Account.
    private Account mapRow(ResultSet rs) throws SQLException {
        Account account = new Account();
        // Ánh xạ tên cột snake_case trong DB sang thuộc tính camelCase của model Account.
        account.setAccountId(rs.getInt("account_id"));
        account.setFullName(rs.getString("full_name"));
        account.setEmail(rs.getString("email"));
        account.setPasswordHash(rs.getString("password_hash"));
        account.setVerified(rs.getBoolean("is_verified"));
        account.setActive(rs.getBoolean("is_active"));
        account.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        // Hỗ trợ schema cũ chưa có failed_login_count bằng cách kiểm tra cột trước khi đọc.
        if (hasColumn(rs, "failed_login_count")) {
            account.setFailedLoginCount(rs.getInt("failed_login_count"));
        } else {
            warnMissingFailedLoginCount();
        }
        account.setLockedUntil(rs.getTimestamp("locked_until") != null ? rs.getTimestamp("locked_until").toLocalDateTime() : null);


        // Một số truy vấn có thể không trả các cột tùy chọn này, nên đọc chúng trong try/catch.
        try { account.setPhone(rs.getString("phone")); } catch (SQLException e) { LOGGER.fine("account.phone not available: " + e.getMessage()); }
        try { account.setAccountType(rs.getString("account_type")); } catch (SQLException e) { LOGGER.fine("account.account_type not available: " + e.getMessage()); }
        return account;
    }

    // Kiểm tra cột có tồn tại trong bảng account của database đang kết nối hay không.
    private boolean hasColumn(Connection connection, String columnName) throws SQLException {
        // Đọc metadata của database để kiểm tra schema hiện tại có cột này không.
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), null, "account", null)) {
            while (columns.next()) {
                if ("account".equalsIgnoreCase(columns.getString("TABLE_NAME"))
                        && columnName.equalsIgnoreCase(columns.getString("COLUMN_NAME"))) {
                    return true;
                }
            }
        }
        return false;
    }

    // Kiểm tra ResultSet có trả về cột cần đọc để tương thích truy vấn/schema khác nhau.
    private boolean hasColumn(ResultSet resultSet, String columnName) throws SQLException {
        // Kiểm tra danh sách cột trong kết quả truy vấn trước khi lấy giá trị.
        ResultSetMetaData metadata = resultSet.getMetaData();
        for (int index = 1; index <= metadata.getColumnCount(); index++) {
            if (columnName.equalsIgnoreCase(metadata.getColumnLabel(index))
                    || columnName.equalsIgnoreCase(metadata.getColumnName(index))) {
                return true;
            }
        }
        return false;
    }

    // Ghi cảnh báo một lần nếu schema thiếu cột dùng để đếm lần đăng nhập sai.
    private void warnMissingFailedLoginCount() {
        // AtomicBoolean bảo đảm cảnh báo này chỉ được ghi một lần trong vòng đời ứng dụng.
        if (MISSING_FAILED_LOGIN_COUNT_WARNING_LOGGED.compareAndSet(false, true)) {
            LOGGER.log(Level.WARNING, "The account.failed_login_count column is missing. "
                    + "Authentication can continue, but the persistent five-attempt lockout "
                    + "protection (BR-02) cannot be enforced until the database schema is updated.");
        }
    }

    // Băm token bằng SHA-256 trước khi lưu hoặc tra cứu trong account_token.
    private String hashToken(String token) {
        try {
            // Băm token bằng SHA-256 và đổi byte kết quả thành chuỗi hexadecimal.
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * hash.length);
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 implementation not found", e);
        }
    }

    @Override
    // Lọc danh sách nhân viên theo role, trạng thái và từ khóa tìm kiếm.
    public List<StaffAccountDto> searchStaff(String role, Boolean isActive, String query) throws SQLException {
        // Dựng truy vấn theo các bộ lọc được truyền vào; dữ liệu lọc vẫn gán qua dấu ?.
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT a.account_id, a.full_name, a.email, a.phone, a.is_active, a.created_at, r.role_name ")
           .append("FROM account a ")
           .append("JOIN account_role ar ON a.account_id = ar.account_id ")
           .append("JOIN role r ON ar.role_id = r.role_id ")
           .append("WHERE a.account_type = 'Staff' ");

        // Lưu giá trị tham số theo đúng thứ tự các điều kiện được thêm vào SQL.
        List<Object> params = new ArrayList<>();

        if (role != null && !role.trim().isEmpty() && !"ALL".equalsIgnoreCase(role)) {
            // F&B Staff và F&B được gom để tìm cả role F&B lẫn Chef.
            if ("F&B Staff".equalsIgnoreCase(role.trim()) || "F&B".equalsIgnoreCase(role.trim())) {
                sql.append("AND (r.role_name LIKE '%F&B%' OR r.role_name LIKE '%Chef%') ");
            } else {
                sql.append("AND (r.role_name = ? OR r.role_name LIKE ?) ");
                params.add(role);
                params.add("%" + role + "%");
            }
        }
        if (isActive != null) {
            // Chỉ thêm điều kiện trạng thái nếu caller có chọn Active/Inactive.
            sql.append("AND a.is_active = ? ");
            params.add(isActive);
        }
        if (query != null && !query.trim().isEmpty()) {
            // Tìm chuỗi nhập vào trong tên, email, điện thoại hoặc tên role.
            sql.append("AND (a.full_name LIKE ? OR a.email LIKE ? OR a.phone LIKE ? OR r.role_name LIKE ?) ");
            String q = "%" + query.trim() + "%";
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
        }
        sql.append("ORDER BY a.account_id DESC");

        List<StaffAccountDto> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            // Gán lần lượt từng giá trị vào dấu ? tương ứng.
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StaffAccountDto dto = new StaffAccountDto();
                    dto.setAccountId(rs.getInt("account_id"));
                    dto.setFullName(rs.getString("full_name"));
                    dto.setEmail(rs.getString("email"));
                    dto.setPhone(rs.getString("phone"));
                    dto.setActive(rs.getBoolean("is_active"));
                    Timestamp cat = rs.getTimestamp("created_at");
                    if (cat != null) dto.setCreatedAt(cat.toLocalDateTime());
                    dto.setRoleName(rs.getString("role_name"));
                    list.add(dto);
                }
            }
        }
        return list;
    }

    @Override
    // Tạo tài khoản nhân viên và liên kết role trong cùng transaction.
    public int createStaffAccount(String fullName, String email, String phone, String roleName) throws SQLException {
        String insertAccountSql = "INSERT INTO account (full_name, email, phone, account_type, is_verified, is_active, created_at) " +
                                  "VALUES (?, ?, ?, 'Staff', 1, 1, SYSDATETIME())";
        try (Connection conn = DbContext.getConnection()) {
            // Transaction gom việc tạo account và liên kết role để tránh lưu dang dở.
            conn.setAutoCommit(false);
            int newAccountId = 0;
            try (PreparedStatement ps = conn.prepareStatement(insertAccountSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, fullName);
                ps.setString(2, email.trim().toLowerCase());
                ps.setString(3, phone);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newAccountId = keys.getInt(1);
                    }
                }
            }

            if (newAccountId > 0) {

                // Lấy ID role theo tên để tạo liên kết account_role.
                int roleId = 0;
                String roleSql = "SELECT role_id FROM role WHERE role_name = ? OR role_name LIKE ?";
                try (PreparedStatement psRole = conn.prepareStatement(roleSql)) {
                    psRole.setString(1, roleName);
                    psRole.setString(2, "%" + roleName + "%");
                    try (ResultSet rsRole = psRole.executeQuery()) {
                        if (rsRole.next()) {
                            roleId = rsRole.getInt("role_id");
                        }
                    }
                }

                if (roleId > 0) {
                    // Liên kết tài khoản nhân viên mới với role vừa tìm được.
                    String arSql = "INSERT INTO account_role (account_id, role_id) VALUES (?, ?)";
                    try (PreparedStatement psAr = conn.prepareStatement(arSql)) {
                        psAr.setInt(1, newAccountId);
                        psAr.setInt(2, roleId);
                        psAr.executeUpdate();
                    }
                }
            }

            // Xác nhận toàn bộ thao tác tạo account và gán role.
            conn.commit();
            return newAccountId;
        }
    }

    @Override
    // Cập nhật tài khoản nhân viên và thay role nếu được truyền role mới.
    public void updateStaffAccount(int accountId, String fullName, String email, String phone, String roleName) throws SQLException {
        String updateAccountSql = "UPDATE account SET full_name = ?, email = ?, phone = ?, updated_at = SYSDATETIME() " +
                                  "WHERE account_id = ? AND account_type = 'Staff'";
        try (Connection conn = DbContext.getConnection()) {
            // Cập nhật thông tin tài khoản và thay role trong cùng một transaction.
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(updateAccountSql)) {
                ps.setString(1, fullName);
                ps.setString(2, email.trim().toLowerCase());
                ps.setString(3, phone);
                ps.setInt(4, accountId);
                ps.executeUpdate();
            }

            if (roleName != null && !roleName.trim().isEmpty()) {
                // Tìm ID của role mới trước khi thay liên kết hiện có.
                int roleId = 0;
                String roleSql = "SELECT role_id FROM role WHERE role_name = ? OR role_name LIKE ?";
                try (PreparedStatement psRole = conn.prepareStatement(roleSql)) {
                    psRole.setString(1, roleName);
                    psRole.setString(2, "%" + roleName + "%");
                    try (ResultSet rsRole = psRole.executeQuery()) {
                        if (rsRole.next()) {
                            roleId = rsRole.getInt("role_id");
                        }
                    }
                }

                if (roleId > 0) {
                    // Xóa role cũ rồi gắn role mới cho account trong transaction hiện tại.
                    String delAr = "DELETE FROM account_role WHERE account_id = ?";
                    try (PreparedStatement psDel = conn.prepareStatement(delAr)) {
                        psDel.setInt(1, accountId);
                        psDel.executeUpdate();
                    }
                    String insAr = "INSERT INTO account_role (account_id, role_id) VALUES (?, ?)";
                    try (PreparedStatement psIns = conn.prepareStatement(insAr)) {
                        psIns.setInt(1, accountId);
                        psIns.setInt(2, roleId);
                        psIns.executeUpdate();
                    }
                }
            }

            // Xác nhận cập nhật thông tin và role.
            conn.commit();
        }
    }

    @Override
    // Bật hoặc tắt trạng thái hoạt động của tài khoản nhân viên.
    public void toggleStaffStatus(int accountId, boolean isActive) throws SQLException {
        String sql = "UPDATE account SET is_active = ?, updated_at = SYSDATETIME() WHERE account_id = ? AND account_type = 'Staff'";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isActive);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    @Override
    // Đếm quản trị viên đang hoạt động, không tính tài khoản được truyền vào.
    public int countActiveManagersExcept(int accountId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM account a " +
                     "JOIN account_role ar ON a.account_id = ar.account_id " +
                     "JOIN role r ON ar.role_id = r.role_id " +
                     "WHERE a.account_type = 'Staff' AND a.is_active = 1 " +
                     "AND (r.role_name = 'Admin' OR r.role_name = 'Manager') " +
                     "AND a.account_id <> ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    // Kiểm tra email có thuộc tài khoản nào khác ngoài excludeAccountId hay không.
    public boolean existsByEmailAndExcludeId(String email, int excludeAccountId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM account WHERE email = ? AND account_id <> ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ps.setInt(2, excludeAccountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}
