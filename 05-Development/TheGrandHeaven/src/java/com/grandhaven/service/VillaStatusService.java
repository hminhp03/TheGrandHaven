package com.grandhaven.service;

import com.grandhaven.dto.request.VillaStatusChangeRequest;
import com.grandhaven.dto.response.BulkResultResponse;
import com.grandhaven.dto.response.VillaBoardResponse;
import com.grandhaven.dto.response.VillaDetailResponse;

import java.sql.SQLException;
import java.util.List;

/**
 * Service Interface cho UC09 — bảng trạng thái villa của lễ tân.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC09 (AF09-1, EF09-1)
 * <p>BR: BR-03, BR-09, BR-11
 *
 * @author Phan Hải Minh
 */
public interface VillaStatusService {

    /** @param filter bộ lọc tìm kiếm các ô villa; null để hiển thị toàn bộ villa đang vận hành */
    VillaBoardResponse getBoard(com.grandhaven.dto.request.VillaFilter filter) throws SQLException;

    /**
     * UC09: đổi trạng thái front desk hoặc housekeeping của một villa theo bảng chuyển tiếp (VillaStatusPolicy);
     * chuyển tiếp không hợp lệ → M2-017 (EF09-1 khi villa còn khách, BR-09 khi còn báo cáo bảo trì).
     */
    void changeStatus(int actorAccountId, VillaStatusChangeRequest request) throws SQLException;

    /** AF09-1: đánh dấu hàng loạt villa Dirty → Clean và trả riêng danh sách cập nhật/thất bại. */
    BulkResultResponse bulkMarkClean(int actorAccountId, List<Integer> villaIds) throws SQLException;

    /** UC09 bước 2: lấy chi tiết villa, khách hiện tại và lịch sử booking; trả null nếu không tìm thấy. */
    VillaDetailResponse getVillaDetail(int villaId) throws SQLException;

    /**
     * AF09-1: chuyển các villa đã dọn xong sang Vacant và Clean.
     * Villa còn khách check-in bị từ chối theo EF09-1; kết quả từng villa được trả riêng.
     */
    BulkResultResponse bulkMakeAvailable(int actorAccountId, List<Integer> villaIds) throws SQLException;
}
