package com.grandhaven.service;

/**
 * Dịch vụ xóa vĩnh viễn dữ liệu sức khỏe của khách.
 *
 * Layer: Service
 * Module: 1
 * UC: UC05
 * BR: BR-05
 * @author TheGrandHaven Team
 */
public interface DataDeletionService {
    /** BR-05: Tìm hồ sơ của tài khoản mà không tạo mới. Trả 0 nếu hồ sơ chưa có. */
    int findGuestProfileId(int accountId) throws Exception;
    /** BR-05: Kiểm tra khách có đủ điều kiện xóa dữ liệu sức khỏe không. */
    boolean checkDeletionEligibility(int guestProfileId) throws Exception;
    /** BR-05: Xóa vĩnh viễn dữ liệu sau khi xác nhận mật khẩu và ghi nhật ký trong cùng giao dịch. */
    void permanentDelete(int guestProfileId, int accountId, String confirmedPassword) throws Exception;
}
