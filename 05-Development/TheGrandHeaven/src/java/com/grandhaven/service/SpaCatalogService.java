package com.grandhaven.service;

import com.grandhaven.dto.response.PaidServiceDto;
import java.util.List;

/**
 * SpaCatalogService — danh mục dịch vụ spa công khai (màn hình "Spa Service" và "Spa Service Details" của Screen Flow).
 *
 * <p>Chỉ đọc master data, không cần đăng nhập. (Bổ sung theo Screen Flow, ngoài phạm vi UC11–UC15.)
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      Không có (Screen Flow)
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SpaCatalogServlet] → SpaCatalogService.method() → SpaServiceDao → DB (spa_service)
 *   ScheduleSpaSessionServlet / ReceptionSpaServlet → SpaCatalogService.getService() (tên, giá dịch vụ đang chọn)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface SpaCatalogService {

    /**
     * Danh sách dịch vụ đang bán cho màn hình "Spa Service" (không có UC — Screen Flow).
     *
     * @return các dịch vụ spa đang hoạt động
     * @throws com.grandhaven.spa.support.BusinessException M3-017 khi lỗi database
     */
    List<PaidServiceDto> listServices();

    /**
     * Chi tiết một dịch vụ cho màn hình "Spa Service Details" (không có UC — Screen Flow).
     *
     * @param spaServiceId mã dịch vụ
     * @return dịch vụ đang bán
     * @throws com.grandhaven.spa.support.BusinessException M3-006 khi dịch vụ không còn bán; M3-017 khi lỗi database
     */
    PaidServiceDto getService(int spaServiceId);
}
