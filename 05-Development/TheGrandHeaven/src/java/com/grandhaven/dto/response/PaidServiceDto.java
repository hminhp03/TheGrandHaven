package com.grandhaven.dto.response;

import com.grandhaven.util.SpaFormat;
import com.grandhaven.util.SpaI18n;
import java.math.BigDecimal;

/**
 * PaidServiceDto — dịch vụ đang bán kèm giá hiện tại (buổi trả phí, trang dịch vụ công khai).
 *
 * <p>{@code includedAvailable = true}: dịch vụ còn đặt được trong gói của phòng — JSP nhắc "còn buổi miễn phí",
 * không hiện nút đặt trả phí (Q6).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (mở rộng — buổi trả phí), UC15; catalog dịch vụ công khai: Không có UC (Screen Flow)
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaCatalogServiceImpl / SpaSessionServiceImpl / ReceptionSpaServiceImpl → SpaMapper.toPaid() → [PaidServiceDto]
 *     → spa-intro.jsp / spa-services.jsp / spa-service-detail.jsp / spa-booking.jsp / reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class PaidServiceDto {

    private final int spaServiceId;
    private final String serviceName;
    private final int durationMinutes;
    private final BigDecimal price;
    private final String category;
    private final String description;
    private final String descriptionEn;
    /** Relative public image path, for example {@code images/spa-service-123.png}. */
    private final String imagePath;
    /** Dịch vụ còn đặt được trong gói của phòng → không cho đặt trả phí, gợi ý đặt buổi trong gói (Q6). */
    private final boolean includedAvailable;

    /** Không có mô tả tiếng Anh, {@code includedAvailable = false}. */
    public PaidServiceDto(int spaServiceId, String serviceName, int durationMinutes, BigDecimal price,
            String category, String description) {
        this(spaServiceId, serviceName, durationMinutes, price, category, description, null);
    }

    /** Có mô tả tiếng Anh, {@code includedAvailable = false}. */
    public PaidServiceDto(int spaServiceId, String serviceName, int durationMinutes, BigDecimal price,
            String category, String description, String descriptionEn) {
        this(spaServiceId, serviceName, durationMinutes, price, category, description, descriptionEn, false);
    }

    /** Đầy đủ trường, kể cả cờ {@code includedAvailable} (Q6). */
    public PaidServiceDto(int spaServiceId, String serviceName, int durationMinutes, BigDecimal price,
            String category, String description, String descriptionEn, boolean includedAvailable) {
        this(spaServiceId, serviceName, durationMinutes, price, category, description, descriptionEn,
                includedAvailable, null);
    }

    /** Đầy đủ trường, kể cả ảnh do Admin cấu hình cho từng dịch vụ. */
    public PaidServiceDto(int spaServiceId, String serviceName, int durationMinutes, BigDecimal price,
            String category, String description, String descriptionEn, boolean includedAvailable, String imagePath) {
        this.spaServiceId = spaServiceId;
        this.serviceName = serviceName;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.category = category;
        this.description = description;
        this.descriptionEn = descriptionEn;
        this.includedAvailable = includedAvailable;
        this.imagePath = imagePath;
    }

    public int getSpaServiceId() { return spaServiceId; }
    public String getServiceName() { return serviceName; }
    public int getDurationMinutes() { return durationMinutes; }
    public BigDecimal getPrice() { return price; }
    public String getCategory() { return category; }
    public boolean isIncludedAvailable() { return includedAvailable; }
    /** Q14: liệu trình đôi — đặt theo cặp, giá là giá của cả cặp. */
    public boolean isCouples() { return com.grandhaven.util.SpaCouples.isCouplesCategory(category); }
    /** Mô tả theo ngôn ngữ đang chọn; chưa có bản tiếng Anh → bản tiếng Việt. */
    public String getDescription() {
        boolean useEn = SpaI18n.isEnglish() && descriptionEn != null && !descriptionEn.isBlank();
        return useEn ? descriptionEn : description;
    }
    /** Mô tả tiếng Việt (bản gốc), không phụ thuộc ngôn ngữ của request — trang giới thiệu spa tự đổi bằng CSS. */
    public String getDescriptionVi() { return description; }
    /** Mô tả tiếng Anh; chưa có bản tiếng Anh → bản tiếng Việt. */
    public String getDescriptionEn() {
        return descriptionEn == null || descriptionEn.isBlank() ? description : descriptionEn;
    }
    /** Giá đã định dạng, vd "$85.00". */
    public String getPriceLabel() { return SpaFormat.money(price); }
    /** Thời lượng đã định dạng, vd "60 phút". */
    public String getDurationLabel() { return SpaFormat.duration(durationMinutes); }

    /**
     * Tên ảnh hiển thị trong {@code web/images}.
     *
     * <p>Ưu tiên ảnh riêng do Admin tải lên. Dịch vụ cũ chưa có ảnh tiếp tục dùng ảnh mặc định theo nhóm,
     * để tương thích với dữ liệu seed.
     */
    public String getImage() {
        String configuredImage = configuredImageName();
        if (configuredImage != null) {
            return configuredImage;
        }
        String normalizedCategory = category == null ? "" : category.trim().toUpperCase(java.util.Locale.ROOT);
        switch (normalizedCategory) {
            case "MASSAGE":
            case "MASSAGE THERAPY":
                return "feature-image-7139.png";
            case "FACIAL":
            case "FACIAL CARE":
                return "botanical-ritual-2473.png";
            case "BODY TREATMENT":
                return "feature-image-7796.png";
            case "YOGA":
                return "feature-image-7778.png";
            case "HYDROTHERAPY":
                return "feature-image-7612.png";
            default:
                return "feature-image-7139.png";
        }
    }

    private String configuredImageName() {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }
        String normalizedPath = imagePath.trim().replace('\\', '/').replaceFirst("^/+", "");
        if (normalizedPath.startsWith("images/")) {
            return normalizedPath.substring("images/".length());
        }
        return normalizedPath.contains("/") ? null : normalizedPath;
    }
}
