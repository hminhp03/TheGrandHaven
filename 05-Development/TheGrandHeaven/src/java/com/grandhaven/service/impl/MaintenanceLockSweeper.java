package com.grandhaven.service.impl;

import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.LockAction;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.MaintenanceReportDao;
import com.grandhaven.dao.VillaStateDao;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.AuditLog;
import com.grandhaven.service.impl.MaintenanceLockPolicy.Mode;
import com.grandhaven.util.HousekeepingCapabilities;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

/**
 * ============================================================================
 * TIẾN TRÌNH QUÉT VÀ ĐỒNG BỘ TRẠNG THÁI KHÓA BẢO TRÌ (BACKGROUND WORKER)
 * ============================================================================
 * Layer   : Service Background Worker
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Bảo trì)
 * BR      : BR-10 (Đồng bộ tính toàn vẹn giữa phiếu bảo trì và trạng thái phòng)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chạy định kỳ rà soát các phòng có sự cố mở nhưng chưa bị khóa, hoặc sự cố đã giải quyết nhưng chưa mở khóa.
 * - Khắc phục sai lệch dữ liệu do các sự cố gián đoạn kết nối bất ngờ gây ra.
 * ============================================================================
 */
public final class MaintenanceLockSweeper implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(MaintenanceLockSweeper.class.getName());
    private final MaintenanceReportDao reportDao;
    private final VillaStateDao villaDao;
    private final AuditLogDao auditDao;
    private final HousekeepingTx tx;
    private final HousekeepingCapabilities capabilities;
    private final Clock clock;
    private final int systemAccountId;

    public MaintenanceLockSweeper(MaintenanceReportDao reportDao, VillaStateDao villaDao,
            AuditLogDao auditDao, HousekeepingTx tx, HousekeepingCapabilities capabilities,
            Clock clock, int systemAccountId) {
        this.reportDao = reportDao;
        this.villaDao = villaDao;
        this.auditDao = auditDao;
        this.tx = tx;
        this.capabilities = capabilities;
        this.clock = clock;
        this.systemAccountId = systemAccountId;
    }

    @Override
    public void run() {
        sweep();
    }

    public int sweep() {
        if (systemAccountId <= 0) {
            LOGGER.warning("M6 maintenance lock sweep disabled: SYSTEM account missing");
            return 0;
        }
        List<com.grandhaven.model.MaintenanceReport> openReports;
        try {
            openReports = reportDao.findQueue(false, LocalDateTime.of(1900, 1, 1, 0, 0),
                    capabilities.isMaintenanceColumnsEnabled());
        } catch (SQLException exception) {
            throw HousekeepingTx.mapSqlException(exception);
        }
        Set<Integer> villaIds = new LinkedHashSet<>();
        for (com.grandhaven.model.MaintenanceReport report : openReports) {
            villaIds.add(report.getVillaId());
        }
        int updated = 0;
        for (Integer villaId : villaIds) {
            updated += sweepVilla(villaId);
        }
        return updated;
    }

    private int sweepVilla(int villaId) {
        return tx.inTransaction(connection -> {
            VillaStateDao.LockedVilla villa = villaDao.lockVilla(connection, villaId);
            if (villa == null) {
                return 0;
            }
            ImpactLevel impact = reportDao.maxOpenImpact(connection, villaId);
            boolean guestInVilla = reportDao.hasCheckedInStay(connection, villaId);
            LockAction action = MaintenanceLockPolicy.decide(
                    villa.getFrontDeskStatus(), impact, guestInVilla, Mode.REPORT_OR_SWEEP);
            if (action != LockAction.LOCK_OOO && action != LockAction.LOCK_OOS
                    && action != LockAction.ESCALATE_TO_OOO) {
                return 0;
            }
            FrontDeskStatus target = MaintenanceLockPolicy.targetOf(action,
                    villaDao.hasWaitingArrivalInCategory(connection, villaId,
                            LocalDate.now(clock)));
            if (target == null || villaDao.compareAndSetFrontDesk(
                    connection, villaId, villa.getFrontDeskStatus(), target) != 1) {
                throw new BusinessException("M6-016",
                        "Villa thay đổi trong lúc xử lý khóa bảo trì", 409);
            }
            AuditLog audit = new AuditLog();
            audit.setAccountId(systemAccountId);
            audit.setAction("UPDATE");
            audit.setEntityAffected("villa");
            audit.setTimestamp(LocalDateTime.now(clock));
            audit.setDetails("{\"event\":\"MAINTENANCE_LOCK_SWEEP\",\"villaId\":"
                    + villaId + ",\"lock\":\"" + action.name() + "\"}");
            auditDao.insert(connection, audit);
            return 1;
        });
    }
}
