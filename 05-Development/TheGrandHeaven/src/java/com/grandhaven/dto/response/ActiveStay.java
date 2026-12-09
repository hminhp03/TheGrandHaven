package com.grandhaven.dto.response;   // Gói chứa các DTO trả dữ liệu ra màn hình

import com.grandhaven.constant.MealTime;   // Enum bữa: BREAKFAST, LUNCH, DINNER
import com.grandhaven.util.MealPlanUtil;   // Tiện ích đọc gói ăn của villa
import java.time.LocalDate;   // Kiểu ngày
import java.time.temporal.ChronoUnit;   // Đơn vị tính khoảng cách ngày
import java.util.ArrayList;   // Danh sách động
import java.util.List;   // Kiểu danh sách

/**
 * ActiveStay — Phòng đang lưu trú (Checked-In) của tài khoản: người đặt phòng hoặc thành viên đã gắn.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      BR-07
 * <p>Actor:   Guest
 *
 * <p>Module 2 sở hữu dữ liệu; Module 4 đọc qua {@code RoomBookingDao.findActiveStayForGuest()}.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class ActiveStay {   // DTO một villa khách đang ở; đọc từ DB ở RoomBookingDaoImpl.java dòng 202

    private final int roomBookingId;   // Mã lượt đặt phòng (room_booking.room_booking_id) = giá trị ô ẩn stay
    private final int bookingId;   // Mã đơn đặt phòng (booking_id)
    private final String villaNumber;   // Số villa hiển thị
    private final LocalDate checkInDate;   // Ngày nhận phòng
    private final LocalDate checkOutDate;   // Ngày trả phòng
    private final String includedMealPlan;   // Mã gói ăn kèm (vd. FULL_BOARD, LUNCH_OR_DINNER)
    private final String packageName;   // Tên gói hiển thị
    private final int guestCount;   // Số khách = số suất tối đa mỗi bữa

    // Hàm tạo, gọi ở RoomBookingDaoImpl.java dòng 214
    public ActiveStay(int roomBookingId, int bookingId, String villaNumber, LocalDate checkInDate,
                      LocalDate checkOutDate, String includedMealPlan, String packageName, int guestCount) {
        this.roomBookingId = roomBookingId;   // Lưu mã lượt đặt phòng
        this.bookingId = bookingId;   // Lưu mã đơn đặt phòng
        this.villaNumber = villaNumber;   // Lưu số villa
        this.checkInDate = checkInDate;   // Lưu ngày nhận
        this.checkOutDate = checkOutDate;   // Lưu ngày trả
        this.includedMealPlan = includedMealPlan;   // Lưu mã gói ăn
        this.packageName = packageName;   // Lưu tên gói
        this.guestCount = Math.max(1, guestCount);   // Lưu số khách, tối thiểu 1
    }

    /**
     * Ngày đặt món hợp lệ: từ ngày check-in tới ngày trước ngày check-out.
     * Ngày check-out là ngày khách trả phòng (đêm cuối là hôm trước), nên không còn bữa để đặt.
     * Ví dụ đặt 30/12 – 12/1: chọn món được từ 30/12 tới 11/1.
     */
    public boolean covers(LocalDate date) {   // Ngày date có đặt món được không (dùng ở Service khi lưu, lỗi M4-015)
        // Không null, không trước ngày nhận, không sau ngày cuối còn bữa
        return date != null && !date.isBefore(checkInDate) && !date.isAfter(getLastMealDate());
    }

    /** Ngày cuối còn đặt món được = ngày trước ngày check-out (ít nhất là ngày check-in). */
    public LocalDate getLastMealDate() {   // Ngày cuối còn đặt món
        // Trả phòng sau nhận phòng thì là ngày trước ngày trả, không thì ngày nhận
        return checkOutDate.isAfter(checkInDate) ? checkOutDate.minusDays(1) : checkInDate;
    }

    /** {@code true} nếu {@code date} là ngày trả phòng (không đặt món). */
    public boolean isCheckOutDay(LocalDate date) {   // Ngày date có phải ngày trả phòng không
        // Đúng ngày trả và kỳ ở dài hơn 0 đêm
        return date != null && date.equals(checkOutDate) && checkOutDate.isAfter(checkInDate);
    }

    // Getter ${plan.stay.roomBookingId}: in vào ô ẩn stay (meal-selection.jsp dòng 96)
    public int getRoomBookingId() { return roomBookingId; }
    public int getBookingId() { return bookingId; }   // Getter mã đơn đặt phòng
    public String getVillaNumber() { return villaNumber; }   // Getter số villa
    public LocalDate getCheckInDate() { return checkInDate; }   // Getter ngày nhận phòng
    public LocalDate getCheckOutDate() { return checkOutDate; }   // Getter ngày trả phòng
    public String getIncludedMealPlan() { return includedMealPlan; }   // Getter mã gói ăn

    /** Gói cho chọn bữa trưa HOẶC bữa tối mỗi ngày (một trong hai). */
    // Gói trưa-hoặc-tối không (dùng cho luật M4-014)
    public boolean isLunchOrDinner() { return com.grandhaven.util.MealPlanUtil.isLunchOrDinner(includedMealPlan); }
    public String getPackageName() { return packageName; }   // Getter tên gói
    // Getter ${plan.stay.guestCount}: max của ô số suất (meal-selection.jsp dòng 204)
    public int getGuestCount() { return guestCount; }
    // Số đêm = số ngày giữa nhận và trả
    public long getNights() { return ChronoUnit.DAYS.between(checkInDate, checkOutDate); }

    /**
     * Các bữa có trong gói, để màn Chọn phòng ghi ngắn gọn: BREAKFAST, LUNCH, DINNER
     * hoặc LUNCH_OR_DINNER (gói chọn trưa hoặc tối mỗi ngày).
     *
     * @return danh sách khoá bữa theo thứ tự trong ngày; rỗng nếu gói không có bữa cố định
     */
    public List<String> getMealKeys() {   // Danh sách khoá bữa trong gói, hiện trên màn Chọn phòng (stay-selection.jsp)
        MealPlanUtil plan = new MealPlanUtil();   // Tiện ích đọc gói
        List<String> keys = new ArrayList<>();   // Danh sách kết quả
        boolean either = isLunchOrDinner();   // Gói trưa-hoặc-tối?
        for (MealTime mealTime : MealTime.values()) {   // Duyệt Sáng, Trưa, Tối
            if (!plan.includes(includedMealPlan, mealTime)) {   // Bữa không có trong gói thì…
                continue;   // …bỏ qua
            }
            if (either && mealTime == MealTime.LUNCH) {   // Gói trưa-hoặc-tối: thay LUNCH bằng LUNCH_OR_DINNER
                keys.add("LUNCH_OR_DINNER");   // Thêm khoá gộp
            } else if (!(either && mealTime == MealTime.DINNER)) {   // Bữa khác (bỏ DINNER nếu là gói trưa-hoặc-tối)
                keys.add(mealTime.name());   // Thêm tên bữa
            }
        }
        return keys;   // Trả danh sách
    }
}
