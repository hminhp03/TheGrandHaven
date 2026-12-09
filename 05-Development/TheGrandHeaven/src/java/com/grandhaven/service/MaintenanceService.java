package com.grandhaven.service;

import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.dto.request.MaintenanceReportRequest;
import com.grandhaven.dto.request.ResolveMaintenanceRequest;
import com.grandhaven.dto.response.MaintenanceFormResponse;
import com.grandhaven.dto.response.MaintenanceTicketResponse;
import com.grandhaven.dto.response.MaintenanceVillaOption;
import java.util.List;

/**
 * ============================================================================
 * INTERFACE DỊCH VỤ BÁO CÁO VÀ XỬ LÝ SỰ CỐ BẢO TRÌ VILLA (SERVICE LAYER)
 * ============================================================================
 * Layer   : Service Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Báo cáo sự cố thiết bị, xử lý kỹ thuật và mở khóa phòng)
 * BR      : BR-03 (Phân quyền: Housekeeper báo cáo, Thợ bảo trì tiếp nhận sửa chữa),
 *           BR-09 (Tự động khóa phòng OOO/OOS theo mức độ nghiêm trọng và tạo task dọn hậu bảo trì),
 *           Data BR #14 (Toàn vẹn khóa phòng trên hệ thống Lễ tân)
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Quản lý vòng đời khép kín của một sự cố kỹ thuật trong khuôn viên resort:
 *   1. Phát hiện & Báo cáo: Đánh giá mức độ hư hỏng -> Khóa phòng tức thì tại Lễ tân (OOO/OOS).
 *   2. Tiếp nhận sửa chữa: Kỹ thuật viên bắt đầu xử lý -> Chuyển trạng thái IN_PROGRESS.
 *   3. Nghiệm thu & Mở khóa: Sửa chữa hoàn tất -> Mở khóa phòng Lễ tân -> Tự động sinh task dọn phòng.
 * ============================================================================
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
public interface MaintenanceService {

    /**
     * UC29 — Lấy danh sách các villa có thể báo cáo sự cố (bao gồm cả villa có và không có khách).
     * 
     * @param actor nhân viên thao tác
     * @return danh sách các tùy chọn villa kèm trạng thái hiện tại
     */
    List<MaintenanceVillaOption> getVillasForReporting(HousekeepingActor actor);

    /**
     * UC29 — Nạp dữ liệu khởi tạo form báo cáo sự cố cho một villa xác định.
     * 
     * @param actor   nhân viên thao tác
     * @param villaId mã villa gặp sự cố
     * @return MaintenanceFormResponse thông tin villa, mức độ nghiêm trọng, loại tác động
     */
    MaintenanceFormResponse getReportForm(HousekeepingActor actor, int villaId);

    /**
     * UC29, BR-09 — Tạo báo cáo sự cố bảo trì mới và tự động kích hoạt khóa phòng OOO/OOS tại Lễ tân.
     * 
     * @param actor   nhân viên buồng phòng hoặc bảo trì tạo báo cáo
     * @param request thông tin vị trí hỏng hóc, mức độ nghiêm trọng, ảnh bằng chứng
     * @return MaintenanceTicketResponse ticket sự cố đã tạo kèm trạng thái khóa phòng
     */
    MaintenanceTicketResponse reportIssue(HousekeepingActor actor, MaintenanceReportRequest request);

    /**
     * UC29 — Lấy danh sách hàng đợi các sự cố bảo trì cần xử lý.
     * 
     * @param actor                nhân viên/kỹ thuật viên thao tác
     * @param includeRecentResolved có bao gồm các sự cố vừa giải quyết gần đây hay không
     * @return danh sách các ticket bảo trì trong hàng đợi
     */
    List<MaintenanceTicketResponse> getQueue(HousekeepingActor actor, boolean includeRecentResolved);

    /**
     * UC29 — Kỹ thuật viên tiếp nhận xử lý sự cố bảo trì (chuyển sang IN_PROGRESS).
     * 
     * @param actor    kỹ thuật viên tiếp nhận
     * @param reportId mã phiếu báo cáo bảo trì
     * @return ticket sự cố sau khi đã tiếp nhận
     */
    MaintenanceTicketResponse startWork(HousekeepingActor actor, int reportId);

    /**
     * UC29, BR-09 — Nghiệm thu hoàn tất sửa chữa, mở khóa phòng Lễ tân và TỰ ĐỘNG TẠO TASK DỌN PHÒNG HẬU BẢO TRÌ.
     * 
     * @param actor   kỹ thuật viên hoàn tất sửa chữa
     * @param request chứa chi phí linh kiện thay thế, ghi chú nghiệm thu
     * @return ticket sự cố sau khi đã đóng (RESOLVED)
     */
    MaintenanceTicketResponse resolve(HousekeepingActor actor, ResolveMaintenanceRequest request);
}
