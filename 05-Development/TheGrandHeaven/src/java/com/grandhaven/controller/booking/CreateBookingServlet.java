package com.grandhaven.controller.booking;

import com.grandhaven.constant.PaymentOption;
import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.request.BookingRoomRequest;
import com.grandhaven.dto.request.CreateBookingRequest;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.PriceQuote;
import com.grandhaven.dto.response.RateOptionResponse;
import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.dto.response.RoomOptionResponse;
import com.grandhaven.dto.response.VillaCatalogResponse;
import com.grandhaven.dto.response.RoomSelectionResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.service.BookingService;
import com.grandhaven.service.RetreatPackageService;
import com.grandhaven.service.VillaService;
import com.grandhaven.service.impl.BookingServiceImpl;
import com.grandhaven.service.impl.RetreatPackageServiceImpl;
import com.grandhaven.service.impl.VillaServiceImpl;
import com.grandhaven.util.BookingPriceCalculator;
import com.grandhaven.util.PackageFacilities;
import com.grandhaven.util.PackageStayPolicy;
import com.grandhaven.util.PricingPolicy;
import com.grandhaven.model.PackageVillaRate;
import com.grandhaven.model.VillaCategoryBookingInfo;
import com.grandhaven.model.VillaCategoryImage;
import com.grandhaven.util.StayDatePolicy;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * UC07 — Điều phối quy trình đặt phòng cho khách; một lần thanh toán có thể gồm nhiều villa.
 *
 * <p>Bước 1 {@code /booking/new}: chọn ngày lưu trú và số khách cho từng villa.
 * <p>Bước 2 {@code /booking/rooms}: chọn loại villa và gói giá cho từng suất.
 * <p>Bước 3 {@code /booking/summary}: nhập thông tin người đặt và khách lưu trú.
 * <p>Bước 4 {@code /booking/payment?ids=}: chuyển sang {@link BookingPaymentServlet} để thanh toán.
 * <p>Bước 5 {@code /booking/confirmation?ids=}: hiển thị booking sau khi thanh toán được xác nhận.
 *
 * <p>Wizard không lưu trạng thái trong session; các lựa chọn được truyền bằng tham số lặp
 * {@code room=<villaCategoryId>:<packageId>:<guests>:<children>} để vẫn khôi phục được sau khi đăng nhập.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #8, #14
 * <p>Actor: Guest
 *
 * @author Student 2
 */
@WebServlet(urlPatterns = {
    "/booking/new", "/booking/rooms", "/booking/summary",
    "/booking/pay", "/booking/confirmation"
})
public class CreateBookingServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(CreateBookingServlet.class.getName());

    private static final int MAX_ROOMS = BookingServiceImpl.MAX_ROOMS;
    private static final int MAX_GUESTS_PER_ROOM = 6;
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy");
    private static final List<String> TITLES = List.of("Mr.", "Ms.", "Mrs.", "Mx.");
    private static final List<String> TRAVELER_TYPES = List.of("adult", "child");
    private static final List<String> PHONE_CODES = List.of(
            "+84", "+1", "+44", "+61", "+65", "+66", "+81", "+82", "+86", "+33", "+49", "+971");
    private static final List<String> COUNTRIES = List.of(
            "Vietnam", "Australia", "China", "France", "Germany", "Japan", "Malaysia", "Singapore",
            "South Korea", "Thailand", "United Arab Emirates", "United Kingdom", "United States", "Other");
    private static final Map<String, String> NOTICES = Map.of(
            "unavailable", "Those villas were just booked by someone else. Please choose again.",
            "capacity", "A selected villa cannot host that many guests. Please choose again.",
            "minnights", "A selected retreat needs a longer stay. Please choose again.");

    private final RetreatPackageService packageService = new RetreatPackageServiceImpl();
    private final VillaService villaService = new VillaServiceImpl();
    private final BookingService bookingService = new BookingServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GET chỉ dựng các bước xem/chọn; dữ liệu gửi lên được kiểm tra và xử lý tập trung trong handle().
        handle(request, response, false);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // POST được dùng cho thao tác tạo booking để không tạo dữ liệu qua URL xem trang.
        handle(request, response, true);
    }

    /** Điều hướng theo URL, kiểm tra phương thức HTTP/quyền Guest và chuyển lỗi nghiệp vụ thành phản hồi phù hợp. */
    private void handle(HttpServletRequest request, HttpServletResponse response, boolean post)
            throws ServletException, IOException {
        try {
            request.setCharacterEncoding("UTF-8");
            String path = request.getServletPath();
            switch (path) {
                case "/booking/new" -> showStayForm(request, response);
                case "/booking/rooms" -> showRooms(request, response);
                case "/booking/summary" -> {
                    if (requireGuest(request, response)) {
                        showSummary(request, response);
                    }
                }
                case "/booking/pay" -> {
                    if (!post) {
                        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                    } else if (requireGuest(request, response)) {
                        confirmBooking(request, response);
                    }
                }
                case "/booking/confirmation" -> {
                    if (requireGuest(request, response)) {
                        showConfirmation(request, response);
                    }
                }
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC07: booking data unavailable", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("error",
                    "Booking data is temporarily unavailable. No reservation was created.");
            request.getRequestDispatcher("/views/booking/booking-error.jsp").forward(request, response);
        } catch (BusinessException e) {
            response.setStatus(e.getHttpStatusCode());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/views/booking/booking-error.jsp").forward(request, response);
        } catch (NumberFormatException | DateTimeParseException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", "Invalid booking selection.");
            request.getRequestDispatcher("/views/booking/booking-error.jsp").forward(request, response);
        }
    }

    // ===== Bước 1: chọn ngày lưu trú và số khách =====

    /** Chuẩn bị giá trị mặc định, xác thực ngày được điền sẵn và dựng các ô chọn số khách. */
    private void showStayForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String rawPackageId = request.getParameter("packageId");
        if (!isBlank(rawPackageId)) {
            RetreatPackage retreatPackage = packageService.getPackageById(
                    parsePositiveInt(rawPackageId, "package"));
            if (retreatPackage == null) {
                throw new BusinessException("M2-002", "Package not found or no longer available.", 404);
            }
            request.setAttribute("retreatPackage", retreatPackage);
        }
        String rawCategoryId = request.getParameter("villaCategoryId");
        if (!isBlank(rawCategoryId)) {
            VillaCategory category = villaService.getCategoryById(
                    parsePositiveInt(rawCategoryId, "villa category"));
            if (category == null) {
                throw new BusinessException("M2-004",
                        "Villa category not found or no longer available.", 404);
            }
            request.setAttribute("villaCategory", category);
        }

        LocalDate today = LocalDate.now();
        request.setAttribute("minCheckIn", today.toString());
        String rawCheckIn = request.getParameter("checkIn");
        String rawCheckOut = request.getParameter("checkOut");
        if (!isBlank(rawCheckIn)) {
            try {
                LocalDate checkIn = LocalDate.parse(rawCheckIn.trim());
                StayDatePolicy.validateCheckIn(checkIn, today);
                request.setAttribute("selectedCheckIn", checkIn);
                if (!isBlank(rawCheckOut)) {
                    LocalDate checkOut = LocalDate.parse(rawCheckOut.trim());
                    StayDatePolicy.validateStay(checkIn, checkOut, today);
                    request.setAttribute("selectedCheckOut", checkOut);
                }
            } catch (BusinessException | DateTimeParseException e) {
                request.setAttribute("error", e instanceof BusinessException
                        ? e.getMessage() : "Please choose valid dates.");
            }
        }
        exposeSlots(request, parseSlots(request));
        request.setAttribute("maxRooms", MAX_ROOMS);
        request.setAttribute("maxGuests", MAX_GUESTS_PER_ROOM);
        request.setAttribute("bookingStep", 1);
        request.getRequestDispatcher("/views/booking/booking-stay.jsp").forward(request, response);
    }

    // ===== Bước 2: chọn loại villa và gói giá cho từng suất =====

    /** Lọc loại villa theo ngày, sức chứa, tồn kho và tiện nghi; sau đó tính giá để JSP hiển thị. */
    private void showRooms(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        LocalDate checkIn = parseDate(request.getParameter("checkIn"), "Check-in date");
        LocalDate checkOut = parseDate(request.getParameter("checkOut"), "Check-out date");
        int nights = StayDatePolicy.validateStay(checkIn, checkOut, LocalDate.now());

        List<int[]> slots = parseSlots(request);
        List<int[]> chosen = parseRoomTokens(request);
        if (chosen.size() >= slots.size()) {
            // Mọi suất đã có lựa chọn villa/gói nên chuyển thẳng sang bước nhập thông tin khách.
            response.sendRedirect(request.getContextPath() + summaryUrl(checkIn, checkOut, chosen));
            return;
        }
        int slotIndex = chosen.size();
        int guestCount = slots.get(slotIndex)[0];
        int childCount = slots.get(slotIndex)[1];

        // Nhận lựa chọn gợi ý (nếu có) từ trang chi tiết gói hoặc trang giới thiệu loại villa.
        String rawPackageId = request.getParameter("packageId");
        String rawCategoryId = request.getParameter("villaCategoryId");
        Integer onlyPackageId = isBlank(rawPackageId) ? null : parsePositiveInt(rawPackageId, "package");
        Integer onlyCategoryId = isBlank(rawCategoryId) ? null : parsePositiveInt(rawCategoryId, "villa category");

        List<RetreatPackage> packages = packageService.getActivePackages().stream()
                .filter(p -> onlyPackageId == null || p.getPackageId() == onlyPackageId)
                .sorted(Comparator.comparing(RetreatPackage::isBasePackage).reversed()
                        .thenComparing(RetreatPackage::getPackageId))
                .collect(Collectors.toList());
        // Data BR #14: chỉ tính suất còn trống suốt kỳ lưu trú và trừ các suất đã chọn trong cùng wizard.
        Map<Integer, Integer> availability = new HashMap<>(villaService.getAvailability(checkIn, checkOut));
        for (int[] token : chosen) {
            availability.merge(token[0], -1, Integer::sum);
        }

        // Cho phép lọc theo đặc điểm villa; điều kiện sức chứa được áp dụng trong truy vấn catalog.
        VillaSearchCriteria criteria = VillaSearchParams.criteria(request);
        criteria.setGuests(guestCount);
        VillaCatalogResponse catalog = villaService.searchCatalog(criteria, null, null, false);

        // Bộ lọc mục tiêu UC06 giữ lại các gói có ít nhất một mục tiêu khách đã chọn.
        List<String> allGoals = packageService.getActiveGoalCategories();
        List<String> goalFilter = new ArrayList<>();
        String[] rawGoals = request.getParameterValues("goal");
        if (rawGoals != null) {
            for (String goal : rawGoals) {
                if (allGoals.contains(goal) && !goalFilter.contains(goal)) {
                    goalFilter.add(goal);
                }
            }
        }
        if (!goalFilter.isEmpty()) {
            packages = packages.stream()
                    .filter(p -> p.getGoals().stream().anyMatch(goalFilter::contains))
                    .collect(Collectors.toList());
        }

        // Giữ lại gói giá có đủ mọi tiện ích khách yêu cầu (spa, bữa sáng, bữa trưa hoặc bữa tối).
        List<String> includeFilter = new ArrayList<>();
        String[] rawInclude = request.getParameterValues("include");
        if (rawInclude != null) {
            for (String code : rawInclude) {
                if (PackageFacilities.FILTERABLE.containsKey(code) && !includeFilter.contains(code)) {
                    includeFilter.add(code);
                }
            }
        }

        // Nạp chính sách giá và dữ liệu gốc để tính giá hiển thị tại máy chủ, gồm thuế và phí dịch vụ.
        PricingPolicy policy = villaService.getPricingPolicy();
        Map<Integer, VillaCategoryBookingInfo> bookingInfos = villaService.getBookingInfos();
        Map<Integer, Map<Integer, PackageVillaRate>> packageRates = packageService.getAllRates();

        List<RoomOptionResponse> rooms = new ArrayList<>();
        for (VillaCategory category : catalog.getCategories()) {
            if (onlyCategoryId != null && category.getVillaCategoryId() != onlyCategoryId) {
                continue;
            }
            // Loại villa không đủ sức chứa cho nhóm khách hiện tại sẽ không được đề xuất.
            if (category.getMaxOccupancy() < guestCount) {
                continue;
            }
            int available = availability.getOrDefault(category.getVillaCategoryId(), 0);
            if (available < 1) {
                continue;
            }
            List<RateOptionResponse> rates = new ArrayList<>();
            List<RateOptionResponse> extendRates = new ArrayList<>();
            // Mỗi loại villa được bán kèm gói; gói Bed and Breakfast cơ bản được xét trước các gói khác.
            for (RetreatPackage pkg : packages) {
                PackageVillaRate villaRate = packageRates.getOrDefault(pkg.getPackageId(), Map.of())
                        .get(category.getVillaCategoryId());
                BigDecimal netRate = PackageStayPolicy.netRate(pkg, villaRate, category);
                if (netRate == null) {
                    continue;   // the package is not sold in this villa
                }
                boolean fits = PackageStayPolicy.fitsLength(pkg, nights);
                int pricedNights = PackageStayPolicy.pricedNights(pkg, nights);
                LocalDate rateCheckOut = fits ? checkOut : StayDatePolicy.checkOutFor(checkIn, pricedNights);
                if (!PackageStayPolicy.withinValidity(pkg, checkIn, rateCheckOut)) {
                    continue;
                }
                // Tính giá từ dữ liệu gốc phía máy chủ, không sử dụng giá do trình duyệt gửi lên.
                PriceQuote quote = BookingPriceCalculator.quote(netRate, pkg.isPerStay(), pricedNights, policy);
                RateOptionResponse rate = new RateOptionResponse(pkg, villaRate, pricedNights, checkIn,
                        rateCheckOut, quote, guestCount - childCount, childCount);
                if (!rate.getFacilities().containsAll(includeFilter)) {
                    continue;
                }
                (fits ? rates : extendRates).add(rate);
            }
            if (rates.isEmpty() && extendRates.isEmpty()) {
                continue;
            }
            rooms.add(new RoomOptionResponse(category,
                    catalog.getAmenitiesByCategory().getOrDefault(category.getVillaCategoryId(), List.of()),
                    available, rates, extendRates, bookingInfos.get(category.getVillaCategoryId()),
                    cardImages(category)));
        }

        String sort = request.getParameter("sort");
        request.setAttribute("catalog", catalog);
        request.setAttribute("criteria", criteria);
        request.setAttribute("allGoals", allGoals);
        request.setAttribute("goalFilter", goalFilter);
        request.setAttribute("includeFilter", includeFilter);
        request.setAttribute("includeOptions", PackageFacilities.FILTERABLE);
        Comparator<RoomOptionResponse> byPrice = Comparator.comparing(RoomOptionResponse::getStartingFrom,
                Comparator.nullsLast(Comparator.naturalOrder()));
        if ("price-desc".equals(sort)) {
            rooms.sort(byPrice.reversed());
        } else if ("price-asc".equals(sort)) {
            rooms.sort(byPrice);
        } else {
            sort = "relevance";
        }

        String notice = request.getParameter("notice");
        if (notice != null && NOTICES.containsKey(notice)) {
            request.setAttribute("error", NOTICES.get(notice));
        }

        List<RoomSelectionResponse> selections = buildSelections(chosen, checkIn, checkOut, nights);
        request.setAttribute("rooms", rooms);
        request.setAttribute("taxPercent", policy.getTaxLabel());
        request.setAttribute("servicePercent", policy.getServiceChargeLabel());
        request.setAttribute("sort", sort);
        request.setAttribute("filteredPackageId", onlyPackageId);
        request.setAttribute("filteredCategoryId", onlyCategoryId);
        request.setAttribute("selections", selections);
        exposeSlots(request, slots);
        request.setAttribute("childCount", childCount);
        request.setAttribute("slotNumber", slotIndex + 1);
        request.setAttribute("slotTotal", slots.size());
        request.setAttribute("lastSlot", slotIndex + 1 >= slots.size());
        populateStay(request, checkIn, checkOut, nights);
        request.setAttribute("guestCount", guestCount);
        request.setAttribute("minCheckIn", LocalDate.now().toString());
        request.setAttribute("maxCheckIn", LocalDate.now().plusDays(365).toString());
        request.setAttribute("maxNights", StayDatePolicy.MAX_NIGHTS);
        request.setAttribute("maxRooms", MAX_ROOMS);
        request.setAttribute("maxGuests", MAX_GUESTS_PER_ROOM);
        request.setAttribute("bookingStep", 2);
        request.getRequestDispatcher("/views/booking/booking-rooms.jsp").forward(request, response);
    }

    // ===== Bước 3: thông tin người đặt và khách lưu trú =====

    /** Nạp lại các lựa chọn đã gửi và thông tin tài khoản để hiển thị trang rà soát trước khi đặt. */
    private void showSummary(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        populateSummary(request);
        request.setAttribute("bookingStep", 3);
        request.getRequestDispatcher("/views/booking/booking-summary.jsp").forward(request, response);
    }

    /** Kiểm tra xác nhận điều khoản, tạo booking Pending qua Service và chuyển sang bước thanh toán. */
    private void confirmBooking(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        // Điều khoản phải được khách chấp nhận chủ động; checkbox không được chọn sẵn.
        if (!"on".equals(request.getParameter("acceptTerms"))) {
            redisplaySummary(request, response, "Please accept the booking terms to confirm your booking.");
            return;
        }
        // Form trở thành Request DTO; BookingService xác minh giá/tồn kho rồi tạo booking và room_booking cùng transaction.
        CreateBookingRequest booking = readBookingRequest(request);
        int accountId = (int) request.getSession(false).getAttribute("accountId");
        try {
            List<BookingConfirmationResponse> created = bookingService.createBookings(accountId, booking);
            String ids = created.stream().map(c -> String.valueOf(c.getBookingId()))
                    .collect(Collectors.joining(","));
            // Post/Redirect/Get ngăn gửi lại yêu cầu tạo booking khi tải lại trang; booking giữ suất ở trạng thái Pending.
            response.sendRedirect(request.getContextPath() + "/booking/payment?ids=" + ids);
        } catch (BusinessException e) {
            String code = e.getErrorCode();
            if ("M2-012".equals(code)) {
                redisplaySummary(request, response, e.getMessage());
                return;
            }
            String notice = switch (code) {
                case "M2-005" -> "unavailable";
                case "M2-006" -> "capacity";
                case "M2-007" -> "minnights";
                default -> null;
            };
            if (notice == null) {
                throw e;
            }
            // Tồn kho có thể thay đổi sau lúc xem danh sách; đưa khách về bước chọn villa để chọn phương án khác.
            StringBuilder url = new StringBuilder(request.getContextPath()).append("/booking/rooms?checkIn=")
                    .append(booking.getCheckIn()).append("&checkOut=").append(booking.getCheckOut());
            for (BookingRoomRequest room : booking.getRooms()) {
                url.append("&roomGuests=").append(room.getGuestCount())
                        .append("&roomChildren=").append(room.getChildCount());
            }
            response.sendRedirect(url.append("&notice=").append(notice).toString());
        }
    }

    /** Dựng lại trang tóm tắt cùng dữ liệu đã nhập để khách sửa lỗi mà không mất lựa chọn. */
    private void redisplaySummary(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException, SQLException {
        populateSummary(request);
        request.setAttribute("bookingStep", 3);
        request.setAttribute("error", message);
        request.getRequestDispatcher("/views/booking/booking-summary.jsp").forward(request, response);
    }

    // ===== Bước 5: xác nhận booking =====

    /** Chỉ hiển thị booking thuộc tài khoản hiện tại và chuyển booking Pending về trang thanh toán. */
    private void showConfirmation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        List<Integer> ids = new ArrayList<>();
        String rawIds = request.getParameter("ids");
        if (isBlank(rawIds)) {
            rawIds = request.getParameter("id");
        }
        if (isBlank(rawIds)) {
            throw new BusinessException("M2-001", "Missing booking.", 400);
        }
        for (String part : rawIds.split(",")) {
            ids.add(parsePositiveInt(part, "booking"));
        }
        int accountId = (int) request.getSession(false).getAttribute("accountId");
        List<BookingConfirmationResponse> confirmations = bookingService.getConfirmations(accountId, ids);
        if (confirmations.isEmpty()) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        // Booking chưa được xác nhận thanh toán thì khách phải tiếp tục ở bước thanh toán.
        for (BookingConfirmationResponse confirmation : confirmations) {
            if ("Pending".equals(confirmation.getStatus())) {
                response.sendRedirect(request.getContextPath() + "/booking/payment?ids=" + rawIds);
                return;
            }
        }
        BigDecimal total = confirmations.stream().map(BookingConfirmationResponse::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paid = confirmations.stream().map(BookingConfirmationResponse::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BookingConfirmationResponse first = confirmations.get(0);
        request.setAttribute("confirmations", confirmations);
        request.setAttribute("grandTotal", total);
        request.setAttribute("grandPaid", paid);
        request.setAttribute("grandSubtotal", confirmations.stream().map(BookingConfirmationResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        request.setAttribute("grandTax", confirmations.stream().map(BookingConfirmationResponse::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        request.setAttribute("grandService", confirmations.stream()
                .map(BookingConfirmationResponse::getServiceChargeAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        PricingPolicy confirmationPolicy = villaService.getPricingPolicy();
        request.setAttribute("taxPercent", confirmationPolicy.getTaxLabel());
        request.setAttribute("servicePercent", confirmationPolicy.getServiceChargeLabel());
        request.setAttribute("grandBalance", total.subtract(paid));
        request.setAttribute("checkInText", display(first.getCheckIn()));
        request.setAttribute("checkOutText", display(first.getCheckOut()));
        request.setAttribute("bookingStep", 5);
        request.getRequestDispatcher("/views/booking/booking-confirmation.jsp").forward(request, response);
    }

    // ===== Tiện ích: đọc và kiểm tra tham số request =====

    /**
     * Đọc số khách và số trẻ em của từng villa từ các tham số lặp; hỗ trợ cả tên tham số cũ.
     * Mỗi villa phải có tối thiểu một người lớn và tổng số villa không vượt giới hạn đặt.
     */
    private List<int[]> parseSlots(HttpServletRequest request) {
        List<int[]> slots = new ArrayList<>();
        String[] totals = request.getParameterValues("roomGuests");
        String[] kids = request.getParameterValues("roomChildren");
        if (totals != null) {
            for (int i = 0; i < totals.length; i++) {
                int total = boundedGuests(parsePositiveInt(totals[i], "guest count"));
                int children = kids != null && i < kids.length && !isBlank(kids[i])
                        ? Integer.parseInt(kids[i].trim()) : 0;
                slots.add(new int[]{total, boundedChildren(children, total)});
            }
        }
        if (slots.isEmpty()) {
            String legacy = request.getParameter("guestCount");
            slots.add(new int[]{isBlank(legacy) ? 2
                    : boundedGuests(parsePositiveInt(legacy, "guest count")), 0});
        }
        if (slots.size() > MAX_ROOMS) {
            throw new BusinessException("M2-001", "You can book up to " + MAX_ROOMS + " villas at once.", 400);
        }
        return slots;
    }

    private static int boundedChildren(int children, int total) {
        if (children < 0 || children > total - 1) {
            throw new BusinessException("M2-001", "Each villa needs at least one adult.", 400);
        }
        return children;
    }

    private static void exposeSlots(HttpServletRequest request, List<int[]> slots) {
        List<Integer> guests = new ArrayList<>();
        List<Integer> children = new ArrayList<>();
        for (int[] slot : slots) {
            guests.add(slot[0]);
            children.add(slot[1]);
        }
        request.setAttribute("slotGuests", guests);
        request.setAttribute("slotChildren", children);
    }

    private int boundedGuests(int guests) {
        if (guests > MAX_GUESTS_PER_ROOM) {
            throw new BusinessException("M2-001",
                    "A villa can host up to " + MAX_GUESTS_PER_ROOM + " guests.", 400);
        }
        return guests;
    }

    /**
     * Giải mã các lựa chọn villa/gói từ token lặp trên URL hoặc bộ tham số cũ của trang tóm tắt.
     * Mỗi token được kiểm tra ID, số khách và số trẻ em trước khi dùng tiếp.
     */
    private List<int[]> parseRoomTokens(HttpServletRequest request) {
        List<int[]> tokens = new ArrayList<>();
        String[] values = request.getParameterValues("room");
        if (values != null) {
            for (String value : values) {
                String[] parts = value.split(":");
                if (parts.length != 3 && parts.length != 4) {
                    throw new BusinessException("M2-001", "Invalid villa selection.", 400);
                }
                int category = parsePositiveInt(parts[0], "villa category");
                int pkg = Integer.parseInt(parts[1].trim());
                int guests = boundedGuests(parsePositiveInt(parts[2], "guest count"));
                int children = parts.length == 4 ? Integer.parseInt(parts[3].trim()) : 0;
                if (pkg < 1) {
                    throw new BusinessException("M2-001", "Invalid package.", 400);
                }
                tokens.add(new int[]{category, pkg, guests, boundedChildren(children, guests)});
            }
        } else if (!isBlank(request.getParameter("villaCategoryId"))
                && !isBlank(request.getParameter("packageId"))
                && !isBlank(request.getParameter("guestCount"))
                && "/booking/summary".equals(request.getServletPath())) {
            tokens.add(new int[]{
                parsePositiveInt(request.getParameter("villaCategoryId"), "villa category"),
                Integer.parseInt(request.getParameter("packageId").trim()),
                boundedGuests(parsePositiveInt(request.getParameter("guestCount"), "guest count")), 0});
        }
        if (tokens.size() > MAX_ROOMS) {
            throw new BusinessException("M2-001", "You can book up to " + MAX_ROOMS + " villas at once.", 400);
        }
        return tokens;
    }

    private CreateBookingRequest readBookingRequest(HttpServletRequest request) {
        CreateBookingRequest booking = new CreateBookingRequest();
        booking.setCheckIn(parseDate(request.getParameter("checkIn"), "Check-in date"));
        booking.setCheckOut(parseDate(request.getParameter("checkOut"), "Check-out date"));
        booking.setTitle(request.getParameter("title"));
        booking.setFirstName(request.getParameter("firstName"));
        booking.setSurname(request.getParameter("surname"));
        booking.setPhoneCode(request.getParameter("phoneCode"));
        booking.setPhone(request.getParameter("phone"));
        booking.setEmail(request.getParameter("email"));
        booking.setCountry(request.getParameter("country"));
        booking.setSpecialRequest(request.getParameter("specialRequest"));

        List<int[]> tokens = parseRoomTokens(request);
        if (tokens.isEmpty()) {
            throw new BusinessException("M2-001", "Please select at least one villa.", 400);
        }
        for (int i = 0; i < tokens.size(); i++) {
            int[] token = tokens.get(i);
            BookingRoomRequest room = new BookingRoomRequest();
            room.setVillaCategoryId(token[0]);
            room.setPackageId(token[1]);
            room.setGuestCount(token[2]);
            room.setChildCount(token[3]);
            for (int j = 0; j < token[2]; j++) {
                String title = request.getParameter("guestTitle_" + i + "_" + j);
                String first = request.getParameter("guestFirst_" + i + "_" + j);
                String surname = request.getParameter("guestSurname_" + i + "_" + j);
                String type = request.getParameter("guestType_" + i + "_" + j);
                if (isBlank(first) || isBlank(surname) || !TITLES.contains(title)
                        || !TRAVELER_TYPES.contains(type)) {
                    room.getGuestNames().add("");
                } else {
                    room.getGuestNames().add(title + " " + first.trim() + " " + surname.trim()
                            + " (" + type + ")");
                }
            }
            booking.getRooms().add(room);
        }
        return booking;
    }

    // ===== Tiện ích: dựng dữ liệu hiển thị cho JSP =====

    /** Ghép ảnh đại diện với các ảnh nổi bật để JSP dựng băng chuyền trên thẻ loại villa. */
    private List<String> cardImages(VillaCategory category) throws SQLException {
        List<String> paths = new ArrayList<>();
        if (category.getImagePath() != null && !category.getImagePath().isBlank()) {
            paths.add(category.getImagePath());
        }
        for (VillaCategoryImage image : villaService.getImages(category.getVillaCategoryId())) {
            if ("Highlight".equals(image.getImageRole()) && !paths.contains(image.getImagePath())) {
                paths.add(image.getImagePath());
            }
        }
        return paths;
    }

    /** Đối chiếu lựa chọn với dữ liệu gốc, kiểm tra còn bán và tính lại giá từng villa cho kỳ lưu trú. */
    private List<RoomSelectionResponse> buildSelections(List<int[]> tokens, LocalDate checkIn, LocalDate checkOut,
                                                        int nights) throws SQLException {
        List<RoomSelectionResponse> result = new ArrayList<>();
        PricingPolicy policy = villaService.getPricingPolicy();
        for (int[] token : tokens) {
            VillaCategory category = villaService.getCategoryById(token[0]);
            if (category == null) {
                throw new BusinessException("M2-004",
                        "Villa category not found or no longer available.", 404);
            }
            if (token[2] > category.getMaxOccupancy()) {
                throw new BusinessException("M2-006",
                        "This villa category cannot accommodate the selected number of guests.", 409);
            }
            RetreatPackage pkg = packageService.getPackageById(token[1]);
            if (pkg == null) {
                throw new BusinessException("M2-002",
                        "Package not found or no longer available.", 404);
            }
            PackageVillaRate villaRate = packageService.getRate(pkg.getPackageId(), category.getVillaCategoryId());
            BigDecimal netRate = PackageStayPolicy.netRate(pkg, villaRate, category);
            if (netRate == null) {
                throw new BusinessException("M2-008", "This package is not sold in the selected villa.", 409);
            }
            if (!PackageStayPolicy.fitsLength(pkg, nights)) {
                throw new BusinessException("M2-007", (pkg.isPerStay()
                        ? "This package is sold for exactly " : "This package requires a minimum stay of ")
                        + pkg.getDurationDays() + " nights.", 409);
            }
            if (!PackageStayPolicy.withinValidity(pkg, checkIn, checkOut)) {
                throw new BusinessException("M2-009", "This package is not available for the selected dates.", 409);
            }
            String packageName = pkg.getPackageName();
            PriceQuote quote = BookingPriceCalculator.quote(netRate, pkg.isPerStay(), nights, policy);
            result.add(new RoomSelectionResponse(category.getVillaCategoryId(), category.getCategoryName(),
                    token[1], packageName, token[2], token[3], nights, quote,
                    pkg.getCancellationPolicy()));
        }
        return result;
    }

    private void populateSummary(HttpServletRequest request) throws SQLException {
        LocalDate checkIn = parseDate(request.getParameter("checkIn"), "Check-in date");
        LocalDate checkOut = parseDate(request.getParameter("checkOut"), "Check-out date");
        int nights = StayDatePolicy.validateStay(checkIn, checkOut, LocalDate.now());
        List<int[]> tokens = parseRoomTokens(request);
        if (tokens.isEmpty()) {
            throw new BusinessException("M2-001", "Please select at least one villa.", 400);
        }
        List<RoomSelectionResponse> selections = buildSelections(tokens, checkIn, checkOut, nights);
        BigDecimal total = selections.stream().map(RoomSelectionResponse::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal subtotal = selections.stream().map(RoomSelectionResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxes = selections.stream().map(RoomSelectionResponse::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal serviceCharges = selections.stream().map(RoomSelectionResponse::getServiceChargeAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Điền sẵn thông tin người đặt từ tài khoản; nếu đang dựng lại form thì ưu tiên dữ liệu vừa POST.
        String firstName = "";
        String surname = "";
        String phone = "";
        String email = "";
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") instanceof AccountResponse) {
            AccountResponse account = (AccountResponse) session.getAttribute("user");
            String fullName = account.getFullName() == null ? "" : account.getFullName().trim();
            int cut = fullName.lastIndexOf(' ');
            firstName = cut < 0 ? fullName : fullName.substring(0, cut);
            surname = cut < 0 ? "" : fullName.substring(cut + 1);
            phone = account.getPhone() == null ? "" : account.getPhone();
            email = account.getEmail() == null ? "" : account.getEmail();
        }
        request.setAttribute("prefillFirstName", firstName);
        request.setAttribute("prefillSurname", surname);
        request.setAttribute("prefillPhone", phone);
        request.setAttribute("prefillEmail", email);

        request.setAttribute("selections", selections);
        request.setAttribute("grandTotal", total);
        // Với lựa chọn đặt cọc, hiển thị số tiền cần trả ngay và phần số dư dự kiến thu tại quầy khi check-in.
        BigDecimal deposit = selections.stream().map(sel -> PaymentOption.DEPOSIT.amountOf(sel.getTotal()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        request.setAttribute("grandDeposit", deposit);
        request.setAttribute("grandDepositBalance", total.subtract(deposit));
        request.setAttribute("grandSubtotal", subtotal);
        request.setAttribute("grandTax", taxes);
        request.setAttribute("grandService", serviceCharges);
        PricingPolicy summaryPolicy = villaService.getPricingPolicy();
        request.setAttribute("taxPercent", summaryPolicy.getTaxLabel());
        request.setAttribute("servicePercent", summaryPolicy.getServiceChargeLabel());
        request.setAttribute("titles", TITLES);
        request.setAttribute("travelerTypes", TRAVELER_TYPES);
        request.setAttribute("phoneCodes", PHONE_CODES);
        request.setAttribute("countries", COUNTRIES);
        request.setAttribute("canAddRoom", selections.size() < MAX_ROOMS);
        populateStay(request, checkIn, checkOut, nights);
    }

    private void populateStay(HttpServletRequest request, LocalDate checkIn, LocalDate checkOut, int nights) {
        request.setAttribute("checkIn", checkIn);
        request.setAttribute("checkOut", checkOut);
        request.setAttribute("checkInText", display(checkIn));
        request.setAttribute("checkOutText", display(checkOut));
        request.setAttribute("nights", nights);
    }

    private static String summaryUrl(LocalDate checkIn, LocalDate checkOut, List<int[]> tokens) {
        StringBuilder url = new StringBuilder("/booking/summary?checkIn=").append(checkIn)
                .append("&checkOut=").append(checkOut);
        for (int[] token : tokens) {
            url.append("&room=").append(token[0]).append(':').append(token[1]).append(':')
                    .append(token[2]).append(':').append(token[3]);
        }
        return url.toString();
    }

    private static String display(LocalDate date) {
        return date.format(DISPLAY_DATE);
    }

    // ===== Tiện ích: xác thực quyền Guest =====

    private boolean requireGuest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null
                || !(session.getAttribute("accountId") instanceof Integer)) {
            String continuation = buildSummaryContinuation(request);
            String loginUrl = request.getContextPath() + "/auth/login";
            if (continuation != null) {
                loginUrl += "?continue=" + URLEncoder.encode(continuation, StandardCharsets.UTF_8);
            }
            response.sendRedirect(loginUrl);
            return false;
        }

        String role = (String) session.getAttribute("role");
        if (!RoleName.GUEST.getDbName().equalsIgnoreCase(role)
                && !RoleName.GUEST.name().equalsIgnoreCase(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Only guest accounts can start a booking.");
            return false;
        }
        return true;
    }

    /** Tạo URL tiếp tục wizard sau đăng nhập; giá trị được lọc để chỉ cho phép điều hướng nội bộ. */
    private String buildSummaryContinuation(HttpServletRequest request) {
        if (!"/booking/summary".equals(request.getServletPath())) {
            return null;
        }
        try {
            String checkIn = request.getParameter("checkIn");
            String checkOut = request.getParameter("checkOut");
            List<int[]> tokens = parseRoomTokens(request);
            if (checkIn == null || !checkIn.matches("\\d{4}-\\d{2}-\\d{2}")
                    || checkOut == null || !checkOut.matches("\\d{4}-\\d{2}-\\d{2}")
                    || tokens.isEmpty()) {
                return null;
            }
            return summaryUrl(LocalDate.parse(checkIn), LocalDate.parse(checkOut), tokens);
        } catch (BusinessException | NumberFormatException | DateTimeParseException e) {
            return null;
        }
    }

    // ===== Tiện ích: chuyển đổi kiểu dữ liệu cơ bản =====

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private int parsePositiveInt(String value, String fieldName) {
        if (value == null) {
            throw new BusinessException("M2-001", "Missing " + fieldName + ".", 400);
        }
        int parsed = Integer.parseInt(value.trim());
        if (parsed < 1) {
            throw new BusinessException("M2-001", "Invalid " + fieldName + ".", 400);
        }
        return parsed;
    }

    private LocalDate parseDate(String value, String label) {
        if (isBlank(value)) {
            throw new BusinessException("M2-001", label + " is required.", 400);
        }
        return LocalDate.parse(value.trim());
    }
}
