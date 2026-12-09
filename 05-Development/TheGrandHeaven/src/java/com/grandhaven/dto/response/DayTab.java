package com.grandhaven.dto.response;

/**
 * DayTab — Một ô ngày trên thanh chọn ngày (Figma 24). Thanh luôn hiện đủ 7 ngày của tuần (Thứ Hai → Chủ Nhật);
 * ngày ngoài kỳ lưu trú vẫn hiện nhưng không chọn được.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class DayTab {

    private final String isoDate;
    private final String dayOfWeek;
    private final int dayOfMonth;
    private final boolean isSelected;
    private final boolean isInStay;
    private final boolean isToday;
    private final boolean isOrdered;
    private final boolean isCheckOut;

    public DayTab(String isoDate, String dayOfWeek, int dayOfMonth, boolean selected) {
        this(isoDate, dayOfWeek, dayOfMonth, selected, true, false);
    }

    /**
     * Ô ngày đầy đủ.
     *
     * @param inStay {@code true} nếu ngày nằm trong kỳ lưu trú (chọn được bữa)
     * @param today  {@code true} nếu là hôm nay theo đồng hồ của hệ thống
     */
    public DayTab(String isoDate, String dayOfWeek, int dayOfMonth, boolean selected, boolean inStay, boolean today) {
        this(isoDate, dayOfWeek, dayOfMonth, selected, inStay, today, false);
    }

    /**
     * Ô ngày kèm cờ "đã xác nhận món" (có ít nhất một bữa trong gói chưa huỷ).
     *
     * @param ordered {@code true} nếu khách đã xác nhận món cho ngày này
     */
    public DayTab(String isoDate, String dayOfWeek, int dayOfMonth, boolean selected, boolean inStay, boolean today,
                  boolean ordered) {
        this(isoDate, dayOfWeek, dayOfMonth, selected, inStay, today, ordered, false);
    }

    /**
     * Ô ngày kèm cờ "ngày trả phòng" (ngày check-out: hiện nhãn Trả phòng, không chọn món).
     *
     * @param checkOut {@code true} nếu là ngày check-out của kỳ lưu trú
     */
    public DayTab(String isoDate, String dayOfWeek, int dayOfMonth, boolean selected, boolean inStay, boolean today,
                  boolean ordered, boolean checkOut) {
        this.isoDate = isoDate;
        this.dayOfWeek = dayOfWeek;
        this.dayOfMonth = dayOfMonth;
        this.isSelected = selected;
        this.isInStay = inStay;
        this.isToday = today;
        this.isOrdered = ordered;
        this.isCheckOut = checkOut;
    }

    public String getIsoDate() { return isoDate; }
    public String getDayOfWeek() { return dayOfWeek; }
    public int getDayOfMonth() { return dayOfMonth; }
    public boolean isSelected() { return isSelected; }
    public boolean isInStay() { return isInStay; }
    public boolean isToday() { return isToday; }
    public boolean isOrdered() { return isOrdered; }
    public boolean isCheckOut() { return isCheckOut; }
}
