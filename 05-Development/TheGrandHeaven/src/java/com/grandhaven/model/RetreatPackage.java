package com.grandhaven.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Thực thể ánh xạ bảng [retreat_package], mô tả gói lưu trú hoặc chương trình retreat có thể bán.
 * 
 * Layer: Model
 * Module: 2
 * UC: UC06, UC07
 * BR: Không có
 * @author Student 2
 */
public class RetreatPackage {
    // PK gói; booking.package_id tham chiếu khóa này, còn package_code là mã nghiệp vụ để hiển thị.
    private int packageId;
    private String packageName;
    private String description;
    private String goalCategory;
    // Thời lượng và giá gốc của package; giá bán cụ thể theo loại villa nằm trong package_villa_rate.
    private int durationDays;
    private BigDecimal totalPrice;
    private int includedSpaSessions;
    private String includedMealPlan;
    private boolean isActive;
    private boolean basePackage;
    private boolean includesInternet;
    private Boolean refundable;
    private String cancellationPolicy;
    private String packageCode;
    private String packageGroup;
    private String packageType;
    private String wellnessCategory;
    private String intensity;
    private String bestFor;
    // isPerStay xác định total/rate là giá cho cả kỳ hay cho mỗi đêm; dùng khi BookingPriceCalculator tính quote.
    private boolean perStay;
    private String guestsCovered;
    private String scheduledServices;
    private String dietaryProfile;
    private String healthProfile;
    private LocalDate publishedDate;
    private String stayNotes;
    private String includes;
    private String yourVillaText;
    private String yourVillaHighlights;
    private String dailyMeals;
    private String terms;
    private String importantInformation;
    // Ngày hiệu lực giới hạn ngày nhận phòng được chọn trong booking, null biểu thị không giới hạn ở đầu/cuối đó.
    private LocalDate validFrom;
    private LocalDate validTo;
    private String imagePath;
    private String spaPrivilege;
    private String rateNote;
    private String privilegesNote;
    // Goals là danh sách package_goal được DAO nạp thêm; không phải một cột đơn trong retreat_package.
    private List<String> goals = List.of();

    public RetreatPackage() {
    }

    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGoalCategory() { return goalCategory; }
    public void setGoalCategory(String goalCategory) { this.goalCategory = goalCategory; }

    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }


    public int getIncludedSpaSessions() { return includedSpaSessions; }
    public void setIncludedSpaSessions(int includedSpaSessions) { this.includedSpaSessions = includedSpaSessions; }

    public String getIncludedMealPlan() { return includedMealPlan; }
    public void setIncludedMealPlan(String includedMealPlan) { this.includedMealPlan = includedMealPlan; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) { this.isActive = isActive; }

    /** Gói Bed and Breakfast cơ bản dùng làm lựa chọn nền của mỗi villa (is_base_package). */
    public boolean isBasePackage() { return basePackage; }
    public void setBasePackage(boolean basePackage) { this.basePackage = basePackage; }

    public boolean isIncludesInternet() { return includesInternet; }
    public void setIncludesInternet(boolean includesInternet) { this.includesInternet = includesInternet; }

    /** null nghĩa là gói không nêu điều kiện hoàn tiền; false nghĩa là không hoàn tiền. */
    public Boolean getRefundable() { return refundable; }
    public void setRefundable(Boolean refundable) { this.refundable = refundable; }

    public String getCancellationPolicy() { return cancellationPolicy; }
    public void setCancellationPolicy(String cancellationPolicy) { this.cancellationPolicy = cancellationPolicy; }

    /** Mã FS-01..FS-05 cho gói lưu trú villa hoặc CR-06..CR-18 cho gói retreat tuyển chọn. */
    public String getPackageCode() { return packageCode; }
    public void setPackageCode(String packageCode) { this.packageCode = packageCode; }

    /** Phân loại gói: "Villa Stay" hoặc "Curated Retreat". */
    public String getPackageGroup() { return packageGroup; }
    public void setPackageGroup(String packageGroup) { this.packageGroup = packageGroup; }

    public String getPackageType() { return packageType; }
    public void setPackageType(String packageType) { this.packageType = packageType; }

    public String getWellnessCategory() { return wellnessCategory; }
    public void setWellnessCategory(String wellnessCategory) { this.wellnessCategory = wellnessCategory; }

    public String getIntensity() { return intensity; }
    public void setIntensity(String intensity) { this.intensity = intensity; }

    public String getBestFor() { return bestFor; }
    public void setBestFor(String bestFor) { this.bestFor = bestFor; }

    /** True nếu giá tính theo villa cho toàn kỳ cố định; false nếu tính theo villa mỗi đêm. */
    public boolean isPerStay() { return perStay; }
    public void setPerStay(boolean perStay) { this.perStay = perStay; }

    public String getGuestsCovered() { return guestsCovered; }
    public void setGuestsCovered(String guestsCovered) { this.guestsCovered = guestsCovered; }

    public String getScheduledServices() { return scheduledServices; }
    public void setScheduledServices(String scheduledServices) { this.scheduledServices = scheduledServices; }

    public String getDietaryProfile() { return dietaryProfile; }
    public void setDietaryProfile(String dietaryProfile) { this.dietaryProfile = dietaryProfile; }

    public String getHealthProfile() { return healthProfile; }
    public void setHealthProfile(String healthProfile) { this.healthProfile = healthProfile; }

    public LocalDate getPublishedDate() { return publishedDate; }
    public void setPublishedDate(LocalDate publishedDate) { this.publishedDate = publishedDate; }

    public String getStayNotes() { return stayNotes; }
    public void setStayNotes(String stayNotes) { this.stayNotes = stayNotes; }

    public String getIncludes() { return includes; }
    public void setIncludes(String includes) { this.includes = includes; }

    /** Mô tả villa áp dụng cho retreat được thiết kế riêng cho một loại villa. */
    public String getYourVillaText() { return yourVillaText; }
    public void setYourVillaText(String yourVillaText) { this.yourVillaText = yourVillaText; }

    public String getYourVillaHighlights() { return yourVillaHighlights; }
    public void setYourVillaHighlights(String yourVillaHighlights) { this.yourVillaHighlights = yourVillaHighlights; }

    public String getDailyMeals() { return dailyMeals; }
    public void setDailyMeals(String dailyMeals) { this.dailyMeals = dailyMeals; }

    public String getTerms() { return terms; }
    public void setTerms(String terms) { this.terms = terms; }

    public String getImportantInformation() { return importantInformation; }
    public void setImportantInformation(String importantInformation) { this.importantInformation = importantInformation; }

    /** Ngày sớm nhất có thể bắt đầu lưu trú; null nghĩa là không giới hạn. */
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }

    /** Ngày muộn nhất có thể kết thúc lưu trú; null nghĩa là không giới hạn. */
    public LocalDate getValidTo() { return validTo; }
    public void setValidTo(LocalDate validTo) { this.validTo = validTo; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getSpaPrivilege() { return spaPrivilege; }
    public void setSpaPrivilege(String spaPrivilege) { this.spaPrivilege = spaPrivilege; }
    public String getRateNote() { return rateNote; }
    public void setRateNote(String rateNote) { this.rateNote = rateNote; }
    public String getPrivilegesNote() { return privilegesNote; }
    public void setPrivilegesNote(String privilegesNote) { this.privilegesNote = privilegesNote; }

    /** Các mục tiêu của gói từ package_goal, dùng làm bộ lọc mục tiêu UC06. */
    public List<String> getGoals() { return goals; }
    public void setGoals(List<String> goals) { this.goals = goals; }
}
