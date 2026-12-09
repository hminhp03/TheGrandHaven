package com.grandhaven.service.impl;

import com.grandhaven.dao.SpaResourceLockDao;
import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dao.TherapistScheduleDao;
import com.grandhaven.dao.impl.SpaResourceLockDaoImpl;
import com.grandhaven.dao.impl.SpaSessionDaoImpl;
import com.grandhaven.dao.impl.TherapistScheduleDaoImpl;
import com.grandhaven.service.ReceptionSpaService;
import com.grandhaven.service.SpaAccountService;
import com.grandhaven.service.SpaAvailabilityService;
import com.grandhaven.service.SpaCatalogService;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.service.TherapistSessionService;
import com.grandhaven.spa.support.dao.AuditLogDao;
import com.grandhaven.spa.support.dao.FolioDao;
import com.grandhaven.spa.support.dao.FolioLineItemDao;
import com.grandhaven.spa.support.dao.HealthProfileDao;
import com.grandhaven.spa.support.dao.RetreatPackageDao;
import com.grandhaven.spa.support.dao.RoomBookingDao;
import com.grandhaven.spa.support.dao.SpaAccountDao;
import com.grandhaven.spa.support.dao.SpaAccountDaoImpl;
import com.grandhaven.spa.support.dao.SpaServiceDao;
import com.grandhaven.spa.support.dao.TreatmentRoomDao;
import com.grandhaven.spa.support.dao.AuditLogDaoImpl;
import com.grandhaven.spa.support.dao.FolioDaoImpl;
import com.grandhaven.spa.support.dao.FolioLineItemDaoImpl;
import com.grandhaven.spa.support.dao.HealthProfileDaoImpl;
import com.grandhaven.spa.support.dao.RetreatPackageDaoImpl;
import com.grandhaven.spa.support.dao.RoomBookingDaoImpl;
import com.grandhaven.spa.support.dao.SpaServiceDaoImpl;
import com.grandhaven.spa.support.dao.TreatmentRoomDaoImpl;
import com.grandhaven.util.SpaConnectionProvider;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.time.Clock;

/**
 * SpaServiceFactory — lắp ráp Service của Module 3 (constructor injection — ADR-M3-005).
 *
 * <p>{@code SpaBookingEngine} giữ package-private để giao thức khoá chỉ nằm ở một nơi; lớp ngoài package chỉ lấy
 * Service qua factory này.
 *
 * <p>Layer:   Service (composition)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-01 (một {@code SpaBookingEngine} + {@code SpaTransaction} dùng chung cho mọi thao tác ghi)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-005
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaComponents.createDefault() → [SpaServiceFactory].create() → *ServiceImpl (DAO JDBC thật)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaServiceFactory {
    // Compiled with full support DAOs


    /** Bộ DAO Module 3 dùng. {@link #jdbc()} = bản JDBC thật (gồm DAO tạm của module khác). */
    public record Daos(SpaSessionDao spaSessionDao, SpaResourceLockDao lockDao, TherapistScheduleDao scheduleDao,
            SpaServiceDao spaServiceDao, TreatmentRoomDao roomDao, RetreatPackageDao packageDao,
            RoomBookingDao roomBookingDao, FolioDao folioDao, FolioLineItemDao lineItemDao,
            com.grandhaven.spa.support.dao.HealthProfileDao healthDao, AuditLogDao auditDao) {

        /**
         * Bộ DAO JDBC thật (gồm DAO tạm thay Module 1 / Module 5).
         *
         * @return {@link Daos} dùng khi chạy ứng dụng
         */
        public static Daos jdbc() {
            return new Daos(new SpaSessionDaoImpl(), new SpaResourceLockDaoImpl(), new TherapistScheduleDaoImpl(),
                    new SpaServiceDaoImpl(), new TreatmentRoomDaoImpl(), new RetreatPackageDaoImpl(),
                    new RoomBookingDaoImpl(), new FolioDaoImpl(), new FolioLineItemDaoImpl(),
                    new com.grandhaven.spa.support.dao.HealthProfileDaoImpl(), new AuditLogDaoImpl());
        }
    }

    /** Các Service công khai của Module 3. */
    public record Services(SpaSessionService guest, SpaAvailabilityService availability,
            TherapistSessionService therapist, ReceptionSpaService reception, SpaCatalogService catalog) {
    }

    private SpaServiceFactory() {
    }

    /**
     * Service tra cứu tài khoản (bản tạm) dùng DAO JDBC thật — để tầng Controller không phải tự {@code new} DAO.
     *
     * @return {@link SpaAccountService} đọc bảng {@code account}
     */
    public static SpaAccountService jdbcAccountService() {
        return accountService(new SpaAccountDaoImpl());
    }

    /**
     * Service tra cứu tài khoản (bản tạm) với DAO cho trước (dùng khi test).
     *
     * @param accountDao DAO tra cứu tài khoản
     * @return {@link SpaAccountService} bọc DAO đó
     */
    public static SpaAccountService accountService(SpaAccountDao accountDao) {
        return new SpaAccountServiceImpl(accountDao);
    }

    /**
     * UC11–UC15 — tạo toàn bộ Service của Module 3 dùng chung một {@code SpaBookingEngine} và một
     * {@code SpaTransaction} (BR-01: mọi thao tác ghi đi qua cùng giao thức khoá).
     *
     * @param daos        bộ DAO (bản JDBC thật hoặc bản giả khi test)
     * @param policy      cấu hình lịch spa (giờ mở cửa, bước lưới, timeout khoá...)
     * @param connections nguồn connection tới DB
     * @param clock       đồng hồ (múi giờ Asia/Ho_Chi_Minh khi chạy thật)
     * @return các Service công khai của Module 3
     */
    public static Services create(Daos daos, SpaSchedulingPolicy policy, SpaConnectionProvider connections,
            Clock clock) {
        // BR-01: một engine + một transaction dùng chung cho mọi Service ghi (cùng giao thức khoá)
        CreditCalculator credit = new CreditCalculator();
        SpaTransaction tx = new SpaTransaction(connections, policy);
        SpaAvailabilityService availability = new SpaAvailabilityServiceImpl(daos.scheduleDao(), daos.spaSessionDao(),
                daos.roomDao(), daos.spaServiceDao(), new SpaSlotFinder(), policy);
        SpaBookingEngine engine = new SpaBookingEngine(daos.lockDao(), daos.spaSessionDao(), daos.scheduleDao(),
                daos.roomDao(), daos.packageDao(), daos.spaServiceDao(), daos.folioDao(), daos.lineItemDao(),
                daos.auditDao(), credit, policy);
        SpaSessionService guest = new SpaSessionServiceImpl(daos.roomBookingDao(), daos.packageDao(),
                daos.spaServiceDao(), daos.spaSessionDao(), daos.healthDao(), availability, engine, credit, policy, tx,
                clock);
        // Gói A: Admin hiệu chỉnh "đã đóng → huỷ" đi qua engine (khoá + dòng phí âm)
        TherapistSessionService therapist = new TherapistSessionServiceImpl(daos.spaSessionDao(), daos.healthDao(),
                daos.auditDao(), tx, clock, engine, CORRECTION_REASON_MAX);
        ReceptionSpaService reception = new ReceptionSpaServiceImpl(daos.roomBookingDao(), daos.packageDao(),
                daos.spaServiceDao(), daos.spaSessionDao(), daos.folioDao(), availability, engine, policy, tx, clock,
                daos.auditDao(), daos.scheduleDao());
        return new Services(guest, availability, therapist, reception,
                new SpaCatalogServiceImpl(daos.spaServiceDao()));
    }

    /** Độ dài tối đa lý do Admin hiệu chỉnh kết quả — bằng cột {@code spa_session.outcome_correction_reason}. */
    private static final int CORRECTION_REASON_MAX = 500;
}
