package com.grandhaven.controller.pages;

import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.model.VillaCategory;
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
 * Landing page: supplies the bookable villa categories shown under "Villas made for disappearing".
 * The page must still render when the database is unavailable, so a failure yields an empty list.
 *
 * <p>Layer: Controller
 * <p>Module: 2
 * <p>UC: UC06
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(HomeServlet.class.getName());

    private final VillaService villaService = new VillaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<VillaCategory> villas = List.of();
        try {
            villas = villaService.searchCatalog(new VillaSearchCriteria(), null, null, false)
                    .getCategories();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC06: villas unavailable for the landing page", e);
        }
        request.setAttribute("featuredVillas", villas);
        request.getRequestDispatcher("/views/pages/home.jsp").forward(request, response);
    }
}
