package com.grandhaven.util;

// Enum MealTime: BREAKFAST / LUNCH / DINNER — kết quả của mealsOf() là tập các MealTime.
import com.grandhaven.constant.MealTime;
// EnumSet: tập tối ưu cho enum, dùng để trả các bữa có trong gói.
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
// Pattern: biểu thức chính quy nhận diện cụm "một lần" (vd "one dinner") để không tính là bữa hằng ngày.
import java.util.regex.Pattern;

/**
 * MealPlanUtil — Ánh xạ gói ăn của retreat package sang các bữa được bao gồm.
 *
 * <p>Layer:   Utility (lớp thuần)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16 (bữa ngoài gói → M4-008, hướng khách sang UC19)
 * <p>BR:      Không có (spec Logic Issue L9)
 * <p>Actor:   Guest
 *
 * <p>Nguồn: {@code retreat_package.included_meal_plan}. Schema không có bảng ánh xạ gói → bữa,
 * và từ bản gộp 20/10 cột này là mô tả tự do (ví dụ "Breakfast + daily wellness lunch"),
 * nên quy ước đọc như sau (không phân biệt hoa thường, bỏ khoảng trắng thừa):
 * <ul>
 *   <li>Bắt đầu bằng {@code Full board} hoặc {@code All inclusive} → Breakfast, Lunch, Dinner
 *   <li>Bắt đầu bằng {@code Half board} → Breakfast, Dinner; nếu ghi "lunch or dinner" →
 *       Breakfast, Lunch, Dinner nhưng mỗi ngày chỉ được MỘT trong hai bữa trưa / tối
 *       (xem {@link #isLunchOrDinner(String)}, Service chặn khi lưu — M4-014)
 *   <li>Bắt đầu bằng {@code Bed & breakfast} / {@code Bed and breakfast} → Breakfast
 *       (phần "+ ..." phía sau là ưu đãi lẻ như dining credit, một bữa tối riêng → không tính)
 *   <li>Dạng {@code Breakfast + ... lunch + ... dinner}: tách theo dấu {@code +}; phần có
 *       "breakfast" → Breakfast, phần có "lunch" → Lunch, phần có "dinner" → Dinner.
 *       Phần mở đầu bằng số lượng ({@code one}, {@code two}, {@code three}, {@code a}, chữ số…)
 *       là bữa đặc biệt một lần, không phải bữa hằng ngày trong gói → bỏ qua.
 *   <li>Giá trị khác hoặc {@code null} → không bữa nào
 * </ul>
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   retreat_package.included_meal_plan → MealOrderServiceImpl.getFilteredMenu()
 *     → MealPlanUtil.includes() = false → BusinessException M4-008
 * </pre>
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// Lớp đọc chuỗi included_meal_plan của retreat_package để biết gói có những bữa nào.
public final class MealPlanUtil {

    /** Phần mở đầu bằng số lượng → bữa đặc biệt một lần (ví dụ "one spa-friendly dinner"). */
    // ONE_OFF: khớp phần bắt đầu bằng a/an/one/two…/số (vd "one special dinner") → bỏ qua khi tách gói.
    private static final Pattern ONE_OFF = Pattern.compile(
            "^(a|an|one|two|three|four|five|\\d+)\\b.*");

    /**
     * L9 — Bữa {@code mealTime} có thuộc gói ăn {@code mealPlan} không.
     *
     * @param mealPlan giá trị {@code included_meal_plan}, có thể {@code null}
     * @param mealTime bữa ăn, có thể {@code null}
     * @return {@code true} nếu bữa thuộc gói; {@code false} nếu không hoặc gói không xác định
     */
    // Gói (mealPlan, vd "Half board (breakfast + lunch or dinner)") có bữa mealTime không? Service gọi khi dựng trang
    //   và khi lưu (M4-008 nếu không có).
    public boolean includes(String mealPlan, MealTime mealTime) {
        // Thiếu dữ liệu →
        if (mealPlan == null || mealTime == null) {
            // coi như không có bữa đó.
            return false;
        }
        // Lấy tập bữa của gói (mealsOf) rồi kiểm tra có chứa mealTime.
        return mealsOf(mealPlan).contains(mealTime);
    }

    /**
     * Gói cho chọn bữa trưa HOẶC bữa tối mỗi ngày (ví dụ "Half board (breakfast + lunch or dinner)").
     * Khi đó cả hai bữa đều hiện cho khách, nhưng mỗi ngày chỉ đặt được một trong hai.
     *
     * @param mealPlan giá trị {@code included_meal_plan}, có thể {@code null}
     * @return {@code true} nếu gói ghi "lunch or dinner" / "dinner or lunch"
     */
    // Gói Half board kiểu "trưa HOẶC tối"? Service dùng để chỉ cho đặt 1 trong 2 bữa mỗi ngày (M4-014).
    public static boolean isLunchOrDinner(String mealPlan) {
        // mealPlan null →
        if (mealPlan == null) {
            // không phải.
            return false;
        }
        // plan = chuỗi gói đã gộp khoảng trắng và viết thường.
        String plan = mealPlan.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        // true khi chuỗi chứa "lunch or dinner" (hoặc ngược lại).
        return plan.contains("lunch or dinner") || plan.contains("dinner or lunch");
    }

    /**
     * Các bữa hằng ngày có trong gói ăn.
     *
     * @param mealPlan giá trị {@code included_meal_plan}, không {@code null}
     * @return tập bữa (có thể rỗng)
     */
    // Đổi chuỗi gói thành tập bữa hằng ngày.
    private Set<MealTime> mealsOf(String mealPlan) {
        // plan = chuỗi gói chuẩn hoá (gộp khoảng trắng, chữ thường).
        String plan = mealPlan.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        // Gói Full board / All inclusive →
        if (plan.startsWith("full board") || plan.startsWith("all inclusive")) {
            // đủ 3 bữa.
            return EnumSet.of(MealTime.BREAKFAST, MealTime.LUNCH, MealTime.DINNER);
        }
        // Gói Half board →
        if (plan.startsWith("half board")) {
            // nếu "trưa hoặc tối": hiện cả 3 bữa (khách chọn 1 trong trưa/tối, Service chặn bằng M4-014);
            return isLunchOrDinner(plan)
                    ? EnumSet.of(MealTime.BREAKFAST, MealTime.LUNCH, MealTime.DINNER)
                    // ngược lại Half board thường: sáng + tối.
                    : EnumSet.of(MealTime.BREAKFAST, MealTime.DINNER);
        }
        // Gói Bed & Breakfast →
        if (plan.startsWith("bed & breakfast") || plan.startsWith("bed and breakfast")) {
            // chỉ bữa sáng.
            return EnumSet.of(MealTime.BREAKFAST);
        }
        // Gói tự mô tả khác: meals = tập rỗng, sẽ thêm dần.
        Set<MealTime> meals = EnumSet.noneOf(MealTime.class);
        // Tách chuỗi theo dấu "+" (vd "breakfast + dinner"), duyệt từng phần.
        for (String part : plan.split("\\+")) {
            // piece = phần đã bỏ khoảng trắng 2 đầu.
            String piece = part.trim();
            // Phần rỗng hoặc là bữa "một lần" (ONE_OFF) →
            if (piece.isEmpty() || ONE_OFF.matcher(piece).matches()) {
                continue;
            }
            // Có chữ breakfast →
            if (piece.contains("breakfast")) {
                // thêm bữa sáng.
                meals.add(MealTime.BREAKFAST);
            }
            // Có chữ lunch →
            if (piece.contains("lunch")) {
                // thêm bữa trưa.
                meals.add(MealTime.LUNCH);
            }
            // Có chữ dinner →
            if (piece.contains("dinner")) {
                // thêm bữa tối.
                meals.add(MealTime.DINNER);
            }
        }
        // Trả tập bữa tìm được.
        return meals;
    }
}
