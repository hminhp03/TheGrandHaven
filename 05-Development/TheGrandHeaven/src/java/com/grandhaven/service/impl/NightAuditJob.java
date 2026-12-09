package com.grandhaven.service.impl;

import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.CleaningTaskDao;
import com.grandhaven.dao.VillaStateDao;
import com.grandhaven.dao.impl.CleaningTaskDaoImpl;
import com.grandhaven.dto.response.NightAuditResult;
import com.grandhaven.model.AuditLog;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.logging.Logger;

/**
 * ============================================================================
 * TÁC VỤ KIỂM TOÁN BAN ĐÊM VÀ TẠO CA DỌN PHÒNG ĐỊNH KỲ (BACKGROUND JOB)
 * ============================================================================
 * Layer   : Service Background Job
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26, UC27
 * BR      : BR-08 (Tự động thiết lập ca dọn phòng hàng ngày lúc nửa đêm 00:00)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Thực thi tác vụ kiểm toán đêm: chuyển tất cả các Villa có khách lưu trú (OCCUPIED) sang DIRTY vào đầu ngày mới.
 * - Tạo danh sách nhiệm vụ dọn phòng chờ sẵn trên bảng Kanban của nhân viên buồng phòng ca sáng.
 * ============================================================================
 */
public final class NightAuditJob implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(NightAuditJob.class.getName());
    private final Clock clock;
    private final VillaStateDao villaDao;
    private final AuditLogDao auditDao;
    private final HousekeepingTx tx;
    private final MaintenanceLockSweeper sweeper;
    private final int systemAccountId;
    private final CleaningTaskDao taskDao;

    public NightAuditJob(Clock clock, VillaStateDao villaDao, AuditLogDao auditDao,
            HousekeepingTx tx, MaintenanceLockSweeper sweeper, int systemAccountId) {
        this(clock, villaDao, auditDao, tx, sweeper, systemAccountId,
                new CleaningTaskDaoImpl());
    }

    public NightAuditJob(Clock clock, VillaStateDao villaDao, AuditLogDao auditDao,
            HousekeepingTx tx, MaintenanceLockSweeper sweeper, int systemAccountId,
            CleaningTaskDao taskDao) {
        this.clock = clock;
        this.villaDao = villaDao;
        this.auditDao = auditDao;
        this.tx = tx;
        this.sweeper = sweeper;
        this.systemAccountId = systemAccountId;
        this.taskDao = taskDao;
    }

    @Override
    public void run() {
        runFor(LocalDate.now(clock), false);
    }

    public NightAuditResult runFor(LocalDate businessDate) {
        return runFor(businessDate, false);
    }

    public NightAuditResult runFor(LocalDate businessDate, boolean force) {
        if (businessDate == null) {
            throw new IllegalArgumentException("Business date is required");
        }
        NightAuditResult result = tx.inTransaction(connection -> {
            LocalDateTime startOfDay = businessDate.atStartOfDay();
            if (!force && systemAccountId > 0 && auditDao.countRecentEvents(connection, systemAccountId, "villa",
                    "NIGHT_AUDIT", startOfDay) > 0) {
                return new NightAuditResult(businessDate, true, 0, 0);
            }
            int villasMarked = villaDao.markOccupiedDirty(connection, businessDate);
            int tasksCreated = taskDao.insertPendingForDirtyVillas(connection, businessDate);
            if (systemAccountId > 0) {
                AuditLog audit = new AuditLog();
                audit.setAccountId(systemAccountId);
                audit.setAction("UPDATE");
                audit.setEntityAffected("villa");
                audit.setTimestamp(LocalDateTime.now(clock));
                audit.setDetails("{\"event\":\"NIGHT_AUDIT\",\"businessDate\":\""
                    + businessDate + "\",\"villas\":" + villasMarked
                    + ",\"pendingTasks\":" + tasksCreated + "}");
                auditDao.insert(connection, audit);
            } else {
                LOGGER.warning("M6 night audit executed without audit log record: SYSTEM account missing");
            }
            return new NightAuditResult(businessDate, false, villasMarked, 0, tasksCreated);
        });
        if (!result.isSkipped()) {
            int locksApplied = sweeper == null ? 0 : sweeper.sweep();
            return new NightAuditResult(
                    businessDate, false, result.getVillasMarked(), locksApplied,
                    result.getPendingTasksCreated());
        }
        return result;
    }
}
