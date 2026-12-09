package com.grandhaven.filter;

import com.grandhaven.util.DishImages;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

/**
 * Đặt bảng ảnh món của Admin vào request ({@code dishImg}) cho trang /dining và các trang chọn món.
 * <p>Layer:   Filter
 * <p>Module:  4 — Dietary & F&B
 * <p>UC:      UC15–UC16
 * <p>BR:      Không có
 *
 * @author Nguyễn Đức Cảnh
 */
public class DishImageFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        req.setAttribute("dishImg", DishImages.bySlug());
        try {
            java.util.Map<String, java.util.Map<String, String>> content =
                    new com.grandhaven.service.impl.MasterDataServiceImpl().getDiningContent();
            req.setAttribute("diningContent", content);
            java.util.Map<String, Boolean> availability = new java.util.HashMap<>();
            content.forEach((slot, value) -> availability.put(slot, Boolean.parseBoolean(value.get("available"))));
            req.setAttribute("diningAvailability", availability);
        } catch (java.sql.SQLException ex) {
            throw new ServletException("Unable to load menu availability.", ex);
        }
        chain.doFilter(req, res);
    }
}
