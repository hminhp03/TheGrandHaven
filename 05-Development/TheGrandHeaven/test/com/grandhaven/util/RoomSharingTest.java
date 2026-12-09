package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.dto.response.OccupiedInterval;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Luật dùng chung phòng đôi (BR-01, I4). */
class RoomSharingTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 10, 21, 10, 0);
    private static final LocalDateTime END = START.plusMinutes(60);

    private static OccupiedInterval session(int id, int roomBooking, int service, LocalDateTime from,
            LocalDateTime to) {
        return new OccupiedInterval(id, 100 + id, 200 + id, 41, from, to, roomBooking, service);
    }

    @Test
    @DisplayName("Phòng trống luôn nhận được buổi")
    void emptyRoomFits() {
        assertTrue(RoomSharing.fits(1, List.of(), 5, 7, START, END));
        assertTrue(RoomSharing.fits(2, List.of(), 5, 7, START, END));
    }

    @Test
    @DisplayName("Phòng 1 chỗ đã có buổi chồng lấn thì không nhận thêm (I4)")
    void singleSeatRoomIsExclusive() {
        assertFalse(RoomSharing.fits(1, List.of(session(1, 5, 7, START, END)), 5, 7, START, END));
    }

    @Test
    @DisplayName("Phòng đôi nhận người thứ hai của cùng phòng villa, cùng dịch vụ, cùng giờ")
    void coupleRoomAcceptsSameVillaSameTime() {
        assertTrue(RoomSharing.fits(2, List.of(session(1, 5, 7, START, END)), 5, 7, START, END));
    }

    @Test
    @DisplayName("Phòng đôi không ghép khách của villa khác")
    void coupleRoomRejectsOtherVilla() {
        assertFalse(RoomSharing.fits(2, List.of(session(1, 5, 7, START, END)), 6, 7, START, END));
    }

    @Test
    @DisplayName("Phòng đôi không nhận buổi lệch giờ hoặc khác dịch vụ")
    void coupleRoomRejectsDifferentTimeOrService() {
        assertFalse(RoomSharing.fits(2, List.of(session(1, 5, 7, START, END)), 5, 7, START.plusMinutes(30),
                END.plusMinutes(30)));
        assertFalse(RoomSharing.fits(2, List.of(session(1, 5, 7, START, END)), 5, 8, START, END));
    }

    @Test
    @DisplayName("Phòng đôi đã đủ 2 buổi thì hết chỗ")
    void coupleRoomFull() {
        assertFalse(RoomSharing.fits(2,
                List.of(session(1, 5, 7, START, END), session(2, 5, 7, START, END)), 5, 7, START, END));
    }

    @Test
    @DisplayName("Không biết phòng villa (0) thì không được vào chung phòng")
    void unknownRoomBooking() {
        assertFalse(RoomSharing.fits(2, List.of(session(1, 0, 7, START, END)), 0, 7, START, END));
    }
}
