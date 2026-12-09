// Khai báo package: lớp nằm ở tầng dao/impl (truy cập database) của Module 6.
package com.grandhaven.dao.impl;

// Các import từ constant: mức ưu tiên, trạng thái việc, loại việc, trạng thái lễ tân, trạng thái vệ sinh (có hàm fromDbValue đổi chuỗi trong database sang enum).
import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskStatus;
import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
// CleaningTaskDao: interface mà lớp này hiện thực.
import com.grandhaven.dao.CleaningTaskDao;
// Các import dto/model: các đối tượng chứa dữ liệu dọn villa/spa trả về cho tầng trên.
import com.grandhaven.dto.response.CompletedCleaningTaskView;
import com.grandhaven.dto.response.SpaCleaningRow;
import com.grandhaven.dto.response.VillaCleaningRow;
import com.grandhaven.model.CleaningTask;
// DbContext: lớp mở kết nối database.
import com.grandhaven.util.DbContext;
// Các import JDBC (kết nối, câu lệnh có tham số, kết quả, lỗi SQL, thời gian) và java.time/java.util.
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * LỚP THỰC THI TRUY XUẤT DỮ LIỆU TÁC VỤ DỌN PHÒNG (DAO IMPLEMENTATION)
 * ============================================================================
 * Layer   : DAO Implementation (Data Access Object)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Bảng điều khiển điều phối buồng phòng), UC27 (Thực hiện danh mục kiểm tra dọn phòng)
 * BR      : BR-08 (Thứ tự ưu tiên dọn phòng theo lịch khách đến), BR-11 (Bắt buộc hoàn thành 100% checklist)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Tương tác trực tiếp với bảng `cleaning_task`, kết hợp đa bảng (JOIN/OUTER APPLY)
 *   với `villa`, `villa_category`, `room_booking`, `maintenance_report`, `audit_log`.
 * - TỔNG HỢP DỮ LIỆU ĐA CHIỀU (Data Aggregation View):
 *   + Tín hiệu khách đến trong ngày (has_arrival_today) lấy từ phân hệ Đặt phòng (Module 2).
 *   + Trạng thái phòng Lễ tân (FrontDeskStatus) từ phân hệ Lễ tân (Module 3).
 *   + Số lượng sự cố đang bảo trì (open_report_count) từ phân hệ Bảo trì (Module 6).
 *   + Lịch sử khách trả phòng (last_check_out_at).
 * - Sử dụng 100% PreparedStatement chống SQL Injection, hỗ trợ phân trang và tìm kiếm.
 * ============================================================================
 */
// Lớp hiện thực CleaningTaskDao: mọi câu SQL liên quan tới bảng cleaning_task và dữ liệu dashboard dọn phòng.
public class CleaningTaskDaoImpl implements CleaningTaskDao {
    /**
     * Đoạn truy vấn con (Subquery Signal) xác định xem hôm nay căn phòng có khách sắp đến hay không:
     * Kiểm tra trạng thái Lễ tân là 'Expected Arrival' hoặc có đặt phòng (booking) đã xác nhận (Confirmed)
     * với ngày check-in trùng với ngày hiện tại (check_in_date = ?).
     * Đây là căn cứ dữ liệu để thuật toán CleaningPriorityCalculator nâng ưu tiên phòng lên HIGH (P1).
     */
    // Đoạn SQL "tín hiệu khách đến hôm nay": trả về 1 nếu villa đang ở trạng thái Expected Arrival...
    private static final String ARRIVAL_SIGNAL_SQL =
            "CASE WHEN v.front_desk_status = N'Expected Arrival' "
            // ...hoặc có một đặt phòng (room_booking) đã xác nhận, đang ở trạng thái Reserved...
            + "OR EXISTS (SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id "
            // ...thuộc đúng villa này (theo mã villa, hoặc số villa được gán, hoặc chưa gán villa nhưng cùng hạng villa)...
            + "WHERE (rb.villa_id = v.villa_id OR rb.assigned_villa_number = v.villa_number "
            + "OR (rb.villa_id IS NULL AND rb.assigned_villa_number IS NULL AND rb.villa_category_id = v.villa_category_id)) "
            + "AND rb.status = N'Reserved' "
            // ...và ngày check-in bằng ngày hôm nay (tham số ? đầu tiên). Ngược lại trả 0.
            + "AND b.booking_status = N'Confirmed' AND b.check_in_date = ?) "
            + "THEN 1 ELSE 0 END AS has_arrival_today, ";

    /**
     * Câu lệnh SQL tổng hợp toàn bộ thông tin vận hành buồng phòng của tất cả các căn villa trong Resort.
     * Sử dụng OUTER APPLY (tương đương Correlated Subquery tối ưu của SQL Server)
     * để lấy tác vụ dọn dẹp mới nhất, thông tin thợ đang dọn, và các phiếu hỏng hóc thiết bị.
     */
    // DASHBOARD_SQL: câu SQL lấy thông tin vận hành của mọi villa để dựng dashboard. Mỗi villa ra một dòng.
    private static final String DASHBOARD_SQL =
            // Cột lấy từ bảng villa và hạng villa: mã, số hiệu, mã hạng, tên hạng; zone chính là tên hạng.
            "SELECT v.villa_id, v.villa_number, vc.villa_category_id, vc.category_name, "
            + "vc.category_name AS zone, "
            // Trạng thái lễ tân và trạng thái vệ sinh của villa.
            + "v.front_desk_status, v.housekeeping_status, "
            // Chèn đoạn tín hiệu khách đến hôm nay (ở trên).
            + ARRIVAL_SIGNAL_SQL
            // Cột open_stay_available: 1 nếu villa có lượt lưu trú Checked-In mà folio còn Open (còn ghi được minibar/giặt).
            + "CASE WHEN EXISTS (SELECT 1 FROM room_booking active_rb "
            + "JOIN folio active_f ON active_f.room_booking_id = active_rb.room_booking_id "
            + "WHERE active_rb.villa_id = v.villa_id AND active_rb.status = N'Checked-In' "
            + "AND active_f.folio_status = N'Open') THEN 1 ELSE 0 END AS open_stay_available, "
            // Cột skipped_cleaning_today: 1 nếu hôm nay có nhật ký "bỏ qua dọn phòng" cho villa này...
            + "CASE WHEN EXISTS (SELECT 1 FROM audit_log al "
            + "WHERE al.entity_affected = N'villa' AND (al.action = N'UPDATE' OR al.action = N'SKIP_CLEANING') "
            + "AND al.details LIKE '%\"event\":\"SKIP_CLEANING_TODAY\"%' "
            + "AND CAST(al.[timestamp] AS DATE) = CAST(SYSDATETIME() AS DATE) "
            + "AND al.details LIKE '%\"villaId\":' + CAST(v.villa_id AS NVARCHAR(20)) + '%' "
            // ...và sau đó chưa có nhật ký "hủy bỏ qua" nào mới hơn.
            + "AND NOT EXISTS (SELECT 1 FROM audit_log un "
            + "WHERE un.entity_affected = N'villa' AND (un.action = N'UPDATE' OR un.action = N'UNSKIP_CLEANING') "
            + "AND un.details LIKE '%\"event\":\"UNSKIP_CLEANING_TODAY\"%' "
            + "AND CAST(un.[timestamp] AS DATE) = CAST(SYSDATETIME() AS DATE) "
            + "AND un.details LIKE '%\"villaId\":' + CAST(v.villa_id AS NVARCHAR(20)) + '%' "
            + "AND un.[timestamp] > al.[timestamp])) THEN 1 ELSE 0 END AS skipped_cleaning_today, "
            // Các cột thời điểm trả phòng gần nhất, và thông tin việc dọn đang mở (mã, trạng thái, loại, ưu tiên, người nhận, giờ nhận, tên người nhận).
            + "lco.last_check_out_at, ot.task_id, ot.status AS task_status, ot.task_type, "
            + "ot.priority, ot.assigned_account_id, ot.assigned_at, asg.full_name AS assignee_name, "
            // Cột báo hỏng đang mở: mã báo hỏng đầu tiên và số báo hỏng đang mở.
            + "om.open_report_id, om.open_report_count "
            // Từ bảng villa nối với hạng villa.
            + "FROM villa v JOIN villa_category vc ON vc.villa_category_id = v.villa_category_id "
            // OUTER APPLY thứ nhất: lấy giờ check-out thực tế lớn nhất của các lượt đã Checked-Out ở villa này.
            + "OUTER APPLY (SELECT MAX(rb.check_out_actual) AS last_check_out_at "
            + "FROM room_booking rb WHERE rb.villa_id = v.villa_id "
            + "AND rb.status = N'Checked-Out') lco "
            // OUTER APPLY thứ hai: lấy một việc dọn đang mở (Pending hoặc In Progress) của villa, việc có mã nhỏ nhất.
            + "OUTER APPLY (SELECT TOP 1 ct.task_id, ct.status, ct.task_type, ct.priority, "
            + "ct.assigned_account_id, ct.assigned_at FROM cleaning_task ct "
            + "WHERE ct.villa_id = v.villa_id AND ct.status IN (N'Pending', N'In Progress') "
            + "ORDER BY ct.task_id) ot "
            // Nối bảng tài khoản để lấy tên người đang phụ trách việc.
            + "LEFT JOIN account asg ON asg.account_id = ot.assigned_account_id "
            // OUTER APPLY thứ ba: gom các báo hỏng chưa giải quyết của villa (mã nhỏ nhất và số lượng).
            + "OUTER APPLY (SELECT MIN(mr.report_id) AS open_report_id, COUNT(*) AS open_report_count "
            + "FROM maintenance_report mr WHERE mr.villa_id = v.villa_id "
            + "AND mr.status <> N'Resolved') om "
            // Điều kiện lọc theo hạng villa: tham số null thì không lọc.
            + "WHERE (? IS NULL OR v.villa_category_id = ?) "
            // Điều kiện lọc theo khu vực (tên hạng chứa chuỗi tìm): tham số null thì không lọc.
            + "AND (? IS NULL OR vc.category_name LIKE N'%' + ? + N'%') ";

    // Câu SQL dự phòng: giống DASHBOARD_SQL nhưng thay đoạn tín hiệu khách đến bằng giá trị 0 (dùng khi không đọc được dữ liệu đặt phòng).
    /** Câu truy vấn dự phòng nếu schema đặt phòng chưa hoàn thiện */
    // replace: thay đoạn ARRIVAL_SIGNAL_SQL bằng cột has_arrival_today luôn bằng 0.
    private static final String DASHBOARD_FALLBACK_SQL = DASHBOARD_SQL.replace(
            ARRIVAL_SIGNAL_SQL, "CAST(0 AS bit) AS has_arrival_today, ");
    // SPA_DASHBOARD_SQL: câu SQL lấy các phòng trị liệu spa cần dọn.
    private static final String SPA_DASHBOARD_SQL =
            // Cột phòng: mã, tên, loại, trạng thái.
            "SELECT tr.treatment_room_id, tr.room_name, tr.room_type, tr.status AS room_status, "
            // Cột giờ kết thúc ca gần nhất, giờ bắt đầu ca kế tiếp, mã việc dọn đang mở.
            + "last_end.last_session_end, nxt.next_session_start, ot.task_id, "
            // Cột trạng thái việc, người nhận, tên người nhận.
            + "ot.task_status, ot.assigned_account_id, asg.full_name AS assignee_name "
            // Từ bảng phòng trị liệu.
            + "FROM treatment_room tr "
            // OUTER APPLY: giờ kết thúc ca muộn nhất đã xong hoặc vắng mặt (Completed/No-Show) trong khoảng từ đầu ngày tới hiện tại.
            + "OUTER APPLY (SELECT MAX(ss.end_time) AS last_session_end FROM spa_session ss "
            + "WHERE ss.treatment_room_id = tr.treatment_room_id "
            + "AND ss.session_status IN (N'Completed', N'No-Show') "
            + "AND ss.end_time >= ? AND ss.end_time <= ?) last_end "
            // OUTER APPLY: giờ bắt đầu ca sớm nhất sắp tới (Scheduled) từ hiện tại tới hết hôm nay.
            + "OUTER APPLY (SELECT MIN(ss.start_time) AS next_session_start FROM spa_session ss "
            + "WHERE ss.treatment_room_id = tr.treatment_room_id "
            + "AND ss.session_status = N'Scheduled' "
            + "AND ss.start_time > ? AND ss.start_time < ?) nxt "
            // OUTER APPLY: lần dọn phòng này hoàn tất gần nhất.
            + "OUTER APPLY (SELECT MAX(ct.completed_at) AS last_cleaned_at FROM cleaning_task ct "
            + "WHERE ct.treatment_room_id = tr.treatment_room_id "
            + "AND ct.status = N'Completed') lc "
            // OUTER APPLY: việc dọn đang mở (Pending hoặc In Progress) của phòng.
            + "OUTER APPLY (SELECT TOP 1 ct.task_id, ct.status AS task_status, "
            + "ct.assigned_account_id FROM cleaning_task ct "
            + "WHERE ct.treatment_room_id = tr.treatment_room_id "
            + "AND ct.status IN (N'Pending', N'In Progress') ORDER BY ct.task_id) ot "
            // Nối bảng tài khoản để lấy tên người phụ trách.
            + "LEFT JOIN account asg ON asg.account_id = ot.assigned_account_id "
            // Bỏ các phòng đang ở trạng thái bảo trì.
            + "WHERE tr.status <> N'Maintenance' "
            // Chỉ lấy phòng nào đã có việc dọn đang mở, hoặc có ca vừa kết thúc mà chưa được dọn lại sau ca đó.
            + "AND (ot.task_id IS NOT NULL OR (last_end.last_session_end IS NOT NULL "
            + "AND (lc.last_cleaned_at IS NULL OR lc.last_cleaned_at < last_end.last_session_end))) ";

    // findDashboardVillas: lấy danh sách villa cho dashboard (đầy đủ, kèm dữ liệu khách đến).
    @Override
    public List<VillaCleaningRow> findDashboardVillas(
            LocalDate today, Integer categoryId, String zone)
            throws SQLException {
        // Mở kết nối database; try-with-resources tự đóng kết nối khi xong.
        try (Connection connection = DbContext.getConnection()) {
            // Gọi hàm truy vấn chung, tham số cuối true = có dữ liệu khách đến, villaId = null (lấy mọi villa).
            return queryDashboard(connection, today, categoryId, zone, null, true);
        }
    }

    // findDashboardVillasWithoutArrivalData: giống hàm trên nhưng không dùng dữ liệu khách đến (dự phòng).
    @Override
    public List<VillaCleaningRow> findDashboardVillasWithoutArrivalData(
            LocalDate today, Integer categoryId, String zone) throws SQLException {
        // Mở kết nối database.
        try (Connection connection = DbContext.getConnection()) {
            // Gọi hàm truy vấn chung, tham số cuối false = không dùng dữ liệu khách đến.
            return queryDashboard(connection, today, categoryId, zone, null, false);
        }
    }

    // findDashboardSpaRooms: lấy danh sách phòng spa cần dọn trong khoảng từ đầu ngày tới hết hôm nay.
    @Override
    public List<SpaCleaningRow> findDashboardSpaRooms(
            LocalDateTime todayStart, LocalDateTime now, LocalDateTime tomorrowStart)
            throws SQLException {
        // Mở kết nối database.
        try (Connection connection = DbContext.getConnection()) {
            // Gọi hàm truy vấn spa, roomId = null (lấy mọi phòng).
            return queryDashboardSpaRooms(
                    connection, todayStart, now, tomorrowStart, null);
        }
    }

    // findCompletedVillaTasks: lấy các việc dọn villa đã hoàn tất trong khoảng thời gian.
    @Override
    public List<CompletedCleaningTaskView> findCompletedVillaTasks(
            LocalDateTime todayStart, LocalDateTime tomorrowStart) throws SQLException {
        // Câu SQL: chọn mã việc, số villa, hạng villa, loại việc, giờ hoàn tất, người hoàn tất, trạng thái villa, ghi chú...
        String sql = "SELECT ct.task_id, v.villa_number AS location_name, "
                + "vc.category_name, ct.task_type, ct.completed_at, a.full_name AS completed_by, "
                + "v.front_desk_status, v.housekeeping_status, ct.notes "
                // ...từ cleaning_task nối với villa, hạng villa, và tài khoản người làm...
                + "FROM cleaning_task ct JOIN villa v ON v.villa_id = ct.villa_id "
                + "JOIN villa_category vc ON vc.villa_category_id = v.villa_category_id "
                + "LEFT JOIN account a ON a.account_id = ct.assigned_account_id "
                // ...chỉ lấy việc đã Completed trong khoảng [từ, đến)...
                + "WHERE ct.status = N'Completed' AND ct.completed_at >= ? "
                // ...sắp xếp mới nhất trước.
                + "AND ct.completed_at < ? ORDER BY ct.completed_at DESC, ct.task_id DESC";
        // Mở kết nối và chuẩn bị câu lệnh (PreparedStatement chống SQL Injection); tự đóng khi xong.
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            // Gán tham số 1: mốc bắt đầu.
            statement.setTimestamp(1, Timestamp.valueOf(todayStart));
            // Gán tham số 2: mốc kết thúc.
            statement.setTimestamp(2, Timestamp.valueOf(tomorrowStart));
            // Chạy truy vấn; tự đóng kết quả khi xong.
            try (ResultSet result = statement.executeQuery()) {
                // Đổi từng dòng kết quả thành đối tượng hiển thị (false = không phải phòng spa).
                return mapCompletedTasks(result, false);
            }
        }
    }

    // findCompletedSpaTasks: lấy các việc dọn phòng spa đã hoàn tất trong khoảng thời gian.
    @Override
    public List<CompletedCleaningTaskView> findCompletedSpaTasks(
            LocalDateTime todayStart, LocalDateTime tomorrowStart) throws SQLException {
        // Câu SQL: giống bên villa nhưng lấy tên phòng spa làm địa điểm, hạng cố định "Phòng Spa", trạng thái lễ tân và vệ sinh để NULL...
        String sql = "SELECT ct.task_id, tr.room_name AS location_name, "
                + "CAST(N'Phòng Spa' AS NVARCHAR(100)) AS category_name, ct.task_type, "
                + "ct.completed_at, a.full_name AS completed_by, "
                + "CAST(NULL AS NVARCHAR(30)) AS front_desk_status, "
                + "CAST(NULL AS NVARCHAR(30)) AS housekeeping_status, ct.notes "
                // ...từ cleaning_task nối với phòng trị liệu và tài khoản người làm...
                + "FROM cleaning_task ct JOIN treatment_room tr "
                + "ON tr.treatment_room_id = ct.treatment_room_id "
                + "LEFT JOIN account a ON a.account_id = ct.assigned_account_id "
                // ...chỉ lấy việc đã Completed trong khoảng [từ, đến), mới nhất trước.
                + "WHERE ct.status = N'Completed' AND ct.completed_at >= ? "
                + "AND ct.completed_at < ? ORDER BY ct.completed_at DESC, ct.task_id DESC";
        // Mở kết nối và chuẩn bị câu lệnh; tự đóng khi xong.
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            // Gán tham số 1: mốc bắt đầu.
            statement.setTimestamp(1, Timestamp.valueOf(todayStart));
            // Gán tham số 2: mốc kết thúc.
            statement.setTimestamp(2, Timestamp.valueOf(tomorrowStart));
            // Chạy truy vấn.
            try (ResultSet result = statement.executeQuery()) {
                // Đổi kết quả thành đối tượng hiển thị (true = phòng spa).
                return mapCompletedTasks(result, true);
            }
        }
    }

    // mapCompletedTasks: đổi kết quả truy vấn thành danh sách việc đã hoàn tất để hiển thị.
    private List<CompletedCleaningTaskView> mapCompletedTasks(
            ResultSet result, boolean spaRoom) throws SQLException {
        // Danh sách kết quả.
        List<CompletedCleaningTaskView> tasks = new ArrayList<>();
        // Duyệt từng dòng kết quả.
        while (result.next()) {
            // Đọc giờ hoàn tất (có thể null).
            Timestamp completedAt = result.getTimestamp("completed_at");
            // Tạo đối tượng: mã việc, tên địa điểm, tên hạng, loại việc, giờ hoàn tất, người hoàn tất, cờ phòng spa, trạng thái lễ tân, trạng thái vệ sinh, ghi chú.
            tasks.add(new CompletedCleaningTaskView(result.getInt("task_id"),
                    result.getString("location_name"), result.getString("category_name"),
                    CleaningTaskType.fromDbValue(result.getString("task_type")),
                    // Đổi giờ sang LocalDateTime, giữ null nếu không có.
                    completedAt == null ? null : completedAt.toLocalDateTime(),
                    result.getString("completed_by"), spaRoom,
                    result.getString("front_desk_status"),
                    result.getString("housekeeping_status"),
                    result.getString("notes")));
        }
        // Trả về danh sách.
        return tasks;
    }

    // findDashboardSpaRoom: lấy dữ liệu dọn của một phòng spa cụ thể (dùng kết nối của giao dịch đang chạy).
    @Override
    public SpaCleaningRow findDashboardSpaRoom(
            Connection connection, int treatmentRoomId, LocalDateTime todayStart,
            LocalDateTime now, LocalDateTime tomorrowStart) throws SQLException {
        // Gọi hàm truy vấn spa kèm mã phòng.
        List<SpaCleaningRow> rows = queryDashboardSpaRooms(
                connection, todayStart, now, tomorrowStart, treatmentRoomId);
        // Trả về dòng đầu nếu có, ngược lại null.
        return rows.isEmpty() ? null : rows.get(0);
    }

    // queryDashboardSpaRooms: hàm truy vấn chung cho phòng spa (một phòng hoặc tất cả).
    private List<SpaCleaningRow> queryDashboardSpaRooms(
            Connection connection, LocalDateTime todayStart, LocalDateTime now,
            LocalDateTime tomorrowStart, Integer treatmentRoomId) throws SQLException {
        // Câu SQL gốc...
        String sql = SPA_DASHBOARD_SQL
                // ...nếu có mã phòng thì thêm điều kiện lọc theo phòng...
                + (treatmentRoomId == null ? "" : " AND tr.treatment_room_id = ?")
                // ...sắp xếp theo giờ ca kế tiếp rồi theo tên phòng.
                + " ORDER BY nxt.next_session_start, tr.room_name";
        // Chuẩn bị câu lệnh có tham số.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: đầu ngày (cho ca vừa kết thúc).
            statement.setTimestamp(1, Timestamp.valueOf(todayStart));
            // Tham số 2: hiện tại (cho ca vừa kết thúc).
            statement.setTimestamp(2, Timestamp.valueOf(now));
            // Tham số 3: hiện tại (cho ca sắp tới).
            statement.setTimestamp(3, Timestamp.valueOf(now));
            // Tham số 4: đầu ngày mai (cho ca sắp tới).
            statement.setTimestamp(4, Timestamp.valueOf(tomorrowStart));
            // Nếu có mã phòng...
            if (treatmentRoomId != null) {
                // ...gán tham số 5.
                statement.setInt(5, treatmentRoomId);
            }
            // Chạy truy vấn.
            try (ResultSet result = statement.executeQuery()) {
                // Danh sách kết quả.
                List<SpaCleaningRow> rows = new ArrayList<>();
                // Duyệt từng dòng.
                while (result.next()) {
                    // Đổi dòng kết quả thành đối tượng phòng spa.
                    rows.add(mapSpaDashboardRow(result));
                }
                // Trả về danh sách.
                return rows;
            }
        }
    }

    // mapSpaDashboardRow: đổi một dòng kết quả thành đối tượng phòng spa cần dọn.
    private SpaCleaningRow mapSpaDashboardRow(ResultSet result) throws SQLException {
        // Tạo đối tượng mới.
        SpaCleaningRow row = new SpaCleaningRow();
        // Mã phòng trị liệu.
        row.setTreatmentRoomId(result.getInt("treatment_room_id"));
        // Tên phòng.
        row.setRoomName(result.getString("room_name"));
        // Loại phòng.
        row.setRoomType(result.getString("room_type"));
        // Trạng thái phòng.
        row.setRoomStatus(result.getString("room_status"));
        // Giờ kết thúc ca gần nhất.
        row.setLastSessionEnd(localDateTime(result.getTimestamp("last_session_end")));
        // Giờ bắt đầu ca kế tiếp.
        row.setNextSessionStart(localDateTime(result.getTimestamp("next_session_start")));
        // Đọc mã việc dọn.
        int taskId = result.getInt("task_id");
        // wasNull: nếu cột vừa đọc không phải NULL thì phòng này đã có việc dọn mở...
        if (!result.wasNull()) {
            // ...gán mã việc,
            row.setTaskId(taskId);
            // trạng thái việc,
            row.setTaskStatus(CleaningTaskStatus.fromDbValue(result.getString("task_status")));
            // mã người nhận (có thể NULL),
            int assigneeId = result.getInt("assigned_account_id");
            // gán người nhận hoặc null nếu chưa có,
            row.setAssignedAccountId(result.wasNull() ? null : assigneeId);
            // tên người nhận.
            row.setAssigneeName(result.getString("assignee_name"));
        }
        // Trả về đối tượng.
        return row;
    }

    // findDashboardVilla: lấy dữ liệu dashboard của một villa (dùng kết nối của giao dịch đang chạy).
    @Override
    public VillaCleaningRow findDashboardVilla(
            Connection connection, int villaId, LocalDate today) throws SQLException {
        // Truy vấn với mã villa, có dữ liệu khách đến.
        List<VillaCleaningRow> rows = queryDashboard(connection, today, null, null, villaId, true);
        // Trả về dòng đầu nếu có, ngược lại null.
        return rows.isEmpty() ? null : rows.get(0);
    }

    // queryDashboard: hàm truy vấn chung cho dashboard villa (tất cả hoặc một villa).
    private List<VillaCleaningRow> queryDashboard(
            Connection connection, LocalDate today, Integer categoryId, String zone, Integer villaId,
            boolean includeArrivalData)
            throws SQLException {
        // Chọn câu SQL đầy đủ hoặc dự phòng...
        String sql = (includeArrivalData ? DASHBOARD_SQL : DASHBOARD_FALLBACK_SQL)
                // ...nếu có mã villa thì thêm điều kiện lọc theo villa...
                + (villaId == null ? "" : " AND v.villa_id = ?")
                // ...sắp xếp theo số hiệu villa.
                + " ORDER BY v.villa_number";
        // Chuẩn bị câu lệnh có tham số.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Chỉ số tham số hiện tại, bắt đầu từ 1.
            int index = 1;
            // Nếu dùng dữ liệu khách đến...
            if (includeArrivalData) {
                // ...gán ngày hôm nay cho tham số của đoạn tín hiệu khách đến.
                statement.setObject(index++, today);
            }
            // Hai tham số lọc theo hạng villa (cùng một giá trị, vì câu SQL dùng hai lần).
            statement.setObject(index++, categoryId);
            statement.setObject(index++, categoryId);
            // Chuẩn hóa chuỗi khu vực: rỗng, chỉ khoảng trắng hoặc "all" thì coi như không lọc (null).
            String searchZone = (zone == null || zone.trim().isEmpty() || "all".equalsIgnoreCase(zone)) ? null : zone.trim();
            // Hai tham số lọc theo khu vực (cùng một giá trị).
            statement.setString(index++, searchZone);
            statement.setString(index++, searchZone);
            // Nếu lọc theo một villa...
            if (villaId != null) {
                // ...gán mã villa cho tham số cuối.
                statement.setInt(index, villaId);
            }
            // Chạy truy vấn.
            try (ResultSet result = statement.executeQuery()) {
                // Danh sách kết quả.
                List<VillaCleaningRow> rows = new ArrayList<>();
                // Duyệt từng dòng.
                while (result.next()) {
                    // Đổi dòng kết quả thành đối tượng villa cần dọn.
                    rows.add(mapDashboardRow(result));
                }
                // Trả về danh sách.
                return rows;
            }
        }
    }

    // mapDashboardRow: đổi một dòng kết quả thành đối tượng villa cần dọn.
    private VillaCleaningRow mapDashboardRow(ResultSet result) throws SQLException {
        // Tạo đối tượng mới.
        VillaCleaningRow row = new VillaCleaningRow();
        // Mã villa.
        row.setVillaId(result.getInt("villa_id"));
        // Số hiệu villa.
        row.setVillaNumber(result.getString("villa_number"));
        // Mã hạng villa.
        row.setVillaCategoryId(result.getInt("villa_category_id"));
        // Tên hạng villa.
        row.setCategoryName(result.getString("category_name"));
        // Khu vực (chính là tên hạng).
        row.setZone(result.getString("zone"));
        // Trạng thái lễ tân (đổi chuỗi sang enum).
        row.setFrontDeskStatus(FrontDeskStatus.fromDbValue(result.getString("front_desk_status")));
        // Trạng thái vệ sinh (đổi chuỗi sang enum).
        row.setHousekeepingStatus(
                HousekeepingStatus.fromDbValue(result.getString("housekeeping_status")));
        // Cờ hôm nay có khách đến.
        row.setArrivalToday(result.getBoolean("has_arrival_today"));
        // Cờ còn lượt lưu trú mở ghi được minibar/giặt.
        row.setOpenStayAvailable(result.getBoolean("open_stay_available"));
        // Cờ hôm nay đã bỏ qua dọn phòng.
        row.setSkippedCleaningToday(result.getBoolean("skipped_cleaning_today"));
        // Giờ khách trả phòng gần nhất.
        row.setLastCheckOutAt(localDateTime(result.getTimestamp("last_check_out_at")));
        // Đọc mã việc dọn đang mở.
        int taskId = result.getInt("task_id");
        // Nếu cột không NULL (villa có việc dọn đang mở)...
        if (!result.wasNull()) {
            // ...gán mã việc,
            row.setTaskId(taskId);
            // trạng thái việc,
            row.setTaskStatus(CleaningTaskStatus.fromDbValue(result.getString("task_status")));
            // loại việc,
            row.setTaskType(CleaningTaskType.fromDbValue(result.getString("task_type")));
            // mức ưu tiên đã lưu,
            row.setStoredPriority(CleaningPriority.fromDbValue(result.getString("priority")));
            // mã người nhận (có thể NULL),
            int assignee = result.getInt("assigned_account_id");
            // gán người nhận hoặc null,
            row.setAssignedAccountId(result.wasNull() ? null : assignee);
            // tên người nhận.
            row.setAssigneeName(result.getString("assignee_name"));
        }
        // Đọc mã báo hỏng đang mở.
        int reportId = result.getInt("open_report_id");
        // Gán mã báo hỏng hoặc null nếu không có.
        row.setOpenReportId(result.wasNull() ? null : reportId);
        // Gán số báo hỏng đang mở.
        row.setOpenReportCount(result.getInt("open_report_count"));
        // Trả về đối tượng.
        return row;
    }

    // findOpenByVillaForUpdate: tìm việc dọn đang mở của villa và khóa dòng đó.
    @Override
    public CleaningTask findOpenByVillaForUpdate(Connection connection, int villaId)
            throws SQLException {
        // Câu SQL: chọn các cột của việc dọn và tên người nhận...
        String sql = "SELECT ct.task_id, ct.villa_id, ct.assigned_account_id, ct.task_type, "
                + "ct.priority, ct.status, ct.assigned_at, ct.completed_at, ct.notes, "
                + "a.full_name AS assignee_name "
                // ...WITH (UPDLOCK, HOLDLOCK, ROWLOCK): khóa dòng để giao dịch khác không sửa/chen vào cho tới khi giao dịch này xong...
                + "FROM cleaning_task ct WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                // ...nối bảng tài khoản lấy tên người nhận...
                + "LEFT JOIN account a ON a.account_id = ct.assigned_account_id "
                // ...chỉ lấy việc đang mở (Pending hoặc In Progress) của villa.
                + "WHERE ct.villa_id = ? AND ct.status IN (N'Pending', N'In Progress')";
        // Chuẩn bị câu lệnh trên kết nối của giao dịch.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: mã villa.
            statement.setInt(1, villaId);
            // Chạy truy vấn.
            try (ResultSet result = statement.executeQuery()) {
                // Có dòng thì đổi thành đối tượng việc, không thì null.
                return result.next() ? mapTask(result) : null;
            }
        }
    }

    // findOpenByTreatmentRoomForUpdate: tương tự hàm trên nhưng cho phòng trị liệu spa.
    @Override
    public CleaningTask findOpenByTreatmentRoomForUpdate(
            Connection connection, int treatmentRoomId) throws SQLException {
        // Câu SQL: chọn các cột của việc dọn và tên người nhận...
        String sql = "SELECT ct.task_id, ct.villa_id, ct.assigned_account_id, ct.task_type, "
                + "ct.priority, ct.status, ct.assigned_at, ct.completed_at, ct.notes, "
                + "a.full_name AS assignee_name "
                // ...khóa dòng (UPDLOCK, HOLDLOCK, ROWLOCK)...
                + "FROM cleaning_task ct WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                // ...nối bảng tài khoản...
                + "LEFT JOIN account a ON a.account_id = ct.assigned_account_id "
                // ...chỉ lấy việc đang mở của phòng trị liệu.
                + "WHERE ct.treatment_room_id = ? AND ct.status IN (N'Pending', N'In Progress')";
        // Chuẩn bị câu lệnh.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: mã phòng trị liệu.
            statement.setInt(1, treatmentRoomId);
            // Chạy truy vấn.
            try (ResultSet result = statement.executeQuery()) {
                // Có dòng thì đổi thành đối tượng việc, không thì null.
                return result.next() ? mapTask(result) : null;
            }
        }
    }

    // findTreatmentRoomNameForTask: tìm tên phòng trị liệu của một việc dọn.
    @Override
    public String findTreatmentRoomNameForTask(Connection connection, int taskId)
            throws SQLException {
        // Câu SQL: lấy tên phòng từ việc dọn nối với phòng trị liệu theo mã việc.
        String sql = "SELECT tr.room_name FROM cleaning_task ct "
                + "JOIN treatment_room tr ON tr.treatment_room_id = ct.treatment_room_id "
                + "WHERE ct.task_id = ?";
        // Chuẩn bị câu lệnh.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: mã việc.
            statement.setInt(1, taskId);
            // Chạy truy vấn.
            try (ResultSet result = statement.executeQuery()) {
                // Có dòng thì trả về tên phòng, không thì null.
                return result.next() ? result.getString("room_name") : null;
            }
        }
    }

    // findById: đọc việc dọn theo mã (không khóa).
    @Override
    public CleaningTask findById(int taskId) throws SQLException {
        // Câu SQL: các cột của việc dọn và tên người nhận, theo mã việc.
        String sql = "SELECT ct.task_id, ct.villa_id, ct.assigned_account_id, ct.task_type, "
                + "ct.priority, ct.status, ct.assigned_at, ct.completed_at, ct.notes, "
                + "a.full_name AS assignee_name FROM cleaning_task ct "
                + "LEFT JOIN account a ON a.account_id = ct.assigned_account_id WHERE ct.task_id = ?";
        // Mở kết nối riêng và chuẩn bị câu lệnh; tự đóng khi xong.
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: mã việc.
            statement.setInt(1, taskId);
            // Chạy truy vấn.
            try (ResultSet result = statement.executeQuery()) {
                // Có dòng thì đổi thành đối tượng việc, không thì null.
                return result.next() ? mapTask(result) : null;
            }
        }
    }

    // findByIdForUpdate: đọc việc dọn theo mã và khóa dòng (dùng trong giao dịch).
    @Override
    public CleaningTask findByIdForUpdate(Connection connection, int taskId) throws SQLException {
        // Câu SQL: các cột của việc dọn và tên người nhận...
        String sql = "SELECT ct.task_id, ct.villa_id, ct.assigned_account_id, ct.task_type, "
                + "ct.priority, ct.status, ct.assigned_at, ct.completed_at, ct.notes, "
                + "a.full_name AS assignee_name "
                // ...khóa dòng (UPDLOCK, HOLDLOCK, ROWLOCK)...
                + "FROM cleaning_task ct WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                // ...theo mã việc.
                + "LEFT JOIN account a ON a.account_id = ct.assigned_account_id WHERE ct.task_id = ?";
        // Chuẩn bị câu lệnh trên kết nối của giao dịch.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: mã việc.
            statement.setInt(1, taskId);
            // Chạy truy vấn.
            try (ResultSet result = statement.executeQuery()) {
                // Có dòng thì đổi thành đối tượng việc, không thì null.
                return result.next() ? mapTask(result) : null;
            }
        }
    }

    // mapTask: đổi một dòng kết quả thành đối tượng việc dọn.
    private CleaningTask mapTask(ResultSet result) throws SQLException {
        // Tạo đối tượng mới.
        CleaningTask task = new CleaningTask();
        // Mã việc.
        task.setTaskId(result.getInt("task_id"));
        // Mã villa.
        task.setVillaId(result.getInt("villa_id"));
        // Đọc mã người nhận.
        int assigneeId = result.getInt("assigned_account_id");
        // Gán người nhận hoặc null nếu chưa có.
        task.setAssignedAccountId(result.wasNull() ? null : assigneeId);
        // Loại việc (đổi chuỗi sang enum).
        task.setTaskType(CleaningTaskType.fromDbValue(result.getString("task_type")));
        // Mức ưu tiên.
        task.setPriority(CleaningPriority.fromDbValue(result.getString("priority")));
        // Trạng thái việc.
        task.setStatus(CleaningTaskStatus.fromDbValue(result.getString("status")));
        // Thời điểm nhận việc.
        task.setAssignedAt(localDateTime(result.getTimestamp("assigned_at")));
        // Thời điểm hoàn tất.
        task.setCompletedAt(localDateTime(result.getTimestamp("completed_at")));
        // Ghi chú (chứa checklist và ghi chú dạng JSON).
        task.setNotes(result.getString("notes"));
        // Tên người nhận.
        task.setAssigneeName(result.getString("assignee_name"));
        // Trả về đối tượng.
        return task;
    }

    // insertInProgress: thêm việc dọn villa mới ở trạng thái In Progress.
    @Override
    public int insertInProgress(Connection connection, CleaningTask task) throws SQLException {
        // Câu SQL INSERT: các cột của việc dọn; trạng thái cố định In Progress, giờ hoàn tất và ghi chú để NULL.
        String sql = "INSERT INTO cleaning_task "
                + "(villa_id, assigned_account_id, task_type, priority, status, assigned_at, completed_at, notes) "
                + "VALUES (?, ?, ?, ?, N'In Progress', ?, NULL, NULL)";
        // Chuẩn bị câu lệnh và yêu cầu trả về khóa tự tăng (mã việc mới).
        try (PreparedStatement statement = connection.prepareStatement(
                sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            // Tham số 1: mã villa.
            statement.setInt(1, task.getVillaId());
            // Tham số 2: mã người nhận.
            statement.setInt(2, task.getAssignedAccountId());
            // Tham số 3: loại việc.
            statement.setString(3, task.getTaskType().toDbValue());
            // Tham số 4: mức ưu tiên.
            statement.setString(4, task.getPriority().toDbValue());
            // Tham số 5: giờ nhận việc.
            statement.setTimestamp(5, Timestamp.valueOf(task.getAssignedAt()));
            // Chạy câu lệnh thêm.
            statement.executeUpdate();
            // Lấy mã vừa được sinh.
            try (ResultSet keys = statement.getGeneratedKeys()) {
                // Không có mã trả về...
                if (!keys.next()) {
                    // ...báo lỗi SQL.
                    throw new SQLException("Cleaning task insert returned no identity");
                }
                // Trả về mã việc mới.
                return keys.getInt(1);
            }
        }
    }

    // insertInProgressForRoom: thêm việc dọn phòng trị liệu spa ở trạng thái In Progress.
    @Override
    public int insertInProgressForRoom(
            Connection connection, int treatmentRoomId, int accountId,
            CleaningTaskType taskType, CleaningPriority priority, LocalDateTime assignedAt)
            throws SQLException {
        // Câu SQL INSERT: villa_id để NULL, gán mã phòng trị liệu; trạng thái cố định In Progress.
        String sql = "INSERT INTO cleaning_task "
                + "(villa_id, treatment_room_id, assigned_account_id, task_type, priority, status, "
                + "assigned_at, completed_at, notes) "
                + "VALUES (NULL, ?, ?, ?, ?, N'In Progress', ?, NULL, NULL)";
        // Chuẩn bị câu lệnh và yêu cầu trả về khóa tự tăng.
        try (PreparedStatement statement = connection.prepareStatement(
                sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            // Tham số 1: mã phòng trị liệu.
            statement.setInt(1, treatmentRoomId);
            // Tham số 2: mã người nhận.
            statement.setInt(2, accountId);
            // Tham số 3: loại việc.
            statement.setString(3, taskType.toDbValue());
            // Tham số 4: mức ưu tiên.
            statement.setString(4, priority.toDbValue());
            // Tham số 5: giờ nhận việc.
            statement.setTimestamp(5, Timestamp.valueOf(assignedAt));
            // Chạy câu lệnh thêm.
            statement.executeUpdate();
            // Lấy mã vừa được sinh.
            try (ResultSet keys = statement.getGeneratedKeys()) {
                // Không có mã trả về...
                if (!keys.next()) {
                    // ...báo lỗi SQL.
                    throw new SQLException("Cleaning task insert returned no identity");
                }
                // Trả về mã việc mới.
                return keys.getInt(1);
            }
        }
    }

    // claimPending: nhận một việc đang chờ (Pending) chuyển sang In Progress kiểu so sánh-và-đặt.
    @Override
    public int claimPending(
            Connection connection, int taskId, int accountId,
            String priority, LocalDateTime assignedAt) throws SQLException {
        // Câu SQL UPDATE: đặt trạng thái In Progress, người nhận, giờ nhận, ưu tiên...
        String sql = "UPDATE cleaning_task SET status = N'In Progress', assigned_account_id = ?, "
                // ...chỉ khi việc vẫn còn Pending (nếu có người nhận trước thì không dòng nào bị đổi).
                + "assigned_at = ?, priority = ? WHERE task_id = ? AND status = N'Pending'";
        // Chuẩn bị câu lệnh.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: mã người nhận.
            statement.setInt(1, accountId);
            // Tham số 2: giờ nhận việc.
            statement.setTimestamp(2, Timestamp.valueOf(assignedAt));
            // Tham số 3: mức ưu tiên.
            statement.setString(3, priority);
            // Tham số 4: mã việc.
            statement.setInt(4, taskId);
            // Trả về số dòng bị đổi: 1 là thành công, 0 là có người nhận trước.
            return statement.executeUpdate();
        }
    }

    // updateProgress: lưu tiến độ (cột notes) của việc.
    @Override
    public int updateProgress(
            Connection connection, int taskId, int accountId,
            String notes) throws SQLException {
        // Câu SQL UPDATE: ghi notes; nếu việc chưa có người nhận thì gán người đang thao tác (COALESCE)...
        String sql = "UPDATE cleaning_task SET notes = ?, assigned_account_id = COALESCE(assigned_account_id, ?) "
                // ...chỉ khi việc đang In Progress hoặc Pending, và người nhận là chính người này hoặc chưa có ai.
                + "WHERE task_id = ? AND status IN (N'In Progress', N'Pending') AND (assigned_account_id = ? OR assigned_account_id IS NULL)";
        // Chuẩn bị câu lệnh.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: nội dung notes.
            statement.setString(1, notes);
            // Tham số 2: mã người thao tác (dùng khi việc chưa có người nhận).
            statement.setInt(2, accountId);
            // Tham số 3: mã việc.
            statement.setInt(3, taskId);
            // Tham số 4: mã người thao tác (điều kiện kiểm tra quyền sở hữu).
            statement.setInt(4, accountId);
            // Trả về số dòng bị đổi.
            return statement.executeUpdate();
        }
    }

    // complete: đánh dấu việc dọn hoàn tất.
    @Override
    public int complete(
            Connection connection, int taskId, int accountId,
            String notes, LocalDateTime completedAt) throws SQLException {
        // Câu SQL UPDATE: đặt trạng thái Completed, giờ hoàn tất, notes; nếu chưa có người nhận thì gán người đang thao tác...
        String sql = "UPDATE cleaning_task SET status = N'Completed', completed_at = ?, notes = ?, assigned_account_id = COALESCE(assigned_account_id, ?) "
                // ...chỉ khi việc đang In Progress hoặc Pending, và người nhận là chính người này hoặc chưa có ai.
                + "WHERE task_id = ? AND status IN (N'In Progress', N'Pending') AND (assigned_account_id = ? OR assigned_account_id IS NULL)";
        // Chuẩn bị câu lệnh.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: giờ hoàn tất.
            statement.setTimestamp(1, Timestamp.valueOf(completedAt));
            // Tham số 2: nội dung notes.
            statement.setString(2, notes);
            // Tham số 3: mã người thao tác (dùng khi việc chưa có người nhận).
            statement.setInt(3, accountId);
            // Tham số 4: mã việc.
            statement.setInt(4, taskId);
            // Tham số 5: mã người thao tác (điều kiện kiểm tra quyền sở hữu).
            statement.setInt(5, accountId);
            // Trả về số dòng bị đổi: 1 là thành công, 0 là việc đã đổi trạng thái hoặc không phải của người này.
            return statement.executeUpdate();
        }
    }

    // insertPendingIfAbsent: tạo việc dọn ở trạng thái Pending cho villa, chỉ khi villa chưa có việc nào đang mở.
    @Override
    public int insertPendingIfAbsent(
            Connection connection, int villaId, String taskType, String priority)
            throws SQLException {
        // Câu SQL INSERT ... SELECT: chèn một dòng với chưa có người nhận, trạng thái Pending...
        String sql = "INSERT INTO cleaning_task "
                + "(villa_id, assigned_account_id, task_type, priority, status, assigned_at, completed_at, notes) "
                + "SELECT ?, NULL, ?, ?, N'Pending', NULL, NULL, NULL "
                // ...chỉ khi không tồn tại việc đang mở (Pending hoặc In Progress) của villa (tránh trùng việc).
                + "WHERE NOT EXISTS (SELECT 1 FROM cleaning_task "
                + "WHERE villa_id = ? AND status IN (N'Pending', N'In Progress'))";
        // Chuẩn bị câu lệnh.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: mã villa.
            statement.setInt(1, villaId);
            // Tham số 2: loại việc.
            statement.setString(2, taskType);
            // Tham số 3: mức ưu tiên.
            statement.setString(3, priority);
            // Tham số 4: mã villa (cho điều kiện NOT EXISTS).
            statement.setInt(4, villaId);
            // Trả về số dòng được thêm (0 nếu villa đã có việc mở).
            return statement.executeUpdate();
        }
    }

    // insertPendingForDirtyVillas: tạo hàng loạt việc Pending cho các villa đang bẩn mà chưa có việc (dùng khi kiểm toán đêm).
    @Override
    public int insertPendingForDirtyVillas(Connection connection, LocalDate businessDate)
            throws SQLException {
        // Câu SQL INSERT ... SELECT: mỗi villa bẩn thành một việc.
        String sql = "INSERT INTO cleaning_task "
                + "(villa_id, treatment_room_id, assigned_account_id, task_type, priority, status, "
                + "assigned_at, completed_at, notes) "
                + "SELECT v.villa_id, NULL, NULL, "
                // Loại việc: villa đang có khách (Occupied) thì Stayover Service, ngược lại Departure Clean.
                + "CASE WHEN v.front_desk_status = N'Occupied' "
                + "THEN N'Stayover Service' ELSE N'Departure Clean' END, "
                // Mức ưu tiên: villa đang có khách thì Low...
                + "CASE WHEN v.front_desk_status = N'Occupied' THEN N'Low' "
                // ...villa sắp có khách đến, hoặc có đặt phòng đã xác nhận cùng hạng villa nhận phòng hôm nay thì High...
                + "WHEN v.front_desk_status = N'Expected Arrival' OR EXISTS ("
                + "SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id "
                + "WHERE rb.villa_category_id = v.villa_category_id "
                + "AND rb.status = N'Reserved' AND b.booking_status = N'Confirmed' "
                // ...ngược lại Medium.
                + "AND b.check_in_date = ?) THEN N'High' ELSE N'Medium' END, "
                // Trạng thái Pending; chưa có người nhận, giờ nhận, giờ hoàn tất, ghi chú.
                + "N'Pending', NULL, NULL, NULL "
                // Chỉ lấy villa đang ở trạng thái vệ sinh Dirty...
                + "FROM villa v WHERE v.housekeeping_status = N'Dirty' "
                // ...và trạng thái lễ tân là Occupied, Vacant hoặc Expected Arrival (không lấy villa đang bị khóa)...
                + "AND v.front_desk_status IN (N'Occupied', N'Vacant', N'Expected Arrival') "
                // ...và chưa có việc dọn đang mở (có khóa để tránh trùng khi chạy đồng thời)...
                + "AND NOT EXISTS (SELECT 1 FROM cleaning_task ct WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE ct.villa_id = v.villa_id AND ct.status IN (N'Pending', N'In Progress')) "
                // ...và không còn báo hỏng chưa giải quyết.
                + "AND NOT EXISTS (SELECT 1 FROM maintenance_report mr "
                + "WHERE mr.villa_id = v.villa_id AND mr.status <> N'Resolved')";
        // Chuẩn bị câu lệnh.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Tham số 1: ngày nghiệp vụ (để xác định khách nhận phòng hôm nay).
            statement.setObject(1, businessDate);
            // Trả về số việc đã được tạo.
            return statement.executeUpdate();
        }
    }

    // localDateTime: đổi Timestamp của SQL sang LocalDateTime, giữ null nếu không có.
    private LocalDateTime localDateTime(Timestamp timestamp) {
        // Trả về null nếu không có giá trị, ngược lại đổi sang LocalDateTime.
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
