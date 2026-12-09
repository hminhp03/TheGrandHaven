package com.grandhaven.util;

import java.util.List;

/**
 * Pick lists of the Vietnamese residence declaration (the national residence portal form): provinces and
 * centrally-run cities, ethnic groups and reasons for staying. Values are stored as the text shown here.
 *
 * <p>Layer: Util
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public final class VietnamDeclarationCatalog {

    /** The 34 provinces and cities of Vietnam (two-level administration since 1 July 2025). */
    private static final List<String> PROVINCES = List.of(
            "Hà Nội", "Thành phố Hồ Chí Minh", "Hải Phòng", "Đà Nẵng", "Cần Thơ", "Huế",
            "An Giang", "Bắc Ninh", "Cà Mau", "Cao Bằng", "Đắk Lắk", "Điện Biên", "Đồng Nai", "Đồng Tháp",
            "Gia Lai", "Hà Tĩnh", "Hưng Yên", "Khánh Hòa", "Lai Châu", "Lâm Đồng", "Lạng Sơn", "Lào Cai",
            "Nghệ An", "Ninh Bình", "Phú Thọ", "Quảng Ngãi", "Quảng Ninh", "Quảng Trị", "Sơn La", "Tây Ninh",
            "Thái Nguyên", "Thanh Hóa", "Tuyên Quang", "Vĩnh Long");

    /** The 54 ethnic groups of Vietnam. */
    private static final List<String> ETHNIC_GROUPS = List.of(
            "Kinh", "Tày", "Thái", "Hoa", "Khmer", "Mường", "Nùng", "H'Mông", "Dao", "Gia Rai", "Ngái", "Ê Đê",
            "Ba Na", "Xơ Đăng", "Sán Chay", "Cơ Ho", "Chăm", "Sán Dìu", "Hrê", "Mnông", "Ra Glai", "Xtiêng",
            "Bru-Vân Kiều", "Thổ", "Giáy", "Cơ Tu", "Gié Triêng", "Mạ", "Khơ Mú", "Co", "Tà Ôi", "Chơ Ro",
            "Kháng", "Xinh Mun", "Hà Nhì", "Chu Ru", "Lào", "La Chí", "La Ha", "Phù Lá", "La Hủ", "Lự", "Lô Lô",
            "Chứt", "Mảng", "Pà Thẻn", "Cơ Lao", "Cống", "Bố Y", "Si La", "Pu Péo", "Brâu", "Ơ Đu", "Rơ Măm");

    private static final List<String> STAY_REASONS = List.of(
            "Tourism / holiday", "Business", "Visiting family or friends", "Health and wellness", "Other");

    private VietnamDeclarationCatalog() {}

    public static List<String> provinces() {
        return PROVINCES;
    }

    public static List<String> ethnicGroups() {
        return ETHNIC_GROUPS;
    }

    public static List<String> stayReasons() {
        return STAY_REASONS;
    }

    public static boolean isProvince(String value) {
        return value != null && PROVINCES.contains(value);
    }

    public static boolean isEthnicGroup(String value) {
        return value != null && ETHNIC_GROUPS.contains(value);
    }

    public static boolean isStayReason(String value) {
        return value != null && STAY_REASONS.contains(value);
    }
}
