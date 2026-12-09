package com.grandhaven.controller.housekeeping;

import com.grandhaven.constant.RoleName;
import com.grandhaven.constant.GarmentCategory;
import com.grandhaven.constant.LaundryServiceType;
import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.constant.LaundryTurnaround;
import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * ============================================================================
 * LỚP HỖ TRỢ BẢO MẬT VÀ TIỆN ÍCH WEB TẦNG ĐIỀU KHIỂN (CONTROLLER HELPER)
 * ============================================================================
 * Layer   : Controller / Web Support Utility
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26, UC27, UC28, UC29, UC30
 * BR      : BR-03 (Phân quyền 2 tầng), BR-08, BR-09, BR-10
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Cung cấp cơ chế xác thực phiên làm việc (Session Authentication) và kiểm soát
 *   truy cập dựa trên vai trò (Role-Based Access Control - RBAC).
 * - Phòng chống tấn công giả mạo yêu cầu chéo trang (CSRF Attack) thông qua
 *   Synchronizer Token Pattern với thuật toán chống tấn công định thời (Timing Attack).
 * - Xử lý chuyển đổi và xác thực kiểu dữ liệu đầu vào (Input Validation & Parsing)
 *   ngăn chặn dữ liệu rác, số âm hoặc giá trị Enum không hợp lệ gây lỗi hệ thống.
 * - Chuẩn hóa quy trình phản hồi lỗi nghiệp vụ (Business Error Rendering) về giao diện.
 * ============================================================================
 */
public final class HousekeepingWebSupport {
    // Tên thuộc tính lưu mã CSRF Token trong Session của người dùng
    private static final String CSRF_ATTRIBUTE = "M6_CSRF_TOKEN";
    // Bộ sinh số ngẫu nhiên an toàn mã hóa (Cryptographically Secure Pseudo-Random Number Generator)
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Hàm khởi tạo private ngăn khởi tạo thể hiện (Utility Class) */
    private HousekeepingWebSupport() {
    }

    /**
     * Xác thực thông tin người dùng đang đăng nhập và kiểm tra phân quyền thực hiện tác vụ.
     * 
     * @param request  Yêu cầu HTTP gửi từ người dùng
     * @param response Phản hồi HTTP để thực hiện chuyển hướng nếu chưa đăng nhập
     * @param write    true: tác vụ ghi dữ liệu (POST/INSERT/UPDATE), false: tác vụ chỉ đọc (GET)
     * @return HousekeepingActor thông tin tài khoản và vai trò nếu hợp lệ, hoặc null nếu bị chuyển hướng
     * @throws IOException Ngoại lệ nhập xuất khi redirect
     */
    public static HousekeepingActor requireActor(
            HttpServletRequest request, HttpServletResponse response, boolean write)
            throws IOException {
        // Lấy Session hiện tại, không tạo Session mới nếu chưa có (tránh lãng phí bộ nhớ server)
        HttpSession session = request.getSession(false);
        if (session == null) {
            // Chưa có phiên làm việc -> Chuyển hướng người dùng về trang Đăng nhập
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return null;
        }

        // Lấy mã tài khoản và vai trò được lưu trong Session sau khi đăng nhập thành công
        Object id = session.getAttribute("accountId");
        RoleName role = parseRole(session.getAttribute("role"));

        // Kiểm tra tính hợp lệ: ID phải là số dương và Role phải tồn tại trong hệ thống
        if (!(id instanceof Number) || ((Number) id).intValue() <= 0 || role == null) {
            // Session bị lỗi hoặc không đầy đủ thông tin -> Hủy Session và yêu cầu đăng nhập lại
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return null;
        }

        // Khởi tạo đối tượng Actor đại diện cho người dùng hiện tại
        HousekeepingActor actor = new HousekeepingActor(((Number) id).intValue(), role);

        // BR-03: Kiểm tra phân quyền truy cập 2 tầng theo vai trò và loại tác vụ (Đọc vs Ghi)
        if (write) {
            // Tác vụ GHI dữ liệu (Tạo phiếu bảo trì, hoàn thành dọn phòng, lưu minibar...)
            if (isMaintenanceStaff(request)) {
                // Nhân viên bảo trì (Maintenance Staff) chỉ được phép thao tác trên các URL thuộc phân hệ bảo trì
                String path = request.getServletPath();
                if (path == null || !path.startsWith("/housekeeping/maintenance")) {
                    throw new BusinessException("M6-003",
                            "Nhân viên bảo trì (Maintenance Staff) chỉ có quyền xem buồng phòng và thực hiện bảo trì, không thể thao tác dọn phòng/minibar/giặt là.", 403);
                }
            } else if (!actor.canWrite()) {
                // Các vai trò khác nếu không có quyền ghi trong ma trận quyền -> Từ chối 403 Forbidden
                throw new BusinessException("M6-003",
                        "Bạn không có quyền thực hiện thao tác này", 403);
            }
        } else {
            // Tác vụ ĐỌC dữ liệu (Xem danh sách, xem chi tiết...)
            if (isMaintenanceStaff(request)) {
                String path = request.getServletPath();
                if (path != null && !path.startsWith("/housekeeping/maintenance")) {
                    // Nếu nhân viên bảo trì cố truy cập dashboard chung -> Điều hướng về màn hình bảo trì
                    response.sendRedirect(request.getContextPath() + "/housekeeping/maintenance");
                    return null;
                }
            }
            if (!actor.canView()) {
                // Nếu vai trò không được phép xem -> Từ chối 403 Forbidden
                throw new BusinessException("M6-003",
                        "Bạn không có quyền thực hiện thao tác này", 403);
            }
        }

        // Gắn đối tượng Actor và cờ nhận diện nhân viên bảo trì vào Request Attribute để JSP hiển thị UI phù hợp
        request.setAttribute("housekeepingActor", actor);
        request.setAttribute("isMaintenanceStaff", isMaintenanceStaff(request));
        return actor;
    }

    /**
     * Nhận diện xem người dùng trong phiên làm việc có phải là Nhân viên kỹ thuật bảo trì hay không.
     * Hỗ trợ nhận diện linh hoạt theo Enum RoleName hoặc String trong Session.
     */
    public static boolean isMaintenanceStaff(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object role = session.getAttribute("role");
        if (role == RoleName.MAINTENANCE || "Maintenance Staff".equalsIgnoreCase(String.valueOf(role))
                || "MAINTENANCE".equalsIgnoreCase(String.valueOf(role))) {
            return true;
        }
        return "MAINTENANCE_STAFF".equalsIgnoreCase((String) session.getAttribute("staffRole"));
    }

    /**
     * Sinh và cung cấp mã CSRF Token cho phiên làm việc hiện tại, đẩy vào Request để đưa vào Form ẩn (Hidden Field).
     * Áp dụng mẫu Synchronizer Token Pattern để bảo vệ toàn bộ Form POST chống tấn công CSRF.
     */
    public static void provideCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            throw new BusinessException("M6-003", "Phiên làm việc đã hết hạn", 403);
        }
        // Kiểm tra xem trong Session đã có sẵn Token chưa; nếu chưa có thì mới sinh mã mới
        String token = (String) session.getAttribute(CSRF_ATTRIBUTE);
        if (token == null) {
            // Sinh 32 byte ngẫu nhiên an toàn mã hóa
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            // Mã hóa thành chuỗi Base64 URL-Safe không có dấu đệm để an toàn khi nhúng HTML
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(CSRF_ATTRIBUTE, token);
        }
        // Đặt token vào attribute để các trang JSP lấy ra gán vào form: <input type="hidden" name="_csrf" value="${_csrf}">
        request.setAttribute("_csrf", token);
    }

    /**
     * Kiểm tra tính hợp lệ của mã CSRF Token gửi kèm trong Form POST.
     * Sử dụng MessageDigest.isEqual để so sánh theo thời gian hằng số (Constant-time Comparison),
     * triệt tiêu hoàn toàn lỗ hổng Timing Attack (tấn công kênh phụ dựa trên thời gian thực thi).
     */
    public static void requireCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(CSRF_ATTRIBUTE);
        String supplied = request.getParameter("_csrf");
        
        // Nếu không có token hoặc token không khớp -> Ném lỗi từ chối truy cập 403
        if (expected == null || supplied == null || !MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                supplied.getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException("M6-003", "Yêu cầu không hợp lệ", 403);
        }
    }

    /**
     * Chuyển đổi và xác thực tham số đầu vào phải là số nguyên DƯƠNG (> 0).
     * Thường dùng cho các trường ID: villaId, taskId, reportId.
     */
    public static int positiveInt(String value, String field) {
        int parsed = nonNegativeInt(value, field);
        if (parsed > 0) {
            return parsed;
        }
        throw new BusinessException("M6-001", "Dữ liệu không hợp lệ: " + field, 400);
    }

    /**
     * Chuyển đổi và xác thực tham số đầu vào phải là số nguyên KHÔNG ÂM (>= 0).
     * Thường dùng cho số lượng hàng hóa minibar hoặc đồ giặt là (cho phép = 0).
     */
    public static int nonNegativeInt(String value, String field) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed >= 0) {
                return parsed;
            }
        } catch (NumberFormatException exception) {
            throw new BusinessException("M6-001", "Dữ liệu không hợp lệ: " + field, 400);
        }
        throw new BusinessException("M6-001", "Dữ liệu không hợp lệ: " + field, 400);
    }

    /** Chuyển đổi chuỗi thành Enum loại dịch vụ giặt là (Giặt sấy, Giặt khô, Là hơi) */
    public static LaundryServiceType laundryServiceType(String value) {
        for (LaundryServiceType item : LaundryServiceType.values()) {
            if (matches(value, item.name(), item.toDbValue())) {
                return item;
            }
        }
        throw invalidEnum("serviceType");
    }

    /** Chuyển đổi chuỗi thành Enum thời gian giao đồ giặt (Tiêu chuẩn 24h hoặc Hỏa tốc 4h) */
    public static LaundryTurnaround laundryTurnaround(String value) {
        for (LaundryTurnaround item : LaundryTurnaround.values()) {
            if (matches(value, item.name(), item.toDbValue())) {
                return item;
            }
        }
        throw invalidEnum("turnaround");
    }

    /** Chuyển đổi chuỗi thành Enum trạng thái phiếu giặt là (Đang xử lý, Đã giao khách) */
    public static LaundryStatus laundryStatus(String value) {
        for (LaundryStatus item : LaundryStatus.values()) {
            if (matches(value, item.name(), item.toDbValue())) {
                return item;
            }
        }
        throw invalidEnum("status");
    }

    /** Chuyển đổi chuỗi thành Enum loại trang phục (Áo sơ mi, Quần tây, Váy đầm, Áo khoác...) */
    public static GarmentCategory garmentCategory(String value) {
        for (GarmentCategory item : GarmentCategory.values()) {
            if (matches(value, item.name(), item.toDbValue())) {
                return item;
            }
        }
        throw invalidEnum("category");
    }

    /**
     * Xử lý hiển thị thông báo lỗi nghiệp vụ chuyên nghiệp và thân thiện với người dùng.
     * Thiết lập đúng mã trạng thái HTTP (400, 403, 404, 500) và điều hướng sang trang error.jsp.
     */
    public static void renderError(HttpServletRequest request,
            HttpServletResponse response, BusinessException exception)
            throws ServletException, IOException {
        response.setStatus(exception.getHttpStatusCode());
        request.setAttribute("errorCode", exception.getErrorCode());
        request.setAttribute("errorMessage", exception.getMessage());
        request.getRequestDispatcher("/views/housekeeping/error.jsp").forward(request, response);
    }

    /** Phân tích và chuyển đổi Role người dùng từ Session về Enum RoleName chuẩn */
    private static RoleName parseRole(Object value) {
        if (value instanceof RoleName) {
            return (RoleName) value;
        }
        if (value instanceof String) {
            for (RoleName role : RoleName.values()) {
                if (role.name().equalsIgnoreCase((String) value)
                        || role.getDbName().equalsIgnoreCase((String) value)) {
                    return role;
                }
            }
        }
        return null;
    }

    /** Kiểm tra so khớp chuỗi không phân biệt hoa thường giữa giá trị truyền vào và tên/mã Enum */
    private static boolean matches(String value, String name, String dbValue) {
        return value != null && (name.equalsIgnoreCase(value) || dbValue.equalsIgnoreCase(value));
    }

    /** Ném ngoại lệ khi giá trị Enum gửi từ Client không hợp lệ */
    private static BusinessException invalidEnum(String field) {
        return new BusinessException("M6-001", "Dữ liệu không hợp lệ: " + field, 400);
    }
}
