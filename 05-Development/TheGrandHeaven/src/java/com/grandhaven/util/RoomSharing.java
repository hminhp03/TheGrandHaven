package com.grandhaven.util;

import com.grandhaven.dto.response.OccupiedInterval;
import java.time.LocalDateTime;
import java.util.List;

/**
 * RoomSharing — luật dùng chung phòng trị liệu nhiều chỗ (phòng đôi).
 *
 * <p>Phòng 1 chỗ ({@code capacity = 1}) chỉ nhận buổi khi không có buổi nào chồng lấn (I4). Phòng nhiều chỗ nhận
 * thêm buổi khi còn chỗ, và mọi buổi đang chồng lấn phải cùng dịch vụ, cùng giờ bắt đầu - kết thúc, cùng một phòng
 * villa. Nhờ vậy hai khách của cùng một villa đặt liệu pháp đôi vào cùng một giờ sẽ vào chung phòng, còn khách khác
 * villa không bị ghép vào.
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12
 * <p>BR:      BR-01 (kiểm tra phòng trước khi giữ chỗ)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSlotFinder (gợi ý khung giờ) / SpaSessionDaoImpl.isRoomAvailable() (kiểm tra dưới khoá) → [RoomSharing.fits]
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class RoomSharing {

    private RoomSharing() {
    }

    /**
     * Phòng còn nhận được buổi mới không.
     *
     * @param capacity      số chỗ của phòng ({@code treatment_room.capacity})
     * @param overlapping   các buổi đang chiếm phòng và chồng lấn với khung giờ mới
     * @param roomBookingId phòng villa của buổi mới ({@code 0} nếu không biết)
     * @param spaServiceId  dịch vụ của buổi mới
     * @param start         giờ bắt đầu buổi mới
     * @param end           giờ kết thúc buổi mới
     * @return {@code true} nếu phòng nhận được buổi mới
     */
    public static boolean fits(int capacity, List<OccupiedInterval> overlapping, int roomBookingId, int spaServiceId,
            LocalDateTime start, LocalDateTime end) {
        if (overlapping.isEmpty()) {
            return true;
        }
        // BR-01: phòng 1 chỗ đã có buổi chồng lấn → hết chỗ; phòng nhiều chỗ hết chỗ khi đủ số buổi
        if (capacity <= 1 || overlapping.size() >= capacity || roomBookingId <= 0) {
            return false;
        }
        for (OccupiedInterval other : overlapping) {
            boolean isSameJointSession = other.roomBookingId() == roomBookingId
                    && other.spaServiceId() == spaServiceId
                    && other.start().equals(start)
                    && other.end().equals(end);
            if (!isSameJointSession) {
                return false;
            }
        }
        return true;
    }
}
