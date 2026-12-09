package com.grandhaven.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Thực thể ánh xạ bảng [residence_declaration], lưu khai báo lưu trú và giấy tờ đã mã hóa của khách.
 * 
 * Layer: Model
 * Module: 2
 * UC: UC08
 * BR: BR-06, Decree 356/2025, Law on Residence 2020
 * @author Phan Hải Minh
 */
public class ResidenceDeclaration {
    // Mỗi khai báo thuộc một room_booking cụ thể; qua room_booking mới truy được booking và người đặt.
    private int declarationId;
    private int roomBookingId;
    private String guestName;
    private String idType;
    // Số giấy tờ bản mã hóa để hiển thị/đối soát; hash chỉ dùng dò trùng, không dùng thay dữ liệu gốc.
    private String idNumberEncrypted;
    private String idNumberHash;
    // Thông tin cá nhân/giấy tờ phục vụ khai báo lưu trú; các giá trị nhạy cảm phải được Service bảo vệ trước DAO.
    private String nationality;
    private LocalDateTime declaredDate;
    private boolean reportedToAuthority;
    private LocalDate dateOfBirth;
    private String gender;
    private String nationalityCode;
    private String issuingCountryCode;
    private LocalDate documentExpiryDate;
    private String visaStatus;
    private String visaNumberEncrypted;
    private LocalDate visaExpiryDate;
    // Các trường khai báo dành cho khách Việt Nam theo biểu mẫu cổng lưu trú trong nước.
    private String occupation;
    private String workplace;
    private String phone;
    private String ethnicity;
    private String residenceType;
    private String addressCountryCode;
    private String addressProvince;
    private String addressWard;
    private String addressDetail;
    private String stayReason;
    // Trường dành cho khách nước ngoài theo mẫu NA17: ngày hết hạn thời gian tạm trú được cấp.
    private LocalDate temporaryResidenceUntil;

    public ResidenceDeclaration() {}

    public int getDeclarationId() { return declarationId; }
    public void setDeclarationId(int declarationId) { this.declarationId = declarationId; }

    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int roomBookingId) { this.roomBookingId = roomBookingId; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }

    public String getIdNumberEncrypted() { return idNumberEncrypted; }
    public void setIdNumberEncrypted(String idNumberEncrypted) { this.idNumberEncrypted = idNumberEncrypted; }

    public String getIdNumberHash() { return idNumberHash; }
    public void setIdNumberHash(String idNumberHash) { this.idNumberHash = idNumberHash; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public LocalDateTime getDeclaredDate() { return declaredDate; }
    public void setDeclaredDate(LocalDateTime declaredDate) { this.declaredDate = declaredDate; }

    public boolean isReportedToAuthority() { return reportedToAuthority; }
    public void setReportedToAuthority(boolean reportedToAuthority) { this.reportedToAuthority = reportedToAuthority; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getNationalityCode() { return nationalityCode; }
    public void setNationalityCode(String nationalityCode) { this.nationalityCode = nationalityCode; }

    public String getIssuingCountryCode() { return issuingCountryCode; }
    public void setIssuingCountryCode(String issuingCountryCode) { this.issuingCountryCode = issuingCountryCode; }

    public LocalDate getDocumentExpiryDate() { return documentExpiryDate; }
    public void setDocumentExpiryDate(LocalDate documentExpiryDate) { this.documentExpiryDate = documentExpiryDate; }

    public String getVisaStatus() { return visaStatus; }
    public void setVisaStatus(String visaStatus) { this.visaStatus = visaStatus; }

    public String getVisaNumberEncrypted() { return visaNumberEncrypted; }
    public void setVisaNumberEncrypted(String visaNumberEncrypted) { this.visaNumberEncrypted = visaNumberEncrypted; }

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
    public String getAddressCountryCode() { return addressCountryCode; }
    public void setAddressCountryCode(String addressCountryCode) { this.addressCountryCode = addressCountryCode; }
    public String getAddressProvince() { return addressProvince; }
    public void setAddressProvince(String addressProvince) { this.addressProvince = addressProvince; }
    public String getAddressWard() { return addressWard; }
    public void setAddressWard(String addressWard) { this.addressWard = addressWard; }
    public String getAddressDetail() { return addressDetail; }
    public void setAddressDetail(String addressDetail) { this.addressDetail = addressDetail; }
    public String getStayReason() { return stayReason; }
    public void setStayReason(String stayReason) { this.stayReason = stayReason; }
    public LocalDate getTemporaryResidenceUntil() { return temporaryResidenceUntil; }
    public void setTemporaryResidenceUntil(LocalDate temporaryResidenceUntil) { this.temporaryResidenceUntil = temporaryResidenceUntil; }
}
