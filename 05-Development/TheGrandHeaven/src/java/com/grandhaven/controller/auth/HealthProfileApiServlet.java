package com.grandhaven.controller.auth;

import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.request.HealthProfileRequest;
import com.grandhaven.dto.response.HealthProfileResponse;
import com.grandhaven.service.AuthService;
import com.grandhaven.service.HealthProfileService;
import com.grandhaven.service.impl.AuthServiceImpl;
import com.grandhaven.service.impl.HealthProfileServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Controller REST xử lý hồ sơ sức khỏe nhạy cảm (UC02).
 *
 * Layer: Controller
 * Module: 1
 * UC: UC02
 * BR: BR-03, BR-04
 * @author TheGrandHaven Team
 */
@WebServlet({"/api/health/profile", "/api/health/summary"})
public class HealthProfileApiServlet extends HttpServlet {

    private final HealthProfileService healthProfileService = new HealthProfileServiceImpl();
    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"status\":\"error\",\"code\":401,\"message\":\"Authentication required. Please log in.\"}");
            return;
        }

        int accountId = (int) session.getAttribute("accountId");
        String roleStr = (String) session.getAttribute("role");
        RoleName role = RoleName.fromString(roleStr);

        // BR-03: Admin có quyền đọc dữ liệu nghiệp vụ của nhân viên. Lễ tân và buồng phòng không có quyền đọc qua đường dẫn này.
        if (role == RoleName.RECEPTIONIST || role == RoleName.HOUSEKEEPER) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print("{\"status\":\"error\",\"code\":403,\"message\":\"BR-03 Data Minimization: Role "
                    + (role != null ? role.getDbName() : "Unknown")
                    + " has no access to sensitive health data.\"}");
            return;
        }

        int targetGuestProfileId;
        String guestIdParam = request.getParameter("guestProfileId");

        if (role == RoleName.GUEST) {
            int ownGuestProfileId = resolveGuestProfileId(session, accountId);
            if (guestIdParam != null && !guestIdParam.trim().isEmpty()) {
                try {
                    int requestedId = Integer.parseInt(guestIdParam.trim());
                    if (requestedId != ownGuestProfileId) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        out.print("{\"status\":\"error\",\"code\":403,\"message\":\"Security check failed: Guests may only access their own health profile.\"}");
                        return;
                    }
                } catch (NumberFormatException e) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print("{\"status\":\"error\",\"code\":400,\"message\":\"Invalid guestProfileId parameter.\"}");
                    return;
                }
            }
            targetGuestProfileId = ownGuestProfileId;
        } else if (role == RoleName.THERAPIST || role == RoleName.CHEF || role == RoleName.ADMIN) {
            if (guestIdParam == null || guestIdParam.trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"status\":\"error\",\"code\":400,\"message\":\"Missing required parameter: guestProfileId\"}");
                return;
            }
            try {
                targetGuestProfileId = Integer.parseInt(guestIdParam.trim());
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"status\":\"error\",\"code\":400,\"message\":\"Invalid guestProfileId format.\"}");
                return;
            }
        } else {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print("{\"status\":\"error\",\"code\":403,\"message\":\"Access denied.\"}");
            return;
        }

        try {
            // BR-03: Đọc hồ sơ theo phạm vi vai trò và ghi nhật ký truy cập.
            List<HealthProfileResponse> profiles = healthProfileService.getProfileForRole(targetGuestProfileId, role, accountId);

            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"status\":\"success\",");
            json.append("\"role\":\"").append(role != null ? role.name() : "GUEST").append("\",");
            json.append("\"guestProfileId\":").append(targetGuestProfileId).append(",");
            json.append("\"recordCount\":").append(profiles.size()).append(",");
            json.append("\"data\":[");

            for (int i = 0; i < profiles.size(); i++) {
                HealthProfileResponse p = profiles.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"healthProfileId\":").append(p.getHealthProfileId()).append(",");
                json.append("\"dataCategory\":").append(escapeJson(p.getDataCategory())).append(",");
                json.append("\"conditionName\":").append(escapeJson(p.getConditionName())).append(",");
                json.append("\"severity\":").append(escapeJson(p.getSeverity())).append(",");
                // BR-03: Chef nhận trường ghi chú dưới dạng null.
                if (p.getConditionNotes() == null) {
                    json.append("\"conditionNotes\":null");
                } else {
                    json.append("\"conditionNotes\":").append(escapeJson(p.getConditionNotes()));
                }
                json.append("}");
            }

            json.append("]}");
            out.print(json.toString());

        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print("{\"status\":\"error\",\"code\":403,\"message\":" + escapeJson(e.getMessage()) + "}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"status\":\"error\",\"code\":500,\"message\":" + escapeJson("Server error: " + e.getMessage()) + "}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print("{\"status\":\"error\",\"code\":401,\"message\":\"Authentication required. Please log in.\"}");
            return;
        }

        int accountId = (int) session.getAttribute("accountId");
        int guestProfileId = resolveGuestProfileId(session, accountId);

        // BR-04: Decree 356/2025/NĐ-CP explicit consent check
        String consentParam = request.getParameter("consentGiven");
        boolean consent = "true".equalsIgnoreCase(consentParam) || "on".equalsIgnoreCase(consentParam);

        if (!consent) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"status\":\"error\",\"code\":400,\"message\":\"Explicit consent required under Decree 356/2025/ND-CP Article 6. 'consentGiven' must be true.\"}");
            return;
        }

        String dataCategory = request.getParameter("dataCategory");
        String conditionName = request.getParameter("conditionName");
        String severity = request.getParameter("severity");
        String conditionNotes = request.getParameter("conditionNotes");

        if (dataCategory == null || dataCategory.trim().isEmpty() || conditionName == null || conditionName.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"status\":\"error\",\"code\":400,\"message\":\"'dataCategory' and 'conditionName' are required.\"}");
            return;
        }

        try {
            HealthProfileRequest req = new HealthProfileRequest();
            req.setGuestProfileId(guestProfileId);
            req.setDataCategory(dataCategory.trim());
            req.setConditionName(conditionName.trim());
            req.setSeverity(severity != null ? severity.trim() : "Moderate");
            req.setConditionNotes(conditionNotes != null ? conditionNotes.trim() : "");
            req.setConsentGiven(true);
            req.setIpAddress(request.getRemoteAddr());

            healthProfileService.saveProfile(req, accountId);

            out.print("{\"status\":\"success\",\"message\":\"Health profile record saved and encrypted successfully.\"}");

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"status\":\"error\",\"code\":400,\"message\":" + escapeJson(e.getMessage()) + "}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"status\":\"error\",\"code\":500,\"message\":" + escapeJson("Error saving profile: " + e.getMessage()) + "}");
        }
    }

    private int resolveGuestProfileId(HttpSession session, int accountId) {
        Object gId = session.getAttribute("guestProfileId");
        if (gId instanceof Integer && (int) gId > 0) {
            return (int) gId;
        }
        try {
            int guestProfileId = authService.ensureGuestProfile(accountId);
            session.setAttribute("guestProfileId", guestProfileId);
            return guestProfileId;
        } catch (Exception e) {
            return accountId;
        }
    }

    private String escapeJson(String str) {
        if (str == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : str.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < ' ') {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append("\"");
        return sb.toString();
    }
}
