package com.grandhaven.checkout;

import com.grandhaven.controller.checkout.ExportReportServlet;
import com.grandhaven.controller.checkout.RevenueDashboardServlet;
import com.grandhaven.dto.response.OccupancyReportResponse;
import com.grandhaven.dto.response.RevenueDashboardResponse;
import com.grandhaven.service.AnalyticsService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller regression checks without a live database.
 * Layer: Test. Module: 5. UC: UC24, UC25. BR: BR-03.
 *
 * @author Module 5 Team
 */
public final class AnalyticsControllerTest {
  private AnalyticsControllerTest() {}

  @SuppressWarnings("unchecked")
  private static <T> T proxy(Class<T> type, InvocationHandler handler) {
    return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
  }

  private static void check(boolean condition) {
    if (!condition) throw new AssertionError("Analytics controller regression failed");
  }

  private static final class Exchange {
    int status = 200;
    int calls;
    boolean failReport;
    final Map<String, Object> attributes = new HashMap<>();
    final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

    void run(boolean revenue, Map<String, String> parameters, String path, boolean denied)
        throws Exception {
      AnalyticsService service = proxy(AnalyticsService.class, (object, method, args) -> {
        calls++;
        if (denied) throw new SecurityException();
        if (failReport) throw new java.sql.SQLException("Synthetic report failure");
        if (method.getName().equals("getRevenueDashboardData")) {
          return new RevenueDashboardResponse();
        }
        if (method.getName().equals("exportReportToXlsx")) return new byte[] {80, 75};
        OccupancyReportResponse report = new OccupancyReportResponse();
        report.setYear((Integer) args[0]);
        report.setMonth((Integer) args[1]);
        return report;
      });
      HttpSession session = proxy(HttpSession.class, (object, method, args) ->
          method.getName().equals("getAttribute") ? 1 : null);
      RequestDispatcher dispatcher = proxy(RequestDispatcher.class, (object, method, args) -> null);
      HttpServletRequest request = proxy(HttpServletRequest.class, (object, method, args) -> {
        switch (method.getName()) {
          case "getMethod": return "GET";
          case "getParameter": return parameters.get(args[0]);
          case "getSession": return session;
          case "getServletPath": return path;
          case "setAttribute": attributes.put((String) args[0], args[1]); return null;
          case "getRequestDispatcher": return dispatcher;
          default: return null;
        }
      });
      ServletOutputStream stream = new ServletOutputStream() {
        @Override public void write(int value) { bytes.write(value); }
        @Override public boolean isReady() { return true; }
        @Override public void setWriteListener(WriteListener listener) {}
      };
      HttpServletResponse response = proxy(HttpServletResponse.class, (object, method, args) -> {
        if (method.getName().equals("sendError") || method.getName().equals("setStatus")) {
          status = (Integer) args[0];
        }
        return method.getName().equals("getOutputStream") ? stream : null;
      });
      HttpServlet servlet = revenue ? new RevenueDashboardServlet(service)
          : new ExportReportServlet(service);
      servlet.service(request, response);
    }
  }

  /** Validates report parameters, access failures and both Excel export aliases. */
  public static void main(String[] args) throws Exception {
    for (Map<String, String> invalid : java.util.List.of(
        Map.of("year", "abc"), Map.of("month", "0"), Map.of("month", "13"),
        Map.of("year", "1999"), Map.of("year", "2101"))) {
      Exchange exchange = new Exchange();
      exchange.run(false, invalid, "/admin/report", false);
      check(exchange.status == 400 && exchange.calls == 0);
    }
    Exchange view = new Exchange();
    view.run(false, Map.of("year", "2027", "month", "2"), "/admin/report", false);
    check(view.status == 200 && (Integer) view.attributes.get("selectedYear") == 2027);
    check("2027-02-01".equals(view.attributes.get("revenueStart").toString()));
    check("2027-02-28".equals(view.attributes.get("revenueEnd").toString()));
    check(view.attributes.get("report") != null && view.attributes.get("reportGeneratedAt") != null);
    Exchange failedReport = new Exchange();
    failedReport.failReport = true;
    failedReport.run(false, Map.of("year", "2026", "month", "10"), "/admin/report", false);
    check(failedReport.status == 500 && failedReport.attributes.get("errorMessage") != null);
    check(failedReport.attributes.get("report") == null);
    for (String path : java.util.List.of("/admin/report", "/admin/reports/export-monthly")) {
      Exchange export = new Exchange();
      export.run(false, Map.of("year", "2026", "month", "10", "format", "xlsx"), path, false);
      check(export.bytes.size() == 2 && export.calls == 2);
    }
    Exchange denied = new Exchange();
    denied.run(false, Map.of(), "/admin/report", true);
    check(denied.status == 403);
    Exchange badDate = new Exchange();
    badDate.run(true, Map.of("start", "invalid"), "/checkout/dashboard", false);
    check(badDate.status == 400 && badDate.calls == 0);
    Exchange revenue = new Exchange();
    revenue.run(true, Map.of("start", "2026-10-01", "end", "2026-10-31"),
        "/checkout/dashboard", false);
    check(revenue.attributes.get("dashboard") != null);
    check((Integer) revenue.attributes.get("reportYear") == 2026);
    check((Integer) revenue.attributes.get("reportMonth") == 10);
    Exchange reversed = new Exchange();
    reversed.run(true, Map.of("start", "2026-11-01", "end", "2026-10-01"),
        "/admin/revenue-dashboard", false);
    check(reversed.status == 400 && reversed.calls == 0);
    System.out.println("PASS: analytics controllers, month navigation and invalid date ranges");
  }
}
