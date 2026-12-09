package com.grandhaven.dao.impl;

import com.grandhaven.dao.PackageVillaRateDao;
import com.grandhaven.model.PackageVillaRate;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Truy vấn mức giá và quyền lợi của từng gói theo loại villa.
 *
 * <p>Layer: DAO
 * <p>Module: 2
 * <p>UC: UC06, UC07
 * <p>BR: ADR-M2-004
 * @author TheGrandHaven Team
 */
public class PackageVillaRateDaoImpl implements PackageVillaRateDao {

    private static final String COLUMNS = """
            package_id, villa_category_id, net_price, occupancy_text, rate_highlights,
            included_benefits, privilege_summary, rate_intro
            """;

    @Override
    public Map<Integer, Map<Integer, PackageVillaRate>> findAll() throws SQLException {
        // Gom kết quả thành packageId -> villaCategoryId để Service tra giá mà không truy vấn lặp.
        // Hai khóa lồng nhau tương ứng cặp khóa package_id/villa_category_id của bảng package_villa_rate.
        Map<Integer, Map<Integer, PackageVillaRate>> all = new LinkedHashMap<>();
        String sql = "SELECT " + COLUMNS + " FROM package_villa_rate ORDER BY package_id, villa_category_id";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PackageVillaRate rate = map(rs);
                all.computeIfAbsent(rate.getPackageId(), k -> new LinkedHashMap<>())
                        .put(rate.getVillaCategoryId(), rate);
            }
        }
        return all;
    }

    @Override
    public Map<Integer, List<String>> findVillaNames() throws SQLException {
        // Lấy tên loại villa áp dụng theo từng gói, giữ thứ tự hiển thị cấu hình.
        // JOIN theo villa_category_id đổi khóa cấu hình giá thành category_name để phục vụ nhãn trên giao diện.
        Map<Integer, List<String>> names = new LinkedHashMap<>();
        String sql = """
            SELECT r.package_id, vc.category_name
            FROM package_villa_rate r
            JOIN villa_category vc ON vc.villa_category_id = r.villa_category_id
            ORDER BY r.package_id, vc.display_order, vc.villa_category_id
            """;
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                names.computeIfAbsent(rs.getInt("package_id"), k -> new ArrayList<>())
                        .add(rs.getString("category_name"));
            }
        }
        return names;
    }

    @Override
    public List<PackageVillaRate> findByPackage(int packageId) throws SQLException {
        // Lấy các mức giá theo loại villa của một gói được chọn.
        // Không có dòng package_villa_rate nghĩa là gói không được bán cho loại villa đó.
        List<PackageVillaRate> rates = new ArrayList<>();
        String sql = "SELECT " + COLUMNS + " FROM package_villa_rate WHERE package_id = ? ORDER BY villa_category_id";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rates.add(map(rs));
                }
            }
        }
        return rates;
    }

    private static PackageVillaRate map(ResultSet rs) throws SQLException {
        // Chuyển các cột giá/quyền lợi của gói sang entity PackageVillaRate.
        PackageVillaRate rate = new PackageVillaRate();
        rate.setPackageId(rs.getInt("package_id"));
        rate.setVillaCategoryId(rs.getInt("villa_category_id"));
        rate.setNetPrice(rs.getBigDecimal("net_price"));
        rate.setOccupancyText(rs.getString("occupancy_text"));
        rate.setRateHighlights(rs.getString("rate_highlights"));
        rate.setIncludedBenefits(rs.getString("included_benefits"));
        rate.setPrivilegeSummary(rs.getString("privilege_summary"));
        rate.setRateIntro(rs.getString("rate_intro"));
        return rate;
    }
}
