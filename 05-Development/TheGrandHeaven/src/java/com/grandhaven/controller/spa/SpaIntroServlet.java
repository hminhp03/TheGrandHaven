package com.grandhaven.controller.spa;

import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaSchedulingPolicy;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * SpaIntroServlet — trang giới thiệu Spa công khai, đích của nút "Spa" trên thanh điều hướng trang chủ.
 *
 * <p>Không cần đăng nhập ({@code SpaAccessFilter} cho riêng đường dẫn {@code /spa} đi qua). Trang giới thiệu
 * triết lý spa, danh sách liệu pháp lấy từ database, giờ mở cửa và các bước đặt lịch; nút "Đặt lịch" dẫn tới
 * {@code /spa/schedule} (yêu cầu đăng nhập và đã check-in). Văn bản cố định đổi EN/VI bằng {@code i18n.js},
 * mô tả liệu pháp có đủ hai ngôn ngữ trong HTML nên đổi ngay không cần tải lại trang.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      Không có (Screen Flow: Spa — trang giới thiệu công khai)
 * <p>BR:      Không có
 * <p>Actor:   Guest (kể cả khách chưa đăng nhập)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SpaIntroServlet] → SpaCatalogService.listServices() → SpaServiceDao.findAllActive() → DB (spa_service)
 *           → /views/pages/spa-intro.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] S1 trang giới thiệu Spa, CÔNG KHAI (SpaAccessFilter cho qua đúng URL /spa). Chỉ đọc -> GET + forward.
@WebServlet("/spa")
public class SpaIntroServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: trang giới thiệu công khai, ai cũng xem được. Lấy giờ mở / đóng cửa từ cấu hình và danh sách liệu trình đang bán;
    // DB lỗi thì vẫn hiện trang, chỉ báo phần danh sách chưa tải được. Chỉ đọc -> GET + forward.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        req.setCharacterEncoding("UTF-8");
        SpaSchedulingPolicy policy = components.policy();
        // [GIẢI THÍCH] Giờ mở cửa lấy từ SpaSchedulingPolicy (cấu hình spa.openTime / spa.closeTime), không viết cứng trong JSP.
        req.setAttribute("spaOpenLabel", policy.openTime().toString());
        req.setAttribute("spaCloseLabel", policy.closeTime().toString());
        try {
            // [GIẢI THÍCH] Gọi Service lấy danh sách liệu trình đang bán (is_active = 1) -> JSP lặp c:forEach để vẽ các thẻ.
            List<PaidServiceDto> services = components.catalog().listServices();
            req.setAttribute("services", services);
        } catch (BusinessException e) {
            // Trang giới thiệu vẫn hiển thị khi database lỗi; chỉ phần danh sách liệu pháp báo tạm thời chưa tải được
            // [GIẢI THÍCH] DB lỗi vẫn hiện trang, chỉ báo phần danh sách chưa tải được.
            req.setAttribute("servicesUnavailable", Boolean.TRUE);
        }
        // [GIẢI THÍCH] forward sang JSP: trình duyệt vẫn ở URL /spa, JSP đọc ${services}, ${spaOpenLabel}, ${spaCloseLabel}.
        req.getRequestDispatcher("/views/pages/spa-intro.jsp").forward(req, resp);
    }
}
