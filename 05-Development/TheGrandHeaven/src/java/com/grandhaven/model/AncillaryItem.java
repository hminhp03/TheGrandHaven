package com.grandhaven.model;

/**
 * Non-priced minibar or amenity catalog item.
 * Layer: Model
 * Module: 6
 * UC: UC28
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public class AncillaryItem {
    private String itemCode;
    private String itemName;
    private String itemCategory;
    private String unitLabel;
    private Integer defaultParQty;
    private int displayOrder;
    private boolean active;
    private java.math.BigDecimal unitPrice;

    public String getItemCode() { return itemCode; }
    public void setItemCode(String value) { itemCode = value; }
    public String getItemName() { return itemName; }
    public void setItemName(String value) { itemName = value; }
    public String getItemCategory() { return itemCategory; }
    public void setItemCategory(String value) { itemCategory = value; }
    public String getUnitLabel() { return unitLabel; }
    public void setUnitLabel(String value) { unitLabel = value; }
    public Integer getDefaultParQty() { return defaultParQty; }
    public void setDefaultParQty(Integer value) { defaultParQty = value; }
    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int value) { displayOrder = value; }
    public boolean isActive() { return active; }
    public void setActive(boolean value) { active = value; }
    public java.math.BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(java.math.BigDecimal value) { unitPrice = value; }
}
