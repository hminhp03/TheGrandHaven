package com.grandhaven.dto.response;   // Gói chứa các DTO trả dữ liệu ra màn hình

import com.grandhaven.constant.MealTime;   // Enum bữa: BREAKFAST, LUNCH, DINNER
import java.time.LocalDateTime;   // Kiểu ngày + giờ
import java.time.LocalTime;   // Kiểu giờ
import java.time.ZoneId;   // Múi giờ (để đổi sang epoch ms)
import java.util.List;   // Kiểu danh sách

/**
 * MealSection — Một bữa trong ngày trên màn hình chọn món (Figma 24) và xác nhận (Figma 25).
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, AF16-1, EF16-2
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>{@code editable = open &amp;&amp; (chưa có đơn || đơn đang Ordered)}. Bữa đã đóng hiển thị chỉ đọc.
 * {@code droppedItems}: món trong đơn hiện tại mà khách không còn chọn được — JSP báo trước khi lưu.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// DTO một bữa trong ngày; JSP lặp qua plan.meals (meal-selection.jsp dòng 117), mỗi phần tử là một MealSection
public class MealSection {

    private final MealTime mealTime;   // Bữa nào (BREAKFAST/LUNCH/DINNER)
    private final String serveTimeLabel;   // Giờ phục vụ đã định dạng
    private final String cutoffLabel;   // Hạn chót đổi món đã định dạng
    private final LocalTime serveTime;   // Giờ phục vụ gốc (07:00/12:00/18:30)
    private final LocalDateTime cutoffAt;   // Thời điểm chốt (giờ phục vụ − 2 tiếng)
    private final boolean isOpen;   // Bữa còn mở (chưa qua giờ chốt)
    private final boolean isEditable;   // Bữa còn sửa được (mở và đơn còn Ordered)
    private String elsewhereVilla;   // Số villa khác đã chọn bữa này (khách ở nhiều villa), null nếu không
    private final FilteredMenuResponse menu;   // Thực đơn đã lọc theo hồ sơ sức khoẻ
    private final List<MenuChoice> choices;   // Danh sách món kèm số suất (meal-selection.jsp vòng lặp dòng 162)
    private final String orderCode;   // Mã đơn đã đặt (vd. MO-12), null nếu chưa đặt
    private final String status;   // Trạng thái đơn (Ordered, Preparing…)
    private final int servingsSelected;   // Tổng số suất đã chọn
    private final String specialInstructions;   // Ghi chú của bữa (cột daily_meal_order.special_instructions)
    private final List<OrderLineDto> lines;   // Các dòng món của đơn đã đặt
    private final List<String> droppedItems;   // Món trong đơn không còn chọn được

    // Hàm tạo, gọi ở MealOrderServiceImpl.buildSection (dòng 1179)
    public MealSection(MealTime mealTime, String serveTimeLabel, String cutoffLabel, boolean open,
                       boolean editable, FilteredMenuResponse menu, List<MenuChoice> choices,
                       String orderCode, String status, int servingsSelected,
                       String specialInstructions, List<OrderLineDto> lines, List<String> droppedItems,
                       LocalTime serveTime, LocalDateTime cutoffAt) {
        this.mealTime = mealTime;   // Lưu bữa
        this.serveTimeLabel = serveTimeLabel;   // Lưu giờ phục vụ đã định dạng
        this.cutoffLabel = cutoffLabel;   // Lưu hạn chót đã định dạng
        this.isOpen = open;   // Lưu cờ còn mở
        this.isEditable = editable;   // Lưu cờ còn sửa được
        this.menu = menu;   // Lưu thực đơn
        this.choices = List.copyOf(choices);   // Lưu bản sao danh sách món
        this.orderCode = orderCode;   // Lưu mã đơn
        this.status = status;   // Lưu trạng thái
        this.servingsSelected = servingsSelected;   // Lưu tổng suất
        this.specialInstructions = specialInstructions;   // Lưu ghi chú
        this.lines = List.copyOf(lines);   // Lưu bản sao dòng món
        this.droppedItems = List.copyOf(droppedItems);   // Lưu bản sao món bị loại
        this.serveTime = serveTime;   // Lưu giờ phục vụ gốc
        this.cutoffAt = cutoffAt;   // Lưu thời điểm chốt
    }

    public MealTime getMealTime() { return mealTime; }   // Getter bữa
    public String getMealLabel() { return mealTime.toDbValue(); }   // Getter tên bữa dạng DB (Breakfast/Lunch/Dinner)
    // Getter ${meal.mealKey}: BREAKFAST/LUNCH/DINNER, dùng làm tên ô meals, qty_<bữa>_…, note_<bữa>
    public String getMealKey() { return mealTime.name(); }
    public String getServeTimeLabel() { return serveTimeLabel; }   // Getter giờ phục vụ đã định dạng
    public String getCutoffLabel() { return cutoffLabel; }   // Getter hạn chót đã định dạng
    /** Giờ phục vụ gốc — View tự định dạng theo ngôn ngữ (EN/VI). */
    public LocalTime getServeTime() { return serveTime; }   // Getter giờ phục vụ gốc
    /** Hạn chót đổi món gốc — View tự định dạng theo ngôn ngữ (EN/VI). */
    public LocalDateTime getCutoffAt() { return cutoffAt; }   // Getter thời điểm chốt

    /** Lúc khách đặt đơn ({@code null} nếu chưa đặt hoặc đơn cũ). */
    private LocalDateTime orderedAt;   // Lúc khách đặt đơn
    /** Lúc khách hết được chỉnh sửa / huỷ: sớm hơn giữa "lúc đặt + 5 phút" và giờ chốt. */
    private LocalDateTime lockAt;   // Lúc hết được sửa (sớm hơn giữa đặt + 5 phút và giờ chốt)
    /** {@code true} khi hạn khoá đến từ 5 phút sau khi đặt (sớm hơn giờ chốt). */
    private boolean lockedByWindow;   // Hạn khoá đến từ mốc 5 phút (true) hay từ giờ chốt (false)

    /** Service gọi sau khi tạo section. */
    // Service gọi để gắn thông tin khoá sau khi tạo bữa
    public void setLock(LocalDateTime orderedAt, LocalDateTime lockAt, boolean lockedByWindow) {
        this.orderedAt = orderedAt;   // Lưu lúc đặt
        this.lockAt = lockAt;   // Lưu lúc khoá
        this.lockedByWindow = lockedByWindow;   // Lưu nguồn của hạn khoá
    }

    // Getter ${meal.orderedAt}: hiện "Đặt lúc …" trên thanh khoá
    public LocalDateTime getOrderedAt() { return orderedAt; }
    /** Hạn chỉnh sửa / huỷ thực tế — View tự định dạng. */
    // Getter hạn khoá thực tế (không có thì dùng giờ chốt)
    public LocalDateTime getLockAt() { return lockAt == null ? cutoffAt : lockAt; }
    // Getter ${meal.lockedByWindow}: true thì JSP hiện thanh khoá 5 phút (meal-order-confirmation.jsp dòng 114)
    public boolean isLockedByWindow() { return lockedByWindow; }

    /** Hạn chỉnh sửa dạng epoch millis để fnb-lock.js làm mờ nút đúng lúc mà không cần tải lại trang. */
    // Getter ${meal.lockEpochMillis}: mốc khoá dạng mili giây cho fnb-lock.js (in vào data-fnb-lock, _edit-lock.jspf
    //   dòng 9)
    public Long getLockEpochMillis() {
        LocalDateTime at = getLockAt();   // Hạn khoá thực tế
        // Đổi sang mili giây kể từ 1/1/1970 theo múi giờ máy chủ
        return at == null ? null : at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
    public boolean isOpen() { return isOpen; }   // Getter ${meal.open}
    /** Không sửa được khi đã qua giờ chốt, hoặc khi bữa này đã được chọn cho villa khác của cùng tài khoản. */
    // Getter ${meal.editable}: còn sửa được VÀ không bị villa khác chiếm (meal-selection.jsp dòng 146)
    public boolean isEditable() { return isEditable && elsewhereVilla == null; }

    /** Số villa khác mà khách đã chọn bữa này trong ngày; {@code null} nếu không có. */
    public String getElsewhereVilla() { return elsewhereVilla; }   // Getter số villa khác

    /**
     * Đánh dấu bữa đã được chọn cho villa khác (khách ở nhiều villa; mỗi tài khoản chỉ một đơn mỗi bữa).
     *
     * @param villaNumber số villa đã có đơn của bữa này
     */
    // Setter: Service đánh dấu bữa đã có đơn ở villa khác
    public void setElsewhereVilla(String villaNumber) { this.elsewhereVilla = villaNumber; }
    public FilteredMenuResponse getMenu() { return menu; }   // Getter thực đơn đã lọc
    public List<MenuChoice> getChoices() { return choices; }   // Getter ${meal.choices}: danh sách món để JSP lặp
    public String getOrderCode() { return orderCode; }   // Getter mã đơn
    public String getStatus() { return status; }   // Getter trạng thái
    public boolean isHasOrder() { return orderCode != null; }   // Getter ${meal.hasOrder}: đã có đơn chưa
    // Getter ${meal.servingsSelected}: số suất đã chọn (meal-selection.jsp dòng 153)
    public int getServingsSelected() { return servingsSelected; }
    // Getter ${meal.specialInstructions}: ghi chú cũ, in vào ô ghi chú (meal-selection.jsp dòng 249)
    public String getSpecialInstructions() { return specialInstructions; }
    public List<OrderLineDto> getLines() { return lines; }   // Getter dòng món
    /** Món đang có trong đơn nhưng không còn nằm trong thực đơn đã lọc (hết hàng / hồ sơ đổi) — sẽ bị bỏ khi lưu
       lại. */
    public List<String> getDroppedItems() { return droppedItems; }   // Getter món bị loại
}
