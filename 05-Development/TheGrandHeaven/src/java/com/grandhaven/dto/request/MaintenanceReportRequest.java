package com.grandhaven.dto.request;

import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.MaintenanceSeverity;

/**
 * ============================================================================
 * LỚP ĐỐI TƯỢNG TRUYỀN TẢI DỮ LIỆU (DTO) - YÊU CẦU BÁO CÁO BẢO TRÌ SỰ CỐ
 * ============================================================================
 * Layer   : DTO (Data Transfer Object) - Tầng truyền dữ liệu
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Báo cáo và xử lý sự cố trang thiết bị phòng)
 * BR      : BR-09 (Tự động khóa phòng theo mức độ nghiêm trọng), Data BR #14
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đóng vai trò là vật chứa dữ liệu (Data Container) thu thập thông tin từ
 *   Form nhập liệu của nhân viên (giao diện Web) chuyển giao an toàn về tầng Service.
 * - Áp dụng nguyên tắc Bất biến (Immutability) với các trường `private final`
 *   giúp dữ liệu không bị sửa đổi ngoài ý muốn trong suốt quá trình xử lý luồng.
 * ============================================================================
 */
public final class MaintenanceReportRequest {
    // Mã định danh duy nhất của Villa/Căn phòng gặp sự cố cần bảo trì (Khóa ngoại tham chiếu bảng villa)
    private final int villaId;

    // Tên thiết bị hoặc khu vực phát sinh sự cố (Ví dụ: "Điều hòa Daikin", "Vòi hoa sen", "Cửa ban công")
    private final String equipmentName;

    // Mô tả chi tiết hiện trạng hư hỏng và vị trí cụ thể do nhân viên buồng phòng ghi nhận
    private final String description;

    // Mức độ nghiêm trọng của sự cố (CRITICAL: khẩn cấp, MAJOR: nghiêm trọng, MINOR: nhẹ, COSMETIC: thẩm mỹ)
    private final MaintenanceSeverity severity;

    // Mức độ tác động đến việc sử dụng phòng: OOO (Out of Order), OOS (Out of Service), hoặc NONE (vẫn ở được)
    // Nếu null, hệ thống sẽ tự động suy diễn dựa trên severity theo chính sách MaintenanceImpactPolicy
    private final ImpactLevel impact;

    /**
     * Hàm khởi tạo cơ bản (Không ghi đè mức độ tác động - Hệ thống sẽ tự động tính toán khóa phòng)
     * @param villaId        Mã villa
     * @param equipmentName  Tên thiết bị hư hại
     * @param description    Mô tả chi tiết
     * @param severity       Mức độ nghiêm trọng
     */
    public MaintenanceReportRequest(
            int villaId, String equipmentName, String description, MaintenanceSeverity severity) {
        this(villaId, equipmentName, description, severity, null);
    }

    /**
     * Hàm khởi tạo đầy đủ (Cho phép ghi đè mức độ tác động khóa phòng nếu người dùng có quyền)
     * @param villaId        Mã villa
     * @param equipmentName  Tên thiết bị hư hại
     * @param description    Mô tả chi tiết
     * @param severity       Mức độ nghiêm trọng
     * @param impact         Mức độ tác động khóa phòng (OOO / OOS / NONE)
     */
    public MaintenanceReportRequest(
            int villaId, String equipmentName, String description,
            MaintenanceSeverity severity, ImpactLevel impact) {
        this.villaId = villaId;
        this.equipmentName = equipmentName;
        this.description = description;
        this.severity = severity;
        this.impact = impact;
    }

    // ========================================================================
    // CÁC HÀM GETTER - CUNG CẤP DỮ LIỆU ĐỌC CHO TẦNG SERVICE VÀ CHÍNH SÁCH BẢO TRÌ
    // ========================================================================

    /** Lấy mã định danh căn villa gặp sự cố */
    public int getVillaId() { return villaId; }

    /** Lấy tên trang thiết bị hư hỏng */
    public String getEquipmentName() { return equipmentName; }

    /** Lấy nội dung mô tả chi tiết hư hỏng do nhân viên báo cáo */
    public String getDescription() { return description; }

    /** Lấy mức độ nghiêm trọng (dùng để xác định thứ tự ưu tiên xử lý của kỹ thuật) */
    public MaintenanceSeverity getSeverity() { return severity; }

    /** Lấy mức độ tác động khóa phòng được chỉ định thủ công (nếu có) */
    public ImpactLevel getImpact() { return impact; }
}
