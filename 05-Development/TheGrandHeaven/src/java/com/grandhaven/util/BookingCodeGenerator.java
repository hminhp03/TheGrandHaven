package com.grandhaven.util;

import java.security.SecureRandom;

/**
 * Tạo và chuẩn hóa mã booking theo bảng ký tự Crockford Base32 để khách dễ đọc, nhập lại.
 * 
 * Layer: Util
 * Module: 2
 * UC: UC07, UC10, BF-NEW
 * BR: L2, ADR-M2-005
 * @author Phan Hải Minh
 */
public class BookingCodeGenerator {

    // Bảng Crockford Base32 loại bỏ I, L, O, U để tránh nhầm với số hoặc ký tự tương tự.
    private static final char[] ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Sinh mã GH- ngẫu nhiên để khách dùng tra cứu booking. */
    public static String next() {
        char[] chars = new char[8];
        for (int i = 0; i < 8; i++) {
            chars[i] = ALPHABET[RANDOM.nextInt(ALPHABET.length)];
        }
        return "GH-" + new String(chars);
    }

    /** Chuẩn hóa mã khách nhập bằng cách bỏ dấu phân tách và viết hoa, đồng thời thêm tiền tố GH-. */
    public static String normalize(String input) {
        if (input == null) return null;
        String clean = input.trim().toUpperCase().replace(" ", "").replace("-", "");
        if (clean.startsWith("GH")) {
            clean = clean.substring(2);
        }
        return "GH-" + clean;
    }
}
