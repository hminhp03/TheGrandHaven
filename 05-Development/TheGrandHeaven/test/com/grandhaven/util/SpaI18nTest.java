package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SlotEmptyReason;
import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dto.response.PaidServiceDto;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Song ngữ vi / en của Module 3: hai file chuỗi khớp khoá, mặc định tiếng Việt, đổi sang tiếng Anh theo request. */
class SpaI18nTest {

    @Test
    @DisplayName("Hai file chuỗi vi / en có cùng bộ khoá, mọi mẫu MessageFormat đều hợp lệ")
    void bundlesMatch() {
        ResourceBundle vi = SpaI18n.bundle(SpaI18n.VI);
        ResourceBundle en = SpaI18n.bundle(SpaI18n.EN);
        Set<String> viKeys = new TreeSet<>(Collections.list(vi.getKeys()));
        Set<String> enKeys = new TreeSet<>(Collections.list(en.getKeys()));
        assertEquals(viKeys, enKeys);
        assertTrue(viKeys.size() > 200, "số khoá: " + viKeys.size());
        for (String k : viKeys) {
            new MessageFormat(vi.getString(k));   // ném lỗi nếu mẫu hỏng
            new MessageFormat(en.getString(k));
            assertFalse(en.getString(k).isBlank(), k);
        }
        for (SpaSessionStatus s : SpaSessionStatus.values()) {
            assertTrue(viKeys.contains("status." + s.name()), s.name());
        }
        for (PaymentMode m : PaymentMode.values()) {
            assertTrue(viKeys.contains("payment." + m.name()), m.name());
        }
    }

    @Test
    @DisplayName("Ngoài request → tiếng Việt; đặt en → nhãn, ngày, thời lượng ra tiếng Anh")
    void switchesLanguage() {
        LocalDate d = LocalDate.of(2026, 10, 21);
        assertFalse(SpaI18n.isSet());
        assertEquals("Đã đặt", SpaSessionStatus.SCHEDULED.getLabel());
        assertEquals("Thứ Tư, 21/10/2026", SpaFormat.longDate(d));
        assertEquals("1 giờ 30 phút", SpaFormat.duration(90));
        assertEquals("Th10", SpaFormat.monthShort(d));
        try {
            SpaI18n.set("en");
            assertEquals("Scheduled", SpaSessionStatus.SCHEDULED.getLabel());
            assertEquals("Charge to room", PaymentMode.ROOM.getLabel());
            assertEquals("No therapist is available on this day.", SlotEmptyReason.NO_THERAPIST.getMessage());
            assertEquals("Wednesday, 21 Oct 2026", SpaFormat.longDate(d));
            assertEquals("Wed", SpaFormat.weekdayShort(d));
            assertEquals("Oct", SpaFormat.monthShort(d));
            assertEquals("45 min", SpaFormat.duration(45));
            assertEquals("1 h", SpaFormat.duration(60));
            assertEquals("1 h 30 min", SpaFormat.duration(90));
            assertEquals("09:00 on 20/10/2026", SpaFormat.deadline(LocalDateTime.of(2026, 10, 20, 9, 0)));
            assertEquals("Session #1205 cancelled.", SpaI18n.t("flash.cancelled", 1205));
            assertEquals("??no.such.key??", SpaI18n.t("no.such.key"));
        } finally {
            SpaI18n.clear();
        }
        assertEquals("vi", SpaI18n.lang());
        assertEquals("Đã huỷ buổi #1205.", SpaI18n.t("flash.cancelled", 1205));
    }

    @Test
    @DisplayName("Mô tả liệu trình theo ngôn ngữ; thiếu bản tiếng Anh → bản tiếng Việt; ảnh theo hạng mục mới")
    void serviceDescription() {
        PaidServiceDto both = new PaidServiceDto(4, "Head, Neck & Shoulder Massage", 30, new BigDecimal("45.00"),
                "Massage Therapy", "Mô tả tiếng Việt", "English description");
        PaidServiceDto viOnly = new PaidServiceDto(5, "Radiance Renewal Facial", 60, new BigDecimal("85.00"),
                "Facial Care", "Chỉ có tiếng Việt", " ");
        assertEquals("Mô tả tiếng Việt", both.getDescription());
        assertEquals("feature-image-7139.png", both.getImage());
        assertEquals("botanical-ritual-2473.png", viOnly.getImage());
        try {
            SpaI18n.set("en");
            assertEquals("English description", both.getDescription());
            assertEquals("Chỉ có tiếng Việt", viOnly.getDescription());
        } finally {
            SpaI18n.clear();
        }
    }

    @Test
    @DisplayName("Chỉ nhận 'vi' / 'en'")
    void normalize() {
        assertEquals("en", SpaI18n.normalize(" EN "));
        assertEquals("vi", SpaI18n.normalize("vi"));
        assertEquals(null, SpaI18n.normalize("fr"));
        assertEquals(null, SpaI18n.normalize(null));
    }
}
