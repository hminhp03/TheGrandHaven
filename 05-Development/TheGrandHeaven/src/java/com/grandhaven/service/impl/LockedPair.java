package com.grandhaven.service.impl;

/**
 * Kết quả khoá + kiểm tra một cặp liệu trình đôi (Q14, SYNC [S23]): phòng đôi đã khoá và hai lệnh đặt / đổi lịch đã
 * được kiểm tra dưới khoá. Khi đổi lịch, therapist của hai lệnh có thể đã được hoán đổi để mỗi buổi không nhận
 * therapist cũ của buổi kia (tránh báo trùng lịch nhầm với chính buổi cũ của cặp).
 *
 * @param slot   phòng đôi + giờ của cả cặp
 * @param first  lệnh của người thứ nhất
 * @param second lệnh của người thứ hai
 */
record LockedPair(LockedSlot slot, BookingCommand first, BookingCommand second) {
}
