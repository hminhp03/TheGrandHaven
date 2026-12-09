package com.grandhaven.util;

// Enum HealthDataCategory: FOOD_ALLERGY / DIETARY_PREFERENCE / PHYSICAL_CONDITION — đổi chuỗi data_category trong DB
//   thành enum.
import com.grandhaven.constant.HealthDataCategory;
// Model HealthProfile = 1 dòng bảng health_profile (DAO trả về List<HealthProfile>, truyền vào DietProfile.of()).
import com.grandhaven.model.HealthProfile;
// Model MenuItem = 1 dòng bảng menu_item (có allergens, dietary_tags, is_available).
import com.grandhaven.model.MenuItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * MenuSafetyUtil — Lọc thực đơn theo hồ sơ dị ứng và chế độ ăn của CHÍNH tài khoản khách.
 *
 * <p>Layer:   Utility (lớp thuần, không JDBC, không Servlet API)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16 (bước 2), UC19
 * <p>BR:      BR-03 (khách chỉ dùng hồ sơ của chính mình — được phép so khớp ở Java),
 *             BR-04, BR-05
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   MealOrderServiceImpl.getFilteredMenu()
 *     → HealthProfileDao.findOwnDietProfile()   (Q-OWN)
 *     → MenuSafetyUtil.DietProfile.of(...)
 *     → MenuSafetyUtil.filter(items, profile) → MenuSafetyUtil.FilterResult
 * </pre>
 *
 * <p>Quy tắc (ADR-M4-007):
 * <ul>
 *   <li>Món {@code is_available = 0} → luôn loại, KHÔNG tính vào {@code removedCount}.
 *   <li>Món KHÔNG AN TOÀN khi tokens(allergens) giao với dị ứng của khách khác rỗng.
 *   <li>Món KHÔNG PHÙ HỢP khi tokens(dietary_tags) không chứa TẤT CẢ chế độ ăn của khách.
 *   <li>Hồ sơ trống → trả mọi món còn bán, {@code isProfileComplete = false} (EF16-1).
 *   <li>Món bị loại vì hồ sơ vẫn được trả về trong {@code blockedItems} kèm lý do, để màn khách
 *       hiện mờ (xem được, không đặt được) thay vì ẩn hẳn. Service vẫn chặn đặt các món này.
 * </ul>
 * So khớp theo TOKEN đã chuẩn hoá, không dùng {@code String.contains()}
 * ({@code "Peanut"} không được khớp {@code "Tree Nut"}).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public final class MenuSafetyUtil {

    /**
     * Hồ sơ dị ứng + chế độ ăn đã chuẩn hoá thành token — đầu vào của {@link #filter}.
     *
     * <p>Truy vấn Q-OWN đã lọc ở SQL; {@link #of(List)} lọc LẠI ở Java (phòng thủ 2 lớp):
     * bỏ bản ghi chưa đồng ý (BR-04), đã xoá mềm (BR-05) và {@code PHYSICAL_CONDITION}
     * (BR-03 — Module 4 không dùng bệnh lý thể chất).
     *
     * @param allergies   token dị ứng thực phẩm, chữ thường
     * @param preferences token chế độ ăn, chữ thường
     * @param isComplete  {@code true} khi có ít nhất 1 bản ghi hợp lệ
     */
    // record DietProfile: hồ sơ đã chuẩn hoá gồm allergies (token dị ứng), preferences (token chế độ ăn), isComplete
    //   (có hồ sơ chưa).
    public record DietProfile(Set<String> allergies, Set<String> preferences, boolean isComplete) {

        /** Chép phòng thủ — record không sửa được sau khi tạo. */
        // Constructor gọn của record: chạy mỗi khi tạo DietProfile.
        public DietProfile {
            // allergies null → tập rỗng; ngược lại chép sang tập không sửa được (Set.copyOf).
            allergies = (allergies == null) ? Set.of() : Set.copyOf(allergies);
            // preferences null → tập rỗng; ngược lại chép sang tập không sửa được.
            preferences = (preferences == null) ? Set.of() : Set.copyOf(preferences);
        }

        /** Hồ sơ trống — EF16-1. */
        // Hồ sơ trống — dùng khi khách chưa khai gì (EF16-1 → thực đơn hiện đủ, kèm cảnh báo).
        public static DietProfile empty() {
            // Trả DietProfile với 2 tập rỗng và isComplete = false.
            return new DietProfile(Set.of(), Set.of(), false);
        }

        /**
         * Tạo hồ sơ từ các bản ghi {@code health_profile} của CHÍNH tài khoản.
         *
         * @param records kết quả {@code HealthProfileDao.findOwnDietProfile()};
         *                {@code null} coi như rỗng
         * @return hồ sơ đã chuẩn hoá
         */
        // Đổi danh sách dòng health_profile (records, từ HealthProfileDao) thành DietProfile.
// LayHoSoSucKhoe-4 → dòng 111 · KiemTraLaiKhiLuu-3 → MealOrderServiceImpl.java dòng 1307 · NguoiDiCung-4 →
//   MealOrderServiceImpl.java dòng 1121
// Hàm DietProfile.of: gom các dòng health_profile thành 2 tập: dị ứng và chế độ ăn
        public static DietProfile of(List<HealthProfile> records) {
            // Không có dòng nào →
            if (records == null || records.isEmpty()) {
                // trả hồ sơ trống.
                return empty();
            }
            // allergies: tập token dị ứng sẽ gom được (LinkedHashSet giữ thứ tự, không trùng).
            Set<String> allergies = new LinkedHashSet<>();
            // preferences: tập token chế độ ăn sẽ gom được.
            Set<String> preferences = new LinkedHashSet<>();

            // Duyệt từng dòng healthRecord trong records.
            for (HealthProfile healthRecord : records) {
                // BR-04: chưa đồng ý → bỏ; BR-05: đã xoá mềm → bỏ
                // Dòng null, chưa tick đồng ý (consent_given = 0) hoặc đã xoá mềm (is_deleted = 1) →
// LayHoSoSucKhoe-5 → dòng 129
// Dòng này: bỏ dòng chưa đồng ý (consent_given = 0) hoặc đã xoá (is_deleted = 1)
                if (healthRecord == null
                        || !healthRecord.isConsentGiven()
                        || healthRecord.isDeleted()) {
                    // bỏ qua dòng đó (lọc lần 2 ở Java, dù SQL đã lọc).
                    continue;
                }
                // Biến category: loại dữ liệu của dòng hiện tại.
                HealthDataCategory category;
                try {
                    // Đổi chuỗi data_category (vd "FOOD_ALLERGY") thành enum.
                    category = HealthDataCategory.fromDbValue(healthRecord.getDataCategory());
                // Chuỗi lạ không khớp enum →
                } catch (IllegalArgumentException e) {
                    continue; // Loại dữ liệu lạ — không dùng để lọc
                }
                // conditionTokens = condition_name tách theo dấu phẩy và chuẩn hoá (vd "Shellfish" → {"shellfish"}).
// LayHoSoSucKhoe-6 → dòng 135
// Dòng này: tách condition_name thành từ khoá chuẩn hoá (vd Shellfish → shellfish)
                Set<String> conditionTokens = tokens(healthRecord.getConditionName());
                // Phân loại theo category:
                switch (category) {
                    // dị ứng → thêm các token vào allergies;
// LayHoSoSucKhoe-7 → MealOrderServiceImpl.java dòng 1060
// Dòng này: dị ứng → thêm vào tập allergies; chế độ ăn → tập preferences
                    case FOOD_ALLERGY -> allergies.addAll(conditionTokens);
                    // chế độ ăn → thêm vào preferences;
                    case DIETARY_PREFERENCE -> preferences.addAll(conditionTokens);
                    // bệnh lý thể chất → bỏ qua (dữ liệu của spa, M4 không được dùng).
                    case PHYSICAL_CONDITION -> { /* BR-03: Module 4 không dùng bệnh lý thể chất */ }
                }
            }
            // isComplete = true nếu gom được ít nhất 1 token dị ứng hoặc chế độ ăn.
            boolean isComplete = !allergies.isEmpty() || !preferences.isEmpty();
            // Trả DietProfile mới (constructor ở dòng 63 chép phòng thủ 2 tập).
            return new DietProfile(allergies, preferences, isComplete);
        }
    }

    /**
     * Kết quả của {@link #filter} — nội bộ, Service đổi sang {@code FilteredMenuResponse}.
     *
     * @param safeItems         món an toàn, giữ đúng thứ tự đầu vào
     * @param removedCount      số món CÒN BÁN bị loại vì hồ sơ (= {@code blockedItems.size()})
     * @param isProfileComplete {@code false} → UI hiện "Please complete your dietary profile"
     * @param blockedItems      các món bị loại vì hồ sơ, giữ đúng thứ tự đầu vào, kèm lý do
     */
    // record FilterResult: kết quả lọc — safeItems (món đặt được), removedCount (số món bị loại vì hồ sơ),
    //   isProfileComplete, blockedItems (món bị loại kèm lý do).
    public record FilterResult(List<MenuItem> safeItems, int removedCount,
                               boolean isProfileComplete, List<Blocked> blockedItems) {

        /** Chép phòng thủ danh sách. */
        // Constructor gọn: chép 2 danh sách sang dạng không sửa được.
        public FilterResult {
            // safeItems null → rỗng; ngược lại List.copyOf.
            safeItems = (safeItems == null) ? List.of() : List.copyOf(safeItems);
            // blockedItems null → rỗng; ngược lại List.copyOf.
            blockedItems = (blockedItems == null) ? List.of() : List.copyOf(blockedItems);
        }

        /** Dạng cũ, không kèm danh sách món bị loại. */
        // Constructor phụ 3 tham số (không có blockedItems) — giữ cho code cũ.
        public FilterResult(List<MenuItem> safeItems, int removedCount, boolean isProfileComplete) {
            // Gọi constructor chính với blockedItems rỗng.
            this(safeItems, removedCount, isProfileComplete, List.of());
        }
    }

    /**
     * Một món bị loại vì hồ sơ của khách.
     *
     * @param item               món
     * @param allergens          chất trong món mà khách đã khai dị ứng, viết như trong {@code menu_item.allergens}
     * @param missingPreferences chế độ ăn của khách mà món không đáp ứng (token đã chuẩn hoá, vd. "vegetarian")
     */
    // record Blocked: 1 món bị loại — item (món), allergens (chất khách dị ứng có trong món), missingPreferences (chế
    //   độ ăn món không đáp ứng).
    public record Blocked(MenuItem item, List<String> allergens, List<String> missingPreferences) {

        /** Chép phòng thủ danh sách. */
        // Constructor gọn: chép phòng thủ 2 danh sách lý do.
        public Blocked {
            // allergens null → rỗng.
            allergens = (allergens == null) ? List.of() : List.copyOf(allergens);
            // missingPreferences null → rỗng.
            missingPreferences = (missingPreferences == null) ? List.of() : List.copyOf(missingPreferences);
        }
    }

    /**
     * UC16 bước 2 — Lọc danh sách món theo hồ sơ ăn uống.
     *
     * @param items   món lấy từ DB (có thể gồm món hết hàng); {@code null} coi như rỗng
     * @param profile hồ sơ đã chuẩn hoá; {@code null} coi như hồ sơ trống
     * @return món an toàn theo đúng thứ tự đầu vào, số món bị loại vì hồ sơ, cờ hồ sơ đầy đủ
     */
    // Hàm lọc chính: items (món từ MenuItemDao) + profile (DietProfile) → FilterResult. Service gọi trong
    //   buildSection() và saveMealInTx().
// LocDiUng-2 → dòng 240 · KiemTraLaiKhiLuu-5 → hết: có món không an toàn thì Service ném lỗi NOT_SAFE và rollback
// Hàm filter: duyệt từng món; trùng dị ứng hoặc thiếu chế độ ăn → bị chặn, còn lại → an toàn
    public FilterResult filter(List<MenuItem> items, DietProfile profile) {
        // effectiveProfile = profile, hoặc hồ sơ trống nếu profile null.
        DietProfile effectiveProfile = (profile == null) ? DietProfile.empty() : profile;
        // Không có món nào →
        if (items == null || items.isEmpty()) {
            // trả kết quả rỗng (giữ cờ isComplete của hồ sơ).
            return new FilterResult(List.of(), 0, effectiveProfile.isComplete());
        }

        // safeItems: danh sách món an toàn sẽ trả về.
        List<MenuItem> safeItems = new ArrayList<>();
        // blockedItems: danh sách món bị loại kèm lý do.
        List<Blocked> blockedItems = new ArrayList<>();

        // Duyệt từng món item.
        for (MenuItem item : items) {
            // Món null hoặc hết hàng (is_available = 0) →
            if (item == null || !item.isAvailable()) {
                continue; // Hết hàng: loại nhưng không tính là "ẩn vì hồ sơ"
            }
            // Khách chưa có hồ sơ →
            if (!effectiveProfile.isComplete()) {
                // cho món vào danh sách an toàn (không lọc gì).
                safeItems.add(item); // EF16-1: hồ sơ trống → không lọc
                continue;
            }
            // allergens = các chất trong món mà khách dị ứng (hàm matchedAllergens ở dưới).
// LocDiUng-3 → dòng 311
// Dòng này: tìm chất trong món trùng với dị ứng của khách
            List<String> allergens = matchedAllergens(item, effectiveProfile);
            // missing = các chế độ ăn của khách mà món không có (hàm missingPreferences ở dưới).
// LocDiUng-5 → dòng 337
// Dòng này: tìm chế độ ăn của khách mà món không có
            List<String> missing = missingPreferences(item, effectiveProfile);
            // Không trùng dị ứng và đủ chế độ ăn →
            if (allergens.isEmpty() && missing.isEmpty()) {
                // món an toàn.
                safeItems.add(item);
            } else {
                // Ngược lại: thêm vào blockedItems kèm 2 danh sách lý do (JSP hiện mờ + câu lý do).
                blockedItems.add(new Blocked(item, allergens, missing));
            }
        }
        // Trả FilterResult: removedCount = số món bị loại vì hồ sơ.
        return new FilterResult(safeItems, blockedItems.size(), effectiveProfile.isComplete(), blockedItems);
    }

    /**
     * Tách chuỗi phân tách bằng dấu phẩy thành tập token đã chuẩn hoá.
     *
     * <p>Ví dụ: {@code " Peanut ,egg,, SHELLFISH "} → {@code {"peanut", "egg", "shellfish"}}.
     * KHÔNG đổi số nhiều sang số ít ({@code "Peanuts"} giữ nguyên {@code "peanuts"}).
     *
     * @param raw chuỗi gốc, có thể {@code null}
     * @return tập token không rỗng, giữ thứ tự xuất hiện, không sửa được
     */
    // Tách chuỗi "A, b ,C" thành tập token chuẩn hoá {"a","b","c"} — dùng cho allergens, dietary_tags, condition_name.
    public static Set<String> tokens(String raw) {
        // Chuỗi null hoặc toàn khoảng trắng →
        if (raw == null || raw.isBlank()) {
            // trả tập rỗng.
            return Set.of();
        }
        // normalizedTokens: tập kết quả (giữ thứ tự, không trùng).
        Set<String> normalizedTokens = new LinkedHashSet<>();
        // Tách raw theo dấu phẩy, duyệt từng phần part.
        for (String part : raw.split(",")) {
            // token = part đã chuẩn hoá (hàm normalize ở dưới).
            String token = normalize(part);
            // Bỏ phần rỗng (vd ",,").
            if (!token.isEmpty()) {
                // Thêm token vào tập.
                normalizedTokens.add(token);
            }
        }
        // Trả tập dạng chỉ đọc.
        return Collections.unmodifiableSet(normalizedTokens);
    }

    /**
     * Chuẩn hoá 1 giá trị: bỏ khoảng trắng 2 đầu, gộp khoảng trắng liên tiếp, chuyển chữ thường.
     *
     * @param value chuỗi gốc, có thể {@code null}
     * @return chuỗi đã chuẩn hoá; {@code ""} nếu {@code value} null
     */
    // Chuẩn hoá 1 chuỗi để so sánh: bỏ khoảng trắng 2 đầu, gộp khoảng trắng, chữ thường.
    public static String normalize(String value) {
        // value null →
        if (value == null) {
            // trả chuỗi rỗng.
            return "";
        }
        // Vd "  Tree   Nut " → "tree nut" (Locale.ROOT để chữ thường không phụ thuộc ngôn ngữ máy).
        return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    // BR-03 / UC16: chất trong món mà khách dị ứng (giữ cách viết gốc để hiển thị)
    // Tìm chất trong món (item.allergens) trùng với dị ứng của khách (profile.allergies).
// LocDiUng-4 → dòng 244
// Hàm matchedAllergens: so từng chất trong menu_item.allergens với dị ứng của khách (khớp nguyên từ)
    private static List<String> matchedAllergens(MenuItem item, DietProfile profile) {
        // matched: danh sách chất trùng (giữ cách viết gốc để hiện ra trang).
        List<String> matched = new ArrayList<>();
        // Khách không dị ứng gì hoặc món không ghi chất dị ứng →
        if (profile.allergies().isEmpty() || item.getAllergens() == null) {
            // trả danh sách rỗng.
            return matched;
        }
        // Duyệt từng chất part trong menu_item.allergens (tách theo dấu phẩy).
        for (String part : item.getAllergens().split(",")) {
            // token = chất đã chuẩn hoá để so sánh.
            String token = normalize(part);
            // Khách dị ứng chất này (so khớp nguyên token, không dùng contains nên "peanut" không khớp "tree nut") →
            if (!token.isEmpty() && profile.allergies().contains(token)) {
                // thêm cách viết gốc (vd "Shellfish") vào matched.
                matched.add(part.trim());
            }
        }
        // Trả danh sách chất trùng.
        return matched;
    }

    // UC16 ("vegan meals only"): món phải có ĐỦ mọi chế độ ăn của khách; trả về chế độ còn thiếu
    // Tìm chế độ ăn của khách mà món KHÔNG có trong dietary_tags.
// LocDiUng-6 → MealOrderServiceImpl.java dòng 1149
// Hàm missingPreferences: so chế độ ăn của khách với menu_item.dietary_tags
    private static List<String> missingPreferences(MenuItem item, DietProfile profile) {
        // missing: các chế độ ăn còn thiếu.
        List<String> missing = new ArrayList<>();
        // Khách không theo chế độ ăn nào →
        if (profile.preferences().isEmpty()) {
            // trả danh sách rỗng.
            return missing;
        }
        // tags = tập token của menu_item.dietary_tags (vd {"vegan","vegetarian"}).
        Set<String> tags = tokens(item.getDietaryTags());
        // Duyệt từng chế độ ăn preference của khách.
        for (String preference : profile.preferences()) {
            // Món không có nhãn này →
            if (!tags.contains(preference)) {
                // thêm vào missing (vd "vegetarian").
                missing.add(preference);
            }
        }
        // Trả danh sách chế độ ăn còn thiếu.
        return missing;
    }
}
