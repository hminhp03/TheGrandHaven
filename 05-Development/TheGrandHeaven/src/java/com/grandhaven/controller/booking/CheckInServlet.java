package com.grandhaven.controller.booking;

import com.grandhaven.constant.ArrivalReadiness;
import com.grandhaven.constant.Gender;
import com.grandhaven.constant.IdDocumentType;
import com.grandhaven.constant.PaymentMethod;
import com.grandhaven.constant.PaymentOption;
import com.grandhaven.constant.ResidenceType;
import com.grandhaven.dto.request.ArrivalFilter;
import com.grandhaven.dto.request.CheckInRequest;
import com.grandhaven.dto.request.DeskPaymentRequest;
import com.grandhaven.dto.request.ResidenceDeclarationRequest;
import com.grandhaven.dto.request.WalkInRequest;
import com.grandhaven.dto.response.ArrivalDetailResponse;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.CheckInResultResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.CheckInService;
import com.grandhaven.service.RetreatPackageService;
import com.grandhaven.service.VillaService;
import com.grandhaven.service.impl.CheckInServiceImpl;
import com.grandhaven.service.impl.RetreatPackageServiceImpl;
import com.grandhaven.service.impl.VillaServiceImpl;
import com.grandhaven.util.CountryCatalog;
import com.grandhaven.util.DeclarationI18nPack;
import com.grandhaven.util.ResortProfile;
import com.grandhaven.util.VietnamDeclarationCatalog;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC08 — Điều phối bảng khách đến, khai báo lưu trú từng người, thu tiền tại quầy, gán villa,
 * danh sách chờ, check-in và booking walk-in.
 * {@code AuthFilter} kiểm tra vai trò Receptionist/Admin trước khi Servlet nhận yêu cầu.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08
 * <p>BR: BR-03, BR-06, BR-11, Data BR #14
 * <p>Actor: Receptionist
 *
 * @author Phan Hải Minh
 */
@WebServlet(urlPatterns = {
    "/reception/arrivals", "/reception/arrivals/booking", "/reception/arrivals/assignment",
    "/reception/arrivals/declaration",
    "/reception/arrivals/declaration/remove",
    "/reception/arrivals/declaration/reveal",
    "/reception/arrivals/declaration/lookup",
    "/reception/arrivals/check-in", "/reception/arrivals/walk-in",
    "/reception/arrivals/payment", "/reception/arrivals/waitlist", "/reception/arrivals/no-show"
})
public class CheckInServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(CheckInServlet.class.getName());

    private final CheckInService checkInService = new CheckInServiceImpl();
    private final VillaService villaService = new VillaServiceImpl();
    private final RetreatPackageService packageService = new RetreatPackageServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GET chỉ dựng bảng khách đến hoặc chuyển URL cũ về workspace chi tiết hiện tại.
        moveFlash(request);
        try {
            String path = request.getServletPath();
            if ("/reception/arrivals".equals(path)) {
                showArrivals(request, response);
            } else if ("/reception/arrivals/booking".equals(path) || "/reception/arrivals/assignment".equals(path)) {
                // Các bước check-in được gom trong một workspace; URL cũ chuyển đến đúng booking trong bảng đó.
                Integer bookingId = requestedBookingId(request);
                if (bookingId == null) {
                    flash(request.getSession(), "error", "No booking was found for that reference.");
                    response.sendRedirect(arrivalsUrl(request));
                } else {
                    response.sendRedirect(detailUrl(request, bookingId));
                }
            } else {
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC08: arrivals unavailable", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Arrival data is unavailable.");
        } catch (BusinessException e) {
            response.sendError(e.getHttpStatusCode(), e.getMessage());
        } catch (NumberFormatException | DateTimeParseException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid request.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Các thao tác ghi (khai báo, thanh toán, gán villa, danh sách chờ, no-show, walk-in) đi qua Service.
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        int actor = (int) session.getAttribute("accountId");
        String path = request.getServletPath();
        String bookingParam = request.getParameter("bookingId");
        String back = arrivalsUrl(request);
        // Mỗi POST được phân nhánh theo URL; Controller đổi input thành DTO rồi Service mới thực hiện nghiệp vụ/ghi DB.
        try {
            switch (path) {
                case "/reception/arrivals/declaration" -> {
                    int bookingId = Integer.parseInt(bookingParam);
                    back = detailUrl(request, bookingId);
                    // Gom dữ liệu form thành DTO khai báo; Service xác thực và lưu vào residence_declaration.
                    ResidenceDeclarationRequest declaration = new ResidenceDeclarationRequest();
                    declaration.setBookingId(bookingId);
                    declaration.setGuestName(request.getParameter("guestName"));
                    declaration.setIdType(parseIdType(request.getParameter("idType")));
                    declaration.setIdNumber(request.getParameter("idNumber"));
                    declaration.setNationalityCode(request.getParameter("nationalityCode"));
                    declaration.setDateOfBirth(parseDate(request.getParameter("dateOfBirth"), "date of birth"));
                    declaration.setGender(parseGender(request.getParameter("gender")));
                    declaration.setIssuingCountryCode(request.getParameter("issuingCountryCode"));
                    declaration.setDocumentExpiryDate(
                            parseDate(request.getParameter("documentExpiryDate"), "document expiry date"));
                    // Khách nước ngoài khai ngày kết thúc thời hạn tạm trú theo mẫu NA17.
                    declaration.setTemporaryResidenceUntil(
                            parseDate(request.getParameter("temporaryResidenceUntil"), "temporary residence end date"));
                    // Khách Việt Nam khai thêm thông tin theo biểu mẫu cổng khai báo lưu trú trong nước.
                    declaration.setOccupation(request.getParameter("occupation"));
                    declaration.setWorkplace(request.getParameter("workplace"));
                    declaration.setPhone(request.getParameter("phone"));
                    declaration.setEthnicity(request.getParameter("ethnicity"));
                    declaration.setResidenceType(parseResidenceType(request.getParameter("residenceType")));
                    declaration.setAddressCountryCode(request.getParameter("addressCountryCode"));
                    declaration.setAddressProvince(request.getParameter("addressProvince"));
                    declaration.setAddressWard(request.getParameter("addressWard"));
                    declaration.setAddressDetail(request.getParameter("addressDetail"));
                    declaration.setStayReason(request.getParameter("stayReason"));
                    checkInService.addDeclaration(actor, declaration);
                    flash(session, "ok", "Residence declaration saved.");
                }
                case "/reception/arrivals/declaration/remove" -> {
                    int bookingId = Integer.parseInt(bookingParam);
                    back = detailUrl(request, bookingId);
                    checkInService.removeDeclaration(actor, bookingId,
                            Integer.parseInt(request.getParameter("declarationId")));
                    flash(session, "ok", "Declaration removed.");
                }
                case "/reception/arrivals/declaration/reveal" -> {
                    // Hiển thị số giấy tờ một lần ngay từ phản hồi Service; không đưa số đó vào URL hay session.
                    int bookingId = Integer.parseInt(bookingParam);
                    back = detailUrl(request, bookingId);
                    int declarationId = Integer.parseInt(request.getParameter("declarationId"));
                    request.setAttribute("revealedNumber",
                            checkInService.revealDeclarationNumber(actor, bookingId, declarationId));
                    request.setAttribute("revealedDeclarationId", declarationId);
                    response.setHeader("Cache-Control", "no-store");
                    showArrivals(request, response, String.valueOf(bookingId));
                    return;
                }
                case "/reception/arrivals/declaration/lookup" -> {
                    // Gửi số giấy tờ bằng POST để số không xuất hiện trên URL hoặc log truy cập HTTP.
                    int bookingId = Integer.parseInt(bookingParam);
                    back = detailUrl(request, bookingId);
                    String idType = request.getParameter("idType");
                    String idNumber = request.getParameter("idNumber");
                    request.setAttribute("priorMatches",
                            checkInService.findPriorDeclarations(actor, bookingId, idType, idNumber));
                    request.setAttribute("priorSearched", true);
                    // Giữ lại dữ liệu vừa nhập để lễ tân tiếp tục khai báo cho khách tiếp theo.
                    for (String field : new String[] {"guestName", "dateOfBirth", "gender", "nationalityCode",
                        "issuingCountryCode", "documentExpiryDate", "temporaryResidenceUntil", "occupation", "workplace",
                        "phone", "ethnicity", "residenceType", "addressCountryCode", "addressProvince", "addressWard",
                        "addressDetail", "stayReason"}) {
                        request.setAttribute("draft_" + field, request.getParameter(field));
                    }
                    request.setAttribute("draft_idType", idType);
                    request.setAttribute("draft_idNumber", idNumber);
                    response.setHeader("Cache-Control", "no-store");
                    showArrivals(request, response, String.valueOf(bookingId));
                    return;
                }
                case "/reception/arrivals/check-in" -> {
                    int bookingId = Integer.parseInt(bookingParam);
                    back = detailUrl(request, bookingId);
                    String rawVilla = request.getParameter("villaId");
                    // Controller chỉ đọc lựa chọn của lễ tân; Service kiểm tra booking/villa và ghi transaction xuống DB.
                    CheckInResultResponse result = checkInService.checkIn(actor, new CheckInRequest(
                            bookingId, rawVilla == null || rawVilla.isBlank() ? 0 : Integer.parseInt(rawVilla)));
                    flash(session, "ok", "Checked in to villa " + result.getVillaNumber() + ".");
                }
                case "/reception/arrivals/payment" -> {
                    int bookingId = Integer.parseInt(bookingParam);
                    back = detailUrl(request, bookingId);
                    // Service gắn lựa chọn thu tại quầy với booking_id, kiểm tra số dư rồi ghi payment ledger/audit.
                    checkInService.recordDeskPayment(actor, new DeskPaymentRequest(bookingId,
                            parseOption(request.getParameter("option")), parseMethod(request.getParameter("method"))));
                    flash(session, "ok", "Payment recorded.");
                }
                case "/reception/arrivals/waitlist" -> {
                    int bookingId = Integer.parseInt(bookingParam);
                    back = detailUrl(request, bookingId);
                    if ("remove".equals(request.getParameter("action"))) {
                        checkInService.removeFromWaitlist(actor, bookingId);
                        flash(session, "ok", "The guest was taken off the waiting list.");
                    } else {
                        checkInService.addToWaitlist(actor, bookingId);
                        flash(session, "ok", "The guest is on the villa waiting list.");
                    }
                }
                case "/reception/arrivals/no-show" -> {
                    // Lễ tân chủ động xác nhận no-show; sau xử lý quay về đúng danh sách nơi thao tác bắt đầu.
                    int bookingId = Integer.parseInt(bookingParam);
                    if ("bookings".equals(request.getParameter("from"))) {
                        back = request.getContextPath() + "/reception/bookings"
                                + ("admin".equals(request.getParameter("embed")) ? "?embed=admin" : "");
                    }
                    checkInService.markNoShow(actor, bookingId);
                    flash(session, "ok", "The booking was marked as a no-show. Its villa was released and the deposit is kept.");
                }
                case "/reception/arrivals/walk-in" -> {
                    WalkInRequest walkIn = new WalkInRequest();
                    walkIn.setGuestEmail(request.getParameter("guestEmail"));
                    walkIn.setVillaCategoryId(Integer.parseInt(request.getParameter("villaCategoryId")));
                    walkIn.setPackageId(Integer.parseInt(request.getParameter("packageId")));
                    walkIn.setNights(Integer.parseInt(request.getParameter("nights")));
                    walkIn.setSpecialRequest(request.getParameter("specialRequest"));
                    walkIn.setPaymentOption(parseOption(request.getParameter("paymentOption")));
                    walkIn.setPaymentMethod(parseMethod(request.getParameter("paymentMethod")));
                    List<String> names = new ArrayList<>();
                    for (String line : String.valueOf(request.getParameter("guestNames")).split("\\R")) {
                        if (!line.isBlank()) {
                            names.add(line.trim());
                        }
                    }
                    walkIn.setGuestNames(names);
                    List<BookingConfirmationResponse> created = checkInService.createWalkIn(actor, walkIn);
                    back = detailUrl(request, created.get(0).getBookingId());
                    flash(session, "ok", "Walk-in booking " + created.get(0).getBookingCode() + " created.");
                }
                default -> {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
        } catch (BusinessException e) {
            flash(session, "error", e.getMessage());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC08: operation failed", e);
            flash(session, "error", "The operation could not be completed. Nothing was changed.");
        } catch (NumberFormatException | NullPointerException e) {
            flash(session, "error", "Please fill in the form correctly.");
        }
        response.sendRedirect(back);
    }

    private void showArrivals(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        showArrivals(request, response, request.getParameter("open"));
    }

    /** {@code rawOpen}: ID booking cần mở trong panel chứa toàn bộ các bước check-in. */
    private void showArrivals(HttpServletRequest request, HttpServletResponse response, String rawOpen)
            throws ServletException, IOException, SQLException {
        String rawDate = request.getParameter("date");
        LocalDate date = rawDate == null || rawDate.isBlank() ? null : LocalDate.parse(rawDate);

        if (rawOpen != null && rawOpen.matches("[1-9][0-9]{0,8}")) {
            try {
                ArrivalDetailResponse detail = checkInService.getArrivalDetail(Integer.parseInt(rawOpen));
                request.setAttribute("detail", detail);
                request.setAttribute("idTypes", IdDocumentType.values());
                request.setAttribute("countries", CountryCatalog.all());
                request.setAttribute("genders", Gender.values());
                // Giao diện được dịch bằng từ điển lễ tân phía trình duyệt; gửi thêm bộ nhãn cho biểu mẫu khai báo.
                request.setAttribute("declarationI18nPack", DeclarationI18nPack.json());
                request.setAttribute("provinces", VietnamDeclarationCatalog.provinces());
                request.setAttribute("ethnicGroups", VietnamDeclarationCatalog.ethnicGroups());
                request.setAttribute("stayReasons", VietnamDeclarationCatalog.stayReasons());
                request.setAttribute("residenceTypes", ResidenceType.values());
                request.setAttribute("lodgingAddress", ResortProfile.lodgingAddress());
                if (date == null) {
                    date = detail.getRow().getCheckIn();
                }
            } catch (BusinessException e) {
                request.setAttribute("flashKind", "error");
                request.setAttribute("flashMessage", e.getMessage());
            }
        }
        if (date == null) {
            date = LocalDate.now();
        }
        ArrivalFilter filter = new ArrivalFilter();
        String q = request.getParameter("q");
        filter.setQuery(q == null || q.isBlank() ? null : q.trim().substring(0, Math.min(q.trim().length(), 60)));
        filter.setReadiness(parseReadiness(request.getParameter("readiness")));
        filter.setCategoryId(parseId(request.getParameter("categoryId")));
        String group = request.getParameter("group");
        filter.setGroup("waiting".equals(group) || "checked".equals(group) || "payment".equals(group) ? group : null);
        request.setAttribute("date", date);
        request.setAttribute("today", LocalDate.now());
        request.setAttribute("filter", filter);
        request.setAttribute("readinessOptions", ArrivalReadiness.values());
        request.setAttribute("board", checkInService.getArrivalBoard(date, filter));
        request.setAttribute("waitingToday", checkInService.getArrivalBoard(date, waitingOnly()).getRows());
        // UC08 no-show: nạp các booking ngày đến trước đó vẫn chưa được lễ tân kết thúc xử lý.
        request.setAttribute("overdueArrivals", checkInService.getOverdueArrivals());
        request.setAttribute("noShowFrom", com.grandhaven.util.NoShowPolicy.CONFIRMABLE_FROM);
        request.setAttribute("categories", villaService.getActiveCategories());
        request.setAttribute("packages", packageService.getActivePackages());
        request.setAttribute("packageRates", packageService.getAllRates());
        request.getRequestDispatcher("/views/reception/arrivals.jsp").forward(request, response);
    }

    private static ArrivalFilter waitingOnly() {
        ArrivalFilter filter = new ArrivalFilter();
        filter.setGroup("waiting");
        return filter;
    }

    /** Đọc booking theo ID hoặc theo mã mà lễ tân nhập trong ô tìm kiếm. */
    private Integer requestedBookingId(HttpServletRequest request) throws SQLException {
        String code = request.getParameter("code");
        if (code != null && !code.isBlank()) {
            return checkInService.findBookingId(code);
        }
        return Integer.parseInt(request.getParameter("id"));
    }

    private static ArrivalReadiness parseReadiness(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ArrivalReadiness.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Integer parseId(String value) {
        try {
            return value == null || value.isBlank() ? null : Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static PaymentOption parseOption(String value) {
        if (value != null && "BALANCE".equalsIgnoreCase(value.trim())) {
            return PaymentOption.BALANCE;
        }
        PaymentOption option = PaymentOption.fromParameter(value);
        if (option == null) {
            throw new BusinessException("M2-020", "Choose what the guest pays.", 400);
        }
        return option;
    }

    private static PaymentMethod parseMethod(String value) {
        try {
            return PaymentMethod.fromDbValue(value == null ? null : value.replace('_', ' ').trim());
        } catch (IllegalArgumentException e) {
            return null; // the service answers with "Choose cash or card"
        }
    }

    private static LocalDate parseDate(String value, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new BusinessException("M2-001", "Enter a valid " + label + ".", 400);
        }
    }

    private static Gender parseGender(String value) {
        try {
            return Gender.fromDbValue(value);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("M2-001", "Choose the gender.", 400);
        }
    }

    private static ResidenceType parseResidenceType(String value) {
        if (value == null || value.isBlank()) {
            return null; // the service defaults it to permanent residence
        }
        try {
            return ResidenceType.valueOf(value.trim());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("M2-001", "Choose the kind of home address.", 400);
        }
    }

    private IdDocumentType parseIdType(String value) {
        try {
            return IdDocumentType.fromDbValue(value);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("M2-001", "Please choose the ID document type.", 400);
        }
    }

    private String detailUrl(HttpServletRequest request, int bookingId) {
        return request.getContextPath() + "/reception/arrivals?open=" + bookingId + adminEmbedSuffix(request);
    }

    private static String arrivalsUrl(HttpServletRequest request) {
        return request.getContextPath() + "/reception/arrivals"
                + ("admin".equals(request.getParameter("embed")) ? "?embed=admin" : "");
    }

    /** Giữ thao tác của Admin trong iframe Reception sau khi chuyển hướng theo mẫu Post/Redirect/Get. */
    private static String adminEmbedSuffix(HttpServletRequest request) {
        return "admin".equals(request.getParameter("embed")) ? "&embed=admin" : "";
    }

    private static void flash(HttpSession session, String kind, String message) {
        session.setAttribute("flashKind", kind);
        session.setAttribute("flashMessage", message);
    }

    private static void moveFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("flashMessage") != null) {
            request.setAttribute("flashKind", session.getAttribute("flashKind"));
            request.setAttribute("flashMessage", session.getAttribute("flashMessage"));
            session.removeAttribute("flashKind");
            session.removeAttribute("flashMessage");
        }
    }
}
