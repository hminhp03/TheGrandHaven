package com.grandhaven.dto.request;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Điều kiện tìm kiếm, lọc và sắp xếp loại villa dùng ở danh mục khách, bước 2 đặt chỗ và danh sách quản trị.
 * Mọi trường đều tùy chọn và được bind làm tham số, không ghép trực tiếp vào SQL.
 *
 * <p>Layer: DTO Request
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06, UC07
 * <p>BR: Data BR #8
 * @author TheGrandHaven Team
 */
public class VillaSearchCriteria {
    public static final String SORT_RECOMMENDED = "recommended";
    public static final String SORT_PRICE_ASC = "price-asc";
    public static final String SORT_PRICE_DESC = "price-desc";
    public static final String SORT_CAPACITY = "capacity";
    public static final String SORT_SIZE = "size";

    private String keyword;
    private Integer guests;
    private Integer minBedrooms;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private List<String> amenityCodes = new ArrayList<>();
    private Boolean active;
    private String sort = SORT_RECOMMENDED;

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    /** Số khách; chỉ lấy loại villa có sức chứa tối đa đủ cho cả nhóm. */
    public Integer getGuests() { return guests; }
    public void setGuests(Integer guests) { this.guests = guests; }

    public Integer getMinBedrooms() { return minBedrooms; }
    public void setMinBedrooms(Integer minBedrooms) { this.minBedrooms = minBedrooms; }

    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    /** Loại villa phải có đủ mọi mã tiện nghi được chọn (điều kiện AND). */
    public List<String> getAmenityCodes() { return amenityCodes; }
    public void setAmenityCodes(List<String> amenityCodes) {
        this.amenityCodes = amenityCodes != null ? amenityCodes : new ArrayList<>();
    }

    /** TRUE chỉ lấy loại đang bán; FALSE chỉ lấy loại ngừng bán; null lấy cả hai (quản trị). */
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }

    /** True khi khách đã áp dụng ít nhất một bộ lọc, dùng để hiển thị thao tác xóa lọc. */
    public boolean isFiltered() {
        return hasText(keyword) || guests != null || minBedrooms != null
                || minPrice != null || maxPrice != null || !amenityCodes.isEmpty();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
