package com.grandhaven.service.impl;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * PersonNames — so khớp tên người để không liệt kê MỘT người hai lần ở bước chọn người dùng liệu trình
 * (tài khoản trong phòng và dòng trùng tên trong bản khai lưu trú {@code residence_declaration}).
 *
 * <p>Chuẩn hoá: bỏ dấu, chữ thường, bỏ danh xưng (Mr, Ms, Mrs, Miss, Mx, Dr, Prof — đứng đâu cũng bỏ, vì form đặt
 * phòng ghi cả "Mr John" lẫn "John Mr"), rồi sắp các từ còn lại theo thứ tự chữ cái — nên "Trương Võ" và
 * "Võ Trương" cùng khoá. Đây chỉ là khử trùng lặp để HIỂN THỊ; không dùng để cấp quyền.
 *
 * <p>Layer:   Service (helper)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl.roomPeople() → [PersonNames].key()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
final class PersonNames {

    private static final Set<String> TITLES = Set.of("mr", "ms", "mrs", "miss", "mx", "dr", "prof");

    private PersonNames() {
    }

    /** Khoá so khớp tên; chuỗi rỗng nếu không còn từ nào (tên trống / chỉ có danh xưng). */
    static String key(String name) {
        if (name == null) {
            return "";
        }
        String plain = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}+", "")
                .replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
        return Arrays.stream(plain.split("[^\\p{L}\\p{N}]+"))
                .filter(token -> !token.isEmpty() && !TITLES.contains(token))
                .sorted()
                .collect(Collectors.joining(" "));
    }
}
