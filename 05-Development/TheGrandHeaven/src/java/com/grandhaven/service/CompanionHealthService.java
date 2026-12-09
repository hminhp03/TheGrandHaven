package com.grandhaven.service;

import com.grandhaven.dto.request.CompanionHealthForm;
import com.grandhaven.dto.response.CompanionHealthResponse;
import com.grandhaven.dto.response.CompanionDeleteTarget;
import com.grandhaven.dto.response.CompanionHealthSummary;
import com.grandhaven.dto.response.MyBookingCardDto;
import java.util.List;

/**
 * Hồ sơ sức khỏe nhập hộ cho khách đi cùng (chỉ có tên trong bản khai lưu trú) và xoá theo gói.
 *
 * <p>Layer: Service Interface
 * <p>Module: 1
 * <p>UC: UC02, UC05
 * <p>BR: BR-03, BR-04
 *
 * @author TheGrandHaven Team
 */
public interface CompanionHealthService {

    CompanionHealthResponse view(int accountId, int guestProfileId, Integer bookingId, Integer declarationId)
            throws Exception;

    /**
     * Lưu hồ sơ của một khách đi cùng, cùng cách với hồ sơ của chính mình (UC02): chế độ ăn và dị ứng gửi lên thì thay
     * toàn bộ danh mục đó; tình trạng thể chất nhập mới thì THAY dòng cũ (giống chủ tài khoản). Người đặt phải tick xác nhận
     * (BR-04); chỉ khách của chính phòng thuộc gói đã check-in của người đặt, và chỉ khách không có tài khoản riêng.
     *
     * @throws IllegalArgumentException khi thiếu xác nhận, dữ liệu sai hoặc không có quyền với khách này
     */
    void save(int accountId, int guestProfileId, int bookingId, int declarationId, CompanionHealthForm form)
            throws Exception;

    void deleteItem(int accountId, int guestProfileId, int bookingId, int declarationId, int healthProfileId)
            throws Exception;

    int deleteBookingData(int accountId, int bookingId, String confirmedPassword, String ipAddress) throws Exception;

    int deleteGuestData(int accountId, int guestProfileId, int bookingId, int declarationId, String confirmedPassword,
            String ipAddress) throws Exception;

    List<CompanionHealthSummary> declaredProfiles(int accountId, int guestProfileId) throws Exception;

    List<CompanionDeleteTarget> deleteTargets(int accountId, int guestProfileId) throws Exception;

    List<MyBookingCardDto> selfStays(int guestProfileId) throws Exception;

    boolean selfStayInProgress(int accountId) throws Exception;

    void verifyPassword(int accountId, String confirmedPassword) throws Exception;
}
