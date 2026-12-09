package com.grandhaven.service;

import com.grandhaven.dto.request.VillaFilter;
import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.dto.response.VillaCatalogResponse;
import com.grandhaven.dto.response.VillaInventoryPage;
import com.grandhaven.model.Amenity;
import com.grandhaven.model.MenuItem;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.model.SpaService;
import com.grandhaven.model.Villa;
import com.grandhaven.model.VillaCategory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Dịch vụ quản lý danh mục dùng chung (UC04).
 *
 * Layer: Service
 * Module: 1
 * UC: UC04, UC16
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public interface MasterDataService {
    VillaCatalogResponse searchVillaCategories(VillaSearchCriteria criteria) throws SQLException;

    List<Amenity> getAmenityOptions() throws SQLException;

    VillaInventoryPage searchVillas(VillaFilter filter) throws SQLException;

    void saveVilla(Villa villa, int operatorId) throws Exception;

    void toggleVilla(int villaId, boolean active, int operatorId) throws Exception;
    List<SpaService> getAllSpaServices() throws SQLException;
    List<RetreatPackage> getAllRetreatPackages() throws SQLException;
    java.util.Map<String, java.util.Map<String, String>> getDiningContent() throws SQLException;

    java.util.Map<String, Boolean> getDiningAvailability() throws SQLException;

    List<MenuItem> getAllMenuItems() throws SQLException;

    int getVillaCategoryImpact(int id) throws Exception;
    int getSpaServiceImpact(int id) throws Exception;
    int getRetreatPackageImpact(int id) throws Exception;

    void saveVillaCategory(VillaCategory category, Map<Integer, String> amenities,
                           boolean acknowledgeImpact, int operatorId) throws Exception;
    void saveSpaService(SpaService service, boolean acknowledgeImpact, int operatorId) throws Exception;
    void saveRetreatPackage(RetreatPackage pkg, boolean acknowledgeImpact, int operatorId) throws Exception;
    void saveMenuItem(MenuItem item, int operatorId) throws Exception;

    void toggleVillaCategory(int id, boolean active, boolean acknowledgeImpact, int operatorId) throws Exception;
    void toggleSpaService(int id, boolean active, boolean acknowledgeImpact, int operatorId) throws Exception;
    void toggleRetreatPackage(int id, boolean active, boolean acknowledgeImpact, int operatorId) throws Exception;
    void toggleMenuItem(int id, boolean available, int operatorId) throws Exception;
}
