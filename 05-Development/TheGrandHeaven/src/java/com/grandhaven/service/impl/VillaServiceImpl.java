package com.grandhaven.service.impl;

import com.grandhaven.dao.AmenityDao;
import com.grandhaven.dao.VillaCategoryDao;
import com.grandhaven.dao.impl.AmenityDaoImpl;
import com.grandhaven.dao.impl.VillaCategoryDaoImpl;
import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.dto.response.VillaCatalogResponse;
import com.grandhaven.model.Amenity;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.model.PricingRule;
import com.grandhaven.model.VillaCategoryBookingInfo;
import com.grandhaven.model.VillaCategoryImage;
import com.grandhaven.dao.PricingRuleDao;
import com.grandhaven.dao.VillaCategoryBookingInfoDao;
import com.grandhaven.dao.impl.PricingRuleDaoImpl;
import com.grandhaven.dao.impl.VillaCategoryBookingInfoDaoImpl;
import com.grandhaven.util.PricingPolicy;
import com.grandhaven.dao.VillaCategoryImageDao;
import com.grandhaven.dao.impl.VillaCategoryImageDaoImpl;
import com.grandhaven.service.VillaService;

import java.sql.SQLException;
import java.util.List;

/**
 * Triển khai VillaService: truy vấn danh mục villa, tồn kho, ảnh/tiện nghi và chính sách giá dùng chung.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC06, UC07, UC09
 * <p>BR: Data BR #8 — chỉ cung cấp loại villa đang hoạt động và sức chứa phù hợp
 *
 * @author Student 2
 */
public class VillaServiceImpl implements VillaService {

    private final VillaCategoryDao villaCategoryDao;
    private final AmenityDao amenityDao = new AmenityDaoImpl();
    private final VillaCategoryImageDao imageDao = new VillaCategoryImageDaoImpl();
    private final PricingRuleDao pricingRuleDao = new PricingRuleDaoImpl();
    private final VillaCategoryBookingInfoDao bookingInfoDao = new VillaCategoryBookingInfoDaoImpl();
    private final com.grandhaven.dao.VillaDao villaDao = new com.grandhaven.dao.impl.VillaDaoImpl();

    public VillaServiceImpl() {
        this.villaCategoryDao = new VillaCategoryDaoImpl();
    }

    @Override
    public List<VillaCategory> getActiveCategories() throws SQLException {
        List<VillaCategory> categories = villaCategoryDao.getActiveCategories();
        applyGuestPrices(categories);
        return categories;
    }

    @Override
    public java.util.Map<Integer, Integer> getAvailability(java.time.LocalDate checkIn,
                                                           java.time.LocalDate checkOut) throws SQLException {
        return villaDao.countAvailableByCategory(checkIn, checkOut);
    }

    @Override
    public VillaCategory getCategoryById(int categoryId) throws SQLException {
        VillaCategory category = villaCategoryDao.findById(categoryId);
        if (category != null) {
            applyGuestPrices(List.of(category));
        }
        return category;
    }

    @Override
    public VillaCatalogResponse searchCatalog(VillaSearchCriteria criteria, java.time.LocalDate checkIn,
                                              java.time.LocalDate checkOut, boolean onlyAvailable)
            throws SQLException {
        // Khách chỉ được xem loại villa đang hoạt động; điều kiện này cũng áp dụng cho catalog dùng khi đặt phòng.
        criteria.setActive(Boolean.TRUE);
        VillaCatalogResponse response = VillaCatalogAssembler.assemble(villaCategoryDao, amenityDao, criteria);
        applyGuestPrices(response.getCategories());
        if (checkIn != null && checkOut != null) {
            java.util.Map<Integer, Integer> free = villaDao.countAvailableByCategory(checkIn, checkOut);
            response.setAvailability(free);
            if (onlyAvailable) {
                List<VillaCategory> kept = new java.util.ArrayList<>();
                for (VillaCategory category : response.getCategories()) {
                    if (free.getOrDefault(category.getVillaCategoryId(), 0) > 0) {
                        kept.add(category);
                    }
                }
                response.setCategories(kept);
            }
        }
        return response;
    }

    @Override
    public List<VillaCategoryImage> getImages(int categoryId) throws SQLException {
        return imageDao.findByCategory(categoryId);
    }

    @Override
    public List<Amenity> getAmenities(int categoryId) throws SQLException {
        return amenityDao.findAllByCategory().getOrDefault(categoryId, List.of());
    }

    // Giá hiển thị cho khách luôn được lấy theo quy tắc thuế/phí dịch vụ hiện hành trong dữ liệu hệ thống.
    @Override
    public PricingPolicy getPricingPolicy() throws SQLException {
        java.math.BigDecimal tax = PricingPolicy.DEFAULT.getTaxPercent();
        java.math.BigDecimal service = PricingPolicy.DEFAULT.getServiceChargePercent();
        for (PricingRule rule : pricingRuleDao.findActive()) {
            if ("TAX".equals(rule.getRuleCode())) {
                tax = rule.getRatePercent();
            } else if ("SERVICE_CHARGE".equals(rule.getRuleCode())) {
                service = rule.getRatePercent();
            }
        }
        return new PricingPolicy(tax, service);
    }

    @Override
    public java.util.Map<Integer, VillaCategoryBookingInfo> getBookingInfos() throws SQLException {
        return bookingInfoDao.findAll();
    }

    private void applyGuestPrices(List<VillaCategory> categories) throws SQLException {
        if (categories == null || categories.isEmpty()) {
            return;
        }
        // Tính giá bán đã gồm các khoản cộng thêm cho từng loại villa trước khi trả dữ liệu cho Controller/View.
        PricingPolicy policy = getPricingPolicy();
        for (VillaCategory category : categories) {
            category.setGrossPricePerNight(policy.withCharges(category.getBasePricePerNight()));
        }
    }
}
