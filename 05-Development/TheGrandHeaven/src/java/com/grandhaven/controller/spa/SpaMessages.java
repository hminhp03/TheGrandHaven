package com.grandhaven.controller.spa;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.grandhaven.util.SpaI18n;
import java.util.Map;

/**
 * SpaMessages — câu thông báo (vi / en) và mã HTTP cho mã lỗi Module 3 (TS §10).
 *
 * <p>Không bao giờ in thông báo của {@code SQLException}; mã lạ → lỗi hệ thống M3-017.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §10
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   XxxServlet (catch BusinessException) → [SpaMessages].message() / forwardError() → error.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaMessages {

    /** Mã lỗi có lời nhắn riêng; nội dung nằm ở khoá {@code error.<mã>} trong file chuỗi (vi / en). */
    private static final java.util.Set<String> KNOWN = java.util.Set.of(
            "M3-001", "M3-002", "M3-003", "M3-004", "M3-005", "M3-006", "M3-007", "M3-008", "M3-009",
            "M3-010", "M3-011", "M3-014", "M3-017", "M3-018", "M3-019", "M3-020", "M3-021", "M3-022", "M3-023",
            "M3-024", "M3-025", "M3-026", "CSRF");

    private static final Map<String, Integer> STATUS = Map.ofEntries(
            Map.entry("M3-001", 400), Map.entry("M3-002", 403), Map.entry("M3-003", 404), Map.entry("M3-004", 403),
            Map.entry("M3-005", 409), Map.entry("M3-006", 409), Map.entry("M3-007", 409), Map.entry("M3-008", 409),
            Map.entry("M3-009", 409), Map.entry("M3-010", 409), Map.entry("M3-011", 409), Map.entry("M3-014", 409),
            Map.entry("M3-017", 500), Map.entry("M3-018", 409), Map.entry("M3-019", 409), Map.entry("M3-020", 409),
            Map.entry("M3-021", 409), Map.entry("M3-022", 409), Map.entry("M3-023", 409),
            Map.entry("M3-024", 409), Map.entry("M3-025", 409), Map.entry("M3-026", 409),
            Map.entry("CSRF", 403));

    private SpaMessages() {
    }

    /** Lời nhắn theo ngôn ngữ đang chọn; mã lạ → lỗi hệ thống (M3-017). */
    public static String message(String code) {
        return SpaI18n.t("error." + (KNOWN.contains(code) ? code : "M3-017"));
    }

    /** Mã HTTP tương ứng mã lỗi (400 / 403 / 404 / 409); mã lạ → 500. */
    public static int httpStatus(String code) {
        return STATUS.getOrDefault(code, 500);
    }

    /** Trang lỗi chung của Module 3. */
    public static void forwardError(HttpServletRequest req, HttpServletResponse resp, int status, String code)
            throws ServletException, IOException {
        resp.setStatus(status);
        req.setAttribute("errorCode", code);
        req.setAttribute("errorMessage", message(code));
        req.setAttribute("errorStatus", status);
        req.getRequestDispatcher("/views/spa/error.jsp").forward(req, resp);
    }
}
