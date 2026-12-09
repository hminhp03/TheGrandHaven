package com.grandhaven.controller.booking;

import com.grandhaven.dto.request.VillaFilter;
import com.grandhaven.dto.request.VillaStatusChangeRequest;
import com.grandhaven.dto.response.BulkResultResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.VillaService;
import com.grandhaven.service.VillaStatusService;
import com.grandhaven.service.impl.VillaServiceImpl;
import com.grandhaven.service.impl.VillaStatusServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC09 — Điều phối bảng trạng thái villa, chi tiết villa và cập nhật trạng thái đơn lẻ/theo lô của lễ tân.
 * {@code AuthFilter} kiểm tra vai trò Receptionist/Admin trước khi Servlet nhận yêu cầu.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC09
 * <p>BR: BR-09, BR-11
 * <p>Actor: Receptionist
 *
 * @author Phan Hải Minh
 */
@WebServlet(urlPatterns = {"/reception/villas", "/reception/villas/status", "/reception/villas/update",
    "/reception/villas/bulk-clean", "/reception/villas/bulk-available"})
public class ManageVillaStatusServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ManageVillaStatusServlet.class.getName());

    private final VillaStatusService villaStatusService = new VillaStatusServiceImpl();
    private final VillaService villaService = new VillaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!"/reception/villas".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("flashMessage") != null) {
            request.setAttribute("flashKind", session.getAttribute("flashKind"));
            request.setAttribute("flashMessage", session.getAttribute("flashMessage"));
            session.removeAttribute("flashKind");
            session.removeAttribute("flashMessage");
        }
        try {
            // Filter từ query string được chuẩn hóa trước; Service chạy vòng đời villa rồi DAO dựng board theo villa/category.
            VillaFilter filter = VillaSearchParams.villaFilter(request, false);
            request.setAttribute("board", villaStatusService.getBoard(filter));
            String selected = request.getParameter("villa");
            if (selected != null && selected.matches("\\d{1,9}")) {
                request.setAttribute("selectedVilla", villaStatusService.getVillaDetail(Integer.parseInt(selected)));
            }
            request.setAttribute("filter", filter);
            request.setAttribute("categoryOptions", villaService.getActiveCategories());
            request.getRequestDispatcher("/views/reception/villa-board.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC09: villa board unavailable", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Villa data is unavailable.");
        }
    }

    @Override
    // Chuyển yêu cầu đổi trạng thái sang Service để áp dụng quy tắc chuyển trạng thái và ghi dữ liệu.
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        int actor = (int) session.getAttribute("accountId");
        try {
            if ("/reception/villas/status".equals(request.getServletPath())) {
                // Đổi riêng một trục trạng thái; request gửi villa_id, tên trục và trạng thái đích.
                villaStatusService.changeStatus(actor, new VillaStatusChangeRequest(
                        Integer.parseInt(request.getParameter("villaId")),
                        request.getParameter("axis"), request.getParameter("to")));
                flash(session, "ok", "Villa status updated.");
            } else if ("/reception/villas/update".equals(request.getServletPath())) {
                // UC09: gom hai lựa chọn trạng thái của cùng một villa trong một thao tác giao diện.
                int villaId = Integer.parseInt(request.getParameter("villaId"));
                String housekeeping = request.getParameter("housekeeping");
                String frontDesk = request.getParameter("frontDesk");
                String currentHousekeeping = request.getParameter("currentHousekeeping");
                boolean changed = false;
                if (frontDesk != null && !frontDesk.isBlank()) {
                    villaStatusService.changeStatus(actor, new VillaStatusChangeRequest(villaId, "FRONT_DESK", frontDesk));
                    changed = true;
                }
                if (housekeeping != null && !housekeeping.isBlank() && !housekeeping.equals(currentHousekeeping)) {
                    villaStatusService.changeStatus(actor, new VillaStatusChangeRequest(villaId, "HOUSEKEEPING", housekeeping));
                    changed = true;
                }
                if (!changed) {
                    throw new BusinessException("M2-001", "Choose a status change first.", 400);
                }
                flash(session, "ok", "Villa status updated.");
            } else if ("/reception/villas/bulk-available".equals(request.getServletPath())) {
                // AF09-1: sau khi dọn xong nhiều villa, yêu cầu Service chuyển các villa đủ điều kiện sang Available.
                List<Integer> ids = selectedVillaIds(request);
                BulkResultResponse result = villaStatusService.bulkMakeAvailable(actor, ids);
                StringBuilder message = new StringBuilder().append(result.getUpdated().size()).append(" villa(s) are now available");
                if (result.getFailed().isEmpty()) {
                    flash(session, "ok", message.append('.').toString());
                } else {
                    message.append("; ").append(result.getFailed().size()).append(" could not be updated: ")
                            .append(String.join(" ", result.getFailureReasons().values()));
                    flash(session, "error", message.toString());
                }
            } else if ("/reception/villas/bulk-clean".equals(request.getServletPath())) {
                // Cập nhật housekeeping_status cho từng villa_id đã chọn; kết quả thành công/thất bại trả về theo danh sách.
                List<Integer> ids = selectedVillaIds(request);
                BulkResultResponse result = villaStatusService.bulkMarkClean(actor, ids);
                flash(session, result.getFailed().isEmpty() ? "ok" : "error",
                        result.getUpdated().size() + " villa(s) marked clean"
                                + (result.getFailed().isEmpty() ? "." : ", "
                                + result.getFailed().size() + " could not be updated."));
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } catch (BusinessException e) {
            flash(session, "error", e.getMessage());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC09: status change failed", e);
            flash(session, "error", "The status could not be changed. Nothing was updated.");
        } catch (NumberFormatException e) {
            flash(session, "error", "Invalid request.");
        }
        response.sendRedirect(boardUrl(request, VillaSearchParams.villaFilter(request, false)));
    }

    private static List<Integer> selectedVillaIds(HttpServletRequest request) {
        // Checkbox lặp tham số villaId; Service vẫn tải lại và xác thực từng villa từ DB trước khi cập nhật.
        List<Integer> ids = new ArrayList<>();
        String[] values = request.getParameterValues("villaId");
        if (values != null) {
            for (String value : values) {
                ids.add(Integer.parseInt(value));
            }
        }
        if (ids.isEmpty()) {
            throw new BusinessException("M2-001", "Select at least one villa.", 400);
        }
        return ids;
    }

    /** Tạo URL đích theo mẫu PRG, giữ lại từ khóa tìm kiếm và bộ lọc lễ tân đang dùng. */
    private static String boardUrl(HttpServletRequest request, VillaFilter filter) {
        StringBuilder url = new StringBuilder(request.getContextPath()).append("/reception/villas");
        char sep = '?';
        sep = append(url, sep, "q", filter.getKeyword());
        sep = append(url, sep, "categoryId", filter.getCategoryId() == null ? null : filter.getCategoryId().toString());
        sep = append(url, sep, "fd", filter.getFrontDeskStatus());
        sep = append(url, sep, "hk", filter.getHousekeepingStatus());
        String villa = request.getParameter("villa");
        sep = append(url, sep, "villa", villa != null && villa.matches("\\d{1,9}") ? villa : null);
        append(url, sep, "embed", "admin".equals(request.getParameter("embed")) ? "admin" : null);
        return url.toString();
    }

    private static char append(StringBuilder url, char sep, String name, String value) {
        if (value == null || value.isBlank()) {
            return sep;
        }
        url.append(sep).append(name).append('=')
                .append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
        return '&';
    }

    private static void flash(HttpSession session, String kind, String message) {
        session.setAttribute("flashKind", kind);
        session.setAttribute("flashMessage", message);
    }
}
