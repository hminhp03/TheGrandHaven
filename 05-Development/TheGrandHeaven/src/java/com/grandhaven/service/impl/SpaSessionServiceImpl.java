package com.grandhaven.service.impl;

import com.grandhaven.constant.DayAvailability;
import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaBookingMode;
import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dto.request.GuestSlotRequest;
import com.grandhaven.dto.request.PaidSpaBookingRequest;
import com.grandhaven.dto.request.SlotQuery;
import com.grandhaven.dto.request.SpaBookingRequest;
import com.grandhaven.dto.request.SpaRescheduleRequest;
import com.grandhaven.dto.response.GuestSessionRow;
import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.dto.response.SlotSearchResponse;
import com.grandhaven.dto.response.SpaBookingPageResponse;
import com.grandhaven.dto.response.SpaInclusion;
import com.grandhaven.dto.response.SpaIncludedServiceDto;
import com.grandhaven.dto.response.SpaMemberChoice;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.dto.response.SpaStayChoice;
import com.grandhaven.model.SpaService;
import com.grandhaven.model.SpaSession;
import com.grandhaven.service.SpaAvailabilityService;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.RecipientKey;
import com.grandhaven.spa.support.SpaCrypto;
import com.grandhaven.spa.support.dao.ActiveStay;
import com.grandhaven.spa.support.dao.HealthProfileDao;
import com.grandhaven.spa.support.dao.RetreatPackageDao;
import com.grandhaven.spa.support.dao.RoomBookingDao;
import com.grandhaven.spa.support.dao.SpaServiceDao;
import com.grandhaven.util.SpaCouples;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * SpaSessionServiceImpl — khách tự đặt spa (UC11, mở rộng buổi trả phí, AF11-1, AF11-2). Tài khoản có thể có nhiều
 * phòng Checked-In: khách chọn phòng ở màn chọn phòng và {@code roomBookingId} đi theo mọi bước, nhưng KHÔNG BAO GIỜ
 * được tin — {@link #requireStay(int, Integer)} luôn kiểm tra khách là người đặt hoặc thành viên của phòng và phòng
 * còn Checked-In (ADR-M3-007). Buổi đổi / huỷ lấy phòng từ chính buổi đó.
 *
 * <p>Người dùng liệu trình: người đặt phòng và các thành viên cùng phòng dùng chung quỹ buổi trong gói của phòng; khách
 * chọn ai sẽ dùng liệu trình ({@code recipientGuestProfileId}, mặc định là chính mình) và đặt hộ được cho nhau. Người
 * nhận chỉ là LỰA CHỌN: {@link #recipientOf} luôn kiểm tra người đó thuộc đúng phòng (M3-014). Thành viên của phòng
 * xem, đổi và huỷ được buổi của nhau; hồ sơ sức khoẻ, trùng giờ và danh sách therapist vẫn tính theo NGƯỜI NHẬN, còn
 * người thao tác ghi vào {@code audit_log} (actorAccountId).
 *
 * <p>Buổi trả phí (Q6, sửa 2026-10-14): đặt được bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong
 * gói (M3-018).
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-1, AF11-2, EF11-2, mở rộng buổi trả phí), UC12 (tìm slot qua SpaAvailabilityService)
 * <p>BR:      BR-01, BR-02, BR-07, Data BR #5, Data BR #9 (qua SpaBookingEngine)
 * <p>Actor:   Guest
 *
 * <p>ADR: ADR-M3-001, -002, -005, -006, -007
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → ScheduleSpaSessionServlet / RescheduleSpaSessionServlet / CancelSpaSessionServlet
 *       → [SpaSessionServiceImpl] → SpaBookingEngine → SpaSessionDao / SpaResourceLockDao
 *       → DB (spa_session, folio_line_item, audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaSessionServiceImpl implements SpaSessionService {

    private final RoomBookingDao roomBookingDao;
    private final RetreatPackageDao packageDao;
    private final SpaServiceDao spaServiceDao;
    private final SpaSessionDao spaSessionDao;
    private final HealthProfileDao healthDao;
    private final SpaAvailabilityService availability;
    private final SpaBookingEngine engine;
    private final CreditCalculator credit;
    private final SpaSchedulingPolicy policy;
    private final SpaTransaction tx;
    private final Clock clock;

    SpaSessionServiceImpl(RoomBookingDao roomBookingDao, RetreatPackageDao packageDao, SpaServiceDao spaServiceDao,
            SpaSessionDao spaSessionDao, HealthProfileDao healthDao, SpaAvailabilityService availability,
            SpaBookingEngine engine, CreditCalculator credit, SpaSchedulingPolicy policy, SpaTransaction tx,
            Clock clock) {
        this.roomBookingDao = roomBookingDao;
        this.packageDao = packageDao;
        this.spaServiceDao = spaServiceDao;
        this.spaSessionDao = spaSessionDao;
        this.healthDao = healthDao;
        this.availability = availability;
        this.engine = engine;
        this.credit = credit;
        this.policy = policy;
        this.tx = tx;
        this.clock = clock;
    }

    @Override
    public SpaBookingPageResponse getBookingPage(int guestProfileId, Integer roomBookingId) {
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            // UC11: bước 1 — phòng đang ở, dịch vụ trong gói và số buổi còn lại của phòng (D3)
            ActiveStay stay = requireStay(guestProfileId, roomBookingId);
            CreditView creditView = creditView(stay, correlationId);
            // Q6 (sửa 2026-10-14): dịch vụ trả phí luôn hiện; dịch vụ còn đặt được trong gói gắn cờ includedAvailable
            List<PaidServiceDto> paidServices = new ArrayList<>();
            for (SpaService spaService : spaServiceDao.findAllActive()) {
                paidServices.add(SpaMapper.toPaid(spaService,
                        creditView.includedAvailable().contains(spaService.getSpaServiceId())));
            }
            LocalDate today = now.toLocalDate();
            LocalDate firstBookable = today.isAfter(stay.checkInDate()) ? today : stay.checkInDate();
            // Lịch của CẢ PHÒNG đang chọn (mọi người dùng liệu trình trong phòng, mỗi buổi kèm tên người nhận); các
            // phòng khác của tài khoản không lẫn vào (ADR-M3-007)
            List<RoomPerson> people = roomPeople(stay.roomBookingId());
            Map<Integer, String> names = namesOf(people);
            List<SpaSessionResponse> mySessions = new ArrayList<>();
            for (GuestSessionRow row : roomUpcoming(stay.roomBookingId(), people, now)) {
                mySessions.add(SpaMapper.toResponse(row, policy, now, names.get(row.recipientKey())));
            }
            int stayCount = roomBookingDao.findActiveStaysForGuest(guestProfileId).size();
            return new SpaBookingPageResponse(stay.villaNumber(), creditView.included(), creditView.remaining(),
                    creditView.services(), paidServices, mySessions, stay.checkInDate(), stay.checkOutDate(),
                    firstBookable, stay.lastSpaDay(), stay.roomBookingId(), stay.bookingCode(),
                    packageDao.findPackageName(stay.packageId()), Math.max(1, stayCount),
                    Math.max(1, people.size()));
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    @Override
    public List<SpaStayChoice> listStays(int guestProfileId) {
        if (guestProfileId <= 0) {
            throw new BusinessException("M3-002");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            List<ActiveStay> stays = roomBookingDao.findActiveStaysForGuest(guestProfileId);
            if (stays.isEmpty()) {
                throw new BusinessException("M3-002");   // Q7: chỉ đặt sau khi check-in
            }
            LocalDate today = now.toLocalDate();
            List<SpaStayChoice> choices = new ArrayList<>();
            for (ActiveStay stay : stays) {
                // Mỗi phòng tính hạn mức riêng — không dùng chung số buổi giữa các phòng (ADR-M3-007)
                CreditView creditView = creditView(stay, correlationId);
                // Số buổi sắp tới của CẢ PHÒNG (mọi người dùng liệu trình trong phòng)
                int upcomingCount = roomUpcoming(stay.roomBookingId(), roomPeople(stay.roomBookingId()), now).size();
                LocalDate firstBookable = today.isAfter(stay.checkInDate()) ? today : stay.checkInDate();
                choices.add(new SpaStayChoice(stay.roomBookingId(), stay.villaNumber(), stay.bookingCode(),
                        packageDao.findPackageName(stay.packageId()), stay.checkInDate(), stay.checkOutDate(),
                        stay.guestCount(), stay.nights(), creditView.included(), creditView.remaining(),
                        creditView.services(), upcomingCount, !firstBookable.isAfter(stay.lastSpaDay())));
            }
            return choices;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    @Override
    public List<SpaMemberChoice> listMembers(int guestProfileId, Integer roomBookingId) {
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            ActiveStay stay = requireStay(guestProfileId, roomBookingId);
            List<RoomPerson> people = roomPeople(stay.roomBookingId());
            List<GuestSessionRow> upcoming = roomUpcoming(stay.roomBookingId(), people, now);
            // BR-03: chỉ ĐẾM hồ sơ thể chất đã chia sẻ của từng người — không đọc nội dung, chỉ để cảnh báo mềm.
            // Khách chỉ có bản khai lưu trú: có hồ sơ khi người đặt phòng đã nhập hộ, nếu không là "chưa có hồ sơ"
            Map<Integer, Boolean> missingProfile = new HashMap<>();
            tx.read(correlationId, conn -> {
                for (RoomPerson person : people) {
                    if (person.account()) {
                        missingProfile.put(person.key(), healthDao.countSharedPhysical(conn, person.key()) <= 0);
                    } else {
                        // Khách chỉ có tên: hồ sơ (nếu có) do người đặt phòng nhập hộ, gắn với bản khai lưu trú
                        missingProfile.put(person.key(), healthDao.countSharedPhysicalByDeclaration(conn,
                                RecipientKey.declarationId(person.key())) <= 0);
                    }
                }
                return null;
            });
            List<SpaMemberChoice> choices = new ArrayList<>();
            for (RoomPerson person : people) {
                int upcomingCount = 0;
                for (GuestSessionRow row : upcoming) {
                    if (row.recipientKey() == person.key()) {
                        upcomingCount++;
                    }
                }
                choices.add(new SpaMemberChoice(person.key(), person.name(), person.booker(),
                        person.key() == guestProfileId, missingProfile.getOrDefault(person.key(), true),
                        upcomingCount));
            }
            // Chính khách đứng đầu (lựa chọn mặc định), rồi tới người đặt phòng; sort ổn định giữ thứ tự còn lại
            choices.sort(Comparator.comparing((SpaMemberChoice c) -> !c.isSelf())
                    .thenComparing(c -> !c.isBooker()));
            return choices;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    /** Hạn mức gói của một phòng: tổng, còn lại, từng dịch vụ trong gói và các dịch vụ còn đặt được bằng buổi gói. */
    private record CreditView(int included, int remaining, List<SpaIncludedServiceDto> services,
            java.util.Set<Integer> includedAvailable) {
    }

    private CreditView creditView(ActiveStay stay, String correlationId) throws SQLException {
        // Hạn mức = gói × số khách × số đêm (PackageCredits); gói không có dòng spa → số cố định cũ
        PackageCredits credits = PackageCredits.load(packageDao, stay.packageId(), stay.guestCount(),
                stay.nights(), stay.coveredGuests());
        int included = credits.total();
        List<SpaInclusion> inclusions = credits.inclusions();
        int[] usedTotal = new int[1];
        java.util.Set<Integer> includedAvailable = new java.util.HashSet<>();
        List<SpaIncludedServiceDto> services = tx.read(correlationId, conn -> {
            usedTotal[0] = spaSessionDao.countIncludedUsed(conn, stay.roomBookingId());
            List<SpaIncludedServiceDto> serviceRows = new ArrayList<>();
            for (SpaInclusion inclusion : inclusions) {
                int usedForService = spaSessionDao.countIncludedUsedByService(conn, stay.roomBookingId(),
                        inclusion.spaServiceId());
                // Q14: liệu trình đôi đặt theo cặp → còn đặt được trong gói khi còn ít nhất 2 buổi
                CreditStatus creditStatus = credit.remaining(included, usedTotal[0], inclusion.quantity(),
                        usedForService, SpaCouples.sessionsNeeded(inclusion.category()));
                if (creditStatus.includedBookable()) {
                    includedAvailable.add(inclusion.spaServiceId());
                }
                serviceRows.add(new SpaIncludedServiceDto(inclusion.spaServiceId(), inclusion.serviceName(),
                        inclusion.durationMinutes(), inclusion.quantity(),
                        Math.max(0, creditStatus.remainingForService())));
            }
            return serviceRows;
        });
        CreditStatus roomCredit = credit.remaining(included, usedTotal[0], 0, 0);
        return new CreditView(included, Math.max(0, roomCredit.remainingTotal()), services, includedAvailable);
    }

    @Override
    public SlotSearchResponse findSlots(int guestProfileId, GuestSlotRequest request) {
        if (request == null || request.spaServiceId() <= 0 || request.date() == null || request.mode() == null) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            ActiveStay stay = requireStay(guestProfileId, request.roomBookingId());
            // UC11: chỉ tìm slot trong kỳ lưu trú
            if (request.date().isBefore(stay.checkInDate()) || request.date().isAfter(stay.lastSpaDay())) {
                throw new BusinessException("M3-002");
            }
            SpaService service = spaServiceDao.findActiveById(request.spaServiceId());
            if (service == null) {
                throw new BusinessException("M3-006");
            }
            int recipientId = guestProfileId;
            if (request.excludeSessionId() != null) {
                // AF11-2: đổi lịch (L22) — buổi của phòng này (đặt hộ cho nhau), còn đổi được; bỏ qua kiểm tra hạn mức
                GuestSessionRow sessionRow = findSessionForMember(guestProfileId, request.excludeSessionId());
                if (sessionRow == null || sessionRow.spaServiceId() != request.spaServiceId()
                        || sessionRow.roomBookingId() != stay.roomBookingId()) {
                    throw new BusinessException("M3-003");   // buổi của phòng khác không đổi được ở đây
                }
                if (!SpaSessionStatus.SCHEDULED.toDbValue().equals(sessionRow.sessionStatus())) {
                    throw new BusinessException("M3-009");
                }
                if (!policy.canChange(sessionRow.startTime(), now)) {
                    throw new BusinessException("M3-008");
                }
                recipientId = sessionRow.recipientKey();   // đổi giờ: người dùng liệu trình giữ nguyên
            } else {
                recipientId = recipientOf(stay, guestProfileId, request.recipientGuestProfileId());
                checkModeAllowed(stay, request.mode(), service, correlationId);
            }
            // UC12: hệ thống tìm cặp therapist + phòng còn trống cho NGƯỜI NHẬN; AF11-1: gợi ý ngày khác khi hết slot
            SlotQuery query = coupleQuery(new SlotQuery(request.spaServiceId(), request.date(), recipientId,
                    request.preferredTherapistId(), request.excludeSessionId(), now, stay.roomBookingId()),
                    service, stay, recipientId, request, correlationId);
            return withSuggestions(availability.findAvailableSlots(query), query, stay.lastSpaDay());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    @Override
    public Map<LocalDate, DayAvailability> getDayAvailability(int guestProfileId, GuestSlotRequest request,
            List<LocalDate> dates) {
        if (request == null || request.spaServiceId() <= 0 || dates == null) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        try {
            ActiveStay stay = requireStay(guestProfileId, request.roomBookingId());
            int recipientId;
            if (request.excludeSessionId() != null) {
                GuestSessionRow sessionRow = findSessionForMember(guestProfileId, request.excludeSessionId());
                if (sessionRow == null || sessionRow.roomBookingId() != stay.roomBookingId()) {
                    throw new BusinessException("M3-003");
                }
                recipientId = sessionRow.recipientKey();
            } else {
                recipientId = recipientOf(stay, guestProfileId, request.recipientGuestProfileId());
            }
            // UC12, Q13: mức còn chỗ chỉ tính trong kỳ lưu trú, cùng người nhận và buổi đang đổi lịch như findSlots()
            SlotQuery query = new SlotQuery(request.spaServiceId(), stay.checkInDate(), recipientId,
                    request.preferredTherapistId(), request.excludeSessionId(), LocalDateTime.now(clock),
                    stay.roomBookingId());
            SpaService service = spaServiceDao.findActiveById(request.spaServiceId());
            if (service != null) {
                query = coupleQuery(query, service, stay, recipientId, request, correlationId);
            }
            return availability.summarizeDays(query, dates, stay.checkInDate(), stay.lastSpaDay());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    @Override
    public SpaSessionResponse bookIncludedSession(int guestProfileId, int actorAccountId, SpaBookingRequest request) {
        if (request == null) {
            throw new BusinessException("M3-001");
        }
        return book(guestProfileId, actorAccountId, BookingCommand.Kind.INCLUDED, request.spaServiceId(),
                request.startTime(), request.therapistAccountId(), request.notes(), null, request.roomBookingId(),
                request.recipientGuestProfileId(), request.bookedByKey(), request.partnerGuestProfileId(),
                request.partnerTherapistAccountId());
    }

    @Override
    public SpaSessionResponse bookPaidSession(int guestProfileId, int actorAccountId, PaidSpaBookingRequest request) {
        if (request == null || request.paymentMode() == null) {
            throw new BusinessException("M3-001");
        }
        return book(guestProfileId, actorAccountId, BookingCommand.Kind.PAID, request.spaServiceId(),
                request.startTime(), request.therapistAccountId(), request.notes(), request.paymentMode(),
                request.roomBookingId(), request.recipientGuestProfileId(), request.bookedByKey(),
                request.partnerGuestProfileId(), request.partnerTherapistAccountId());
    }

    /**
     * UC11 (buổi trong gói) và mở rộng buổi trả phí (Q6) — dùng chung một luồng khoá + ghi qua
     * {@link SpaBookingEngine} (BR-01, BR-07).
     */
    // [GIẢI THÍCH] Đặt buổi (gọi từ bookIncludedSession / bookPaidSession). Kiểm đầu vào (M3-001), phòng check-in, người nhận
    // (M3-014) và người đặt (M3-020) thuộc phòng, giờ hợp lệ (M3-010 / M3-002) -> rồi mở MỘT transaction:
    // engine.lockAndValidate (khoá + kiểm lại) -> giới hạn 3 buổi/ngày (M3-024) -> INSERT -> trả phí thì ghi dòng phí.
    // [GIẢI THÍCH] NÓI GỌN: chia 2 giai đoạn. Giai đoạn 1 (chưa khoá, kiểm nhanh): đầu vào đủ, có phòng Checked-In, người dùng và người đặt
    // đều ở phòng, dịch vụ còn bán, giờ hợp lệ (giờ mở cửa, đặt trước 60 phút, trong kỳ lưu trú); mã hoá ghi chú.
    // Giai đoạn 2 (một transaction): engine khoá tài nguyên và kiểm LẠI mọi luật -> giới hạn 3 buổi/ngày -> INSERT
    // -> buổi trả phí ghi dòng phí. Bất kỳ bước nào lỗi thì rollback, DB không có dữ liệu dở dang.
    private SpaSessionResponse book(int guestProfileId, int actorAccountId, BookingCommand.Kind kind,
            int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes, PaymentMode paymentMode,
            Integer roomBookingId, Integer requestedRecipientId, Integer requestedBookedBy, Integer requestedPartner,
            int partnerTherapistAccountId) {
        // [GIẢI THÍCH] Kiểm đầu vào: thiếu dịch vụ / giờ / therapist, hoặc ghi chú dài quá 500 ký tự -> M3-001.
        if (spaServiceId <= 0 || startTime == null || therapistAccountId <= 0) {
            throw new BusinessException("M3-001");
        }
        String trimmedNotes = notes == null ? null : notes.trim();
        if (trimmedNotes != null && trimmedNotes.length() > policy.notesMaxLength()) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            // [GIẢI THÍCH] requireStay: khách phải có phòng Checked-In (M3-002); nhiều phòng mà chưa chọn -> M3-019.
            ActiveStay stay = requireStay(guestProfileId, roomBookingId);
            List<RoomPerson> people = roomPeople(stay.roomBookingId());
            // Người dùng liệu trình: chính khách hoặc một thành viên của phòng (đặt hộ) — luôn kiểm tra lại (M3-014)
            int recipientId = recipientOf(people, guestProfileId, requestedRecipientId);
            // Q25: người đặt lịch — chọn trong CHÍNH danh sách người ở phòng này (kể cả khách chỉ có tên) (M3-020)
            int bookedByKey = bookedByOf(people, guestProfileId, requestedBookedBy);
            SpaService service = spaServiceDao.findActiveById(spaServiceId);
            if (service == null) {
                throw new BusinessException("M3-006");
            }
            // [GIẢI THÍCH] Luật giờ: trong giờ mở cửa 09:00–22:00, đặt trước ít nhất 60 phút, nằm trong kỳ lưu trú -> sai thì M3-010 / M3-002.
            SpaTimeRules.validate(policy, startTime, service.getDurationMinutes(), stay.checkInDate(),
                    stay.lastSpaDay(), now);
            // Data BR #5: mã hoá ghi chú TRƯỚC khi xuống DAO; rỗng → NULL
            // [GIẢI THÍCH] Ghi chú của khách được MÃ HOÁ trước khi lưu DB (Data BR #5); therapist xem thì giải mã.
            String encryptedNotes = (trimmedNotes == null || trimmedNotes.isEmpty()) ? null
                    : SpaCrypto.encrypt(trimmedNotes);
            BookingCommand cmd = new BookingCommand(kind, stay.roomBookingId(), recipientId, actorAccountId,
                    bookedByKey, service, startTime, therapistAccountId, null, paymentMode, encryptedNotes, now, correlationId);
            if (SpaCouples.isCouples(service)) {
                // Q14: liệu trình đôi — đặt CẢ CẶP trong một transaction (2 dòng, 2 therapist, 1 phòng đôi)
                int partnerId = partnerOf(people, recipientId, requestedPartner);
                if (partnerTherapistAccountId <= 0) {
                    throw new BusinessException("M3-001");
                }
                BookingCommand partnerCmd = new BookingCommand(kind, stay.roomBookingId(), partnerId, actorAccountId,
                        bookedByKey, service, startTime, partnerTherapistAccountId, null, paymentMode,
                        encryptedNotes, now, correlationId);
                int firstId = tx.execute(correlationId, conn -> {
                    LockedPair pair = engine.lockAndValidatePair(conn, cmd, partnerCmd);
                    // RR-LH-1: mỗi người của cặp vẫn tính vào giới hạn số buổi tự đặt trong ngày (M3-024)
                    engine.requireGuestDailySessionLimit(conn, pair.first());
                    engine.requireGuestDailySessionLimit(conn, pair.second());
                    return engine.insertPair(conn, pair)[0];
                });
                return getSessionForOwner(guestProfileId, firstId);
            }
            // [GIẢI THÍCH] tx.execute = mở transaction; lỗi ở bất kỳ bước nào bên trong -> rollback toàn bộ, không ghi nửa chừng.
            int sessionId = tx.execute(correlationId, conn -> {
                // BR-01: khoá therapist + phòng + hạn mức phòng và kiểm tra chồng lấn trong cùng transaction
                LockedSlot slot = engine.lockAndValidate(conn, cmd);
                // RR-LH-1: khách tự đặt tối đa spa.guest.maxSessionsPerDay buổi / người / ngày (M3-024)
                engine.requireGuestDailySessionLimit(conn, cmd);
                // [GIẢI THÍCH] INSERT dòng spa_session mới (Scheduled) với therapist + phòng trị liệu mà engine vừa khoá được.
                int newSessionId = engine.insertSession(conn, slot, cmd);
                if (kind == BookingCommand.Kind.PAID) {
                    engine.postCharge(conn, newSessionId, cmd);   // BR-07, Q3: chỉ ghi dòng phí, KHÔNG ghi payment
                }
                return newSessionId;
            });
            return getSessionForOwner(guestProfileId, sessionId);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    // [GIẢI THÍCH] Đổi giờ (khách): kiểm buổi thuộc phòng (M3-003), còn Scheduled (M3-009), còn > 24h (M3-008), luật giờ mới,
    // rồi trong transaction: lockAndValidate (bỏ qua chính buổi cũ) -> UPDATE giờ / therapist / phòng. Không trừ thêm hạn mức.
    @Override
    public SpaSessionResponse rescheduleSession(int guestProfileId, int actorAccountId, SpaRescheduleRequest request) {
        if (request == null || request.sessionId() <= 0 || request.newStartTime() == null
                || request.therapistAccountId() <= 0) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            // AF11-2: người nhận hoặc thành viên cùng phòng (đặt hộ cho nhau) được đổi lịch, buổi còn Scheduled và còn
            // trong hạn đổi
            GuestSessionRow row = findSessionForMember(guestProfileId, request.sessionId());
            if (row == null) {
                throw new BusinessException("M3-003");
            }
            if (!SpaSessionStatus.SCHEDULED.toDbValue().equals(row.sessionStatus())) {
                throw new BusinessException("M3-009");
            }
            if (!policy.canChange(row.startTime(), now)) {
                throw new BusinessException("M3-008");
            }
            // Phòng lấy từ chính buổi cần đổi (không phải "phòng mặc định" của khách): tài khoản nhiều phòng vẫn đổi
            // được buổi của phòng nào cũng được, và buổi luôn ở lại đúng phòng của nó
            ActiveStay stay = requireStay(guestProfileId, row.roomBookingId());
            SpaService service = spaServiceDao.findActiveById(row.spaServiceId());
            if (service == null) {
                throw new BusinessException("M3-006");
            }
            SpaTimeRules.validate(policy, request.newStartTime(), service.getDurationMinutes(), stay.checkInDate(),
                    stay.lastSpaDay(), now);
            SpaSession before = new SpaSession();
            before.setSessionId(row.sessionId());
            before.setStartTime(row.startTime());
            before.setTherapistAccountId(row.therapistAccountId());
            BookingCommand cmd = new BookingCommand(row.extra() ? BookingCommand.Kind.PAID : BookingCommand.Kind.INCLUDED,
                    stay.roomBookingId(), row.recipientKey(), actorAccountId, 0, service,
                    request.newStartTime(),
                    request.therapistAccountId(), request.sessionId(), PaymentMode.parse(row.paymentMode()), null,
                    now, correlationId);
            GuestSessionRow partnerRow = schedulePartner(request.sessionId(), correlationId);
            if (partnerRow != null) {
                // Q14: liệu trình đôi — đổi CẢ CẶP sang cùng giờ, cùng phòng đôi (mỗi người một therapist)
                if (request.partnerTherapistAccountId() <= 0) {
                    throw new BusinessException("M3-001");
                }
                SpaSession partnerBefore = new SpaSession();
                partnerBefore.setSessionId(partnerRow.sessionId());
                partnerBefore.setStartTime(partnerRow.startTime());
                partnerBefore.setTherapistAccountId(partnerRow.therapistAccountId());
                BookingCommand partnerCmd = new BookingCommand(cmd.kind(), stay.roomBookingId(),
                        partnerRow.recipientKey(), actorAccountId, 0, service, request.newStartTime(),
                        request.partnerTherapistAccountId(), partnerRow.sessionId(),
                        PaymentMode.parse(partnerRow.paymentMode()), null, now, correlationId);
                tx.execute(correlationId, conn -> {
                    LockedPair pair = engine.lockAndValidatePair(conn, cmd, partnerCmd);
                    engine.requireGuestDailySessionLimit(conn, pair.first());
                    engine.requireGuestDailySessionLimit(conn, pair.second());
                    engine.reschedulePair(conn, pair, before, partnerBefore);
                    return null;
                });
                return getSessionForOwner(guestProfileId, request.sessionId());
            }
            tx.execute(correlationId, conn -> {
                // BR-01: khoá lại therapist + phòng, kiểm tra chồng lấn (loại trừ chính buổi đang đổi)
                LockedSlot slot = engine.lockAndValidate(conn, cmd);
                // RR-LH-1: không đổi lịch sang ngày người nhận đã đủ số buổi (M3-024)
                engine.requireGuestDailySessionLimit(conn, cmd);
                engine.reschedule(conn, slot, cmd, before);
                return null;
            });
            return getSessionForOwner(guestProfileId, request.sessionId());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    // [GIẢI THÍCH] Khách huỷ buổi (S7): kiểm buổi thuộc phòng (M3-003) rồi giao cho engine.cancel trong 1 transaction.
    // [GIẢI THÍCH] NÓI GỌN: Service chỉ làm 2 việc: xác nhận buổi thuộc phòng của khách, rồi giao cho engine.cancel với vai trò GUEST.
    // Luật 24h và lượt tự huỷ nằm trong engine để mọi nơi huỷ (khách, lễ tân, therapist) dùng chung một chỗ.
    @Override
    public SpaSessionResponse cancelSession(int guestProfileId, int actorAccountId, int sessionId) {
        if (sessionId <= 0) {
            throw new BusinessException("M3-001");
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now(clock);
        // AF11-2: khách huỷ buổi (Q10 — còn hơn 24 giờ); buổi trả phí được ghi dòng phí âm (BR-07)
        try {
            // Quyền huỷ = người nhận hoặc thành viên cùng phòng (đặt hộ cho nhau). Engine vẫn tự kiểm tra buổi thuộc
            // về người nhận dưới khoá nên ta truyền đúng hồ sơ người nhận của buổi đó
            // [GIẢI THÍCH] Tìm buổi theo id NHƯNG chỉ trong các phòng của khách này -> buổi của người khác trả null -> M3-003.
            GuestSessionRow row = findSessionForMember(guestProfileId, sessionId);
            if (row == null) {
                throw new BusinessException("M3-003");
            }
            CancelCommand cmd = new CancelCommand(sessionId, CancelCommand.Canceller.GUEST,
                    row.recipientKey(), actorAccountId, null, now, correlationId);
            tx.execute(correlationId, conn -> engine.cancel(conn, cmd));
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
        return getSessionForOwner(guestProfileId, sessionId);
    }

    @Override
    public List<SpaSessionResponse> getMySessions(int guestProfileId) {
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            List<SpaSessionResponse> sessions = new ArrayList<>();
            for (GuestSessionRow row : spaSessionDao.findUpcomingByRecipient(guestProfileId, now)) {
                sessions.add(SpaMapper.toResponse(row, policy, now));
            }
            return sessions;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    @Override
    public List<SpaSessionResponse> getStaySessions(int guestProfileId, int bookingId) {
        List<SpaSessionResponse> sessions = new ArrayList<>();
        if (guestProfileId <= 0) {
            return sessions;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        try {
            // Phòng Checked-In mà khách là người đặt hoặc thành viên; chỉ lấy phòng của đúng gói đang xem
            for (ActiveStay stay : roomBookingDao.findActiveStaysForGuest(guestProfileId)) {
                if (stay.bookingId() != bookingId) {
                    continue;
                }
                Map<Integer, String> names = namesOf(roomPeople(stay.roomBookingId()));
                for (GuestSessionRow row : spaSessionDao.findByRoomBooking(stay.roomBookingId())) {
                    // Gói B: khách chỉ nhận mã lý do huỷ (nhãn trung tính), không nhận lý do nội bộ / tên nhân viên
                    SpaSessionResponse session = SpaMapper.toResponse(row, policy, now, names.get(row.recipientKey()));
                    sessions.add(session.withCancel(session.getCancel().forGuest()));
                }
            }
            sessions.sort(Comparator.comparing(SpaSessionResponse::getStartTime)
                    .thenComparingInt(SpaSessionResponse::getSessionId));
            return sessions;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    @Override
    public SpaSessionResponse getSessionForOwner(int guestProfileId, int sessionId) {
        try {
            // UC11: chỉ trả buổi mà guestProfileId là người nhận hoặc thành viên của phòng có buổi
            GuestSessionRow row = findSessionForMember(guestProfileId, sessionId);
            if (row == null) {
                throw new BusinessException("M3-003");
            }
            Map<Integer, String> names = namesOf(roomPeople(row.roomBookingId()));
            SpaSessionResponse session = SpaMapper.toResponse(row, policy, LocalDateTime.now(clock),
                    names.get(row.recipientKey()));
            return session.withCancel(session.getCancel().forGuest());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    // ----------------------------------------------------------------- helpers

    @Override
    public int guestSessionsLeftOnDate(int guestProfileId, Integer roomBookingId, int recipientKey, LocalDate date) {
        int max = policy.maxSessionsPerDay();
        if (max <= 0) {
            return -1;
        }
        String correlationId = UUID.randomUUID().toString();
        try {
            requireStay(guestProfileId, roomBookingId);
            int booked = tx.read(correlationId,
                    conn -> spaSessionDao.countRecipientSessionsOnDate(conn, recipientKey, date, null));
            return Math.max(0, max - booked);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    @Override
    public Map<Integer, Integer> guestCancelsLeftToday(java.util.Collection<Integer> roomBookingIds) {
        Map<Integer, Integer> left = new HashMap<>();
        if (roomBookingIds == null || roomBookingIds.isEmpty()) {
            return left;
        }
        String correlationId = UUID.randomUUID().toString();
        LocalDateTime dayStart = LocalDate.now(clock).atStartOfDay();
        try {
            for (Integer roomBookingId : new LinkedHashSet<>(roomBookingIds)) {
                ActiveStay stay = roomBookingId == null ? null : roomBookingDao.findActiveStayById(roomBookingId);
                if (stay == null) {
                    continue;
                }
                int quota = policy.guestCancelQuota(stay.guestCount());
                if (quota == Integer.MAX_VALUE) {
                    left.put(roomBookingId, -1);
                    continue;
                }
                int used = tx.read(correlationId, conn -> spaSessionDao.countGuestCancelsBetween(conn,
                        stay.roomBookingId(), dayStart, dayStart.plusDays(1)));
                left.put(roomBookingId, Math.max(0, quota - used));
            }
            return left;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    /**
     * Phòng khách đang thao tác. Có {@code roomBookingId} (khách đã chọn) → chỉ nhận khi phòng còn Checked-In và
     * khách là người đặt hoặc thành viên (chống đặt vào phòng của người khác, ADR-M3-007). Không có → chỉ tự lấy khi
     * tài khoản đúng một phòng; từ hai phòng trở lên khách phải chọn (M3-019).
     */
    private ActiveStay requireStay(int guestProfileId, Integer roomBookingId) throws SQLException {
        if (guestProfileId <= 0) {
            throw new BusinessException("M3-002");
        }
        if (roomBookingId != null && roomBookingId > 0) {
            ActiveStay chosen = roomBookingDao.findActiveStayById(roomBookingId);
            if (chosen == null || !roomBookingDao.isMemberOfStay(chosen.roomBookingId(), guestProfileId)) {
                throw new BusinessException("M3-002");
            }
            return chosen;
        }
        List<ActiveStay> stays = roomBookingDao.findActiveStaysForGuest(guestProfileId);
        if (stays.isEmpty()) {
            throw new BusinessException("M3-002");   // Q7: chỉ đặt sau khi check-in
        }
        if (stays.size() > 1) {
            throw new BusinessException("M3-019");   // nhiều phòng: khách phải chọn phòng trước
        }
        return stays.get(0);
    }

    /**
     * Người dùng liệu trình của buổi sắp đặt, trả về dưới dạng KHOÁ ({@link RecipientKey}). Không chọn → chính khách
     * đang đăng nhập; mọi trường hợp người đó PHẢI nằm trong {@link #roomPeople} (người ở phòng), nếu không M3-014
     * (không đặt cho người ngoài phòng, kể cả người đặt phòng không ở lại, ADR-M3-007). Hạn mức vẫn là quỹ chung của
     * phòng nên không đổi theo người nhận.
     */
    private int recipientOf(ActiveStay stay, int guestProfileId, Integer requestedKey) throws SQLException {
        return recipientOf(roomPeople(stay.roomBookingId()), guestProfileId, requestedKey);
    }

    private static int recipientOf(List<RoomPerson> people, int guestProfileId, Integer requestedKey) {
        int key = (requestedKey == null || requestedKey == 0) ? guestProfileId : requestedKey;
        if (containsKey(people, key)) {
            return key;
        }
        throw new BusinessException("M3-014");
    }

    /**
     * Q25 — người đặt lịch: CHỈ một người đang ở CHÍNH phòng / gói này (tài khoản, hoặc khách đi cùng chỉ có tên — vd
     * máy người đó trục trặc nên đặt từ máy người khác). Người ở phòng / gói khác — kể cả cùng một tài khoản — không
     * được chọn → M3-020, luôn kiểm tra lại phía server, không tin form. Không chọn → chính khách đang đăng nhập nếu họ
     * ở phòng, nếu không (người đặt phòng không ở lại) thì không gắn người nào — tài khoản bấm đặt vẫn được ghi ở
     * {@code booked_by_account_id}. Người đặt chỉ là người được GHI TÊN: người dùng liệu trình và quỹ buổi vẫn của
     * phòng đang chọn.
     *
     * @return khoá người đặt ({@link RecipientKey}), {@code 0} = không gắn người nào
     */
    private int bookedByOf(List<RoomPerson> people, int guestProfileId, Integer requestedKey) {
        if (requestedKey == null || requestedKey == 0) {
            return containsKey(people, guestProfileId) ? guestProfileId : 0;
        }
        if (containsKey(people, requestedKey)) {
            return requestedKey;
        }
        throw new BusinessException("M3-020");
    }

    private static boolean containsKey(List<RoomPerson> people, int key) {
        for (RoomPerson person : people) {
            if (person.key() == key) {
                return true;
            }
        }
        return false;
    }

    /**
     * Buổi khách được xem / đổi / huỷ: khách là người nhận, hoặc là người đặt / thành viên của phòng có buổi (đặt hộ
     * cho nhau). Người ngoài phòng nhận {@code null} (→ M3-003, không lộ buổi có tồn tại hay không).
     */
    private GuestSessionRow findSessionForMember(int guestProfileId, int sessionId) throws SQLException {
        GuestSessionRow row = spaSessionDao.findRowById(sessionId);
        if (row == null) {
            return null;
        }
        if (row.recipientGuestProfileId() == guestProfileId
                || roomBookingDao.isMemberOfStay(row.roomBookingId(), guestProfileId)) {
            return row;
        }
        return null;
    }

    /**
     * Một người có thể dùng liệu trình trong phòng: tài khoản ({@code key} dương, có thể đăng nhập) hoặc khách chỉ có
     * tên trong bản khai lưu trú ({@code key} âm).
     */
    private record RoomPerson(int key, String name, boolean booker) {
        boolean account() {
            return key > 0;
        }
    }

    /**
     * Những người đang Ở trong phòng = những người dùng được liệu trình. Nguồn chính là bản khai lưu trú (check-in chỉ
     * xong khi khai đủ {@code guest_count} người). Tài khoản trùng tên với một người đã khai được dùng thay bản khai
     * (đăng nhập được, có hồ sơ sức khoẻ). Thành viên đã gắn phòng luôn có mặt. Người đặt phòng CHỈ có mặt khi có
     * trong bản khai — người đặt hộ mà không ở lại thì không phải người dùng liệu trình (vẫn đặt hộ được). Phòng chưa
     * có bản khai nào (dữ liệu cũ) thì dùng các tài khoản của phòng để trang không trống.
     */
    private List<RoomPerson> roomPeople(int roomBookingId) throws SQLException {
        // Cùng một danh sách với màn hình lễ tân (UC15) — xem RoomPeople
        List<RoomPerson> people = new ArrayList<>();
        for (RoomPeople.Person person : RoomPeople.of(roomBookingDao, roomBookingId)) {
            people.add(new RoomPerson(person.key(), person.name(), person.booker()));
        }
        return people;
    }

    /** Tên người dùng liệu trình theo khoá ({@link RecipientKey}). */
    private static Map<Integer, String> namesOf(List<RoomPerson> people) {
        Map<Integer, String> names = new HashMap<>();
        for (RoomPerson person : people) {
            names.put(person.key(), person.name());
        }
        return names;
    }

    /** Buổi sắp tới của CẢ PHÒNG: gộp lịch từng người dùng liệu trình, giờ bắt đầu sớm trước. */
    private List<GuestSessionRow> roomUpcoming(int roomBookingId, List<RoomPerson> people, LocalDateTime now)
            throws SQLException {
        List<GuestSessionRow> rows = new ArrayList<>();
        for (RoomPerson person : people) {
            List<GuestSessionRow> own = person.account()
                    ? spaSessionDao.findUpcomingByRecipient(person.key(), now)
                    : spaSessionDao.findUpcomingByDeclaration(RecipientKey.declarationId(person.key()), now);
            for (GuestSessionRow row : own) {
                if (row.roomBookingId() == roomBookingId) {
                    rows.add(row);
                }
            }
        }
        rows.sort(Comparator.comparing(GuestSessionRow::startTime).thenComparingInt(GuestSessionRow::sessionId));
        return rows;
    }

    /**
     * Q6 / EF11-2: kiểm tra trước khi tìm slot (không khoá — kiểm lại dưới khoá khi đặt). Buổi trả phí đặt được bất
     * cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói (M3-018).
     */
    private void checkModeAllowed(ActiveStay stay, SpaBookingMode mode, SpaService service, String correlationId)
            throws SQLException {
        int spaServiceId = service.getSpaServiceId();
        int need = SpaCouples.sessionsNeeded(service.getCategory());   // Q14: liệu trình đôi tiêu tốn 2 buổi
        PackageCredits credits = PackageCredits.load(packageDao, stay.packageId(), stay.guestCount(),
                stay.nights(), stay.coveredGuests());
        int included = credits.total();
        int quota = 0;
        for (SpaInclusion inclusion : credits.inclusions()) {
            if (inclusion.spaServiceId() == spaServiceId) {
                quota = inclusion.quantity();
            }
        }
        if (mode == SpaBookingMode.INCLUDED && quota == 0) {
            throw new BusinessException("M3-006");
        }
        int serviceQuota = quota;
        CreditStatus creditStatus = tx.read(correlationId, conn -> credit.remaining(included,
                spaSessionDao.countIncludedUsed(conn, stay.roomBookingId()), serviceQuota,
                serviceQuota == 0 ? 0
                        : spaSessionDao.countIncludedUsedByService(conn, stay.roomBookingId(), spaServiceId), need));
        if (mode == SpaBookingMode.PAID) {
            if (!creditStatus.paidAllowed()) {
                throw new BusinessException("M3-018");   // Q6: dịch vụ này còn đặt được trong gói
            }
        } else if (creditStatus.remainingTotal() < need) {
            throw new BusinessException("M3-005");   // EF11-2: phòng hết buổi trong gói
        } else if (creditStatus.remainingForService() < need) {
            throw new BusinessException("M3-006");
        }
    }

    /**
     * Q14 — liệu trình đôi: gắn người thứ hai vào truy vấn tìm giờ. Đặt mới: người thứ hai khách đã chọn (M3-026 khi
     * thiếu / trùng người dùng liệu trình / phòng chỉ có một người). Đổi lịch: người của buổi còn lại trong cặp và
     * bỏ qua cả buổi cũ đó. Dịch vụ khác, hoặc buổi đôi cũ không có cặp: giữ nguyên truy vấn.
     */
    private SlotQuery coupleQuery(SlotQuery query, SpaService service, ActiveStay stay, int recipientId,
            GuestSlotRequest request, String correlationId) throws SQLException {
        if (!SpaCouples.isCouples(service)) {
            return query;
        }
        if (request.excludeSessionId() != null) {
            GuestSessionRow partnerRow = schedulePartner(request.excludeSessionId(), correlationId);
            return partnerRow == null ? query
                    : query.forCouple(partnerRow.recipientKey(), partnerRow.sessionId());
        }
        return query.forCouple(partnerOf(roomPeople(stay.roomBookingId()), recipientId,
                request.partnerGuestProfileId()), null);
    }

    /**
     * Q14: người thứ hai của một cặp liệu trình đôi — phải là người khác người dùng liệu trình và đang ở cùng phòng.
     *
     * @throws BusinessException M3-026 khi phòng chỉ có một người, chưa chọn người thứ hai hoặc chọn trùng người;
     *                           M3-014 khi người đó không ở phòng
     */
    private static int partnerOf(List<RoomPerson> people, int recipientKey, Integer requestedPartner) {
        if (people.size() < SpaCouples.PARTY_SIZE || requestedPartner == null || requestedPartner == 0
                || requestedPartner == recipientKey) {
            throw new BusinessException("M3-026");
        }
        if (!containsKey(people, requestedPartner)) {
            throw new BusinessException("M3-014");
        }
        return requestedPartner;
    }

    /** Q14 + SYNC [S23]: buổi còn lại của cặp liệu trình đôi khi buổi đó vẫn Scheduled; {@code null} nếu không có. */
    private GuestSessionRow schedulePartner(int sessionId, String correlationId) throws SQLException {
        Integer partnerId = tx.read(correlationId, conn -> spaSessionDao.findCouplePartnerId(conn, sessionId));
        if (partnerId == null) {
            return null;
        }
        GuestSessionRow partner = spaSessionDao.findRowById(partnerId);
        return partner != null && SpaSessionStatus.SCHEDULED.toDbValue().equals(partner.sessionStatus())
                ? partner : null;
    }

    @Override
    public SpaSessionResponse getCouplePartner(int guestProfileId, int sessionId) {
        String correlationId = UUID.randomUUID().toString();
        try {
            GuestSessionRow row = findSessionForMember(guestProfileId, sessionId);
            if (row == null) {
                return null;
            }
            GuestSessionRow partner = schedulePartner(sessionId, correlationId);
            return partner == null ? null : getSessionForOwner(guestProfileId, partner.sessionId());
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, correlationId);
        }
    }

    /** AF11-1: khi ngày đã chọn hết slot, gợi ý các ngày khác trong kỳ lưu trú. */
    private SlotSearchResponse withSuggestions(SlotSearchResponse slotResponse, SlotQuery query,
            LocalDate lastAllowed) {
        if (!slotResponse.isNoSlots()) {
            return slotResponse;
        }
        return new SlotSearchResponse(slotResponse.getDate(), slotResponse.getSlots(), slotResponse.getEntries(),
                slotResponse.getEmptyReason(), availability.suggestNextDates(query, lastAllowed));
    }
}
