package com.grandhaven.util;   // Gói chứa các lớp tiện ích

import java.math.BigDecimal;   // Kiểu số tiền chính xác
import java.time.LocalDate;   // Kiểu ngày
import java.time.LocalDateTime;   // Kiểu ngày giờ
import java.time.LocalTime;   // Kiểu giờ
import java.time.format.DateTimeFormatter;   // Bộ định dạng ngày giờ
import java.util.ArrayList;   // Danh sách động
import java.util.List;   // Kiểu danh sách
import java.util.Locale;   // Ngôn ngữ định dạng (tiếng Anh)

/**
 * FnbDisplayUtil — Định dạng tiền, ngày giờ và nhãn chế độ ăn cho màn hình Module 4.
 *
 * <p>Layer:   Utility (lớp thuần)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest, Chef
 *
 * <p>Định dạng theo Figma: giá {@code 566,852 VNĐ}, nhãn chế độ ăn {@code VG · DF · GF},
 * ngày {@code Wednesday 21 October 2026}, giờ {@code 7:00 PM}. JSP chỉ in chuỗi đã định dạng.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public final class FnbDisplayUtil {   // Lớp tiện ích final (không cho kế thừa), chỉ có hàm static

    private static final DateTimeFormatter LONG_DATE =   // Mẫu ngày dài: "Wednesday 21 October 2026"
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.ENGLISH);   // …theo tiếng Anh
    private static final DateTimeFormatter SHORT_DATE =   // Mẫu ngày ngắn: "Wed 21 Oct"
            DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH);   // …theo tiếng Anh
    private static final DateTimeFormatter TIME_12H =   // Mẫu giờ 12 tiếng: "7:00 PM"
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);   // …theo tiếng Anh

    private FnbDisplayUtil() {}   // Hàm tạo riêng tư: không cho tạo đối tượng

    /** {@code 566852 → "566,852 VNĐ"}, {@code null → "0 VNĐ"}. */
    public static String money(BigDecimal amount) {   // Định dạng tiền: 566852 → "566,852 VNĐ"
        return MoneyUtil.format(amount);   // Dùng chung MoneyUtil của hệ thống
    }

    /** {@code "Wednesday 21 October 2026"}. */
    public static String longDate(LocalDate date) {   // Định dạng ngày dài
        return date == null ? "" : date.format(LONG_DATE);   // null thì chuỗi rỗng, không thì định dạng
    }

    /** {@code "Wed 21 Oct"}. */
    public static String shortDate(LocalDate date) {   // Định dạng ngày ngắn
        return date == null ? "" : date.format(SHORT_DATE);   // null thì rỗng
    }

    /** {@code "7:00 PM"}. */
    // Định dạng giờ (vd. giờ phục vụ trong MealOrderServiceImpl dòng 1179)
    public static String time(LocalTime time) {
        return time == null ? "" : time.format(TIME_12H);   // null thì rỗng
    }

    /** {@code "Wed 21 Oct · 5:00 PM"}. */
    public static String dateTime(LocalDateTime value) {   // Định dạng ngày + giờ: "Wed 21 Oct · 5:00 PM"
        // Ghép ngày ngắn và giờ
        return value == null ? "" : shortDate(value.toLocalDate()) + " · " + time(value.toLocalTime());
    }

    /**
     * Đổi {@code dietary_tags} sang mã ngắn như Figma: Vegan→VG, Vegetarian→V,
     * Dairy-Free→DF, Gluten-Free→GF, Halal→H; tag khác giữ nguyên.
     *
     * @param dietaryTags chuỗi phân tách dấu phẩy, có thể {@code null}
     * @return ví dụ {@code "VG · DF · GF"}; {@code ""} nếu không có tag
     */
    public static String tagCodes(String dietaryTags) {   // Đổi chuỗi chế độ ăn của món sang mã ngắn
        List<String> codes = new ArrayList<>();   // Danh sách mã
        for (String token : MenuSafetyUtil.tokens(dietaryTags)) {   // Tách chuỗi thành từng từ (MenuSafetyUtil.tokens)
            codes.add(switch (token) {   // Đổi từng từ:
                case "vegan" -> "VG";   // vegan → VG
                case "vegetarian" -> "V";   // vegetarian → V
                case "dairy-free" -> "DF";   // dairy-free → DF
                case "gluten-free" -> "GF";   // gluten-free → GF
                case "halal" -> "H";   // halal → H
                default -> capitalize(token);   // Từ khác: viết hoa chữ đầu
            });
        }
        return String.join(" · ", codes);   // Nối bằng " · "
    }

    /**
     * Danh sách chất gây dị ứng để hiển thị {@code "Contains: …"}; bỏ giá trị {@code None}.
     *
     * @param allergens chuỗi {@code menu_item.allergens}
     * @return ví dụ {@code "fish, coconut"}; {@code ""} nếu không có
     */
    public static String containsLabel(String allergens) {   // Tạo chuỗi "Contains: …" liệt kê chất dị ứng của món
        List<String> parts = new ArrayList<>();   // Danh sách chất
        for (String token : MenuSafetyUtil.tokens(allergens)) {   // Tách chuỗi menu_item.allergens
            if (!"none".equals(token)) {   // Bỏ giá trị none
                parts.add(token);   // Thêm chất
            }
        }
        return String.join(", ", parts);   // Nối bằng dấu phẩy
    }

    private static String capitalize(String value) {   // Hàm viết hoa chữ cái đầu
        // Chuỗi rỗng giữ nguyên, không thì hoa chữ đầu + phần còn lại
        return value.isEmpty() ? value : Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
