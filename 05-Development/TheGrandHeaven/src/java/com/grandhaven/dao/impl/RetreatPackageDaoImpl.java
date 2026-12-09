package com.grandhaven.dao.impl;

import com.grandhaven.dao.RetreatPackageDao;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Triển khai truy vấn các gói nghỉ dưỡng và thông tin hiển thị trong UC06/UC07.
 * 
 * Layer: DAO
 * Module: 1, 2 — Quản lý gói nghỉ dưỡng và đặt chỗ lưu trú
 * UC: UC04, UC06, UC07
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class RetreatPackageDaoImpl implements RetreatPackageDao {
    @Override
    public boolean isActiveForSale(Connection conn, int id) throws SQLException {
        // Recheck trong transaction tạo booking để gói không thể bị bán tiếp sau khi quản trị viên tắt is_active.
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT is_active FROM retreat_package WITH (HOLDLOCK) WHERE package_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("is_active");
            }
        }
    }


    private static final String COLUMNS = """
            package_id, package_code, package_name, description, goal_category, duration_days,
            total_price, included_spa_sessions, included_meal_plan, is_active,
            is_base_package, includes_internet, is_refundable, cancellation_policy,
            package_group, package_type, wellness_category, intensity, best_for, is_per_stay,
            guests_covered, scheduled_services, dietary_profile, health_profile, published_date,
            stay_notes, includes, your_villa_text, your_villa_highlights, daily_meals, terms, important_information,
            valid_from, valid_to, image_path, spa_privilege, rate_note, privileges_note
            """;

    /** Sắp xếp gói cơ bản trước, tiếp theo gói lưu trú villa rồi tới gói retreat theo thứ tự danh sách. */
    private static final String ORDER = " ORDER BY is_base_package DESC, package_id";

    @Override
    // Đọc danh sách gói nghỉ dưỡng để Admin quản lý và các luồng booking tham chiếu.
    public List<RetreatPackage> findAll() throws SQLException {
        List<RetreatPackage> packages = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM retreat_package" + ORDER;
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                packages.add(mapResultSetToEntity(rs));
            }
        }
        attachGoals(packages);
        return packages;
    }

    @Override
    public List<RetreatPackage> getActivePackages() throws SQLException {
        return searchActivePackages(null, null, null);
    }

    @Override
    public List<RetreatPackage> searchActivePackages(String goalCategory, String keyword, Integer villaCategoryId)
            throws SQLException {
        // retreat_package là bảng gốc; package_goal lọc mục tiêu nhiều-nhiều, package_villa_rate xác định villa được bán.
        List<RetreatPackage> packages = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + """

            FROM retreat_package rp
            WHERE is_active = 1
              AND (? IS NULL OR EXISTS (SELECT 1 FROM package_goal g
                                        WHERE g.package_id = rp.package_id AND g.goal_name = ?))
              AND (? IS NULL OR package_name LIKE ? ESCAPE '\\')
              AND (? IS NULL OR EXISTS (SELECT 1 FROM package_villa_rate r
                                        WHERE r.package_id = rp.package_id AND r.villa_category_id = ?))
            """ + ORDER;
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, goalCategory);
            ps.setString(2, goalCategory);
            ps.setString(3, keyword);
            ps.setString(4, keyword == null ? null : "%" + keyword + "%");
            if (villaCategoryId == null) {
                ps.setNull(5, java.sql.Types.INTEGER);
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setInt(5, villaCategoryId);
                ps.setInt(6, villaCategoryId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    packages.add(mapResultSetToEntity(rs));
                }
            }
        }
        attachGoals(packages);
        return packages;
    }

    /** Trả về các mục tiêu khác nhau của gói đang hoạt động để làm bộ lọc UC06. */
    @Override
    public List<String> getActiveGoalCategories() throws SQLException {
        List<String> goals = new ArrayList<>();
        String sql = """
            SELECT DISTINCT g.goal_name
            FROM package_goal g
            JOIN retreat_package rp ON rp.package_id = g.package_id
            WHERE rp.is_active = 1
            ORDER BY g.goal_name
            """;
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                goals.add(rs.getString("goal_name"));
            }
        }
        return goals;
    }

    @Override
    public RetreatPackage findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM retreat_package WHERE package_id = ? AND is_active = 1";
        RetreatPackage found = null;
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    found = mapResultSetToEntity(rs);
                }
            }
        }
        if (found != null) {
            attachGoals(List.of(found));
        }
        return found;
    }

    /** Nạp danh sách mục tiêu từ package_goal cho nhiều gói bằng một truy vấn. */
    private void attachGoals(List<RetreatPackage> packages) throws SQLException {
        if (packages.isEmpty()) {
            return;
        }
        Map<Integer, List<String>> byPackage = new HashMap<>();
        String sql = "SELECT package_id, goal_name FROM package_goal ORDER BY package_id, goal_name";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                byPackage.computeIfAbsent(rs.getInt("package_id"), k -> new ArrayList<>())
                        .add(rs.getString("goal_name"));
            }
        }
        for (RetreatPackage pkg : packages) {
            pkg.setGoals(byPackage.getOrDefault(pkg.getPackageId(), List.of()));
        }
    }

    @Override
    // Thêm gói vào retreat_package cùng các dữ liệu liên quan theo transaction.
    public int insert(RetreatPackage pkg) throws SQLException {
        // package_code theo chuỗi CR-nn; giá theo từng loại villa được cấu hình riêng ở package_villa_rate.
        String sql = "INSERT INTO retreat_package (package_code, package_name, description, image_path, goal_category, duration_days, " +
                     "total_price, included_spa_sessions, included_meal_plan, is_active) " +
                     "VALUES ((SELECT 'CR-' + RIGHT('0' + CAST(ISNULL(MAX(package_id), 0) + 1 AS VARCHAR(10)), 2) " +
                     "FROM retreat_package), ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pkg.getPackageName());
            ps.setString(2, pkg.getDescription());
            ps.setString(3, pkg.getImagePath());
            ps.setString(4, pkg.getGoalCategory());
            ps.setInt(5, pkg.getDurationDays());
            ps.setBigDecimal(6, pkg.getTotalPrice());
            ps.setInt(7, pkg.getIncludedSpaSessions());
            ps.setString(8, pkg.getIncludedMealPlan());
            ps.setBoolean(9, pkg.isActive());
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
    // Cập nhật thông tin gói; Service kiểm tra booking phụ thuộc trước thao tác này.
    public void update(RetreatPackage pkg) throws SQLException {
        String sql = "UPDATE retreat_package SET package_name = ?, description = ?, image_path = ?, goal_category = ?, " +
                     "duration_days = ?, total_price = ?, included_spa_sessions = ?, " +
                     "included_meal_plan = ?, is_active = ? WHERE package_id = ?";
        if (!pkg.isActive()) sql += " AND NOT EXISTS (SELECT 1 FROM booking b WHERE b.package_id=retreat_package.package_id AND b.booking_status IN ('Pending','Confirmed','Checked-In'))";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pkg.getPackageName());
            ps.setString(2, pkg.getDescription());
            ps.setString(3, pkg.getImagePath());
            ps.setString(4, pkg.getGoalCategory());
            ps.setInt(5, pkg.getDurationDays());
            ps.setBigDecimal(6, pkg.getTotalPrice());
            ps.setInt(7, pkg.getIncludedSpaSessions());
            ps.setString(8, pkg.getIncludedMealPlan());
            ps.setBoolean(9, pkg.isActive());
            ps.setInt(10, pkg.getPackageId());
            if (ps.executeUpdate() == 0) throw new SQLException("This item has unfinished bookings or services and cannot be deactivated.");
        }
    }

    @Override
    public void toggleActive(int packageId, boolean isActive) throws SQLException {
        String sql = "UPDATE retreat_package SET is_active = ? WHERE package_id = ?";
        if (!isActive) sql += " AND NOT EXISTS (SELECT 1 FROM booking b WHERE b.package_id=retreat_package.package_id AND b.booking_status IN ('Pending','Confirmed','Checked-In'))";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isActive);
            ps.setInt(2, packageId);
            if (ps.executeUpdate() == 0) throw new SQLException("This item has unfinished bookings or services and cannot be deactivated.");
        }
    }

    @Override
    // Đếm booking đang dùng gói để không vô hiệu hóa dữ liệu còn được nghiệp vụ sử dụng.
    public int countActiveBookings(int packageId) throws SQLException {
        // ADR-M1-009 / Q-IMPACT-PKG: kiểm tra gói còn được booking đang hoạt động tham chiếu hay không.
        String sql = "SELECT COUNT(*) FROM booking WHERE package_id = ? AND booking_status IN ('Pending', 'Confirmed', 'Checked-In')";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean existsByName(String name, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM retreat_package WHERE package_name = ? AND package_id <> ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private RetreatPackage mapResultSetToEntity(ResultSet rs) throws SQLException {
        RetreatPackage pkg = new RetreatPackage();
        pkg.setPackageId(rs.getInt("package_id"));
        pkg.setPackageCode(rs.getString("package_code"));
        pkg.setPackageName(rs.getString("package_name"));
        pkg.setDescription(rs.getString("description"));
        pkg.setGoalCategory(rs.getString("goal_category"));
        pkg.setDurationDays(rs.getInt("duration_days"));
        pkg.setTotalPrice(rs.getBigDecimal("total_price"));
        pkg.setIncludedSpaSessions(rs.getInt("included_spa_sessions"));
        pkg.setIncludedMealPlan(rs.getString("included_meal_plan"));
        pkg.setActive(rs.getBoolean("is_active"));
        pkg.setBasePackage(rs.getBoolean("is_base_package"));
        pkg.setIncludesInternet(rs.getBoolean("includes_internet"));
        boolean refundable = rs.getBoolean("is_refundable");
        pkg.setRefundable(rs.wasNull() ? null : refundable);
        pkg.setCancellationPolicy(rs.getString("cancellation_policy"));
        pkg.setPackageGroup(rs.getString("package_group"));
        pkg.setPackageType(rs.getString("package_type"));
        pkg.setWellnessCategory(rs.getString("wellness_category"));
        pkg.setIntensity(rs.getString("intensity"));
        pkg.setBestFor(rs.getString("best_for"));
        pkg.setPerStay(rs.getBoolean("is_per_stay"));
        pkg.setGuestsCovered(rs.getString("guests_covered"));
        pkg.setScheduledServices(rs.getString("scheduled_services"));
        pkg.setDietaryProfile(rs.getString("dietary_profile"));
        pkg.setHealthProfile(rs.getString("health_profile"));
        pkg.setPublishedDate(date(rs, "published_date"));
        pkg.setStayNotes(rs.getString("stay_notes"));
        pkg.setIncludes(rs.getString("includes"));
        pkg.setYourVillaText(rs.getString("your_villa_text"));
        pkg.setYourVillaHighlights(rs.getString("your_villa_highlights"));
        pkg.setDailyMeals(rs.getString("daily_meals"));
        pkg.setTerms(rs.getString("terms"));
        pkg.setImportantInformation(rs.getString("important_information"));
        pkg.setValidFrom(date(rs, "valid_from"));
        pkg.setValidTo(date(rs, "valid_to"));
        pkg.setImagePath(rs.getString("image_path"));
        pkg.setSpaPrivilege(rs.getString("spa_privilege"));
        pkg.setRateNote(rs.getString("rate_note"));
        pkg.setPrivilegesNote(rs.getString("privileges_note"));
        return pkg;
    }

    private static LocalDate date(ResultSet rs, String column) throws SQLException {
        java.sql.Date value = rs.getDate(column);
        return value == null ? null : value.toLocalDate();
    }
}
