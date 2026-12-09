package com.grandhaven.controller.spa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grandhaven.dto.response.SpaMemberChoice;
import com.grandhaven.util.SpaI18n;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-040 — Q25: người đặt lịch hiển thị trên trang chọn giờ (mặc định = chính khách) và mã lỗi M3-020. */
class SpaBookedByPickTest {

    @Test
    @DisplayName("TC-UNIT-040 Người đặt mặc định = chính khách đang đăng nhập nếu họ ở phòng; người đặt phòng không ở lại → để trống")
    void defaultBooker() {
        SpaMemberChoice me = new SpaMemberChoice(1002, "Mai", false, true, false, 0);
        SpaMemberChoice other = new SpaMemberChoice(1003, "Nam", false, false, true, 0);
        SpaMemberChoice guest = new SpaMemberChoice(-501, "Caseoh Mr", false, false, true, 0);
        assertEquals(me, ScheduleSpaSessionServlet.defaultBooker(List.of(other, guest, me)));
        // Tài khoản đang đăng nhập không ở phòng: không tự gán người khác làm người đặt
        assertNull(ScheduleSpaSessionServlet.defaultBooker(List.of(other, guest)));
    }

    @Test
    @DisplayName("TC-UNIT-040 M3-020 (người đặt không ở phòng đang chọn) có lời nhắn VI/EN riêng và mã HTTP 409")
    void errorCodeKnown() {
        assertEquals(409, SpaMessages.httpStatus("M3-020"));
        try {
            SpaI18n.set(SpaI18n.VI);
            String vi = SpaMessages.message("M3-020");
            assertNotEquals(SpaMessages.message("M3-017"), vi);
            assertFalse(vi.startsWith("error."));
            SpaI18n.set(SpaI18n.EN);
            assertNotEquals(vi, SpaMessages.message("M3-020"));
        } finally {
            SpaI18n.clear();
        }
    }
}
