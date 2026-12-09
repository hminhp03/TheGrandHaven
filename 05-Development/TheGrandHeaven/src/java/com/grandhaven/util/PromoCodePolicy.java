package com.grandhaven.util;

import com.grandhaven.exception.BusinessException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Pure policy for promotional code validation and discount calculation.
 * 
 * Layer: Util
 * Module: 2
 * UC: UC07 (AF07-2)
 * BR: L8, M2-007
 * @author Phan Hải Minh
 */
public class PromoCodePolicy {

    private static final Map<String, Integer> PROMO_CODES;

    static {
        Map<String, Integer> map = new HashMap<>();
        map.put("ZEN15", 15);
        map.put("AURA10", 10);
        map.put("GRAND20", 20);
        map.put("HAVEN5", 5);
        PROMO_CODES = Collections.unmodifiableMap(map);
    }

    // Đọc hiểu: Chuẩn hóa mã ưu đãi; mã trống không giảm, mã không tồn tại gây lỗi nghiệp vụ.
    public static int discountPercent(String code) {
        if (code == null || code.trim().isEmpty()) {
            return 0;
        }
        String normalized = code.trim().toUpperCase();
        Integer pct = PROMO_CODES.get(normalized);
        if (pct == null) {
            throw new BusinessException("M2-007", "Invalid promotional code: " + code, 409);
        }
        return pct;
    }

    public static boolean isValid(String code) {
        if (code == null || code.trim().isEmpty()) return false;
        return PROMO_CODES.containsKey(code.trim().toUpperCase());
    }
}
