package com.grandhaven.service.impl;

import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.model.SpaService;
import com.grandhaven.service.SpaCatalogService;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.dao.SpaServiceDao;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * SpaCatalogServiceImpl — cài đặt {@link SpaCatalogService}: danh mục dịch vụ spa công khai (Screen Flow: Spa Service
 * → Spa Service Details).
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      Không có (Screen Flow)
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SpaCatalogServlet] → SpaCatalogServiceImpl → SpaServiceDao.findAllActive() / findActiveById()
 *     → DB (spa_service)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaCatalogServiceImpl implements SpaCatalogService {

    private final SpaServiceDao spaServiceDao;

    /**
     * Tạo Service với DAO cho trước (constructor injection — ADR-M3-005).
     *
     * @param spaServiceDao DAO đọc bảng {@code spa_service}
     */
    public SpaCatalogServiceImpl(SpaServiceDao spaServiceDao) {
        this.spaServiceDao = spaServiceDao;
    }

    @Override
    public List<PaidServiceDto> listServices() {
        try {
            // UC11: danh mục công khai chỉ gồm dịch vụ đang hoạt động
            List<PaidServiceDto> out = new ArrayList<>();
            for (SpaService service : spaServiceDao.findAllActive()) {
                out.add(SpaMapper.toPaid(service));
            }
            return out;
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }

    @Override
    public PaidServiceDto getService(int spaServiceId) {
        try {
            SpaService service = spaServiceId <= 0 ? null : spaServiceDao.findActiveById(spaServiceId);
            if (service == null) {
                // UC11: dịch vụ không tồn tại hoặc đã ngừng → M3-006
                throw new BusinessException("M3-006");
            }
            return SpaMapper.toPaid(service);
        } catch (SQLException e) {
            throw SpaTransaction.mapSql(e, UUID.randomUUID().toString());
        }
    }
}
