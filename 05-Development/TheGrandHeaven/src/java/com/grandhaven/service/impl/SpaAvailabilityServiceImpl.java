package com.grandhaven.service.impl;

import com.grandhaven.constant.DayAvailability;
import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dao.TherapistScheduleDao;
import com.grandhaven.dto.request.SlotQuery;
import com.grandhaven.dto.response.OccupiedInterval;
import com.grandhaven.dto.response.SlotSearchResponse;
import com.grandhaven.model.SpaService;
import com.grandhaven.service.SpaAvailabilityService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaRoles;
import com.grandhaven.spa.support.dao.SpaServiceDao;
import com.grandhaven.spa.support.dao.TreatmentRoomDao;
import com.grandhaven.util.SpaCouples;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * SpaAvailabilityServiceImpl — UC12 Auto-Find: đọc dữ liệu thô của một ngày (Q-SHIFT, Q-ROOMS, Q-BLOCKING) rồi giao
 * cho {@link SpaSlotFinder}. Chỉ đọc, không khoá.
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12 (include từ UC11, UC15; AF11-1 gợi ý ngày khác)
 * <p>BR:      BR-01
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-002, ADR-M3-004
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → [SpaAvailabilityServiceImpl] → TherapistScheduleDao,
 *     TreatmentRoomDao, SpaSessionDao → DB (therapist_schedule, treatment_room, spa_session) → SpaSlotFinder
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaAvailabilityServiceImpl implements SpaAvailabilityService {

    private final TherapistScheduleDao scheduleDao;
    private final SpaSessionDao spaSessionDao;
    private final TreatmentRoomDao roomDao;
    private final SpaServiceDao spaServiceDao;
    private final SpaSlotFinder finder;
    private final SpaSchedulingPolicy policy;

    /**
     * Tạo Service với DAO cho trước (constructor injection — ADR-M3-005).
     *
     * @param scheduleDao   DAO ca làm của therapist ({@code therapist_schedule})
     * @param spaSessionDao DAO phiên spa ({@code spa_session})
     * @param roomDao       DAO phòng trị liệu ({@code treatment_room})
     * @param spaServiceDao DAO dịch vụ spa ({@code spa_service})
     * @param finder        thuật toán tìm khung giờ thuần
     * @param policy        cấu hình lịch spa
     */
    public SpaAvailabilityServiceImpl(TherapistScheduleDao scheduleDao, SpaSessionDao spaSessionDao,
            TreatmentRoomDao roomDao, SpaServiceDao spaServiceDao, SpaSlotFinder finder, SpaSchedulingPolicy policy) {
        this.scheduleDao = scheduleDao;
        this.spaSessionDao = spaSessionDao;
        this.roomDao = roomDao;
        this.spaServiceDao = spaServiceDao;
        this.finder = finder;
        this.policy = policy;
    }

    @Override
    public SlotSearchResponse findAvailableSlots(SlotQuery query) {
        try {
            SpaService service = spaServiceDao.findActiveById(query.spaServiceId());
            if (service == null) {
                throw new BusinessException("M3-006");
            }
            SlotFinderResult result = findForDate(query, service, query.date());
            return new SlotSearchResponse(query.date(), result.slots(), result.entries(), result.reason(), List.of());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    @Override
    public List<LocalDate> suggestNextDates(SlotQuery query, LocalDate lastAllowedDate) {
        List<LocalDate> out = new ArrayList<>();
        try {
            SpaService service = spaServiceDao.findActiveById(query.spaServiceId());
            if (service == null) {
                return out;
            }
            // UC12 AF11-1: chỉ gợi ý trong kỳ lưu trú, tối đa spa.suggest.days ngày
            for (int i = 1; i <= policy.suggestDays(); i++) {
                LocalDate date = query.date().plusDays(i);
                if (date.isAfter(lastAllowedDate)) {
                    break;
                }
                if (!findForDate(query, service, date).slots().isEmpty()) {
                    out.add(date);
                }
            }
            return out;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    @Override
    public Map<LocalDate, DayAvailability> summarizeDays(SlotQuery query, List<LocalDate> dates,
            LocalDate firstAllowed, LocalDate lastAllowed) {
        Map<LocalDate, DayAvailability> levels = new LinkedHashMap<>();
        try {
            SpaService service = spaServiceDao.findActiveById(query.spaServiceId());
            for (LocalDate date : dates) {
                boolean isInStay = !date.isBefore(firstAllowed) && !date.isAfter(lastAllowed);
                if (service == null || !isInStay) {
                    levels.put(date, DayAvailability.NONE);
                    continue;
                }
                // UC12, Q13: cùng thuật toán tìm khung giờ, chỉ đếm khung chọn được / khung hiển thị
                SlotFinderResult result = findForDate(query, service, date);
                levels.put(date, DayAvailability.of(result.bookableCount(), result.shownCount()));
            }
            return levels;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    private SlotFinderResult findForDate(SlotQuery query, SpaService service, LocalDate date) throws SQLException {
        // BR-01: đọc ca làm, phòng phù hợp và phiên đang chiếm chỗ để SpaSlotFinder ghép cặp therapist + phòng
        // (chỉ đọc, không khoá — kiểm tra lại dưới khoá khi đặt, ADR-M3-001)
        List<OccupiedInterval> occupied = spaSessionDao.findOccupyingByDate(date, query.excludeSessionId());
        if (query.excludePartnerSessionId() != null) {
            // Q14: đổi lịch cả cặp liệu trình đôi — bỏ qua cả buổi cũ của người thứ hai
            List<OccupiedInterval> others = new ArrayList<>();
            for (OccupiedInterval interval : occupied) {
                if (interval.sessionId() != query.excludePartnerSessionId()) {
                    others.add(interval);
                }
            }
            occupied = others;
        }
        // Q14: liệu trình đôi luôn tìm theo cặp (người thứ hai khác 0); dịch vụ khác luôn tìm cho một người
        int partner = SpaCouples.isCouples(service) ? query.partnerRecipientId() : 0;
        return finder.find(new SlotFinderInput(
                scheduleDao.findAvailableShiftsByDate(date, SpaRoles.THERAPIST_DB),
                roomDao.findSuitableByCategory(service.getCategory()),
                occupied,
                query.recipientGuestProfileId(),
                service.getDurationMinutes(),
                policy.slotStepMinutes(),
                policy.openTime(),
                policy.closeTime(),
                query.now().plusMinutes(policy.minLeadMinutes()),
                query.preferredTherapistId(),
                policy.therapistBreakMinutes(),
                query.roomBookingId(),
                service.getSpaServiceId(),
                partner));
    }
}
