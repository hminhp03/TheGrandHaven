package com.grandhaven.spa.support.dao;

import com.grandhaven.model.HealthProfile;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * HealthProfileDao — hai method Module 3 cần trên {@code health_profile} (TS §8.2, ADR-M3-003, DEP-M3-7).
 *
 * <p>CẤM {@code SELECT *}.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC13
 * <p>BR:      BR-03 (chỉ PHYSICAL_CONDITION, lọc theo therapist ngay trong SQL), Data BR #2, #3, #4
 * <p>Actor:   Spa Therapist
 *
 * <p>Bản TẠM của Module 3 — khi merge chuyển hai method này vào {@code com.grandhaven.dao.HealthProfileDao}
 * của Module 1.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SessionDetailServlet → TherapistSessionServiceImpl.getSessionDetail()
 *       → [HealthProfileDao].findPhysicalForTherapist() / countUnconsentedPhysicalForTherapist()
 *       → DB (spa_session, health_profile)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface HealthProfileDao {

    /**
     * Q-HEALTH: hồ sơ PHYSICAL_CONDITION đã đồng ý, chưa xoá, của NGƯỜI NHẬN buổi spa; chỉ trả khi buổi thuộc
     * therapist đang đăng nhập và diễn ra hôm nay (BR-03).
     *
     * @param conn               connection của transaction gọi tới (cùng transaction với ghi {@code audit_log})
     * @param sessionId          mã buổi spa
     * @param therapistAccountId tài khoản therapist đang đăng nhập
     * @param today              ngày hiện tại — buổi phải có {@code session_date} bằng ngày này
     * @return danh sách hồ sơ thể chất (ghi chú còn mã hoá); rỗng nếu không có hoặc không được phép xem
     * @throws SQLException khi lỗi truy vấn database
     */
    List<HealthProfile> findPhysicalForTherapist(Connection conn, int sessionId, int therapistAccountId,
            LocalDate today) throws SQLException;

    /**
     * Q-HEALTH-UNCONSENTED: chỉ trả SỐ LƯỢNG bản ghi PHYSICAL_CONDITION chưa đồng ý, không trả nội dung (BR-03).
     *
     * @param conn               connection của transaction gọi tới
     * @param sessionId          mã buổi spa
     * @param therapistAccountId tài khoản therapist đang đăng nhập
     * @param today              ngày hiện tại — buổi phải có {@code session_date} bằng ngày này
     * @return số bản ghi PHYSICAL_CONDITION chưa đồng ý của người nhận
     * @throws SQLException khi lỗi truy vấn database
     */
    int countUnconsentedPhysicalForTherapist(Connection conn, int sessionId, int therapistAccountId,
            LocalDate today) throws SQLException;

    /** UC13 / BR-03: Admin đã được uỷ quyền đọc hồ sơ thể chất đã consent của phiên trong ngày. */
    List<HealthProfile> findPhysicalForAdmin(Connection conn, int sessionId, LocalDate today) throws SQLException;

    /** UC13 / BR-03: Admin chỉ đếm bản ghi chưa consent, không đọc nội dung. */
    int countUnconsentedPhysicalForAdmin(Connection conn, int sessionId, LocalDate today) throws SQLException;
    /**
     * Số hồ sơ PHYSICAL_CONDITION đã đồng ý chia sẻ, chưa xoá, của một khách — chỉ ĐẾM (BR-03, không đọc nội dung).
     * Dùng để cảnh báo mềm ở bước chọn người dùng liệu trình: {@code 0} = therapist sẽ không có thông tin sức khoẻ
     * thể chất của người này. Mặc định {@code 1} (không cảnh báo) cho bản DAO không hỗ trợ.
     *
     * @param conn           connection của transaction gọi tới
     * @param guestProfileId hồ sơ khách cần kiểm tra (thành viên của cùng phòng với người đang đặt)
     * @return số hồ sơ thể chất đã đồng ý, chưa xoá
     * @throws SQLException khi lỗi truy vấn database
     */
    default int countSharedPhysical(Connection conn, int guestProfileId) throws SQLException {
        return 1;
    }

    /**
     * Như {@link #countSharedPhysical} nhưng cho khách chỉ có tên trong bản khai lưu trú (hồ sơ do người đặt phòng nhập hộ,
     * gắn {@code health_profile.declaration_id}). Mặc định {@code 0} (chưa có hồ sơ) cho bản DAO không hỗ trợ.
     *
     * @param conn          connection của transaction gọi tới
     * @param declarationId mã bản khai lưu trú của khách
     * @return số hồ sơ thể chất đã đồng ý, chưa xoá
     * @throws SQLException khi lỗi truy vấn database
     */
    default int countSharedPhysicalByDeclaration(Connection conn, int declarationId) throws SQLException {
        return 0;
    }
}
