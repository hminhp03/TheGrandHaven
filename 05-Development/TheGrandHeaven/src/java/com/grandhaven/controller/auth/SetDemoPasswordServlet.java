package com.grandhaven.controller.auth;

import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.service.AccountService;
import com.grandhaven.service.impl.AccountServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Điểm cuối đặt mật khẩu demo đã ngừng hoạt động. Việc đặt mật khẩu dùng luồng đặt lại qua email đã xác minh.
 *
 * Layer: Controller
 * Module: 1
 * UC: UC01
 * BR: BR-03
 * @author The Grand Haven Team
 */
@WebServlet("/auth/set-demo-password")
public class SetDemoPasswordServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(SetDemoPasswordServlet.class.getName());
    private final AccountService accountService = new AccountServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // BR-03: Chỉ đặt mật khẩu qua luồng đặt lại bằng email đã xác minh. Điểm cuối này không tạo phiên.
        response.sendError(HttpServletResponse.SC_GONE, "Please use the password reset email and sign in normally.");
    }
}
