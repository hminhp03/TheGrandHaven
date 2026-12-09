package com.grandhaven.controller.admin;

import com.grandhaven.controller.booking.VillaSearchParams;
import com.grandhaven.dto.request.VillaFilter;
import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.dto.response.VillaCatalogResponse;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.model.MenuItem;
import com.grandhaven.model.SpaService;
import com.grandhaven.model.Villa;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.service.MasterDataService;
import com.grandhaven.service.ImageStorageService;
import com.grandhaven.service.impl.ImageStorageServiceImpl;
import com.grandhaven.service.impl.MasterDataServiceImpl;
import com.grandhaven.util.CsrfTokens;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller quản lý danh mục villa, spa, gói nghỉ dưỡng và thực đơn (UC04).
 *
 * Layer: Controller
 * Module: 1
 * UC: UC04, UC16
 * BR: BR-03
 * @author TheGrandHaven Team
 */
@WebServlet({"/admin/master-data", "/admin/master-data/save", "/admin/master-data/toggle"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class MasterDataServlet extends HttpServlet {

    // Các tab được hỗ trợ; itemType trong form được quy đổi về một trong các tab này.
    private static final java.util.Set<String> TABS = java.util.Set.of("villa", "inventory", "spa", "retreat", "food");

    // Service xử lý nghiệp vụ; tiện ích ảnh chỉ chịu trách nhiệm lưu file upload.
    private final MasterDataService masterDataService = new MasterDataServiceImpl();
    private final ImageStorageService imageStorageService = new ImageStorageServiceImpl();

    @Override
    // GET /admin/master-data: kiểm tra quyền, nạp các danh mục và chuyển dữ liệu cho JSP quản trị.
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Không có session đăng nhập thì đưa người dùng về trang Login.
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        // Chỉ Admin/Manager được xem trang quản lý danh mục.
        String roleStr = (String) session.getAttribute("role");
        if (roleStr == null || (!roleStr.equalsIgnoreCase("ADMIN") && !roleStr.equalsIgnoreCase("MANAGER"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản lý Master Data.");
            return;
        }

        try {
            // Chọn tab hợp lệ; nếu URL không có tab thì suy ra từ itemType của thao tác vừa thực hiện.
            String activeTab = request.getParameter("tab");
            if (activeTab == null || !TABS.contains(activeTab)) {
                activeTab = tabFor(request.getParameter("itemType"));
            }
            request.setAttribute("activeTab", activeTab);



            VillaSearchCriteria criteria = VillaSearchParams.criteria(request);
            String status = request.getParameter("status");
            criteria.setActive("active".equals(status) ? Boolean.TRUE : "retired".equals(status) ? Boolean.FALSE : null);
            // Service nạp dữ liệu cho các tab; DAO bên dưới đọc bảng danh mục tương ứng.
            VillaCatalogResponse catalog = masterDataService.searchVillaCategories(criteria);
            List<VillaCategory> villaCategories =
                    masterDataService.searchVillaCategories(new VillaSearchCriteria()).getCategories();
            request.setAttribute("catalog", catalog);
            request.setAttribute("criteria", criteria);
            request.setAttribute("statusFilter", status == null ? "" : status);
            request.setAttribute("amenityOptions", masterDataService.getAmenityOptions());
            request.setAttribute("villaCount", masterDataService.searchVillas(unfilteredVillas()).getTotal());


            VillaFilter villaFilter = VillaSearchParams.villaFilter(request, true);
            request.setAttribute("villaFilter", villaFilter);
            request.setAttribute("inventory", masterDataService.searchVillas(villaFilter));
            List<SpaService> spaServices = masterDataService.getAllSpaServices();
            List<RetreatPackage> retreatPackages = masterDataService.getAllRetreatPackages();
            List<MenuItem> menuItems = masterDataService.getAllMenuItems();

            request.setAttribute("villaCategories", villaCategories);
            request.setAttribute("spaServices", spaServices);
            request.setAttribute("retreatPackages", retreatPackages);
            request.setAttribute("menuItems", menuItems);

            localizeFeedback(request);
            // Forward giữ các request attribute để JSP hiển thị danh sách, bộ lọc và thông báo.
            request.getRequestDispatcher("/views/admin/master-data.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Lỗi tải dữ liệu tham chiếu: " + e.getMessage());
            localizeFeedback(request);
            request.getRequestDispatcher("/views/admin/master-data.jsp").forward(request, response);
        }
    }

    @Override
    // POST /admin/master-data: xử lý thêm/sửa hoặc bật/tắt một mục danh mục.
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // POST cần phiên đăng nhập và CSRF token hợp lệ trước khi thay đổi dữ liệu.
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        // Ngăn request ngoài form hợp lệ thực hiện thao tác thay đổi dữ liệu.
        if (!CsrfTokens.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Lưu accountId của Admin thao tác để ghi nhận audit log.
        int operatorId = (int) session.getAttribute("accountId");
        String path = request.getServletPath();
        // itemType chọn loại model/Service; path phân biệt lưu form với thao tác toggle trạng thái.
        String itemType = request.getParameter("itemType");
        boolean acknowledge = "true".equalsIgnoreCase(request.getParameter("acknowledgeImpact"));

        try {
            if ("/admin/master-data/toggle".equals(path)) {
                // Nhánh bật/tắt: dùng ID và trạng thái mới thay vì đọc toàn bộ form tạo/sửa.
                int targetId = Integer.parseInt(request.getParameter("targetId"));
                boolean newActive = Boolean.parseBoolean(request.getParameter("isActive"));

                if ("villa".equalsIgnoreCase(itemType)) {
                    masterDataService.toggleVillaCategory(targetId, newActive, acknowledge, operatorId);
                } else if ("spa".equalsIgnoreCase(itemType)) {
                    masterDataService.toggleSpaService(targetId, newActive, acknowledge, operatorId);
                } else if ("retreat".equalsIgnoreCase(itemType)) {
                    masterDataService.toggleRetreatPackage(targetId, newActive, acknowledge, operatorId);
                } else if ("unit".equalsIgnoreCase(itemType)) {
                    masterDataService.toggleVilla(targetId, newActive, operatorId);
                } else if ("food".equalsIgnoreCase(itemType)) {
                    masterDataService.toggleMenuItem(targetId, newActive, operatorId);
                }

                response.sendRedirect(request.getContextPath() + "/admin/master-data?tab=" + tabFor(itemType) + "&message=status_updated");
                return;
            }


            if ("villa".equalsIgnoreCase(itemType)) {
                // Hạng villa: form được ánh xạ thành VillaCategory; Service kiểm tra rồi gọi VillaCategoryDao.
                VillaCategory vc = new VillaCategory();
                String idStr = request.getParameter("villaCategoryId");
                if (idStr != null && !idStr.isEmpty() && !idStr.equals("0")) {
                    vc.setVillaCategoryId(Integer.parseInt(idStr));
                }
                vc.setCategoryName(request.getParameter("categoryName"));
                vc.setTagline(request.getParameter("tagline"));
                vc.setDisplayOrder(Integer.parseInt(request.getParameter("displayOrder")));
                String imagePath = safeImagePath(request.getParameter("imagePath"));
                Part imageFile = request.getPart("imageFile");
                if (imageFile != null && imageFile.getSize() > 0) {
                    // UC04: Lưu ảnh đã chọn trước khi lưu hạng villa.
                    imagePath = imageStorageService.storePublicImage(imageFile.getInputStream(),
                            imageFile.getContentType(), imageFile.getSize(),
                            getServletContext().getRealPath("/"));
                }
                vc.setImagePath(imagePath);
                vc.setDescription(request.getParameter("description"));
                vc.setViewType(request.getParameter("viewType"));
                vc.setBedConfiguration(request.getParameter("bedConfiguration"));
                vc.setMaxOccupancy(Integer.parseInt(request.getParameter("maxOccupancy")));
                vc.setBedroomCount(Integer.parseInt(request.getParameter("bedroomCount")));
                String baths = request.getParameter("bathroomCount");
                vc.setBathroomCount(baths == null || baths.isBlank() ? null : Integer.valueOf(baths.trim()));
                vc.setAreaSqm(Integer.parseInt(request.getParameter("areaSqm")));
                vc.setBasePricePerNight(new BigDecimal(request.getParameter("basePricePerNight")));
                vc.setRoomFeatures(request.getParameter("roomFeatures"));
                vc.setPerksBenefits(request.getParameter("perksBenefits"));
                vc.setKeyFacts(request.getParameter("keyFacts"));
                vc.setActive("true".equalsIgnoreCase(request.getParameter("isActive")) || "on".equalsIgnoreCase(request.getParameter("isActive")));

                masterDataService.saveVillaCategory(vc, amenitySelection(request), acknowledge, operatorId);

            } else if ("unit".equalsIgnoreCase(itemType)) {
                // Villa thực tế (inventory) khác hạng villa; lưu vào model Villa.
                Villa villa = new Villa();
                String idStr = request.getParameter("villaId");
                if (idStr != null && !idStr.isEmpty() && !idStr.equals("0")) {
                    villa.setVillaId(Integer.parseInt(idStr));
                }
                villa.setVillaNumber(request.getParameter("villaNumber"));
                villa.setVillaCategoryId(Integer.parseInt(request.getParameter("villaCategoryId")));
                villa.setNotes(blankToNull(request.getParameter("notes")));
                masterDataService.saveVilla(villa, operatorId);

            } else if ("spa".equalsIgnoreCase(itemType)) {
                // Dịch vụ Spa được ánh xạ thành SpaService để Service kiểm tra ràng buộc lịch Spa.
                SpaService ss = new SpaService();
                String idStr = request.getParameter("spaServiceId");
                if (idStr != null && !idStr.isEmpty() && !idStr.equals("0")) {
                    ss.setSpaServiceId(Integer.parseInt(idStr));
                }
                ss.setServiceName(request.getParameter("serviceName"));
                ss.setDescription(request.getParameter("description"));
                ss.setDurationMinutes(Integer.parseInt(request.getParameter("durationMinutes")));
                ss.setPrice(new BigDecimal(request.getParameter("price")));
                ss.setCategory(request.getParameter("category"));
                ss.setImagePath(imagePath(request, "spaImagePath", "spaImageFile"));
                ss.setActive("true".equalsIgnoreCase(request.getParameter("isActive")) || "on".equalsIgnoreCase(request.getParameter("isActive")));

                masterDataService.saveSpaService(ss, acknowledge, operatorId);

            } else if ("retreat".equalsIgnoreCase(itemType)) {
                // Gói nghỉ dưỡng được kiểm tra booking đang hoạt động trước khi ngừng bán.
                RetreatPackage rp = new RetreatPackage();
                String idStr = request.getParameter("packageId");
                if (idStr != null && !idStr.isEmpty() && !idStr.equals("0")) {
                    rp.setPackageId(Integer.parseInt(idStr));
                }
                rp.setPackageName(request.getParameter("packageName"));
                rp.setDescription(request.getParameter("description"));
                rp.setGoalCategory(request.getParameter("goalCategory"));
                rp.setDurationDays(Integer.parseInt(request.getParameter("durationDays")));
                rp.setTotalPrice(new BigDecimal(request.getParameter("totalPrice")));
                rp.setIncludedSpaSessions(Integer.parseInt(request.getParameter("includedSpaSessions")));
                rp.setIncludedMealPlan(request.getParameter("includedMealPlan"));
                rp.setImagePath(imagePath(request, "retreatImagePath", "retreatImageFile"));
                rp.setActive("true".equalsIgnoreCase(request.getParameter("isActive")) || "on".equalsIgnoreCase(request.getParameter("isActive")));

                masterDataService.saveRetreatPackage(rp, acknowledge, operatorId);
            } else if ("food".equalsIgnoreCase(itemType)) {
                // Món ăn thuộc danh mục thực đơn; Service/DAO kiểm tra trùng theo tên và bữa ăn.
                MenuItem item = new MenuItem();
                String idStr = request.getParameter("menuItemId");
                if (idStr != null && !idStr.isEmpty() && !idStr.equals("0")) {
                    item.setMenuItemId(Integer.parseInt(idStr));
                }
                item.setItemName(request.getParameter("itemName"));
                item.setDescription(blankToNull(request.getParameter("description")));
                item.setCategory(request.getParameter("category"));
                item.setMealType(request.getParameter("mealType"));
                item.setPrice(new BigDecimal(request.getParameter("price")));
                item.setAllergens(blankToNull(request.getParameter("allergens")));
                item.setDietaryTags(blankToNull(request.getParameter("dietaryTags")));
                item.setImagePath(imagePath(request, "foodImagePath", "foodImageFile"));
                item.setAvailable("true".equalsIgnoreCase(request.getParameter("isAvailable"))
                        || "on".equalsIgnoreCase(request.getParameter("isAvailable")));
                masterDataService.saveMenuItem(item, operatorId);
            }

            // Redirect về đúng tab sau khi lưu để tải lại dữ liệu mới từ database.
            response.sendRedirect(request.getContextPath() + "/admin/master-data?tab=" + tabFor(itemType) + "&message=item_saved");

        } catch (IllegalStateException e) {
            // Lỗi ràng buộc nghiệp vụ (ví dụ còn booking/dịch vụ) được trả về giao diện để Admin xử lý.
            if (e.getMessage() != null && e.getMessage().startsWith("IMPACT_WARNING:")) {
                String impactCount = e.getMessage().replace("IMPACT_WARNING:", "");
                request.setAttribute("impactWarningCount", impactCount);
                request.setAttribute("impactItemType", itemType);
                request.setAttribute("warningMessage", "Mục này hiện đang được sử dụng trong " + impactCount + " đặt phòng đang hoạt động. Bạn có chắc muốn tiếp tục lưu?");
            } else {
                request.setAttribute("error", e.getMessage());
            }
            doGet(request, response);
        } catch (Exception e) {
            // Lỗi dữ liệu/hệ thống: nạp lại trang và hiển thị thông báo thay vì mất ngữ cảnh tab.
            request.setAttribute("error", "Lỗi lưu dữ liệu: " + e.getMessage());
            doGet(request, response);
        }
    }

    private static void localizeFeedback(HttpServletRequest request) {
        String lang = request.getParameter("lang");
        if (lang == null && request.getSession(false) != null) {
            Object stored = request.getSession(false).getAttribute("lang");
            lang = stored == null ? "en" : stored.toString();
        }
        if (!"vi".equalsIgnoreCase(lang)) return;
        Object value = request.getAttribute("error");
        if (value == null) return;
        String message = value.toString()
                .replace("Bed and Breakfast is the basic package of every villa and cannot be deactivated.",
                        "Phòng & bữa sáng là gói cơ bản của mọi biệt thự và không thể ngừng hoạt động.")
                .replace("This item has unfinished bookings or services and cannot be deactivated.",
                        "Mục này đang có đặt phòng hoặc dịch vụ chưa hoàn tất, không thể ngừng hoạt động.")
                .replace("This item is missing or has unfinished orders and cannot be hidden.",
                        "Không tìm thấy mục hoặc mục đang có đơn chưa hoàn tất nên không thể ẩn.");
        request.setAttribute("error", message);
    }

    private static String tabFor(String itemType) {
        if ("unit".equalsIgnoreCase(itemType)) {
            return "inventory";
        }
        return itemType != null && TABS.contains(itemType) ? itemType : "villa";
    }

    private static Map<Integer, String> amenitySelection(HttpServletRequest request) {
        Map<Integer, String> selection = new LinkedHashMap<>();
        String[] ids = request.getParameterValues("amenityId");
        if (ids == null) {
            return selection;
        }
        List<String> optional = request.getParameterValues("optionalAmenityId") == null
                ? List.of() : List.of(request.getParameterValues("optionalAmenityId"));
        for (String id : ids) {
            selection.put(Integer.parseInt(id), optional.contains(id) ? "Optional" : "Included");
        }
        return selection;
    }

    private static VillaFilter unfilteredVillas() {
        VillaFilter filter = new VillaFilter();
        filter.setActive(Boolean.TRUE);
        filter.setPageSize(1);
        return filter;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String imagePath(HttpServletRequest request, String pathParameter, String fileParameter)
            throws IOException, ServletException {
        String storedPath = safeImagePath(request.getParameter(pathParameter));
        Part imageFile = request.getPart(fileParameter);
        if (imageFile == null || imageFile.getSize() == 0) {
            return storedPath;
        }
        // BR-03: Chỉ nhận ảnh tải lên sau khi Controller đã kiểm tra quyền.
        return imageStorageService.storePublicImage(imageFile.getInputStream(), imageFile.getContentType(),
                imageFile.getSize(), getServletContext().getRealPath("/"));
    }

    private static String safeImagePath(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String path = value.trim();
        return path.matches("images/(?:[A-Za-z0-9_-]{1,40}/){0,2}[A-Za-z0-9_-][A-Za-z0-9._-]{0,119}") ? path : null;
    }
}
