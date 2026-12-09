package com.grandhaven.service.impl;

import com.grandhaven.dao.AmenityDao;
import com.grandhaven.dao.VillaCategoryDao;
import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.dto.response.VillaCatalogResponse;
import com.grandhaven.model.Amenity;
import com.grandhaven.model.VillaCategory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Builds a {@link VillaCatalogResponse}: matching categories plus the filter facets
 * (price range, capacity, bedrooms, amenities) computed over the whole bookable catalog,
 * so the filter bar stays stable while the result list shrinks.
 *
 * <p>Layer: Service (helper)
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06, UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
final class VillaCatalogAssembler {

    /** The few facilities worth filtering on; the long tail stays on the villa pages. */
    private static final List<String> FILTER_FACILITIES = List.of(
            "PRIVATE_POOL", "INFINITY_POOL", "OCEAN_VIEW", "GARDEN_VIEW", "BATHTUB", "LIVING_ROOM", "BUTLER_SERVICE");

    private VillaCatalogAssembler() {
    }

    static VillaCatalogResponse assemble(VillaCategoryDao categoryDao, AmenityDao amenityDao,
                                         VillaSearchCriteria criteria) throws SQLException {
        VillaCatalogResponse response = new VillaCatalogResponse();
        List<VillaCategory> matches = categoryDao.search(criteria);
        response.setCategories(matches);
        response.setAmenitiesByCategory(amenityDao.findAllByCategory());
        response.setVillaCounts(categoryDao.countVillasByCategory());

        List<VillaCategory> catalog = categoryDao.getActiveCategories();
        response.setTotalCategories(catalog.size());
        BigDecimal lowest = null;
        BigDecimal highest = null;
        int maxGuests = 0;
        int maxBedrooms = 0;
        for (VillaCategory category : catalog) {
            BigDecimal price = category.getBasePricePerNight();
            if (lowest == null || price.compareTo(lowest) < 0) {
                lowest = price;
            }
            if (highest == null || price.compareTo(highest) > 0) {
                highest = price;
            }
            maxGuests = Math.max(maxGuests, category.getMaxOccupancy());
            maxBedrooms = Math.max(maxBedrooms, category.getBedroomCount());
        }
        response.setLowestPrice(lowest);
        response.setHighestPrice(highest);
        response.setMaxGuests(maxGuests);
        response.setMaxBedrooms(maxBedrooms);

        List<Amenity> options = amenityDao.findActiveWithUsage().stream()
                .filter(a -> a.getCategoryCount() > 0 && FILTER_FACILITIES.contains(a.getAmenityCode()))
                .collect(Collectors.toList());
        response.setAmenityOptions(options);
        return response;
    }
}
