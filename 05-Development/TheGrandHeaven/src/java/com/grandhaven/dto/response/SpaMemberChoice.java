package com.grandhaven.dto.response;

/**
 * SpaMemberChoice — một thẻ ở bước "Ai sẽ dùng liệu trình này?" khi phòng có từ hai người trở lên (người đặt phòng +
 * các thành viên đã gắn phòng).
 *
 * <p>Người dùng có thể là tài khoản trong phòng hoặc khách lưu trú chỉ có tên (bản khai lưu trú, không đăng nhập).
 * Chỉ gồm thông tin để chọn đúng người: tên, có phải người đặt phòng không, có phải chính khách đang đăng nhập
 * không, số buổi spa sắp tới của người đó trong phòng này và cờ {@code healthProfileMissing}. Cờ này chỉ cho biết
 * "chưa có hồ sơ sức khoẻ thể chất được chia sẻ" để cảnh báo mềm — KHÔNG kèm bất kỳ nội dung sức khoẻ nào (BR-03).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      BR-03
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl.listMembers() → [SpaMemberChoice] → SpaMemberSelectServlet → spa-members.jsp
 *   ScheduleSpaSessionServlet.showSlots() → [SpaMemberChoice] → spa-time-slot.jsp (thanh "Đặt cho …")
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaMemberChoice {


    private final int key;
    private final String fullName;
    private final boolean booker;
    private final boolean self;
    private final boolean healthProfileMissing;
    private final int upcomingCount;

    /**
     * @param key khoá người dùng liệu trình ({@link com.grandhaven.spa.support.RecipientKey}): dương = tài khoản
     *            ({@code guest_profile_id}), âm = khách chỉ có bản khai lưu trú
     */
    public SpaMemberChoice(int key, String fullName, boolean booker, boolean self,
            boolean healthProfileMissing, int upcomingCount) {
        this.key = key;
        this.fullName = fullName;
        this.booker = booker;
        this.self = self;
        this.healthProfileMissing = healthProfileMissing;
        this.upcomingCount = upcomingCount;
    }

    /** Khoá người dùng liệu trình — giá trị gửi lại trong tham số {@code member}. */
    public int getKey() { return key; }
    /** Có tài khoản trong phòng (người đặt phòng / thành viên); {@code false} = khách chỉ có tên trong bản khai. */
    public boolean isAccount() { return key > 0; }
    public String getFullName() { return fullName; }
    /** Người đặt phòng (không phải thành viên được gắn thêm). */
    public boolean isBooker() { return booker; }
    /** Chính khách đang đăng nhập. */
    public boolean isSelf() { return self; }
    /** Chưa có hồ sơ sức khoẻ thể chất đã đồng ý chia sẻ — chỉ để cảnh báo mềm, vẫn đặt được. */
    public boolean isHealthProfileMissing() { return healthProfileMissing; }
    /** Số buổi spa sắp tới của người này trong phòng đang chọn. */
    public int getUpcomingCount() { return upcomingCount; }
}
