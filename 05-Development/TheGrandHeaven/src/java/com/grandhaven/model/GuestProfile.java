package com.grandhaven.model;

import java.time.LocalDate;

/**
 * Thực thể ánh xạ bảng [guest_profile], liên kết hồ sơ khách với tài khoản để đặt và quản lý booking.
 * 
 * Layer: Model
 * Module: 1, 2
 * UC: UC01, UC07, UC08
 * BR: Không có
 * @author Phan Hải Minh
 */
public class GuestProfile {
    private int guestProfileId;
    private int accountId;
    private LocalDate dateOfBirth;
    private String gender;
    private String nationality;
    private String idNumber;
    private String idType;
    private String idDataEncrypted;
    private int loyaltyPoints;

    public GuestProfile() {}

    public int getGuestProfileId() { return guestProfileId; }
    public void setGuestProfileId(int guestProfileId) { this.guestProfileId = guestProfileId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String nationality() { return nationality; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }

    public String getIdDataEncrypted() { return idDataEncrypted; }
    public void setIdDataEncrypted(String idDataEncrypted) { this.idDataEncrypted = idDataEncrypted; }

    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(int loyaltyPoints) { this.loyaltyPoints = loyaltyPoints; }
}
