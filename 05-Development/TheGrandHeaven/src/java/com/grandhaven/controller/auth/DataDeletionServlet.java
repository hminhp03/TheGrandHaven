package com.grandhaven.controller.auth;

import com.grandhaven.service.DataDeletionService;
import com.grandhaven.service.impl.DataDeletionServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC05 — Xử lý yêu cầu xóa dữ liệu.
 *
 * Layer: Controller
 * Module: 1
 * UC: UC05
 * BR: BR-05
 * @author TheGrandHaven Team
 */
@WebServlet("/health/delete")
public class DataDeletionServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(DataDeletionServlet.class.getName());

    private final DataDeletionService dataDeletionService = new DataDeletionServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        int accountId = (int) session.getAttribute("accountId");
        Object gIdObj = session.getAttribute("guestProfileId");
        int guestProfileId = 0;
        if (gIdObj instanceof Integer) {
            guestProfileId = (Integer) gIdObj;
        } else {
            try {
                guestProfileId = dataDeletionService.findGuestProfileId(accountId);
                if (guestProfileId > 0) {
                    session.setAttribute("guestProfileId", guestProfileId);
                }
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "UC05: could not look up the guest profile for the deletion page", ex);
            }
        }

        // Bấm xoá từ trang sửa hồ sơ: mọi lỗi quay lại đúng gói đang xem (giữ nguyên "chính tôi"), không nhảy sang gói / khách đầu tiên
        boolean fromEdit = "edit".equals(request.getParameter("returnTo"));
        String back = fromEdit ? editUrl(request) : "/health/profile";

        if (guestProfileId <= 0) {
            if (fromEdit) {
                response.sendRedirect(request.getContextPath() + back + "hcErr=hc.err.selfFailed");
                return;
            }
            request.setAttribute("error", "Không tìm thấy hồ sơ khách hàng tương ứng để thực hiện xóa.");
            request.getRequestDispatcher("/views/health/health-profile.jsp").forward(request, response);
            return;
        }

        // Cùng thứ tự với xoá hồ sơ của khách đi cùng: xác nhận mật khẩu TRƯỚC, rồi mới chặn vì đang lưu trú.
        // Lỗi quay về đúng trang người dùng vừa bấm (trang sửa hồ sơ hoặc tổng quan) dưới dạng mã hc.err.*.
        try {
            CompanionHealthPage.service(getServletContext()).verifyPassword(accountId, request.getParameter("password"));
        } catch (IllegalArgumentException e) {
            response.sendRedirect(request.getContextPath() + back + (fromEdit ? "" : "?") + "hcErr=" + e.getMessage());
            return;
        } catch (Exception e) {
            throw new ServletException("Cannot verify the password.", e);
        }
        // Chủ tài khoản đang trong kỳ lưu trú thì không được xoá hồ sơ sức khỏe của chính mình (xoá được sau khi check-out)
        if (CompanionHealthPage.selfLocked(getServletContext(), accountId, true)) {
            response.sendRedirect(request.getContextPath() + back + (fromEdit ? "" : "?") + "hcErr=hc.err.selfStay");
            return;
        }

        String confirmedPassword = request.getParameter("password");
        if (confirmedPassword == null || confirmedPassword.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập mật khẩu xác nhận danh tính để xóa dữ liệu.");
            request.getRequestDispatcher("/views/health/health-profile.jsp").forward(request, response);
            return;
        }

        try {
            if (!dataDeletionService.checkDeletionEligibility(guestProfileId)) {
                if (fromEdit) {
                    response.sendRedirect(request.getContextPath() + back + "hcErr=hc.err.selfPending");
                    return;
                }
                request.setAttribute("error", "Không thể xóa dữ liệu: Quý khách hiện có đặt phòng/kỳ nghỉ đang chờ hoặc đang hoạt động (EF05-1).");
                request.getRequestDispatcher("/views/health/health-profile.jsp").forward(request, response);
                return;
            }

            dataDeletionService.permanentDelete(guestProfileId, accountId, confirmedPassword);
            request.setAttribute("message", "Toàn bộ dữ liệu hồ sơ sức khỏe và dị ứng của quý khách đã được xóa vĩnh viễn thành công theo Nghị định 356/2025/NĐ-CP.");
            request.getRequestDispatcher("/views/health/deletion-success.jsp").forward(request, response);

        } catch (IllegalArgumentException | IllegalStateException e) {
            if (fromEdit) {
                response.sendRedirect(request.getContextPath() + back + "hcErr=hc.err.selfFailed");
                return;
            }
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/views/health/health-profile.jsp").forward(request, response);
        } catch (Exception e) {
            if (fromEdit) {
                getServletContext().log("DataDeletionServlet: self deletion failed: " + e, e);
                response.sendRedirect(request.getContextPath() + back + "hcErr=hc.err.selfFailed");
                return;
            }
            request.setAttribute("error", "Lỗi trong quá trình xóa dữ liệu: " + e.getMessage());
            request.getRequestDispatcher("/views/health/health-profile.jsp").forward(request, response);
        }
    }

    private static String editUrl(HttpServletRequest request) {
        String url = "/health/profile/edit?";
        String booking = request.getParameter("bookingId");
        if (booking != null && booking.matches("\\d{1,9}")) {
            url += "bookingId=" + booking + "&";
        }
        return url;
    }
}
