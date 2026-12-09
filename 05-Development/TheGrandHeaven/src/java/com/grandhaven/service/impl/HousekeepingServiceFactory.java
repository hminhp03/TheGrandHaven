package com.grandhaven.service.impl;

import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.CleaningTaskDao;
import com.grandhaven.dao.HousekeepingSchemaDao;
import com.grandhaven.dao.MaintenanceReportDao;
import com.grandhaven.dao.VillaDao;
import com.grandhaven.dao.VillaStateDao;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.CleaningTaskDaoImpl;
import com.grandhaven.dao.impl.HousekeepingSchemaDaoImpl;
import com.grandhaven.dao.impl.MaintenanceReportDaoImpl;
import com.grandhaven.dao.impl.VillaDaoImpl;
import com.grandhaven.dao.impl.VillaStateDaoImpl;
import com.grandhaven.service.HousekeepingService;
import com.grandhaven.util.HousekeepingPolicy;
import java.time.Clock;

/**
 * ============================================================================
 * NHÀ MÁY KHỞI TẠO DỊCH VỤ BUỒNG PHÒNG (SERVICE FACTORY)
 * ============================================================================
 * Layer   : Factory / Dependency Injection Pattern
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26–UC30
 * BR      : Kiến trúc 4 layer ADR-001
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đóng gói việc khởi tạo và tiêm phụ thuộc (Dependency Injection) cho các Service và DAO của Module 6.
 * - Giúp các Servlet Controller dễ dàng lấy thể hiện của Service mà không vi phạm nguyên tắc tách lớp.
 * ============================================================================
 */
public final class HousekeepingServiceFactory {
    private HousekeepingServiceFactory() {
    }

    public static HousekeepingService create(HousekeepingPolicy policy) {
        HousekeepingPolicy activePolicy = policy == null ? HousekeepingPolicy.defaults() : policy;
        CleaningTaskDao taskDao = new CleaningTaskDaoImpl();
        VillaStateDao villaStateDao = new VillaStateDaoImpl();
        MaintenanceReportDao maintenanceDao = new MaintenanceReportDaoImpl();
        AuditLogDao auditLogDao = new AuditLogDaoImpl();
        VillaDao villaDao = new VillaDaoImpl();
        HousekeepingSchemaDao schemaDao = new HousekeepingSchemaDaoImpl();
        return new HousekeepingServiceImpl(taskDao, villaStateDao, maintenanceDao, auditLogDao,
                new HousekeepingTx(activePolicy.lockTimeoutMs()), activePolicy,
                Clock.system(activePolicy.zone()), villaDao, schemaDao);
    }
}
