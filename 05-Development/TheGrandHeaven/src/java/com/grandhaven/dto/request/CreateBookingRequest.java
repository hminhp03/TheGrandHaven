package com.grandhaven.dto.request;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu UC07 để tạo một booking gồm kỳ lưu trú, một hoặc nhiều villa và thông tin người đặt.
 *
 * <p>Layer: DTO Request
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Data BR #8, #14
 *
 * @author TheGrandHaven Team
 */
public class CreateBookingRequest {
    private LocalDate checkIn;
    private LocalDate checkOut;
    private String title;
    private String firstName;
    private String surname;
    private String phoneCode;
    private String phone;
    private String email;
    private String country;
    private String specialRequest;
    private List<BookingRoomRequest> rooms = new ArrayList<>();

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
    public String getPhoneCode() { return phoneCode; }
    public void setPhoneCode(String phoneCode) { this.phoneCode = phoneCode; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getSpecialRequest() { return specialRequest; }
    public void setSpecialRequest(String specialRequest) { this.specialRequest = specialRequest; }
    public List<BookingRoomRequest> getRooms() { return rooms; }
    public void setRooms(List<BookingRoomRequest> rooms) { this.rooms = rooms; }
}
