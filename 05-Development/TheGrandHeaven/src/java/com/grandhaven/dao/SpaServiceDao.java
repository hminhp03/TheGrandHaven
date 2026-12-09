package com.grandhaven.dao;

import com.grandhaven.model.SpaService;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO interface for spa_service (UC04, UC11).
 * 
 * Layer: DAO
 * Module: 1, 3
 * UC: UC04, UC11
 * BR: Không có
 * @author TheGrandHaven Team
 */
public interface SpaServiceDao {
    List<SpaService> findAll();
    List<SpaService> getActiveServices();
    SpaService findById(int id);
    int insert(SpaService service) throws SQLException;
    void update(SpaService service) throws SQLException;
    void toggleActive(int serviceId, boolean isActive) throws SQLException;
    int countUpcomingSessions(int serviceId) throws SQLException;
    boolean existsByName(String name, int excludeId) throws SQLException;
}
