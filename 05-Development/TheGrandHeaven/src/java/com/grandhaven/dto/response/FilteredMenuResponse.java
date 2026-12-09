package com.grandhaven.dto.response;

import java.util.List;

/**
 * FilteredMenuResponse — Thực đơn trả cho khách sau khi lọc (UC16) hoặc đầy đủ (UC19).
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, EF16-1, UC19
 * <p>BR:      BR-03, BR-04, BR-05
 * <p>Actor:   Guest
 *
 * <p>{@code profileComplete = false} → JSP hiện cảnh báo EF16-1.
 * {@code removedCount} → "N dishes hidden for your dietary profile".
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class FilteredMenuResponse {

    private final List<MenuItemDto> items;
    private final int removedCount;
    private final boolean isProfileComplete;
    private final List<String> categories;

    public FilteredMenuResponse(List<MenuItemDto> items, int removedCount, boolean profileComplete,
                                List<String> categories) {
        this.items = List.copyOf(items);
        this.removedCount = removedCount;
        this.isProfileComplete = profileComplete;
        this.categories = categories == null ? List.of() : List.copyOf(categories);
    }

    public List<MenuItemDto> getItems() { return items; }
    public int getRemovedCount() { return removedCount; }
    public boolean isProfileComplete() { return isProfileComplete; }
    public List<String> getCategories() { return categories; }
}
