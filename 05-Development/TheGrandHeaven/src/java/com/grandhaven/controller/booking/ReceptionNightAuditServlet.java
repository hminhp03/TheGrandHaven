package com.grandhaven.controller.booking;

import com.grandhaven.dto.response.NightAuditResult;
import com.grandhaven.service.impl.HousekeepingJobRuntime;
import com.grandhaven.util.HousekeepingPolicy;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lets Receptionist or Admin run the idempotent Module 6 Night Audit from the villa board.
 * Layer: Controller
 * Module: 6
 * UC: Data BR #12
 * BR: Data BR #12
 * @author The Grand Haven Team
 */
@WebServlet(urlPatterns = {"/reception/night-audit"})
public class ReceptionNightAuditServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ReceptionNightAuditServlet.class.getName());
    private static final String RUNTIME_ATTRIBUTE = "housekeepingJobRuntime";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        try {
            Object runtimeValue = getServletContext().getAttribute(RUNTIME_ATTRIBUTE);
            Object policyValue = getServletContext().getAttribute("housekeepingPolicy");
            if (!(runtimeValue instanceof HousekeepingJobRuntime)
                    || !(policyValue instanceof HousekeepingPolicy)) {
                throw new IllegalStateException("Housekeeping runtime is unavailable");
            }

            HousekeepingPolicy policy = (HousekeepingPolicy) policyValue;
            LocalDate businessDate = LocalDate.now(policy.zone());
            NightAuditResult result = ((HousekeepingJobRuntime) runtimeValue)
                    .triggerNightAudit(businessDate, true);
            flash(session, "ok", "Night Audit completed for " + businessDate + ": "
                    + result.getVillasMarked() + " occupied villa(s) marked Dirty; "
                    + result.getPendingTasksCreated() + " cleaning task(s) sent to Housekeeping.");
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Module 6 Night Audit could not be triggered by Reception", exception);
            flash(session, "error", "Night Audit could not run. Check that the housekeeping job and database are available.");
        }
        response.sendRedirect(request.getContextPath() + "/reception/villas"
                + ("admin".equals(request.getParameter("embed")) ? "?embed=admin" : ""));
    }

    private static void flash(HttpSession session, String kind, String message) {
        if (session != null) {
            session.setAttribute("flashKind", kind);
            session.setAttribute("flashMessage", message);
        }
    }
}
