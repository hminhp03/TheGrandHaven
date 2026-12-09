package com.grandhaven.util;

import java.util.regex.Pattern;

/**
 * Kiểm tra định dạng email đăng ký ở máy chủ.
 *
 * Layer: Service policy utility. Module: 1. UC: UC02. BR: BR-01.
 * @author TheGrandHaven Team
 */
public final class EmailPolicy {
    private static final Pattern FORMAT = Pattern.compile(
            "^[A-Za-z0-9._%+'-]+@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)*\\.[A-Za-z]{2,}$");

    private EmailPolicy() { }

    // Đọc hiểu: Chỉ nhận địa chỉ dạng ten@mien.duoi, không khoảng trắng, không quá 254 ký tự.
    public static boolean isValid(String email) {
        if (email == null) return false;
        String value = email.trim();
        if (value.isEmpty() || value.length() > 254) return false;
        int at = value.indexOf('@');
        if (at < 1 || at > 64) return false;
        String local = value.substring(0, at);
        if (local.startsWith(".") || local.endsWith(".") || local.contains("..")) return false;
        return FORMAT.matcher(value).matches();
    }
}
