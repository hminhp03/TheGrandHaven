package com.grandhaven.controller.booking;

import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.dto.response.VillaCatalogResponse;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.model.VillaCategoryImage;
import com.grandhaven.service.VillaService;
import com.grandhaven.service.impl.VillaServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC06 — Điều phối việc duyệt danh mục loại villa và xem thông tin một loại villa.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC06
 * <p>BR: Data BR #8 — giới hạn sức chứa theo cấu hình loại villa
 *
 * <p>Luồng xử lý: gọi VillaService lấy danh mục/chi tiết, chuyển dữ liệu mô tả, ảnh và tiện nghi
 * sang JSP; Servlet không truy cập cơ sở dữ liệu trực tiếp.
 * @author Student 2
 */
@WebServlet(name = "BrowseVillaServlet",
        urlPatterns = {"/villas", "/villas/detail"})
public class BrowseVillaServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(BrowseVillaServlet.class.getName());

    private final VillaService villaService = new VillaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // URL chi tiết cần kiểm tra ID và tải riêng dữ liệu ảnh, tiện nghi, mô tả của loại villa đó.
            if ("/villas/detail".equals(request.getServletPath())) {
                showVillaDetail(request, response);
                return;
            }

            // Catalog chỉ đọc villa_category đang hoạt động, rồi forward DTO/entity đã nạp sang JSP.
            showCatalog(request);
            request.getRequestDispatcher("/views/booking/villa-catalog.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC06: Could not load villa catalog", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("error",
                    "The villa catalog is temporarily unavailable. Please try again later.");
            if ("/villas/detail".equals(request.getServletPath())) {
                request.getRequestDispatcher("/views/booking/booking-error.jsp")
                        .forward(request, response);
            } else {
                request.setAttribute("categories", List.of());
                request.setAttribute("catalog", new VillaCatalogResponse());
                request.getRequestDispatcher("/views/booking/villa-catalog.jsp")
                        .forward(request, response);
            }
        }
    }

    /**
     * UC06: tải danh mục giới thiệu của mọi loại villa đang hoạt động.
     * Tìm kiếm và lọc tồn kho được xử lý ở các bước đặt phòng, không áp dụng tại trang giới thiệu.
     */
    private void showCatalog(HttpServletRequest request) throws SQLException {
        VillaCatalogResponse catalog =
                villaService.searchCatalog(new VillaSearchCriteria(), null, null, false);
        // categories bắt nguồn từ villa_category; catalog chứa tập kết quả và dữ liệu bổ sung do Service lắp ghép.
        request.setAttribute("categories", catalog.getCategories());
        request.setAttribute("catalog", catalog);
    }

    /**
     * Kiểm tra mã loại villa, lấy nội dung chi tiết và sắp xếp ảnh nổi bật trước ảnh thư viện
     * để JSP dựng đúng nội dung trang giới thiệu.
     */
    private void showVillaDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        int categoryId;
        try {
            categoryId = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid villa category id.");
            return;
        }
        if (categoryId < 1) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid villa category id.");
            return;
        }

        VillaCategory villaCategory = villaService.getCategoryById(categoryId);
        if (villaCategory == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Villa category not found or no longer available.");
            return;
        }
        // villaCategory map bảng villa_category; các đoạn mô tả tách từ cột text để JSP hiển thị theo từng khối.
        request.setAttribute("villaCategory", villaCategory);
        request.setAttribute("overviewParagraphs", splitLines(villaCategory.getDescription()));
        request.setAttribute("featureLines", splitLines(villaCategory.getRoomFeatures()));

        // Mỗi dòng nội dung quyền lợi được giữ thành một đoạn riêng để JSP hiển thị nguyên cấu trúc.
        request.setAttribute("perkLines", splitLines(villaCategory.getPerksBenefits()));

        // Đưa ảnh được đánh dấu nổi bật lên đầu băng chuyền, sau đó nối các ảnh còn lại trong thư viện.
        List<String> carousel = new java.util.ArrayList<>();
        List<String> gallery = new java.util.ArrayList<>();
        for (VillaCategoryImage image : villaService.getImages(categoryId)) {
            // villa_category_image.image_role quyết định ảnh nổi bật hay ảnh thư viện, không lấy ảnh từ bảng villa vật lý.
            ("Highlight".equals(image.getImageRole()) ? carousel : gallery).add(image.getImagePath());
        }
        carousel.addAll(gallery);
        request.setAttribute("carouselImages", carousel);

        // Ưu tiên chuỗi thông tin tóm tắt do quản trị nhập; nếu thiếu thì dựng từ các cột dữ liệu định lượng.
        String viewFact = villaCategory.getViewType();
        String sleeping;
        String areaFact = villaCategory.getAreaSqm() + " m\u00B2";
        String guestsFact = villaCategory.getMaxOccupancy() + (villaCategory.getMaxOccupancy() == 1 ? " Guest" : " Guests");
        String[] facts = villaCategory.getKeyFacts() == null ? new String[0]
                : villaCategory.getKeyFacts().split("\\s*\u00B7\\s*");
        if (facts.length >= 4) {
            // key_facts là bản tóm tắt biên tập; khi đủ thành phần thì ưu tiên dữ liệu này thay vì tự suy diễn.
            viewFact = facts[0];
            sleeping = String.join(" \u00B7 ", java.util.Arrays.copyOfRange(facts, 1, facts.length - 2));
            areaFact = facts[facts.length - 2];
            guestsFact = facts[facts.length - 1];
        } else {
            // Nếu key_facts chưa đủ, dựng thông tin từ view/bedroom/bathroom/area/occupancy của villa_category.
            String bed = villaCategory.getBedConfiguration();
            boolean shortBed = bed != null && !bed.isBlank() && bed.length() <= 20;
            sleeping = shortBed ? bed
                    : villaCategory.getBedroomCount() + (villaCategory.getBedroomCount() == 1 ? " Bedroom" : " Bedrooms");
            if (!shortBed && villaCategory.getBathroomCount() != null) {
                sleeping += " \u00B7 " + villaCategory.getBathroomCount() + " Private "
                        + (villaCategory.getBathroomCount() == 1 ? "Bathroom" : "Bathrooms");
            }
        }
        request.setAttribute("viewFact", viewFact);
        request.setAttribute("sleepingFact", sleeping);
        request.setAttribute("areaFact", areaFact);
        request.setAttribute("guestsFact", guestsFact);
        request.setAttribute("newLine", "\n");

        // Nạp catalog lại qua Service và loại villa hiện tại để tạo danh sách gợi ý liên quan.
        request.setAttribute("otherVillas", villaService.searchCatalog(
                new com.grandhaven.dto.request.VillaSearchCriteria(), null, null, false)
                .getCategories().stream()
                .filter(c -> c.getVillaCategoryId() != categoryId)
                .collect(java.util.stream.Collectors.toList()));
        request.getRequestDispatcher("/views/booking/villa-catalog-detail.jsp")
                .forward(request, response);
    }

    /** Tách danh sách lưu theo ký tự xuống dòng thành các mục không rỗng để hiển thị riêng biệt. */
    private static List<String> splitLines(String text) {
        List<String> lines = new java.util.ArrayList<>();
        if (text != null) {
            for (String line : text.split("\\R")) {
                if (!line.isBlank()) {
                    lines.add(line.trim());
                }
            }
        }
        return lines;
    }
}
