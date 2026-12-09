package com.grandhaven.dto.response;   // Gói (package) chứa các DTO trả dữ liệu ra màn hình

import java.time.DayOfWeek;   // Kiểu thứ trong tuần (MONDAY…) để tính ngày thứ Hai
import java.time.LocalDate;   // Kiểu ngày của Java
import java.util.List;   // Kiểu danh sách

/**
 * DayPlanResponse — Toàn bộ dữ liệu 1 ngày ăn của tài khoản: màn hình Figma 24 và 25.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      BR-03 (chỉ hồ sơ của chính tài khoản)
 * <p>Actor:   Guest
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// DTO chở dữ liệu 1 ngày ăn cho JSP; servlet đặt vào request với tên "plan" (PreselectMealServlet.java dòng 330)
public class DayPlanResponse {

    private final ActiveStay stay;   // Villa khách đang ở (JSP dùng plan.stay.roomBookingId, plan.stay.guestCount)
    private final LocalDate date;   // Ngày đang chọn
    private final String dateLabel;   // Ngày đã định dạng để hiển thị
    private final String stayLabel;   // Chữ mô tả kỳ lưu trú
    private final List<DayTab> days;   // 7 ô ngày trên thanh chọn ngày (_guest-days.jspf)
    private final List<MealSection> meals;   // 3 bữa của ngày: Sáng/Trưa/Tối (meal-selection.jsp vòng lặp dòng 117)
    private final List<ExtraFbOrderResponse> extras;   // Các đơn gọi thêm món của ngày
    private final String extrasTotalLabel;   // Tổng tiền gọi thêm đã định dạng
    private final int packageServings;   // Tổng số suất đã đặt trong gói (> 0 = ngày đã chọn món)
    private final boolean isProfileComplete;   // Hồ sơ sức khoẻ đã khai đủ chưa
    private final int removedCount;   // Số món bị bỏ khỏi thực đơn vì không an toàn với khách
    private final LocalDate weekStart;   // Thứ Hai của tuần đang hiện trên thanh chọn ngày
    private final LocalDate today;   // Hôm nay (để biết có hiện nút "Tuần này" không)

    // Hàm tạo rút gọn (không truyền tuần): tự lấy tuần của ngày đang chọn
    public DayPlanResponse(ActiveStay stay, LocalDate date, String dateLabel, String stayLabel,
                           List<DayTab> days, List<MealSection> meals,
                           List<ExtraFbOrderResponse> extras, String extrasTotalLabel,
                           int packageServings, boolean profileComplete, int removedCount) {
        // Gọi hàm tạo đầy đủ ở dòng 52…
        this(stay, date, dateLabel, stayLabel, days, meals, extras, extrasTotalLabel, packageServings,
                // …với tuần = thứ Hai của ngày đang chọn, hôm nay = ngày máy chủ
                profileComplete, removedCount, date.with(DayOfWeek.MONDAY), LocalDate.now());
    }

    /**
     * @param weekStart Thứ Hai của tuần đang hiện trên thanh chọn ngày (có thể khác tuần của {@code date})
     * @param today     hôm nay theo đồng hồ của service (để có nút "Tuần này")
     */
    // Hàm tạo đầy đủ, được gọi từ MealOrderServiceImpl.getDayPlan (dòng 376)
    public DayPlanResponse(ActiveStay stay, LocalDate date, String dateLabel, String stayLabel,
                           List<DayTab> days, List<MealSection> meals,
                           List<ExtraFbOrderResponse> extras, String extrasTotalLabel,
                           int packageServings, boolean profileComplete, int removedCount,
                           LocalDate weekStart, LocalDate today) {
        this.stay = stay;   // Lưu villa
        this.date = date;   // Lưu ngày
        this.dateLabel = dateLabel;   // Lưu nhãn ngày
        this.stayLabel = stayLabel;   // Lưu nhãn kỳ ở
        this.days = List.copyOf(days);   // Lưu bản sao không sửa được của 7 ô ngày
        this.meals = List.copyOf(meals);   // Lưu bản sao 3 bữa
        this.extras = List.copyOf(extras);   // Lưu bản sao các đơn gọi thêm
        this.extrasTotalLabel = extrasTotalLabel;   // Lưu tổng tiền gọi thêm
        this.packageServings = packageServings;   // Lưu tổng suất trong gói
        this.isProfileComplete = profileComplete;   // Lưu cờ hồ sơ đủ
        this.removedCount = removedCount;   // Lưu số món bị loại
        this.weekStart = weekStart.with(DayOfWeek.MONDAY);   // Lưu thứ Hai của tuần (ép về thứ Hai cho chắc)
        this.today = today;   // Lưu hôm nay
    }

    public ActiveStay getStay() { return stay; }   // Getter: JSP gọi ${plan.stay}
    public LocalDate getDate() { return date; }   // Getter ${plan.date}
    // Getter ${plan.isoDate}: ngày dạng 2026-11-22 (in vào ô ẩn date, meal-selection.jsp dòng 99)
    public String getIsoDate() { return date.toString(); }
    public String getDateLabel() { return dateLabel; }   // Getter ${plan.dateLabel}
    public String getStayLabel() { return stayLabel; }   // Getter ${plan.stayLabel}
    public List<DayTab> getDays() { return days; }   // Getter ${plan.days}: 7 ô ngày

    /**
     * Ngày để mở tuần trước trên thanh chọn ngày (Chủ Nhật của tuần trước).
     *
     * @return chuỗi {@code yyyy-MM-dd}; {@code null} nếu kỳ lưu trú không có ngày nào trong tuần trước
     */
    public String getPrevWeekDate() {   // Getter ${plan.prevWeekDate} (kiểu cũ, theo kỳ lưu trú)
        LocalDate weekStart = date.with(DayOfWeek.MONDAY);   // Thứ Hai của tuần chứa ngày đang chọn
        // Kỳ ở bắt đầu trước tuần này thì trả Chủ Nhật tuần trước, không thì null
        return stay.getCheckInDate().isBefore(weekStart) ? weekStart.minusDays(1).toString() : null;
    }

    /**
     * Ngày để mở tuần sau trên thanh chọn ngày (Thứ Hai của tuần sau).
     *
     * @return chuỗi {@code yyyy-MM-dd}; {@code null} nếu kỳ lưu trú không có ngày nào trong tuần sau
     */
    public String getNextWeekDate() {   // Getter ${plan.nextWeekDate} (kiểu cũ)
        LocalDate weekEnd = date.with(DayOfWeek.SUNDAY);   // Chủ Nhật của tuần chứa ngày đang chọn
        // Kỳ ở còn sau tuần này thì trả thứ Hai tuần sau, không thì null
        return stay.getCheckOutDate().isAfter(weekEnd) ? weekEnd.plusDays(1).toString() : null;
    }

    /** Thứ Hai của tuần đang hiện trên thanh chọn ngày ({@code yyyy-MM-dd}). */
    public String getWeekStart() { return weekStart.toString(); }   // Getter ${plan.weekStart}

    /** Năm của Chủ Nhật cuối tuần đang hiện (tuần vắt qua năm mới thì lấy năm mới). */
    public int getWeekYear() { return weekStart.plusDays(6).getYear(); }   // Getter ${plan.weekYear}

    /** Thứ Hai của tuần trước — luôn có, khách lật từng tuần theo lịch Dương. */
    // Getter ${plan.prevWeekStart}: href nút "Tuần trước" (_guest-days.jspf dòng 46)
    public String getPrevWeekStart() { return weekStart.minusWeeks(1).toString(); }

    /** Thứ Hai của tuần sau — luôn có. */
    // Getter ${plan.nextWeekStart}: href nút "Tuần sau" (_guest-days.jspf dòng 59)
    public String getNextWeekStart() { return weekStart.plusWeeks(1).toString(); }

    /** Thứ Hai của tuần chứa hôm nay (nút "Tuần này"). */
    // Getter ${plan.thisWeekStart}: href nút "Tuần này" (_guest-days.jspf dòng 32)
    public String getThisWeekStart() { return today.with(DayOfWeek.MONDAY).toString(); }

    /** Thứ Hai của tuần chứa ngày đang chọn (nút "Về tuần của kỳ nghỉ"). */
    // Getter ${plan.selectedWeekStart}
    public String getSelectedWeekStart() { return date.with(DayOfWeek.MONDAY).toString(); }

    /** Tuần đang hiện có phải tuần chứa hôm nay. */
    // Getter ${plan.currentWeek}: đang ở tuần này thì ẩn nút "Tuần này" (_guest-days.jspf dòng 23)
    public boolean isCurrentWeek() { return weekStart.equals(today.with(DayOfWeek.MONDAY)); }

    /** Tuần đang hiện có ít nhất một ngày thuộc kỳ lưu trú. */
    public boolean isWeekInStay() {   // Getter ${plan.weekInStay}: tuần đang xem có ngày nào trong kỳ ở không
        for (DayTab day : days) {   // Duyệt 7 ô ngày
            if (day.isInStay()) {   // Có một ngày trong kỳ ở thì…
                return true;   // …trả true
            }
        }
        return false;   // Không có ngày nào
    }

    public List<MealSection> getMeals() { return meals; }   // Getter ${plan.meals}: 3 bữa
    public List<ExtraFbOrderResponse> getExtras() { return extras; }   // Getter ${plan.extras}: các đơn gọi thêm
    public int getExtraItemCount() {   // Getter ${plan.extraItemCount}: tổng số món gọi thêm
        int count = 0;   // Biến đếm
        for (ExtraFbOrderResponse extra : extras) {   // Duyệt từng đơn gọi thêm
            for (OrderLineDto line : extra.getLines()) {   // Duyệt từng dòng món trong đơn
                count += line.getQuantity();   // Cộng số lượng
            }
        }
        return count;   // Trả tổng
    }
    public String getExtrasTotalLabel() { return extrasTotalLabel; }   // Getter ${plan.extrasTotalLabel}
    // Getter: tổng suất trong gói; > 0 thì PreselectMealServlet dòng 305 chuyển sang trang xác nhận
    public int getPackageServings() { return packageServings; }
    public boolean isProfileComplete() { return isProfileComplete; }   // Getter ${plan.profileComplete}
    public int getRemovedCount() { return removedCount; }   // Getter ${plan.removedCount}
    // Getter ${plan.anyEditable}: còn bữa nào sửa được không (bật/tắt nút Xác nhận dòng 291 và nút Sửa món trong
    //   ngày)
    public boolean isAnyEditable() {
        for (MealSection meal : meals) {   // Duyệt 3 bữa
            if (meal.isEditable()) {   // Có một bữa còn sửa được (MealSection.isEditable dòng 112) thì…
                return true;   // …trả true
            }
        }
        return false;   // Không bữa nào sửa được
    }
}
