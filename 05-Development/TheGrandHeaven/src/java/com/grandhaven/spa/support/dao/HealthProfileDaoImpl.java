package com.grandhaven.spa.support.dao;

import com.grandhaven.model.HealthProfile;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * HealthProfileDaoImpl — bản TẠM của hai method Module 3 cần trên {@code health_profile} (ADR-M3-003, DEP-M3-7).
 *
 * <p>Join theo NGƯỜI NHẬN ({@code spa_session.recipient_guest_profile_id}, hoặc {@code recipient_declaration_id} với khách chỉ có tên
 * trong bản khai — hồ sơ do người đặt nhập hộ) — CẤM join qua người đặt phòng (L16).
 * CẤM {@code SELECT *}.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC13
 * <p>BR:      BR-03, Data BR #2, #3, #4
 * <p>Actor:   Spa Therapist
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   TherapistSessionServiceImpl.getSessionDetail() → [HealthProfileDaoImpl] → DB (spa_session, health_profile)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class HealthProfileDaoImpl implements HealthProfileDao {

    public HealthProfileDaoImpl() {
    }

    private static final String SQL_HEALTH =
            "SELECT hp.health_profile_id, hp.condition_name, hp.severity, hp.notes_encrypted "
            + "FROM spa_session ss "
            + "JOIN health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id "
            + "                       OR hp.declaration_id = ss.recipient_declaration_id) "
            + "WHERE ss.session_id = ? "
            + "  AND ss.therapist_account_id = ? "
            + "  AND ss.session_date = ? "
            + "  AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show') "
            + "  AND hp.data_category = N'PHYSICAL_CONDITION' "
            + "  AND hp.consent_given = 1 "
            + "  AND hp.is_deleted = 0 "
            + "ORDER BY hp.health_profile_id";

    private static final String SQL_UNCONSENTED =
            "SELECT COUNT(*) "
            + "FROM spa_session ss "
            + "JOIN health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id "
            + "                       OR hp.declaration_id = ss.recipient_declaration_id) "
            + "WHERE ss.session_id = ? AND ss.therapist_account_id = ? AND ss.session_date = ? "
            + "  AND hp.data_category = N'PHYSICAL_CONDITION' AND hp.consent_given = 0 AND hp.is_deleted = 0";

    private static final String SQL_HEALTH_ADMIN =
            "SELECT hp.health_profile_id, hp.condition_name, hp.severity, hp.notes_encrypted "
            + "FROM spa_session ss JOIN health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id "
            + "                       OR hp.declaration_id = ss.recipient_declaration_id) "
            + "WHERE ss.session_id = ? AND ss.session_date = ? "
            + "  AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show') "
            + "  AND hp.data_category = N'PHYSICAL_CONDITION' AND hp.consent_given = 1 AND hp.is_deleted = 0 "
            + "ORDER BY hp.health_profile_id";
    private static final String SQL_UNCONSENTED_ADMIN =
            "SELECT COUNT(*) FROM spa_session ss JOIN health_profile hp ON (hp.guest_profile_id = ss.recipient_guest_profile_id "
            + "                       OR hp.declaration_id = ss.recipient_declaration_id) "
            + "WHERE ss.session_id = ? AND ss.session_date = ? "
            + "  AND hp.data_category = N'PHYSICAL_CONDITION' AND hp.consent_given = 0 AND hp.is_deleted = 0";
    private static final String SQL_SHARED_PHYSICAL_DECL =
            "SELECT COUNT(*) FROM health_profile "
            + "WHERE declaration_id = ? AND data_category = N'PHYSICAL_CONDITION' "
            + "  AND consent_given = 1 AND is_deleted = 0";

    private static final String SQL_SHARED_PHYSICAL =
            "SELECT COUNT(*) FROM health_profile "
            + "WHERE guest_profile_id = ? AND data_category = N'PHYSICAL_CONDITION' "
            + "  AND consent_given = 1 AND is_deleted = 0";

    @Override
    public List<HealthProfile> findPhysicalForTherapist(Connection conn, int sessionId, int therapistAccountId,
            LocalDate today) throws SQLException {
        List<HealthProfile> out = new ArrayList<>();
        // BR-03: chỉ PHYSICAL_CONDITION, đã đồng ý, chưa xoá; lọc therapist + buổi + ngày ngay trong SQL
        // SECURITY: join theo người nhận buổi spa, không join qua người đặt phòng (L16)
        try (PreparedStatement ps = conn.prepareStatement(SQL_HEALTH)) {
            ps.setInt(1, sessionId);
            ps.setInt(2, therapistAccountId);
            ps.setDate(3, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HealthProfile profile = new HealthProfile();
                    profile.setHealthProfileId(rs.getInt("health_profile_id"));
                    profile.setDataCategory("PHYSICAL_CONDITION");
                    profile.setConditionName(rs.getString("condition_name"));
                    profile.setSeverity(rs.getString("severity"));
                    // SECURITY: ghi chú vẫn ở dạng mã hoá, Service mới giải mã khi hiển thị
                    profile.setNotesEncrypted(rs.getString("notes_encrypted"));
                    profile.setConsentGiven(true);
                    out.add(profile);
                }
            }
        }
        return out;
    }

    @Override
    public int countUnconsentedPhysicalForTherapist(Connection conn, int sessionId, int therapistAccountId,
            LocalDate today) throws SQLException {
        // BR-03: chỉ đếm bản ghi PHYSICAL_CONDITION chưa đồng ý, không đọc nội dung
        try (PreparedStatement ps = conn.prepareStatement(SQL_UNCONSENTED)) {
            ps.setInt(1, sessionId);
            ps.setInt(2, therapistAccountId);
            ps.setDate(3, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public List<HealthProfile> findPhysicalForAdmin(Connection conn, int sessionId, LocalDate today)
            throws SQLException {
        List<HealthProfile> out = new ArrayList<>();
        // BR-03: chỉ Admin đã qua AuthFilter mới gọi; vẫn giới hạn PHYSICAL_CONDITION, consent và buổi trong ngày.
        try (PreparedStatement ps = conn.prepareStatement(SQL_HEALTH_ADMIN)) {
            ps.setInt(1, sessionId);
            ps.setDate(2, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HealthProfile profile = new HealthProfile();
                    profile.setHealthProfileId(rs.getInt("health_profile_id"));
                    profile.setDataCategory("PHYSICAL_CONDITION");
                    profile.setConditionName(rs.getString("condition_name"));
                    profile.setSeverity(rs.getString("severity"));
                    profile.setNotesEncrypted(rs.getString("notes_encrypted"));
                    profile.setConsentGiven(true);
                    out.add(profile);
                }
            }
        }
        return out;
    }

    @Override
    public int countUnconsentedPhysicalForAdmin(Connection conn, int sessionId, LocalDate today)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UNCONSENTED_ADMIN)) {
            ps.setInt(1, sessionId);
            ps.setDate(2, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int countSharedPhysical(Connection conn, int guestProfileId) throws SQLException {
        // BR-03: chỉ đếm (không đọc nội dung) — dùng cho cảnh báo mềm khi đặt hộ người khác trong phòng
        try (PreparedStatement ps = conn.prepareStatement(SQL_SHARED_PHYSICAL)) {
            ps.setInt(1, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int countSharedPhysicalByDeclaration(Connection conn, int declarationId) throws SQLException {
        // BR-03: chỉ đếm hồ sơ thể chất người đặt phòng đã nhập hộ cho khách này (không đọc nội dung)
        try (PreparedStatement ps = conn.prepareStatement(SQL_SHARED_PHYSICAL_DECL)) {
            ps.setInt(1, declarationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
