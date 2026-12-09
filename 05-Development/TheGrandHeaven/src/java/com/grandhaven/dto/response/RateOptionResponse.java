package com.grandhaven.dto.response;

import com.grandhaven.model.PackageVillaRate;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.util.GuestCoverage;
import com.grandhaven.util.MoneyUtil;
import com.grandhaven.util.PackageFacilities;
import com.grandhaven.util.TextLines;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Một mức giá có thể đặt cho loại villa và kỳ lưu trú đã chọn. Resort bán villa kèm gói Bed and Breakfast,
 * gói lưu trú villa hoặc retreat tuyển chọn; giá hiển thị đã gồm thuế và phí dịch vụ.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Data BR #8
 *
 * @author TheGrandHaven Team
 */
public class RateOptionResponse {
    private final RetreatPackage pkg;
    private final PackageVillaRate villaRate;
    private final int nights;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final PriceQuote quote;
    /** Số khách trong booking; 0 nghĩa là hiển thị sức chứa tối đa lưu trong gói. */
    private final int adults;
    private final int children;

    public RateOptionResponse(RetreatPackage pkg, PackageVillaRate villaRate, int nights, LocalDate checkIn,
                              LocalDate checkOut, PriceQuote quote) {
        this(pkg, villaRate, nights, checkIn, checkOut, quote, 0, 0);
    }

    public RateOptionResponse(RetreatPackage pkg, PackageVillaRate villaRate, int nights, LocalDate checkIn,
                              LocalDate checkOut, PriceQuote quote, int adults, int children) {
        this.adults = adults;
        this.children = children;
        this.pkg = pkg;
        this.villaRate = villaRate;
        this.nights = nights;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.quote = quote;
    }

    public int getPackageId() { return pkg.getPackageId(); }
    public String getPackageCode() { return pkg.getPackageCode(); }
    public String getPackageName() { return pkg.getPackageName(); }
    public String getPackageGroup() { return pkg.getPackageGroup(); }
    public String getImagePath() { return pkg.getImagePath() == null ? "images/villa-image-7534.png" : pkg.getImagePath(); }
    public String getMealPlan() { return pkg.getIncludedMealPlan(); }
    /** Số đêm tối thiểu của gói lưu trú villa hoặc độ dài cố định của retreat tuyển chọn. */
    public int getMinNights() { return pkg.getDurationDays(); }
    public boolean isPerStay() { return pkg.isPerStay(); }
    /** True nếu đây là gói Bed and Breakfast cơ bản của loại villa. */
    public boolean isBasePackage() { return pkg.isBasePackage(); }
    public Boolean getRefundable() { return pkg.getRefundable(); }
    public String getCancellationPolicy() { return pkg.getCancellationPolicy(); }
    public String getImportantInformation() { return pkg.getImportantInformation(); }
    public String getGuestsCovered() { return pkg.getGuestsCovered(); }

    /** Số đêm được dùng để tính mức giá này. */
    public int getNights() { return nights; }
    public LocalDate getCheckOut() { return checkOut; }

    /** Tổng giá kỳ lưu trú đã gồm thuế và phí dịch vụ. */
    public BigDecimal getTotal() { return quote.getTotal(); }
    /** Giá trước thuế và phí dịch vụ. */
    public BigDecimal getSubtotal() { return quote.getSubtotal(); }
    public BigDecimal getTaxAmount() { return quote.getTaxAmount(); }
    public BigDecimal getServiceChargeAmount() { return quote.getServiceChargeAmount(); }
    /** Khoản "thuế và phí đã gồm", tức tổng thuế cộng phí dịch vụ. */
    public BigDecimal getTaxesAndFees() { return quote.getTaxesAndFees(); }
    public BigDecimal getAveragePerNight() {
        return quote.getTotal().divide(BigDecimal.valueOf(Math.max(nights, 1)), MoneyUtil.SCALE, RoundingMode.HALF_UP);
    }

    /** Số khách mức giá này phục vụ: theo nhóm khách đặt và không vượt sức chứa tối đa của gói. */
    public String getOccupancyText() { return GuestCoverage.occupancy(villaRate.getOccupancyText(), adults, children); }
    /** Giới thiệu ngắn về mức giá; rỗng đối với gói Bed and Breakfast cơ bản. */
    public String getIntro() { return villaRate.getRateIntro(); }
    public String getPrivilegeSummary() { return villaRate.getPrivilegeSummary(); }
    /** Điểm nổi bật dưới tên mức giá, ví dụ bữa sáng cho tối đa hai khách đăng ký. */
    public List<String> getHighlightLines() { return GuestCoverage.cap(TextLines.split(villaRate.getRateHighlights()), adults + children); }
    public List<String> getBenefitLines() { return GuestCoverage.cap(TextLines.split(villaRate.getIncludedBenefits()), adults + children); }

    /** Dịch vụ đi kèm theo thứ tự hiển thị như bữa sáng, trưa, tối, liệu trình hoặc lounge spa. */
    public Set<String> getFacilities() {
        List<String> lines = new ArrayList<>(TextLines.split(villaRate.getRateHighlights()));
        lines.addAll(TextLines.split(villaRate.getIncludedBenefits()));
        return PackageFacilities.detect(lines, pkg.getIncludedMealPlan());
    }

    /** Nhãn hiển thị của từng mã tiện ích để dựng chip giao diện. */
    public Map<String, String> getFacilityLabels() { return PackageFacilities.LABELS; }

    /** Ngày của từng đêm được tính giá, ví dụ "Oct 16". */
    public List<String> getNightLabels() {
        List<String> labels = new ArrayList<>();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM d");
        for (int i = 0; i < nights; i++) {
            labels.add(checkIn.plusDays(i).format(format));
        }
        return labels;
    }
}
