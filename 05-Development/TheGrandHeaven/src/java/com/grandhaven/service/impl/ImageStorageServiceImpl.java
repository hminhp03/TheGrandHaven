package com.grandhaven.service.impl;

import com.grandhaven.service.ImageStorageService;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Lưu ảnh công khai của danh mục vào hệ thống tệp.
 *
 * Layer: Service
 * Module: 1
 * UC: UC04
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public class ImageStorageServiceImpl implements ImageStorageService {

    private static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/gif");

    @Override
    public String storePublicImage(InputStream content, String contentType, long size, String webRootPath)
            throws IOException {
        // BR-03: Chỉ Controller đã kiểm tra phân quyền mới gọi được thao tác quản trị này.
        if (content == null || size <= 0) {
            return null;
        }
        String normalizedType = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        if (size > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Ảnh phải có dung lượng tối đa 5 MB.");
        }
        if (!ALLOWED_TYPES.contains(normalizedType)) {
            throw new IllegalArgumentException("Chỉ chấp nhận ảnh JPEG, PNG hoặc GIF.");
        }
        if (webRootPath == null || webRootPath.isBlank()) {
            throw new IOException("Không xác định được thư mục lưu ảnh của ứng dụng.");
        }

        byte[] bytes = readImage(content);
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
        if (image == null) {
            throw new IllegalArgumentException("Tệp được chọn không phải là ảnh hợp lệ.");
        }

        Path uploadDirectory = Path.of(webRootPath, "images", "uploads").normalize();
        Files.createDirectories(uploadDirectory);
        String extension = "image/png".equals(normalizedType) ? "png"
                : "image/gif".equals(normalizedType) ? "gif" : "jpg";
        String fileName = UUID.randomUUID() + "." + extension;
        Files.copy(new ByteArrayInputStream(bytes), uploadDirectory.resolve(fileName),
                StandardCopyOption.REPLACE_EXISTING);
        return "images/uploads/" + fileName;
    }

    private static byte[] readImage(InputStream content) throws IOException {
        try (InputStream input = content; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            input.transferTo(output);
            return output.toByteArray();
        }
    }
}
