package com.grandhaven.controller.auth;

import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.request.CompanionHealthForm;
import com.grandhaven.service.AuthService;
import com.grandhaven.service.CompanionHealthService;
import com.grandhaven.service.impl.AuthServiceImpl;
import com.grandhaven.spa.support.SpaCsrf;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Xử lý lưu / xoá hồ sơ sức khỏe của khách đi cùng. Giao diện nằm ngay trang nhập hồ sơ
 * ({@code /health/profile/edit}: chọn gói → chọn khách → nhập); servlet này nhận form của trang đó khi đã chọn một khách
 * đi cùng rồi chuyển về trang với thông báo:
 * <ul>
 *   <li>{@code POST /health/companions} — lưu (cùng tên field với form của {@link HealthProfileServlet});</li>
 *   <li>{@code POST /health/companions/delete-item} — xoá một dòng đã khai hộ;</li>
 *   <li>{@code POST /health/companions/delete-guest} — xoá toàn bộ hồ sơ đã khai hộ cho một khách (cần mật khẩu);</li>
 *   <li>{@code POST /health/companions/delete} — xoá hồ sơ nhập hộ của một gói đã kết thúc (UC05);</li>
 *   <li>{@code GET /health/companions} — đường dẫn cũ, chuyển sang trang nhập hồ sơ.</li>
 * </ul>
 * Luồng hồ sơ của chính người đặt ({@link HealthProfileServlet}) không bị đổi.
 *
 * <p>Layer: Controller
 * <p>Module: 1
 * <p>UC: UC02, UC05
 * <p>BR: BR-03, BR-04
 *
 * @author TheGrandHaven Team
 */
@WebServlet({"/health/companions", "/health/companions/delete", "/health/companions/delete-item",
        "/health/companions/delete-guest"})
public class CompanionHealthServlet extends HttpServlet {

    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (guestSession(request, response) == null) {
            return;
        }
        String message = request.getParameter("message");
        response.sendRedirect(editUrl(request.getContextPath(), CompanionHealthPage.parseId(request.getParameter("bookingId")),
                CompanionHealthPage.parseId(request.getParameter("declarationId")),
                "saved".equals(message) || "deleted".equals(message) ? message : null, null));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = guestSession(request, response);
        if (session == null) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        if (!SpaCsrf.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        int accountId = (int) session.getAttribute("accountId");
        int guestProfileId = guestProfileId(session, accountId);
        Integer bookingId = CompanionHealthPage.parseId(request.getParameter("bookingId"));
        Integer declarationId = CompanionHealthPage.parseId(request.getParameter("declarationId"));
        String path = request.getServletPath();
        String ctx = request.getContextPath();
        boolean overview = "overview".equals(request.getParameter("returnTo"));
        CompanionHealthService service = CompanionHealthPage.service(getServletContext());
        try {
            if (bookingId == null) {
                throw new IllegalArgumentException("hc.err.notAllowed");
            }
            if ("/health/companions/delete".equals(path)) {
                service.deleteBookingData(accountId, bookingId, request.getParameter("password"), request.getRemoteAddr());
                response.sendRedirect(editUrl(ctx, null, null, "deleted", null));
                return;
            }
            if ("/health/companions/delete-guest".equals(path)) {
                if (declarationId == null) {
                    throw new IllegalArgumentException("hc.err.notAllowed");
                }
                service.deleteGuestData(accountId, guestProfileId, bookingId, declarationId,
                        request.getParameter("password"), request.getRemoteAddr());
                // Xoá từ hộp thoại của trang tổng quan thì quay về trang tổng quan
                response.sendRedirect(overview
                        ? overviewUrl(ctx, "guestDeleted", null)
                        : editUrl(ctx, bookingId, declarationId, "guestDeleted", null));
                return;
            }
            Integer itemId = CompanionHealthPage.parseId(request.getParameter("itemId"));
            if (declarationId == null || ("/health/companions/delete-item".equals(path) && itemId == null)) {
                throw new IllegalArgumentException("hc.err.notAllowed");
            }
            if ("/health/companions/delete-item".equals(path)) {
                service.deleteItem(accountId, guestProfileId, bookingId, declarationId, itemId);
                response.sendRedirect(editUrl(ctx, bookingId, declarationId, "itemDeleted", null));
            } else {
                service.save(accountId, guestProfileId, bookingId, declarationId, readForm(request));
                response.sendRedirect(editUrl(ctx, bookingId, declarationId, "saved", null));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Mã lỗi hc.err.* của Service; trang nhập hồ sơ dịch ra đúng ngôn ngữ đang chọn
            boolean toPackageDelete = "/health/companions/delete".equals(path);
            if (overview && "/health/companions/delete-guest".equals(path)) {
                response.sendRedirect(overviewUrl(ctx, null, e.getMessage()));
                return;
            }
            response.sendRedirect(editUrl(ctx, toPackageDelete ? null : bookingId, toPackageDelete ? null : declarationId,
                    null, e.getMessage()));
        } catch (Exception e) {
            throw new ServletException("Companion health profile is unavailable.", e);
        }
    }

    private static String overviewUrl(String ctx, String message, String error) {
        StringBuilder url = new StringBuilder(ctx).append("/health/profile");
        String sep = "?";
        if (message != null) {
            url.append(sep).append("hcMsg=").append(URLEncoder.encode(message, StandardCharsets.UTF_8));
            sep = "&";
        }
        if (error != null) {
            url.append(sep).append("hcErr=").append(URLEncoder.encode(error, StandardCharsets.UTF_8));
        }
        return url.toString();
    }

    private static String editUrl(String ctx, Integer bookingId, Integer declarationId, String message, String error) {
        StringBuilder url = new StringBuilder(ctx).append("/health/profile/edit");
        String sep = "?";
        if (bookingId != null) {
            url.append(sep).append("bookingId=").append(bookingId);
            sep = "&";
            if (declarationId != null) {
                url.append(sep).append("declarationId=").append(declarationId);
            }
        }
        if (message != null) {
            url.append(sep).append("hcMsg=").append(URLEncoder.encode(message, StandardCharsets.UTF_8));
            sep = "&";
        }
        if (error != null) {
            url.append(sep).append("hcErr=").append(URLEncoder.encode(error, StandardCharsets.UTF_8));
        }
        return url.toString();
    }

    private static CompanionHealthForm readForm(HttpServletRequest request) {
        CompanionHealthForm form = new CompanionHealthForm();
        form.setPhysicalCondition(text(request, "physicalCondition"));
        form.setPhysicalSeverity(text(request, "physicalSeverity"));
        form.setPhysicalNotes(text(request, "physicalNotes"));
        form.setDiets(values(request, "selectedDiets"));
        form.setDietNotes(text(request, "dietaryNotes"));
        form.setAllergies(values(request, "selectedAllergies"));
        form.setAllergyNotes(text(request, "allergyNotes"));
        form.setAllergySeverity(text(request, "allergySeverity"));
        form.setDeclarantName(text(request, "declarantName"));
        String consent = request.getParameter("consentGiven");
        form.setConfirmed("on".equals(consent) || "true".equals(consent));
        String spa = request.getParameter("consentSpa");
        form.setShareWithSpa("on".equals(spa) || "true".equals(spa));
        form.setIpAddress(request.getRemoteAddr());
        return form;
    }

    private static String text(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value;
    }

    private static List<String> values(HttpServletRequest request, String name) {
        String[] raw = request.getParameterValues(name);
        return raw == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(raw));
    }

    private HttpSession guestSession(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return null;
        }
        if (RoleName.fromString((String) session.getAttribute("role")) != RoleName.GUEST) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return session;
    }

    private int guestProfileId(HttpSession session, int accountId) {
        Object stored = session.getAttribute("guestProfileId");
        if (stored != null && (int) stored > 0) {
            return (int) stored;
        }
        try {
            int ensured = authService.ensureGuestProfile(accountId);
            session.setAttribute("guestProfileId", ensured);
            return ensured;
        } catch (Exception e) {
            return accountId;
        }
    }
}
