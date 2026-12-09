package com.grandhaven.dto.request;

import java.util.ArrayList;
import java.util.List;

/**
 * Nội dung form khai sức khỏe hộ một khách đi cùng. Mỗi lần lưu ghi đè trọn bộ hồ sơ của khách đó.
 *
 * <p>Layer: DTO Request
 * <p>Module: 1
 * <p>UC: UC02
 * <p>BR: BR-03, BR-04
 *
 * @author TheGrandHaven Team
 */
public class CompanionHealthForm {
    private String physicalCondition = "";
    private String physicalSeverity = "Moderate";
    private String physicalNotes = "";
    private List<String> diets = new ArrayList<>();
    private String dietNotes = "";
    /** Mỗi phần tử có dạng {@code "Tên chất:Mức độ"}, ví dụ {@code "Peanuts:Fatal"}. */
    private List<String> allergies = new ArrayList<>();
    private String allergyNotes = "";
    private String allergySeverity = "Moderate";
    /** Người đặt phòng tick xác nhận đã được khách đó đồng ý (BR-04). */
    private String declarantName = "";
    private boolean confirmed;
    /** Khách đồng ý dùng tình trạng thể chất mới khai cho liệu trình spa (consent_given của dòng thể chất). */
    private boolean shareWithSpa;
    private String ipAddress;

    public CompanionHealthForm() {}

    public String getPhysicalCondition() { return physicalCondition; }
    public void setPhysicalCondition(String physicalCondition) { this.physicalCondition = physicalCondition; }

    public String getPhysicalSeverity() { return physicalSeverity; }
    public void setPhysicalSeverity(String physicalSeverity) { this.physicalSeverity = physicalSeverity; }

    public String getPhysicalNotes() { return physicalNotes; }
    public void setPhysicalNotes(String physicalNotes) { this.physicalNotes = physicalNotes; }

    public List<String> getDiets() { return diets; }
    public void setDiets(List<String> diets) { this.diets = diets; }

    public String getDietNotes() { return dietNotes; }
    public void setDietNotes(String dietNotes) { this.dietNotes = dietNotes; }

    public List<String> getAllergies() { return allergies; }
    public void setAllergies(List<String> allergies) { this.allergies = allergies; }

    public String getAllergyNotes() { return allergyNotes; }
    public void setAllergyNotes(String allergyNotes) { this.allergyNotes = allergyNotes; }

    public String getAllergySeverity() { return allergySeverity; }
    public void setAllergySeverity(String allergySeverity) { this.allergySeverity = allergySeverity; }

    public String getDeclarantName() { return declarantName; }
    public void setDeclarantName(String declarantName) { this.declarantName = declarantName; }

    public boolean isConfirmed() { return confirmed; }
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }

    public boolean isShareWithSpa() { return shareWithSpa; }
    public void setShareWithSpa(boolean shareWithSpa) { this.shareWithSpa = shareWithSpa; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
}
