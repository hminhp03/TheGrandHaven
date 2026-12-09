package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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
 * TC-UNIT-028 — Q14 (sửa 2026-11-15): liệu trình đôi tìm giờ cho CẢ CẶP — mỗi khung cần hai therapist rảnh, cả hai
 * người rảnh và một phòng đôi trống hẳn; khung gợi ý mang therapist của cả hai người.
 */
class SpaSlotFinderCoupleRoomTest {

    private static final LocalDate DAY = LocalDate.of(2026, 10, 21);
    private static final int ME = 101;
    private static final int PARTNER = 102;

    private static LocalDateTime at(String hhmm) {
        return LocalDateTime.of(DAY, LocalTime.parse(hhmm));
    }

    private static List<TherapistShift> twoTherapists() {
        return List.of(new TherapistShift(21, "Maya Chen", at("08:00"), at("22:00")),
                new TherapistShift(22, "Sofia Mendes", at("08:00"), at("22:00")));
    }

    private static List<TreatmentRoom> coupleRoom() {
        return List.of(new TreatmentRoom(41, "Serenity Suite", "Couples Therapy", "Available", 2));
    }

    private static SlotFinderResult find(List<TherapistShift> shifts, List<TreatmentRoom> rooms,
            List<OccupiedInterval> occupied) {
        return new SpaSlotFinder().find(new SlotFinderInput(shifts, rooms, occupied, ME, 60, 30,
                LocalTime.of(8, 0), LocalTime.of(22, 0), at("07:00"), null, 0, 5, 7, PARTNER));
    }

    private static SlotDto slotAt(SlotFinderResult result, String hhmm) {
        for (SlotDto slot : result.slots()) {
            if (slot.getStartTime().equals(at(hhmm))) {
                return slot;
            }
        }
        return null;
    }

    private static SlotDto entryAt(SlotFinderResult result, String hhmm) {
        for (SlotDto entry : result.entries()) {
            if (entry.getStartTime().equals(at(hhmm))) {
                return entry;
            }
        }
        return null;
    }

    @Test
    @DisplayName("TC-UNIT-028 Khung của cặp mang HAI therapist khác nhau; một phòng đôi = một cặp (Còn 1 chỗ)")
    void pairGetsTwoTherapists() {
        SlotDto slot = slotAt(find(twoTherapists(), coupleRoom(), List.of()), "10:00");
        assertNotNull(slot);
        assertTrue(slot.isCouple());
        assertNotEquals(slot.getTherapistAccountId(), slot.getPartnerTherapistAccountId());
        assertEquals(1, slot.getCapacity());
        assertEquals(SlotStatus.LAST_ONE, slot.getStatus());
        assertEquals(slot.getStartIso() + "|" + slot.getTherapistAccountId() + "|"
                + slot.getPartnerTherapistAccountId(), slot.getSlotValue());
        assertTrue(slot.getTherapistLabel().contains(" & "));
    }

    @Test
    @DisplayName("TC-UNIT-028 Chỉ một therapist trong ca → không có khung nào cho cặp (NO_THERAPIST)")
    void oneTherapistIsNotEnough() {
        SlotFinderResult result = find(List.of(new TherapistShift(21, "Maya Chen", at("08:00"), at("22:00"))),
                coupleRoom(), List.of());
        assertTrue(result.slots().isEmpty());
        assertEquals(SlotEmptyReason.NO_THERAPIST, result.reason());
    }

    @Test
    @DisplayName("TC-UNIT-028 Phòng đôi đã có một buổi (dù cùng villa) → hết chỗ, không ghép người lẻ")
    void occupiedSuiteIsFull() {
        // Therapist 23 không có ca hôm nay: chỉ phòng là bận
        List<OccupiedInterval> occupied = List.of(new OccupiedInterval(1, 300, 23, 41, at("10:00"), at("11:00"), 5, 7));
        SlotFinderResult result = find(twoTherapists(), coupleRoom(), occupied);
        assertNull(slotAt(result, "10:00"));
        assertNull(slotAt(result, "10:30"));
        assertEquals(SlotStatus.FULL, entryAt(result, "10:00").getStatus());
        assertNotNull(slotAt(result, "11:00"));
    }

    @Test
    @DisplayName("TC-UNIT-028 Người thứ hai đã có buổi chồng giờ → khung hiện 'Lịch của bạn' (YOUR_BOOKING)")
    void partnerBusy() {
        List<OccupiedInterval> occupied = List.of(new OccupiedInterval(2, PARTNER, 23, 31, at("10:00"), at("11:00")));
        SlotFinderResult result = find(twoTherapists(), coupleRoom(), occupied);
        assertNull(slotAt(result, "10:00"));
        assertEquals(SlotStatus.YOUR_BOOKING, entryAt(result, "10:00").getStatus());
        assertNotNull(slotAt(result, "11:00"));
    }

    @Test
    @DisplayName("TC-UNIT-028 Không có phòng sức chứa ≥ 2 → NO_ROOM")
    void needsCoupleRoom() {
        SlotFinderResult result = find(twoTherapists(),
                List.of(new TreatmentRoom(42, "Single Couples Room", "Couples Therapy", "Available", 1)), List.of());
        assertTrue(result.slots().isEmpty());
        assertEquals(SlotEmptyReason.NO_ROOM, result.reason());
    }
}
