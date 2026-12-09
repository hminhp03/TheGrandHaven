package com.grandhaven.controller.housekeeping;

import com.grandhaven.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Set;

/**
 * ============================================================================
 * LỚP BẢO VỆ TOÀN VẸN DỮ LIỆU TÀI CHÍNH (SECURITY GUARD)
 * ============================================================================
 * Layer   : Controller / Security Guard
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Ghi nhận Minibar), UC30 (Ghi nhận Giặt là)
 * BR      : BR-02 (Bảng giá dịch vụ niêm yết), BR-07 (Đẩy chi phí vào Folio), BR-10 (Kiểm kê định kỳ)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Nguyên tắc bảo mật phòng ngừa gian lận tham số (Parameter Tampering Attack):
 *   Nhân viên buồng phòng chỉ được phép ghi nhận "Số lượng" (Quantity) thực tế
 *   mà khách đã tiêu thụ hoặc dịch vụ giặt là đã thực hiện.
 * - Tuyệt đối KHÔNG cho phép Client (Browser / Hacker qua Postman, Fiddler) gửi lên
 *   bất kỳ tham số nào liên quan đến giá tiền (Price, Amount, Cost, Fee,...).
 * - Mọi đơn giá (Unit Price) bắt buộc phải do Tầng Service truy vấn trực tiếp từ
 *   Cơ sở dữ liệu bảng giá chuẩn của Resort (`minibar_item`, `laundry_item`).
 * ============================================================================
 */
public final class MoneyParameterGuard {
    // Tập hợp danh sách đen (Blacklist) các từ khóa liên quan đến tiền bạc bị cấm xuất hiện trong HTTP Request
    private static final Set<String> FORBIDDEN = Set.of(
            "price", "unitprice", "amount", "total", "totalcharge",
            "charge", "fee", "cost", "subtotal");

    /**
     * Hàm khởi tạo private nhằm ngăn chặn việc khởi tạo đối tượng không cần thiết (Utility Class Pattern)
     */
    private MoneyParameterGuard() {
    }

    /**
     * Kiểm tra toàn bộ các tham số gửi lên trong HTTP Request (Cả Query String lẫn Form POST Body).
     * Nếu phát hiện bất kỳ tham số nào trùng hoặc chứa từ khóa tài chính cấm, lập tức từ chối và ném ngoại lệ.
     * 
     * @param request Yêu cầu HTTP gửi từ Client cần được kiểm duyệt
     * @throws BusinessException Ném lỗi nghiệp vụ mã M6-012 với mã lỗi HTTP 400 (Bad Request)
     */
    public static void rejectIfPresent(HttpServletRequest request) {
        // Lấy danh sách toàn bộ tên các tham số có trong request
        Enumeration<String> names = request.getParameterNames();
        while (names.hasMoreElements()) {
            // Chuẩn hóa tên tham số: loại bỏ dấu gạch dưới, gạch ngang và chuyển về chữ thường để tránh bị bypass
            // Ví dụ: "unit_price", "Unit-Price", "TOTAL" đều được chuẩn hóa về "unitprice", "total"
            String normalized = names.nextElement()
                    .replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
            
            // Nếu tên tham số nằm trong danh mục cấm -> Kích hoạt cơ chế chặn đứng gian lận tài chính
            if (FORBIDDEN.contains(normalized)) {
                // BR-02, BR-07: Buồng phòng chỉ chịu trách nhiệm kiểm đếm số lượng, giá tiền do hệ thống quản lý
                throw new BusinessException("M6-012",
                        "Bộ phận buồng phòng chỉ ghi số lượng, không nhập giá hay thành tiền", 400);
            }
        }
    }
}
