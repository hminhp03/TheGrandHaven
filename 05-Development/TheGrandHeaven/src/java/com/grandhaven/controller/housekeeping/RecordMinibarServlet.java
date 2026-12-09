package com.grandhaven.controller.housekeeping;

import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.dto.request.MinibarLineRequest;
import com.grandhaven.dto.request.MinibarRecordRequest;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.ConsumptionService;
import com.grandhaven.service.impl.ConsumptionServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * SERVLET ĐIỀU PHỐI KIỂM KÊ VÀ GHI NHẬN TIÊU THỤ MINIBAR (CONTROLLER LAYER)
 * ============================================================================
 * Layer   : Controller (Servlet)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Kiểm kê đồ uống minibar và tiện ích phòng tiêu hao)
 * BR      : BR-02 (Bảng giá niêm yết DB), BR-03 (Phân quyền 2 tầng),
 *           BR-07 (Đẩy phí tiêu thụ vào Folio khách), BR-10 (Kiểm kê định kỳ & Check-out)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Tiếp nhận quy trình kiểm kê minibar tại từng villa trong 2 ngữ cảnh:
 *   1. Kiểm tra định kỳ hàng ngày trong thời gian khách đang lưu trú.
 *   2. Kiểm tra đột xuất khi khách làm thủ tục trả phòng (Check-out) tại Lễ tân.
 * - Xử lý trường hợp đặc biệt (Đề xuất 1 - Chuẩn resort 5 sao quốc tế):
 *   Khi khách không tiêu thụ bất kỳ đồ uống/tiện ích nào (0 VNĐ), hệ thống
 *   vẫn ghi nhận thành công đợt kiểm kê mà KHÔNG tạo giao dịch rác (0 đồng)
 *   vào Hóa đơn tổng (Guest Folio) của phân hệ Lễ tân/Kế toán.
 * - Áp dụng `MoneyParameterGuard` chống giả mạo đơn giá từ phía máy khách (Client).
 * ============================================================================
 */
@WebServlet(urlPatterns = {"/housekeeping/minibar", "/housekeeping/minibar/confirmation"})
public class RecordMinibarServlet extends HttpServlet {
    // Tiêm phụ thuộc Service xử lý nghiệp vụ tiêu thụ minibar và dịch vụ
    private final ConsumptionService service = new ConsumptionServiceImpl();

    /**
     * Xử lý yêu cầu HTTP GET: Điều hướng chọn phòng cần kiểm kê hoặc hiển thị bảng kê số lượng
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Bước 1: Xác thực người dùng và kiểm tra quyền GHI (kiểm kê minibar yêu cầu quyền Housekeeping Staff/Manager)
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, true);
            if (actor == null) {
                return;
            }
            // Bước 2: Sinh mã bảo mật CSRF Token
            HousekeepingWebSupport.provideCsrfToken(request);

            String path = request.getServletPath();

            // ========================================================================
            // NHÁNH 1: XEM PHIẾU XÁC NHẬN ĐÃ ĐẨY FOLIO (/confirmation)
            // ========================================================================
            if (path.endsWith("/confirmation")) {
                // Mã định danh duy nhất của lượt nộp (UUID) dùng để truy vấn phiếu và chống trùng lặp
                UUID submissionId = parseSubmissionId(request.getParameter("submissionId"));
                request.setAttribute("record",
                        service.getMinibarRecord(actor, submissionId));
                request.getRequestDispatcher(
                        "/views/housekeeping/minibar-confirmation.jsp").forward(request, response);
                return;
            }

            // ========================================================================
            // NHÁNH 2: CHƯA CHỌN PHÒNG -> HIỂN THỊ DANH SÁCH PHÒNG CÓ KHÁCH ĐANG Ở
            // ========================================================================
            String villaIdValue = request.getParameter("villaId");
            if (villaIdValue == null || villaIdValue.trim().isEmpty()) {
                // Lấy danh sách các căn villa đang có khách lưu trú (Active In-House Stays)
                request.setAttribute("stays", service.getOpenActiveStays(actor));
                // Lấy lịch sử 20 đợt kiểm kê gần nhất để nhân viên theo dõi tiến độ
                request.setAttribute("recentHistory", service.getRecentMinibarHistory(actor, 20));
                request.getRequestDispatcher(
                        "/views/housekeeping/minibar-select.jsp").forward(request, response);
                return;
            }

            // ========================================================================
            // NHÁNH 3: ĐÃ CHỌN PHÒNG -> HIỂN THỊ DANH MỤC MẶT HÀNG ĐỂ NHẬP SỐ LƯỢNG
            // ========================================================================
            int villaId = HousekeepingWebSupport.positiveInt(villaIdValue, "villaId");
            // Tải thông tin phòng, tên khách, ngày nhận/trả phòng và danh mục mặt hàng minibar hiện có
            request.setAttribute("page", service.getMinibarPage(actor, villaId));
            request.getRequestDispatcher(
                    "/views/housekeeping/minibar-record.jsp").forward(request, response);
        } catch (BusinessException exception) {
            HousekeepingWebSupport.renderError(request, response, exception);
        }
    }

    /**
     * Xử lý yêu cầu HTTP POST: Nhận số lượng tiêu thụ, kiểm tra bảo mật và ghi nhận vào hệ thống
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Bước 1: Xác thực tài khoản người dùng
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, true);
            if (actor == null) {
                return;
            }
            // Bước 2: Kiểm tra CSRF Token bắt buộc
            HousekeepingWebSupport.requireCsrfToken(request);

            // Bước 3: BẢO MẬT TÀI CHÍNH (Parameter Tampering Protection)
            // Chặn tuyệt đối nếu trong form có bất kỳ trường giá tiền nào (price, amount, cost...)
            MoneyParameterGuard.rejectIfPresent(request);

            // Bước 4: Lấy mã phòng kiểm kê
            int villaId = HousekeepingWebSupport.positiveInt(request.getParameter("villaId"), "villaId");

            // Bước 5: Đọc mảng các mã mặt hàng (itemCode) và số lượng đã dùng tương ứng (quantity)
            String[] codes = request.getParameterValues("itemCode");
            String[] quantities = request.getParameterValues("quantity");

            // Nếu mảng rỗng hoặc độ dài không khớp -> Coi như không phát sinh tiêu thụ
            if (codes == null || quantities == null || codes.length != quantities.length) {
                response.sendRedirect(request.getContextPath()
                        + "/housekeeping/minibar?villaId=" + villaId + "&zeroVerified=true");
                return;
            }

            // Lọc ra các dòng có số lượng tiêu thụ thực tế lớn hơn 0
            List<MinibarLineRequest> lines = new ArrayList<>();
            for (int index = 0; index < codes.length; index++) {
                int quantity = HousekeepingWebSupport.nonNegativeInt(
                        quantities[index], "quantity");
                if (quantity > 0) {
                    lines.add(new MinibarLineRequest(codes[index], quantity));
                }
            }

            // ========================================================================
            // XỬ LÝ ĐẶC THÙ HỆ THỐNG: KIỂM KÊ KHÔNG PHÁT SINH TIÊU THỤ (0 VNĐ)
            // ========================================================================
            if (lines.isEmpty()) {
                // Đề xuất 1: Chuẩn nghiệp vụ Quản lý Khách sạn & Hệ thống Thông tin (HTTT)
                // - Xác nhận nhân viên đã vào phòng kiểm kê thực tế.
                // - Không có đồ nào bị dùng -> Hóa đơn phòng (Folio) giữ nguyên, không phát sinh dòng 0 VNĐ rác.
                // - Redirect kèm cờ zeroVerified=true để thông báo thành công cho nhân viên.
                response.sendRedirect(request.getContextPath()
                        + "/housekeeping/minibar?villaId=" + villaId + "&zeroVerified=true");
                return;
            }

            // ========================================================================
            // TRƯỜNG HỢP CÓ TIÊU THỤ: TẠO DTO VÀ ĐẨY VÀO TẦNG SERVICE
            // ========================================================================
            MinibarRecordRequest form = new MinibarRecordRequest(
                    parseSubmissionId(request.getParameter("submissionId")),
                    HousekeepingWebSupport.positiveInt(request.getParameter("villaId"), "villaId"),
                    lines);

            // BR-07: Gọi Service tính toán tổng tiền dựa trên bảng giá DB và đẩy trực tiếp vào Folio phòng
            com.grandhaven.dto.response.MinibarRecordResponse record =
                    service.recordMinibar(actor, form);

            // PRG: Chuyển hướng sang màn hình biên lai xác nhận (Confirmation) bằng submissionId
            response.sendRedirect(request.getContextPath()
                    + "/housekeeping/minibar/confirmation?submissionId=" + record.getSubmissionId());
        } catch (BusinessException exception) {
            HousekeepingWebSupport.renderError(request, response, exception);
        }
    }

    /**
     * Chuyển đổi chuỗi thành mã UUID hợp lệ. Nếu định dạng sai sẽ ném ngoại lệ M6-001.
     */
    private UUID parseSubmissionId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BusinessException("M6-001", "Dữ liệu không hợp lệ: submissionId", 400);
        }
    }
}
