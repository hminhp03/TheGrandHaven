// Khai báo package: lớp nằm ở tầng service/impl của Module 6.
package com.grandhaven.service.impl;

// Các import từ constant: mức ưu tiên, loại việc dọn, trạng thái lễ tân, trạng thái vệ sinh, mức tác động khóa phòng, hành động khóa, mức nghiêm trọng, trạng thái báo hỏng.
import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.LockAction;
import com.grandhaven.constant.MaintenanceSeverity;
import com.grandhaven.constant.MaintenanceStatus;
// Các import dao (interface): nhật ký, việc dọn, báo hỏng, trạng thái villa.
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.CleaningTaskDao;
import com.grandhaven.dao.MaintenanceReportDao;
import com.grandhaven.dao.VillaStateDao;
// Các import dao/impl: lớp hiện thực cụ thể, dùng ở constructor mặc định.
import com.grandhaven.dao.impl.CleaningTaskDaoImpl;
import com.grandhaven.dao.impl.HousekeepingSchemaDaoImpl;
import com.grandhaven.dao.impl.MaintenanceReportDaoImpl;
import com.grandhaven.dao.impl.VillaStateDaoImpl;
// HousekeepingActor: người đang thao tác (mã tài khoản + vai trò).
import com.grandhaven.dto.HousekeepingActor;
// Các import dto/request: form báo hỏng và form giải quyết báo hỏng.
import com.grandhaven.dto.request.MaintenanceReportRequest;
import com.grandhaven.dto.request.ResolveMaintenanceRequest;
// Các import dto/response: dữ liệu trả về cho giao diện (form báo hỏng, phiếu báo hỏng, tùy chọn villa).
import com.grandhaven.dto.response.MaintenanceFormResponse;
import com.grandhaven.dto.response.MaintenanceTicketResponse;
import com.grandhaven.dto.response.MaintenanceVillaOption;
// BusinessException: lỗi nghiệp vụ có mã M6-xxx, thông báo và mã HTTP.
import com.grandhaven.exception.BusinessException;
// Các import model: AuditLog (nhật ký), MaintenanceReport (báo hỏng).
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.MaintenanceReport;
// MaintenanceService: interface mà lớp này hiện thực. HousekeepingCapabilities/Policy: khả năng database và tham số vận hành.
import com.grandhaven.service.MaintenanceService;
import com.grandhaven.util.HousekeepingCapabilities;
import com.grandhaven.util.HousekeepingPolicy;
// Các import JDBC, java.time, java.util: kết nối, lỗi SQL, đồng hồ, ngày giờ, danh sách.
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ============================================================================
 * DỊCH VỤ THỰC THI NGHIỆP VỤ BẢO TRÌ VÀ QUẢN LÝ KHÓA PHÒNG (SERVICE LAYER)
 * ============================================================================
 * Layer   : Service Implementation
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Báo cáo và xử lý sự cố bảo trì phòng)
 * BR      : BR-09 (Tự động khóa phòng OOO/OOS và tạo tác vụ dọn hậu bảo trì), Data BR #14
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Điều phối chu trình khép kín của một sự cố kỹ thuật trong resort:
 *   1. Nhận báo cáo -> Đánh giá mức độ hư hại -> Khóa phòng tức thời tại Lễ tân (OOO/OOS).
 *   2. Kỹ thuật viên tiếp nhận xử lý -> Chuyển trạng thái sang IN_PROGRESS.
 *   3. Sửa xong nghiệm thu -> Mở khóa phòng Lễ tân -> TỰ ĐỘNG SINH TÁC VỤ DỌN PHÒNG HẬU BẢO TRÌ.
 * - Quản lý giao dịch cơ sở dữ liệu (Transaction Management) đảm bảo tính toàn vẹn ACID.
 * - Áp dụng kỹ thuật Bi quan khóa (Pessimistic Locking `SELECT ... FOR UPDATE`)
 *   và So sánh & Gán (Compare-And-Set - CAS) để chống xung đột tranh chấp tài nguyên (Concurrency Conflict).
 * ============================================================================
 */
// Lớp hiện thực MaintenanceService: báo hỏng, tiếp nhận sửa, giải quyết, và khóa/mở khóa villa theo mức hỏng.
public class MaintenanceServiceImpl implements MaintenanceService {
    // DAO thao tác bảng maintenance_report (phiếu sự cố)
    // reportDao: bảng báo hỏng (maintenance_report).
    private final MaintenanceReportDao reportDao;
    // DAO thao tác trạng thái khóa và buồng phòng của căn villa
    // villaDao: trạng thái villa (lễ tân và vệ sinh).
    private final VillaStateDao villaDao;
    // DAO thao tác bảng cleaning_task (sinh tác vụ dọn dẹp hậu bảo trì)
    // taskDao: bảng việc dọn (dùng để tạo việc dọn sau bảo trì).
    private final CleaningTaskDao taskDao;
    // DAO ghi nhật ký kiểm toán hệ thống (Audit Trail)
    // auditDao: ghi nhật ký thao tác.
    private final AuditLogDao auditDao;
    // Quản lý Transaction và phân định Connection
    // tx: bộ chạy giao dịch.
    private final HousekeepingTx tx;
    // Các chính sách vận hành chung
    // policy: tham số vận hành.
    private final HousekeepingPolicy policy;
    // Khả năng tương thích schema cơ sở dữ liệu
    // capabilities: database đã có các cột tùy chọn của bảng báo hỏng hay chưa.
    private final HousekeepingCapabilities capabilities;
    // Đồng hồ hệ thống để kiểm soát thời gian chính xác
    // clock: đồng hồ, tiêm từ ngoài để dễ kiểm thử.
    private final Clock clock;

    // Constructor mặc định: tự tạo các thành phần thật (dùng khi chạy ứng dụng)...
    public MaintenanceServiceImpl() {
        // ...rồi gọi constructor đầy đủ bên dưới.
        this(new MaintenanceReportDaoImpl(), new VillaStateDaoImpl(), new CleaningTaskDaoImpl(),
                new com.grandhaven.dao.impl.AuditLogDaoImpl(),
                new HousekeepingTx(HousekeepingPolicy.defaults().lockTimeoutMs()),
                HousekeepingPolicy.defaults(),
                detectCapabilities(), Clock.systemDefaultZone());
    }

    // detectCapabilities: dò database xem có những cột tùy chọn nào.
    private static HousekeepingCapabilities detectCapabilities() {
        // Bọc try vì có truy vấn database.
        try {
            // Dò và trả về khả năng của database.
            return new HousekeepingSchemaDaoImpl().probe();
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // Constructor đầy đủ: nhận mọi thành phần từ ngoài vào (tiêm phụ thuộc), giúp kiểm thử dễ vì có thể truyền đối tượng giả.
    public MaintenanceServiceImpl(
            MaintenanceReportDao reportDao,
            VillaStateDao villaDao,
            CleaningTaskDao taskDao,
            AuditLogDao auditDao,
            HousekeepingTx tx,
            HousekeepingPolicy policy,
            HousekeepingCapabilities capabilities,
            Clock clock) {
        // Gán từng tham số vào trường tương ứng.
        this.reportDao = reportDao;
        this.villaDao = villaDao;
        this.taskDao = taskDao;
        this.auditDao = auditDao;
        this.tx = tx;
        this.policy = policy;
        this.capabilities = capabilities;
        this.clock = clock;
    }

    // Hàm ghi đè interface.
    @Override
    // getVillasForReporting: lấy danh sách villa để chọn khi báo hỏng.
    public List<MaintenanceVillaOption> getVillasForReporting(HousekeepingActor actor) {
        // Phải có quyền ghi (hoặc là nhân viên bảo trì).
        requireWriter(actor);
        // Bọc try vì có truy vấn database.
        try {
            // Danh sách kết quả.
            List<MaintenanceVillaOption> options = new ArrayList<>();
            // Duyệt từng villa lấy từ database...
            for (VillaStateDao.LockedVilla villa : villaDao.findAllForMaintenance()) {
                // ...tạo một tùy chọn hiển thị: mã villa, số hiệu, hạng villa, trạng thái lễ tân, trạng thái vệ sinh.
                options.add(new MaintenanceVillaOption(villa.getVillaId(),
                        villa.getVillaNumber(), villa.getCategoryName(),
                        villa.getFrontDeskStatus().toDbValue(),
                        villa.getHousekeepingStatus().toDbValue()));
            }
            // Trả về danh sách không cho sửa đổi.
            return Collections.unmodifiableList(options);
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi hệ thống.
            throw HousekeepingTx.internalError(exception);
        }
    }

    // Hàm ghi đè interface.
    @Override
    // getReportForm: dữ liệu cho form báo hỏng của một villa.
    public MaintenanceFormResponse getReportForm(HousekeepingActor actor, int villaId) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Mã villa không hợp lệ...
        if (villaId <= 0) {
            // ...báo không tìm thấy.
            throw notFound();
        }
        // Chạy trong một giao dịch.
        return tx.inTransaction(connection -> {
            // Khóa và đọc villa.
            VillaStateDao.LockedVilla villa = villaDao.lockVilla(connection, villaId);
            // Không có villa...
            if (villa == null) {
                // ...báo không tìm thấy.
                throw notFound();
            }
            // Đếm số báo hỏng đang mở của villa.
            int openCount = reportDao.countOpenByVilla(connection, villaId);
            // Trả về form: mã villa, số hiệu, hạng villa, trạng thái lễ tân, số báo hỏng đang mở.
            return new MaintenanceFormResponse(villaId, villa.getVillaNumber(),
                    villa.getCategoryName(), villa.getFrontDeskStatus().toDbValue(), openCount);
        });
    }

    // Hàm ghi đè interface.
    @Override
    // BR-09: Khóa phòng bảo trì tự động (OOO cho Major/Critical, OOS cho Minor)
    // reportIssue: nhân viên báo hỏng: lưu báo cáo và khóa villa tại lễ tân tùy mức hỏng, tất cả trong một giao dịch.
    public MaintenanceTicketResponse reportIssue(
            HousekeepingActor actor, MaintenanceReportRequest request) {
        // Kiểm tra quyền ghi của người dùng (chỉ nhân viên/quản lý có thẩm quyền mới được báo)
        // Phải có quyền ghi.
        requireWriter(actor);
        // Xác thực dữ liệu đầu vào (tên thiết bị không để trống, độ dài mô tả hợp lệ)
        // Kiểm tra form: thiết bị, mô tả, mức nghiêm trọng hợp lệ.
        validate(request);

        // Mở một Database Transaction để đảm bảo tính nguyên tử (Atomicity): Khóa phòng và Lưu báo cáo phải cùng thành công
        // Chạy trong một giao dịch: lưu báo cáo và khóa phòng cùng thành công hoặc cùng hủy.
        return tx.inTransaction(connection -> {
            // Bước 1: Khóa dòng dữ liệu căn villa trong DB bằng câu lệnh SELECT ... FOR UPDATE (Tránh 2 nhân viên báo cùng lúc)
            // Khóa dòng villa trong database để hai người báo cùng lúc không làm lệch trạng thái.
            VillaStateDao.LockedVilla villa = villaDao.lockVilla(connection, request.getVillaId());
            // Không có villa...
            if (villa == null) {
                // ...báo không tìm thấy.
                throw notFound();
            }
            // Thời điểm hiện tại.
            LocalDateTime now = LocalDateTime.now(clock);

            // Bước 2: Xác định mức độ tác động khóa phòng (OOO / OOS / NONE) theo chính sách MaintenanceImpactPolicy
            // Mức tác động: dùng mức người báo đã chọn nếu có...
            ImpactLevel impact = request.getImpact() != null
                    ? request.getImpact()
                    // ...ngược lại suy ra từ mức nghiêm trọng (Minor -> OOS, còn lại -> OOO).
                    : MaintenanceImpactPolicy.impactOf(request.getSeverity());

            // Bước 3: Thêm mới bản ghi sự cố vào bảng maintenance_report
            // Thêm báo cáo vào database và lấy mã báo cáo: villa, người báo, tên thiết bị, mô tả (bỏ khoảng trắng hai đầu),
            int reportId = reportDao.insert(connection, villa.getVillaId(), actor.getAccountId(),
                    request.getEquipmentName().trim(), request.getDescription().trim(),
                    // mức nghiêm trọng, mức tác động, thời điểm, và cờ cho biết database có các cột tùy chọn không.
                    request.getSeverity(), impact, now, capabilities.isMaintenanceColumnsEnabled());

            // Bước 4: Tìm mức độ tác động cao nhất trong tất cả các sự cố đang mở của căn phòng này
            // Tìm mức tác động cao nhất trong các báo hỏng đang mở của villa (kể cả báo cáo vừa thêm).
            ImpactLevel maxImpact = reportDao.maxOpenImpact(connection, villa.getVillaId());
            // Kiểm tra xem hiện tại phòng có khách đang ở thực tế hay không (Checked-in Stay)
            // Villa này có khách đã check-in đang ở không.
            boolean guestInVilla = reportDao.hasCheckedInStay(connection, villa.getVillaId());

            // Bước 5: Quyết định hành động khóa phòng tại Lễ tân (Khóa OOO, Khóa OOS, hoặc hoãn khóa nếu khách đang ở)
            // Quyết định hành động khóa: nhìn trạng thái lễ tân hiện tại, mức hỏng cao nhất, có khách không...
            LockAction action = MaintenanceLockPolicy.decide(
                    villa.getFrontDeskStatus(), maxImpact, guestInVilla,
                    // ...chế độ REPORT_OR_SWEEP (báo hỏng mới hoặc quét định kỳ).
                    MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
            
            // Cập nhật trạng thái phòng tại Lễ tân (FrontDeskStatus) bằng kỹ thuật Compare-And-Set (CAS)
            // Thực hiện hành động: cập nhật trạng thái lễ tân kiểu so sánh-và-đặt.
            applyFrontDeskAction(connection, villa, action, false);

            // Kiểm tra xem việc khóa phòng này có làm ảnh hưởng đến khách dự kiến Check-in hôm nay không
            // Việc khóa có ảnh hưởng khách sắp đến không: chỉ tính khi không có khách đang ở...
            boolean arrivalAffected = !guestInVilla
                    // ...và còn khách chờ nhận phòng hôm nay trong cùng hạng villa.
                    && villaDao.hasWaitingArrivalInCategory(connection, villa.getVillaId(),
                            // Ngày hôm nay theo múi giờ resort.
                            LocalDate.now(clock.withZone(policy.zone())));

            // Bước 6: Ghi nhật ký kiểm toán hệ thống (Audit Log) lưu vết lịch sử phục vụ thanh tra và giải trình
            // Ghi nhật ký: sự kiện MAINTENANCE_REPORTED kèm mã báo cáo, villa, mức nghiêm trọng, mức tác động, hành động khóa.
            audit(connection, actor.getAccountId(), "CREATE", "maintenance_report",
                    "{\"event\":\"MAINTENANCE_REPORTED\",\"reportId\":" + reportId
                            + ",\"villaId\":" + villa.getVillaId()
                            + ",\"severity\":\"" + request.getSeverity().toDbValue()
                            + "\",\"impact\":\"" + impact.toDbValue()
                            + "\",\"lock\":\"" + action.name() + "\"}");

            // Bước 7: Đóng gói kết quả trả về cho Controller để hiển thị thông báo chi tiết cho người dùng
            // Đóng gói kết quả trả về cho giao diện:
            MaintenanceTicketResponse response = new MaintenanceTicketResponse();
            // mã báo cáo,
            response.setReportId(reportId);
            // mã villa,
            response.setVillaId(villa.getVillaId());
            // số hiệu villa,
            response.setVillaNumber(villa.getVillaNumber());
            // tên thiết bị,
            response.setEquipmentName(request.getEquipmentName().trim());
            // mô tả,
            response.setDescription(request.getDescription().trim());
            // mức nghiêm trọng,
            response.setSeverity(request.getSeverity());
            // mức tác động,
            response.setImpact(impact);
            // trạng thái ban đầu: REPORTED (vừa báo),
            response.setStatus(MaintenanceStatus.REPORTED);
            // thời điểm báo,
            response.setReportedAt(now);
            // kết quả khóa (chuỗi như LOCKED_OOO, DEFERRED...),
            response.setLockOutcome(lockOutcome(action));
            // cờ khách sắp đến bị ảnh hưởng (chỉ khi thật sự có thay đổi khóa),
            response.setArrivalAffected(arrivalAffected && action != LockAction.NO_CHANGE);
            // cờ có khách đang ở trong villa.
            response.setGuestInVilla(guestInVilla);
            // Trả về kết quả.
            return response;
        });
    }

    // Hàm ghi đè interface.
    @Override
    // getQueue: danh sách báo hỏng cần xử lý (có thể kèm các báo đã giải quyết gần đây).
    public List<MaintenanceTicketResponse> getQueue(
            HousekeepingActor actor, boolean includeRecentResolved) {
        // Phải có quyền xem.
        requireViewer(actor);
        // Bọc try vì có truy vấn database.
        try {
            // Mốc thời gian: 7 ngày trước (giới hạn các báo đã giải quyết gần đây).
            LocalDateTime since = LocalDateTime.now(clock)
                    .minusDays(7);
            // Truy vấn hàng đợi báo hỏng.
            List<MaintenanceReport> reports = reportDao.findQueue(
                    includeRecentResolved, since, capabilities.isMaintenanceColumnsEnabled());
            // Danh sách kết quả hiển thị.
            List<MaintenanceTicketResponse> response = new ArrayList<>();
            // Duyệt từng báo cáo...
            for (MaintenanceReport report : reports) {
                // ...đổi sang dạng hiển thị.
                response.add(toResponse(report));
            }
            // Trả về danh sách không cho sửa đổi.
            return Collections.unmodifiableList(response);
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi hệ thống.
            throw HousekeepingTx.internalError(exception);
        }
    }

    // Hàm ghi đè interface.
    @Override
    // startWork: kỹ thuật viên bắt đầu xử lý báo hỏng (REPORTED -> IN_PROGRESS).
    public MaintenanceTicketResponse startWork(HousekeepingActor actor, int reportId) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Mã báo cáo không hợp lệ...
        if (reportId <= 0) {
            // ...báo không tìm thấy.
            throw notFound();
        }
        // Bọc try vì có truy vấn database.
        try {
            // Tìm villa của báo cáo.
            int villaId = reportDao.findVillaId(reportId);
            // Không tìm thấy villa...
            if (villaId <= 0) {
                // ...báo không tìm thấy.
                throw notFound();
            }
            // Chạy trong một giao dịch.
            return tx.inTransaction(connection -> {
                // Khóa dòng villa trước (đúng thứ tự khóa để tránh bế tắc).
                VillaStateDao.LockedVilla villa = villaDao.lockVilla(connection, villaId);
                // Không có villa...
                if (villa == null) {
                    // ...báo không tìm thấy.
                    throw notFound();
                }
                // Đọc báo cáo kèm khóa dòng.
                MaintenanceReport report = reportDao.findByIdForUpdate(
                        connection, reportId, capabilities.isMaintenanceColumnsEnabled());
                // Không có báo cáo...
                if (report == null) {
                    // ...báo không tìm thấy.
                    throw notFound();
                }
                // Báo cáo phải đang ở trạng thái REPORTED...
                if (report.getStatus() != MaintenanceStatus.REPORTED
                        // ...và cập nhật sang IN_PROGRESS thành công (kiểu so sánh-và-đặt, trả về 1);
                        || reportDao.markInProgress(connection, reportId) != 1) {
                    // không đúng thì báo lỗi M6-011: báo cáo đã ở trạng thái khác (HTTP 409).
                    throw transitionError(reportId);
                }
                // Ghi nhật ký: sự kiện MAINTENANCE_STARTED.
                audit(connection, actor.getAccountId(), "UPDATE", "maintenance_report",
                        "{\"event\":\"MAINTENANCE_STARTED\",\"reportId\":" + reportId
                                + ",\"villaId\":" + villaId + "}");
                // Cập nhật trạng thái trong bộ nhớ cho khớp database.
                report.setStatus(MaintenanceStatus.IN_PROGRESS);
                // Trả về báo cáo dạng hiển thị.
                return toResponse(report);
            });
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi hệ thống.
            throw HousekeepingTx.internalError(exception);
        }
    }

    // Hàm ghi đè interface.
    @Override
    // BR-09: Giải tỏa khóa bảo trì, chuyển phòng sang Needs Cleaning để buồng phòng nghiệm thu (AF29-1)
    // resolve: giải quyết báo hỏng: đóng báo cáo, mở khóa villa nếu hết báo hỏng và tạo việc dọn sau bảo trì.
    public MaintenanceTicketResponse resolve(
            HousekeepingActor actor, ResolveMaintenanceRequest request) {
        // Kiểm tra quyền ghi dữ liệu của người dùng
        // Phải có quyền ghi.
        requireWriter(actor);
        // Kiểm tra tính hợp lệ của ghi chú nghiệm thu
        // Form không hợp lệ nếu: thiếu form, hoặc mã báo cáo không dương,
        if (request == null || request.getReportId() <= 0
                // hoặc ghi chú giải quyết có mà dài hơn 1000 ký tự...
                || request.getResolutionNote() != null
                && request.getResolutionNote().length() > 1000) {
            // ...báo dữ liệu không hợp lệ (resolutionNote).
            throw invalid("resolutionNote");
        }
        // Bọc try vì có truy vấn database.
        try {
            // Tìm mã căn villa tương ứng với phiếu bảo trì
            // Tìm villa của báo cáo.
            int villaId = reportDao.findVillaId(request.getReportId());
            // Không tìm thấy...
            if (villaId <= 0) {
                // ...báo không tìm thấy.
                throw notFound();
            }

            // Quản lý Transaction: Nghiệm thu phiếu, Mở khóa phòng Lễ tân và Tạo tác vụ dọn dẹp phải trong cùng một Transaction
            // Chạy trong một giao dịch: đóng báo cáo, mở khóa, tạo việc dọn phải cùng thành công.
            return tx.inTransaction(connection -> {
                // Khóa dòng dữ liệu căn villa trong DB bằng SELECT ... FOR UPDATE để bảo đảm an toàn đồng thời
                // Khóa dòng villa.
                VillaStateDao.LockedVilla villa = villaDao.lockVilla(connection, villaId);
                // Không có villa...
                if (villa == null) {
                    // ...báo không tìm thấy.
                    throw notFound();
                }

                // Lấy thông tin phiếu sự cố và kiểm tra trạng thái
                // Đọc báo cáo kèm khóa dòng.
                MaintenanceReport report = reportDao.findByIdForUpdate(
                        connection, request.getReportId(),
                        capabilities.isMaintenanceColumnsEnabled());
                // Không có báo cáo...
                if (report == null) {
                    // ...báo không tìm thấy.
                    throw notFound();
                }
                // Thời điểm hiện tại.
                LocalDateTime now = LocalDateTime.now(clock);
                // Ghi chú giải quyết: rỗng nếu không nhập, ngược lại bỏ khoảng trắng hai đầu.
                String resolutionNote = request.getResolutionNote() == null
                        ? "" : request.getResolutionNote().trim();

                // Cập nhật trạng thái phiếu bảo trì sang RESOLVED và lưu ghi chú hoàn thành của thợ
                // Báo cáo phải còn mở (chưa giải quyết)...
                if (!report.getStatus().isOpen()
                        // ...và cập nhật sang RESOLVED thành công (ghi người giải quyết, ghi chú, thời điểm; trả về 1);
                        || reportDao.resolve(connection, request.getReportId(), actor.getAccountId(),
                                resolutionNote, now, capabilities.isMaintenanceColumnsEnabled()) != 1) {
                    // không được thì báo lỗi M6-011 (HTTP 409).
                    throw transitionError(request.getReportId());
                }

                // Đếm số lượng sự cố còn đang mở khác của căn phòng này (nếu phòng có nhiều sự cố cùng lúc)
                // Đếm số báo hỏng còn mở sau khi đóng báo cáo này.
                int openReports = reportDao.countOpenByVilla(connection, villaId);
                // Mức tác động cao nhất trong các báo còn mở.
                ImpactLevel maxImpact = reportDao.maxOpenImpact(connection, villaId);
                // Villa có khách đã check-in đang ở không.
                boolean guestInVilla = reportDao.hasCheckedInStay(connection, villaId);

                // Quyết định hành động giải phóng khóa phòng:
                // Nếu đây là sự cố cuối cùng (openReports == 0) -> Hành động là UNLOCK (mở khóa)
                // Nếu vẫn còn sự cố khác chưa sửa -> Vẫn giữ khóa phòng
                // Quyết định hành động khóa theo chế độ RESOLVE (giải quyết xong): hết báo hỏng thì mở khóa, còn thì giữ hoặc hạ mức.
                LockAction action = MaintenanceLockPolicy.decide(villa.getFrontDeskStatus(),
                        maxImpact, guestInVilla, MaintenanceLockPolicy.Mode.RESOLVE);
                // Hôm nay có khách sắp nhận phòng trong cùng hạng villa không (để mở khóa về EXPECTED_ARRIVAL hay VACANT).
                boolean hasArrival = villaDao.hasWaitingArrivalInCategory(connection, villaId,
                        LocalDate.now(clock.withZone(policy.zone())));
                // Thực hiện hành động trên trạng thái lễ tân (so sánh-và-đặt).
                applyFrontDeskAction(connection, villa, action, hasArrival);

                // ====================================================================
                // QUY TẮC LIÊN MODULE CỐT LÕI (INTER-MODULE WORKFLOW BR-09):
                // Sau khi kỹ thuật viên sửa xong mọi hỏng hóc trong phòng:
                // 1. Nếu phòng đang là CLEAN -> Bắt buộc hạ xuống DIRTY (Cần dọn dẹp)
                //    vì quá trình sửa chữa sinh ra bụi bẩn, dấu chân, mùi sơn/dầu mỡ.
                // 2. Tự động thêm một tác vụ dọn phòng vào bảng cleaning_task
                //    với loại tác vụ là POST_MAINTENANCE_CLEAN (Vệ sinh hậu bảo trì).
                // 3. Nhân viên buồng phòng sẽ thấy phòng này xuất hiện trên Dashboard
                //    để vào kiểm tra, lau dọn và xác nhận Clean trước khi bàn giao cho Lễ tân đón khách.
                // ====================================================================
                // Nếu đây là báo hỏng cuối cùng của villa (không còn báo nào mở)...
                if (openReports == 0) {
                    // ...mà villa đang SẠCH (CLEAN)...
                    if (villa.getHousekeepingStatus() == HousekeepingStatus.CLEAN
                            // ...thì hạ xuống BẨN (DIRTY) vì sửa chữa làm bẩn phòng; dùng so sánh-và-đặt...
                            && villaDao.compareAndSetHousekeeping(connection, villaId,
                                    HousekeepingStatus.CLEAN, HousekeepingStatus.DIRTY) != 1) {
                        // ...không đổi được thì báo lỗi hệ thống và hủy giao dịch.
                        throw HousekeepingTx.internalError(
                                new IllegalStateException("Villa housekeeping status CAS failed"));
                    }
                    // Tạo việc dọn loại POST_MAINTENANCE_CLEAN, ưu tiên MEDIUM, ở trạng thái chờ (Pending); chỉ tạo nếu villa chưa có việc mở (insertPendingIfAbsent).
                    taskDao.insertPendingIfAbsent(connection, villaId,
                            CleaningTaskType.POST_MAINTENANCE_CLEAN.toDbValue(),
                            CleaningPriority.MEDIUM.toDbValue());
                }

                // Ghi nhật ký kiểm toán (Audit Trail)
                // Ghi nhật ký: sự kiện MAINTENANCE_RESOLVED kèm mã báo cáo, villa, số báo còn mở.
                audit(connection, actor.getAccountId(), "UPDATE", "maintenance_report",
                        "{\"event\":\"MAINTENANCE_RESOLVED\",\"reportId\":"
                                + request.getReportId() + ",\"villaId\":" + villaId
                                + ",\"openReports\":" + openReports + "}");

                // Trả về DTO kết quả nghiệm thu thành công
                // Cập nhật báo cáo trong bộ nhớ: trạng thái RESOLVED,
                report.setStatus(MaintenanceStatus.RESOLVED);
                // thời điểm giải quyết,
                report.setResolvedAt(now);
                // ghi chú giải quyết.
                report.setResolutionNote(resolutionNote);
                // Đổi sang dạng hiển thị.
                MaintenanceTicketResponse response = toResponse(report);
                // Kết quả khóa: nếu hết báo hỏng thì theo hành động vừa làm, ngược lại là STILL_LOCKED (còn bị khóa).
                response.setLockOutcome(openReports == 0
                        ? lockOutcome(action) : "STILL_LOCKED");
                // Cờ có khách đang ở trong villa.
                response.setGuestInVilla(guestInVilla);
                // Trả về kết quả.
                return response;
            });
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi hệ thống.
            throw HousekeepingTx.internalError(exception);
        }
    }

    // applyFrontDeskAction: thực hiện hành động khóa/mở khóa lên trạng thái lễ tân của villa.
    private void applyFrontDeskAction(
            Connection connection, VillaStateDao.LockedVilla villa,
            LockAction action, boolean hasArrival) throws SQLException {
        // Đổi hành động thành trạng thái đích (null nếu không cần đổi).
        FrontDeskStatus target = MaintenanceLockPolicy.targetOf(action, hasArrival);
        // Nếu cần đổi thì cập nhật kiểu so sánh-và-đặt: chỉ thành công nếu trạng thái lễ tân vẫn như lúc đọc...
        if (target != null && villaDao.compareAndSetFrontDesk(
                connection, villa.getVillaId(), villa.getFrontDeskStatus(), target) != 1) {
            // ...không thành công thì coi là lỗi hệ thống và hủy giao dịch.
            throw HousekeepingTx.internalError(
                    new IllegalStateException("Villa front desk status CAS failed"));
        }
    }

    // toResponse: đổi một báo hỏng trong database sang dạng hiển thị.
    private MaintenanceTicketResponse toResponse(MaintenanceReport report) {
        // Tạo đối tượng phản hồi.
        MaintenanceTicketResponse response = new MaintenanceTicketResponse();
        // Mã báo cáo.
        response.setReportId(report.getReportId());
        // Mã villa.
        response.setVillaId(report.getVillaId());
        // Số hiệu villa.
        response.setVillaNumber(report.getVillaNumber());
        // Tên thiết bị.
        response.setEquipmentName(report.getEquipmentName());
        // Mô tả sự cố.
        response.setDescription(report.getIssueDescription());
        // Mức nghiêm trọng.
        response.setSeverity(report.getSeverity());
        // Mức tác động.
        response.setImpact(report.getImpactLevel());
        // Trạng thái.
        response.setStatus(report.getStatus());
        // Thời điểm báo.
        response.setReportedAt(report.getReportedAt());
        // Thời điểm giải quyết.
        response.setResolvedAt(report.getResolvedAt());
        // Tên người báo.
        response.setReporterName(report.getReporterName());
        // Tên người giải quyết.
        response.setResolverName(report.getResolverName());
        // Ghi chú giải quyết.
        response.setResolutionNote(report.getResolutionNote());
        // Trả về phản hồi.
        return response;
    }

    // lockOutcome: đổi hành động khóa thành chuỗi mã để giao diện hiển thị thông báo.
    private String lockOutcome(LockAction action) {
        // switch theo hành động.
        switch (action) {
            // Khóa nặng mới hoặc nâng lên nặng...
            case LOCK_OOO:
            case ESCALATE_TO_OOO:
                // ...mã LOCKED_OOO.
                return "LOCKED_OOO";
            // Khóa nhẹ...
            case LOCK_OOS:
                // ...mã LOCKED_OOS.
                return "LOCKED_OOS";
            // Hạ mức khóa...
            case DOWNGRADE_TO_OOS:
                // ...mã DOWNGRADED.
                return "DOWNGRADED";
            // Mở khóa...
            case UNLOCK:
                // ...mã UNLOCKED.
                return "UNLOCKED";
            // Hoãn khóa vì có khách trong villa...
            case DEFER_GUEST_IN_VILLA:
                // ...mã DEFERRED_GUEST_IN_VILLA.
                return "DEFERRED_GUEST_IN_VILLA";
            // Còn lại (không đổi gì)...
            default:
                // ...mã ALREADY_LOCKED.
                return "ALREADY_LOCKED";
        }
    }

    // audit: ghi một dòng nhật ký vào database trong cùng giao dịch.
    private void audit(
            Connection connection, int accountId, String action, String entity, String details)
            throws SQLException {
        // Tạo bản ghi nhật ký.
        AuditLog entry = new AuditLog();
        // Ai thực hiện.
        entry.setAccountId(accountId);
        // Hành động (CREATE/UPDATE).
        entry.setAction(action);
        // Đối tượng bị tác động.
        entry.setEntityAffected(entity);
        // Thời điểm ghi.
        entry.setTimestamp(LocalDateTime.now(clock));
        // Chi tiết dạng JSON.
        entry.setDetails(details);
        // Chèn vào bảng nhật ký.
        auditDao.insert(connection, entry);
    }

    // validate: kiểm tra form báo hỏng.
    private void validate(MaintenanceReportRequest request) {
        // Form không hợp lệ nếu: thiếu form hoặc mã villa không dương,
        if (request == null || request.getVillaId() <= 0
                // hoặc thiếu tên thiết bị,
                || request.getEquipmentName() == null
                // hoặc tên thiết bị ngắn hơn 2 ký tự,
                || request.getEquipmentName().trim().length() < 2
                // hoặc dài hơn 150 ký tự,
                || request.getEquipmentName().trim().length() > 150
                // hoặc thiếu mô tả,
                || request.getDescription() == null
                // hoặc mô tả ngắn hơn 10 ký tự,
                || request.getDescription().trim().length() < 10
                // hoặc dài hơn 2000 ký tự,
                || request.getDescription().trim().length() > 2000
                // hoặc thiếu mức nghiêm trọng.
                || request.getSeverity() == null) {
            // Báo dữ liệu không hợp lệ (maintenanceReport).
            throw invalid("maintenanceReport");
        }
    }

    // requireViewer: bắt buộc người dùng có quyền xem.
    private void requireViewer(HousekeepingActor actor) {
        // Không có quyền xem...
        if (actor == null || !actor.canView()) {
            // ...báo M6-003, HTTP 403.
            throw new BusinessException("M6-003", "Bạn không có quyền thực hiện thao tác này", 403);
        }
    }

    // requireWriter: bắt buộc người dùng có quyền ghi hoặc là nhân viên bảo trì.
    private void requireWriter(HousekeepingActor actor) {
        // Không có người dùng, hoặc không có quyền ghi và cũng không phải nhân viên bảo trì...
        if (actor == null || (!actor.canWrite() && !actor.isMaintenance())) {
            // ...báo M6-003, HTTP 403.
            throw new BusinessException("M6-003", "Bạn không có quyền thực hiện thao tác này", 403);
        }
    }

    // invalid: tạo lỗi dữ liệu không hợp lệ (M6-001, HTTP 400) cho một trường.
    private BusinessException invalid(String field) {
        // Thông báo kèm tên trường sai.
        return new BusinessException("M6-001", "Dữ liệu không hợp lệ: " + field, 400);
    }

    // notFound: tạo lỗi không tìm thấy villa hoặc báo cáo (M6-002, HTTP 404).
    private BusinessException notFound() {
        // Thông báo cố định.
        return new BusinessException("M6-002", "Không tìm thấy villa hoặc báo cáo", 404);
    }

    // transitionError: tạo lỗi báo cáo đã ở trạng thái khác (M6-011, HTTP 409), thường do hai người thao tác cùng lúc.
    private BusinessException transitionError(int reportId) {
        // Thông báo kèm mã báo cáo.
        return new BusinessException("M6-011",
                "Báo cáo #" + reportId + " đã ở trạng thái khác", 409);
    }
}
