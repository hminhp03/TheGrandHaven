package com.grandhaven.service;

import com.grandhaven.dto.request.SlotQuery;
import com.grandhaven.dto.response.SlotSearchResponse;
import java.time.LocalDate;
import com.grandhaven.constant.DayAvailability;
import java.util.List;
import java.util.Map;

/**
 * SpaAvailabilityService — UC12 Auto-Find (internal, được UC11 và UC15 include).
 *
 * <p>Chỉ đọc, KHÔNG khoá; kết quả là gợi ý, quyết định cuối luôn kiểm tra lại dưới khoá (ADR-M3-001).
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12 (include từ UC11, UC15)
 * <p>BR:      BR-01
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-002, ADR-M3-004
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → [SpaAvailabilityService] → SpaAvailabilityServiceImpl
 *     → TherapistScheduleDao, TreatmentRoomDao, SpaSessionDao → SpaSlotFinder
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface SpaAvailabilityService {

    /**
     * UC12 bước 1–7 — tìm cặp therapist + phòng cùng rảnh (BR-01) cho một ngày. EF12-1..3 → {@code emptyReason}.
     * Buổi nằm trọn trong một ca (Q11).
     *
     * @param query dịch vụ, ngày, người nhận, therapist ưu tiên, buổi cần loại trừ (khi đổi lịch) và thời điểm hiện tại
     * @return các khung giờ gợi ý, hoặc danh sách rỗng kèm lý do
     * @throws com.grandhaven.spa.support.BusinessException M3-006 khi dịch vụ không còn bán; M3-007 / M3-017 khi lỗi
     *                                                      database
     */
    SlotSearchResponse findAvailableSlots(SlotQuery query);

    /**
     * UC12, AF11-1 — gợi ý tối đa {@code spa.suggest.days} ngày sau {@code query.date} còn khung trống, không quá
     * {@code lastAllowedDate}.
     *
     * @param query           tiêu chí tìm như {@link #findAvailableSlots(SlotQuery)}
     * @param lastAllowedDate ngày cuối được phép (thường là ngày check-out)
     * @return các ngày còn ít nhất một khung trống (rỗng nếu dịch vụ không còn bán)
     * @throws com.grandhaven.spa.support.BusinessException M3-007 / M3-017 khi lỗi database
     */
    List<LocalDate> suggestNextDates(SlotQuery query, LocalDate lastAllowedDate);

    /**
     * UC12, Q13 — mức còn chỗ của từng ngày (chấm màu trên ô chọn ngày): còn nhiều / ít / hết.
     *
     * @param query         tiêu chí tìm như {@link #findAvailableSlots(SlotQuery)} ({@code date} bị bỏ qua)
     * @param dates         các ngày cần xếp mức (thường là dải 7 ngày trên màn hình)
     * @param firstAllowed  ngày đầu được phép (ngày nhận phòng); ngày trước đó luôn {@code NONE}
     * @param lastAllowed   ngày cuối được phép (ngày trả phòng); ngày sau đó luôn {@code NONE}
     * @return mức của từng ngày theo đúng thứ tự {@code dates}; dịch vụ không còn bán → mọi ngày {@code NONE}
     * @throws com.grandhaven.spa.support.BusinessException M3-007 / M3-017 khi lỗi database
     */
    Map<LocalDate, DayAvailability> summarizeDays(SlotQuery query, List<LocalDate> dates, LocalDate firstAllowed,
            LocalDate lastAllowed);
}
