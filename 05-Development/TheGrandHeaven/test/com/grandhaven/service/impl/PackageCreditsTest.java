package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grandhaven.dto.response.SpaInclusion;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Hạn mức buổi spa của phòng = gói × số khách × số đêm (UC11, Q6). */
class PackageCreditsTest {

    private static SpaInclusion row(int serviceId, int quantity, String scope, String group) {
        return new SpaInclusion(serviceId, quantity, "Dịch vụ " + serviceId, 60, new BigDecimal("80.00"), "Massage",
                scope, group);
    }

    private static int quotaOf(PackageCredits credits, int serviceId) {
        for (SpaInclusion inclusion : credits.inclusions()) {
            if (inclusion.spaServiceId() == serviceId) {
                return inclusion.quantity();
            }
        }
        return 0;
    }

    @Test
    @DisplayName("Gói không có dòng spa (gói quản trị tạo) dùng lại số cố định included_spa_sessions")
    void fallbackToFixedNumber() {
        PackageCredits credits = PackageCredits.compute(3, List.of(), 4, 5);
        assertEquals(3, credits.total());
        assertEquals(0, credits.inclusions().size());
    }

    @Test
    @DisplayName("PER_GUEST_NIGHT: 1 buổi mỗi khách mỗi đêm, hai dịch vụ thay thế nhau dùng chung một hạn mức")
    void perGuestPerNightWithChoiceGroup() {
        PackageCredits credits = PackageCredits.compute(1,
                List.of(row(1, 1, SpaInclusion.PER_GUEST_NIGHT, "A"), row(5, 1, SpaInclusion.PER_GUEST_NIGHT, "A")),
                2, 3);
        assertEquals(6, credits.total());
        assertEquals(6, quotaOf(credits, 1));
        assertEquals(6, quotaOf(credits, 5));
    }

    @Test
    @DisplayName("PER_GUEST_STAY: hạn mức nhân số khách, không nhân số đêm")
    void perGuestPerStay() {
        PackageCredits credits = PackageCredits.compute(2,
                List.of(row(1, 2, SpaInclusion.PER_GUEST_STAY, "A"), row(5, 2, SpaInclusion.PER_GUEST_STAY, "A")),
                3, 4);
        assertEquals(6, credits.total());
        assertEquals(6, quotaOf(credits, 5));
    }

    @Test
    @DisplayName("Hai dịch vụ khác nhau không cùng nhóm cộng dồn (massage 90' + tẩy tế bào chết cho mỗi khách)")
    void independentRowsAddUp() {
        PackageCredits credits = PackageCredits.compute(2,
                List.of(row(10, 1, SpaInclusion.PER_GUEST_STAY, null), row(11, 1, SpaInclusion.PER_GUEST_STAY, null)),
                2, 2);
        assertEquals(4, credits.total());
        assertEquals(2, quotaOf(credits, 10));
        assertEquals(2, quotaOf(credits, 11));
    }

    @Test
    @DisplayName("PER_STAY: số buổi cố định cho cả phòng, không đổi theo số khách (liệu pháp đôi = 2 buổi)")
    void perStayIsFixed() {
        PackageCredits one = PackageCredits.compute(2, List.of(row(7, 2, SpaInclusion.PER_STAY, null)), 1, 1);
        PackageCredits many = PackageCredits.compute(2, List.of(row(7, 2, SpaInclusion.PER_STAY, null)), 6, 4);
        assertEquals(2, one.total());
        assertEquals(2, many.total());
    }

    @Test
    @DisplayName("Số khách hoặc số đêm nhỏ hơn 1 được tính là 1")
    void minimumsAreOne() {
        PackageCredits credits = PackageCredits.compute(1, List.of(row(1, 1, SpaInclusion.PER_GUEST_NIGHT, null)), 0, 0);
        assertEquals(1, credits.total());
    }

    @Test
    @DisplayName("Dòng kiểu cũ (6 tham số) mặc định PER_STAY, không nhóm")
    void legacyRowDefaults() {
        SpaInclusion legacy = new SpaInclusion(1, 3, "Massage", 60, new BigDecimal("80.00"), "Massage");
        assertEquals(SpaInclusion.PER_STAY, legacy.scope());
        assertEquals(3, PackageCredits.compute(0, List.of(legacy), 5, 5).total());
    }

    @Test
    @DisplayName("PER_GUEST_NIGHT chỉ tính tối đa số khách gói bao phủ: 3 khách, 3 đêm, gói bao phủ 2 khách = 6 buổi")
    void perGuestNightIsCappedByCoveredGuests() {
        List<SpaInclusion> rows = List.of(row(1, 1, SpaInclusion.PER_GUEST_NIGHT, "A"),
                row(5, 1, SpaInclusion.PER_GUEST_NIGHT, "A"));
        PackageCredits credits = PackageCredits.compute(1, rows, 3, 3, 2);
        assertEquals(6, credits.total());
        assertEquals(6, quotaOf(credits, 1));
        assertEquals(6, quotaOf(credits, 5));
    }

    @Test
    @DisplayName("Presidential bao phủ 4 khách: 4 khách, 3 đêm = 12 buổi; 6 khách vẫn chỉ 12 buổi")
    void presidentialCoversFourGuests() {
        List<SpaInclusion> rows = List.of(row(1, 1, SpaInclusion.PER_GUEST_NIGHT, null));
        assertEquals(12, PackageCredits.compute(1, rows, 4, 3, 4).total());
        assertEquals(12, PackageCredits.compute(1, rows, 6, 3, 4).total());
    }

    @Test
    @DisplayName("Số khách ít hơn mức gói bao phủ: tính theo số khách thực tế (1 khách, 2 đêm = 2 buổi)")
    void fewerGuestsThanCoveredUseActualGuests() {
        List<SpaInclusion> rows = List.of(row(4, 1, SpaInclusion.PER_GUEST_NIGHT, null));
        assertEquals(2, PackageCredits.compute(1, rows, 1, 2, 2).total());
    }

    @Test
    @DisplayName("PER_GUEST_STAY và PER_STAY không bị giới hạn bởi số khách gói bao phủ")
    void otherScopesIgnoreCoveredGuests() {
        PackageCredits stay = PackageCredits.compute(1, List.of(row(1, 2, SpaInclusion.PER_GUEST_STAY, null)), 3, 2, 2);
        assertEquals(6, stay.total());
        PackageCredits fixed = PackageCredits.compute(1, List.of(row(7, 2, SpaInclusion.PER_STAY, null)), 6, 4, 2);
        assertEquals(2, fixed.total());
    }

    private static SpaInclusion cappedRow(int serviceId, int quantity, String scope, String group, Integer maxGuests) {
        return new SpaInclusion(serviceId, quantity, "Dịch vụ " + serviceId, 60, new BigDecimal("80.00"), "Massage",
                scope, group, maxGuests);
    }

    @Test
    @DisplayName("max_guests: gói hứa tối đa 4 khách, 2 buổi mỗi khách; villa 10 khách vẫn chỉ 8 buổi dùng chung cả phòng")
    void maxGuestsCapsPerGuestStay() {
        List<SpaInclusion> rows = List.of(cappedRow(1, 2, SpaInclusion.PER_GUEST_STAY, "A", 4),
                cappedRow(7, 2, SpaInclusion.PER_GUEST_STAY, "A", 4));
        PackageCredits many = PackageCredits.compute(2, rows, 10, 3, 4);
        assertEquals(8, many.total());
        assertEquals(8, quotaOf(many, 1));
        assertEquals(8, quotaOf(many, 7));
        assertEquals(4, PackageCredits.compute(2, rows, 2, 3, 4).total());
    }

    @Test
    @DisplayName("max_guests để trống thì không giới hạn: 6 khách, 1 buổi mỗi khách = 6 buổi")
    void nullMaxGuestsMeansUnlimited() {
        List<SpaInclusion> rows = List.of(cappedRow(9, 1, SpaInclusion.PER_GUEST_STAY, null, null));
        assertEquals(6, PackageCredits.compute(1, rows, 6, 2, 2).total());
    }

}
