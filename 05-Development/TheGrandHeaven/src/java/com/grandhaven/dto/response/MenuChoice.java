package com.grandhaven.dto.response;   // Gói chứa các DTO trả dữ liệu ra màn hình

import java.util.List;   // Kiểu danh sách

/**
 * MenuChoice — Một món trong bữa kèm số suất khách đang chọn.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16
 * <p>BR:      D6 (cảnh báo món không hợp người đi cùng không có tài khoản)
 * <p>Actor:   Guest
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class MenuChoice {   // DTO một món trong bữa kèm số suất; JSP lặp qua meal.choices (meal-selection.jsp dòng 162)

    private final MenuItemDto item;   // Thông tin món (tên, mã, giá…)
    private final int quantity;   // Số suất khách đã chọn (đọc từ meal_order_item)
    private final boolean blocked;   // Món bị khoá vì không hợp hồ sơ sức khoẻ
    private final List<String> blockedAllergens;   // Chất dị ứng có trong món mà khách bị dị ứng
    private final List<String> missingDiets;   // Chế độ ăn của khách mà món không đáp ứng
    private final List<String> companionAllergens;   // Chất dị ứng của người đi cùng
    private final List<String> companionMissingDiets;   // Chế độ ăn của người đi cùng mà món không đáp ứng

    public MenuChoice(MenuItemDto item, int quantity) {   // Hàm tạo thường: món chọn được, chưa có cảnh báo
        // Gọi hàm tạo đầy đủ với các danh sách rỗng
        this(item, quantity, false, List.of(), List.of(), List.of(), List.of());
    }

    // Hàm tạo đầy đủ (riêng tư, chỉ dùng trong class)
    private MenuChoice(MenuItemDto item, int quantity, boolean blocked,
                       List<String> blockedAllergens, List<String> missingDiets,
                       List<String> companionAllergens, List<String> companionMissingDiets) {
        this.item = item;   // Lưu món
        this.quantity = quantity;   // Lưu số suất
        this.blocked = blocked;   // Lưu cờ bị khoá
        this.blockedAllergens = List.copyOf(blockedAllergens);   // Lưu bản sao danh sách dị ứng
        this.missingDiets = List.copyOf(missingDiets);   // Lưu bản sao chế độ ăn thiếu
        this.companionAllergens = List.copyOf(companionAllergens);   // Lưu dị ứng người đi cùng
        this.companionMissingDiets = List.copyOf(companionMissingDiets);   // Lưu chế độ ăn thiếu của người đi cùng
    }

    /**
     * Món không hợp hồ sơ ăn uống của khách: vẫn hiện (mờ) để khách biết, nhưng không đặt được.
     *
     * @param item         món
     * @param allergens    chất trong món mà khách dị ứng
     * @param missingDiets chế độ ăn của khách mà món không đáp ứng (token, vd. "vegetarian")
     * @return lựa chọn bị khoá, số suất luôn 0
     */
    // Tạo lựa chọn bị khoá: vẫn hiện mờ, số suất luôn 0
    public static MenuChoice blocked(MenuItemDto item, List<String> allergens, List<String> missingDiets) {
        // Gọi hàm tạo đầy đủ với blocked = true
        return new MenuChoice(item, 0, true, allergens, missingDiets, List.of(), List.of());
    }

    /**
     * D6 — Món hợp với khách nhưng KHÔNG hợp hồ sơ người đi cùng không có tài khoản: vẫn đặt được,
     * màn khách hiện cảnh báo "đừng gọi giùm món này". Không có tên người đi cùng (BR-03).
     *
     * @param allergens    chất trong món mà người đi cùng đã khai dị ứng
     * @param missingDiets chế độ ăn người đi cùng đã khai mà món không đáp ứng (token)
     * @return bản sao có cảnh báo; giữ nguyên số suất
     */
    // Tạo bản sao có cảnh báo người đi cùng (vẫn đặt được)
    public MenuChoice withCompanionConflict(List<String> allergens, List<String> missingDiets) {
        // Giữ nguyên món, số suất, cờ khoá…
        return new MenuChoice(item, quantity, blocked, blockedAllergens, this.missingDiets,
                // …gắn danh sách cảnh báo (null thì rỗng)
                allergens == null ? List.of() : allergens, missingDiets == null ? List.of() : missingDiets);
    }

    // Getter ${choice.item}: dùng choice.item.menuItemId và choice.item.itemName (meal-selection.jsp dòng 207–212)
    public MenuItemDto getItem() { return item; }
    // Getter ${choice.quantity}: giá trị sẵn của ô số suất (meal-selection.jsp dòng 207)
    public int getQuantity() { return quantity; }
    public boolean isBlocked() { return blocked; }   // Getter cờ bị khoá
    public List<String> getBlockedAllergens() { return blockedAllergens; }   // Getter dị ứng
    public List<String> getMissingDiets() { return missingDiets; }   // Getter chế độ ăn thiếu
    public List<String> getCompanionAllergens() { return companionAllergens; }   // Getter dị ứng người đi cùng
    // Getter chế độ ăn thiếu của người đi cùng
    public List<String> getCompanionMissingDiets() { return companionMissingDiets; }
    /** D6: có cảnh báo cho người đi cùng không có tài khoản. */
    // Getter: có cảnh báo người đi cùng không
    public boolean isCompanionWarning() { return !companionAllergens.isEmpty() || !companionMissingDiets.isEmpty(); }
}
