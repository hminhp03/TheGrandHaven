package com.grandhaven.controller.spa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.dto.response.SpaBookingPageResponse;
import com.grandhaven.spa.support.SpaCurrentUser;
import com.grandhaven.spa.support.SpaRoles;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Gợi ý "Đề xuất vì còn số buổi trong gói" trên trang Spa & Trị liệu. */
class SpaCatalogServletTest {

    private static PaidServiceDto service(int id, boolean includedAvailable) {
        return new PaidServiceDto(id, "Dịch vụ " + id, 60, new BigDecimal("80.00"), "Massage Therapy", "Mô tả", null,
                includedAvailable);
    }

    private static SpaBookingPageResponse page(LocalDate firstBookable, LocalDate lastBookable,
            List<PaidServiceDto> services) {
        return new SpaBookingPageResponse("V-102", 12, 12, List.of(), services, List.of(),
                LocalDate.parse("2026-10-28"), LocalDate.parse("2026-11-03"), firstBookable, lastBookable);
    }

    @Test
    @DisplayName("Chỉ các liệu trình còn đặt được bằng buổi trong gói được đánh dấu")
    void marksOnlyIncludedAvailable() {
        SpaBookingPageResponse page = page(LocalDate.parse("2026-10-29"), LocalDate.parse("2026-11-02"),
                List.of(service(1, true), service(2, false), service(7, true)));
        assertEquals(Set.of(1, 7), SpaCatalogServlet.includedServiceIds(page));
    }

    @Test
    @DisplayName("Kỳ lưu trú đã hết ngày đặt được thì không đánh dấu liệu trình nào")
    void nothingWhenStayClosed() {
        SpaBookingPageResponse page = page(LocalDate.parse("2026-11-03"), LocalDate.parse("2026-11-02"),
                List.of(service(1, true)));
        assertTrue(SpaCatalogServlet.includedServiceIds(page).isEmpty());
    }

    @Test
    @DisplayName("Không có trang đặt lịch (chưa check-in) thì tập rỗng")
    void emptyWithoutPage() {
        assertTrue(SpaCatalogServlet.includedServiceIds((SpaBookingPageResponse) null).isEmpty());
    }

    private static SpaCurrentUser user(String role) {
        return new SpaCurrentUser(1, role, SpaRoles.GUEST.equals(role) ? 7 : null, "Test");
    }

    @Test
    @DisplayName("Chưa đăng nhập thì khoá danh mục liệu trình")
    void lockedWhenAnonymous() {
        assertTrue(SpaCatalogServlet.isCatalogLocked(null, null));
    }

    @Test
    @DisplayName("Khách đã đăng nhập nhưng chưa check-in thì khoá danh mục liệu trình")
    void lockedWhenGuestNotCheckedIn() {
        assertTrue(SpaCatalogServlet.isCatalogLocked(user(SpaRoles.GUEST), null));
    }

    @Test
    @DisplayName("Khách đã check-in thì xem được danh mục liệu trình")
    void openWhenGuestCheckedIn() {
        SpaBookingPageResponse stay = page(LocalDate.parse("2026-10-29"), LocalDate.parse("2026-11-02"),
                List.of(service(1, true)));
        assertFalse(SpaCatalogServlet.isCatalogLocked(user(SpaRoles.GUEST), stay));
    }

    @Test
    @DisplayName("Nhân viên luôn xem được danh mục liệu trình")
    void openForStaff() {
        assertFalse(SpaCatalogServlet.isCatalogLocked(user(SpaRoles.THERAPIST), null));
        assertFalse(SpaCatalogServlet.isCatalogLocked(user(SpaRoles.RECEPTIONIST), null));
        assertFalse(SpaCatalogServlet.isCatalogLocked(user(SpaRoles.MANAGER), null));
    }
}
