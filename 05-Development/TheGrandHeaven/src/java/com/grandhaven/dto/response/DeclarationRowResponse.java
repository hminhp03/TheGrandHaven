package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Một tờ khai lưu trú và suất ở tương ứng để lễ tân tra cứu; số giấy tờ chỉ được truyền ở dạng đã che.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-03, BR-06
 *
 * @author Phan Hải Minh
 */
public class DeclarationRowResponse {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_TIME = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    private int declarationId;
    private int roomBookingId;
    private int bookingId;
    private String bookingCode;
    private String bookingStatus;
    private String guestName;
    private String idType;
    private String idNumberMasked;
    /**
     * DAO tạm điền dữ liệu để Service che hoặc giải mã theo quyền; Service luôn xóa giá trị này trước khi trả kết quả,
     * do đó số giấy tờ không được đưa tới JSP.
     */
    private String idNumberEncrypted;
    private String nationality;
    private LocalDateTime declaredAt;
    private boolean reportedToAuthority;
    private String bookerName;
    private String bookerEmail;
    private String categoryName;
    /** Null cho tới khi lễ tân gán villa tại bước check-in. */
    private String villaNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int guestCount;
    private String nationalityCode;
    private LocalDate dateOfBirth;
    private String gender;
    private String issuingCountryCode;
    /** Dùng cho cảnh báo giấy tờ trùng ở một lượt lưu trú khác có ngày giao nhau với booking hiện tại. */
    private boolean overlapsCurrentStay;

    public int getDeclarationId() { return declarationId; }
    public void setDeclarationId(int declarationId) { this.declarationId = declarationId; }
    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int roomBookingId) { this.roomBookingId = roomBookingId; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }
    public String getIdNumberMasked() { return idNumberMasked; }
    public void setIdNumberMasked(String idNumberMasked) { this.idNumberMasked = idNumberMasked; }
    public String getIdNumberEncrypted() { return idNumberEncrypted; }
    public void setIdNumberEncrypted(String idNumberEncrypted) { this.idNumberEncrypted = idNumberEncrypted; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public LocalDateTime getDeclaredAt() { return declaredAt; }
    public void setDeclaredAt(LocalDateTime declaredAt) { this.declaredAt = declaredAt; }
    public boolean isReportedToAuthority() { return reportedToAuthority; }
    public void setReportedToAuthority(boolean reportedToAuthority) { this.reportedToAuthority = reportedToAuthority; }
    public String getBookerName() { return bookerName; }
    public void setBookerName(String bookerName) { this.bookerName = bookerName; }
    public String getBookerEmail() { return bookerEmail; }
    public void setBookerEmail(String bookerEmail) { this.bookerEmail = bookerEmail; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

    /** Ngày lưu trú dạng "22 Oct 2026". */
    public String getCheckInLabel() { return checkIn == null ? "" : checkIn.format(DAY); }
    public String getCheckOutLabel() { return checkOut == null ? "" : checkOut.format(DAY); }
    /** Thời điểm lập tờ khai dạng "22 Oct 2026, 15:40". */
    public String getDeclaredLabel() { return declaredAt == null ? "" : declaredAt.format(DAY_TIME); }

    /** Trạng thái booking theo nhãn dùng tại quầy. */
    public String getStatusLabel() {
        return switch (bookingStatus == null ? "" : bookingStatus) {
            case "Pending" -> "Awaiting payment";
            case "Confirmed" -> "Confirmed";
            case "Checked-In" -> "In house";
            case "Checked-Out" -> "Checked out";
            case "Cancelled" -> "Cancelled";
            default -> bookingStatus;
        };
    }

    /** Nhóm màu chip của nhãn trạng thái: ok, info, warn, done hoặc urgent. */
    public String getStatusTone() {
        return switch (bookingStatus == null ? "" : bookingStatus) {
            case "Pending" -> "warn";
            case "Confirmed" -> "info";
            case "Checked-In" -> "ok";
            case "Cancelled" -> "urgent";
            default -> "done";
        };
    }

    public String getNationalityCode() { return nationalityCode; }
    public void setNationalityCode(String nationalityCode) { this.nationalityCode = nationalityCode; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getIssuingCountryCode() { return issuingCountryCode; }
    public void setIssuingCountryCode(String issuingCountryCode) { this.issuingCountryCode = issuingCountryCode; }
    public boolean isOverlapsCurrentStay() { return overlapsCurrentStay; }
    public void setOverlapsCurrentStay(boolean overlapsCurrentStay) { this.overlapsCurrentStay = overlapsCurrentStay; }
    /** Ngày ISO dùng cho nút điền lại thông tin đã tra cứu. */
    public String getDateOfBirthIso() { return dateOfBirth == null ? "" : dateOfBirth.toString(); }
}
