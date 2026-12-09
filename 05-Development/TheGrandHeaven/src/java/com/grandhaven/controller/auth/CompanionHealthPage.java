package com.grandhaven.controller.auth;

import com.grandhaven.controller.spa.SpaComponents;
import com.grandhaven.controller.spa.SpaLocaleFilter;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.dto.response.CompanionHealthResponse;
import com.grandhaven.dto.response.HealthProfileResponse;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.service.CompanionHealthService;
import com.grandhaven.service.impl.CompanionHealthServiceImpl;
import com.grandhaven.service.impl.HealthIdentityServiceImpl;
import com.grandhaven.spa.support.SpaCsrf;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Nạp dữ liệu "chọn gói → chọn khách" vào trang nhập hồ sơ sức khỏe ({@code health-profile-edit.jsp}). Chỉ BỔ SUNG
 * attribute cho request; không đổi attribute nào của {@link HealthProfileServlet}, trừ khi đã chọn một khách đi cùng
 * thì danh sách "đã khai" là của khách đó.
 *
 * <p>Attribute đặt cho JSP: {@code companion} ({@link CompanionHealthResponse}), {@code L} (chuỗi VI/EN),
 * {@code hcCompanionMode}, {@code hcId*} (khối Profile Identity), {@code hcMessage}, {@code hcError}; ở chế độ khách đi
 * cùng thì {@code physicalList / dietaryList / allergyList} là hồ sơ của khách đó.
 *
 * <p>Layer: Controller helper
 * <p>Module: 1
 * <p>UC: UC02, UC05
 * <p>BR: BR-03, BR-04
 *
 * @author TheGrandHaven Team
 */
final class CompanionHealthPage {

    private static final String SERVICE_KEY = CompanionHealthPage.class.getName() + ".service";

    private CompanionHealthPage() {
    }

    static CompanionHealthService service(ServletContext context) {
        Object cached = context.getAttribute(SERVICE_KEY);
        if (cached instanceof CompanionHealthService existing) {
            return existing;
        }
        CompanionHealthService created = new CompanionHealthServiceImpl(SpaComponents.get(context).guest());
        context.setAttribute(SERVICE_KEY, created);
        return created;
    }

    static void populate(HttpServletRequest request, HttpSession session, ServletContext context, int accountId,
            int guestProfileId, AccountResponse account) {
        String siteLang = SpaI18n.normalize(String.valueOf(request.getAttribute("lang")));
        SpaI18n.set(siteLang == null ? SpaI18n.EN : siteLang);
        // UC02: Vẫn tải thông tin cá nhân trước khi nhận phòng hoặc khi thiếu danh sách người đi cùng.
        request.setAttribute("hcIdName", account == null ? "" : account.getFullName());
        request.setAttribute("hcIdEmail", account == null ? "" : account.getEmail());
        request.setAttribute("hcIdContact", account == null ? "" : account.getPhone());
        MyBookingCardDto identityStay = null;
        try {
            identityStay = new HealthIdentityServiceImpl().findStay(accountId, parseId(request.getParameter("bookingId")));
            setBookingIdentity(request, identityStay);
        } catch (Exception e) {
            context.log("Health profile: unable to load owned booking identity", e);
        }
        try {
            // Từ trang này sang các màn của Module 3 vẫn giữ đúng ngôn ngữ đang chọn trên site
            session.setAttribute(SpaLocaleFilter.SESSION_KEY, SpaI18n.lang());
            Integer bookingId = parseId(request.getParameter("bookingId"));
            Integer declarationId = parseId(request.getParameter("declarationId"));
            CompanionHealthResponse view = service(context).view(accountId, guestProfileId, bookingId, declarationId);
            // Người đăng nhập có nằm trong gói này không? Nếu không thì không có mục "Chính tôi" trong danh sách khách
            boolean meInPackage = false;
            for (CompanionHealthResponse.Room room : view.getRooms()) {
                for (CompanionHealthResponse.Person person : room.getPeople()) {
                    meInPackage |= person.isSelf();
                }
            }
            if (!meInPackage && declarationId == null && view.getStay() != null && view.getSelected() == null) {
                // Mở thẳng khách đầu tiên của gói thay vì hồ sơ của chính mình
                for (CompanionHealthResponse.Room room : view.getRooms()) {
                    for (CompanionHealthResponse.Person person : room.getPeople()) {
                        if (person.isEditable() && declarationId == null) {
                            declarationId = person.getDeclarationId();
                        }
                    }
                }
                if (declarationId != null) {
                    view = service(context).view(accountId, guestProfileId, view.getStay().getBookingId(), declarationId);
                }
            }
            request.setAttribute("hcMeInPackage", meInPackage);
            request.setAttribute("hcSelfLocked", selfLocked(context, accountId));

            request.setAttribute("companion", view);
            request.setAttribute("L", SpaI18n.messages());
            request.setAttribute("spaLang", SpaI18n.lang());
            SpaCsrf.ensure(session);

            String msg = request.getParameter("hcMsg");
            if ("saved".equals(msg) || "deleted".equals(msg) || "itemDeleted".equals(msg) || "guestDeleted".equals(msg)) {
                request.setAttribute("hcMessage", SpaI18n.t("hc.msg." + msg));
            }
            String err = request.getParameter("hcErr");
            if (err != null && err.startsWith("hc.err.") && SpaI18n.messages().containsKey(err)) {
                request.setAttribute("hcError", SpaI18n.t(err));
            }

            MyBookingCardDto stay = view.getStay();
            if (stay == null || (identityStay != null && identityStay.getBookingId() == stay.getBookingId())) {
                stay = identityStay;
            }
            setBookingIdentity(request, stay);
            String accountName = account == null ? "" : account.getFullName();
            String accountEmail = account == null ? "" : account.getEmail();
            if (view.getSelected() != null) {
                request.setAttribute("hcCompanionMode", Boolean.TRUE);
                request.setAttribute("hcIdName", view.getSelected().getName());
                // Khách đi cùng không có e-mail trong bản khai → hiện e-mail của người đã đặt / khai hộ
                request.setAttribute("hcIdEmail", accountEmail);
                request.setAttribute("hcIdContact", accountName);
                split(request, view.getRecords());
            } else {
                request.setAttribute("hcIdName", accountName);
                request.setAttribute("hcIdEmail", accountEmail);
                request.setAttribute("hcIdContact", account == null || account.getPhone() == null ? "" : account.getPhone());
            }
        } catch (Exception e) {
            // Trang vẫn dùng được cho hồ sơ của chính mình, nhưng phải thấy được lỗi (log + thông báo trên trang)
            context.log("CompanionHealthPage.populate failed: " + e, e);
            request.removeAttribute("companion");
            request.setAttribute("L", SpaI18n.messages());
            request.setAttribute("hcPickerError", Boolean.TRUE);
        }
        // KHÔNG clear SpaI18n ở đây: "L" là map đọc chuỗi theo ngôn ngữ của luồng tại lúc JSP hiển thị, clear sớm thì
        // JSP luôn ra tiếng Việt. Servlet gọi hàm này phải SpaI18n.clear() sau khi forward xong.
    }

    static void populateOverview(HttpServletRequest request, ServletContext context, int accountId, int guestProfileId) {
        // Hộp xoá có thể gửi form xoá hồ sơ của khách đi cùng nên trang phải có sẵn mã CSRF
        SpaCsrf.ensure(request.getSession());
        try {
            request.setAttribute("hcCompanionData", service(context).declaredProfiles(accountId, guestProfileId));
        } catch (Exception e) {
            context.log("CompanionHealthPage.populateOverview failed: " + e, e);
        }
        try {
            // Danh sách chọn người cần xoá trong hộp xoá dữ liệu (chính mình luôn có; khách đi cùng nếu có dữ liệu)
            request.setAttribute("hcDeleteTargets", service(context).deleteTargets(accountId, guestProfileId));
        } catch (Exception e) {
            context.log("CompanionHealthPage.populateOverview (delete targets) failed: " + e, e);
        }
        try {
            // Chủ tài khoản cũng phải có gói + phòng sau tên, giống khách đi cùng
            java.util.List<?> selfStays = service(context).selfStays(guestProfileId);
            request.setAttribute("hcSelfStays", selfStays);
            context.log("CompanionHealthPage.populateOverview: account-holder stays = " + selfStays.size());
        } catch (Exception e) {
            context.log("CompanionHealthPage.populateOverview (self stays) failed: " + e, e);
        }
        request.setAttribute("hcSelfLocked", selfLocked(context, accountId));
    }

    static boolean selfLocked(ServletContext context, int accountId) {
        return selfLocked(context, accountId, false);
    }

    static boolean selfLocked(ServletContext context, int accountId, boolean failClosed) {
        try {
            return service(context).selfStayInProgress(accountId);
        } catch (Exception e) {
            context.log("CompanionHealthPage.selfLocked failed: " + e, e);
            return failClosed;
        }
    }

    private static String describe(Throwable e) {
        StringBuilder out = new StringBuilder(e.getClass().getSimpleName());
        if (e.getMessage() != null) {
            out.append(": ").append(e.getMessage());
        }
        int shown = 0;
        for (StackTraceElement frame : e.getStackTrace()) {
            if (frame.getClassName().startsWith("com.grandhaven.") && shown < 2) {
                out.append(" @ ").append(frame.getClassName().substring("com.grandhaven.".length()))
                        .append('.').append(frame.getMethodName()).append(':').append(frame.getLineNumber());
                shown++;
            }
        }
        return out.toString();
    }

    private static void split(HttpServletRequest request, List<HealthProfileResponse> records) {
        List<HealthProfileResponse> physical = new ArrayList<>();
        List<HealthProfileResponse> dietary = new ArrayList<>();
        List<HealthProfileResponse> allergy = new ArrayList<>();
        for (HealthProfileResponse record : records) {
            String category = record.getDataCategory();
            if ("PHYSICAL_CONDITION".equals(category)) {
                physical.add(record);
            } else if ("DIETARY_PREFERENCE".equals(category)) {
                dietary.add(record);
            } else if ("FOOD_ALLERGY".equals(category)) {
                allergy.add(record);
            }
        }
        request.setAttribute("physicalList", physical);
        request.setAttribute("dietaryList", dietary);
        request.setAttribute("allergyList", allergy);
    }

    private static void setBookingIdentity(HttpServletRequest request, MyBookingCardDto stay) {
        request.setAttribute("hcIdBooking", stay == null ? "" : stay.getBookingCode());
        request.setAttribute("hcIdArrival", stay == null ? "" : arrival(stay.getCheckIn()));
        request.setAttribute("hcIdVilla", stay == null ? "" : stay.getCategoryName());
        request.setAttribute("hcIdVillaNumber", stay == null ? "" : stay.getVillaNumber());
    }

    private static String arrival(LocalDate date) {
        if (date == null) {
            return "";
        }
        return SpaI18n.isEnglish()
                ? date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
                : date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    static Integer parseId(String value) {
        if (value == null || !value.matches("\\d{1,9}")) {
            return null;
        }
        return Integer.valueOf(value);
    }
}
