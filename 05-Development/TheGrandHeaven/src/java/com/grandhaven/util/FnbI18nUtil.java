package com.grandhaven.util;   // Gói chứa các lớp tiện ích

import com.grandhaven.dto.response.ActiveStay;   // DTO villa (dùng cho stayRange)
import com.grandhaven.dto.response.MenuChoice;   // DTO món (dùng cho cảnh báo)
import java.text.MessageFormat;   // Ghép tham số {0},{1} vào câu
import java.time.LocalDate;   // Kiểu ngày
import java.time.LocalDateTime;   // Kiểu ngày giờ
import java.time.LocalTime;   // Kiểu giờ
import java.time.format.DateTimeFormatter;   // Bộ định dạng ngày giờ
import java.util.ArrayList;   // Danh sách động
import java.util.List;   // Kiểu danh sách
import java.util.Locale;   // Ngôn ngữ / vùng
import java.util.Map;   // Bảng tra khoá → giá trị
import java.util.MissingResourceException;   // Lỗi thiếu khoá trong file .properties
import java.util.ResourceBundle;   // Đọc file .properties theo ngôn ngữ

/**
 * FnbI18nUtil — Hiển thị song ngữ EN / VI cho các màn khách của Module 4.
 *
 * <p>Layer:   Util (View helper, không truy cập DB)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>Câu tĩnh nằm trong {@code com/grandhaven/i18n/fnb_en.properties} và {@code fnb_vi.properties}
 * (JSP đọc bằng {@code fmt:message}). Lớp này lo phần JSTL không làm được với {@code java.time}:
 * ngày, giờ, tên bữa, trạng thái đơn, thành phần dị ứng — gọi từ JSP qua {@code /WEB-INF/fnb.tld}
 * (prefix {@code gh}) và từ Servlet cho câu thông báo.
 *
 * <p>Tên món và mô tả trong DB là tiếng Anh; bản tiếng Việt nằm trong {@code fnb_vi.properties}
 * với khoá {@code dish.<slug>} và {@code dish.<slug>.desc} (slug lấy từ tên tiếng Anh). Món chưa có
 * bản dịch thì giữ nguyên chữ trong DB.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.4
 */
public final class FnbI18nUtil {   // Lớp tiện ích song ngữ; JSP gọi qua thẻ gh: (khai báo trong WEB-INF/fnb.tld)

    public static final String EN = "en";   // Mã tiếng Anh
    public static final String VI = "vi";   // Mã tiếng Việt
    // Tên bộ chữ: com/grandhaven/i18n/fnb_en.properties và fnb_vi.properties
    public static final String BUNDLE = "com.grandhaven.i18n.fnb";

    private static final Locale VIETNAMESE = Locale.forLanguageTag("vi-VN");   // Locale tiếng Việt
    private static final ResourceBundle.Control NO_FALLBACK =   // Không tự lùi sang ngôn ngữ của máy khi thiếu file…
            // …chỉ đọc file .properties
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    // Mẫu ngày dài tiếng Anh
    private static final DateTimeFormatter EN_LONG = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.ENGLISH);
    // Mẫu ngày ngắn tiếng Anh
    private static final DateTimeFormatter EN_SHORT = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH);
    // Mẫu thứ viết tắt tiếng Anh (Mon)
    private static final DateTimeFormatter EN_DOW = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
    // Mẫu giờ 12 tiếng tiếng Anh
    private static final DateTimeFormatter EN_TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    // Mẫu tháng viết tắt
    private static final DateTimeFormatter EN_MONTH_SHORT = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
    // Mẫu ngày + tháng
    private static final DateTimeFormatter EN_DAY_MONTH = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
    // Mẫu giờ 24 tiếng tiếng Việt
    private static final DateTimeFormatter VI_TIME = DateTimeFormatter.ofPattern("H:mm");

    /** Thứ trong tuần, Thứ Hai = index 0 (DayOfWeek.getValue() - 1). */
    // Tên thứ đầy đủ tiếng Việt
    private static final String[] VI_DOW_LONG = {"Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật"};
    // Tên thứ viết tắt tiếng Việt
    private static final String[] VI_DOW_SHORT = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};

    private static final Map<String, String> VI_MEAL = Map.of(   // Tên bữa tiếng Việt
            "BREAKFAST", "Bữa sáng", "LUNCH", "Bữa trưa", "DINNER", "Bữa tối");   // …theo mã bữa
    private static final Map<String, String> EN_MEAL = Map.of(   // Tên bữa tiếng Anh
            "BREAKFAST", "Breakfast", "LUNCH", "Lunch", "DINNER", "Dinner");   // …theo mã bữa

    // Tên trạng thái đơn tiếng Việt (khoá là giá trị trong DB, chữ thường)
    private static final Map<String, String> VI_STATUS = Map.of(
            "ordered", "Đã đặt",   // ordered
            "preparing", "Đang chuẩn bị",   // preparing
            "ready for delivery", "Sẵn sàng",   // ready for delivery
            "delivered", "Đã mang tới",   // delivered
            "cancelled", "Đã huỷ",   // cancelled
            "returned", "Khách đã trả lại");   // returned

    private static final Map<String, String> VI_ALLERGEN = Map.ofEntries(   // Tên chất dị ứng tiếng Việt
            Map.entry("peanut", "đậu phộng"), Map.entry("shellfish", "hải sản có vỏ"),   // …
            Map.entry("fish", "cá"), Map.entry("coconut", "dừa"), Map.entry("seeds", "các loại hạt"),   // …
            Map.entry("sesame", "mè"), Map.entry("tree nut", "hạt cây"), Map.entry("wheat", "lúa mì"),   // …
            Map.entry("milk", "sữa"), Map.entry("egg", "trứng"), Map.entry("soy", "đậu nành"),   // …
            Map.entry("garlic", "tỏi"), Map.entry("yeast", "men nở"), Map.entry("gluten", "gluten"),   // …
            Map.entry("mustard", "mù tạt"), Map.entry("celery", "cần tây"));   // …

    private static final Map<String, String> VI_CATEGORY = Map.of(   // Tên nhóm món tiếng Việt
            "breakfast", "Bữa sáng", "garden", "Vườn rau", "reef & fire", "Biển & lửa",   // …
            "beverages", "Đồ uống", "sides", "Món kèm", "sweet", "Tráng miệng");   // …

    private static final Map<String, String> VI_MEAL_PLAN = Map.of(   // Tên gói ăn tiếng Việt
            "full board", "Trọn gói ba bữa", "half board", "Bữa sáng và bữa tối",   // …
            "bed & breakfast", "Kèm bữa sáng", "breakfast", "Kèm bữa sáng", "room only", "Chỉ lưu trú");   // …

    private FnbI18nUtil() {}   // Hàm tạo riêng tư: không cho tạo đối tượng

    /** {@code "vi"} hoặc {@code "en"} (mặc định). */
    public static String normalize(String lang) {   // Chuẩn hoá mã ngôn ngữ
        // Bắt đầu bằng vi → "vi", còn lại "en"
        return lang != null && lang.trim().toLowerCase(Locale.ROOT).startsWith(VI) ? VI : EN;
    }

    /**
     * Locale dùng cho ResourceBundle và MessageFormat.
     *
     * @param lang "vi", "en" hoặc giá trị lạ (coi như "en")
     * @return {@code vi-VN} cho tiếng Việt, {@link Locale#ENGLISH} cho tiếng Anh
     */
    public static Locale locale(String lang) {   // Lấy Locale theo mã ngôn ngữ
        return VI.equals(normalize(lang)) ? VIETNAMESE : Locale.ENGLISH;   // vi → vi-VN, còn lại tiếng Anh
    }

    /** Câu trong bundle theo ngôn ngữ, có thể kèm tham số {0}, {1}…; thiếu khoá thì trả về chính khoá. */
    // Lấy câu theo khoá trong file .properties (vd. text("vi", "flash.saved"))
    public static String text(String lang, String key, Object... args) {
        try {
            // Mở file fnb_vi.properties hoặc fnb_en.properties
            ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE, locale(lang), NO_FALLBACK);
            String pattern = bundle.getString(key);   // Lấy câu theo khoá
            // Có tham số thì ghép vào {0}, {1}…
            return args.length == 0 ? pattern : new MessageFormat(pattern, locale(lang)).format(args);
        } catch (MissingResourceException e) {   // Thiếu khoá thì…
            return key;   // …trả về chính khoá (dễ thấy để bổ sung)
        }
    }

    /** Câu lỗi cho người dùng: tiếng Anh giữ câu chi tiết của Service, tiếng Việt dùng câu theo mã lỗi. */
    // Câu lỗi hiển thị cho khách (servlet gọi khi bắt BusinessException, vd. PreselectMealServlet dòng 338)
    public static String error(String lang, String code, String englishMessage) {
        if (!VI.equals(normalize(lang))) {   // Không phải tiếng Việt thì…
            return englishMessage;   // …dùng câu tiếng Anh chi tiết của Service
        }
        String translated = text(VI, "error." + code);   // Tìm câu tiếng Việt theo mã lỗi: khoá error.M4-0xx
        // Không có bản dịch thì dùng câu tiếng Anh
        return translated.equals("error." + code) ? englishMessage : translated;
    }

    // ------------------------------------------------------------------ EL functions (fnb.tld)

    /** "Sunday 11 October 2026" / "Chủ Nhật, 11 tháng 10, 2026". */
    public static String longDate(LocalDate date, String lang) {   // Thẻ gh:longDate: ngày dài theo ngôn ngữ
        if (date == null) {   // null thì…
            return "";   // …chuỗi rỗng
        }
        if (VI.equals(normalize(lang))) {   // Tiếng Việt:
            return VI_DOW_LONG[date.getDayOfWeek().getValue() - 1] + ", " + date.getDayOfMonth()   // …"Chủ Nhật, 11"…
                    + " tháng " + date.getMonthValue() + ", " + date.getYear();   // …" tháng 10, 2026"
        }
        return date.format(EN_LONG);   // Tiếng Anh
    }

    /** Như {@link #longDate(LocalDate, String)} nhưng nhận chuỗi {@code yyyy-MM-dd} (ô chọn ngày gọi thêm). */
    // Thẻ gh:longDateIso: như trên nhưng nhận chuỗi yyyy-MM-dd
    public static String longDateIso(String isoDate, String lang) {
        if (isoDate == null || isoDate.isBlank()) {   // Rỗng thì…
            return "";   // …trả rỗng
        }
        return longDate(LocalDate.parse(isoDate), lang);   // Đổi chuỗi sang LocalDate rồi định dạng
    }

    /** Ô ngày: "Sun" / "CN" từ chuỗi {@code yyyy-MM-dd}. */
    // Thẻ gh:dayOfWeek: thứ viết tắt cho ô ngày (CN / Sun)
    public static String dayOfWeek(String isoDate, String lang) {
        if (isoDate == null || isoDate.isBlank()) {   // Rỗng thì…
            return "";   // …trả rỗng
        }
        LocalDate date = LocalDate.parse(isoDate);   // Đổi chuỗi sang ngày
        // Tiếng Việt T2..CN, tiếng Anh Mon..Sun
        return VI.equals(normalize(lang)) ? VI_DOW_SHORT[date.getDayOfWeek().getValue() - 1] : date.format(EN_DOW);
    }

    /**
     * Kỳ lưu trú, gọn như nhau ở hai ngôn ngữ (không kèm thứ trong tuần):
     * <ul>
     *   <li>Cùng tháng: "10–15 Oct 2026" / "10–15 tháng 10, 2026"
     *   <li>Khác tháng: "1 Oct – 31 Dec 2026" / "1/10 – 31/12/2026"
     *   <li>Khác năm: "28 Dec 2026 – 3 Jan 2027" / "28/12/2026 – 3/1/2027"
     * </ul>
     */
    // Thẻ gh:stayRange: kỳ lưu trú gọn (_guest-days.jspf)
    public static String stayRange(ActiveStay stay, String lang) {
        if (stay == null) {   // Không có villa thì…
            return "";   // …trả rỗng
        }
        LocalDate in = stay.getCheckInDate();   // Ngày nhận
        LocalDate out = stay.getCheckOutDate();   // Ngày trả
        boolean vi = VI.equals(normalize(lang));   // Tiếng Việt?
        boolean sameYear = in.getYear() == out.getYear();   // Cùng năm?
        boolean sameMonth = sameYear && in.getMonth() == out.getMonth();   // Cùng tháng?
        if (vi) {   // Tiếng Việt:
            if (sameMonth) {   // …cùng tháng
                // …"10–15 tháng 10, 2026"
                return in.getDayOfMonth() + "–" + out.getDayOfMonth() + " tháng " + out.getMonthValue() + ", " + out.getYear();
            }
            // …khác tháng: "1/10" (thêm năm nếu khác năm)
            String from = in.getDayOfMonth() + "/" + in.getMonthValue() + (sameYear ? "" : "/" + in.getYear());
            // …" – 31/12/2026"
            return from + " – " + out.getDayOfMonth() + "/" + out.getMonthValue() + "/" + out.getYear();
        }
        if (sameMonth) {   // Tiếng Anh cùng tháng
            // …"10–15 Oct 2026"
            return in.getDayOfMonth() + "–" + out.getDayOfMonth() + " " + out.format(EN_MONTH_SHORT) + " " + out.getYear();
        }
        // Khác tháng: "1 Oct" (thêm năm nếu khác năm)
        String from = in.format(EN_DAY_MONTH) + (sameYear ? "" : " " + in.getYear());
        return from + " – " + out.format(EN_DAY_MONTH) + " " + out.getYear();   // …" – 31 Dec 2026"
    }

    /** "6:30 PM" / "18:30". */
    public static String time(LocalTime time, String lang) {   // Thẻ gh:time: giờ theo ngôn ngữ
        if (time == null) {   // null thì…
            return "";   // …trả rỗng
        }
        // Tiếng Việt 18:30, tiếng Anh 6:30 PM
        return VI.equals(normalize(lang)) ? time.format(VI_TIME) : time.format(EN_TIME);
    }

    /** Giờ của một thời điểm: "6:30 PM" / "18:30". */
    // Thẻ gh:clock: giờ của một thời điểm (vd. "Đặt lúc 15:40" trên thanh khoá)
    public static String clock(LocalDateTime value, String lang) {
        return value == null ? "" : time(value.toLocalTime(), lang);   // Lấy phần giờ rồi định dạng
    }

    /** "Wed 21 Oct · 4:30 PM" / "T4 21/10 · 16:30". */
    public static String dateTime(LocalDateTime value, String lang) {   // Thẻ gh:dateTime: ngày + giờ theo ngôn ngữ
        if (value == null) {   // null thì…
            return "";   // …trả rỗng
        }
        if (VI.equals(normalize(lang))) {   // Tiếng Việt:
            LocalDate d = value.toLocalDate();   // …lấy phần ngày
            // …"T4 21/10"…
            return VI_DOW_SHORT[d.getDayOfWeek().getValue() - 1] + " " + d.getDayOfMonth() + "/" + d.getMonthValue()
                    + " · " + value.toLocalTime().format(VI_TIME);   // …" · 16:30"
        }
        // Tiếng Anh: "Wed 21 Oct · 4:30 PM"
        return value.toLocalDate().format(EN_SHORT) + " · " + value.toLocalTime().format(EN_TIME);
    }

    /** Tên bữa từ khoá {@code BREAKFAST}/{@code LUNCH}/{@code DINNER}. */
    // Thẻ gh:meal: tên bữa theo ngôn ngữ (BREAKFAST → Bữa sáng)
    public static String meal(String mealKey, String lang) {
        if (mealKey == null) {   // null thì…
            return "";   // …trả rỗng
        }
        String key = mealKey.trim().toUpperCase(Locale.ROOT);   // Chuẩn hoá khoá về chữ hoa
        Map<String, String> names = VI.equals(normalize(lang)) ? VI_MEAL : EN_MEAL;   // Chọn bảng tên theo ngôn ngữ
        return names.getOrDefault(key, mealKey);   // Tra tên, không có thì giữ nguyên
    }

    /** Trạng thái đơn trong DB ("Ready for Delivery"…) theo ngôn ngữ. */
    public static String status(String dbStatus, String lang) {   // Thẻ gh:status: tên trạng thái đơn theo ngôn ngữ
        if (dbStatus == null) {   // null thì…
            return "";   // …trả rỗng
        }
        if (!VI.equals(normalize(lang))) {   // Tiếng Anh:
            // Phía khách: Ready for Delivery = bếp nấu xong; Delivered = F&B Staff đã mang tới villa
            String key = dbStatus.trim();   // …bỏ khoảng trắng
            if ("ready for delivery".equalsIgnoreCase(key)) {   // …Ready for Delivery thì…
                return "Ready";   // …hiện "Ready" cho khách
            }
            // …Delivered hiện "Brought to you", khác giữ nguyên
            return "delivered".equalsIgnoreCase(key) ? "Brought to you" : dbStatus;
        }
        // Tiếng Việt: tra bảng VI_STATUS
        return VI_STATUS.getOrDefault(dbStatus.trim().toLowerCase(Locale.ROOT), dbStatus);
    }

    /**
     * Lý do một món bị khoá theo hồ sơ ăn uống của khách, ví dụ
     * "Có hải sản có vỏ, bạn đã khai dị ứng · Chưa đúng chế độ Ăn chay".
     *
     * @param choice món trong bữa; món không bị khoá trả về ""
     * @param lang   "vi" hoặc "en"
     * @return câu lý do theo ngôn ngữ
     */
    // Thẻ gh:blockReason: lý do món bị khoá (hiện dưới món mờ trên trang chọn món)
    public static String blockReason(MenuChoice choice, String lang) {
        if (choice == null || !choice.isBlocked()) {   // Không có món hoặc món không bị khoá thì…
            return "";   // …trả rỗng
        }
        List<String> parts = new ArrayList<>();   // Các ý của câu
        if (!choice.getBlockedAllergens().isEmpty()) {   // Có chất dị ứng thì…
            // …thêm "Có <chất>, bạn đã khai dị ứng" (khoá ms.blocked.allergy)
            parts.add(text(lang, "ms.blocked.allergy", allergens(String.join(", ", choice.getBlockedAllergens()), lang)));
        }
        for (String diet : choice.getMissingDiets()) {   // Duyệt chế độ ăn không đáp ứng
            String key = "chef.diet." + diet.replace(' ', '-');   // Khoá tên chế độ ăn
            String name = text(lang, key);   // Tên chế độ ăn đã dịch
            // Thêm "Chưa đúng chế độ <tên>" (khoá ms.blocked.diet)
            parts.add(text(lang, "ms.blocked.diet", key.equals(name) ? diet : name));
        }
        return String.join(" · ", parts);   // Nối các ý bằng " · "
    }

    /**
     * D6 — Cảnh báo món hợp với khách nhưng không hợp người đi cùng không có tài khoản, ví dụ
     * "Người đi cùng đã khai dị ứng hạt cây. Không nên gọi giùm món này". Không có tên người (BR-03).
     *
     * @param choice món trong bữa; món không có cảnh báo trả về ""
     * @param lang   "vi" hoặc "en"
     * @return câu cảnh báo theo ngôn ngữ
     */
    // Thẻ gh:companionReason: cảnh báo món không hợp người đi cùng
    public static String companionReason(MenuChoice choice, String lang) {
        if (choice == null || !choice.isCompanionWarning()) {   // Không có cảnh báo thì…
            return "";   // …trả rỗng
        }
        List<String> parts = new ArrayList<>();   // Các ý
        if (!choice.getCompanionAllergens().isEmpty()) {   // Có dị ứng người đi cùng thì…
            parts.add(text(lang, "ms.companion.allergy",   // …thêm câu dị ứng (khoá ms.companion.allergy)
                    // …với danh sách chất đã dịch
                    allergens(String.join(", ", choice.getCompanionAllergens()), lang)));
        }
        for (String diet : choice.getCompanionMissingDiets()) {   // Duyệt chế độ ăn của người đi cùng
            String key = "chef.diet." + diet.replace(' ', '-');   // Khoá tên chế độ ăn
            String name = text(lang, key);   // Tên đã dịch
            // Thêm câu chế độ ăn (khoá ms.companion.diet)
            parts.add(text(lang, "ms.companion.diet", key.equals(name) ? diet : name));
        }
        // Nối các ý + câu khuyên "Không nên gọi giùm món này"
        return String.join(" · ", parts) + ". " + text(lang, "ms.companion.hint");
    }

    /** Danh sách thành phần dị ứng "fish, coconut" → "cá, dừa". */
    // Thẻ gh:allergens: dịch danh sách chất dị ứng
    public static String allergens(String containsLabel, String lang) {
        // Rỗng hoặc không phải tiếng Việt thì…
        if (containsLabel == null || containsLabel.isBlank() || !VI.equals(normalize(lang))) {
            return containsLabel == null ? "" : containsLabel;   // …giữ nguyên
        }
        List<String> parts = new ArrayList<>();   // Danh sách đã dịch
        for (String token : containsLabel.split(",")) {   // Tách theo dấu phẩy
            String t = token.trim().toLowerCase(Locale.ROOT);   // Chuẩn hoá từng chất
            if (!t.isEmpty()) {   // Không rỗng thì…
                parts.add(VI_ALLERGEN.getOrDefault(t, token.trim()));   // …tra tên tiếng Việt, không có thì giữ nguyên
            }
        }
        return String.join(", ", parts);   // Nối bằng dấu phẩy
    }

    /** Nhóm món trong thực đơn ("Beverages" → "Đồ uống"); nhóm lạ giữ nguyên. */
    public static String category(String category, String lang) {   // Thẻ gh:category: tên nhóm món theo ngôn ngữ
        if (category == null || !VI.equals(normalize(lang))) {   // null hoặc tiếng Anh thì…
            return category == null ? "" : category;   // …giữ nguyên
        }
        return VI_CATEGORY.getOrDefault(category.trim().toLowerCase(Locale.ROOT), category);   // Tra tên tiếng Việt
    }

    /** Gói bữa ăn ("Full Board" → "Trọn gói ba bữa"); giá trị lạ giữ nguyên. */
    public static String mealPlan(String plan, String lang) {   // Thẻ gh:mealPlan: tên gói ăn theo ngôn ngữ
        if (plan == null || !VI.equals(normalize(lang))) {   // null hoặc tiếng Anh thì…
            return plan == null ? "" : plan;   // …giữ nguyên
        }
        return VI_MEAL_PLAN.getOrDefault(plan.trim().toLowerCase(Locale.ROOT), plan);   // Tra tên tiếng Việt
    }

    /** Tên món theo ngôn ngữ: "Coconut rice" → "Cơm dừa"; chưa có bản dịch thì giữ tên trong DB. */
    // Thẻ gh:dish: tên món theo ngôn ngữ (meal-selection.jsp dòng 212 dùng cho aria-label)
    public static String dish(String itemName, String lang) {
        if (itemName == null || !VI.equals(normalize(lang))) {   // null hoặc tiếng Anh thì…
            return itemName == null ? "" : itemName;   // …giữ tên trong DB
        }
        String key = "dish." + slug(itemName);   // Khoá dịch: dish.<slug>, vd. dish.coconut-rice
        String translated = text(VI, key);   // Tìm bản dịch trong fnb_vi.properties
        return translated.equals(key) ? itemName : translated;   // Không có bản dịch thì giữ tên DB
    }

    /**
     * Mô tả món theo ngôn ngữ (tra theo tên tiếng Anh của món); chưa có bản dịch thì giữ mô tả trong DB.
     * Tra cả hai chiều: vài món mẫu trong resort.sql chung có mô tả tiếng Việt sẵn trong DB,
     * nên bundle tiếng Anh cũng có thể có khoá {@code dish.<tên>.desc} cho các món đó.
     */
    // Thẻ gh:dishDesc: mô tả món theo ngôn ngữ
    public static String dishDesc(String itemName, String description, String lang) {
        if (description == null || description.isBlank() || itemName == null) {   // Thiếu dữ liệu thì…
            return description == null ? "" : description;   // …giữ nguyên mô tả
        }
        String key = "dish." + slug(itemName) + ".desc";   // Khoá dịch: dish.<slug>.desc
        // UC16: seed translations apply only to the original description. Admin edits win.
        String originalEn = text("en", key);   // Mô tả gốc tiếng Anh trong file dịch
        String originalVi = text(VI, key);   // Mô tả gốc tiếng Việt trong file dịch
        // Admin đã sửa mô tả (khác bản gốc) thì…
        if (!description.equals(originalEn) && !description.equals(originalVi)) {
            return description;   // …giữ mô tả admin đã sửa
        }
        String translated = text(VI.equals(normalize(lang)) ? VI : "en", key);   // Lấy bản dịch theo ngôn ngữ
        return translated.equals(key) ? description : translated;   // Không có thì giữ mô tả DB
    }

    /** Tên file ảnh minh hoạ của món trong {@code web/images/fnb/dishes/} (không kèm đuôi .svg). */
    public static String dishSlug(String itemName) {   // Thẻ gh:dishSlug: tên file ảnh minh hoạ của món
        return itemName == null ? "" : slug(itemName);   // null thì rỗng
    }

    /** "Green papaya & garden leaves" → "green-papaya-garden-leaves". */
    static String slug(String value) {   // Hàm tạo slug: chữ thường, ký tự khác chữ/số thành gạch nối
        // Bỏ gạch nối ở 2 đầu
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
