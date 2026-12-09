// Khai báo package: lớp nằm ở tầng service/impl của Module 6.
package com.grandhaven.service.impl;

// Nhập FrontDeskStatus: trạng thái phòng ở quầy lễ tân (VACANT, OCCUPIED, OUT_OF_ORDER...).
import com.grandhaven.constant.FrontDeskStatus;
// Nhập ImpactLevel: mức tác động lớn nhất trong các báo hỏng đang mở (NONE, OOS, OOO).
import com.grandhaven.constant.ImpactLevel;
// Nhập LockAction: hành động cần làm với phòng (khóa, mở khóa, nâng/hạ mức, hoãn, giữ nguyên).
import com.grandhaven.constant.LockAction;

/**
 * ============================================================================
 * CHÍNH SÁCH KHÓA PHÒNG DO SỰ CỐ BẢO TRÌ (SERVICE POLICY)
 * ============================================================================
 * Layer   : Service Policy
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Bảo trì phòng và thiết bị)
 * BR      : BR-10 (Khoá phòng bảo trì, chặn bán phòng trên hệ thống lễ tân)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Xác định quy tắc phân loại sự cố nào dẫn đến việc phải khóa phòng (OUT_OF_ORDER / MAINTENANCE_LOCKED).
 * - Đảm bảo khách hàng không bị xếp vào các phòng đang gặp sự cố nghiêm trọng về điện, nước, điều hòa.
 * ============================================================================
 */
// Lớp final chứa bảng quyết định: với trạng thái hiện tại và mức hỏng, hệ thống nên khóa/mở khóa phòng thế nào.
public final class MaintenanceLockPolicy {

    // Enum Mode: hàm decide được gọi trong hai hoàn cảnh khác nhau.
    public enum Mode {
        // REPORT_OR_SWEEP: lúc có báo hỏng mới hoặc lúc tiến trình quét định kỳ chạy lại.
        REPORT_OR_SWEEP,
        // RESOLVE: lúc một báo hỏng được giải quyết xong (cần xem có mở khóa được chưa).
        RESOLVE
    }

    // Constructor private: không cho tạo đối tượng, chỉ dùng hàm static.
    private MaintenanceLockPolicy() {
    }

    // Ghi chú gốc của tác giả: luật BR-09 nói không bao giờ ghi đè trạng thái của villa đang có khách ở hoặc sắp trả phòng.
    // BR-09: never overwrite an occupied or departing villa's front-desk state.
    // Hàm decide: trả về hành động (LockAction) cần thực hiện. Đây là phần cốt lõi của chính sách khóa phòng.
    public static LockAction decide(
            // Tham số current: trạng thái phòng hiện tại ở quầy lễ tân.
            FrontDeskStatus current,
            // Tham số maxOpenImpact: mức tác động cao nhất trong các báo hỏng chưa giải quyết (null/NONE là không còn báo hỏng nào).
            ImpactLevel maxOpenImpact,
            // Tham số guestCheckedIn: true nếu đang có khách đã check-in trong villa này.
            boolean guestCheckedIn,
            // Tham số mode: đang xử lý báo hỏng mới/quét định kỳ hay đang giải quyết một báo hỏng.
            Mode mode) {
        // Kiểm tra tham số bắt buộc: thiếu trạng thái hiện tại hoặc thiếu mode thì không quyết định được.
        if (current == null || mode == null) {
            // Ném lỗi tham số sai cho tầng gọi biết.
            throw new IllegalArgumentException("Current status and mode are required");
        }
        // Quy tắc 1 (ưu tiên cao nhất): nếu phòng đang có khách ở (OCCUPIED)...
        if (current == FrontDeskStatus.OCCUPIED
                // ...hoặc khách đang trong ngày trả phòng (DEPARTURE)...
                || current == FrontDeskStatus.DEPARTURE
                // ...hoặc có khách đã check-in trong villa thì tuyệt đối không đổi trạng thái phòng.
                || guestCheckedIn) {
            // Trả về DEFER_GUEST_IN_VILLA: hoãn việc khóa cho đến khi khách rời villa.
            return LockAction.DEFER_GUEST_IN_VILLA;
        }
        // Quy tắc 2: không còn báo hỏng nào đang mở (null hoặc NONE) thì không có lý do để khóa.
        if (maxOpenImpact == null || maxOpenImpact == ImpactLevel.NONE) {
            // Nếu đang ở chế độ RESOLVE (vừa giải quyết xong báo hỏng)...
            if (mode == Mode.RESOLVE
                    // ...và phòng đang bị khóa kiểu Out of Order...
                    && (current == FrontDeskStatus.OUT_OF_ORDER
                    // ...hoặc Out of Service thì phòng cần được mở khóa.
                    || current == FrontDeskStatus.OUT_OF_SERVICE)) {
                // Trả về UNLOCK: mở khóa phòng.
                return LockAction.UNLOCK;
            }
            // Các trường hợp còn lại (không có khóa nào cần gỡ) thì giữ nguyên, trả NO_CHANGE.
            return LockAction.NO_CHANGE;
        }
        // Quy tắc 3: còn báo hỏng đang mở và phòng đang trống (VACANT)...
        if (current == FrontDeskStatus.VACANT
                // ...hoặc sắp có khách đến (EXPECTED_ARRIVAL) thì được phép khóa ngay.
                || current == FrontDeskStatus.EXPECTED_ARRIVAL) {
            // Nếu mức hỏng cao nhất là OOO (nặng) thì khóa kiểu LOCK_OOO (Out of Order),
            return maxOpenImpact == ImpactLevel.OOO
                    // ngược lại khóa nhẹ hơn kiểu LOCK_OOS (Out of Service).
                    ? LockAction.LOCK_OOO : LockAction.LOCK_OOS;
        }
        // Quy tắc 4: phòng đang bị khóa nhẹ (Out of Service)...
        if (current == FrontDeskStatus.OUT_OF_SERVICE
                // ...mà bây giờ có báo hỏng nặng (OOO) thì phải nâng mức khóa.
                && maxOpenImpact == ImpactLevel.OOO) {
            // Trả về ESCALATE_TO_OOO: nâng từ khóa nhẹ lên khóa nặng.
            return LockAction.ESCALATE_TO_OOO;
        }
        // Quy tắc 5: phòng đang khóa nặng (Out of Order)...
        if (current == FrontDeskStatus.OUT_OF_ORDER
                // ...nhưng báo hỏng còn mở lúc này chỉ ở mức nhẹ (OOS)...
                && maxOpenImpact == ImpactLevel.OOS
                // ...và đang giải quyết một báo hỏng (RESOLVE) thì có thể hạ mức khóa.
                && mode == Mode.RESOLVE) {
            // Trả về DOWNGRADE_TO_OOS: hạ từ khóa nặng xuống khóa nhẹ.
            return LockAction.DOWNGRADE_TO_OOS;
        }
        // Mọi trường hợp khác không cần đổi gì, trả NO_CHANGE.
        return LockAction.NO_CHANGE;
    }

    // Hàm targetOf: đổi hành động (LockAction) thành trạng thái phòng mới cần ghi vào hệ thống lễ tân.
    public static FrontDeskStatus targetOf(LockAction action, boolean hasArrivalToday) {
        // switch theo từng loại hành động.
        switch (action) {
            // Hai hành động khóa nặng (khóa mới OOO và nâng lên OOO)...
            case LOCK_OOO:
            case ESCALATE_TO_OOO:
                // ...đều đưa phòng về trạng thái Out of Order.
                return FrontDeskStatus.OUT_OF_ORDER;
            // Hai hành động khóa nhẹ (khóa mới OOS và hạ xuống OOS)...
            case LOCK_OOS:
            case DOWNGRADE_TO_OOS:
                // ...đều đưa phòng về trạng thái Out of Service.
                return FrontDeskStatus.OUT_OF_SERVICE;
            // Hành động mở khóa (UNLOCK)...
            case UNLOCK:
                // ...nếu hôm nay có khách sắp đến (hasArrivalToday = true)...
                return hasArrivalToday
                        // ...thì phòng về EXPECTED_ARRIVAL, ngược lại về VACANT (trống).
                        ? FrontDeskStatus.EXPECTED_ARRIVAL : FrontDeskStatus.VACANT;
            // Các hành động còn lại (NO_CHANGE, DEFER_GUEST_IN_VILLA) không đổi trạng thái...
            default:
                // ...nên trả về null (nghĩa là không cần cập nhật trạng thái phòng).
                return null;
        }
    }
}
