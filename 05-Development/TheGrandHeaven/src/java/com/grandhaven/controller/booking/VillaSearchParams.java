package com.grandhaven.controller.booking;

import com.grandhaven.dto.request.VillaFilter;
import com.grandhaven.dto.request.VillaSearchCriteria;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Đọc và chuẩn hóa tham số tìm kiếm/lọc dùng chung cho danh mục villa, bước chọn villa khi đặt chỗ và màn hình quản trị.
 * Giá trị lạ hoặc sai định dạng được bỏ qua thay vì làm hỏng request.
 *
 * <p>Layer: Controller (helper)
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06, UC07, UC09
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public final class VillaSearchParams {

    private static final Pattern AMENITY_CODE = Pattern.compile("[A-Z][A-Z0-9_]{0,39}");
    private static final Set<String> SORTS = Set.of(
            VillaSearchCriteria.SORT_RECOMMENDED, VillaSearchCriteria.SORT_PRICE_ASC,
            VillaSearchCriteria.SORT_PRICE_DESC, VillaSearchCriteria.SORT_CAPACITY,
            VillaSearchCriteria.SORT_SIZE);
    private static final Set<String> FRONT_DESK = Set.of(
            "Vacant", "Occupied", "Departure", "Expected Arrival", "Out of Order", "Out of Service");
    private static final Set<String> HOUSEKEEPING = Set.of("Clean", "Dirty");
    private static final BigDecimal PRICE_CAP = new BigDecimal("25766000000");

    private VillaSearchParams() {
    }

    /** Đọc từ khóa, sức chứa, phòng ngủ, khoảng giá, tiện nghi lặp và thứ tự sắp xếp từ query string. */
    public static VillaSearchCriteria criteria(HttpServletRequest request) {
        VillaSearchCriteria c = new VillaSearchCriteria();
        c.setKeyword(text(request.getParameter("q"), 100));
        c.setGuests(integer(request.getParameter("guests"), 1, 30));
        c.setMinBedrooms(integer(request.getParameter("bedrooms"), 1, 20));
        c.setMinPrice(money(request.getParameter("minPrice")));
        c.setMaxPrice(money(request.getParameter("maxPrice")));
        if (c.getMinPrice() != null && c.getMaxPrice() != null && c.getMinPrice().compareTo(c.getMaxPrice()) > 0) {
            BigDecimal swap = c.getMinPrice();
            c.setMinPrice(c.getMaxPrice());
            c.setMaxPrice(swap);
        }
        List<String> codes = new ArrayList<>();
        String[] raw = request.getParameterValues("amenity");
        if (raw != null) {
            for (String code : raw) {
                if (code != null && AMENITY_CODE.matcher(code.trim()).matches() && !codes.contains(code.trim())
                        && codes.size() < 10) {
                    codes.add(code.trim());
                }
            }
        }
        c.setAmenityCodes(codes);
        String sort = request.getParameter("sort");
        c.setSort(sort != null && SORTS.contains(sort) ? sort : VillaSearchCriteria.SORT_RECOMMENDED);
        return c;
    }

    /** Đọc từ khóa, loại villa, trạng thái lễ tân/buồng phòng, trạng thái hoạt động và số trang. */
    public static VillaFilter villaFilter(HttpServletRequest request, boolean allowActiveParam) {
        VillaFilter f = new VillaFilter();
        f.setKeyword(text(request.getParameter("q"), 50));
        Integer category = integer(request.getParameter("categoryId"), 1, Integer.MAX_VALUE);
        f.setCategoryId(category);
        String fd = request.getParameter("fd");
        f.setFrontDeskStatus(fd != null && FRONT_DESK.contains(fd) ? fd : null);
        String hk = request.getParameter("hk");
        f.setHousekeepingStatus(hk != null && HOUSEKEEPING.contains(hk) ? hk : null);
        if (allowActiveParam) {
            String active = request.getParameter("active");
            if ("0".equals(active)) {
                f.setActive(Boolean.FALSE);
            } else if ("all".equals(active)) {
                f.setActive(null);
            }
        }
        Integer page = integer(request.getParameter("page"), 1, 100000);
        f.setPage(page == null ? 1 : page);
        return f;
    }

    private static String text(String value, int max) {
        // Cắt khoảng trắng và giới hạn độ dài chuỗi tìm kiếm trước khi đưa vào điều kiện truy vấn.
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() > max ? trimmed.substring(0, max) : trimmed;
    }

    private static Integer integer(String value, int min, int max) {
        // Chỉ nhận số nguyên trong giới hạn cho phép; chuỗi sai định dạng được xem như bộ lọc không truyền.
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed >= min && parsed <= max ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal money(String value) {
        // Chỉ nhận số tiền không âm trong giới hạn hợp lý để tránh giá trị vượt phạm vi dữ liệu.
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            BigDecimal parsed = new BigDecimal(value.trim());
            return parsed.signum() >= 0 && parsed.compareTo(PRICE_CAP) <= 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
