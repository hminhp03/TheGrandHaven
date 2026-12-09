// Khai báo package: lớp thuộc tầng service/impl của Module 6.
package com.grandhaven.service.impl;

// Nhập CleaningPriority: mức ưu tiên (HIGH, MEDIUM, LOW).
import com.grandhaven.constant.CleaningPriority;
// Nhập CleaningTaskType: loại việc dọn phòng.
import com.grandhaven.constant.CleaningTaskType;
// Nhập CleaningTaskStatus: trạng thái việc dọn (Pending, In Progress, Completed).
import com.grandhaven.constant.CleaningTaskStatus;
// Nhập DashboardLane: các làn (cột) trên bảng điều phối.
import com.grandhaven.constant.DashboardLane;
// Nhập FrontDeskStatus: trạng thái villa ở quầy lễ tân.
import com.grandhaven.constant.FrontDeskStatus;
// Nhập HousekeepingStatus: trạng thái vệ sinh của villa (DIRTY, CLEAN...).
import com.grandhaven.constant.HousekeepingStatus;
// Nhập DashboardItem: một thẻ hiển thị trên dashboard.
import com.grandhaven.dto.response.DashboardItem;
// Nhập SpaCleaningRow: dữ liệu thô của một phòng spa cần dọn.
import com.grandhaven.dto.response.SpaCleaningRow;
// Nhập VillaCleaningRow: dữ liệu thô của một villa cần dọn.
import com.grandhaven.dto.response.VillaCleaningRow;
// Nhập HousekeepingPolicy: tham số vận hành (thời gian dọn ước tính...).
import com.grandhaven.util.HousekeepingPolicy;
// Nhập Comparator: công cụ so sánh để sắp xếp danh sách.
import java.util.Comparator;

/**
 * ============================================================================
 * THUẬT TOÁN ĐỊNH TUYẾN VÀ TÍNH ĐỘ ƯU TIÊN DỌN PHÒNG (BUSINESS ALGORITHM)
 * ============================================================================
 * Layer   : Service (Business Logic / Algorithm Engine)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Điều phối hàng đợi và phân công buồng phòng)
 * BR      : BR-08 (Quy tắc xếp hàng ưu tiên dọn phòng theo lịch khách đến), BR-09
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Trong vận hành khách sạn 5 sao, số lượng nhân viên buồng phòng có hạn trong khi
 *   hàng chục căn villa cần dọn đồng thời vào khung giờ cao điểm (12:00 - 14:00).
 * - Lớp này hiện thực hóa thuật toán xếp hạng ưu tiên (Priority Ranking Algorithm):
 *   1. Ưu tiên cao nhất (HIGH - P1): Phòng bẩn nhưng CÓ KHÁCH CHECK-IN HÔM NAY (Same-Day Arrivals).
 *      Phải dọn ngay để kịp giờ giao phòng lúc 14:00, tránh khách phải chờ ở sảnh.
 *   2. Ưu tiên trung bình (MEDIUM - P2): Phòng khách vừa Check-out (Departure Clean) nhưng hôm nay chưa có khách mới.
 *   3. Ưu tiên thấp (LOW - P3): Dọn phòng khách đang ở (Stayover Service) hoặc phòng spa.
 * - Sắp xếp theo 4 làn công việc (Kanban Lanes): Việc của tôi -> Hàng đợi -> Chờ trả phòng -> Bị khóa bảo trì.
 * ============================================================================
 */
// Lớp final chứa thuật toán xếp làn và độ ưu tiên cho dashboard; toàn hàm static, không lưu trạng thái.
public final class CleaningPriorityCalculator {
    /**
     * Bộ so sánh đa tiêu chí (Multi-level Comparator) để sắp xếp hàng đợi công việc:
     * - Tiêu chí 1: Thứ tự làn làm việc (laneRank: MY_TASKS -> QUEUE -> WAITING_CHECKOUT -> LOCKED)
     * - Tiêu chí 2: Mức độ ưu tiên nghiệp vụ (priority.rank: HIGH (0) -> MEDIUM (1) -> LOW (2))
     * - Tiêu chí 3: Thời điểm khách trả phòng (lastCheckOutAt: ai trả phòng trước thì dọn trước)
     * - Tiêu chí 4: Mã số căn phòng (sortName: V-101, V-102...)
     */
    // ORDER: bộ so sánh dùng chung để sắp xếp các thẻ trên dashboard.
    public static final Comparator<DashboardItem> ORDER =
            // Tiêu chí 1: so theo thứ tự làn (laneRank trả số nhỏ thì đứng trước).
            Comparator.comparingInt((DashboardItem item) -> laneRank(item.getLane()))
                    // Tiêu chí 2: so theo mức ưu tiên; thẻ chưa có mức ưu tiên (null) coi như số lớn nhất nên xuống cuối...
                    .thenComparingInt(item -> item.getPriority() == null
                            // ...rank() của HIGH nhỏ nhất nên HIGH đứng trước.
                            ? Integer.MAX_VALUE : item.getPriority().rank())
                    // Tiêu chí 3: so theo thời điểm khách trả phòng gần nhất (trả sớm hơn thì dọn trước)...
                    .thenComparing(item -> item.getLastCheckOutAt(),
                            // ...nullsLast: thẻ không có thời điểm này xếp sau cùng.
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    // Tiêu chí 4: nếu vẫn bằng nhau thì so theo tên/số villa (sortName), không phân biệt hoa thường...
                    .thenComparing(DashboardItem::getSortName,
                            // ...nullsLast: tên rỗng xếp cuối.
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

    // Constructor private: không cho tạo đối tượng.
    private CleaningPriorityCalculator() {
    }

    /**
     * BR-08: Phân loại trạng thái căn villa và tính toán độ ưu tiên cho Dashboard buồng phòng.
     * 
     * @param row       Dữ liệu thô của villa từ cơ sở dữ liệu
     * @param accountId Mã tài khoản của nhân viên đang đăng nhập
     * @param policy    Chính sách buồng phòng (thời gian dọn dự kiến, quy tắc giờ giấc)
     * @return DashboardItem Đối tượng hiển thị hoàn chỉnh trên bảng điều phối
     */
    // Hàm classify cho VILLA: xem dữ liệu thô của một villa rồi quyết định nó vào làn nào, ưu tiên gì, có nhận việc được không.
    public static DashboardItem classify(
            // Tham số: row = dữ liệu villa; accountId = người đang đăng nhập; policy = tham số vận hành.
            VillaCleaningRow row, int accountId, HousekeepingPolicy policy) {
        // Thiếu dữ liệu hoặc chính sách thì không xử lý được...
        if (row == null || policy == null) {
            // ...ném lỗi tham số sai.
            throw new IllegalArgumentException("Villa row and policy are required");
        }
        // Biến lane: làn mà thẻ sẽ nằm.
        DashboardLane lane;
        // Biến priority: mức ưu tiên, ban đầu chưa có.
        CleaningPriority priority = null;
        // Biến claimable: nhân viên có bấm "Nhận việc" được không, mặc định không.
        boolean claimable = false;
        // Lấy loại việc dọn lưu sẵn trong database (có thể null nếu chưa có việc).
        CleaningTaskType type = row.getTaskType();

        // --------------------------------------------------------------------
        // ĐIỀU KIỆN 1: Tác vụ ĐANG DỌN và do chính nhân viên này nhận việc
        // -> Đưa vào làn "Việc của tôi" (MY_TASKS)
        // --------------------------------------------------------------------
        // Điều kiện 1: việc đang làm (In Progress)...
        if (row.getTaskStatus() == CleaningTaskStatus.IN_PROGRESS
                // ...đã có người nhận...
                && row.getAssignedAccountId() != null
                // ...và người nhận chính là nhân viên đang đăng nhập.
                && row.getAssignedAccountId() == accountId) {
            // Xếp vào làn MY_TASKS (việc của tôi).
            lane = DashboardLane.MY_TASKS;
            // Ưu tiên: dùng mức đã lưu khi tạo việc, nếu chưa có thì tính lại bằng priorityFor.
            priority = row.getStoredPriority() != null ? row.getStoredPriority() : priorityFor(row);
        
        // --------------------------------------------------------------------
        // ĐIỀU KIỆN 2: Phòng có sự cố hỏng hóc hoặc đang bị Lễ tân khóa OOO/OOS
        // -> Đưa vào làn "Đang khóa bảo trì" (LOCKED) - Nhân viên không thể nhận việc
        // --------------------------------------------------------------------
        // Điều kiện 2: villa còn báo hỏng đang mở...
        } else if (row.getOpenReportCount() > 0
                // ...hoặc lễ tân đã khóa kiểu Out of Order...
                || row.getFrontDeskStatus() == FrontDeskStatus.OUT_OF_ORDER
                // ...hoặc khóa kiểu Out of Service.
                || row.getFrontDeskStatus() == FrontDeskStatus.OUT_OF_SERVICE) {
            // Xếp vào làn LOCKED (bị khóa bảo trì), nhân viên không nhận việc được.
            lane = DashboardLane.LOCKED;
            // Vẫn tính mức ưu tiên để hiển thị.
            priority = priorityFor(row);

        // --------------------------------------------------------------------
        // ĐIỀU KIỆN 3: Tác vụ đang được một nhân viên khác dọn
        // -> Đưa vào Hàng đợi chung (QUEUE)
        // --------------------------------------------------------------------
        // Điều kiện 3: việc đang làm nhưng không phải của người đăng nhập (đã loại ở điều kiện 1)...
        } else if (row.getTaskStatus() == CleaningTaskStatus.IN_PROGRESS) {
            // ...xếp vào làn QUEUE nhưng không claimable (người khác đang dọn).
            lane = DashboardLane.QUEUE;
            // Ưu tiên: dùng mức đã lưu, nếu chưa có thì tính lại.
            priority = row.getStoredPriority() != null ? row.getStoredPriority() : priorityFor(row);

        // --------------------------------------------------------------------
        // ĐIỀU KIỆN 4: Khách dự kiến trả phòng hôm nay nhưng chưa Check-out tại Lễ tân
        // -> Đưa vào làn "Chờ khách trả phòng" (WAITING_CHECKOUT)
        // --------------------------------------------------------------------
        // Điều kiện 4: khách ở trạng thái sắp trả phòng (DEPARTURE) chưa check-out...
        } else if (row.getFrontDeskStatus() == FrontDeskStatus.DEPARTURE) {
            // ...xếp vào làn WAITING_CHECKOUT (chờ khách trả phòng).
            lane = DashboardLane.WAITING_CHECKOUT;
            // Nếu hôm nay có khách mới đến thì ưu tiên HIGH, ngược lại MEDIUM.
            priority = row.isArrivalToday() ? CleaningPriority.HIGH : CleaningPriority.MEDIUM;

        // --------------------------------------------------------------------
        // ĐIỀU KIỆN 5: Phòng BẨN (DIRTY) - Sẵn sàng cho nhân viên bấm Nhận việc
        // -> Đưa vào Hàng đợi (QUEUE) và đánh dấu claimable = true
        // --------------------------------------------------------------------
        // Điều kiện 5: villa đang BẨN (DIRTY) và chưa ai nhận...
        } else if (row.getHousekeepingStatus() == HousekeepingStatus.DIRTY) {
            // ...xếp vào làn QUEUE (hàng đợi).
            lane = DashboardLane.QUEUE;
            // Tính mức ưu tiên theo luật BR-08.
            priority = priorityFor(row);
            // Cho phép nhân viên bấm Nhận việc.
            claimable = true;

        // --------------------------------------------------------------------
        // ĐIỀU KIỆN 6: Phòng SẠCH (CLEAN) - Đã dọn xong, không cần nhận việc nữa
        // --------------------------------------------------------------------
        // Điều kiện 6: villa đã SẠCH (CLEAN)...
        } else if (row.getHousekeepingStatus() == HousekeepingStatus.CLEAN) {
            // ...vẫn nằm ở QUEUE để theo dõi.
            lane = DashboardLane.QUEUE;
            // Mức ưu tiên thấp nhất.
            priority = CleaningPriority.LOW;
            // Không cần nhận việc nữa.
            claimable = false;
        // Các trạng thái khác không thuộc dashboard dọn phòng...
        } else {
            // ...trả về null để tầng gọi bỏ qua villa này.
            return null;
        }

        // Tự động suy luận loại hình dọn dẹp nếu chưa được thiết lập cụ thể trong DB
        // Nếu database chưa lưu loại việc dọn thì suy ra từ trạng thái villa.
        if (type == null) {
            // Villa đang có khách ở (OCCUPIED)...
            if (row.getFrontDeskStatus() == FrontDeskStatus.OCCUPIED) {
                // ...thì là dọn nhẹ khi khách đang lưu trú.
                type = CleaningTaskType.STAYOVER_SERVICE; // Khách đang lưu trú -> Dọn phòng hàng ngày
            // Villa sắp trả phòng (DEPARTURE)...
            } else if (row.getFrontDeskStatus() == FrontDeskStatus.DEPARTURE
                    // ...hoặc đang bẩn (DIRTY)...
                    || row.getHousekeepingStatus() == HousekeepingStatus.DIRTY) {
                // ...thì là dọn tổng thể sau khi khách trả phòng.
                type = CleaningTaskType.DEPARTURE_CLEAN;   // Khách đã trả phòng -> Dọn tổng thể đón khách mới
            // Các trường hợp khác...
            } else {
                // ...chưa xác định loại việc (null).
                type = null;
            }
        }

        // Đóng gói các thuộc tính vào DTO DashboardItem để hiển thị ra Card giao diện
        // Tạo thẻ hiển thị mới.
        DashboardItem item = new DashboardItem();
        // Gán làn đã xác định.
        item.setLane(lane);
        // Gán mã villa.
        item.setVillaId(row.getVillaId());
        // Gán số hiệu villa (ví dụ V-101).
        item.setVillaNumber(row.getVillaNumber());
        // Gán tên hạng villa.
        item.setCategoryName(row.getCategoryName());
        // Gán khu vực (zone), chính là tên hạng villa.
        item.setZone(row.getZone());
        // Gán mức ưu tiên.
        item.setPriority(priority);
        // Gán loại việc dọn.
        item.setTaskType(type);
        // Ước tính thời gian dọn dẹp chuẩn (ví dụ Departure Clean = 45 phút, Stayover = 25 phút)
        // Thời gian dọn ước tính theo loại việc; chưa biết loại thì để 0.
        item.setEstimateMinutes(type != null ? policy.estimateMinutes(type) : 0);
        // Gán cờ có thể nhận việc.
        item.setClaimable(claimable);
        // Gán mã việc dọn (null nếu chưa có việc).
        item.setTaskId(row.getTaskId());
        // Gán tên người đang phụ trách.
        item.setAssigneeName(row.getAssigneeName());
        // Gán mã báo hỏng đang mở (nếu có).
        item.setOpenReportId(row.getOpenReportId());
        // Gán cờ hôm nay có khách đến.
        item.setArrivalToday(row.isArrivalToday());
        // Gán cờ còn lượt lưu trú đang mở (dùng cho minibar/giặt).
        item.setOpenStayAvailable(row.isOpenStayAvailable());
        // Gán thời điểm khách trả phòng gần nhất (dùng để sắp xếp).
        item.setLastCheckOutAt(row.getLastCheckOutAt());
        // Gán cờ hôm nay đã bỏ qua dọn nhẹ.
        item.setSkippedCleaningToday(row.isSkippedCleaningToday());
        // Trạng thái dọn hiển thị: nếu chưa có việc dọn...
        item.setCleaningStatus(row.getTaskStatus() == null
                // ...thì lấy trạng thái vệ sinh của villa...
                ? row.getHousekeepingStatus() == null
                        // ...(chuỗi rỗng nếu cũng chưa có), ngược lại...
                        ? "" : row.getHousekeepingStatus().toDbValue()
                // ...lấy trạng thái của việc dọn dạng chuỗi lưu trong database.
                : row.getTaskStatus().toDbValue());
        // Trả về thẻ đã hoàn chỉnh.
        return item;
    }

    /**
     * BR-08: Phân loại tác vụ dọn phòng trị liệu Spa (Spa Room Reset).
     * Phòng Spa luôn có độ ưu tiên thấp hơn phòng lưu trú và được sắp xếp dựa trên lịch hẹn tiếp theo của khách.
     */
    // Hàm classify cho PHÒNG SPA (nạp chồng cùng tên, khác kiểu tham số): phân loại phòng trị liệu cần dọn.
    public static DashboardItem classify(
            // Tham số: row = dữ liệu phòng spa; accountId = người đăng nhập; policy = tham số vận hành.
            SpaCleaningRow row, int accountId, HousekeepingPolicy policy) {
        // Thiếu dữ liệu hoặc chính sách...
        if (row == null || policy == null) {
            // ...ném lỗi tham số sai.
            throw new IllegalArgumentException("Spa row and policy are required");
        }
        // mine = true nếu việc đang làm và chính nhân viên này nhận...
        boolean mine = row.getTaskStatus() == CleaningTaskStatus.IN_PROGRESS
                // ...(đã có người nhận)...
                && row.getAssignedAccountId() != null
                // ...và người nhận là nhân viên đang đăng nhập.
                && row.getAssignedAccountId() == accountId;
        // Tạo thẻ hiển thị mới.
        DashboardItem item = new DashboardItem();
        // Của tôi thì vào làn MY_TASKS, ngược lại vào QUEUE.
        item.setLane(mine ? DashboardLane.MY_TASKS : DashboardLane.QUEUE);
        // Đánh dấu đây là phòng spa (không phải villa).
        item.setSpaRoom(true);
        // Gán mã phòng trị liệu.
        item.setTreatmentRoomId(row.getTreatmentRoomId());
        // Gán tên phòng.
        item.setRoomName(row.getRoomName());
        // Gán loại phòng.
        item.setRoomType(row.getRoomType());
        // Gán trạng thái phòng spa.
        item.setRoomStatus(row.getRoomStatus());
        // Trạng thái dọn hiển thị: nếu chưa có việc...
        item.setCleaningStatus(row.getTaskStatus() == null
                // ...thì ghi "Cần vệ sinh", ngược lại lấy trạng thái việc dạng chuỗi.
                ? "Cần vệ sinh" : row.getTaskStatus().toDbValue());
        // Phòng spa luôn ưu tiên thấp (LOW).
        item.setPriority(CleaningPriority.LOW);
        // Loại việc luôn là SPA_ROOM_RESET (dọn lại phòng spa).
        item.setTaskType(CleaningTaskType.SPA_ROOM_RESET);
        // Thời gian ước tính lấy theo chính sách (15 phút).
        item.setEstimateMinutes(policy.estimateMinutes(CleaningTaskType.SPA_ROOM_RESET));
        // Nhận việc được khi việc chưa ở trạng thái đang làm.
        item.setClaimable(row.getTaskStatus() != CleaningTaskStatus.IN_PROGRESS);
        // Gán mã việc dọn.
        item.setTaskId(row.getTaskId());
        // Gán tên người phụ trách.
        item.setAssigneeName(row.getAssigneeName());
        // Dùng giờ bắt đầu ca trị liệu tiếp theo làm mốc sắp xếp.
        item.setLastCheckOutAt(row.getNextSessionStart());
        // Nếu có ca trị liệu tiếp theo trong phòng này...
        if (row.getNextSessionStart() != null) {
            // Hạn chót hoàn thành dọn phòng Spa = Giờ bắt đầu ca trị liệu tiếp theo trừ đi thời gian dọn ước tính
            // Hạn chót = giờ bắt đầu ca tiếp theo trừ đi số phút dọn ước tính.
            item.setDueAt(row.getNextSessionStart().minusMinutes(item.getEstimateMinutes()));
        }
        // Trả về thẻ phòng spa.
        return item;
    }

    /** Xác định loại hình dọn dẹp dựa vào trạng thái phòng tại Lễ tân */
    // Hàm taskTypeFor: xác định loại việc dọn của một villa.
    public static CleaningTaskType taskTypeFor(VillaCleaningRow row) {
        // Nếu database đã lưu loại việc...
        if (row.getTaskType() != null) {
            // ...thì dùng luôn.
            return row.getTaskType();
        }
        // Nếu chưa có: villa đang có khách (OCCUPIED) thì dọn nhẹ khi khách ở,
        return row.getFrontDeskStatus() == FrontDeskStatus.OCCUPIED
                // ngược lại là dọn sau khi khách trả phòng.
                ? CleaningTaskType.STAYOVER_SERVICE : CleaningTaskType.DEPARTURE_CLEAN;
    }

    /**
     * BR-08: Thuật toán xác định mức độ ưu tiên nghiệp vụ:
     * - Khách đang ở (OCCUPIED): Ưu tiên LOW (khách có thể đi chơi cả ngày, dọn linh hoạt).
     * - Khách đến hôm nay (arrivalToday = true): Ưu tiên HIGH (cần phòng gấp lúc 14h check-in).
     * - Phòng trống thông thường: Ưu tiên MEDIUM.
     */
    // Hàm priorityFor (private): tính mức ưu tiên của villa theo BR-08.
    private static CleaningPriority priorityFor(VillaCleaningRow row) {
        // Villa đang có khách ở...
        if (row.getFrontDeskStatus() == FrontDeskStatus.OCCUPIED) {
            // ...ưu tiên thấp (khách có thể ra ngoài, dọn linh hoạt).
            return CleaningPriority.LOW;
        }
        // Hôm nay có khách mới đến...
        if (row.isArrivalToday()) {
            // ...ưu tiên cao (cần giao phòng đúng giờ).
            return CleaningPriority.HIGH;
        }
        // Các trường hợp còn lại: ưu tiên trung bình.
        return CleaningPriority.MEDIUM;
    }

    /** Trọng số xếp thứ tự các làn công việc trên bảng điều khiển Kanban */
    // Hàm laneRank (private): đổi làn thành số thứ tự để sắp xếp (số nhỏ đứng trước).
    private static int laneRank(DashboardLane lane) {
        // switch theo từng làn.
        switch (lane) {
            // Làn "Việc của tôi"...
            case MY_TASKS:
                // ...đứng đầu (0).
                return 0; // Ưu tiên số 1: Việc nhân viên đang trực tiếp phụ trách
            // Làn hàng đợi...
            case QUEUE:
                // ...đứng thứ hai (1).
                return 1; // Ưu tiên số 2: Các việc đang chờ trong hàng đợi
            // Làn chờ khách trả phòng...
            case WAITING_CHECKOUT:
                // ...đứng thứ ba (2).
                return 2; // Ưu tiên số 3: Chờ khách trả phòng
            // Làn bị khóa bảo trì...
            case LOCKED:
                // ...đứng cuối (3).
                return 3; // Ưu tiên số 4: Bị khóa kỹ thuật, chưa được dọn
            // Làn khác (không dự kiến)...
            default:
                // ...cho xuống cuối bằng số lớn nhất.
                return Integer.MAX_VALUE;
        }
    }
}
