package com.grandhaven.service.impl;

import com.grandhaven.dao.AmenityDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.MenuItemDao;
import com.grandhaven.dao.RetreatPackageDao;
import com.grandhaven.dao.SpaServiceDao;
import com.grandhaven.dao.VillaCategoryDao;
import com.grandhaven.dao.VillaDao;
import com.grandhaven.dao.impl.AmenityDaoImpl;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.MenuItemDaoImpl;
import com.grandhaven.dao.impl.RetreatPackageDaoImpl;
import com.grandhaven.dao.impl.SpaServiceDaoImpl;
import com.grandhaven.dao.impl.VillaCategoryDaoImpl;
import com.grandhaven.dao.impl.VillaDaoImpl;
import com.grandhaven.dto.request.VillaFilter;
import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.dto.response.VillaCatalogResponse;
import com.grandhaven.dto.response.VillaInventoryPage;
import com.grandhaven.model.Amenity;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.MenuItem;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.model.SpaService;
import com.grandhaven.model.Villa;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.service.MasterDataService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Xử lý nghiệp vụ danh mục dùng chung (UC04).
 *
 * Layer: Service
 * Module: 1
 * UC: UC04, UC16
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public class MasterDataServiceImpl implements MasterDataService {

    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(MasterDataServiceImpl.class.getName());

    private final VillaCategoryDao villaCategoryDao = new VillaCategoryDaoImpl();
    private final SpaServiceDao spaServiceDao = new SpaServiceDaoImpl();
    private final RetreatPackageDao retreatPackageDao = new RetreatPackageDaoImpl();
    private final AuditLogDao auditLogDao = new AuditLogDaoImpl();
    private final AmenityDao amenityDao = new AmenityDaoImpl();
    private final VillaDao villaDao = new VillaDaoImpl();
    private final MenuItemDao menuItemDao = new MenuItemDaoImpl();

    @Override
    // UC04: Nạp danh mục hạng villa theo tiêu chí lọc để hiển thị trên trang Master Data.
    public VillaCatalogResponse searchVillaCategories(VillaSearchCriteria criteria) throws SQLException {
        return VillaCatalogAssembler.assemble(villaCategoryDao, amenityDao, criteria);
    }

    @Override
    // Danh sách tiện ích được dùng khi Admin tạo/sửa hạng villa.
    public List<Amenity> getAmenityOptions() throws SQLException {
        return amenityDao.findActiveWithUsage();
    }

    @Override
    // Tìm villa thực tế cho tab inventory; villa khác với danh mục hạng villa.
    public VillaInventoryPage searchVillas(VillaFilter filter) throws SQLException {
        return villaDao.searchInventory(filter);
    }

    @Override
    // Đọc hiểu: Kiểm tra số villa trùng; chặn đổi số hoặc hạng khi còn đặt phòng chưa hoàn tất.
    // UC04: Sau khi hợp lệ, Service gọi VillaDao để thêm/cập nhật bảng villa và ghi audit.
    public void saveVilla(Villa villa, int operatorId) throws Exception {
        String number = villa.getVillaNumber() == null ? "" : villa.getVillaNumber().trim();
        if (number.isEmpty() || number.length() > 50 || !number.matches("[A-Za-z0-9][A-Za-z0-9 .\\-]*")) {
            throw new IllegalArgumentException("Số villa chỉ gồm chữ, số, dấu gạch ngang (tối đa 50 ký tự).");
        }
        if (villa.getVillaCategoryId() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn hạng biệt thự.");
        }
        villa.setVillaNumber(number);
        int villaId = villa.getVillaId();
        if (villaDao.existsByNumber(number, villaId)) {
            throw new IllegalArgumentException("Số villa " + number + " đã tồn tại.");
        }
        if (villaId > 0) {
            Villa current = villaDao.findById(villaId);
            if (current == null) {
                throw new IllegalArgumentException("Không tìm thấy villa.");
            }
            int open = villaDao.countOpenBookings(villaId);
            if (open > 0 && (current.getVillaCategoryId() != villa.getVillaCategoryId()
                    || !current.getVillaNumber().equals(number))) {
                throw new IllegalStateException("Villa đang có " + open
                        + " đặt phòng chưa hoàn tất, không thể đổi hạng hoặc số villa.");
            }
            villaDao.update(villa);
            logAudit(operatorId, "UPDATE", "villa", "VillaUpdated", villaId, open);
        } else {
            int newId = villaDao.insert(villa);
            logAudit(operatorId, "CREATE", "villa", "VillaCreated", newId, 0);
        }
    }

    @Override
    // Đọc hiểu: Chặn ngừng khai thác villa khi còn đặt phòng chưa hoàn tất hoặc đang có khách.
    // Trạng thái này ảnh hưởng trực tiếp việc phân phòng cho các booking.
    public void toggleVilla(int villaId, boolean active, int operatorId) throws Exception {
        Villa villa = villaDao.findById(villaId);
        if (villa == null) {
            throw new IllegalArgumentException("Không tìm thấy villa.");
        }
        if (!active) {
            int open = villaDao.countOpenBookings(villaId);
            if (open > 0 || "Occupied".equals(villa.getFrontDeskStatus())) {
                throw new IllegalStateException("Villa " + villa.getVillaNumber()
                        + " đang có đặt phòng hoặc khách lưu trú, không thể ngừng khai thác.");
            }
        }
        villaDao.setActive(villaId, active);
        logAudit(operatorId, "UPDATE", "villa", "VillaStatusToggled", villaId, 0);
    }

    @Override
    // Nạp dịch vụ Spa mà các lịch trị liệu ở module Spa tham chiếu.
    public List<SpaService> getAllSpaServices() throws SQLException {
        return spaServiceDao.findAll();
    }

    @Override
    // Nạp gói nghỉ dưỡng mà luồng booking sử dụng.
    public List<RetreatPackage> getAllRetreatPackages() throws SQLException {
        return retreatPackageDao.findAll();
    }

    @Override
    // Lấy nội dung thực đơn theo nhóm để giao diện Food hiển thị.
    public java.util.Map<String, java.util.Map<String, String>> getDiningContent() throws SQLException {
        java.util.Map<String, java.util.Map<String, String>> result = new java.util.HashMap<>();
        List<MenuItem> items = getAllMenuItems();
        items.sort(java.util.Comparator.comparingInt(MenuItem::getMenuItemId));
        for (MenuItem item : items) {
            String slot = defaultDiningImage(item.getMenuItemId());
            slot = slot.substring(slot.lastIndexOf('/') + 1).replace(".svg", "");
            if ("_placeholder".equals(slot)) slot = com.grandhaven.util.FnbI18nUtil.dishSlug(item.getItemName());
            java.util.Map<String, String> value = new java.util.HashMap<>();
            value.put("name", item.getItemName());
            value.put("description", item.getDescription() == null ? "" : item.getDescription());
            value.put("image", item.getImagePath());
            value.put("available", Boolean.toString(item.isAvailable()));
            result.putIfAbsent(slot, value);
        }
        return result;
    }

    @Override
    // Lấy trạng thái còn bán/ngừng bán của từng món cho giao diện.
    public java.util.Map<String, Boolean> getDiningAvailability() throws SQLException {
        java.util.Map<String, Boolean> result = new java.util.HashMap<>();
        getDiningContent().forEach((slot, value) -> result.put(slot, Boolean.parseBoolean(value.get("available"))));
        return result;
    }

    @Override
    // Nạp món ăn mà module F&B dùng khi tạo đơn.
    public List<MenuItem> getAllMenuItems() throws SQLException {
        List<MenuItem> items = menuItemDao.findAll();
        for (MenuItem item : items) {
            if (item.getImagePath() == null || item.getImagePath().isBlank()) {


                String photo = com.grandhaven.util.DishImages.defaultPhoto(item.getItemName());
                item.setImagePath(photo != null ? photo : defaultDiningImage(item.getMenuItemId()));
            }
        }
        return items;
    }

    @Override
    // Đếm booking còn liên quan để giải thích tác động khi ngừng hạng villa.
    public int getVillaCategoryImpact(int id) throws Exception {
        return villaCategoryDao.countActiveBookings(id);
    }

    @Override
    // Đếm lịch hoặc booking dùng dịch vụ Spa trước khi ngừng dịch vụ.
    public int getSpaServiceImpact(int id) throws Exception {
        return spaServiceDao.countUpcomingSessions(id);
    }

    @Override
    // Đếm booking còn dùng gói nghỉ dưỡng trước khi ngừng bán.
    public int getRetreatPackageImpact(int id) throws Exception {
        return retreatPackageDao.countActiveBookings(id);
    }

    @Override
    // Đọc hiểu: Kiểm tra tên, sức chứa, diện tích và giá; chặn ngừng hạng còn đặt phòng liên quan.
    // Lưu cả liên kết tiện ích của hạng villa; các module booking/inventory dùng danh mục này.
    public void saveVillaCategory(VillaCategory category, Map<Integer, String> amenities,
                                  boolean acknowledgeImpact, int operatorId) throws Exception {
        if (category.getCategoryName() == null || category.getCategoryName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên hạng biệt thự không được để trống.");
        }

        if (category.getMaxOccupancy() < 1 || category.getBedroomCount() < 1 || category.getAreaSqm() < 1) {
            throw new IllegalArgumentException("Sức chứa, số phòng ngủ và diện tích phải lớn hơn 0.");
        }
        if (category.getBasePricePerNight() == null || category.getBasePricePerNight().signum() < 0) {
            throw new IllegalArgumentException("Giá mỗi đêm không hợp lệ.");
        }

        int catId = category.getVillaCategoryId();
        if (villaCategoryDao.existsByName(category.getCategoryName(), catId)) {
            throw new IllegalArgumentException("Tên hạng biệt thự này đã tồn tại trong hệ thống.");
        }

        if (catId > 0) {

            int impact = villaCategoryDao.countActiveBookings(catId);
            if (impact > 0 && !category.isActive()) {
                throw new IllegalStateException("This item has unfinished bookings or services and cannot be deactivated.");
            }
            villaCategoryDao.update(category, amenities);

            logAudit(operatorId, "UPDATE", "villa_category", "VillaCategoryUpdated", catId, impact);
        } else {

            int newId = villaCategoryDao.insert(category, amenities);
            logAudit(operatorId, "CREATE", "villa_category", "VillaCategoryCreated", newId, 0);
        }
    }

    @Override
    // UC04: Lưu dịch vụ Spa; bảo vệ lịch/booking đang dùng dịch vụ khỏi bị vô hiệu hóa.
    public void saveSpaService(SpaService service, boolean acknowledgeImpact, int operatorId) throws Exception {
        if (service.getServiceName() == null || service.getServiceName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên dịch vụ spa không được để trống.");
        }

        int sId = service.getSpaServiceId();
        if (spaServiceDao.existsByName(service.getServiceName(), sId)) {
            throw new IllegalArgumentException("Tên dịch vụ spa này đã tồn tại trong hệ thống.");
        }

        if (sId > 0) {
            int impact = spaServiceDao.countUpcomingSessions(sId);
            if (impact > 0 && !service.isActive()) {
                throw new IllegalStateException("This item has unfinished bookings or services and cannot be deactivated.");
            }
            spaServiceDao.update(service);
            logAudit(operatorId, "UPDATE", "spa_service", "SpaServiceUpdated", sId, impact);
        } else {
            int newId = spaServiceDao.insert(service);
            logAudit(operatorId, "CREATE", "spa_service", "SpaServiceCreated", newId, 0);
        }
    }

    @Override
    // UC04: Lưu gói nghỉ dưỡng; kiểm tra booking liên quan trước khi cho ngừng bán.
    public void saveRetreatPackage(RetreatPackage pkg, boolean acknowledgeImpact, int operatorId) throws Exception {
        if (pkg.getPackageName() == null || pkg.getPackageName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên gói retreat không được để trống.");
        }

        int pId = pkg.getPackageId();
        if (retreatPackageDao.existsByName(pkg.getPackageName(), pId)) {
            throw new IllegalArgumentException("Tên gói retreat này đã tồn tại trong hệ thống.");
        }

        if (pId > 0) {
            int impact = retreatPackageDao.countActiveBookings(pId);
            if (!pkg.isActive()) requireRetreatCanDeactivate(pId);
            retreatPackageDao.update(pkg);
            logAudit(operatorId, "UPDATE", "retreat_package", "RetreatPackageUpdated", pId, impact);
        } else {
            int newId = retreatPackageDao.insert(pkg);
            logAudit(operatorId, "CREATE", "retreat_package", "RetreatPackageCreated", newId, 0);
        }
    }

    @Override
    // UC04: Lưu món ăn cho module F&B; sau khi lưu, làm mới bộ nhớ đệm ảnh món.
    public void saveMenuItem(MenuItem item, int operatorId) throws Exception {
        if (item.getItemName() == null || item.getItemName().trim().isEmpty()
                || item.getCategory() == null || item.getCategory().trim().isEmpty()
                || item.getMealType() == null || item.getMealType().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên món, nhóm món và bữa ăn không được để trống.");
        }
        if (item.getPrice() == null || item.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Giá món ăn không hợp lệ.");
        }
        if (item.getAllergens() == null || item.getAllergens().trim().isEmpty()) {
            item.setAllergens("None");
        }
        int itemId = item.getMenuItemId();
        if (menuItemDao.existsByNameAndMealType(item.getItemName().trim(), item.getMealType().trim(), itemId)) {
            throw new IllegalArgumentException("Tên món này đã tồn tại trong cùng bữa ăn.");
        }
        if (itemId > 0) {
            if (menuItemDao.findById(itemId) == null) {
                throw new IllegalArgumentException("Không tìm thấy món ăn để cập nhật.");
            }
            menuItemDao.update(item);
            logAudit(operatorId, "UPDATE", "menu_item", "MenuItemUpdated", itemId, 0);
        } else {
            int newId = menuItemDao.insert(item);
            logAudit(operatorId, "CREATE", "menu_item", "MenuItemCreated", newId, 0);
        }
        // Ảnh món đổi ở Admin thì sách thực đơn và trang chọn món của khách đọc lại ngay
        com.grandhaven.util.DishImages.invalidate();
    }

    @Override
    // Đọc hiểu: Kiểm tra đặt phòng đang hoạt động trước khi ngừng bán hạng villa.
    // Cập nhật trạng thái thay vì xóa để giữ lịch sử booking và dữ liệu liên quan.
    public void toggleVillaCategory(int id, boolean active, boolean acknowledgeImpact, int operatorId) throws Exception {
        if (!active) {
            int impact = villaCategoryDao.countActiveBookings(id);
            if (impact > 0) {
                throw new IllegalStateException("This item has unfinished bookings or services and cannot be deactivated.");
            }
        }
        villaCategoryDao.toggleActive(id, active);
        logAudit(operatorId, "UPDATE", "villa_category", "VillaCategoryStatusToggled", id, 0);
    }

    @Override
    // Không ngừng dịch vụ Spa nếu còn lịch/booking sắp diễn ra.
    public void toggleSpaService(int id, boolean active, boolean acknowledgeImpact, int operatorId) throws Exception {
        if (!active) {
            int impact = spaServiceDao.countUpcomingSessions(id);
            if (impact > 0) {
                throw new IllegalStateException("This item has unfinished bookings or services and cannot be deactivated.");
            }
        }
        spaServiceDao.toggleActive(id, active);
        logAudit(operatorId, "UPDATE", "spa_service", "SpaServiceStatusToggled", id, 0);
    }

    @Override
    // Không ngừng gói cơ bản hoặc gói đang được booking sử dụng.
    public void toggleRetreatPackage(int id, boolean active, boolean acknowledgeImpact, int operatorId) throws Exception {
        if (!active) requireRetreatCanDeactivate(id);
        retreatPackageDao.toggleActive(id, active);
        logAudit(operatorId, "UPDATE", "retreat_package", "RetreatPackageStatusToggled", id, 0);
    }

    // Đọc hiểu: Chặn ngừng gói cơ bản Bed and Breakfast hoặc gói còn đặt phòng đang hoạt động.
    private void requireRetreatCanDeactivate(int id) throws SQLException {
        for (RetreatPackage existing : retreatPackageDao.findAll()) {
            if (existing.getPackageId() == id && existing.isBasePackage()) {
                throw new IllegalStateException("Bed and Breakfast is the basic package of every villa and cannot be deactivated.");
            }
        }
        if (retreatPackageDao.countActiveBookings(id) > 0) {
            throw new IllegalStateException("This item has unfinished bookings or services and cannot be deactivated.");
        }
    }

    @Override
    // DAO kiểm tra đơn F&B chưa hoàn tất trước khi cho ẩn món khỏi thực đơn.
    public void toggleMenuItem(int id, boolean available, int operatorId) throws Exception {
        if (menuItemDao.findById(id) == null) {
            throw new IllegalArgumentException("Không tìm thấy món ăn.");
        }
        menuItemDao.setAvailable(id, available);
        logAudit(operatorId, "UPDATE", "menu_item", "MenuItemAvailabilityToggled", id, 0);
    }

    // Ghi nhận ai đã thay đổi dữ liệu Master Data để có thể truy vết thao tác.
    private void logAudit(int accountId, String action, String entity, String event, int id, int impact) {
        try {
            AuditLog audit = new AuditLog();
            audit.setAccountId(accountId);
            audit.setAction(action);
            audit.setEntityAffected(entity);
            audit.setTimestamp(LocalDateTime.now());
            audit.setDetails("{\"event\":\"" + event + "\",\"id\":" + id + ",\"impactCount\":" + impact + "}");
            auditLogDao.insert(audit);
        } catch (Exception e) {

            LOGGER.log(java.util.logging.Level.WARNING, "Could not write audit log for " + event, e);
        }
    }

    private static String defaultDiningImage(int menuItemId) {
        String dish;
        switch (menuItemId) {
            case 1: dish = "garden-tasting-plate"; break;
            case 2: dish = "line-caught-fish"; break;
            case 3: dish = "pineapple-ginger"; break;
            case 4: dish = "cacao-banana"; break;
            case 101: dish = "coconut-chia-tropical-fruit"; break;
            case 102: dish = "garden-eggs-on-sourdough"; break;
            case 103: dish = "banana-oat-pancakes"; break;
            case 104: dish = "smoked-fish-kedgeree"; break;
            case 111: dish = "charred-pumpkin-bowl"; break;
            case 112: dish = "garden-tasting-plate"; break;
            case 113: dish = "prawn-green-curry"; break;
            case 114: dish = "reef-fish-tacos"; break;
            case 115: dish = "satay-tofu-skewers"; break;
            case 121: dish = "line-caught-fish"; break;
            case 122: dish = "pumpkin-over-flame"; break;
            case 123: dish = "hearth-roasted-chicken"; break;
            case 124: dish = "warm-mushroom-tart"; break;
            case 125: dish = "grilled-lobster-tail"; break;
            case 131: dish = "lime-leaf-cooler"; break;
            case 132: dish = "pineapple-ginger"; break;
            case 133: dish = "tea-or-coffee"; break;
            case 134: dish = "coconut-rice"; break;
            case 135: dish = "wood-fired-greens"; break;
            case 136: dish = "warm-flatbread"; break;
            case 137: dish = "charred-cucumber"; break;
            case 138: dish = "green-papaya-garden-leaves"; break;
            case 139: dish = "grilled-prawn-skewers"; break;
            case 140: dish = "cacao-banana"; break;
            case 201: case 211: case 221: dish = "hearth-roasted-chicken"; break;
            case 202: case 206: case 222: case 226: dish = "grilled-prawn-skewers"; break;
            case 203: case 207: case 224: case 227: case 229: dish = "line-caught-fish"; break;
            case 204: case 208: case 209: case 225: case 228: case 230: dish = "grilled-lobster-tail"; break;
            case 205: case 210: case 223: dish = "smoked-fish-kedgeree"; break;
            case 212: case 215: case 234: dish = "satay-tofu-skewers"; break;
            case 213: case 235: dish = "warm-mushroom-tart"; break;
            case 214: case 216: case 231: case 232: case 233: dish = "wood-fired-greens"; break;
            default: dish = "_placeholder";
        }
        return "images/fnb/dishes/" + dish + ".svg";
    }
}
