package com.grandhaven.dao.impl;

import com.grandhaven.dao.PricingRuleDao;
import com.grandhaven.model.PricingRule;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Triển khai truy vấn các tỷ lệ tính thuế và phí dịch vụ đang có hiệu lực.
 *
 * <p>Layer: DAO
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: ADR-M2-004
 * @author TheGrandHaven Team
 */
public class PricingRuleDaoImpl implements PricingRuleDao {

    @Override
    public List<PricingRule> findActive() throws SQLException {
        // Chỉ trả quy tắc đang hoạt động để Service tính tổng giá booking.
        String sql = """
            SELECT pricing_rule_id, rule_code, rule_name, rate_percent, is_active
            FROM pricing_rule
            WHERE is_active = 1
            ORDER BY pricing_rule_id
            """;
        List<PricingRule> rules = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PricingRule rule = new PricingRule();
                rule.setPricingRuleId(rs.getInt("pricing_rule_id"));
                rule.setRuleCode(rs.getString("rule_code"));
                rule.setRuleName(rs.getString("rule_name"));
                rule.setRatePercent(rs.getBigDecimal("rate_percent"));
                rule.setActive(rs.getBoolean("is_active"));
                rules.add(rule);
            }
        }
        return rules;
    }
}
