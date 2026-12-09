package com.grandhaven.util;

/**
 * Kiểm tra đường dẫn đích nội bộ của luồng booking khi chuyển qua màn hình xác thực.
 *
 * <p>Layer: Utility
 * <p>Module: 1 and 2
 * <p>UC: UC01, UC02, UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public final class BookingContinuation {

    private BookingContinuation() {
    }

    public static String sanitize(String candidate) {
        if (candidate == null) {
            return null;
        }
        if (candidate.matches("/my-bookings|/reception/(?:dashboard|arrivals|bookings|villas)")) {
            return candidate;
        }
        if (candidate.matches("/booking/new(?:\\?packageId=[1-9][0-9]*"
                + "(?:&villaCategoryId=[1-9][0-9]*)?"
                + "|\\?villaCategoryId=[1-9][0-9]*)?")) {
            return candidate;
        }
        // Trang kết quả khi VNPay quay về nhưng session đã mất: chỉ nhận danh sách ID booking;
        // trang xác nhận tự kiểm tra quyền sở hữu.
        if (candidate.matches("/booking/confirmation\\?ids=[1-9][0-9]*(?:,[1-9][0-9]*){0,9}")) {
            return candidate;
        }
        // Tóm tắt một hay nhiều villa theo cấu trúc room=<villaCategoryId>:<packageId>:<guests>.
        if (candidate.matches("/booking/summary\\?checkIn=\\d{4}-\\d{2}-\\d{2}"
                + "&checkOut=\\d{4}-\\d{2}-\\d{2}"
                + "(?:&room=[1-9][0-9]*:[1-9][0-9]*:[1-9][0-9]*(?::[0-9]+)?){1,5}")) {
            return candidate;
        }
        return null;
    }
}
