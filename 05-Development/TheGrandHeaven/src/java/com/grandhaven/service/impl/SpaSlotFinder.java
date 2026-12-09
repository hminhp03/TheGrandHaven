package com.grandhaven.service.impl;

import com.grandhaven.constant.SlotEmptyReason;
import com.grandhaven.constant.SlotStatus;
import com.grandhaven.dto.response.OccupiedInterval;
import com.grandhaven.dto.response.SlotDto;
import com.grandhaven.dto.response.TherapistShift;
import com.grandhaven.model.TreatmentRoom;
import com.grandhaven.util.RoomSharing;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SpaSlotFinder — UC12 tính khung giờ trong bộ nhớ (ADR-M3-002). Lớp THUẦN: không import {@code java.sql}, không gọi
 * DAO.
 *
 * <p>Quy tắc:
 * <ul>
 *   <li>Lưới bắt đầu từ {@code openTime}, bước {@code stepMinutes}, kết thúc trước hoặc đúng {@code closeTime}.</li>
 *   <li>Hai khoảng {@code [s1, e1)} và {@code [s2, e2)} chồng lấn khi {@code s1 < e2 && s2 < e1}.</li>
 *   <li>Therapist rảnh khi có MỘT ca phủ trọn {@code [t, t+d)} (Q11) và không có phiên nào của therapist đó chạm vào
 *       {@code [t − nghỉ, t + d + nghỉ)} — tức giữa hai buổi liền nhau luôn có ít nhất {@code therapistBreakMinutes}
 *       phút giải lao (Q12). Phòng và người nhận không áp khoảng nghỉ.</li>
 *   <li>Phòng rảnh khi không có phiên chồng lấn. Bỏ khung người nhận đã có phiên, khung trước {@code earliestStart}.</li>
 *   <li>Chọn therapist: người khách ưu tiên → ít phiên nhất trong ngày → nếu nhiều người bằng nhau thì xoay vòng theo
 *       thứ tự khung giờ (khung thứ k lấy người thứ {@code k mod n} trong nhóm, xếp theo {@code account_id}). Nhờ vậy các
 *       khung liền nhau gợi ý những therapist khác nhau và việc được chia đều cho mọi người trong ca (Q12).</li>
 *   <li>Q13: số chỗ của khung = min(số therapist rảnh, số phòng đúng hạng mục còn trống) — mỗi phòng 1 chỗ (I4).
 *       Lưới hiển thị gồm mọi khung có ít nhất một ca phủ trọn (sau {@code earliestStart}): còn ≥ 2 chỗ →
 *       {@code AVAILABLE}, 1 chỗ → {@code LAST_ONE}, 0 chỗ → {@code FULL}, người nhận đã có buổi chồng lấn →
 *       {@code YOUR_BOOKING}. Khung không có ca nào phủ trọn thì không hiện.</li>
 * </ul>
 * Kết quả chỉ là GỢI Ý; quyết định cuối luôn kiểm tra lại dưới khoá (ADR-M3-001).
 *
 * <p>Layer:   Service (thuần)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12
 * <p>BR:      BR-01 (chọn cặp therapist + phòng cùng rảnh), Data BR #6
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-002 · Spec: Q11 (buổi nằm trọn trong một ca làm), Q12 (nghỉ 15′ giữa hai buổi, chia đều việc),
 * Q13 (trạng thái khung giờ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAvailabilityServiceImpl → SlotFinderInput → [SpaSlotFinder].find() → SlotFinderResult
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaSlotFinder {

    /**
     * Data BR #6: chồng lấn theo khoảng nửa mở. Kết thúc 11:00 không chặn bắt đầu 11:00.
     *
     * @param start1 đầu khoảng thứ nhất
     * @param end1   cuối khoảng thứ nhất (không tính)
     * @param start2 đầu khoảng thứ hai
     * @param end2   cuối khoảng thứ hai (không tính)
     * @return {@code true} khi {@code [start1, end1)} và {@code [start2, end2)} giao nhau
     */
    // [GIẢI THÍCH] Hai khoảng [s1, e1) và [s2, e2) chồng nhau khi s1 < e2 VÀ s2 < e1.
    // Ví dụ 10:00–11:00 và 11:00–12:00 KHÔNG chồng (11:00 < 11:00 là sai) -> buổi sau được bắt đầu ngay khi buổi trước hết.
    public static boolean overlaps(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2,
            LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    /**
     * UC12 bước 1–7 — duyệt lưới giờ của một ngày, giữ các khung có cặp therapist + phòng cùng rảnh (BR-01) và trạng
     * thái của mọi khung trong giờ có ca (Q13).
     *
     * @param input dữ liệu thô của MỘT ngày (ca làm, phòng, phiên đang chiếm chỗ, cấu hình lưới)
     * @return các khung gợi ý + lưới hiển thị; khi không còn khung chọn được kèm lý do EF12-1..3
     *         ({@code NO_THERAPIST} / {@code NO_ROOM} / {@code NO_PAIR})
     */
    // [GIẢI THÍCH] Thuật toán tìm giờ: đi từ giờ mở cửa, mỗi bước 30 phút, tới khi giờ kết thúc vượt giờ đóng cửa.
    // Với từng khung: (1) bỏ nếu trước giờ sớm nhất (now + 60 phút); (2) người dùng đã có buổi trùng -> "YOUR_BOOKING";
    // (3) đếm therapist rảnh + phòng trống; đủ cả hai -> khung đặt được, chọn sẵn 1 therapist; thiếu -> "Hết chỗ".
    // [GIẢI THÍCH] NÓI GỌN: một khung giờ chỉ hiện "đặt được" khi cùng lúc có (a) người dùng chưa có buổi trùng, (b) đủ therapist có ca phủ
    // trọn khung và không bận (tính cả 15 phút nghỉ), (c) đủ phòng trị liệu trống. Thiếu một trong ba thì khung vẫn hiện
    // nhưng xám "Hết chỗ" (nếu có ca). Kết quả chỉ để GỢI Ý — lúc bấm Confirm, engine kiểm lại dưới khoá.
    public SlotFinderResult find(SlotFinderInput input) {
        if (input.shifts() == null || input.shifts().isEmpty()) {
            return new SlotFinderResult(List.of(), SlotEmptyReason.NO_THERAPIST, List.of());
        }
        LocalDate day = input.shifts().get(0).start().toLocalDate();
        Map<Integer, String> names = new LinkedHashMap<>();
        for (TherapistShift shift : input.shifts()) {
            names.putIfAbsent(shift.therapistAccountId(), shift.therapistName());
        }
        // [GIẢI THÍCH] load = số buổi đã có trong ngày của mỗi therapist -> dùng để chia việc đều (ưu tiên người ít buổi).
        Map<Integer, Integer> load = new HashMap<>();
        for (OccupiedInterval occupied : input.occupied()) {
            load.merge(occupied.therapistAccountId(), 1, Integer::sum);
        }

        List<SlotDto> slots = new ArrayList<>();
        List<SlotDto> entries = new ArrayList<>();
        boolean hasAnyTherapist = false;
        boolean hasAnyRoom = false;
        LocalDateTime close = day.atTime(input.closeTime());
        int ordinal = -1;   // thứ tự khung trên lưới (tính từ openTime) — dùng để xoay vòng khi hoà nhau
        // [GIẢI THÍCH] Vòng lặp lưới giờ: slotStart = 09:00, 09:30, 10:00... dừng khi slotStart + thời lượng > giờ đóng cửa.
        for (LocalDateTime slotStart = day.atTime(input.openTime());
                !slotStart.plusMinutes(input.durationMinutes()).isAfter(close);
                slotStart = slotStart.plusMinutes(input.stepMinutes())) {
            ordinal++;
            LocalDateTime end = slotStart.plusMinutes(input.durationMinutes());
            if (input.earliestStart() != null && slotStart.isBefore(input.earliestStart())) {
                continue;
            }
            // Q13: khung không có ca nào phủ trọn thì không hiện trên lưới
            boolean isInShift = anyShiftCovers(input, names, slotStart, end);
            if (recipientBusy(input, slotStart, end)) {
                if (isInShift) {
                    entries.add(SlotDto.unavailable(ordinal, slotStart, end, SlotStatus.YOUR_BOOKING, 0, 0));
                }
                continue;
            }
            List<Integer> freeTherapists = freeTherapists(input, names, slotStart, end);
            // Q14: liệu trình đôi cần HAI therapist rảnh và MỘT phòng đôi trống hẳn cho cả cặp
            // [GIẢI THÍCH] Buổi thường cần 1 therapist + 1 phòng; liệu trình đôi cần 2 therapist + 1 phòng đôi trống hẳn.
            int therapistsNeeded = input.isCouple() ? 2 : 1;
            int freeRoomCount = input.isCouple() ? countFreeCoupleRooms(input, slotStart, end)
                    : countFreeRooms(input, slotStart, end);
            hasAnyTherapist |= freeTherapists.size() >= therapistsNeeded;
            hasAnyRoom |= freeRoomCount > 0;
            // BR-01: chỉ gợi ý khung có CẢ therapist và phòng cùng rảnh
            if (freeTherapists.size() >= therapistsNeeded && freeRoomCount > 0) {
                // [GIẢI THÍCH] Chọn therapist cho khung này (xem hàm choose bên dưới). Khách thấy tên người được chọn trên ô giờ.
                int chosen = choose(freeTherapists, input.preferredTherapistId(), load, ordinal);
                SlotDto slot;
                if (input.isCouple()) {
                    List<Integer> others = new ArrayList<>(freeTherapists);
                    others.remove(Integer.valueOf(chosen));
                    int second = choose(others, null, load, ordinal);
                    slot = SlotDto.bookablePair(ordinal, slotStart, end, chosen, names.get(chosen), second,
                            names.get(second), freeTherapists.size(), freeRoomCount);
                } else {
                    slot = SlotDto.bookable(ordinal, slotStart, end, chosen, names.get(chosen),
                            freeTherapists.size(), freeRoomCount);
                }
                slots.add(slot);
                entries.add(slot);
            } else if (isInShift) {
                // Q13: trong giờ có ca nhưng hết cặp therapist + phòng → hiện "Hết chỗ"
                entries.add(SlotDto.unavailable(ordinal, slotStart, end, SlotStatus.FULL, freeTherapists.size(),
                        freeRoomCount));
            }
        }
        // [GIẢI THÍCH] Không có khung nào -> trả lý do để JSP hiện đúng câu: không có therapist / không có phòng / không có cặp nào khớp.
        if (!slots.isEmpty()) {
            return new SlotFinderResult(slots, SlotEmptyReason.NONE, entries);
        }
        if (!hasAnyTherapist) {
            return new SlotFinderResult(slots, SlotEmptyReason.NO_THERAPIST, entries);
        }
        if (!hasAnyRoom) {
            return new SlotFinderResult(slots, SlotEmptyReason.NO_ROOM, entries);
        }
        return new SlotFinderResult(slots, SlotEmptyReason.NO_PAIR, entries);
    }

    /** UC12: người nhận (với liệu trình đôi: một trong hai người) đã có phiên chồng lấn thì bỏ khung (I5). */
    private static boolean recipientBusy(SlotFinderInput input, LocalDateTime slotStart, LocalDateTime end) {
        for (OccupiedInterval occupied : input.occupied()) {
            boolean isOneOfUs = occupied.recipientGuestProfileId() == input.recipientId()
                    || (input.isCouple() && occupied.recipientGuestProfileId() == input.partnerRecipientId());
            if (isOneOfUs && overlaps(occupied.start(), occupied.end(), slotStart, end)) {
                return true;
            }
        }
        return false;
    }

    private static List<Integer> freeTherapists(SlotFinderInput input, Map<Integer, String> names,
            LocalDateTime slotStart, LocalDateTime end) {
        List<Integer> out = new ArrayList<>();
        for (Integer therapist : names.keySet()) {
            if (coveredByOneShift(input, therapist, slotStart, end)
                    && !therapistBusy(input, therapist, slotStart, end)) {
                out.add(therapist);
            }
        }
        return out;
    }

    /** Q13: có ít nhất một therapist có MỘT ca phủ trọn khung (không xét buổi đã đặt). */
    private static boolean anyShiftCovers(SlotFinderInput input, Map<Integer, String> names, LocalDateTime slotStart,
            LocalDateTime end) {
        for (Integer therapist : names.keySet()) {
            if (coveredByOneShift(input, therapist, slotStart, end)) {
                return true;
            }
        }
        return false;
    }

    /** Q11 / I12: buổi phải nằm trọn trong MỘT ca (không ghép hai ca liên tiếp). */
    private static boolean coveredByOneShift(SlotFinderInput input, int therapist, LocalDateTime slotStart,
            LocalDateTime end) {
        for (TherapistShift shift : input.shifts()) {
            // [GIẢI THÍCH] Buổi phải nằm TRỌN trong một ca: ca bắt đầu <= giờ bắt đầu VÀ giờ kết thúc <= ca kết thúc.
            if (shift.therapistAccountId() == therapist && !shift.start().isAfter(slotStart)
                    && !end.isAfter(shift.end())) {
                return true;
            }
        }
        return false;
    }

    /** BR-01, Q12: phiên đã có được nới thêm khoảng nghỉ ở hai đầu trước khi so chồng lấn. */
    private static boolean therapistBusy(SlotFinderInput input, int therapist, LocalDateTime slotStart,
            LocalDateTime end) {
        // [GIẢI THÍCH] Therapist bận nếu buổi cũ (nới thêm 15 phút nghỉ mỗi đầu) chồng với khung đang xét.
        // Ví dụ buổi cũ 10:00–11:00 -> coi như bận 09:45–11:15 -> khung 11:00 không được, 11:30 được.
        int breakMinutes = Math.max(0, input.therapistBreakMinutes());
        for (OccupiedInterval occupied : input.occupied()) {
            if (occupied.therapistAccountId() == therapist
                    && overlaps(occupied.start().minusMinutes(breakMinutes), occupied.end().plusMinutes(breakMinutes),
                    slotStart, end)) {
                return true;
            }
        }
        return false;
    }

    /**
     * BR-01 (I4): đếm phòng rảnh — phòng rảnh khi không có phiên nào chồng lấn (phòng không áp khoảng nghỉ). Mỗi
     * phòng 1 chỗ — chỉ nhận MỘT buổi tại một thời điểm, nên chỉ cần một phiên chồng lấn là phòng bận; không đọc
     * {@code treatment_room.capacity}.
     */
    private static int countFreeRooms(SlotFinderInput input, LocalDateTime slotStart, LocalDateTime end) {
        int freeRoomCount = 0;
        for (TreatmentRoom room : input.rooms()) {
            List<OccupiedInterval> overlapping = new ArrayList<>();
            for (OccupiedInterval occupied : input.occupied()) {
                if (occupied.treatmentRoomId() == room.getTreatmentRoomId()
                        && overlaps(occupied.start(), occupied.end(), slotStart, end)) {
                    overlapping.add(occupied);
                }
            }
            // BR-01: phòng 1 chỗ cần trống hẳn; phòng đôi còn nhận được buổi cùng giờ của cùng phòng villa
            // [GIẢI THÍCH] Phòng 1 chỗ: phải trống hẳn. Phòng đôi: còn nhận thêm buổi cùng giờ, cùng dịch vụ, cùng phòng villa.
            if (RoomSharing.fits(room.getCapacity(), overlapping, input.roomBookingId(), input.spaServiceId(),
                    slotStart, end)) {
                freeRoomCount++;
            }
        }
        return freeRoomCount;
    }

    /**
     * Q14: đếm phòng đôi ({@code capacity >= 2}) còn TRỐNG HẲN trong khung — cả cặp được ghi cùng lúc nên phòng đôi
     * không nhận ghép thêm người lẻ.
     */
    private static int countFreeCoupleRooms(SlotFinderInput input, LocalDateTime slotStart, LocalDateTime end) {
        int freeRoomCount = 0;
        for (TreatmentRoom room : input.rooms()) {
            if (room.getCapacity() < 2) {
                continue;
            }
            boolean isEmpty = true;
            for (OccupiedInterval occupied : input.occupied()) {
                if (occupied.treatmentRoomId() == room.getTreatmentRoomId()
                        && overlaps(occupied.start(), occupied.end(), slotStart, end)) {
                    isEmpty = false;
                    break;
                }
            }
            if (isEmpty) {
                freeRoomCount++;
            }
        }
        return freeRoomCount;
    }

    /** Ưu tiên → ít phiên nhất trong ngày → xoay vòng trong nhóm hoà nhau theo thứ tự khung giờ (Q12). */
    // [GIẢI THÍCH] NÓI GỌN: chia việc công bằng: khách có chọn therapist thì ưu tiên người đó; không thì lấy người ít buổi nhất hôm đó;
    // nhiều người bằng nhau thì xoay vòng theo thứ tự khung giờ, để các khung liền nhau không dồn hết cho một người.
    private static int choose(List<Integer> freeTherapists, Integer preferred, Map<Integer, Integer> load,
            int ordinal) {
        // [GIẢI THÍCH] Thứ tự chọn therapist: (1) người khách ưu tiên nếu rảnh; (2) người ít buổi nhất trong ngày;
        // (3) nhiều người hoà nhau -> xoay vòng theo thứ tự khung giờ (floorMod) để không dồn hết cho một người.
        if (preferred != null && freeTherapists.contains(preferred)) {
            return preferred;
        }
        int minLoad = Integer.MAX_VALUE;
        for (Integer therapistId : freeTherapists) {
            minLoad = Math.min(minLoad, load.getOrDefault(therapistId, 0));
        }
        List<Integer> tied = new ArrayList<>();
        for (Integer therapistId : freeTherapists) {
            if (load.getOrDefault(therapistId, 0) == minLoad) {
                tied.add(therapistId);
            }
        }
        tied.sort(Comparator.naturalOrder());
        // [GIẢI THÍCH] floorMod(ordinal, n): khung thứ 0 chọn người 0, khung 1 chọn người 1... hết danh sách thì quay lại đầu.
        return tied.get(Math.floorMod(ordinal, tied.size()));
    }
}
