package com.grandhaven.dto.request;

import com.grandhaven.constant.Gender;
import com.grandhaven.constant.IdDocumentType;
import com.grandhaven.constant.ResidenceType;
import com.grandhaven.constant.VisaStatus;

import java.time.LocalDate;

/**
 * Dữ liệu tạo tờ khai lưu trú gồm thông tin khách và giấy tờ; tùy quốc tịch, bổ sung địa chỉ/lý do lưu trú cho khách
 * Việt Nam hoặc thời hạn tạm trú theo mẫu NA17 cho khách nước ngoài. Service suy ra tên quốc gia từ nationalityCode.
 *
 * Layer: DTO Request
 * Module: 2
 * UC: UC08
 * BR: BR-06, Decree 356/2025
 * @author Phan Hải Minh
 */
public class ResidenceDeclarationRequest {
    private int bookingId;
    private String guestName;
    private IdDocumentType idType;
    private String idNumber;
    private String nationality;
    /** Mã quốc gia ISO 3166-1 alpha-2 chọn từ danh sách, ví dụ VN hoặc US. */
    private String nationalityCode;
    private LocalDate dateOfBirth;
    private Gender gender;
    /** Quốc gia cấp giấy tờ tùy thân; thông tin này có thể khác quốc tịch. */
    private String issuingCountryCode;
    private LocalDate documentExpiryDate;
    /** Chỉ dùng cho khách nước ngoài. */
    private VisaStatus visaStatus;
    private String visaNumber;
    private LocalDate visaExpiryDate;
    /** Chỉ dùng cho khách Việt Nam theo biểu mẫu cổng khai báo lưu trú trong nước. */
    private String occupation;
    private String workplace;
    private String phone;
    private String ethnicity;
    private ResidenceType residenceType;
    /** Quốc gia của địa chỉ thường trú khai báo; mặc định là Việt Nam nếu khách không sống ở nước ngoài. */
    private String addressCountryCode;
    private String addressProvince;
    private String addressWard;
    private String addressDetail;
    private String stayReason;
    /** Chỉ dùng cho khách nước ngoài theo mẫu NA17: ngày hết hạn tạm trú ghi trên visa hoặc dấu nhập cảnh. */
    private LocalDate temporaryResidenceUntil;

    public ResidenceDeclarationRequest() {}

    public ResidenceDeclarationRequest(int bookingId, String guestName, IdDocumentType idType, String idNumber, String nationality) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.idType = idType;
        this.idNumber = idNumber;
        this.nationality = nationality;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public IdDocumentType getIdType() { return idType; }
    public void setIdType(IdDocumentType idType) { this.idType = idType; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getNationalityCode() { return nationalityCode; }
    public void setNationalityCode(String nationalityCode) { this.nationalityCode = nationalityCode; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    public String getIssuingCountryCode() { return issuingCountryCode; }
    public void setIssuingCountryCode(String issuingCountryCode) { this.issuingCountryCode = issuingCountryCode; }

    public LocalDate getDocumentExpiryDate() { return documentExpiryDate; }
    public void setDocumentExpiryDate(LocalDate documentExpiryDate) { this.documentExpiryDate = documentExpiryDate; }

    public VisaStatus getVisaStatus() { return visaStatus; }
    public void setVisaStatus(VisaStatus visaStatus) { this.visaStatus = visaStatus; }

    public String getVisaNumber() { return visaNumber; }
    public void setVisaNumber(String visaNumber) { this.visaNumber = visaNumber; }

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
    public ResidenceType getResidenceType() { return residenceType; }
    public void setResidenceType(ResidenceType residenceType) { this.residenceType = residenceType; }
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
