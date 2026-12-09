package com.grandhaven.service;

import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.dto.request.CompleteTaskRequest;
import com.grandhaven.dto.request.DashboardFilter;
import com.grandhaven.dto.request.StartTaskRequest;
import com.grandhaven.dto.response.CompleteTaskResponse;
import com.grandhaven.dto.response.DashboardResponse;
import com.grandhaven.dto.response.TaskCardResponse;
import com.grandhaven.dto.response.TaskDetailResponse;
import com.grandhaven.dto.response.CompletedCleaningTaskView;
import java.util.List;

/**
 * ============================================================================
 * INTERFACE DỊCH VỤ ĐIỀU PHỐI VÀ QUẢN LÝ DỌN DẸP BUỒNG PHÒNG (SERVICE LAYER)
 * ============================================================================
 * Layer   : Service Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Điều phối và phân công tác vụ buồng phòng),
 *           UC27 (Thực hiện checklist và hoàn tất dọn phòng)
 * BR      : BR-03 (Phân quyền tối thiểu RBAC Housekeeper),
 *           BR-08 (Quy trình dọn phòng và cập nhật trạng thái Clean),
 *           BR-11 (Ghi nhận Audit Log truy vết mọi thao tác)
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Định nghĩa các hợp đồng nghiệp vụ (Business Service Contracts) cho toàn bộ
 *   chu trình vận hành buồng phòng tại The Grand Haven Resort:
 *   1. Quản lý bảng điều phối Kanban 4 làn (My Tasks, Queue, Waiting Checkout, Locked).
 *   2. Tiếp nhận phòng dọn (startTask) áp dụng Pessimistic Locking chống nhận trùng.
 *   3. Lưu tiến độ dọn phòng dở dang (saveTaskProgress) và hoàn tất nghiệm thu (completeTask).
 *   4. Quản lý việc tạm hoãn dọn phòng hôm nay theo yêu cầu của khách hoặc lý do đột xuất.
 *   5. Tra cứu lịch sử dọn phòng phục vụ đối soát chất lượng dịch vụ.
 * ============================================================================
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
public interface HousekeepingService {

    /**
     * UC26 — Lấy toàn bộ dữ liệu bảng điều khiển Kanban buồng phòng theo bộ lọc.
     * 
     * @param actor  nhân viên đang đăng nhập (kiểm tra quyền truy cập)
     * @param filter bộ lọc theo loại villa, phân khu (Zone), hoặc phạm vi công việc
     * @return DashboardResponse chứa danh sách task phân theo 4 làn và số lượng thống kê
     */
    DashboardResponse getDashboard(HousekeepingActor actor, DashboardFilter filter);

    /**
     * UC26, BR-08 — Tiếp nhận một villa cần dọn và chuyển trạng thái sang In-Progress.
     * Áp dụng Bi quan khóa (SELECT ... FOR UPDATE) để chống xung đột khi 2 nhân viên cùng bấm nhận.
     * 
     * @param actor   nhân viên buồng phòng nhận việc
     * @param request chứa mã villaId cần dọn
     * @return TaskCardResponse thông tin thẻ công việc đã được tạo/nhận
     */
    TaskCardResponse startTask(HousekeepingActor actor, StartTaskRequest request);

    /**
     * UC27 — Lấy thông tin chi tiết một tác vụ dọn phòng kèm danh mục checklist.
     * 
     * @param actor  nhân viên thao tác
     * @param taskId mã định danh tác vụ dọn dẹp
     * @return TaskDetailResponse thông tin villa, khách lưu trú và danh sách mục kiểm tra
     */
    TaskDetailResponse getTaskDetail(HousekeepingActor actor, int taskId);

    /**
     * UC27, BR-08 — Hoàn tất tác vụ dọn dẹp, kiểm tra checklist đầy đủ và chuyển trạng thái villa sang Clean.
     * 
     * @param actor   nhân viên hoàn tất công việc
     * @param request chứa taskId, danh sách các mục checklist đã tích, ghi chú nội bộ
     * @return CompleteTaskResponse kết quả cập nhật trạng thái phòng
     */
    CompleteTaskResponse completeTask(HousekeepingActor actor, CompleteTaskRequest request);

    /**
     * UC27 — Lưu tạm tiến độ các mục checklist đã làm mà chưa kết thúc ca dọn phòng.
     * 
     * @param actor   nhân viên thao tác
     * @param request danh sách các mục checklist đã thực hiện
     */
    void saveTaskProgress(HousekeepingActor actor, CompleteTaskRequest request);

    /**
     * UC26 — Tạm hoãn dọn dẹp villa trong ngày hôm nay (ví dụ: khách treo biển Không làm phiền DND).
     * 
     * @param actor   nhân viên thực hiện
     * @param villaId mã villa cần tạm hoãn
     * @param reason  lý do tạm hoãn
     */
    void skipCleaningToday(HousekeepingActor actor, int villaId, String reason);

    /**
     * UC26 — Hủy tạm hoãn, đưa villa trở lại hàng đợi cần dọn dẹp trong ngày.
     * 
     * @param actor   nhân viên thực hiện
     * @param villaId mã villa cần hủy hoãn
     */
    void unskipCleaningToday(HousekeepingActor actor, int villaId);

    /**
     * UC26 — Truy vấn lịch sử các villa đã dọn dẹp hoàn tất trong khoảng thời gian xác định.
     * 
     * @param actor nhân viên/quản lý tra cứu
     * @param days  số ngày cần xem lịch sử
     * @return danh sách các tác vụ dọn phòng đã hoàn thành
     */
    List<CompletedCleaningTaskView> getCleanedVillasHistory(HousekeepingActor actor, int days);
}
