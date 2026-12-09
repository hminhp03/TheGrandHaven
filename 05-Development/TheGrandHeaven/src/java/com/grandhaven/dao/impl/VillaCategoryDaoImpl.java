package com.grandhaven.dao.impl;

import com.grandhaven.dao.VillaCategoryDao;
import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Triển khai truy vấn loại villa cho danh mục giới thiệu và luồng đặt chỗ.
 *
 * Layer: DAO
 * Module: 1, 2 — Danh mục villa và đặt chỗ lưu trú
 * UC: UC04, UC06, UC07
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class VillaCategoryDaoImpl implements VillaCategoryDao {
    @Override
    public boolean isActiveForSale(Connection conn, int id) throws SQLException {
        // HOLDLOCK giữ kết quả active ổn định trong transaction đặt phòng đang kiểm tra category.
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT is_active FROM villa_category WITH (HOLDLOCK) WHERE villa_category_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("is_active");
            }
        }
    }


    private static final String COLUMNS = """
            SELECT vc.villa_category_id, vc.category_name, vc.tagline,
                   vc.display_order, vc.image_path, vc.description,
                   vc.view_type, vc.bed_configuration, vc.bedroom_count, vc.bathroom_count,
                   vc.area_sqm, vc.max_occupancy, vc.base_price_per_night,
                   vc.room_features, vc.perks_benefits, vc.key_facts, vc.is_active
            FROM villa_category vc
            """;

    private static final int MAX_AMENITY_FILTERS = 10;

    @Override
    public List<VillaCategory> findAll() throws SQLException {
        return search(new VillaSearchCriteria());
    }

    @Override
    public List<VillaCategory> getActiveCategories() throws SQLException {
        VillaSearchCriteria criteria = new VillaSearchCriteria();
        criteria.setActive(Boolean.TRUE);
        return search(criteria);
    }

    @Override
    public List<VillaCategory> search(VillaSearchCriteria c) throws SQLException {
        // Câu SELECT xuất phát từ villa_category; điều kiện tùy chọn chỉ thêm placeholder, giá trị nằm trong params.
        StringBuilder sql = new StringBuilder(COLUMNS).append("WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (c.getActive() != null) {
            sql.append(" AND vc.is_active = ?");
            params.add(c.getActive() ? 1 : 0);
        }
        if (hasText(c.getKeyword())) {
            // Tìm cả amenity qua bảng nối villa_category_amenity thay vì lưu danh sách tiện nghi trong một chuỗi cột.
            String like = "%" + escapeLike(c.getKeyword().trim()) + "%";
            sql.append("""
                     AND (vc.category_name LIKE ? ESCAPE '\\'
                       OR vc.tagline LIKE ? ESCAPE '\\'
                       OR vc.description LIKE ? ESCAPE '\\'
                       OR vc.view_type LIKE ? ESCAPE '\\'
                       OR vc.room_features LIKE ? ESCAPE '\\'
                       OR EXISTS (SELECT 1 FROM villa_category_amenity vca
                                  JOIN amenity a ON a.amenity_id = vca.amenity_id
                                  WHERE vca.villa_category_id = vc.villa_category_id
                                    AND a.amenity_name LIKE ? ESCAPE '\\'))
                    """);
            for (int i = 0; i < 6; i++) {
                params.add(like);
            }
        }
        if (c.getGuests() != null) {
            sql.append(" AND vc.max_occupancy >= ?");
            params.add(c.getGuests());
        }
        if (c.getMinBedrooms() != null) {
            sql.append(" AND vc.bedroom_count >= ?");
            params.add(c.getMinBedrooms());
        }
        if (c.getMinPrice() != null) {
            sql.append(" AND vc.base_price_per_night >= ?");
            params.add(c.getMinPrice());
        }
        if (c.getMaxPrice() != null) {
            sql.append(" AND vc.base_price_per_night <= ?");
            params.add(c.getMaxPrice());
        }
        int amenityFilters = 0;
        for (String code : c.getAmenityCodes()) {
            if (!hasText(code) || amenityFilters++ >= MAX_AMENITY_FILTERS) {
                continue;
            }
            sql.append("""
                     AND EXISTS (SELECT 1 FROM villa_category_amenity vca
                                 JOIN amenity a ON a.amenity_id = vca.amenity_id
                                 WHERE vca.villa_category_id = vc.villa_category_id
                                   AND a.amenity_code = ?)
                    """);
            params.add(code.trim());
        }
        // orderBy chỉ trả về một trong các biểu thức cố định; không ghép trực tiếp chuỗi sort từ request vào SQL.
        sql.append(" ORDER BY ").append(orderBy(c.getSort()));

        List<VillaCategory> categories = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(map(rs));
                }
            }
        }
        return categories;
    }

    @Override
    public VillaCategory findById(int id) throws SQLException {
        String sql = COLUMNS + "WHERE vc.villa_category_id = ? AND vc.is_active = 1";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Map<Integer, Integer> countVillasByCategory() throws SQLException {
        String sql = """
            SELECT villa_category_id, COUNT(*) AS villa_count
            FROM villa WHERE is_active = 1
            GROUP BY villa_category_id
            """;
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getInt("villa_category_id"), rs.getInt("villa_count"));
            }
        }
        return counts;
    }

    @Override
    public int insert(VillaCategory category, Map<Integer, String> amenities) throws SQLException {
        // Tạo bản ghi villa_category trước để lấy PK; các tiện nghi liên kết được thêm vào bảng nối cùng transaction.
        String sql = """
            INSERT INTO villa_category
            (category_name, tagline, display_order, image_path,
             description, view_type, bed_configuration, bedroom_count, bathroom_count, area_sqm,
             max_occupancy, base_price_per_night, room_features, perks_benefits, key_facts,
             is_active)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bind(ps, category);
                ps.executeUpdate();
                int id = 0;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        id = keys.getInt(1);
                    }
                }
                replaceAmenities(conn, id, amenities);
                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void update(VillaCategory category, Map<Integer, String> amenities) throws SQLException {
        // Cập nhật thông tin loại villa và thay tập tiện nghi trong một transaction để không lưu cấu hình dở dang.
        String sql = """
            UPDATE villa_category
            SET category_name = ?, tagline = ?, display_order = ?,
                image_path = ?, description = ?, view_type = ?,
                bed_configuration = ?, bedroom_count = ?, bathroom_count = ?, area_sqm = ?,
                max_occupancy = ?, base_price_per_night = ?, room_features = ?, perks_benefits = ?,
                key_facts = ?, is_active = ?
            WHERE villa_category_id = ?
            """;
        // Không tắt loại villa khi còn booking Pending/Confirmed/Checked-In đang giữ FK tới loại này.
        if (!category.isActive()) sql += " AND NOT EXISTS (SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id=rb.booking_id WHERE rb.villa_category_id=villa_category.villa_category_id AND b.booking_status IN ('Pending','Confirmed','Checked-In'))";
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bind(ps, category);
                ps.setInt(17, category.getVillaCategoryId());
                if (ps.executeUpdate() == 0) throw new SQLException("This item has unfinished bookings or services and cannot be deactivated.");
                replaceAmenities(conn, category.getVillaCategoryId(), amenities);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void toggleActive(int categoryId, boolean isActive) throws SQLException {
        String sql = "UPDATE villa_category SET is_active = ? WHERE villa_category_id = ?";
        if (!isActive) sql += " AND NOT EXISTS (SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id=rb.booking_id WHERE rb.villa_category_id=villa_category.villa_category_id AND b.booking_status IN ('Pending','Confirmed','Checked-In'))";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isActive);
            ps.setInt(2, categoryId);
            if (ps.executeUpdate() == 0) throw new SQLException("This item has unfinished bookings or services and cannot be deactivated.");
        }
    }

    @Override
    public int countActiveBookings(int categoryId) throws SQLException {
        // ADR-M1-009 / Q-IMPACT-CAT: kiểm tra loại villa có còn được booking đang hoạt động tham chiếu hay không.
        String sql = "SELECT COUNT(DISTINCT b.booking_id) " +
                     "FROM booking b " +
                     "JOIN room_booking rb ON rb.booking_id = b.booking_id " +
                     "WHERE rb.villa_category_id = ? AND b.booking_status IN ('Pending', 'Confirmed', 'Checked-In')";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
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
        String sql = "SELECT COUNT(*) FROM villa_category WHERE category_name = ? AND villa_category_id <> ?";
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

    private static void bind(PreparedStatement ps, VillaCategory c) throws SQLException {
        // Ánh xạ field camelCase của entity theo đúng thứ tự cột snake_case trong INSERT/UPDATE.
        ps.setString(1, c.getCategoryName().trim());
        ps.setString(2, blankToNull(c.getTagline()));
        ps.setInt(3, c.getDisplayOrder());
        ps.setString(4, blankToNull(c.getImagePath()));
        ps.setString(5, blankToNull(c.getDescription()));
        ps.setString(6, blankToNull(c.getViewType()));
        ps.setString(7, blankToNull(c.getBedConfiguration()));
        ps.setInt(8, c.getBedroomCount());
        if (c.getBathroomCount() == null) {
            ps.setNull(9, java.sql.Types.INTEGER);
        } else {
            ps.setInt(9, c.getBathroomCount());
        }
        ps.setInt(10, c.getAreaSqm());
        ps.setInt(11, c.getMaxOccupancy());
        ps.setBigDecimal(12, c.getBasePricePerNight());
        ps.setString(13, blankToNull(c.getRoomFeatures()));
        ps.setString(14, blankToNull(c.getPerksBenefits()));
        ps.setString(15, blankToNull(c.getKeyFacts()));
        ps.setBoolean(16, c.isActive());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static void replaceAmenities(Connection conn, int categoryId, Map<Integer, String> amenities)
            throws SQLException {
        // null nghĩa là caller không yêu cầu đổi tiện nghi; map rỗng nghĩa là xóa toàn bộ liên kết hiện có.
        if (amenities == null) {
            return;
        }
        try (PreparedStatement del = conn.prepareStatement(
                "DELETE FROM villa_category_amenity WHERE villa_category_id = ?")) {
            del.setInt(1, categoryId);
            del.executeUpdate();
        }
        if (amenities.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO villa_category_amenity (villa_category_id, amenity_id, inclusion) VALUES (?, ?, ?)";
        try (PreparedStatement ins = conn.prepareStatement(sql)) {
            for (Map.Entry<Integer, String> entry : amenities.entrySet()) {
                ins.setInt(1, categoryId);
                ins.setInt(2, entry.getKey());
                ins.setString(3, "Optional".equals(entry.getValue()) ? "Optional" : "Included");
                ins.addBatch();
            }
            ins.executeBatch();
        }
    }

    /** Chỉ cho phép khóa sắp xếp trong danh sách an toàn; dữ liệu gửi lên không được ghép trực tiếp vào SQL. */
    private static String orderBy(String sort) {
        if (VillaSearchCriteria.SORT_PRICE_ASC.equals(sort)) {
            return "vc.base_price_per_night ASC, vc.display_order";
        }
        if (VillaSearchCriteria.SORT_PRICE_DESC.equals(sort)) {
            return "vc.base_price_per_night DESC, vc.display_order";
        }
        if (VillaSearchCriteria.SORT_CAPACITY.equals(sort)) {
            return "vc.max_occupancy DESC, vc.base_price_per_night, vc.display_order";
        }
        if (VillaSearchCriteria.SORT_SIZE.equals(sort)) {
            return "vc.area_sqm DESC, vc.display_order";
        }
        return "vc.display_order, vc.base_price_per_night, vc.category_name";
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("[", "\\[");
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private VillaCategory map(ResultSet rs) throws SQLException {
        // Đọc từng cột villa_category vào entity; bathroom_count nullable nên phải kiểm tra wasNull sau getInt.
        VillaCategory vc = new VillaCategory();
        vc.setVillaCategoryId(rs.getInt("villa_category_id"));
        vc.setCategoryName(rs.getString("category_name"));
        vc.setTagline(rs.getString("tagline"));
        vc.setDisplayOrder(rs.getInt("display_order"));
        vc.setImagePath(rs.getString("image_path"));
        vc.setDescription(rs.getString("description"));
        vc.setViewType(rs.getString("view_type"));
        vc.setBedConfiguration(rs.getString("bed_configuration"));
        vc.setBedroomCount(rs.getInt("bedroom_count"));
        int baths = rs.getInt("bathroom_count");
        vc.setBathroomCount(rs.wasNull() ? null : baths);
        vc.setAreaSqm(rs.getInt("area_sqm"));
        vc.setMaxOccupancy(rs.getInt("max_occupancy"));
        vc.setBasePricePerNight(rs.getBigDecimal("base_price_per_night"));
        vc.setRoomFeatures(rs.getString("room_features"));
        vc.setPerksBenefits(rs.getString("perks_benefits"));
        vc.setKeyFacts(rs.getString("key_facts"));
        vc.setActive(rs.getBoolean("is_active"));
        return vc;
    }
}
