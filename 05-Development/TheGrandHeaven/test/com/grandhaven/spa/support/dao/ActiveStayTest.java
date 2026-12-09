package com.grandhaven.spa.support.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Ngày cuối đặt được buổi spa = ngày trước ngày check-out (credit tính theo đêm). */
class ActiveStayTest {

    private static ActiveStay stay(String checkIn, String checkOut) {
        return new ActiveStay(1, 1, 2, "V-102", "GH-T", LocalDate.parse(checkIn), LocalDate.parse(checkOut), 1, 2);
    }

    @Test
    @DisplayName("28/10 - 03/11 là 6 đêm, ngày cuối đặt được là 02/11")
    void lastSpaDayIsNightBeforeCheckOut() {
        ActiveStay stay = stay("2026-10-28", "2026-11-03");
        assertEquals(6, stay.nights());
        assertEquals(LocalDate.parse("2026-11-02"), stay.lastSpaDay());
    }

    @Test
    @DisplayName("Lưu trú 1 đêm: ngày cuối đặt được chính là ngày check-in")
    void oneNightStay() {
        assertEquals(LocalDate.parse("2026-10-28"), stay("2026-10-28", "2026-10-29").lastSpaDay());
    }

    @Test
    @DisplayName("Dữ liệu lỗi check-out không sau check-in: không lùi trước ngày check-in")
    void neverBeforeCheckIn() {
        assertEquals(LocalDate.parse("2026-10-28"), stay("2026-10-28", "2026-10-28").lastSpaDay());
    }
}
