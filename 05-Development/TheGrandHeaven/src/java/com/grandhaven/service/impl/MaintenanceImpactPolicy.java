// Khai báo package: lớp này nằm trong tầng service/impl (nơi đặt các quy tắc nghiệp vụ của Module 6).
package com.grandhaven.service.impl;

// Nhập enum ImpactLevel: các mức tác động lên phòng (NONE, OOS, OOO).
import com.grandhaven.constant.ImpactLevel;
// Nhập enum MaintenanceSeverity: mức độ nghiêm trọng của sự cố (MINOR, MAJOR, CRITICAL).
import com.grandhaven.constant.MaintenanceSeverity;

/**
 * ============================================================================
 * CHÍNH SÁCH ĐÁNH GIÁ TÁC ĐỘNG BẢO TRÌ ĐẾN TÀI NGUYÊN PHÒNG (BUSINESS POLICY)
 * ============================================================================
 * Layer   : Service (Business Policy Rule)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Báo cáo và xử lý sự cố thiết bị phòng)
 * BR      : BR-09 (Tự động khóa phòng theo mức độ nghiêm trọng), Data BR #14
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Hiện thực hóa quy tắc nghiệp vụ cốt lõi BR-09 liên kết giữa Phân hệ Bảo trì và Phân hệ Lễ tân:
 *   Bảo vệ an toàn cho khách hàng và trải nghiệm dịch vụ resort 5 sao.
 * - MA TRẬN QUYẾT ĐỊNH KHÓA PHÒNG (Room Lock Decision Matrix):
 *   + Khi mức độ nghiêm trọng là MINOR (sự cố nhẹ, thẩm mỹ, đồ dùng nhỏ hỏng):
 *     -> Gán tác động OOS (Out of Service): Phòng tạm dừng đón khách mới nhưng không đe dọa an toàn.
 *   + Khi mức độ nghiêm trọng là CRITICAL hoặc MAJOR (cháy nổ, hỏng điện nước, máy lạnh hỏng giữa mùa nóng):
 *     -> Gán tác động OOO (Out of Order): Ngay lập tức loại bỏ phòng ra khỏi quỹ phòng khả dụng (Inventory).
 *        Hệ thống Lễ tân sẽ bị chặn hoàn toàn, không thể Check-in hay gán khách vào phòng này!
 * ============================================================================
 */
// Lớp final (không cho kế thừa) chứa đúng một quy tắc: đổi mức nghiêm trọng của sự cố thành mức khóa phòng.
public final class MaintenanceImpactPolicy {

    /** Hàm khởi tạo private ngăn khởi tạo thể hiện (Utility Class) */
    // Constructor private: lớp chỉ có hàm static nên không cho tạo đối tượng bằng new.
    private MaintenanceImpactPolicy() {
    }

    /**
     * BR-09: Tự động ánh xạ mức độ nghiêm trọng (Severity) sang cấp độ khóa phòng (ImpactLevel).
     * 
     * @param severity Mức độ nghiêm trọng của sự cố do nhân viên khai báo
     * @return ImpactLevel Cấp độ tác động phòng: OOS (Out of Service) hoặc OOO (Out of Order)
     * @throws IllegalArgumentException Ném ngoại lệ nếu severity bị null
     */
    // Hàm static impactOf: nhận mức nghiêm trọng, trả về mức tác động (OOS hoặc OOO). Đây là luật BR-09.
    public static ImpactLevel impactOf(MaintenanceSeverity severity) {
        // Kiểm tra tính hợp lệ của tham số đầu vào
        // Nếu không truyền mức nghiêm trọng (null) thì không thể quyết định khóa phòng kiểu nào.
        if (severity == null) {
            // Ném IllegalArgumentException (lỗi tham số sai) để tầng gọi biết dữ liệu đầu vào thiếu.
            throw new IllegalArgumentException("Severity is required");
        }
        
        // BR-09: Nếu là sự cố nhẹ (MINOR) -> Khóa tạm thời diện chức năng OOS.
        // Ngược lại nếu là sự cố lớn/khẩn cấp (MAJOR / CRITICAL) -> Khóa khẩn cấp diện OOO (Out of Order).
        // Toán tử ba ngôi: nếu severity là MINOR thì trả OOS (tạm ngưng phục vụ), ngược lại (MAJOR/CRITICAL) trả OOO (hỏng, không được bán phòng).
        return severity == MaintenanceSeverity.MINOR ? ImpactLevel.OOS : ImpactLevel.OOO;
    }
}
