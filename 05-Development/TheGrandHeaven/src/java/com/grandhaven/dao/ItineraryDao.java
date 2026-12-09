package com.grandhaven.dao;

import com.grandhaven.dto.response.ItineraryItemDto;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * DAO read-only cho lịch trình của booking (UC10): buổi spa (Module 3) và bữa ăn (Module 4).
 *
 * <p>Layer: DAO
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC10
 * <p>BR: Không có
 *
 * @author Phan Hải Minh
 */
public interface ItineraryDao {

    /** Lấy các buổi spa chưa hủy của booking và nhóm theo ngày. */
    Map<LocalDate, List<ItineraryItemDto>> findSpaSessions(int bookingId) throws SQLException;

    /** Lấy các bữa ăn chưa hủy của booking và nhóm theo ngày. */
    Map<LocalDate, List<ItineraryItemDto>> findMeals(int bookingId) throws SQLException;

    /** Lấy room_booking đang Checked-In để liên kết lịch trình với phòng; null nếu khách chưa nhận phòng. */
    Integer findCheckedInRoomBookingId(int bookingId) throws SQLException;

    /** Tìm booking chứa room_booking; trả null nếu không có suất ở đó. */
    Integer findBookingIdByRoomBooking(int roomBookingId) throws SQLException;
}
