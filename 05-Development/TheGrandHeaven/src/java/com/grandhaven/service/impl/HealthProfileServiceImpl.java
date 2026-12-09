package com.grandhaven.service.impl;

import com.grandhaven.constant.DataCategory;
import com.grandhaven.constant.RoleName;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.ConsentRecordDao;
import com.grandhaven.dao.HealthProfileDao;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.ConsentRecordDaoImpl;
import com.grandhaven.dao.impl.HealthProfileDaoImpl;
import com.grandhaven.dto.request.HealthProfileRequest;
import com.grandhaven.dto.response.HealthProfileResponse;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.ConsentRecord;
import com.grandhaven.model.HealthProfile;
import com.grandhaven.service.ConsentService;
import com.grandhaven.service.HealthProfileService;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.EncryptionUtil;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Xử lý nghiệp vụ hồ sơ sức khỏe theo UC02.
 *
 * Layer: Service
 * Module: 1
 * UC: UC02
 * BR: BR-03, BR-04
 * @author TheGrandHaven Team
 */
public class HealthProfileServiceImpl implements HealthProfileService {

    private static final Logger LOGGER = Logger.getLogger(HealthProfileServiceImpl.class.getName());

    private final HealthProfileDao healthProfileDao = new HealthProfileDaoImpl();
    private final ConsentRecordDao consentRecordDao = new ConsentRecordDaoImpl();
    private final AuditLogDao auditLogDao = new AuditLogDaoImpl();
    private final ConsentService consentService = new ConsentServiceImpl();

    @Override
    public void saveProfile(HealthProfileRequest request) throws Exception {
        saveProfile(request, 0);
    }

    @Override
    public void saveProfile(HealthProfileRequest request, int operatorAccountId) throws Exception {
        if (!request.isConsentGiven()) {
            throw new IllegalArgumentException("Bạn cần cung cấp sự đồng ý rõ ràng để lưu dữ liệu sức khỏe (Nghị định 356/2025/NĐ-CP).");
        }

        consentService.recordConsent(request.getGuestProfileId(), request.getDataCategory(), request.getIpAddress());

        HealthProfile hp = new HealthProfile();
        hp.setGuestProfileId(request.getGuestProfileId());
        hp.setDataCategory(normalizeCategory(request.getDataCategory()));
        hp.setConditionName(request.getConditionName());
        hp.setSeverity(request.getSeverity());
        hp.setNotesEncrypted(EncryptionUtil.encrypt(request.getConditionNotes() != null ? request.getConditionNotes() : ""));
        hp.setConsentGiven(true);
        hp.setConsentTimestamp(LocalDateTime.now());
        hp.setDeleted(false);

        healthProfileDao.insert(hp);

        int auditAccId = operatorAccountId > 0 ? operatorAccountId : resolveAccountIdForGuest(request.getGuestProfileId());
        if (auditAccId > 0) {
            AuditLog audit = new AuditLog();
            audit.setAccountId(auditAccId);
            audit.setAction("CREATE");
            audit.setEntityAffected("health_profile");
            audit.setTimestamp(LocalDateTime.now());
            audit.setDetails("{\"event\":\"HealthProfileSaved\",\"category\":\"" + hp.getDataCategory() + "\"}");
            auditLogDao.insert(audit);
        }
    }

    @Override
    // Lưu hồ sơ, xác nhận đồng ý và nhật ký trong cùng giao dịch. Trong hồ sơ, chỉ ghi chú được mã hóa.
    public void saveBatchProfiles(int guestProfileId, List<HealthProfileRequest> requests, boolean consentGiven, String ipAddress) throws Exception {
        saveBatchProfiles(guestProfileId, 0, requests, consentGiven, ipAddress);
    }

    @Override
    // Đọc hiểu: Lưu hồ sơ, consent và audit trong giao dịch; chỉ phần ghi chú được mã hóa tại đây.
    public void saveBatchProfiles(int guestProfileId, int operatorAccountId, List<HealthProfileRequest> requests, boolean consentGiven, String ipAddress) throws Exception {
        if (!consentGiven) {
            throw new IllegalArgumentException("Bạn cần cung cấp sự đồng ý rõ ràng để lưu dữ liệu sức khỏe (Nghị định 356/2025/NĐ-CP).");
        }

        // Danh sách rỗng không thay đổi hồ sơ, kể cả khi Controller vẫn hiển thị thông báo đã lưu.
        if (requests == null || requests.isEmpty()) {
            return;
        }

        Connection conn = null;
        try {
            conn = DbContext.getConnection();
            conn.setAutoCommit(false);

            // Chỉ thay thế những nhóm có mặt trong danh sách gửi lên.
            java.util.Set<String> categoriesToClean = new java.util.HashSet<>();
            for (HealthProfileRequest req : requests) {
                if (req.getDataCategory() != null) {
                    categoriesToClean.add(normalizeCategory(req.getDataCategory()));
                }
            }
            for (String cat : categoriesToClean) {
                healthProfileDao.deleteByCategory(conn, guestProfileId, cat);
            }

            for (HealthProfileRequest req : requests) {
                if (req.getConditionName() == null || req.getConditionName().trim().isEmpty()) {
                    continue;
                }
                HealthProfile hp = new HealthProfile();
                hp.setGuestProfileId(guestProfileId);
                hp.setDataCategory(normalizeCategory(req.getDataCategory()));
                hp.setConditionName(req.getConditionName().trim());
                hp.setSeverity(req.getSeverity());
                hp.setNotesEncrypted(EncryptionUtil.encrypt(req.getConditionNotes() != null ? req.getConditionNotes() : ""));
                hp.setConsentGiven(true);
                hp.setConsentTimestamp(LocalDateTime.now());
                hp.setDeleted(false);

                healthProfileDao.insert(conn, hp);
            }

            ConsentRecord cr = new ConsentRecord();
            cr.setGuestProfileId(guestProfileId);
            cr.setConsentType("HEALTH_AND_DIETARY_PROFILE");
            cr.setConsented(true);
            cr.setConsentTimestamp(LocalDateTime.now());
            cr.setIpAddress(ipAddress);
            consentRecordDao.insert(conn, cr);

            // Chỉ ghi nhật ký thay đổi nếu xác định được tài khoản thực hiện.
            int auditAccId = operatorAccountId > 0 ? operatorAccountId : resolveAccountIdForGuest(guestProfileId);
            if (auditAccId > 0) {
                AuditLog audit = new AuditLog();
                audit.setAccountId(auditAccId);
                audit.setAction("UPDATE");
                audit.setEntityAffected("health_profile");
                audit.setTimestamp(LocalDateTime.now());
                audit.setDetails("{\"event\":\"HealthProfileBatchSaved\",\"count\":" + requests.size() + "}");
                auditLogDao.insert(conn, audit);
            }

            conn.commit();
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    @Override
    public List<HealthProfileResponse> getProfileForRole(int guestProfileId, RoleName role) throws Exception {
        return getProfileForRole(guestProfileId, role, 0);
    }

    @Override
    public List<HealthProfileResponse> getProfileForRole(int guestProfileId, RoleName role, int operatorAccountId) throws Exception {
        List<HealthProfile> rawData;

        // BR-03: Giới hạn nhóm dữ liệu được đọc theo vai trò.
        if (role == RoleName.THERAPIST) {

            rawData = healthProfileDao.findByCategory(guestProfileId, "PHYSICAL_CONDITION");
            if (rawData.isEmpty()) {
                rawData = healthProfileDao.findByCategory(guestProfileId, "PHYSICAL");
            }
        } else if (role == RoleName.CHEF) {

            List<HealthProfile> allergies = healthProfileDao.findByCategory(guestProfileId, "FOOD_ALLERGY");
            List<HealthProfile> diets = healthProfileDao.findByCategory(guestProfileId, "DIETARY_PREFERENCE");
            rawData = new ArrayList<>();
            rawData.addAll(allergies);
            rawData.addAll(diets);
            if (rawData.isEmpty()) {
                rawData = healthProfileDao.findByCategory(guestProfileId, "FOOD");
            }
        } else if (role == RoleName.ADMIN) {
            // BR-03: Admin có quyền đọc nghiệp vụ của nhân viên. Kiểm tra sự đồng ý và ghi nhật ký trong cùng giao dịch.
            rawData = readSharedForAdmin(guestProfileId, operatorAccountId);
        } else if (role == RoleName.GUEST) {

            rawData = healthProfileDao.findByGuestProfileId(guestProfileId);
        } else {
            // BR-03: Từ chối các vai trò nghiệp vụ còn lại khi đọc hồ sơ sức khỏe.
            throw new SecurityException("Vai trò " + (role != null ? role.getDbName() : "Unknown") +
                    " không có quyền truy cập dữ liệu sức khỏe của khách hàng (BR-03 Data Minimization).");
        }

        // BR-03: Ghi nhật ký READ mà không đưa chi tiết sức khỏe vào nội dung nhật ký.
        if (operatorAccountId > 0 && role != RoleName.ADMIN) {
            try {
                AuditLog audit = new AuditLog();
                audit.setAccountId(operatorAccountId);
                audit.setAction("READ");
                audit.setEntityAffected("health_profile");
                audit.setTimestamp(LocalDateTime.now());
                audit.setDetails("{\"event\":\"HealthProfileAccessed\",\"role\":\"" + (role != null ? role.name() : "UNKNOWN") + "\",\"guestProfileId\":" + guestProfileId + ",\"records\":" + rawData.size() + "}");
                auditLogDao.insert(audit);
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "UC02: a non-critical step failed and was skipped", ex);
            }
        }

        return rawData.stream().map(hp -> {
            HealthProfileResponse dto = new HealthProfileResponse();
            dto.setHealthProfileId(hp.getHealthProfileId());
            dto.setDataCategory(hp.getDataCategory());
            dto.setConditionName(hp.getConditionName());
            dto.setSeverity(hp.getSeverity());

            // BR-03: Không trả ghi chú tình trạng sức khỏe cho Chef.
            if (role == RoleName.CHEF) {
                dto.setConditionNotes(null);
            } else {
                try {
                    if (hp.getNotesEncrypted() != null && !hp.getNotesEncrypted().isEmpty()) {
                        dto.setConditionNotes(EncryptionUtil.decrypt(hp.getNotesEncrypted()));
                    } else {
                        dto.setConditionNotes("");
                    }
                } catch (Exception e) {
                    dto.setConditionNotes("");
                }
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public boolean hasExplicitConsent(int guestProfileId) throws Exception {
        return consentService.hasConsented(guestProfileId, "HEALTH_AND_DIETARY_PROFILE");
    }

    private List<HealthProfile> readSharedForAdmin(int guestProfileId, int adminAccountId) throws Exception {

        if (adminAccountId <= 0) {
            throw new SecurityException("An authenticated administrator is required.");
        }
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<HealthProfile> records = healthProfileDao.findSharedForAdmin(conn, guestProfileId, adminAccountId);
                AuditLog audit = new AuditLog();
                audit.setAccountId(adminAccountId);
                audit.setAction("READ");
                audit.setEntityAffected("health_profile");
                audit.setTimestamp(LocalDateTime.now());
                audit.setDetails("Admin staff access; guestProfileId=" + guestProfileId + "; records=" + records.size());
                auditLogDao.insert(conn, audit);
                conn.commit();
                return records;
            } catch (Exception exception) {
                conn.rollback();
                throw exception;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void deleteProfileItem(int healthProfileId, int guestProfileId) throws Exception {
        healthProfileDao.deleteById(healthProfileId, guestProfileId);
    }

    private int resolveAccountIdForGuest(int guestProfileId) {
        try {
            com.grandhaven.dao.GuestProfileDao gpDao = new com.grandhaven.dao.impl.GuestProfileDaoImpl();
            com.grandhaven.model.GuestProfile gp = gpDao.findById(guestProfileId);
            if (gp != null && gp.getAccountId() > 0) {
                return gp.getAccountId();
            }
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "UC02: a non-critical step failed and was skipped", ex);
        }
        return guestProfileId;
    }

    private String normalizeCategory(String cat) {
        if (cat == null) return "PHYSICAL_CONDITION";
        if (cat.equalsIgnoreCase("PHYSICAL") || cat.equalsIgnoreCase("PHYSICAL_CONDITION")) {
            return "PHYSICAL_CONDITION";
        }
        if (cat.equalsIgnoreCase("ALLERGY") || cat.equalsIgnoreCase("FOOD_ALLERGY")) {
            return "FOOD_ALLERGY";
        }
        if (cat.equalsIgnoreCase("DIET") || cat.equalsIgnoreCase("DIETARY") || cat.equalsIgnoreCase("DIETARY_PREFERENCE") || cat.equalsIgnoreCase("PREFERENCE")) {
            return "DIETARY_PREFERENCE";
        }
        return cat;
    }
}
