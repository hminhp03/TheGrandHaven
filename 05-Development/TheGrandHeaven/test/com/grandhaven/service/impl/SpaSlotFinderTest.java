package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.SlotEmptyReason;
import com.grandhaven.constant.SlotStatus;
import com.grandhaven.dto.response.OccupiedInterval;
import com.grandhaven.dto.response.SlotDto;
import com.grandhaven.dto.response.TherapistShift;
import com.grandhaven.model.TreatmentRoom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TC-UNIT-001 … TC-UNIT-006 (GRANDHAVEN-M3-TDD-002 §4) — {@link SpaSlotFinder}, lớp thuần, không DB.
 */
class SpaSlotFinderTest {

    private static final LocalDate D21 = LocalDate.of(2026, 10, 21);

    private static LocalDateTime at(String hhmm) {
        return LocalDateTime.of(D21, LocalTime.parse(hhmm));
    }

    private static TherapistShift shift(int id, String name, String from, String to) {
        return new TherapistShift(id, name, at(from), at(to));
    }

    /** FX-004 ngày 21/10 sau Q-SHIFT. */
    private static List<TherapistShift> shiftsD21() {
        return List.of(shift(21, "Maya Chen", "08:00", "13:00"), shift(22, "Sofia Mendes", "12:30", "17:30"),
                shift(25, "Lan Tran", "17:00", "22:00"));
    }

    private static List<TreatmentRoom> massageRooms() {
        return List.of(new TreatmentRoom(31, "Stillwater 1", "Massage", "Available"),
                new TreatmentRoom(32, "Stillwater 2", "massage", "Available"));
    }

    private static OccupiedInterval busy(int id, int recipient, int therapist, int room, String from, String to) {
        return new OccupiedInterval(id, recipient, therapist, room, at(from), at(to));
    }

    private static SlotFinderResult find(List<TherapistShift> shifts, List<TreatmentRoom> rooms,
            List<OccupiedInterval> occupied, int recipient, int minutes, String earliest, Integer preferred) {
        return find(shifts, rooms, occupied, recipient, minutes, earliest, preferred, 0, 30);
    }

    private static SlotFinderResult find(List<TherapistShift> shifts, List<TreatmentRoom> rooms,
            List<OccupiedInterval> occupied, int recipient, int minutes, String earliest, Integer preferred,
            int breakMinutes, int step) {
        return new SpaSlotFinder().find(new SlotFinderInput(shifts, rooms, occupied, recipient, minutes, step,
                LocalTime.of(8, 0), LocalTime.of(22, 0), at(earliest), preferred, breakMinutes));
    }

    private static SlotDto slotAt(SlotFinderResult r, String hhmm) {
        for (SlotDto s : r.slots()) {
            if (s.getStartTime().equals(at(hhmm))) {
                return s;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- TC-UNIT-001
    @Test
    @DisplayName("TC-UNIT-001 Biên khoảng [s, e): kết thúc 11:00 không chặn bắt đầu 11:00")
    void overlapIsHalfOpen() {
        String[][] rows = {
            {"10:00", "11:00", "11:00", "12:00", "false"},
            {"10:00", "11:00", "10:59", "12:00", "true"},
            {"10:00", "11:30", "10:30", "11:00", "true"},
            {"10:30", "11:00", "10:00", "11:30", "true"},
            {"09:00", "10:00", "10:00", "11:00", "false"},
            {"09:00", "10:00", "11:00", "12:00", "false"}};
        for (String[] r : rows) {
            assertEquals(Boolean.parseBoolean(r[4]), SpaSlotFinder.overlaps(at(r[0]), at(r[1]), at(r[2]), at(r[3])),
                    String.join(",", r));   // Oracle: Data BR #6
        }
    }

    // ---------------------------------------------------------------- TC-UNIT-002
    @Test
    @DisplayName("TC-UNIT-002 #1 Slot phải kết thúc trong ca: 12:00–13:00 có, 12:30 không")
    void slotMustEndInsideShift() {
        SlotFinderResult r = find(List.of(shift(21, "Maya Chen", "08:00", "13:00")), massageRooms(), List.of(), 1002,
                60, "08:00", null);
        assertEquals(9, r.slots().size());                       // Oracle: Q11
        assertEquals(at("08:00"), r.slots().get(0).getStartTime());
        assertEquals(at("12:00"), r.slots().get(8).getStartTime());
        assertEquals(at("13:00"), r.slots().get(8).getEndTime());
        assertEquals(null, slotAt(r, "12:30"));
        assertEquals(SlotEmptyReason.NONE, r.reason());
        assertEquals("Maya Chen", r.slots().get(0).getTherapistName());
    }

    @Test
    @DisplayName("TC-UNIT-002 #2 Ca 3: 21:00–22:00 có, 21:30 không")
    void lastSlotEndsAtClose() {
        SlotFinderResult r = find(List.of(shift(25, "Lan Tran", "17:00", "22:00")), massageRooms(), List.of(), 1002,
                60, "08:00", null);
        assertEquals(9, r.slots().size());
        assertEquals(at("21:00"), r.slots().get(8).getStartTime());
        assertEquals(null, slotAt(r, "21:30"));
    }

    @Test
    @DisplayName("TC-UNIT-002 #3 Ba ca gối nhau: 27 slot liên tục, đúng therapist ở chỗ chuyển ca")
    void threeShiftsGiveContinuousGrid() {
        SlotFinderResult r = find(shiftsD21(), massageRooms(), List.of(), 1002, 60, "08:00", null);
        assertEquals(27, r.slots().size());
        assertEquals(21, slotAt(r, "12:00").getTherapistAccountId());
        assertEquals(22, slotAt(r, "12:30").getTherapistAccountId());
        assertEquals(25, slotAt(r, "17:00").getTherapistAccountId());
    }

    @Test
    @DisplayName("TC-UNIT-002 #4–5 Không sinh slot ngoài giờ mở cửa dù ca dài hơn")
    void gridRespectsOpeningHours() {
        SlotFinderResult early = find(List.of(shift(21, "Maya Chen", "07:00", "12:00")), massageRooms(), List.of(),
                1002, 60, "06:00", null);
        assertEquals(at("08:00"), early.slots().get(0).getStartTime());
        SlotFinderResult late = find(List.of(shift(21, "Maya Chen", "18:00", "23:00")), massageRooms(), List.of(),
                1002, 60, "08:00", null);
        assertEquals(at("21:00"), late.slots().get(late.slots().size() - 1).getStartTime());
    }

    // ---------------------------------------------------------------- TC-UNIT-003
    @Test
    @DisplayName("TC-UNIT-003 Phiên chiếm chỗ chỉ chặn slot chồng lấn (therapist, phòng)")
    void occupiedBlocksOnlyOverlaps() {
        List<TreatmentRoom> one = List.of(new TreatmentRoom(31, "Stillwater 1", "Massage", "Available"));
        SlotFinderResult r = find(List.of(shift(21, "Maya Chen", "08:00", "13:00")), one,
                List.of(busy(900, 9999, 21, 31, "10:00", "11:00")), 1002, 60, "08:00", null);
        assertTrue(slotAt(r, "09:00") != null);
        assertEquals(null, slotAt(r, "09:30"));
        assertEquals(null, slotAt(r, "10:00"));
        assertEquals(null, slotAt(r, "10:30"));
        assertTrue(slotAt(r, "11:00") != null);

        // #2 phong ban (phien cua T2) → T1 cung khong co slot 10:00 khi chi co 1 phong
        SlotFinderResult r2 = find(List.of(shift(21, "Maya Chen", "08:00", "13:00"), shift(22, "Sofia", "08:00", "13:00")),
                one, List.of(busy(901, 9999, 22, 31, "10:00", "11:00")), 1002, 60, "08:00", null);
        assertEquals(null, slotAt(r2, "10:00"));

        // #3 therapist ban o phong khac → slot 10:00 khong gan T1
        SlotFinderResult r3 = find(List.of(shift(21, "Maya Chen", "08:00", "13:00")), massageRooms(),
                List.of(busy(902, 9999, 21, 32, "10:00", "11:00")), 1002, 60, "08:00", null);
        assertEquals(null, slotAt(r3, "10:00"));
    }

    // ---------------------------------------------------------------- TC-UNIT-004
    @Test
    @DisplayName("TC-UNIT-004 Buổi 90′ phải nằm trọn trong một ca (12:00 và 16:30 bị loại)")
    void ninetyMinutesMustFitOneShift() {
        SlotFinderResult r = find(shiftsD21(), massageRooms(), List.of(), 1002, 90, "08:00", null);
        assertEquals(21, slotAt(r, "11:30").getTherapistAccountId());
        assertEquals(null, slotAt(r, "12:00"));                  // Oracle: Q11, ADR-M3-002 vi du
        assertEquals(22, slotAt(r, "12:30").getTherapistAccountId());
        assertEquals(22, slotAt(r, "16:00").getTherapistAccountId());
        assertEquals(null, slotAt(r, "16:30"));
        assertEquals(25, slotAt(r, "20:30").getTherapistAccountId());
        assertEquals(null, slotAt(r, "21:00"));
        assertEquals(24, r.slots().size());
        SlotFinderResult sixty = find(shiftsD21(), massageRooms(), List.of(), 1002, 60, "08:00", null);
        assertEquals(21, slotAt(sixty, "12:00").getTherapistAccountId());
    }

    // ---------------------------------------------------------------- TC-UNIT-005
    @Test
    @DisplayName("TC-UNIT-005 Lý do rỗng NO_THERAPIST / NO_ROOM / NO_PAIR")
    void emptyReasons() {
        assertEquals(SlotEmptyReason.NO_THERAPIST,
                find(List.of(), massageRooms(), List.of(), 1002, 60, "08:00", null).reason());
        assertEquals(SlotEmptyReason.NO_THERAPIST, find(List.of(shift(21, "Maya", "08:00", "09:00")), massageRooms(),
                List.of(busy(1, 9, 21, 32, "08:00", "09:00")), 1002, 60, "08:00", null).reason());
        assertEquals(SlotEmptyReason.NO_ROOM,
                find(List.of(shift(21, "Maya", "08:00", "13:00")), List.of(), List.of(), 1002, 45, "08:00", null).reason());
        List<TreatmentRoom> one = List.of(new TreatmentRoom(31, "Stillwater 1", "Massage", "Available"));
        SlotFinderResult pair = find(List.of(shift(21, "Maya", "08:00", "10:00")), one,
                List.of(busy(1, 9, 21, 99, "09:00", "10:00"), busy(2, 8, 77, 31, "08:00", "09:00")), 1002, 60,
                "08:00", null);
        assertEquals(SlotEmptyReason.NO_PAIR, pair.reason());    // Oracle: EF12-3
    }

    @Test
    @DisplayName("TC-UNIT-005 Bỏ slot người nhận đã có phiên; bỏ slot trước lead time")
    void recipientAndLeadTime() {
        // phien cua 1002 o phong 32 voi mot therapist khong co ca hom nay (99)
        List<OccupiedInterval> occ = List.of(busy(5, 1002, 99, 32, "13:00", "14:00"));
        SlotFinderResult forM = find(shiftsD21(), massageRooms(), occ, 1002, 60, "08:00", null);
        assertEquals(null, slotAt(forM, "13:00"));
        assertEquals(null, slotAt(forM, "12:30"));
        assertEquals(null, slotAt(forM, "13:30"));
        SlotFinderResult forN = find(shiftsD21(), massageRooms(), occ, 1003, 60, "08:00", null);
        assertEquals(22, slotAt(forN, "13:00").getTherapistAccountId());   // phong 31 van trong
        SlotFinderResult lead = find(shiftsD21(), massageRooms(), List.of(), 1002, 60, "10:00", null);
        assertEquals(at("10:00"), lead.slots().get(0).getStartTime());
    }

    // ---------------------------------------------------------------- TC-UNIT-006
    @Test
    @DisplayName("TC-UNIT-006 Thứ tự chọn therapist: ưu tiên → ít phiên → xoay vòng theo khung khi hoà")
    void therapistOrdering() {
        List<TherapistShift> both = List.of(shift(21, "Maya", "08:00", "13:00"), shift(22, "Sofia", "08:00", "13:00"));
        assertEquals(22, slotAt(find(both, massageRooms(), List.of(), 1002, 60, "08:00", 22), "10:00")
                .getTherapistAccountId());
        List<OccupiedInterval> load = List.of(busy(1, 7, 21, 31, "08:00", "09:00"), busy(2, 8, 21, 31, "12:00", "13:00"));
        assertEquals(22, slotAt(find(both, massageRooms(), load, 1002, 60, "08:00", null), "10:00")
                .getTherapistAccountId());
        // hoa nhau (chua ai co phien): xoay vong theo thu tu khung — 10:00 la khung thu 4 → 21, 10:30 (thu 5) → 22
        assertEquals(21, slotAt(find(both, massageRooms(), List.of(), 1002, 60, "08:00", null), "10:00")
                .getTherapistAccountId());
        assertEquals(22, slotAt(find(both, massageRooms(), List.of(), 1002, 60, "08:00", null), "10:30")
                .getTherapistAccountId());
        List<OccupiedInterval> t2busy = List.of(busy(3, 7, 22, 32, "10:00", "11:00"));
        assertEquals(21, slotAt(find(both, massageRooms(), t2busy, 1002, 60, "08:00", 22), "10:00")
                .getTherapistAccountId());
        assertFalse(find(both, massageRooms(), List.of(), 1002, 60, "08:00", null).slots().isEmpty());
    }

    @Test
    @DisplayName("Q12: therapist nghỉ ít nhất 15 phút giữa hai buổi liền nhau (lưới 15 phút)")
    void therapistBreakBetweenSessions() {
        List<TherapistShift> one = List.of(shift(21, "Maya Chen", "08:00", "13:00"));
        List<OccupiedInterval> busy = List.of(busy(900, 2000, 21, 32, "10:00", "11:00"));
        SlotFinderResult noBreak = find(one, massageRooms(), busy, 1002, 60, "08:00", null, 0, 15);
        assertNotNull(slotAt(noBreak, "09:00"));     // khong nghi: noi sat 09:00–10:00
        assertNotNull(slotAt(noBreak, "11:00"));
        SlotFinderResult withBreak = find(one, massageRooms(), busy, 1002, 60, "08:00", null, 15, 15);
        assertNotNull(slotAt(withBreak, "08:45"));   // ket thuc 09:45, nghi 15' toi 10:00
        assertNull(slotAt(withBreak, "09:00"));      // ket thuc 10:00 → khong co gio nghi
        assertNull(slotAt(withBreak, "11:00"));      // vua xong buoi 11:00
        assertNotNull(slotAt(withBreak, "11:15"));
    }

    @Test
    @DisplayName("Q12: 4 therapist cùng ca, chưa ai có phiên → các khung liền nhau gợi ý 4 người khác nhau, chia đều")
    void evenSpreadAcrossShift() {
        List<TherapistShift> four = List.of(shift(7, "Mai", "09:00", "13:30"), shift(10, "Huong", "09:00", "13:30"),
                shift(14, "Trang", "09:00", "13:30"), shift(16, "Quan", "09:00", "13:30"));
        SlotFinderResult r = new SpaSlotFinder().find(new SlotFinderInput(four, massageRooms(), List.of(), 1002, 60, 15,
                LocalTime.of(9, 0), LocalTime.of(22, 0), at("09:00"), null, 15));
        assertEquals(7, slotAt(r, "09:00").getTherapistAccountId());
        assertEquals(10, slotAt(r, "09:15").getTherapistAccountId());
        assertEquals(14, slotAt(r, "09:30").getTherapistAccountId());
        assertEquals(16, slotAt(r, "09:45").getTherapistAccountId());
        assertEquals(7, slotAt(r, "10:00").getTherapistAccountId());
        java.util.Map<Integer, Integer> count = new java.util.HashMap<>();
        r.slots().forEach(s -> count.merge(s.getTherapistAccountId(), 1, Integer::sum));
        int max = java.util.Collections.max(count.values());
        int min = java.util.Collections.min(count.values());
        assertEquals(4, count.size());
        assertTrue(max - min <= 1, count.toString());
    }

    // ---------------------------------------------------------------- TC-UNIT-023 (Q13)
    private static SlotDto entryAt(SlotFinderResult r, String hhmm) {
        for (SlotDto entry : r.entries()) {
            if (entry.getStartTime().equals(at(hhmm))) {
                return entry;
            }
        }
        return null;
    }

    @Test
    @DisplayName("TC-UNIT-023 Q13: số chỗ = min(therapist rảnh, phòng trống) → còn chỗ / 1 chỗ / hết chỗ")
    void slotStatusAndCapacity() {
        List<TherapistShift> both = List.of(shift(21, "Maya", "08:00", "13:00"), shift(22, "Sofia", "08:00", "13:00"));
        // #1 chưa ai bận: 2 therapist, 2 phòng → 2 chỗ
        SlotFinderResult free = find(both, massageRooms(), List.of(), 1002, 60, "08:00", null);
        assertEquals(SlotStatus.AVAILABLE, entryAt(free, "08:00").getStatus());
        assertEquals(2, entryAt(free, "08:00").getCapacity());
        // #2 Maya + phòng 31 bận 10:00–11:00 → còn Sofia + phòng 32 → 1 chỗ
        List<OccupiedInterval> one = List.of(busy(1, 7, 21, 31, "10:00", "11:00"));
        SlotFinderResult r1 = find(both, massageRooms(), one, 1002, 60, "08:00", null);
        assertEquals(SlotStatus.LAST_ONE, entryAt(r1, "10:00").getStatus());
        assertEquals(1, entryAt(r1, "10:00").getCapacity());
        assertEquals(22, entryAt(r1, "10:00").getTherapistAccountId());
        assertEquals(1, entryAt(r1, "10:00").getFreeTherapistCount());
        assertEquals(1, entryAt(r1, "10:00").getFreeRoomCount());
        // #3 cả hai therapist bận 10:00–11:00 → khung 10:00 "Hết chỗ", không gắn therapist, không nằm trong slots()
        List<OccupiedInterval> two = List.of(busy(1, 7, 21, 31, "10:00", "11:00"),
                busy(2, 8, 22, 32, "10:00", "11:00"));
        SlotFinderResult r2 = find(both, massageRooms(), two, 1002, 60, "08:00", null);
        SlotDto full = entryAt(r2, "10:00");
        assertEquals(SlotStatus.FULL, full.getStatus());
        assertEquals(0, full.getCapacity());
        assertEquals(0, full.getTherapistAccountId());
        assertNull(full.getTherapistName());
        assertNull(slotAt(r2, "10:00"));
        // #4 chỉ 1 phòng, 2 therapist rảnh → mỗi khung chỉ 1 chỗ (phòng là nút thắt, I4)
        SlotFinderResult oneRoom = find(both, List.of(new TreatmentRoom(31, "Stillwater 1", "Massage", "Available")),
                List.of(), 1002, 60, "08:00", null);
        assertTrue(oneRoom.slots().stream().allMatch(slot -> slot.getStatus() == SlotStatus.LAST_ONE));
        assertEquals(2, entryAt(oneRoom, "08:00").getFreeTherapistCount());
    }

    @Test
    @DisplayName("TC-UNIT-023 Q13: trùng lịch người nhận hiện riêng; khung ngoài ca / trước giờ sớm nhất không hiện")
    void slotEntriesShownOnlyInShift() {
        List<TherapistShift> one = List.of(shift(21, "Maya Chen", "08:00", "13:00"));
        // người nhận 1002 đã có buổi 11:00–12:00 (phòng 32, therapist khác) → 10:30, 11:00, 11:30 là YOUR_BOOKING
        List<OccupiedInterval> mine = List.of(busy(5, 1002, 99, 32, "11:00", "12:00"));
        SlotFinderResult r = find(one, massageRooms(), mine, 1002, 60, "09:00", null);
        assertEquals(SlotStatus.YOUR_BOOKING, entryAt(r, "10:30").getStatus());
        assertEquals(SlotStatus.YOUR_BOOKING, entryAt(r, "11:30").getStatus());
        assertNull(slotAt(r, "11:00"));
        assertTrue(entryAt(r, "12:00").isBookable());
        // trước earliestStart (09:00) và sau khi ca hết (12:30 kết thúc 13:30 > 13:00) → không có trên lưới
        assertNull(entryAt(r, "08:30"));
        assertNull(entryAt(r, "12:30"));
        assertEquals(at("09:00"), r.entries().get(0).getStartTime());
        assertEquals(at("12:00"), r.entries().get(r.entries().size() - 1).getStartTime());
        // thứ tự lưới liên tục (dùng để gộp dải trên màn hình)
        assertEquals(r.entries().get(0).getGridIndex() + 1, r.entries().get(1).getGridIndex());
    }

    @Test
    @DisplayName("TC-UNIT-023 Q13: ngày kín lịch → lưới toàn 'Hết chỗ', slots() rỗng, lý do rỗng giữ như cũ")
    void fullDayKeepsEmptyReason() {
        List<TherapistShift> one = List.of(shift(21, "Maya Chen", "08:00", "13:00"));
        List<OccupiedInterval> allDay = List.of(busy(6, 7, 21, 31, "08:00", "13:00"));
        SlotFinderResult r = find(one, massageRooms(), allDay, 1002, 60, "08:00", null);
        assertTrue(r.slots().isEmpty());
        assertEquals(SlotEmptyReason.NO_THERAPIST, r.reason());
        assertEquals(9, r.entries().size());
        assertTrue(r.entries().stream().allMatch(entry -> entry.getStatus() == SlotStatus.FULL));
    }
}
