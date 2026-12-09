package com.grandhaven.controller.spa;

import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.dto.response.SpaBookingPageResponse;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaAuth;
import com.grandhaven.spa.support.SpaCurrentUser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * SpaCatalogServlet — màn hình công khai "Spa Service" → "Spa Service Details" (Screen Flow, nhánh Public).
 *
 * <p>Danh sách và chi tiết liệu trình chỉ hiện với khách đã check-in và với nhân viên (Therapist / Receptionist /
 * Manager, kể cả Admin nhúng {@code embed=admin}). Chưa đăng nhập hoặc khách chưa có phòng Checked-In thì cả
 * {@code /spa-services} lẫn {@code /spa-services/detail} đều trả trang khoá (thuộc tính {@code catalogLocked}) với thông báo,
 * không nạp dữ liệu liệu trình nào vào request. Nút "Đặt lịch" dẫn tới {@code /spa/schedule} (yêu cầu đăng nhập và đã check-in).
 * Khách đang lưu trú được đánh dấu các liệu trình còn buổi miễn phí trong gói của phòng (tập {@code includedServiceIds}:
 * dòng xanh ở danh sách, ghi chú "đang còn buổi miễn phí" cạnh giá ở trang chi tiết) và thẻ
 * "Buổi trong gói của phòng" (thuộc tính {@code spaCredit}) ở đầu trang danh sách;
 * chưa đăng nhập, không phải khách hoặc chưa check-in thì tập rỗng và trang hiển thị như cũ.
 * Tài khoản có từ hai phòng Checked-In mà chưa chọn phòng (thiếu tham số {@code stay}) → chuyển sang màn chọn phòng
 * {@code /spa/stays} rồi quay lại đây trên phòng đã chọn; thẻ credit và dấu xanh khi đó tính theo phòng ấy.
 * Đặt ngoài {@code /spa/} để mọi URL dưới {@code /spa/} đều bắt buộc đăng nhập (L20).
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      Không có (Screen Flow: Spa Service, Spa Service Details)
 * <p>BR:      Không có
 * <p>Actor:   Guest (đã check-in), Therapist, Receptionist, Manager
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SpaCatalogServlet] → SpaCatalogService.listServices() / getService()
 *           → SpaServiceDao.findAllActive() / findActiveById() → DB (spa_service)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] S2 danh sách + S3 chi tiết liệu trình: một servlet, 2 URL, phân biệt bằng getServletPath().
// Bấm thẻ liệu trình = link GET /spa-services/detail?id=... -> getService(id) -> forward spa-service-detail.jsp.
@WebServlet(urlPatterns = {"/spa-services", "/spa-services/detail"})
public class SpaCatalogServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: một servlet cho 2 trang: danh sách (/spa-services) và chi tiết (/spa-services/detail?id=).
    // Bước 1: biết ai đang xem và phòng nào (khách nhiều phòng chưa chọn -> sang chọn phòng). Bước 2: chưa đăng nhập hoặc
    // khách chưa check-in -> khoá danh mục, chỉ hiện nút đăng nhập. Bước 3: lấy dữ liệu, đánh dấu liệu trình nào còn trong gói,
    // rồi forward đúng JSP.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        req.setCharacterEncoding("UTF-8");
        // Trang công khai: đọc người dùng (nếu đã đăng nhập) chỉ để hiển thị header, không chặn truy cập
        // [GIẢI THÍCH] Đọc người dùng từ session (có thể null = chưa đăng nhập). Trang này không đi qua SpaAccessFilter nên tự kiểm.
        SpaCurrentUser currentUser = SpaAuth.current(req, components.accountService());
        req.setAttribute(SpaAuth.REQUEST_USER, currentUser);
        req.setAttribute("spaDevLogin", components.isDevLoginEnabled());
        // Danh sách và chi tiết cần biết liệu trình nào còn buổi trong gói (gợi ý xanh / ghi chú cạnh giá); danh sách còn
        // hiện thẻ "Buổi trong gói của phòng" nên giữ cả trang đặt lịch của khách (null nếu chưa đăng nhập / chưa check-in)
        // [GIẢI THÍCH] isDetail = true -> trang chi tiết (S3), false -> trang danh sách (S2).
        boolean isDetail = "/spa-services/detail".equals(req.getServletPath());
        SpaBookingPageResponse stay;
        try {
            stay = stayPage(components, currentUser, SpaServletSupport.stayParam(req));
        } catch (StayChoiceRequired e) {
            // Nhiều phòng mà chưa chọn: chọn phòng trước, xong quay lại đúng trang này
            resp.sendRedirect(isDetail
                    ? SpaServletSupport.stayChoiceUrl(req, "detail", SpaServletSupport.intParam(req, "id"))
                    : SpaServletSupport.stayChoiceUrl(req, "services", null));
            return;
        }
        // [GIẢI THÍCH] Tập id dịch vụ còn buổi trong gói -> JSP gắn nhãn "Included" trên thẻ / cạnh giá.
        req.setAttribute("includedServiceIds", includedServiceIds(stay));
        req.setAttribute("spaCredit", stay);
        // Phòng đang xem (null nếu không phải khách đang lưu trú): các link trong trang giữ tham số stay
        req.setAttribute("spaStayId", stay == null ? null : stay.getRoomBookingId());
        req.setAttribute("spaMultiStay", stay != null && stay.isMultiStay());
        // Chưa đăng nhập hoặc khách chưa check-in: không nạp và không hiện liệu trình nào (cả danh sách lẫn trang chi tiết)
        // [GIẢI THÍCH] Chưa đăng nhập, hoặc khách chưa check-in -> khoá danh mục (Q7): JSP hiện nút đăng nhập thay danh sách.
        if (isCatalogLocked(currentUser, stay)) {
            req.setAttribute("catalogLocked", Boolean.TRUE);
            req.setAttribute("spaLoginUrl", components.loginPath());
            req.getRequestDispatcher("/views/spa/spa-services.jsp").forward(req, resp);
            return;
        }
        try {
            if (isDetail) {
                // [GIẢI THÍCH] Trang chi tiết: lấy liệu trình theo ?id=..., kèm danh sách khác ("others") để gợi ý bên dưới.
                req.setAttribute("item", components.catalog().getService(SpaServletSupport.requiredInt(req, "id")));
                req.setAttribute("others", components.catalog().listServices());
                req.getRequestDispatcher("/views/spa/spa-service-detail.jsp").forward(req, resp);
            } else {
                req.setAttribute("services", components.catalog().listServices());
                req.getRequestDispatcher("/views/spa/spa-services.jsp").forward(req, resp);
            }
        } catch (BusinessException e) {
            // [GIẢI THÍCH] id không tồn tại / lỗi DB -> forward trang lỗi chung với mã M3-xxx và HTTP status tương ứng.
            SpaMessages.forwardError(req, resp, SpaMessages.httpStatus(e.getCode()), e.getCode());
        }
    }

    /**
     * Trang đặt lịch của khách đang lưu trú (số buổi trong gói, liệu trình còn buổi). Chỉ để gợi ý trên trang công khai
     * nên lỗi nào (chưa check-in, lỗi đọc dữ liệu) cũng bỏ qua và trả {@code null} để trang hiển thị như cũ.
     */
    private static SpaBookingPageResponse stayPage(SpaComponents components, SpaCurrentUser user, Integer stayId)
            throws StayChoiceRequired {
        if (user == null || !user.isGuest() || user.getGuestProfileId() == null) {
            return null;
        }
        try {
            return components.guest().getBookingPage(user.getGuestProfileId(), stayId);
        } catch (BusinessException e) {
            if ("M3-019".equals(e.getCode())) {
                throw new StayChoiceRequired();
            }
            // Liên kết cũ trỏ tới phòng đã trả / không phải của khách: bỏ lựa chọn đó, coi như chưa chọn phòng
            return stayId == null ? null : stayPage(components, user, null);
        }
    }

    /**
     * Có phải khoá danh mục liệu trình hay không: chưa đăng nhập, hoặc là khách mà chưa có phòng Checked-In.
     * Nhân viên (Therapist / Receptionist / Manager) luôn xem được danh mục.
     *
     * @param user người dùng hiện tại, {@code null} nếu chưa đăng nhập
     * @param stay trang đặt lịch của phòng đang lưu trú, {@code null} nếu chưa check-in
     * @return {@code true} nếu phải ẩn toàn bộ liệu trình
     */
    static boolean isCatalogLocked(SpaCurrentUser user, SpaBookingPageResponse stay) {
        return user == null || (user.isGuest() && stay == null);
    }

    /** Tài khoản có nhiều phòng Checked-In mà chưa chọn phòng (M3-019) — servlet chuyển sang màn chọn phòng. */
    private static final class StayChoiceRequired extends Exception {
        private static final long serialVersionUID = 1L;
    }

    /**
     * Mã các liệu trình còn đặt được bằng buổi trong gói (còn buổi của phòng và còn buổi của chính dịch vụ), chỉ khi kỳ
     * lưu trú còn ngày đặt được.
     *
     * @param page trang đặt lịch của khách
     * @return tập mã dịch vụ, rỗng nếu kỳ lưu trú đã hết ngày đặt
     */
    static Set<Integer> includedServiceIds(SpaBookingPageResponse page) {
        Set<Integer> ids = new HashSet<>();
        if (page == null || !page.isStayOpen()) {
            return ids;
        }
        for (PaidServiceDto service : page.getPaidServices()) {
            if (service.isIncludedAvailable()) {
                ids.add(service.getSpaServiceId());
            }
        }
        return ids;
    }
}
