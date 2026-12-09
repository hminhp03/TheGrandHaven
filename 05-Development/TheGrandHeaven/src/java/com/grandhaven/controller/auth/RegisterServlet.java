// Controller xử lý các request đăng ký tài khoản
// Servlet nhận form đăng ký, giao nghiệp vụ cho Service và chọn trang hiển thị kết quả.
package com.grandhaven.controller.auth;

import com.grandhaven.dto.request.RegisterRequest;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.service.AuthService;
import com.grandhaven.service.impl.AuthServiceImpl;
import com.grandhaven.util.BookingContinuation;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * UC02 — Register Account + gửi OTP xác minh email.
 * Layer: Controller
 * Module: 1
 * UC: UC02
 * BR: BR-01, BR-03
 * @author TheGrandHaven Team
 */
@WebServlet("/auth/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService authService = new AuthServiceImpl();

    @Override
    // Mở trang đăng ký và chuyển tham số tiếp tục hợp lệ cho JSP.
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Đọc tham số continue, chỉ giữ lại đường dẫn nội bộ được cho phép.
        request.setAttribute("continueTo",
                // Làm sạch giá trị
                BookingContinuation.sanitize(request.getParameter("continue")));
        // Forward sang giao diện đăng ký với request hiện tại.
        request.getRequestDispatcher("/views/auth/register.jsp").forward(request, response);
    }

    @Override
    // Đọc hiểu: Đọc biểu mẫu đăng ký rồi chuyển cho dịch vụ tạo tài khoản và gửi liên kết xác minh.
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        RegisterRequest registerRequest = new RegisterRequest();
        // Lấy trạng thái đồng ý; checkbox không được gửi nếu người dùng chưa tick.
        registerRequest.setTermsAccepted("true".equals(request.getParameter("termsAccepted")));
        registerRequest.setPrivacyAccepted("true".equals(request.getParameter("privacyAccepted")));

        // Lấy họ và tên riêng để ghép thành tên đầy đủ.
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String fullName = (firstName != null ? firstName.trim() : "") + " " + (lastName != null ? lastName.trim() : "");
        registerRequest.setFullName(fullName.trim());

        // Chuyển các trường liên hệ và mật khẩu từ form vào DTO.
        registerRequest.setPhone(request.getParameter("phone"));
        registerRequest.setEmail(request.getParameter("email"));
        registerRequest.setPassword(request.getParameter("password"));
        registerRequest.setConfirmPassword(request.getParameter("confirmPassword"));

        // Giữ đường dẫn quay lại sau đăng ký nếu giá trị hợp lệ.
        String continueTo = BookingContinuation.sanitize(request.getParameter("continue"));
        registerRequest.setContinueTo(continueTo);
        // Dùng địa chỉ ứng dụng hiện tại để tạo liên kết xác minh tới đúng máy chủ và context path.
        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath();
        registerRequest.setBaseUrl(baseUrl);

        try {
            // Gọi Service xử lý nghiệp vụ đăng ký; kết quả trả về là DTO phản hồi tài khoản.
            AccountResponse accountResponse = authService.register(registerRequest);

            // Đưa kết quả đăng ký và thông báo sang trang thành công.
            request.setAttribute("account", accountResponse);
            request.setAttribute("continueTo", continueTo);
            request.setAttribute("message", "Vui lòng click vào link xác nhận đã được gửi đến email của bạn.");
            request.getRequestDispatcher("/views/auth/register-success.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            // Lỗi dữ liệu/nghiệp vụ: hiển thị lỗi và giữ lại thông tin form không nhạy cảm.
            request.setAttribute("error", e.getMessage());
            request.setAttribute("continueTo", continueTo);
            // Truyền lại giá trị form để user không phải nhập lại
            request.setAttribute("firstName", request.getParameter("firstName"));
            request.setAttribute("lastName", request.getParameter("lastName"));
            request.setAttribute("phone", request.getParameter("phone"));
            request.setAttribute("email", request.getParameter("email"));
            request.getRequestDispatcher("/views/auth/register.jsp").forward(request, response);
        } catch (Exception e) {
            // Lỗi ngoài dự kiến: ghi log phía máy chủ, rồi báo lỗi trên trang đăng ký.
            java.util.logging.Logger.getLogger(RegisterServlet.class.getName())
                .log(java.util.logging.Level.SEVERE, "Registration error", e);
            request.setAttribute("error", "System error: " + e.getMessage());
            request.setAttribute("continueTo", continueTo);
            request.getRequestDispatcher("/views/auth/register.jsp").forward(request, response);
        }
    }
}
