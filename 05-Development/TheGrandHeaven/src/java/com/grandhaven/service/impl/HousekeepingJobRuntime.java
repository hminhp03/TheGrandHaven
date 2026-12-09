package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.VillaStateDao;
import com.grandhaven.dao.impl.AccountDaoImpl;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.HousekeepingSchemaDaoImpl;
import com.grandhaven.dao.impl.MaintenanceReportDaoImpl;
import com.grandhaven.dao.impl.VillaStateDaoImpl;
import com.grandhaven.dto.response.NightAuditResult;
import com.grandhaven.model.Account;
import com.grandhaven.util.HousekeepingCapabilities;
import com.grandhaven.util.HousekeepingPolicy;
import com.grandhaven.dao.impl.CleaningTaskDaoImpl;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ============================================================================
 * BỘ QUẢN TRỊ VÒNG ĐỜI TÁC VỤ NỀN BUỒNG PHÒNG (SERVICE RUNTIME)
 * ============================================================================
 * Layer   : Service Runtime
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Dashboard Buồng phòng)
 * BR      : BR-08 (Lập lịch kiểm toán ban đêm Night Audit tự động lúc 00:00)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Điều phối và giám sát các tác vụ nền (Scheduled Executor Service).
 * - Đảm bảo quy trình Night Audit được chạy hàng ngày để quét trạng thái phòng và tạo ca dọn mới.
 * ============================================================================
 */
public final class HousekeepingJobRuntime {
    private static final Logger LOGGER = Logger.getLogger(HousekeepingJobRuntime.class.getName());
    private static final String SYSTEM_EMAIL = "system@thegrandhaven.local";

    private static volatile HousekeepingJobRuntime instance;

    private final HousekeepingCapabilities capabilities;
    private final ScheduledExecutorService executor;
    private final NightAuditJob nightAudit;
    private final Clock clock;

    private HousekeepingJobRuntime(
            HousekeepingCapabilities capabilities, ScheduledExecutorService executor,
            NightAuditJob nightAudit, Clock clock) {
        this.capabilities = capabilities;
        this.executor = executor;
        this.nightAudit = nightAudit;
        this.clock = clock;
    }

    public static HousekeepingJobRuntime getInstance() {
        return instance;
    }

    /**
     * Tự động kiểm tra và chạy bù Night Audit nếu ngày hôm nay chưa được chạy (BR-12).
     * Đảm bảo mọi villa Occupied qua đêm đều được chuyển sang Dirty khi sang ngày mới.
     */
    public static void ensureNightAuditRanToday() {
        HousekeepingJobRuntime rt = instance;
        if (rt != null && rt.nightAudit != null) {
            try {
                rt.nightAudit.runFor(LocalDate.now(rt.clock), false);
                return;
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Auto Night Audit check encountered error", ex);
            }
        }
        // Fallback trực tiếp nếu runtime chưa khởi tạo
        try (Connection conn = DbContext.getConnection()) {
            new VillaStateDaoImpl().markOccupiedDirty(conn, LocalDate.now());
            new CleaningTaskDaoImpl().insertPendingForDirtyVillas(conn, LocalDate.now());
        } catch (Exception ex) {
            LOGGER.log(Level.FINE, "Direct Night Audit fallback error", ex);
        }
    }

    /** Starts Module 6 jobs when configuration and required database records allow it. */
    public static HousekeepingJobRuntime start(HousekeepingPolicy policy) {
        final HousekeepingCapabilities capabilities;
        int systemAccountId = 0;
        try {
            capabilities = new HousekeepingSchemaDaoImpl().probe();
            AccountDao accountDao = new AccountDaoImpl();
            Account systemAccount = accountDao.findByEmail(SYSTEM_EMAIL);
            if (systemAccount != null) {
                systemAccountId = systemAccount.getAccountId();
            } else {
                Account adminAccount = accountDao.findByEmailOrRoleName("Admin");
                if (adminAccount != null) {
                    systemAccountId = adminAccount.getAccountId();
                    LOGGER.info("M6 scheduled jobs: using admin account #" + systemAccountId + " as fallback SYSTEM account");
                } else {
                    LOGGER.warning("M6 scheduled jobs: SYSTEM account is missing");
                }
            }
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "M6 job initialization failed while probing database", exception);
            throw new IllegalStateException("M6 scheduled jobs could not be initialized", exception);
        }

        Clock clock = Clock.system(policy.zone());
        VillaStateDao villaDao = new VillaStateDaoImpl();
        AuditLogDao auditDao = new AuditLogDaoImpl();
        HousekeepingTx tx = new HousekeepingTx(policy.lockTimeoutMs());
        MaintenanceLockSweeper sweeper = new MaintenanceLockSweeper(
                new MaintenanceReportDaoImpl(), villaDao, auditDao, tx,
                capabilities, clock, systemAccountId);
        NightAuditJob nightAudit = new NightAuditJob(
                clock, villaDao, auditDao, tx, sweeper, systemAccountId);

        if (!policy.jobEnabled()) {
            LOGGER.info("M6 scheduled jobs are disabled by configuration");
            HousekeepingJobRuntime runtime = new HousekeepingJobRuntime(capabilities, null, nightAudit, clock);
            instance = runtime;
            try {
                nightAudit.runFor(LocalDate.now(clock), false);
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Catch-up Night Audit on startup encountered error", ex);
            }
            return runtime;
        }

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "grandhaven-housekeeping-jobs");
            thread.setDaemon(true);
            return thread;
        });
        HousekeepingJobRuntime runtime = new HousekeepingJobRuntime(capabilities, scheduler, nightAudit, clock);
        instance = runtime;

        // Catch-up: Run night audit immediately if it hasn't run yet for today's business date
        try {
            nightAudit.runFor(LocalDate.now(clock), false);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Catch-up Night Audit on startup encountered error", ex);
        }

        long initialDelay = runtime.delayUntilNextAudit(clock, policy);
        scheduler.scheduleAtFixedRate(runtime.safe(nightAudit, "night audit"),
                initialDelay, TimeUnit.DAYS.toSeconds(1), TimeUnit.SECONDS);
        scheduler.scheduleWithFixedDelay(runtime.safe(sweeper, "maintenance lock sweep"),
                0, policy.lockSweepMinutes(), TimeUnit.MINUTES);
        return runtime;
    }

    public NightAuditResult triggerNightAudit(LocalDate businessDate, boolean force) {
        if (nightAudit != null) {
            return nightAudit.runFor(businessDate, force);
        }
        return new NightAuditResult(businessDate, true, 0, 0);
    }

    public NightAuditJob getNightAuditJob() {
        return nightAudit;
    }

    public HousekeepingCapabilities getCapabilities() {
        return capabilities;
    }

    public void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    private long delayUntilNextAudit(Clock clock, HousekeepingPolicy policy) {
        ZonedDateTime now = ZonedDateTime.now(clock);
        ZonedDateTime next = now.toLocalDate().atTime(policy.nightAuditTime())
                .atZone(policy.zone());
        if (!next.isAfter(now)) {
            next = next.plusDays(1);
        }
        return Math.max(1, Duration.between(now, next).getSeconds());
    }

    private Runnable safe(Runnable job, String name) {
        return () -> runSafely(job, name);
    }

    private void runSafely(Runnable job, String name) {
        try {
            job.run();
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "M6 scheduled " + name + " failed", exception);
        }
    }
}
