// Gói chứa lớp này: com.grandhaven.util (các lớp tiện ích dùng chung).
package com.grandhaven.util;

// Enum MealTime: BREAKFAST / LUNCH / DINNER — dùng làm khoá của map giờ phục vụ serveTimes.
import com.grandhaven.constant.MealTime;
// LocalDate: ngày phục vụ (date) truyền vào cutoffAt(), isOpen(), lockAt(), canChange().
import java.time.LocalDate;
// LocalDateTime: thời điểm cụ thể (now, orderedAt, cutoffAt, windowEnd).
import java.time.LocalDateTime;
// LocalTime: giờ phục vụ trong ngày (07:00, 12:00, 18:30).
import java.time.LocalTime;
// Lỗi ném ra khi chuỗi giờ trong web.xml sai định dạng HH:mm (dùng trong readTime()).
import java.time.format.DateTimeParseException;
// EnumMap: map tối ưu cho khoá là enum — lưu MealTime → LocalTime.
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
// Function<String,String>: hàm tra tham số, thường là ServletContext::getInitParameter (truyền vào fromConfig()).
import java.util.function.Function;

/**
 * KitchenCutoffUtil — Giờ phục vụ từng bữa và thời điểm chốt nhận đơn của bếp.
 *
 * <p>Layer:   Utility (cấu hình, không JDBC, không Servlet API)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16 (AF16-1 sửa món, EF16-2 quá giờ)
 * <p>BR:      Không có (ADR-M4-003)
 * <p>Actor:   Guest
 *
 * <p>Cấu hình đọc từ {@code web.xml} (context-param), Controller truyền vào:
 * <pre>
 *   KitchenCutoffUtil policy =
 *           KitchenCutoffUtil.fromConfig(getServletContext()::getInitParameter);
 * </pre>
 * <ul>
 *   <li>{@value #PARAM_BREAKFAST} — mặc định 07:00
 *   <li>{@value #PARAM_LUNCH} — mặc định 12:00
 *   <li>{@value #PARAM_DINNER} — mặc định 18:30
 *   <li>{@value #PARAM_CUTOFF_MINUTES} — mặc định 120
 * </ul>
 * Thiếu tham số → dùng mặc định. Sai định dạng → {@link IllegalStateException} ngay khi khởi tạo.
 *
 * <p>Biên: đúng thời điểm cutoff là ĐÃ ĐÓNG (so sánh {@code <}, không phải {@code <=}).
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   web.xml context-param → KitchenCutoffUtil.fromConfig() → MealOrderServiceImpl.saveSelection()
 *     → isOpen() = false → BusinessException M4-002
 * </pre>
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// final class: không cho kế thừa; mỗi đối tượng là một "chính sách giờ chốt" bất biến.
public final class KitchenCutoffUtil {

    // Tên context-param trong web.xml chứa giờ phục vụ bữa sáng → readTime() đọc theo tên này.
    public static final String PARAM_BREAKFAST = "fnb.serve.breakfast";
    // Tên context-param giờ phục vụ bữa trưa.
    public static final String PARAM_LUNCH = "fnb.serve.lunch";
    // Tên context-param giờ phục vụ bữa tối.
    public static final String PARAM_DINNER = "fnb.serve.dinner";
    // Tên context-param số phút chốt đơn trước giờ phục vụ.
    public static final String PARAM_CUTOFF_MINUTES = "fnb.cutoff.minutes";

    // Giờ sáng mặc định 07:00 — dùng khi web.xml không khai báo PARAM_BREAKFAST.
    public static final LocalTime DEFAULT_BREAKFAST = LocalTime.of(7, 0);
    // Giờ trưa mặc định 12:00.
    public static final LocalTime DEFAULT_LUNCH = LocalTime.of(12, 0);
    // Giờ tối mặc định 18:30.
    public static final LocalTime DEFAULT_DINNER = LocalTime.of(18, 30);
    // Mặc định chốt đơn trước 120 phút → sáng chốt 05:00, trưa 10:00, tối 16:30.
    public static final int DEFAULT_CUTOFF_MINUTES = 120;
    /** Số phút khách còn được chỉnh sửa / huỷ đơn kể từ lúc đặt; {@code 0} = không giới hạn (chỉ còn giờ chốt). */
    // Tên context-param số phút khách được sửa / huỷ đơn sau khi đặt.
    public static final String PARAM_CHANGE_WINDOW_MINUTES = "fnb.change.window.minutes";
    // Mặc định 5 phút (quá 5 phút → M4-017 CHANGE_WINDOW_PASSED).
    public static final int DEFAULT_CHANGE_WINDOW_MINUTES = 5;

    // Biến thành viên: map bữa → giờ phục vụ; gán 1 lần trong constructor, đọc ở serveTime().
    private final Map<MealTime, LocalTime> serveTimes;
    // Biến thành viên: số phút chốt trước giờ phục vụ; dùng trong cutoffAt().
    private final int cutoffMinutes;
    // Biến thành viên: số phút được sửa / huỷ; dùng trong lockAt().
    private final int changeWindowMinutes;

    /**
     * Tạo policy với giờ phục vụ và số phút chốt đơn cụ thể.
     *
     * @param breakfast     giờ phục vụ bữa sáng
     * @param lunch         giờ phục vụ bữa trưa
     * @param dinner        giờ phục vụ bữa tối
     * @param cutoffMinutes số phút chốt đơn trước giờ phục vụ, phải {@code >= 0}
     * @throws NullPointerException     nếu giờ phục vụ null
     * @throws IllegalArgumentException nếu {@code cutoffMinutes < 0}
     */
    // Constructor 4 tham số: nhận giờ 3 bữa + số phút chốt; cửa sổ sửa đơn lấy mặc định.
    public KitchenCutoffUtil(LocalTime breakfast, LocalTime lunch, LocalTime dinner,
                               int cutoffMinutes) {
        // Gọi constructor 5 tham số bên dưới, truyền thêm DEFAULT_CHANGE_WINDOW_MINUTES (5).
        this(breakfast, lunch, dinner, cutoffMinutes, DEFAULT_CHANGE_WINDOW_MINUTES);
    }

    /**
     * Như trên, kèm số phút khách được chỉnh sửa / huỷ kể từ lúc đặt đơn.
     *
     * @param changeWindowMinutes số phút được chỉnh sửa sau khi đặt, {@code 0} = không giới hạn; phải {@code >= 0}
     * @throws IllegalArgumentException nếu {@code cutoffMinutes < 0} hoặc {@code changeWindowMinutes < 0}
     */
    // Constructor đầy đủ: kiểm tra tham số rồi gán vào biến thành viên.
    public KitchenCutoffUtil(LocalTime breakfast, LocalTime lunch, LocalTime dinner,
                               int cutoffMinutes, int changeWindowMinutes) {
        // Kiểm tra changeWindowMinutes không âm.
        if (changeWindowMinutes < 0) {
            // Âm → ném IllegalArgumentException kèm giá trị sai (người gọi thấy ngay lỗi cấu hình).
            throw new IllegalArgumentException(
                    "fnb.change.window.minutes phải >= 0, nhận: " + changeWindowMinutes);
        }
        // Gán tham số changeWindowMinutes vào biến thành viên this.changeWindowMinutes.
        this.changeWindowMinutes = changeWindowMinutes;
        // Kiểm tra cutoffMinutes không âm.
        if (cutoffMinutes < 0) {
            // Âm → ném IllegalArgumentException.
            throw new IllegalArgumentException(
                    "fnb.cutoff.minutes phải >= 0, nhận: " + cutoffMinutes);
        }
        // Tạo map tạm times (MealTime → LocalTime) bằng EnumMap.
        Map<MealTime, LocalTime> times = new EnumMap<>(MealTime.class);
        // Đưa giờ sáng vào map; requireNonNull ném lỗi nếu breakfast = null.
        times.put(MealTime.BREAKFAST, Objects.requireNonNull(breakfast, "breakfast"));
        // Đưa giờ trưa vào map (không cho null).
        times.put(MealTime.LUNCH, Objects.requireNonNull(lunch, "lunch"));
        // Đưa giờ tối vào map (không cho null).
        times.put(MealTime.DINNER, Objects.requireNonNull(dinner, "dinner"));
        // Gán map times vào biến thành viên serveTimes.
        this.serveTimes = times;
        // Gán tham số cutoffMinutes vào biến thành viên this.cutoffMinutes.
        this.cutoffMinutes = cutoffMinutes;
    }

    /** Cấu hình mặc định 07:00 / 12:00 / 18:30, chốt trước 120 phút. */
    // Hàm tạo nhanh chính sách mặc định — dùng trong test (FnbScenario) và khi không có web.xml.
    public static KitchenCutoffUtil defaults() {
        // Trả đối tượng mới với 07:00 / 12:00 / 18:30 và chốt 120 phút.
        return new KitchenCutoffUtil(DEFAULT_BREAKFAST, DEFAULT_LUNCH, DEFAULT_DINNER,
                DEFAULT_CUTOFF_MINUTES);
    }

    /**
     * ADR-M4-003 — Đọc cấu hình qua hàm tra cứu tham số (thường là
     * {@code ServletContext::getInitParameter}).
     *
     * @param lookup hàm trả giá trị tham số, hoặc {@code null} nếu thiếu
     * @return policy đã cấu hình
     * @throws IllegalStateException nếu một tham số có mặt nhưng sai định dạng
     */
    // Đọc cấu hình từ web.xml: lookup(tên) trả chuỗi giá trị hoặc null.
    public static KitchenCutoffUtil fromConfig(Function<String, String> lookup) {
        // Không cho lookup null (ném NullPointerException tên "lookup").
        Objects.requireNonNull(lookup, "lookup");
        // Tạo đối tượng mới từ 5 giá trị đọc được:
        return new KitchenCutoffUtil(
                // giờ sáng = readTime(lookup, "fnb.serve.breakfast", 07:00),
                readTime(lookup, PARAM_BREAKFAST, DEFAULT_BREAKFAST),
                // giờ trưa = readTime(lookup, "fnb.serve.lunch", 12:00),
                readTime(lookup, PARAM_LUNCH, DEFAULT_LUNCH),
                // giờ tối = readTime(lookup, "fnb.serve.dinner", 18:30),
                readTime(lookup, PARAM_DINNER, DEFAULT_DINNER),
                // số phút chốt = readMinutes(lookup, "fnb.cutoff.minutes", 120),
                readMinutes(lookup, PARAM_CUTOFF_MINUTES, DEFAULT_CUTOFF_MINUTES),
                // số phút được sửa = readMinutes(lookup, "fnb.change.window.minutes", 5).
                readMinutes(lookup, PARAM_CHANGE_WINDOW_MINUTES, DEFAULT_CHANGE_WINDOW_MINUTES));
    }

    /**
     * Giờ phục vụ của 1 bữa.
     *
     * @param mealTime bữa ăn
     * @return giờ phục vụ đã cấu hình
     */
    // Trả giờ phục vụ của một bữa (vd. LUNCH → 12:00); dùng cho cutoffAt() và hiển thị giờ trên trang.
    public LocalTime serveTime(MealTime mealTime) {
        // Lấy từ map serveTimes theo khoá mealTime (không cho mealTime null).
        return serveTimes.get(Objects.requireNonNull(mealTime, "mealTime"));
    }

    /** Số phút chốt đơn trước giờ phục vụ. */
    // Getter số phút chốt đơn.
    public int cutoffMinutes() {
        // Trả biến thành viên cutoffMinutes.
        return cutoffMinutes;
    }

    /**
     * Thời điểm bếp ngừng nhận / sửa / huỷ đơn cho {@code (date, mealTime)}.
     *
     * @param date     ngày phục vụ
     * @param mealTime bữa ăn
     * @return {@code date + serveTime(mealTime) − cutoffMinutes}
     */
    // Tính thời điểm chốt đơn của (ngày, bữa) — MealOrderServiceImpl.buildSection() gọi để hiện "đặt trước …".
    public LocalDateTime cutoffAt(LocalDate date, MealTime mealTime) {
        // Không cho date null.
        Objects.requireNonNull(date, "date");
        // date + giờ phục vụ → LocalDateTime, rồi trừ cutoffMinutes. Vd 21/10 + 12:00 − 120' = 21/10 10:00.
        return date.atTime(serveTime(mealTime)).minusMinutes(cutoffMinutes);
    }

    /**
     * AF16-1 / EF16-2 — Bếp còn nhận đơn cho {@code (date, mealTime)} tại thời điểm {@code now}?
     *
     * @param date     ngày phục vụ
     * @param mealTime bữa ăn
     * @param now      thời điểm hiện tại (truyền từ {@code Clock} để test được)
     * @return {@code true} khi {@code now < cutoffAt(date, mealTime)};
     *         đúng thời điểm cutoff → {@code false}
     */
    // Bếp còn nhận đơn không? Service gọi trước khi lưu / huỷ; false → M4-002 CUTOFF_PASSED.
    public boolean isOpen(LocalDate date, MealTime mealTime, LocalDateTime now) {
        // Không cho now null (now lấy từ Clock của Service để test được).
        Objects.requireNonNull(now, "now");
        // true khi now TRƯỚC thời điểm chốt; đúng bằng giờ chốt là đã đóng (isBefore là phép <).
        return now.isBefore(cutoffAt(date, mealTime));
    }

    /** Số phút khách được chỉnh sửa / huỷ đơn kể từ lúc đặt ({@code 0} = không giới hạn). */
    // Getter số phút được sửa / huỷ đơn.
    public int changeWindowMinutes() {
        // Trả biến thành viên changeWindowMinutes.
        return changeWindowMinutes;
    }

    /**
     * Thời điểm một đơn đã đặt bị khoá: sớm hơn giữa "lúc đặt + changeWindowMinutes" và giờ chốt của bữa.
     * Ví dụ đặt lúc 15:40 → khoá lúc 15:45.
     *
     * @param date      ngày phục vụ
     * @param mealTime  bữa ăn
     * @param orderedAt lúc khách đặt đơn; {@code null} (đơn cũ chưa có cột ordered_at) → chỉ còn giờ chốt
     * @return thời điểm khách hết được chỉnh sửa / huỷ
     */
    // Tính thời điểm đơn bị khoá: sớm hơn giữa (lúc đặt + 5') và giờ chốt.
    public LocalDateTime lockAt(LocalDate date, MealTime mealTime, LocalDateTime orderedAt) {
        // Biến cutoffAt = thời điểm chốt của bữa (gọi hàm cutoffAt ở trên).
        LocalDateTime cutoffAt = cutoffAt(date, mealTime);
        // Đơn cũ không có ordered_at, hoặc cấu hình 0 = không giới hạn →
        if (orderedAt == null || changeWindowMinutes == 0) {
            // chỉ còn giờ chốt làm mốc khoá.
            return cutoffAt;
        }
        // windowEnd = lúc đặt + changeWindowMinutes (vd đặt 15:40 → 15:45).
        LocalDateTime windowEnd = orderedAt.plusMinutes(changeWindowMinutes);
        // Trả mốc nào đến trước: windowEnd hay cutoffAt.
        return windowEnd.isBefore(cutoffAt) ? windowEnd : cutoffAt;
    }

    /**
     * Khách còn được chỉnh sửa / huỷ đơn đã đặt tại {@code now}? Đúng thời điểm khoá là ĐÃ khoá (so sánh {@code <}).
     *
     * @param date      ngày phục vụ
     * @param mealTime  bữa ăn
     * @param orderedAt lúc đặt đơn (có thể {@code null})
     * @param now       thời điểm hiện tại
     * @return {@code true} khi {@code now < lockAt(date, mealTime, orderedAt)}
     */
    // Khách còn được sửa / huỷ đơn không? cancelInTx() gọi; false → M4-017.
    public boolean canChange(LocalDate date, MealTime mealTime, LocalDateTime orderedAt, LocalDateTime now) {
        // Không cho now null.
        Objects.requireNonNull(now, "now");
        // true khi now trước lockAt(...) (đúng bằng mốc khoá là đã khoá).
        return now.isBefore(lockAt(date, mealTime, orderedAt));
    }

    // Đọc một tham số giờ từ web.xml; thiếu thì dùng fallback.
    private static LocalTime readTime(Function<String, String> lookup, String name,
                                      LocalTime fallback) {
        // raw = chuỗi giá trị của tham số name (vd "12:00"), hoặc null nếu thiếu.
        String raw = lookup.apply(name);
        // Thiếu hoặc rỗng →
        if (raw == null || raw.isBlank()) {
            // trả giờ mặc định fallback.
            return fallback;
        }
        try {
            // Bỏ khoảng trắng rồi đổi chuỗi "HH:mm" thành LocalTime và trả về.
            return LocalTime.parse(raw.trim());
        // Chuỗi sai định dạng (vd "12h") →
        } catch (DateTimeParseException e) {
            // ném IllegalStateException ghi rõ tên tham số và giá trị sai (ứng dụng báo lỗi lúc khởi động).
            throw new IllegalStateException(
                    "Tham số " + name + " sai định dạng HH:mm: " + raw, e);
        }
    }

    // Đọc một tham số số phút từ web.xml; thiếu thì dùng fallback.
    private static int readMinutes(Function<String, String> lookup, String name, int fallback) {
        // raw = chuỗi giá trị của tham số name, hoặc null.
        String raw = lookup.apply(name);
        // Thiếu hoặc rỗng →
        if (raw == null || raw.isBlank()) {
            // trả số phút mặc định fallback.
            return fallback;
        }
        try {
            // Đổi chuỗi thành số nguyên value.
            int value = Integer.parseInt(raw.trim());
            // Số âm không hợp lệ →
            if (value < 0) {
                // ném IllegalStateException.
                throw new IllegalStateException("Tham số " + name + " phải >= 0: " + raw);
            }
            // Trả số phút đọc được.
            return value;
        // Không phải số (vd "abc") →
        } catch (NumberFormatException e) {
            // ném IllegalStateException kèm lỗi gốc e.
            throw new IllegalStateException(
                    "Tham số " + name + " không phải số nguyên: " + raw, e);
        }
    }
}
