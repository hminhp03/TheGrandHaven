package com.grandhaven.service;

import com.grandhaven.dto.request.ExtraFbOrderRequest;
import com.grandhaven.dto.response.ExtraFbOrderResponse;
import com.grandhaven.dto.response.FilteredMenuResponse;

/**
 * ExtraFbService — Gọi món thêm à-la-carte và cộng vào phòng (UC19).
 *
 * <p>Layer:   Service (interface)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19
 * <p>BR:      BR-02, BR-07
 * <p>Actor:   Guest
 *
 * <p>Theo UC19 (tài liệu chung): thực đơn à-la-carte KHÔNG lọc theo hồ sơ (khách tự xem nhãn
 * "Contains"); phí luôn cộng vào folio của phòng — không có thanh toán ngay.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 * @version 1.3
 */
public interface ExtraFbService {

    /**
     * UC19 bước 1: món {@code meal_type = 'A-la-carte'} còn bán, kèm danh sách nhóm món.
     * @throws com.grandhaven.exception.BusinessException M4-003 khi không có phòng Checked-In
     */
    default FilteredMenuResponse getAlacarteMenu(int guestProfileId) {
        return getAlacarteMenu(guestProfileId, null);
    }

    /**
     * Như {@link #getAlacarteMenu(int)}, kiểm tra phòng {@code roomBookingId} thuộc khách.
     *
     * @param guestProfileId khách đang đăng nhập
     * @param roomBookingId  phòng khách đã chọn; {@code null} khi khách chỉ có một phòng
     * @return các món gọi thêm và nhóm món
     * @throws com.grandhaven.exception.BusinessException M4-003, M4-015, M4-013
     */
    FilteredMenuResponse getAlacarteMenu(int guestProfileId, Integer roomBookingId);

    /**
     * UC19 bước 2–4: đơn + món + dòng phí folio + audit trong MỘT transaction (ADR-M4-002).
     * @throws com.grandhaven.exception.BusinessException M4-001, M4-002, M4-003, M4-005, M4-006, M4-013
     */
    default ExtraFbOrderResponse placeOrder(int guestProfileId, int actorAccountId, ExtraFbOrderRequest request) {
        return placeOrder(guestProfileId, null, actorAccountId, request);
    }

    /**
     * Như {@link #placeOrder(int, int, ExtraFbOrderRequest)}; phí cộng vào folio của đúng phòng {@code roomBookingId}.
     *
     * @param guestProfileId khách đang đăng nhập
     * @param roomBookingId  phòng khách đã chọn; {@code null} khi khách chỉ có một phòng
     * @param actorAccountId tài khoản ghi vào audit_log
     * @param request        ngày, bữa đi kèm và các món
     * @return đơn vừa tạo
     * @throws com.grandhaven.exception.BusinessException M4-001, M4-002, M4-003, M4-005, M4-006, M4-013, M4-015
     */
    ExtraFbOrderResponse placeOrder(int guestProfileId, Integer roomBookingId, int actorAccountId,
                                    ExtraFbOrderRequest request);
}
