package com.grandhaven.controller.auth;

import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.request.HealthProfileRequest;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.dto.response.HealthProfileResponse;
import com.grandhaven.service.AccountService;
import com.grandhaven.service.AuthService;
import com.grandhaven.service.HealthProfileService;
import com.grandhaven.service.impl.AccountServiceImpl;
import com.grandhaven.service.impl.AuthServiceImpl;
import com.grandhaven.service.impl.HealthProfileServiceImpl;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller tải và chỉnh sửa hồ sơ sức khỏe (UC02).
 *
 * Layer: Controller
 * Module: 1
 * UC: UC02
 * BR: BR-03, BR-04
 * @author TheGrandHaven Team
 */
@WebServlet({"/health/profile", "/health/profile/edit", "/health/profile/delete-item"})
public class HealthProfileServlet extends HttpServlet {

    private final HealthProfileService healthProfileService = new HealthProfileServiceImpl();
    private final AuthService authService = new AuthServiceImpl();
    private final AccountService accountService = new AccountServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String path = request.getServletPath();
        if ("/health/profile/delete-item".equals(path)) {

            response.sendRedirect(request.getContextPath() + "/health/profile/edit");
            return;
        }

        try {
            int accountId = (int) session.getAttribute("accountId");
            int guestProfileId = resolveGuestProfileId(session, accountId);

            String roleStr = (String) session.getAttribute("role");
            RoleName role = RoleName.fromString(roleStr);

            List<HealthProfileResponse> profiles = healthProfileService.getProfileForRole(guestProfileId, role);
            request.setAttribute("profiles", profiles);


            List<HealthProfileResponse> physicalList = new ArrayList<>();
            List<HealthProfileResponse> dietaryList = new ArrayList<>();
            List<HealthProfileResponse> allergyList = new ArrayList<>();

            for (HealthProfileResponse p : profiles) {
                String cat = p.getDataCategory();
                if ("PHYSICAL_CONDITION".equalsIgnoreCase(cat) || "PHYSICAL".equalsIgnoreCase(cat)) {
                    physicalList.add(p);
                } else if ("DIETARY_PREFERENCE".equalsIgnoreCase(cat) || "DIET".equalsIgnoreCase(cat) || "PREFERENCE".equalsIgnoreCase(cat)) {
                    dietaryList.add(p);
                } else if ("FOOD_ALLERGY".equalsIgnoreCase(cat) || "ALLERGY".equalsIgnoreCase(cat) || "FOOD".equalsIgnoreCase(cat)) {
                    allergyList.add(p);
                }
            }

            request.setAttribute("physicalList", physicalList);
            request.setAttribute("dietaryList", dietaryList);
            request.setAttribute("allergyList", allergyList);


            AccountResponse account = accountService.getAccountDetails(accountId);
            request.setAttribute("account", account);

            if ("/health/profile/edit".equals(path) || "edit".equals(request.getParameter("mode"))) {
                // Chọn gói → chọn khách đi cùng (bổ sung cho trang; hồ sơ của chính mình giữ nguyên)
                try {
                    CompanionHealthPage.populate(request, session, getServletContext(), accountId, guestProfileId, account);
                    request.getRequestDispatcher("/views/health/health-profile-edit.jsp").forward(request, response);
                } finally {
                    // Chuỗi ${L[...]} được đọc khi JSP hiển thị nên chỉ bỏ ngôn ngữ của luồng sau khi forward xong
                    SpaI18n.clear();
                }
            } else {
                // Hồ sơ đã khai hộ cho khách đi cùng (tên + gói lưu trú + dữ liệu theo nhóm)
                CompanionHealthPage.populateOverview(request, getServletContext(), accountId, guestProfileId);
                request.getRequestDispatcher("/views/health/health-profile.jsp").forward(request, response);
            }

        } catch (Exception e) {
            request.setAttribute("error", "Lỗi tải dữ liệu sức khỏe: " + e.getMessage());
            request.getRequestDispatcher("/views/health/health-profile.jsp").forward(request, response);
        }
    }

    @Override
    // Đọc hiểu: Nhận dữ liệu sức khỏe và lựa chọn đồng ý của khách rồi chuyển cho dịch vụ lưu hồ sơ.
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String path = request.getServletPath();
        int accountId = (int) session.getAttribute("accountId");
        int guestProfileId = resolveGuestProfileId(session, accountId);

        if ("/health/profile/delete-item".equals(path)) {
            try {
                int itemId = Integer.parseInt(request.getParameter("itemId"));
                healthProfileService.deleteProfileItem(itemId, guestProfileId);
                response.sendRedirect(request.getContextPath() + "/health/profile/edit?message=deleted");
            } catch (Exception e) {
                response.sendRedirect(request.getContextPath() + "/health/profile/edit?error=" + e.getMessage());
            }
            return;
        }


        String isBatch = request.getParameter("isBatch");
        boolean consent = "on".equals(request.getParameter("consentGiven")) || "true".equals(request.getParameter("consentGiven"));

        if (!consent) {
            request.setAttribute("error", "Bạn phải tích chọn ô đồng ý rõ ràng để lưu trữ thông tin sức khỏe theo Nghị định 356/2025/NĐ-CP.");
            doGet(request, response);
            return;
        }

        try {
            if ("true".equalsIgnoreCase(isBatch)) {
                List<HealthProfileRequest> batchRequests = new ArrayList<>();


                String physCondition = request.getParameter("physicalCondition");
                if (physCondition != null && !physCondition.trim().isEmpty()) {
                    HealthProfileRequest req = new HealthProfileRequest();
                    req.setGuestProfileId(guestProfileId);
                    req.setDataCategory("PHYSICAL_CONDITION");
                    req.setConditionName(physCondition.trim());
                    req.setSeverity(request.getParameter("physicalSeverity"));
                    req.setConditionNotes(request.getParameter("physicalNotes"));
                    batchRequests.add(req);
                }


                String[] selectedDiets = request.getParameterValues("selectedDiets");
                String dietNotes = request.getParameter("dietaryNotes");
                if (selectedDiets != null) {
                    for (String diet : selectedDiets) {
                        if (!diet.trim().isEmpty()) {
                            HealthProfileRequest req = new HealthProfileRequest();
                            req.setGuestProfileId(guestProfileId);
                            req.setDataCategory("DIETARY_PREFERENCE");
                            req.setConditionName(diet.trim());
                            req.setConditionNotes(dietNotes != null ? dietNotes : "");
                            batchRequests.add(req);
                        }
                    }
                } else if (dietNotes != null && !dietNotes.trim().isEmpty()) {
                    HealthProfileRequest req = new HealthProfileRequest();
                    req.setGuestProfileId(guestProfileId);
                    req.setDataCategory("DIETARY_PREFERENCE");
                    req.setConditionName("Dietary Preference");
                    req.setConditionNotes(dietNotes);
                    batchRequests.add(req);
                }


                String[] selectedAllergies = request.getParameterValues("selectedAllergies");
                String allergyNotes = request.getParameter("allergyNotes");
                if (selectedAllergies != null) {
                    for (String allergyEntry : selectedAllergies) {

                        String[] parts = allergyEntry.split(":");
                        String name = parts[0].trim();
                        String sev = (parts.length > 1) ? parts[1].trim() : "Moderate";
                        HealthProfileRequest req = new HealthProfileRequest();
                        req.setGuestProfileId(guestProfileId);
                        req.setDataCategory("FOOD_ALLERGY");
                        req.setConditionName(name);
                        req.setSeverity(sev);
                        req.setConditionNotes(allergyNotes != null ? allergyNotes : "");
                        batchRequests.add(req);
                    }
                } else if (allergyNotes != null && !allergyNotes.trim().isEmpty()) {
                    HealthProfileRequest req = new HealthProfileRequest();
                    req.setGuestProfileId(guestProfileId);
                    req.setDataCategory("FOOD_ALLERGY");
                    req.setConditionName("Food Allergy");
                    req.setSeverity(request.getParameter("allergySeverity"));
                    req.setConditionNotes(allergyNotes);
                    batchRequests.add(req);
                }

                healthProfileService.saveBatchProfiles(guestProfileId, batchRequests, consent, request.getRemoteAddr());
            } else {

                HealthProfileRequest hpRequest = new HealthProfileRequest();
                hpRequest.setGuestProfileId(guestProfileId);
                hpRequest.setDataCategory(request.getParameter("dataCategory"));
                hpRequest.setConditionName(request.getParameter("conditionName"));
                hpRequest.setSeverity(request.getParameter("severity"));
                hpRequest.setConditionNotes(request.getParameter("conditionNotes"));
                hpRequest.setConsentGiven(consent);
                hpRequest.setIpAddress(request.getRemoteAddr());

                healthProfileService.saveProfile(hpRequest);
            }

            response.sendRedirect(request.getContextPath() + "/health/profile?message=saved");

        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            doGet(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Lỗi lưu dữ liệu sức khỏe: " + e.getMessage());
            doGet(request, response);
        }
    }

    private int resolveGuestProfileId(HttpSession session, int accountId) {
        Object gId = session.getAttribute("guestProfileId");
        if (gId != null && (int) gId > 0) {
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
}
