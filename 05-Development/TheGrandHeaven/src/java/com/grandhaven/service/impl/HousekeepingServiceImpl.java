// Khai báo package: lớp nằm ở tầng service/impl, nơi hiện thực các nghiệp vụ của Module 6.
package com.grandhaven.service.impl;

// Các import từ constant: các hằng số/enum dùng chung (checklist dọn, mức ưu tiên, trạng thái việc, loại việc, làn dashboard, trạng thái lễ tân, trạng thái vệ sinh).
import com.grandhaven.constant.CleaningChecklist;
import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskStatus;
import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.constant.DashboardLane;
import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
// Các import dao: các lớp truy cập database (nhật ký, việc dọn, báo hỏng, kiểm tra cấu trúc bảng, villa, trạng thái villa).
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.CleaningTaskDao;
import com.grandhaven.dao.MaintenanceReportDao;
import com.grandhaven.dao.HousekeepingSchemaDao;
import com.grandhaven.dao.VillaDao;
import com.grandhaven.dao.VillaStateDao;
// HousekeepingActor: thông tin người đang thao tác (mã tài khoản + vai trò).
import com.grandhaven.dto.HousekeepingActor;
// Các import dto/request: dữ liệu form gửi lên (hoàn tất việc, bộ lọc dashboard, bắt đầu việc).
import com.grandhaven.dto.request.CompleteTaskRequest;
import com.grandhaven.dto.request.DashboardFilter;
import com.grandhaven.dto.request.StartTaskRequest;
// Các import dto/response: dữ liệu trả về cho giao diện (checklist, kết quả hoàn tất, thẻ dashboard, dashboard, hàng spa, việc đã xong, thẻ việc, chi tiết việc, hàng villa).
import com.grandhaven.dto.response.ChecklistItemView;
import com.grandhaven.dto.response.CompleteTaskResponse;
import com.grandhaven.dto.response.DashboardItem;
import com.grandhaven.dto.response.DashboardResponse;
import com.grandhaven.dto.response.SpaCleaningRow;
import com.grandhaven.dto.response.CompletedCleaningTaskView;
import com.grandhaven.dto.response.TaskCardResponse;
import com.grandhaven.dto.response.TaskDetailResponse;
import com.grandhaven.dto.response.VillaCleaningRow;
// BusinessException: lỗi nghiệp vụ có mã M6-xxx, thông báo và mã HTTP.
import com.grandhaven.exception.BusinessException;
// Các import model: AuditLog (nhật ký), CleaningTask (việc dọn), Villa.
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.CleaningTask;
import com.grandhaven.model.Villa;
// HousekeepingService: interface mà lớp này hiện thực. HousekeepingPolicy/Capabilities: tham số vận hành và khả năng của database.
import com.grandhaven.service.HousekeepingService;
import com.grandhaven.util.HousekeepingPolicy;
import com.grandhaven.util.HousekeepingCapabilities;
// Các import JDBC và java.time: kết nối database, lỗi SQL, đồng hồ hệ thống (Clock), ngày và giờ.
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
// Các import java.util: danh sách, tập hợp, bộ so sánh, UUID; java.util.logging: ghi log hệ thống.
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ============================================================================
 * DỊCH VỤ THỰC THI NGHIỆP VỤ BUỒNG PHÒNG VÀ CHECKLIST VỆ SINH (SERVICE LAYER)
 * ============================================================================
 * Layer   : Service Implementation
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Điều phối Kanban và phân chia công việc buồng phòng),
 *           UC27 (Thực hiện checklist kiểm tra và nghiệm thu dọn phòng sạch)
 * BR      : BR-03 (Phân quyền 2 tầng: chỉ Housekeeper trong ca trực được nhận và dọn phòng),
 *           BR-08 (Checklist vệ sinh bắt buộc; cập nhật trạng thái Clean đưa phòng vào kinh doanh),
 *           BR-09 (Chặn dọn phòng nếu phòng đang bị khóa bảo trì OOO/OOS),
 *           BR-11 (Ghi nhận Audit Log toàn vẹn mọi thay đổi trạng thái buồng phòng)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Điều phối luồng công việc dọn dẹp hàng ngày và dọn phòng sau check-out của resort:
 *   1. Xây dựng bảng Kanban 4 làn tự động phân loại phòng theo mức độ ưu tiên (CleaningPriority).
 *   2. Ngăn ngừa nhận trùng công việc bằng cơ chế Bi quan khóa (Pessimistic Locking `SELECT ... FOR UPDATE`).
 *   3. Kiểm soát phạm vi dịch vụ (Scope Control): Housekeeping chỉ dọn phòng Villa lưu trú,
 *      tách biệt hoàn toàn phòng Spa (phòng Spa có quy trình vô trùng riêng do kỹ thuật viên Spa phụ trách).
 *   4. Đảm bảo phòng sạch tiêu chuẩn 5 sao trước khi bàn giao cho Lễ tân đón khách mới.
 * ============================================================================
 */
// Lớp hiện thực HousekeepingService: toàn bộ nghiệp vụ dọn villa (dashboard, bắt đầu, lưu tiến độ, hoàn tất, lịch sử).
public class HousekeepingServiceImpl implements HousekeepingService {
    // LOGGER: bộ ghi log của lớp, dùng ghi lỗi nghiêm trọng.
    private static final Logger LOGGER = Logger.getLogger(HousekeepingServiceImpl.class.getName());
    // taskDao: truy cập bảng việc dọn (cleaning_task).
    private final CleaningTaskDao taskDao;
    // villaDao: đọc/khóa/cập nhật trạng thái villa.
    private final VillaStateDao villaDao;
    // villaInfoDao: đọc thông tin villa (ví dụ số hiệu).
    private final VillaDao villaInfoDao;
    // maintenanceDao: truy cập báo hỏng/bảo trì.
    private final MaintenanceReportDao maintenanceDao;
    // auditLogDao: ghi nhật ký thao tác (audit log).
    private final AuditLogDao auditLogDao;
    // tx: bộ chạy giao dịch (mở transaction, commit nếu thành công, rollback nếu lỗi).
    private final HousekeepingTx tx;
    // policy: các tham số vận hành (múi giờ, chu kỳ làm mới...).
    private final HousekeepingPolicy policy;
    // clock: đồng hồ (tiêm từ ngoài để dễ kiểm thử với thời gian giả).
    private final Clock clock;
    // schemaDao: kiểm tra database có những bảng/cột tùy chọn nào.
    private final HousekeepingSchemaDao schemaDao;

    // Constructor: nhận tất cả thành phần cần thiết từ ngoài vào (tiêm phụ thuộc) và gán vào các trường bên dưới.
    public HousekeepingServiceImpl(
            CleaningTaskDao taskDao,
            VillaStateDao villaDao,
            MaintenanceReportDao maintenanceDao,
            AuditLogDao auditLogDao,
            HousekeepingTx tx,
            HousekeepingPolicy policy,
            Clock clock,
            VillaDao villaInfoDao,
            HousekeepingSchemaDao schemaDao) {
        // Gán từng tham số vào trường tương ứng của đối tượng.
        this.taskDao = taskDao;
        this.villaDao = villaDao;
        this.villaInfoDao = villaInfoDao;
        this.maintenanceDao = maintenanceDao;
        this.auditLogDao = auditLogDao;
        this.tx = tx;
        this.policy = policy;
        this.clock = clock;
        this.schemaDao = schemaDao;
    }

    // Đánh dấu hàm ghi đè (override) hàm trong interface HousekeepingService.
    @Override
    // BR-08: Phân loại thứ tự dọn phòng ưu tiên dựa trên lịch khách đến (Today's Arrivals)
    // getDashboard: dựng dữ liệu dashboard dọn phòng (4 làn Kanban) cho người đang đăng nhập. actor = người dùng, filter = bộ lọc.
    public DashboardResponse getDashboard(HousekeepingActor actor, DashboardFilter filter) {
        // Kiểm tra quyền: chỉ Housekeeper hoặc Admin/Manager được vào; sai quyền thì ném lỗi M6-003.
        requireHousekeepingOperationsAccess(actor);
        // Bảo đảm kiểm toán đêm của hôm nay đã chạy trước khi hiển thị (nếu chưa thì chạy bù).
        HousekeepingJobRuntime.ensureNightAuditRanToday();
        // Bọc try vì truy vấn database có thể ném SQLException.
        try {
            // Lấy ngày hôm nay theo múi giờ của resort (Asia/Ho_Chi_Minh), không theo múi giờ máy chủ.
            LocalDate today = LocalDate.now(clock.withZone(policy.zone()));
            // Tạo đối tượng kết quả dashboard.
            DashboardResponse response = new DashboardResponse();
            // readOnly = true nếu người dùng không có quyền ghi (chỉ được xem).
            response.setReadOnly(!actor.canWrite());
            // Cho giao diện biết bao nhiêu giây thì tự làm mới một lần.
            response.setRefreshSeconds(policy.refreshSeconds());
            // Nếu không có bộ lọc thì dùng bộ lọc mặc định (không lọc gì).
            DashboardFilter activeFilter = filter == null ? new DashboardFilter(null) : filter;
            // Danh sách villa thô, ban đầu rỗng.
            List<VillaCleaningRow> rows = Collections.emptyList();
            // Chỉ truy vấn villa khi bộ lọc có bao gồm villa.
            if (activeFilter.isIncludeVillas()) {
                // Thử truy vấn đầy đủ (có kèm dữ liệu lịch khách đến).
                try {
                    // Lấy các villa cần dọn của hôm nay, lọc theo hạng villa và khu vực nếu người dùng chọn.
                    rows = taskDao.findDashboardVillas(today,
                            activeFilter.getVillaCategoryId(), activeFilter.getZone());
                // Nếu không đọc được lịch khách đến (lỗi SQL)...
                } catch (SQLException arrivalException) {
                    // Ghi chú gốc (BR-08): vẫn phải tiếp tục phân công dù không đọc được lịch khách đến.
                    // BR-08: keep dispatching work when the arrival schedule cannot be read.
                    // Báo cho giao diện biết dữ liệu khách đến không có sẵn (để hiển thị cảnh báo).
                    response.setArrivalDataAvailable(false);
                    // Truy vấn lại bằng câu SQL không cần dữ liệu khách đến.
                    rows = taskDao.findDashboardVillasWithoutArrivalData(today,
                            activeFilter.getVillaCategoryId(), activeFilter.getZone());
                }
            }
            // Dò xem database có những tính năng tùy chọn nào (probe).
            HousekeepingCapabilities capabilities = schemaDao.probe();
            // Hiện tại tắt phần phòng spa trên dashboard Housekeeping (dọn phòng spa tách riêng).
            response.setSpaRoomsEnabled(false);
            // Đầu ngày hôm nay (00:00).
            LocalDateTime todayStart = today.atStartOfDay();
            // Đầu ngày mai (00:00), dùng làm mốc kết thúc khoảng thời gian hôm nay.
            LocalDateTime tomorrowStart = today.plusDays(1).atStartOfDay();
            // Lấy danh sách việc dọn villa đã hoàn tất trong hôm nay, đóng gói vào danh sách mới.
            List<CompletedCleaningTaskView> completedToday =
                    new ArrayList<>(taskDao.findCompletedVillaTasks(todayStart, tomorrowStart));
            // Gán danh sách việc đã xong vào kết quả để hiển thị.
            response.setCompletedToday(completedToday);
            // Danh sách thẻ sẽ hiển thị trên dashboard.
            List<DashboardItem> items = new ArrayList<>();
            // Biến đếm số việc ưu tiên cao bị ẩn (hiện luôn bằng 0).
            int hiddenHighCount = 0;
            // Duyệt từng villa thô để phân loại.
            for (VillaCleaningRow row : rows) {
                // classify: quyết định villa vào làn nào, ưu tiên gì, có nhận việc được không (xem CleaningPriorityCalculator).
                DashboardItem item = CleaningPriorityCalculator.classify(row, actor.getAccountId(), policy);
                // classify trả về null nghĩa là villa này không cần hiển thị...
                if (item == null) {
                    // ...bỏ qua, chuyển sang villa kế tiếp.
                    continue;
                }
                // Nếu người dùng chỉ muốn xem việc của mình mà thẻ này không thuộc làn "Việc của tôi"...
                if (activeFilter.isMineOnly() && item.getLane() != DashboardLane.MY_TASKS) {
                    // ...thì bỏ qua thẻ này.
                    continue;
                }
                // Thêm thẻ vào danh sách hiển thị.
                items.add(item);
            }
            // Sắp xếp các thẻ theo thứ tự: làn, ưu tiên, giờ trả phòng, số villa.
            items.sort(CleaningPriorityCalculator.ORDER);
            // Duyệt từng thẻ để đếm số liệu và chia vào các làn.
            for (DashboardItem item : items) {
                // Thẻ có ưu tiên cao (HIGH)...
                if (item.getPriority() == CleaningPriority.HIGH) {
                    // ...thì cộng 1 vào bộ đếm ưu tiên cao.
                    response.setHighPriorityCount(response.getHighPriorityCount() + 1);
                }
                // Thẻ có trạng thái dọn "In Progress" (đang dọn)...
                if ("In Progress".equals(item.getCleaningStatus())) {
                    // ...thì cộng 1 vào bộ đếm đang dọn.
                    response.setInProgressCount(response.getInProgressCount() + 1);
                }
                // Làn "Việc của tôi": thêm vào danh sách myTasks.
                if (item.getLane() == DashboardLane.MY_TASKS) {
                    response.getMyTasks().add(item);
                // Làn hàng đợi: thêm vào danh sách queue.
                } else if (item.getLane() == DashboardLane.QUEUE) {
                    response.getQueue().add(item);
                // Làn chờ trả phòng: thêm vào danh sách waitingCheckout.
                } else if (item.getLane() == DashboardLane.WAITING_CHECKOUT) {
                    response.getWaitingCheckout().add(item);
                // Làn bị khóa bảo trì: thêm vào danh sách locked.
                } else if (item.getLane() == DashboardLane.LOCKED) {
                    response.getLocked().add(item);
                }
            }
            // Gán số việc ưu tiên cao bị ẩn.
            response.setHiddenHighCount(hiddenHighCount);
            // noTasks = true nếu không có thẻ nào (để giao diện hiện "không có việc").
            response.setNoTasks(items.isEmpty());
            // Trả kết quả dashboard.
            return response;
        // Bắt lỗi SQL từ các truy vấn ở trên...
        } catch (SQLException exception) {
            // ...đổi thành lỗi hệ thống M6-015: ghi log mức SEVERE kèm mã tra cứu (correlationId) và trả mã đó cho người dùng.
            throw HousekeepingTx.internalError(exception);
        }
    }

    // Đánh dấu hàm ghi đè hàm trong interface.
    @Override
    // BR-03: Kiểm tra phân quyền Housekeeper nhận việc dọn phòng
    // startTask: nhân viên bấm "Bắt đầu dọn" một villa. Trả về thẻ việc vừa nhận hoặc đang làm.
    public TaskCardResponse startTask(HousekeepingActor actor, StartTaskRequest request) {
        // Kiểm tra quyền truy cập khu vực dọn phòng.
        requireHousekeepingOperationsAccess(actor);
        // Không có yêu cầu thì báo thiếu mã villa...
        if (request == null) {
            // ...ném lỗi dữ liệu không hợp lệ (trường villaId).
            throw invalid("villaId");
        }
        // Nếu yêu cầu là dọn phòng spa...
        if (request.isSpaRoom()) {
            // ...từ chối với lỗi M6-004, mã HTTP 400, vì Housekeeping chỉ dọn villa.
            throw new BusinessException("M6-004", "Housekeeping chỉ hỗ trợ dọn dẹp Villa, không dọn phòng Spa", 400);
        }
        // Chạy toàn bộ phần dưới trong MỘT giao dịch database: lỗi ở bước nào thì hủy hết (rollback).
        return tx.inTransaction(connection -> {
            // Bước 1: khóa dòng villa trong database (khóa bi quan) để hai nhân viên bấm cùng lúc không nhận trùng.
            // Bước 1: Khóa bi quan (Pessimistic Locking - WITH UPDLOCK, ROWLOCK) để ngăn chặn tranh chấp nhận phòng giữa 2 Housekeeper cùng lúc
            // lockVilla: đọc villa kèm khóa; chỉ giao dịch này được sửa villa cho đến khi xong.
            VillaStateDao.LockedVilla villa = villaDao.lockVilla(connection, request.getVillaId());
            // Không tìm thấy villa...
            if (villa == null) {
                // ...báo lỗi không tìm thấy (M6-002, HTTP 404).
                throw notFound("villa");
            }

            // Đếm số báo hỏng đang mở của villa.
            int openReports = maintenanceDao.countOpenByVilla(connection, villa.getVillaId());
            // Nếu còn báo hỏng mở, hoặc lễ tân đã khóa villa (OOO/OOS)...
            if (openReports > 0 || isMaintenanceLocked(villa.getFrontDeskStatus())) {
                // ...lấy mã báo hỏng đầu tiên để nêu trong thông báo.
                Integer reportId = maintenanceDao.firstOpenReportId(connection, villa.getVillaId());
                // ...thì không cho bắt đầu dọn: ném lỗi M6-005.
                throw new BusinessException("M6-005",
                        // Nội dung thông báo: villa nào đang bị khóa bởi báo hỏng số mấy.
                        "Villa " + villa.getVillaNumber() + " đang bị khoá bởi báo cáo bảo trì #"
                                // Nếu không lấy được mã báo hỏng thì hiện dấu ?. Mã HTTP 409 (xung đột trạng thái).
                                + (reportId == null ? "?" : reportId), 409);
            }
            // Nếu khách chưa trả phòng (trạng thái DEPARTURE)...
            if (villa.getFrontDeskStatus() == FrontDeskStatus.DEPARTURE) {
                // ...thì chưa được dọn: ném lỗi M6-007.
                throw new BusinessException("M6-007",
                        "Khách chưa trả phòng villa " + villa.getVillaNumber(), 409);
            }

            // Tìm việc dọn đang mở của villa này và khóa luôn dòng đó (để không ai sửa cùng lúc).
            CleaningTask openTask = taskDao.findOpenByVillaForUpdate(connection, villa.getVillaId());
            // Nếu đã có việc mở và nó đang ở trạng thái In Progress...
            if (openTask != null && openTask.getStatus() == CleaningTaskStatus.IN_PROGRESS) {
                // ...và đã có người nhận...
                if (openTask.getAssignedAccountId() != null
                        // ...chính là nhân viên đang bấm thì đây là bấm lặp lại (hoặc tải lại trang)...
                        && openTask.getAssignedAccountId() == actor.getAccountId()) {
                    // ...nên trả về luôn thẻ việc cũ, không tạo thêm.
                    return taskCard(openTask, villa.getVillaNumber());
                }
                // Ngược lại là người khác đang dọn: ném lỗi M6-004, HTTP 409.
                throw new BusinessException("M6-004",
                        // Thông báo: villa vừa được <tên người> nhận dọn.
                        "Villa " + villa.getVillaNumber() + " vừa được "
                                + safeAssignee(openTask.getAssigneeName()) + " nhận dọn", 409);
            }

            // Lấy ngày hôm nay theo múi giờ resort.
            LocalDate today = LocalDate.now(clock.withZone(policy.zone()));
            // Đọc lại dữ liệu dashboard của riêng villa này để biết ưu tiên và loại việc.
            VillaCleaningRow row = taskDao.findDashboardVilla(connection, villa.getVillaId(), today);
            // Nếu villa không còn trong danh sách cần dọn, hoặc villa đã sạch mà chưa có việc mở...
            if (row == null || villa.getHousekeepingStatus() == HousekeepingStatus.CLEAN
                    && openTask == null) {
                // ...thì báo M6-017: villa đã sạch, không có việc cần làm.
                throw new BusinessException("M6-017",
                        "Villa " + villa.getVillaNumber() + " đã sạch, không có việc cần làm", 409);
            }
            // Phân loại lại villa để lấy mức ưu tiên cho việc sắp nhận.
            DashboardItem dispatch = CleaningPriorityCalculator.classify(row, actor.getAccountId(), policy);
            // Nếu classify không cho kết quả hoặc không có mức ưu tiên...
            if (dispatch == null || dispatch.getPriority() == null) {
                // ...cũng coi như không có việc cần làm.
                throw new BusinessException("M6-017",
                        "Villa " + villa.getVillaNumber() + " đã sạch, không có việc cần làm", 409);
            }
            // taskId: mã việc dọn (sẽ gán ở nhánh bên dưới).
            int taskId;
            // Trường hợp 1: đã có sẵn một việc ở trạng thái chờ (Pending) từ trước.
            if (openTask != null) {
                // claimPending: cập nhật kiểu so sánh-và-đặt: chỉ nhận được nếu việc vẫn còn Pending; trả về 1 nếu thành công.
                if (taskDao.claimPending(connection, openTask.getTaskId(), actor.getAccountId(),
                        // Ghi ai nhận, mức ưu tiên và thời điểm nhận.
                        dispatch.getPriority().toDbValue(), LocalDateTime.now(clock)) != 1) {
                    // Không cập nhật được (có người nhận trước) thì báo lỗi xung đột M6-016.
                    throw concurrentUpdate();
                }
                // Ghi nhớ mã việc.
                taskId = openTask.getTaskId();
                // Cập nhật lại đối tượng việc trong bộ nhớ cho khớp với database:
                openTask.setTaskId(taskId);
                // - trạng thái chuyển sang đang dọn,
                openTask.setStatus(CleaningTaskStatus.IN_PROGRESS);
                // - người nhận là nhân viên này,
                openTask.setAssignedAccountId(actor.getAccountId());
                // - thời điểm nhận là bây giờ,
                openTask.setAssignedAt(LocalDateTime.now(clock));
                // - mức ưu tiên theo kết quả classify.
                openTask.setPriority(dispatch.getPriority());
                // Ghi nhật ký (audit log): hành động UPDATE trên bảng cleaning_task, nội dung dạng JSON ghi lại sự kiện TASK_STARTED.
                audit(connection, actor.getAccountId(), "UPDATE", "cleaning_task",
                        "{\"event\":\"TASK_STARTED\",\"taskId\":" + taskId
                                + ",\"villaId\":" + villa.getVillaId() + "}");
                // Trả về thẻ việc để giao diện hiển thị.
                return taskCard(openTask, villa.getVillaNumber());
            }
            // Trường hợp 2: chưa có việc nào, tạo việc mới.
            CleaningTask task = new CleaningTask();
            // Gán mã villa cần dọn.
            task.setVillaId(villa.getVillaId());
            // Gán người nhận là nhân viên đang bấm.
            task.setAssignedAccountId(actor.getAccountId());
            // Loại việc suy ra từ trạng thái villa (dọn khi khách ở hoặc dọn sau trả phòng).
            task.setTaskType(CleaningPriorityCalculator.taskTypeFor(row));
            // Mức ưu tiên theo kết quả classify.
            task.setPriority(dispatch.getPriority());
            // Thời điểm nhận việc là bây giờ.
            task.setAssignedAt(LocalDateTime.now(clock));
            // insertInProgress: thêm việc mới vào database ở trạng thái đang dọn và lấy mã việc.
            taskId = taskDao.insertInProgress(connection, task);
            // Gán mã việc vừa tạo.
            task.setTaskId(taskId);
            // Đặt trạng thái đang dọn cho đối tượng trong bộ nhớ.
            task.setStatus(CleaningTaskStatus.IN_PROGRESS);
            // Ghi audit log: hành động CREATE bảng cleaning_task, sự kiện TASK_STARTED.
            audit(connection, actor.getAccountId(), "CREATE", "cleaning_task",
                    "{\"event\":\"TASK_STARTED\",\"taskId\":" + taskId
                            + ",\"villaId\":" + villa.getVillaId() + "}");
            // Trả về thẻ việc vừa tạo.
            return taskCard(task, villa.getVillaNumber());
        });
    }

    // Đánh dấu hàm ghi đè hàm trong interface.
    @Override
    // getTaskDetail: lấy chi tiết một việc dọn (thẻ việc, checklist, báo hỏng đang mở, ghi chú đã lưu).
    public TaskDetailResponse getTaskDetail(HousekeepingActor actor, int taskId) {
        // Kiểm tra quyền xem (khác quyền ghi).
        requireViewer(actor);
        // Mã việc không hợp lệ (nhỏ hơn hoặc bằng 0)...
        if (taskId <= 0) {
            // ...báo không tìm thấy việc.
            throw notFound("task");
        }
        // Bọc try vì có truy vấn database.
        try {
            // Đọc việc dọn theo mã.
            CleaningTask task = taskDao.findById(taskId);
            // Không có việc hoặc người dùng không được phép xem việc này...
            if (task == null || !canAccessTask(actor, task)) {
                // ...báo không tìm thấy (không tiết lộ việc có tồn tại hay không).
                throw notFound("task");
            }
            // Tên địa điểm (số villa hoặc tên phòng spa), ban đầu chưa biết.
            String locationName = null;
            // Nếu việc thuộc một villa (mã villa > 0)...
            if (task.getVillaId() > 0) {
                // ...thì lấy số hiệu villa.
                locationName = findVillaNumber(task.getVillaId());
            }
            // Nếu chưa có tên (việc không thuộc villa)...
            if (locationName == null) {
                // ...thử tìm tên phòng trị liệu spa theo mã việc.
                locationName = findTreatmentRoomName(taskId);
            }
            // Vẫn không có tên nào thì coi như việc không tồn tại...
            if (locationName == null) {
                // ...báo không tìm thấy.
                throw notFound("task");
            }
            // Dựng thẻ việc để hiển thị.
            TaskCardResponse card = taskCard(task, locationName);
            // Đọc từ ghi chú đã lưu: các mục checklist đã tick.
            Set<String> savedChecked = parseSavedChecklist(task.getNotes());
            // Đọc từ ghi chú đã lưu: ghi chú tự do của nhân viên.
            String savedNote = parseSavedNote(task.getNotes());
            // Danh sách mục checklist sẽ hiển thị.
            List<ChecklistItemView> checklist = new ArrayList<>();
            // Với mỗi mục checklist của loại việc dọn này...
            for (CleaningChecklist item : CleaningChecklist.itemsFor(task.getTaskType())) {
                // ...tạo một dòng hiển thị: mã, nhãn tiếng Việt, nhãn tiếng Anh, và đã được tick hay chưa.
                checklist.add(new ChecklistItemView(item.getCode(), item.getLabel(), item.getLabelEn(), savedChecked.contains(item.getCode())));
            }
            // Nếu việc thuộc villa thì tìm báo hỏng đang mở của villa đó...
            Integer openReportId = (task.getVillaId() > 0)
                    // ...ngược lại (phòng spa) thì không có (null).
                    ? findOpenReport(task.getVillaId()) : null;
            // Trả về chi tiết việc: thẻ, checklist (không sửa được), mã báo hỏng, ghi chú.
            return new TaskDetailResponse(card, Collections.unmodifiableList(checklist), openReportId, savedNote);
        // Lỗi SQL ở trên...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nội bộ.
            throw HousekeepingTx.internalError(exception);
        }
    }

    // Đánh dấu hàm ghi đè hàm trong interface.
    @Override
    // saveTaskProgress: lưu tạm tiến độ checklist và ghi chú mà chưa hoàn tất việc.
    public void saveTaskProgress(HousekeepingActor actor, CompleteTaskRequest request) {
        // Phải có quyền ghi (Housekeeper hoặc Admin/Manager).
        requireWriter(actor);
        // Không có yêu cầu...
        if (request == null) {
            // ...báo thiếu mã việc.
            throw invalid("taskId");
        }
        // Bọc try vì có truy vấn database.
        try {
            // Đọc việc dọn theo mã (chưa khóa) để kiểm tra nhanh.
            CleaningTask initial = taskDao.findById(request.getTaskId());
            // Không có việc...
            if (initial == null) {
                // ...báo không tìm thấy.
                throw notFound("task");
            }
            // Nếu việc đã giao cho một người...
            if (initial.getAssignedAccountId() != null
                    // ...không phải người đang bấm và người bấm không phải quản lý...
                    && initial.getAssignedAccountId() != actor.getAccountId() && !actor.isManager()) {
                // ...thì từ chối: M6-003, HTTP 403 (không có quyền).
                throw new BusinessException("M6-003", "Bạn không có quyền thực hiện thao tác này", 403);
            }
            // Chạy phần ghi trong một giao dịch.
            tx.inTransaction(connection -> {
                // Đọc lại việc kèm khóa dòng để không ai sửa cùng lúc.
                CleaningTask task = taskDao.findByIdForUpdate(connection, request.getTaskId());
                // Việc không còn tồn tại...
                if (task == null) {
                    // ...báo không tìm thấy.
                    throw notFound("task");
                }
                // Tập các mã mục checklist mà nhân viên đã tick.
                Set<String> checked = request.getCheckedItems();
                // Kiểm tra từng mã đã tick...
                for (String code : checked) {
                    // Mã không thuộc danh sách checklist nào...
                    if (!CleaningChecklist.containsCode(code)
                            // ...hoặc không thuộc checklist của loại việc này...
                            || !CleaningChecklist.itemsFor(task.getTaskType()).stream()
                                    .anyMatch(item -> item.name().equals(code))) {
                        // ...thì báo dữ liệu không hợp lệ (trường checkedItems).
                        throw invalid("checkedItems");
                    }
                }
                // Đóng gói các mục đã tick và ghi chú thành chuỗi JSON để lưu vào cột notes.
                String notes = checklistNotes(checked, request.getNote());
                // Lấy mã người thao tác.
                int accountId = actor.getAccountId();
                // Cập nhật tiến độ (cột notes) của việc.
                taskDao.updateProgress(connection, task.getTaskId(), accountId, notes);
                // Ghi audit log: sự kiện PROGRESS_SAVED kèm số mục đã tick.
                audit(connection, actor.getAccountId(), "UPDATE", "cleaning_task",
                        "{\"event\":\"PROGRESS_SAVED\",\"taskId\":" + task.getTaskId()
                                + ",\"itemsChecked\":" + checked.size() + "}");
                // Giao dịch trả về null (không cần kết quả).
                return null;
            });
        // Lỗi SQL ở trên...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nội bộ.
            throw HousekeepingTx.internalError(exception);
        }
    }

    // parseSavedChecklist: đọc lại các mục checklist đã tick từ chuỗi JSON lưu trong notes (tự cắt chuỗi, không dùng thư viện JSON).
    private Set<String> parseSavedChecklist(String notes) {
        // Tập kết quả (giữ thứ tự).
        Set<String> checked = new LinkedHashSet<>();
        // Nếu notes trống...
        if (notes == null || notes.isBlank()) {
            // ...trả về tập rỗng.
            return checked;
        }
        // Tìm vị trí bắt đầu của mảng checklist trong chuỗi ("checklist":[ ).
        int start = notes.indexOf("\"checklist\":[");
        // Có tìm thấy...
        if (start != -1) {
            // Tìm dấu ] kết thúc mảng.
            int end = notes.indexOf("]", start);
            // Có tìm thấy dấu kết thúc...
            if (end != -1) {
                // Cắt phần giữa hai dấu ngoặc (bỏ qua 13 ký tự của cụm "checklist":[ ).
                String sub = notes.substring(start + 13, end);
                // Tách theo dấu phẩy thành từng mã.
                String[] items = sub.split(",");
                // Xử lý từng mã:
                for (String item : items) {
                    // bỏ dấu nháy kép và khoảng trắng.
                    String clean = item.replace("\"", "").trim();
                    // Nếu mã không rỗng...
                    if (!clean.isEmpty()) {
                        // ...thêm vào tập kết quả.
                        checked.add(clean);
                    }
                }
            }
        }
        // Trả về tập các mã đã tick.
        return checked;
    }

    // parseSavedNote: đọc lại ghi chú tự do của nhân viên từ chuỗi notes.
    private String parseSavedNote(String notes) {
        // Notes trống...
        if (notes == null || notes.isBlank()) {
            // ...trả về chuỗi rỗng.
            return "";
        }
        // Bỏ khoảng trắng hai đầu.
        String trimmed = notes.trim();
        // Nếu notes không phải JSON (không bắt đầu bằng {)...
        if (!trimmed.startsWith("{")) {
            // ...thì đó là ghi chú dạng chữ thường (dữ liệu cũ), trả về nguyên văn.
            return trimmed;
        }
        // Tìm vị trí khóa "note": trong JSON.
        int noteKeyIndex = trimmed.indexOf("\"note\":");
        // Không có khóa note...
        if (noteKeyIndex == -1) {
            // ...trả về chuỗi rỗng.
            return "";
        }
        // Tìm dấu nháy kép mở đầu giá trị của note.
        int startVal = trimmed.indexOf('"', noteKeyIndex + 7);
        // Không tìm thấy...
        if (startVal == -1) {
            // ...trả về chuỗi rỗng.
            return "";
        }
        // Nhích qua dấu nháy kép để bắt đầu từ ký tự đầu tiên của nội dung.
        startVal++;
        // Bộ đệm chứa nội dung đọc được.
        StringBuilder extracted = new StringBuilder();
        // Cờ escape: true nghĩa là ký tự trước đó là dấu gạch chéo ngược (\), ký tự này cần giải mã.
        boolean escape = false;
        // Duyệt từng ký tự từ đầu nội dung.
        for (int i = startVal; i < trimmed.length(); i++) {
            // Lấy ký tự hiện tại.
            char c = trimmed.charAt(i);
            // Nếu ký tự trước là \ thì ký tự này là ký tự đặc biệt cần giải mã:
            if (escape) {
                // \" \\ \/ : giữ nguyên ký tự.
                if (c == '"' || c == '\\' || c == '/') {
                    extracted.append(c);
                // \b : lùi một ký tự (backspace).
                } else if (c == 'b') {
                    extracted.append('\b');
                // \f : sang trang.
                } else if (c == 'f') {
                    extracted.append('\f');
                // \n : xuống dòng.
                } else if (c == 'n') {
                    extracted.append('\n');
                // \r : về đầu dòng.
                } else if (c == 'r') {
                    extracted.append('\r');
                // \t : dấu tab.
                } else if (c == 't') {
                    extracted.append('\t');
                // XXXX : ký tự Unicode 4 chữ số hex (có đủ 4 ký tự phía sau).
                } else if (c == 'u' && i + 4 < trimmed.length()) {
                    // Thử đổi 4 ký tự hex sang số.
                    try {
                        // Đổi chuỗi hex thành mã ký tự.
                        int codePoint = Integer.parseInt(trimmed.substring(i + 1, i + 5), 16);
                        // Thêm ký tự Unicode vào kết quả.
                        extracted.append((char) codePoint);
                        // Nhảy qua 4 ký tự hex đã dùng.
                        i += 4;
                    // Nếu không phải số hex hợp lệ...
                    } catch (NumberFormatException e) {
                        // ...giữ nguyên ký tự u.
                        extracted.append(c);
                    }
                // Ký tự thoát lạ khác...
                } else {
                    // ...giữ nguyên.
                    extracted.append(c);
                }
                // Đã giải mã xong, tắt cờ escape.
                escape = false;
            // Gặp dấu \ thì bật cờ escape cho ký tự kế tiếp.
            } else if (c == '\\') {
                // Bật cờ escape.
                escape = true;
            // Gặp dấu nháy kép không đi sau \ nghĩa là hết nội dung ghi chú...
            } else if (c == '"') {
                // ...thoát vòng lặp.
                break;
            // Ký tự bình thường...
            } else {
                // ...thêm vào kết quả.
                extracted.append(c);
            }
        }
        // Trả về ghi chú, bỏ khoảng trắng hai đầu.
        return extracted.toString().trim();
    }

    // Đánh dấu hàm ghi đè hàm trong interface.
    @Override
    // BR-11: Nghiệm thu vệ sinh theo tiêu chuẩn AHLA, kiểm tra đầy đủ checklist và CAS chuyển Clean
    // completeTask: nhân viên bấm "Hoàn tất" việc dọn: kiểm tra checklist đủ, villa không bị khóa rồi chuyển villa sang sạch.
    public CompleteTaskResponse completeTask(HousekeepingActor actor, CompleteTaskRequest request) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Không có yêu cầu...
        if (request == null) {
            // ...báo thiếu mã việc.
            throw invalid("taskId");
        }
        // Bọc try vì có truy vấn database.
        try {
            // Đọc việc dọn theo mã (kiểm tra nhanh, chưa khóa).
            CleaningTask initial = taskDao.findById(request.getTaskId());
            // Không có việc...
            if (initial == null) {
                // ...báo không tìm thấy.
                throw notFound("task");
            }
            // Nếu việc đã giao cho người khác...
            if (initial.getAssignedAccountId() != null
                    // ...và người bấm không phải quản lý...
                    && initial.getAssignedAccountId() != actor.getAccountId() && !actor.isManager()) {
                // ...thì từ chối M6-003, HTTP 403.
                throw new BusinessException("M6-003", "Bạn không có quyền thực hiện thao tác này", 403);
            }
            // Việc không thuộc villa (là việc phòng spa)...
            if (initial.getVillaId() <= 0) {
                // ...thì Housekeeping không xử lý: M6-004, HTTP 400.
                throw new BusinessException("M6-004", "Housekeeping chỉ hỗ trợ dọn dẹp Villa, không dọn phòng Spa", 400);
            }
            // Chạy phần ghi trong một giao dịch (lỗi thì hủy hết).
            return tx.inTransaction(connection -> {
                // Bước 1: khóa dòng villa trong database để trạng thái dọn phòng không bị đổi giữa chừng.
                // Bước 1: Khóa bi quan bản ghi Villa để đảm bảo tính toàn vẹn trạng thái dọn phòng
                // Khóa và đọc trạng thái villa.
                VillaStateDao.LockedVilla villa = villaDao.lockVilla(connection, initial.getVillaId());
                // Không có villa...
                if (villa == null) {
                    // ...báo không tìm thấy.
                    throw notFound("villa");
                }

                // Đọc việc dọn kèm khóa dòng.
                CleaningTask task = taskDao.findByIdForUpdate(connection, request.getTaskId());
                // Không có việc...
                if (task == null) {
                    // ...báo không tìm thấy.
                    throw notFound("task");
                }
                // Việc phải đang ở trạng thái In Progress...
                if (task.getStatus() != CleaningTaskStatus.IN_PROGRESS
                        // ...phải có người nhận...
                        || task.getAssignedAccountId() == null
                        // ...và người nhận là người đang bấm (hoặc người bấm là quản lý).
                        || task.getAssignedAccountId() != actor.getAccountId() && !actor.isManager()) {
                    // Nếu không đúng: M6-008, HTTP 409.
                    throw new BusinessException("M6-008",
                            "Công việc không còn ở trạng thái đang dọn hoặc không phải của bạn", 409);
                }
                // Các mã checklist mà nhân viên đã tick.
                Set<String> checked = request.getCheckedItems();
                // Kiểm tra từng mã đã tick:
                for (String code : checked) {
                    // mã phải có thật trong danh sách checklist...
                    if (!CleaningChecklist.containsCode(code)
                            // ...và thuộc checklist của loại việc này.
                            || !CleaningChecklist.itemsFor(task.getTaskType()).stream()
                                    .anyMatch(item -> item.name().equals(code))) {
                        // Sai thì báo dữ liệu không hợp lệ (trường checkedItems).
                        throw invalid("checkedItems");
                    }
                }
                // Tính các mục checklist của loại việc này mà chưa được tick.
                Set<String> missing = CleaningChecklist.missing(task.getTaskType(), checked);
                // Còn mục chưa tick...
                if (!missing.isEmpty()) {
                    // ...thì không cho hoàn tất: M6-006, HTTP 422.
                    throw new BusinessException("M6-006",
                            // Thông báo nêu số mục còn thiếu...
                            "Còn " + missing.size() + " mục checklist chưa hoàn thành: "
                                    // ...và liệt kê tên các mục.
                                    + String.join(", ", missing), 422);
                }
                // Đếm lại số báo hỏng đang mở của villa (kiểm tra lần cuối trong giao dịch).
                int openReports = maintenanceDao.countOpenByVilla(connection, villa.getVillaId());
                // Còn báo hỏng mở...
                if (openReports > 0) {
                    // ...lấy mã báo hỏng đầu tiên để nêu trong thông báo...
                    Integer reportId = maintenanceDao.firstOpenReportId(connection, villa.getVillaId());
                    // ...và từ chối hoàn tất: M6-005, HTTP 409.
                    throw new BusinessException("M6-005",
                            "Villa " + villa.getVillaNumber() + " đang bị khoá bởi báo cáo bảo trì #"
                                    + (reportId == null ? "?" : reportId), 409);
                }
                // Nếu lễ tân đã khóa villa (OOO/OOS) thì cũng không cho hoàn tất...
                if (isMaintenanceLocked(villa.getFrontDeskStatus())) {
                    // ...M6-005, HTTP 409.
                    throw new BusinessException("M6-005",
                            "Villa " + villa.getVillaNumber() + " đang bị khoá bảo trì", 409);
                }
                // Đóng gói checklist và ghi chú thành chuỗi JSON để lưu.
                String notes = checklistNotes(checked, request.getNote());
                // Người đang giữ việc (người nhận), dùng khi ghi hoàn tất.
                int holderId = task.getAssignedAccountId();
                // complete: đánh dấu việc đã hoàn tất kiểu so sánh-và-đặt (chỉ thành công nếu việc vẫn đang In Progress của đúng người đó); trả về 1 nếu thành công.
                if (taskDao.complete(connection, task.getTaskId(), holderId, notes,
                        LocalDateTime.now(clock)) != 1) {
                    // Không thành công (trạng thái đã đổi)...
                    throw new BusinessException("M6-008",
                            // ...báo M6-008, HTTP 409.
                            "Công việc không còn ở trạng thái đang dọn hoặc không phải của bạn", 409);
                }
                // Bước 4: chuyển villa từ DIRTY sang CLEAN bằng so sánh-và-đặt (CAS)...
                // Bước 4: Thực hiện chuyển đổi trạng thái Villa từ DIRTY sang CLEAN bằng kỹ thuật CAS (Compare-And-Set)
                // Đảm bảo không ghi đè trạng thái nếu luồng khác đã thay đổi
                // alreadyClean = true nếu villa đã sạch từ trước (ví dụ có người khác đã cập nhật).
                boolean alreadyClean = villa.getHousekeepingStatus() == HousekeepingStatus.CLEAN;
                // Nếu villa chưa sạch và đang là DIRTY...
                if (!alreadyClean && villa.getHousekeepingStatus() == HousekeepingStatus.DIRTY
                        // ...đổi từ DIRTY sang CLEAN; chỉ thành công nếu trạng thái vẫn là DIRTY...
                        && villaDao.compareAndSetHousekeeping(connection, villa.getVillaId(),
                                HousekeepingStatus.DIRTY, HousekeepingStatus.CLEAN) != 1) {
                    // ...nếu không (trả về khác 1) thì coi là lỗi nội bộ và hủy toàn bộ giao dịch.
                    throw HousekeepingTx.internalError(
                            new IllegalStateException("Villa housekeeping status CAS failed"));
                }
                // Ghi audit log: sự kiện TASK_COMPLETED.
                audit(connection, actor.getAccountId(), "UPDATE", "cleaning_task",
                        "{\"event\":\"TASK_COMPLETED\",\"taskId\":" + task.getTaskId()
                                + ",\"villaId\":" + villa.getVillaId() + "}");
                // ready = true nếu villa đang trống (VACANT) hoặc sắp có khách đến (EXPECTED_ARRIVAL), tức có thể bàn giao cho lễ tân.
                boolean ready = villa.getFrontDeskStatus() == FrontDeskStatus.VACANT
                        || villa.getFrontDeskStatus() == FrontDeskStatus.EXPECTED_ARRIVAL;
                // Trả về kết quả cho giao diện: mã việc, số villa, cờ đã sẵn sàng bán, cờ villa đã sạch từ trước.
                return new CompleteTaskResponse(task.getTaskId(), villa.getVillaNumber(),
                        // Cờ sẵn sàng: villa trống/sắp đón khách và (đã sạch từ trước hoặc vừa được chuyển từ DIRTY).
                        ready && (alreadyClean || villa.getHousekeepingStatus() == HousekeepingStatus.DIRTY),
                        alreadyClean);
            });
        // Lỗi SQL ở trên...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nội bộ.
            throw HousekeepingTx.internalError(exception);
        }
    }

    // canAccessTask: việc này có được người dùng xem không (hiện: quản lý hoặc người có quyền xem).
    private boolean canAccessTask(HousekeepingActor actor, CleaningTask task) {
        // Trả về true nếu actor không null và là quản lý hoặc có quyền xem.
        return actor != null && (actor.isManager() || actor.canView());

    }

    // isMaintenanceLocked: trạng thái lễ tân có phải đang khóa bảo trì (Out of Order hoặc Out of Service) không.
    private boolean isMaintenanceLocked(FrontDeskStatus status) {
        // Trả về true nếu là OOO hoặc OOS.
        return status == FrontDeskStatus.OUT_OF_ORDER || status == FrontDeskStatus.OUT_OF_SERVICE;
    }

    // taskCard: đổi một việc dọn trong database thành thẻ hiển thị cho giao diện.
    private TaskCardResponse taskCard(CleaningTask task, String villaNumber) {
        // Tạo thẻ mới.
        TaskCardResponse response = new TaskCardResponse();
        // Mã việc.
        response.setTaskId(task.getTaskId());
        // Mã villa.
        response.setVillaId(task.getVillaId());
        // Số hiệu villa.
        response.setVillaNumber(villaNumber);
        // Loại việc dọn.
        response.setTaskType(task.getTaskType());
        // Mức ưu tiên.
        response.setPriority(task.getPriority());
        // Trạng thái việc.
        response.setStatus(task.getStatus());
        // Thời điểm nhận việc.
        response.setAssignedAt(task.getAssignedAt());
        // Tên người phụ trách.
        response.setAssigneeName(task.getAssigneeName());
        // Trả về thẻ.
        return response;
    }

    // findVillaNumber: tra số hiệu villa theo mã.
    private String findVillaNumber(int villaId) throws SQLException {
        // Đọc villa từ database.
        Villa villa = villaInfoDao.findById(villaId);
        // Không có...
        if (villa == null) {
            // ...báo không tìm thấy villa.
            throw notFound("villa");
        }
        // Trả về số hiệu villa (ví dụ V-101).
        return villa.getVillaNumber();
    }

    // findTreatmentRoomName: tra tên phòng trị liệu spa theo mã việc dọn.
    private String findTreatmentRoomName(int taskId) throws SQLException {
        // Mở kết nối database; try-with-resources tự đóng kết nối khi xong.
        try (Connection connection = com.grandhaven.util.DbContext.getConnection()) {
            // Truy vấn tên phòng trị liệu của việc.
            return taskDao.findTreatmentRoomNameForTask(connection, taskId);
        }
    }


    // findOpenReport: tìm mã báo hỏng đang mở đầu tiên của villa (null nếu không có).
    private Integer findOpenReport(int villaId) throws SQLException {
        // Mở kết nối database (tự đóng khi xong).
        try (java.sql.Connection connection = com.grandhaven.util.DbContext.getConnection()) {
            // Truy vấn mã báo hỏng đầu tiên còn mở.
            return maintenanceDao.firstOpenReportId(connection, villaId);
        }
    }

    // audit: ghi một dòng nhật ký (audit log) vào database cùng giao dịch hiện tại.
    private void audit(Connection connection, int accountId, String action,
            String entity, String details) throws SQLException {
        // Tạo bản ghi nhật ký.
        AuditLog log = new AuditLog();
        // Ai thực hiện.
        log.setAccountId(accountId);
        // Hành động (CREATE/UPDATE).
        log.setAction(action);
        // Đối tượng bị tác động (tên bảng).
        log.setEntityAffected(entity);
        // Thời điểm ghi.
        log.setTimestamp(LocalDateTime.now(clock));
        // Chi tiết dạng JSON.
        log.setDetails(details);
        // Chèn vào bảng nhật ký bằng đúng kết nối của giao dịch (cùng commit hoặc rollback).
        auditLogDao.insert(connection, log);
    }

    // checklistNotes: đóng gói các mục đã tick và ghi chú thành chuỗi JSON dạng {"v":1,"checklist":[...],"note":"..."}.
    private String checklistNotes(Set<String> checked, String note) {
        // Sao các mã đã tick vào danh sách.
        List<String> codes = new ArrayList<>(checked);
        // Sắp xếp theo thứ tự chữ cái để kết quả ổn định.
        codes.sort(Comparator.naturalOrder());
        // Bắt đầu chuỗi JSON: phiên bản 1 và mở mảng checklist.
        StringBuilder json = new StringBuilder("{\"v\":1,\"checklist\":[");
        // Duyệt từng mã.
        for (int index = 0; index < codes.size(); index++) {
            // Từ mã thứ hai trở đi...
            if (index > 0) {
                // ...thêm dấu phẩy ngăn cách.
                json.append(',');
            }
            // Thêm mã vào mảng, bọc trong dấu nháy kép và thoát ký tự đặc biệt.
            json.append('"').append(jsonEscape(codes.get(index))).append('"');
        }
        // Đóng mảng, thêm ghi chú (đã thoát ký tự đặc biệt), đóng JSON và trả về chuỗi.
        return json.append("],\"note\":\"").append(jsonEscape(note)).append("\"}").toString();
    }

    // jsonEscape: thoát các ký tự đặc biệt để chuỗi nằm an toàn trong JSON.
    private String jsonEscape(String value) {
        // Bộ đệm kết quả.
        StringBuilder escaped = new StringBuilder();
        // Duyệt từng ký tự.
        for (int index = 0; index < value.length(); index++) {
            // Lấy ký tự hiện tại.
            char character = value.charAt(index);
            // Dấu nháy kép hoặc dấu gạch chéo ngược...
            if (character == '"' || character == '\\') {
                // ...thêm dấu \ phía trước.
                escaped.append('\\').append(character);
            // Ký tự điều khiển (mã nhỏ hơn 0x20, như xuống dòng, tab)...
            } else if (character < 0x20) {
                // ...viết dạng XXXX (4 chữ số hex).
                escaped.append(String.format("\\u%04x", (int) character));
            // Ký tự thường...
            } else {
                // ...giữ nguyên.
                escaped.append(character);
            }
        }
        // Trả về chuỗi đã thoát.
        return escaped.toString();
    }

    // safeAssignee: tên người phụ trách để hiển thị; nếu rỗng thì dùng cụm "một nhân viên khác".
    private String safeAssignee(String assignee) {
        // Trả về cụm mặc định nếu tên null hoặc rỗng, ngược lại trả về tên.
        return assignee == null || assignee.trim().isEmpty() ? "một nhân viên khác" : assignee;
    }

    // requireViewer: bắt buộc người dùng có quyền xem.
    private void requireViewer(HousekeepingActor actor) {
        // Không có người dùng hoặc không có quyền xem...
        if (actor == null || !actor.canView()) {
            // ...ném lỗi M6-003, HTTP 403.
            throw new BusinessException("M6-003", "Bạn không có quyền thực hiện thao tác này", 403);
        }
    }

    // BR-03: Housekeeper, Admin and Manager share the operational workspace.
    // Mutations still pass the task, checklist, villa-lock and audit checks below.
    // requireHousekeepingOperationsAccess: bắt buộc người dùng là Housekeeper hoặc quản lý (Admin/Manager).
    private void requireHousekeepingOperationsAccess(HousekeepingActor actor) {
        // Không có người dùng, hoặc không phải Housekeeper và cũng không phải quản lý...
        if (actor == null || !(actor.isHousekeeper() || actor.isManager())) {
            // ...ném lỗi M6-003, HTTP 403.
            throw new BusinessException("M6-003",
                    "Chỉ Housekeeper, Admin hoặc Manager được truy cập hàng đợi vệ sinh", 403);
        }
    }

    // requireWriter: bắt buộc người dùng có quyền ghi (Housekeeper hoặc quản lý).
    private void requireWriter(HousekeepingActor actor) {
        // Không có quyền ghi...
        if (actor == null || !actor.canWrite()) {
            // ...ném lỗi M6-003, HTTP 403.
            throw new BusinessException("M6-003", "Bạn không có quyền thực hiện thao tác này", 403);
        }
    }

    // Đánh dấu hàm ghi đè hàm trong interface.
    @Override
    // skipCleaningToday: ghi nhận khách yêu cầu bỏ qua dọn phòng hôm nay (chỉ ghi nhật ký, không đổi trạng thái).
    public void skipCleaningToday(HousekeepingActor actor, int villaId, String reason) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Mã villa không hợp lệ...
        if (villaId <= 0) {
            // ...báo dữ liệu không hợp lệ.
            throw invalid("villaId");
        }
        // Chạy trong một giao dịch.
        tx.inTransaction(connection -> {
            // Ghi audit log: sự kiện SKIP_CLEANING_TODAY kèm mã villa, lý do và ngày.
            audit(connection, actor.getAccountId(), "UPDATE", "villa",
                    "{\"event\":\"SKIP_CLEANING_TODAY\",\"villaId\":" + villaId
                            // Lý do: nếu không nhập thì dùng câu mặc định "khách yêu cầu bỏ qua dọn hôm nay".
                            + ",\"reason\":\"" + jsonEscape(reason == null ? "Guest requested to skip cleaning today" : reason)
                            + "\",\"date\":\"" + LocalDate.now(clock) + "\"}");
            // Không cần kết quả.
            return null;
        });
    }

    // Đánh dấu hàm ghi đè hàm trong interface.
    @Override
    // unskipCleaningToday: hủy việc bỏ qua dọn phòng hôm nay.
    public void unskipCleaningToday(HousekeepingActor actor, int villaId) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Mã villa không hợp lệ...
        if (villaId <= 0) {
            // ...báo dữ liệu không hợp lệ.
            throw invalid("villaId");
        }
        // Chạy trong một giao dịch.
        tx.inTransaction(connection -> {
            // Ghi audit log: sự kiện UNSKIP_CLEANING_TODAY kèm mã villa và ngày.
            audit(connection, actor.getAccountId(), "UPDATE", "villa",
                    "{\"event\":\"UNSKIP_CLEANING_TODAY\",\"villaId\":" + villaId
                            + ",\"date\":\"" + LocalDate.now(clock) + "\"}");
            // Không cần kết quả.
            return null;
        });
    }

    // Đánh dấu hàm ghi đè hàm trong interface.
    @Override
    // BR-08, BR-11: Lấy lịch sử dọn phòng hoàn tất trong N ngày qua
    // getCleanedVillasHistory: lấy lịch sử villa đã dọn xong trong N ngày gần nhất.
    public List<CompletedCleaningTaskView> getCleanedVillasHistory(HousekeepingActor actor, int days) {
        // Kiểm tra quyền truy cập.
        requireHousekeepingOperationsAccess(actor);
        // Bọc try vì có truy vấn database.
        try {
            // Ngày hôm nay theo múi giờ resort.
            LocalDate today = LocalDate.now(clock.withZone(policy.zone()));
            // Số ngày muốn xem lại: nếu không hợp lệ (≤ 0) thì mặc định 7 ngày.
            int pastDays = days > 0 ? days : 7;
            // Mốc bắt đầu: đầu ngày của N ngày trước.
            LocalDateTime start = today.minusDays(pastDays).atStartOfDay();
            // Mốc kết thúc: đầu ngày mai (bao gồm cả hôm nay).
            LocalDateTime end = today.plusDays(1).atStartOfDay();
            // Truy vấn và trả về các việc dọn đã hoàn tất trong khoảng thời gian đó.
            return taskDao.findCompletedVillaTasks(start, end);
        // Lỗi SQL: ...
        } catch (SQLException exception) {
            // ...ghi log mức nghiêm trọng (SEVERE) để tra cứu...
            LOGGER.log(Level.SEVERE, "Failed to load cleaned villas history", exception);
            // ...rồi báo lỗi M6-002 kèm nội dung lỗi, HTTP 500.
            throw new BusinessException("M6-002",
                    "Không thể tải lịch sử dọn phòng: " + exception.getMessage(), 500);
        }
    }

    // invalid: tạo lỗi dữ liệu không hợp lệ (M6-001, HTTP 400) cho một trường.
    private BusinessException invalid(String field) {
        // Thông báo kèm tên trường sai.
        return new BusinessException("M6-001", "Dữ liệu không hợp lệ: " + field, 400);
    }

    // notFound: tạo lỗi không tìm thấy (M6-002, HTTP 404) cho một đối tượng.
    private BusinessException notFound(String item) {
        // Thông báo kèm tên đối tượng.
        return new BusinessException("M6-002", "Không tìm thấy " + item, 404);
    }

    // concurrentUpdate: tạo lỗi xung đột khi có người khác vừa thao tác cùng villa (M6-016, HTTP 409).
    private BusinessException concurrentUpdate() {
        // Thông báo: có người đang thao tác trên villa này, vui lòng thử lại.
        return new BusinessException("M6-016",
                "Có người đang thao tác trên villa này — vui lòng thử lại", 409);
    }
}
