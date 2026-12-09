package com.grandhaven.model;

import java.math.BigDecimal;

/**
 * Thực thể ánh xạ bảng [pricing_rule], lưu tỷ lệ thuế/phí dịch vụ cộng thêm trên giá lưu trú cơ bản.
 *
 * <p>Layer: Model
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: ADR-M2-004
 * @author TheGrandHaven Team
 */
public class PricingRule {
    private int pricingRuleId;
    private String ruleCode;
    private String ruleName;
    private BigDecimal ratePercent;
    private boolean active;

    public PricingRule() {}

    public int getPricingRuleId() { return pricingRuleId; }
    public void setPricingRuleId(int pricingRuleId) { this.pricingRuleId = pricingRuleId; }

    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }

    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }

    public BigDecimal getRatePercent() { return ratePercent; }
    public void setRatePercent(BigDecimal ratePercent) { this.ratePercent = ratePercent; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
