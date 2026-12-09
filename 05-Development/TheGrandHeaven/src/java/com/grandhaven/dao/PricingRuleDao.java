package com.grandhaven.dao;

import com.grandhaven.model.PricingRule;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO truy vấn các tỷ lệ thuế và phí dịch vụ trong bảng pricing_rule.
 *
 * <p>Layer: DAO
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: ADR-M2-004
 * @author TheGrandHaven Team
 */
public interface PricingRuleDao {

    /** Lấy các quy tắc đang hoạt động, ví dụ TAX và SERVICE_CHARGE. */
    List<PricingRule> findActive() throws SQLException;
}
