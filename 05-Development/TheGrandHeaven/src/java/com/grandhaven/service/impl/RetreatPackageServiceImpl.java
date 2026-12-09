package com.grandhaven.service.impl;

import com.grandhaven.dao.RetreatPackageDao;
import com.grandhaven.dao.impl.RetreatPackageDaoImpl;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.service.RetreatPackageService;

import com.grandhaven.dao.PackageVillaRateDao;
import com.grandhaven.dao.impl.PackageVillaRateDaoImpl;
import com.grandhaven.dto.response.PackageDetailResponse;
import com.grandhaven.model.PackageVillaRate;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.model.VillaCategoryBookingInfo;
import com.grandhaven.service.VillaService;
import com.grandhaven.util.PackageStayPolicy;
import com.grandhaven.util.PricingPolicy;
import com.grandhaven.util.TextLines;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * Triển khai RetreatPackageService: tìm kiếm gói đang bán, tra cứu mức giá và dựng dữ liệu chi tiết gói.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC06
 * <p>BR: Không có
 *
 * @author Student 2
 */
public class RetreatPackageServiceImpl implements RetreatPackageService {

    private final RetreatPackageDao retreatPackageDao;
    private final PackageVillaRateDao rateDao = new PackageVillaRateDaoImpl();
    private final VillaService villaService = new VillaServiceImpl();

    public RetreatPackageServiceImpl() {
        this.retreatPackageDao = new RetreatPackageDaoImpl();
    }

    @Override
    public List<RetreatPackage> getActivePackages() throws SQLException {
        return retreatPackageDao.getActivePackages();
    }

    @Override
    public List<RetreatPackage> searchActivePackages(String goalCategory, String keyword, Integer villaCategoryId)
            throws SQLException {
        // Chuẩn hóa và giới hạn độ dài đầu vào trước khi gọi DAO; chỉ chấp nhận mục tiêu có trong danh mục đang hoạt động.
        String normalizedKeyword = keyword == null || keyword.isBlank()
                ? null
                : keyword.trim();
        if (normalizedKeyword != null && normalizedKeyword.length() > 100) {
            throw new BusinessException("M2-001", "Search text must be 100 characters or fewer.", 400);
        }

        String normalizedGoal = goalCategory == null || goalCategory.isBlank()
                ? null
                : goalCategory.trim();
        if (normalizedGoal != null) {
            boolean knownGoal = retreatPackageDao.getActiveGoalCategories().stream()
                    .anyMatch(goal -> goal.equalsIgnoreCase(normalizedGoal));
            if (!knownGoal) {
                throw new BusinessException("M2-001", "Unknown retreat goal.", 400);
            }
        }

        // Escape ký tự đặc biệt của LIKE để nội dung khách nhập được xem là từ khóa, không biến thành wildcard.
        String escapedKeyword = normalizedKeyword == null
                ? null
                : normalizedKeyword.replace("\\", "\\\\")
                        .replace("%", "\\%")
                        .replace("_", "\\_")
                        .replace("[", "\\[");
        return retreatPackageDao.searchActivePackages(normalizedGoal, escapedKeyword,
                villaCategoryId != null && villaCategoryId > 0 ? villaCategoryId : null);
    }

    @Override
    public List<String> getActiveGoalCategories() throws SQLException {
        return retreatPackageDao.getActiveGoalCategories();
    }

    @Override
    public RetreatPackage getPackageById(int packageId) throws SQLException {
        return retreatPackageDao.findById(packageId);
    }

    @Override
    public Map<Integer, List<String>> getPackageVillaNames() throws SQLException {
        return rateDao.findVillaNames();
    }

    @Override
    public Map<Integer, Map<Integer, PackageVillaRate>> getAllRates() throws SQLException {
        return rateDao.findAll();
    }

    @Override
    public PackageVillaRate getRate(int packageId, int villaCategoryId) throws SQLException {
        // Truy vấn rates theo package trước rồi chọn villa_category_id phù hợp với lựa chọn của khách.
        for (PackageVillaRate rate : rateDao.findByPackage(packageId)) {
            if (rate.getVillaCategoryId() == villaCategoryId) {
                return rate;
            }
        }
        return null;
    }

    @Override
    public Map<Integer, BigDecimal> getStartingPrices() throws SQLException {
        // Tìm giá thấp nhất theo từng gói trên các loại villa còn hoạt động, rồi cộng thuế và phí dịch vụ để hiển thị.
        PricingPolicy policy = villaService.getPricingPolicy();
        Map<Integer, VillaCategory> categories = new HashMap<>();
        for (VillaCategory category : villaService.getActiveCategories()) {
            categories.put(category.getVillaCategoryId(), category);
        }
        Map<Integer, BigDecimal> starting = new HashMap<>();
        Map<Integer, Map<Integer, PackageVillaRate>> allRates = rateDao.findAll();
        // Với mỗi retreat_package, xét các rate theo từng loại villa rồi chọn mức thấp nhất có thể bán.
        for (RetreatPackage pkg : retreatPackageDao.getActivePackages()) {
            BigDecimal lowest = null;
            Map<Integer, PackageVillaRate> rates = allRates.getOrDefault(pkg.getPackageId(), Map.of());
            for (Map.Entry<Integer, PackageVillaRate> entry : rates.entrySet()) {
                VillaCategory category = categories.get(entry.getKey());
                BigDecimal net = category == null ? null : PackageStayPolicy.netRate(pkg, entry.getValue(), category);
                if (net != null && (lowest == null || net.compareTo(lowest) < 0)) {
                    lowest = net;
                }
            }
            if (lowest != null) {
                starting.put(pkg.getPackageId(), policy.withCharges(lowest));
            }
        }
        return starting;
    }

    @Override
    public PackageDetailResponse getPackageDetail(int packageId) throws SQLException {
        // Nạp bảng gói trước; các dữ liệu phụ thuộc được ghép sau bằng package_id và villa_category_id.
        RetreatPackage pkg = retreatPackageDao.findById(packageId);
        if (pkg == null) {
            return null;
        }
        PricingPolicy policy = villaService.getPricingPolicy();
        Map<Integer, VillaCategoryBookingInfo> infos = villaService.getBookingInfos();
        Map<Integer, PackageVillaRate> rates = new HashMap<>();
        for (PackageVillaRate rate : rateDao.findByPackage(packageId)) {
            rates.put(rate.getVillaCategoryId(), rate);
        }
        // Tạo một dòng thông tin cho mỗi loại villa mà gói thực sự được bán; bỏ qua loại không có mức giá hợp lệ.
        List<PackageDetailResponse.VillaRow> rows = new ArrayList<>();
        BigDecimal lowest = null;
        for (VillaCategory category : villaService.getActiveCategories()) {
            // Chỉ tạo dòng chi tiết khi cặp package/villa có rate; null giữ nghĩa không được bán.
            PackageVillaRate rate = rates.get(category.getVillaCategoryId());
            BigDecimal net = PackageStayPolicy.netRate(pkg, rate, category);
            if (net == null) {
                continue;
            }
            BigDecimal gross = policy.withCharges(net);
            BigDecimal baseNet = pkg.isPerStay()
                    ? category.getBasePricePerNight().multiply(BigDecimal.valueOf(pkg.getDurationDays()))
                    : category.getBasePricePerNight();
            VillaCategoryBookingInfo info = infos.get(category.getVillaCategoryId());
            rows.add(new PackageDetailResponse.VillaRow(category.getVillaCategoryId(), category.getCategoryName(),
                    category.getAreaSqm(), rate.getOccupancyText(), net, gross, policy.withCharges(baseNet),
                    rate.getPrivilegeSummary(),
                    info == null ? List.of() : TextLines.split(info.getVillaBenefits())));
            if (lowest == null || gross.compareTo(lowest) < 0) {
                lowest = gross;
            }
        }
        return new PackageDetailResponse(pkg, rows, lowest, policy.getTaxLabel(), policy.getServiceChargeLabel());
    }
}
