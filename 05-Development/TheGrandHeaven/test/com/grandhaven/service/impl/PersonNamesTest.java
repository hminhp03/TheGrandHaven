package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** PersonNames — khử trùng lặp tên khi liệt kê người dùng liệu trình (chỉ để hiển thị). */
class PersonNamesTest {

    @Test
    @DisplayName("Bỏ danh xưng ở đầu hoặc cuối, bỏ dấu, không phân biệt hoa thường và thứ tự từ")
    void normalizes() {
        assertEquals(PersonNames.key("Caseoh"), PersonNames.key("Caseoh Mr"));
        assertEquals(PersonNames.key("John Cena"), PersonNames.key("Mr. John  CENA"));
        assertEquals(PersonNames.key("Truong Vo"), PersonNames.key("Mr Võ Trương"));
        assertEquals(PersonNames.key("Nguyen Duc Minh"), PersonNames.key("Nguyễn Đức Minh"));
    }

    @Test
    @DisplayName("Tên khác nhau thì khoá khác nhau; tên trống hoặc chỉ danh xưng → chuỗi rỗng")
    void distinguishes() {
        assertEquals(false, PersonNames.key("John Cena").equals(PersonNames.key("John Smith")));
        assertEquals("", PersonNames.key(null));
        assertEquals("", PersonNames.key("  "));
        assertEquals("", PersonNames.key("Mr."));
    }
}
