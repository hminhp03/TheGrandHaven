package com.grandhaven.util;

import com.grandhaven.model.PackageVillaRate;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.model.VillaCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Quy tắc xác định gói có thể bán cho kỳ lưu trú đã chọn và mức giá thuần cần áp dụng.
 *
 * <p>Layer: Utility
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Data BR #8
 * @author TheGrandHaven Team
 */
public final class PackageStayPolicy {

    private PackageStayPolicy() {
    }

    /** Gói lưu trú villa yêu cầu số đêm tối thiểu; retreat tuyển chọn có thời lượng cố định. */
    // Đọc hiểu: Gói per-stay yêu cầu đúng số đêm; gói còn lại yêu cầu ít nhất thời lượng tối thiểu.
    public static boolean fitsLength(RetreatPackage pkg, int nights) {
        return pkg.isPerStay() ? nights == pkg.getDurationDays() : nights >= pkg.getDurationDays();
    }

    /** Số đêm dùng tính giá: số đêm khách chọn nếu hợp lệ, nếu không dùng thời lượng gói. */
    public static int pricedNights(RetreatPackage pkg, int nights) {
        return fitsLength(pkg, nights) ? nights : pkg.getDurationDays();
    }

    /** Toàn bộ kỳ lưu trú phải nằm trong khoảng hiệu lực của gói nếu gói có cấu hình giới hạn ngày. */
    public static boolean withinValidity(RetreatPackage pkg, LocalDate checkIn, LocalDate checkOut) {
        return (pkg.getValidFrom() == null || !checkIn.isBefore(pkg.getValidFrom()))
                && (pkg.getValidTo() == null || !checkOut.isAfter(pkg.getValidTo()));
    }

    /**
     * Lấy giá thuần của gói theo loại villa: giá gốc villa cho gói cơ bản, giá cấu hình riêng cho gói khác;
     * trả null nếu gói không được bán cùng loại villa đó.
     */
    // Đọc hiểu: Chọn giá gốc theo hạng villa cho gói cơ bản hoặc theo giá cấu hình của gói dịch vụ.
    public static BigDecimal netRate(RetreatPackage pkg, PackageVillaRate rate, VillaCategory category) {
        if (rate == null) {
            return null;
        }
        return pkg.isBasePackage() || rate.getNetPrice() == null ? category.getBasePricePerNight() : rate.getNetPrice();
    }
}
