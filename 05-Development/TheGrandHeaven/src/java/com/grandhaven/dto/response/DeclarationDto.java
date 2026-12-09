package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu tờ khai lưu trú đã che thông tin nhạy cảm để lễ tân xem tại quầy.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC08 (Steps 3-4)
 * BR: BR-06, Decree 356/2025
 * @author Phan Hải Minh
 */
public class DeclarationDto {
    private int declarationId;
    private String guestName;
    private String idType;
    private String idNumberMasked;
    private String nationality;
    private String nationalityCode;
    private LocalDate dateOfBirth;
    private String gender;
    private String issuingCountry;
    private LocalDate documentExpiryDate;
    /** Visa/miễn visa; null với khách Việt Nam hoặc khai báo lập trước khi hệ thống lưu dữ liệu visa. */
    private String visaStatus;
    private String visaNumberMasked;
    private LocalDate visaExpiryDate;
    // Các trường khai báo dành cho khách Việt Nam theo biểu mẫu cổng lưu trú trong nước.
    private String occupation;
    private String workplace;
    private String phone;
    private String ethnicity;
    private String residenceType;
    /** Địa chỉ thường trú khai báo gồm chi tiết, phường/xã và tỉnh/thành; null nếu không được ghi nhận. */
    private String homeAddress;
    private String stayReason;
    // Các trường khai báo dành cho khách nước ngoài theo mẫu NA17.
    private LocalDate temporaryResidenceUntil;
    /** Khách dưới 14 tuổi vào ngày đến, có thể đã khai bằng giấy khai sinh. */
    private boolean child;
    /**
     * Tờ khai của các lượt lưu trú khác có cùng số giấy tờ, mới nhất trước.
     * Trùng số giấy tờ không chứng minh là cùng người nên lễ tân cần đối chiếu trực tiếp.
     */
    private List<DeclarationRowResponse> otherStays = new ArrayList<>();

    public DeclarationDto() {}

    public DeclarationDto(int declarationId, String guestName, String idType, String idNumberMasked, String nationality) {
        this.declarationId = declarationId;
        this.guestName = guestName;
        this.idType = idType;
        this.idNumberMasked = idNumberMasked;
        this.nationality = nationality;
    }

    public int getDeclarationId() { return declarationId; }
    public void setDeclarationId(int declarationId) { this.declarationId = declarationId; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }

    public String getIdNumberMasked() { return idNumberMasked; }
    public void setIdNumberMasked(String idNumberMasked) { this.idNumberMasked = idNumberMasked; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public List<DeclarationRowResponse> getOtherStays() { return otherStays; }
    public void setOtherStays(List<DeclarationRowResponse> otherStays) { this.otherStays = otherStays; }

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale.ENGLISH);

    public String getNationalityCode() { return nationalityCode; }
    public void setNationalityCode(String nationalityCode) { this.nationalityCode = nationalityCode; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getIssuingCountry() { return issuingCountry; }
    public void setIssuingCountry(String issuingCountry) { this.issuingCountry = issuingCountry; }
    public LocalDate getDocumentExpiryDate() { return documentExpiryDate; }
    public void setDocumentExpiryDate(LocalDate documentExpiryDate) { this.documentExpiryDate = documentExpiryDate; }
    public String getVisaStatus() { return visaStatus; }
    public void setVisaStatus(String visaStatus) { this.visaStatus = visaStatus; }
    public String getVisaNumberMasked() { return visaNumberMasked; }
    public void setVisaNumberMasked(String visaNumberMasked) { this.visaNumberMasked = visaNumberMasked; }
    public LocalDate getVisaExpiryDate() { return visaExpiryDate; }
    public void setVisaExpiryDate(LocalDate visaExpiryDate) { this.visaExpiryDate = visaExpiryDate; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getWorkplace() { return workplace; }
    public void setWorkplace(String workplace) { this.workplace = workplace; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEthnicity() { return ethnicity; }
    public void setEthnicity(String ethnicity) { this.ethnicity = ethnicity; }
    public String getResidenceType() { return residenceType; }
    public void setResidenceType(String residenceType) { this.residenceType = residenceType; }
    public String getHomeAddress() { return homeAddress; }
    public void setHomeAddress(String homeAddress) { this.homeAddress = homeAddress; }
    public String getStayReason() { return stayReason; }
    public void setStayReason(String stayReason) { this.stayReason = stayReason; }
    public LocalDate getTemporaryResidenceUntil() { return temporaryResidenceUntil; }
    public void setTemporaryResidenceUntil(LocalDate temporaryResidenceUntil) { this.temporaryResidenceUntil = temporaryResidenceUntil; }
    public boolean isChild() { return child; }
    public void setChild(boolean child) { this.child = child; }

    /** Ngày sinh dạng "12 Mar 1990", hoặc rỗng với khai báo cũ chưa lưu ngày sinh. */
    public String getDateOfBirthLabel() { return dateOfBirth == null ? "" : dateOfBirth.format(DAY); }
    public String getDocumentExpiryLabel() { return documentExpiryDate == null ? "" : documentExpiryDate.format(DAY); }
    public String getTemporaryResidenceLabel() { return temporaryResidenceUntil == null ? "" : temporaryResidenceUntil.format(DAY); }
    public String getVisaExpiryLabel() { return visaExpiryDate == null ? "" : visaExpiryDate.format(DAY); }
}
