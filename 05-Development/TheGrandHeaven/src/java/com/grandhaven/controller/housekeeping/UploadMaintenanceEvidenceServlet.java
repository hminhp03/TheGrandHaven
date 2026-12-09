package com.grandhaven.controller.housekeeping;

import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.exception.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * ============================================================================
 * SERVLET TIẾP NHẬN TẢI LÊN ẢNH BẰNG CHỨNG HƯ HẠI BẢO TRÌ (CONTROLLER LAYER)
 * ============================================================================
 * Layer   : Controller (Servlet)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Báo cáo sự cố bảo trì thiết bị villa)
 * BR      : BR-03 (Phân quyền Housekeeper/Maintenance), BR-09 (Bằng chứng phục vụ khóa phòng OOO/OOS)
 * Actor   : Nhân viên buồng phòng phát hiện sự cố, Kỹ thuật viên bảo trì
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Cho phép chụp và tải lên hình ảnh hiện trường thiết bị hỏng hóc (vỡ kính, rò rỉ nước, chập điện).
 * - Sử dụng UUID ngẫu nhiên đổi tên file ảnh để chống ghi đè (File Overwrite) và chống tấn công Path Traversal.
 * - Giới hạn dung lượng tối đa 10 MB và chỉ lưu trữ trong thư mục tài sản tĩnh an toàn của máy chủ.
 * ============================================================================
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
@WebServlet(urlPatterns = {"/housekeeping/maintenance/upload"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB memory threshold
        maxFileSize = 1024 * 1024 * 10,       // 10 MB per photo
        maxRequestSize = 1024 * 1024 * 15     // 15 MB total
)
public class UploadMaintenanceEvidenceServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, true);
            if (actor == null) {
                return;
            }
            HousekeepingWebSupport.requireCsrfToken(request);

            Part filePart = request.getPart("evidenceFile");
            if (filePart == null || filePart.getSize() == 0) {
                throw new BusinessException("M6-001", "Chưa có tệp hình ảnh đính kèm", 400);
            }

            String submittedName = filePart.getSubmittedFileName();
            if (submittedName == null || submittedName.trim().isEmpty()) {
                throw new BusinessException("M6-001", "Tên tệp không hợp lệ", 400);
            }

            String extension = extractExtension(submittedName).toLowerCase();
            if (!isValidImageExtension(extension)) {
                throw new BusinessException("M6-001",
                        "Định dạng tệp không được hỗ trợ. Vui lòng chọn ảnh JPG, PNG hoặc WEBP.", 400);
            }

            String uniqueFileName = "maint-" + System.currentTimeMillis() + "-"
                    + UUID.randomUUID().toString().substring(0, 8) + extension;

            // Target 1: Web application deployment upload folder
            String deployUploadPath = request.getServletContext().getRealPath("/images/uploads");
            File deployDir = new File(deployUploadPath);
            if (!deployDir.exists()) {
                deployDir.mkdirs();
            }
            File deployFile = new File(deployDir, uniqueFileName);
            try (InputStream input = filePart.getInputStream()) {
                Files.copy(input, deployFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            // Target 2: If running in local IDE workspace, also sync to source folder so redeploy retains it
            String catalinaBase = System.getProperty("catalina.base");
            if (catalinaBase != null) {
                File srcUploadDir = new File("05-Development/TheGrandHeaven-Merged/web/images/uploads");
                if (srcUploadDir.exists()) {
                    File srcFile = new File(srcUploadDir, uniqueFileName);
                    try {
                        Files.copy(deployFile.toPath(), srcFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException ignored) {
                        // Source sync is best-effort for local development
                    }
                }
            }

            String relativePath = "images/uploads/" + uniqueFileName;
            String cleanName = sanitizeJson(submittedName);

            response.getWriter().write(String.format(
                    "{\"success\":true,\"filePath\":\"%s\",\"fileName\":\"%s\",\"size\":%d}",
                    relativePath, cleanName, filePart.getSize()));

        } catch (BusinessException exception) {
            response.setStatus(exception.getHttpStatusCode());
            response.getWriter().write(String.format(
                    "{\"success\":false,\"message\":\"%s\"}",
                    sanitizeJson(exception.getMessage())));
        } catch (Exception exception) {
            response.setStatus(500);
            response.getWriter().write(String.format(
                    "{\"success\":false,\"message\":\"%s\"}",
                    sanitizeJson("Lỗi lưu trữ hình ảnh: " + exception.getMessage())));
        }
    }

    private String extractExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex);
        }
        return ".jpg";
    }

    private boolean isValidImageExtension(String ext) {
        return ext.equals(".jpg") || ext.equals(".jpeg") || ext.equals(".png")
                || ext.equals(".webp") || ext.equals(".gif");
    }

    private String sanitizeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }
}
