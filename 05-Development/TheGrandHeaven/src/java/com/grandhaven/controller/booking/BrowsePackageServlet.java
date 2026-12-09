package com.grandhaven.controller.booking;

import com.grandhaven.dto.response.PackageDetailResponse;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.RetreatPackageService;
import com.grandhaven.service.VillaService;
import com.grandhaven.service.impl.VillaServiceImpl;
import com.grandhaven.service.impl.RetreatPackageServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC06 — Điều phối việc duyệt danh sách gói retreat và xem chi tiết gói đang được bán.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC06
 * <p>BR: Data BR #8 — giới hạn sức chứa theo cấu hình loại villa
 *
 * <p>Luồng xử lý: nhận bộ lọc từ URL, gọi Service truy vấn gói/loại villa đang hoạt động,
 * đưa dữ liệu vào request rồi chuyển tiếp sang trang danh sách hoặc trang chi tiết.
 * @author Student 2
 */
@WebServlet(name = "BrowsePackageServlet",
        urlPatterns = {"/packages", "/packages/detail", "/experiences"})
public class BrowsePackageServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(BrowsePackageServlet.class.getName());

    private RetreatPackageService packageService;
    private final VillaService villaService = new VillaServiceImpl();

    @Override
    public void init() throws ServletException {
        // Khởi tạo Service một lần theo vòng đời Servlet để các request dùng chung cổng nghiệp vụ.
        packageService = new RetreatPackageServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Tách URL chi tiết khỏi trang danh sách để mỗi màn hình chỉ tải dữ liệu cần hiển thị.
            if ("/packages/detail".equals(request.getServletPath())) {
                showPackageDetail(request, response);
                return;
            }

            // Đọc bộ lọc tùy chọn; Service chịu trách nhiệm chuẩn hóa và kiểm tra giá trị tìm kiếm.
            String goal = request.getParameter("goal");
            String keyword = request.getParameter("keyword");
            Integer villaCategoryId = parseVilla(request.getParameter("villa"));
            // Service lọc retreat_package theo package_goal và package_villa_rate, chỉ trả về gói đang hoạt động.
            List<RetreatPackage> packages =
                    packageService.searchActivePackages(goal, keyword, villaCategoryId);
            // Các danh mục lọc và tên villa áp dụng được lấy từ dữ liệu DB để giao diện khớp các gói thực bán.
            request.setAttribute("goals", packageService.getActiveGoalCategories());
            request.setAttribute("villas", villaService.getActiveCategories());
            request.setAttribute("packageVillas", packageService.getPackageVillaNames());
            request.setAttribute("selectedVilla", villaCategoryId);
            request.setAttribute("packages", packages);
            request.setAttribute("selectedGoal", goal);
            request.setAttribute("keyword", keyword);
            request.getRequestDispatcher("/views/booking/packages.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC06: Could not load booking catalog", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("error",
                    "The retreat catalog is temporarily unavailable. Please try again later.");
            String view = "/packages/detail".equals(request.getServletPath())
                    ? "/views/booking/booking-error.jsp"
                    : "/views/booking/packages.jsp";
            request.getRequestDispatcher(view)
                    .forward(request, response);
        } catch (BusinessException e) {
            response.setStatus(e.getHttpStatusCode());
            request.setAttribute("error", e.getMessage());
            request.setAttribute("packages", List.of());
            request.getRequestDispatcher("/views/booking/packages.jsp")
                    .forward(request, response);
        }
    }

    /**
     * Nạp gói theo ID, chuẩn bị một số gói gợi ý trong cùng bộ sưu tập và hiển thị trang chi tiết.
     * ID không hợp lệ hoặc gói không còn tồn tại được trả về bằng mã HTTP tương ứng.
     */
    private void showPackageDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        int packageId;
        try {
            packageId = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid package id.");
            return;
        }
        if (packageId < 1) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid package id.");
            return;
        }

        PackageDetailResponse detail = packageService.getPackageDetail(packageId);
        if (detail == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Package not found.");
            return;
        }
        // DTO detail đã ghép retreat_package, package_villa_rate và thông tin villa; JSP chỉ trình bày kết quả.
        request.setAttribute("detail", detail);
        request.setAttribute("retreatPackage", detail.getPkg());
        // Tải các gói khác cùng bộ sưu tập để hiển thị trong sidebar "Offer for you".
        List<RetreatPackage> others = new java.util.ArrayList<>();
        for (RetreatPackage other : packageService.getActivePackages()) {
            if (other.getPackageId() != packageId && others.size() < 4) {
                others.add(other);
            }
        }
        request.setAttribute("otherPackages", others);
        request.getRequestDispatcher("/views/booking/package-detail.jsp")
                .forward(request, response);
    }

    /** Đọc bộ lọc loại villa tùy chọn; trả về null nếu tham số không có hoặc không phải ID dương. */
    private static Integer parseVilla(String raw) {
        // Bộ lọc không hợp lệ được coi là không chọn villa; Service/DAO vẫn dùng PreparedStatement khi truy vấn.
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int id = Integer.parseInt(raw.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
