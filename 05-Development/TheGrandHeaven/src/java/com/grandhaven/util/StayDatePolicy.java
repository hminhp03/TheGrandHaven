package com.grandhaven.util;

import com.grandhaven.exception.BusinessException;
import java.time.LocalDate;

/**
 * Quy tắc thuần để kiểm tra ngày và tính thời lượng kỳ lưu trú của booking.
 * 
 * Layer: Util
 * Module: 2
 * UC: UC07
 * BR: L6, M2-003
 * @author Phan Hải Minh
 */
public class StayDatePolicy {

    /** Tính ngày check-out theo ngày nhận phòng và độ dài lưu trú của gói. */
    public static LocalDate checkOutFor(LocalDate checkIn, int durationDays) {
        if (checkIn == null) return null;
        if (durationDays < 1) durationDays = 1;
        return checkIn.plusDays(durationDays);
    }

    /** Kiểm tra ngày nhận phòng không ở quá khứ và không vượt quá giới hạn đặt trước một năm. */
    public static void validateCheckIn(LocalDate checkIn, LocalDate today) {
        if (checkIn == null) {
            throw new BusinessException("M2-001", "Check-in date cannot be empty", 400);
        }
        if (today == null) {
            today = LocalDate.now();
        }
        if (checkIn.isBefore(today)) {
            throw new BusinessException("M2-003", "Check-in date cannot be in the past", 409);
        }
        if (checkIn.isAfter(today.plusDays(365))) {
            throw new BusinessException("M2-003", "Check-in date cannot be more than 1 year in advance", 409);
        }
    }

    /** Số đêm tối đa cho một booking. */
    public static final int MAX_NIGHTS = 30;

    /**
     * Kiểm tra khoảng lưu trú do khách chọn: check-in hợp lệ, check-out sau check-in, tối đa {@value #MAX_NIGHTS} đêm.
     *
     * @return số đêm
     */
    // Đọc hiểu: Kiểm tra ngày nhận phòng và khoảng lưu trú hợp lệ từ 1 đến 30 đêm.
    public static int validateStay(LocalDate checkIn, LocalDate checkOut, LocalDate today) {
        validateCheckIn(checkIn, today);
        if (checkOut == null) {
            throw new BusinessException("M2-001", "Check-out date cannot be empty", 400);
        }
        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights < 1) {
            throw new BusinessException("M2-003", "Check-out must be after check-in", 409);
        }
        if (nights > MAX_NIGHTS) {
            throw new BusinessException("M2-003",
                    "A single booking cannot exceed " + MAX_NIGHTS + " nights", 409);
        }
        return (int) nights;
    }
}
