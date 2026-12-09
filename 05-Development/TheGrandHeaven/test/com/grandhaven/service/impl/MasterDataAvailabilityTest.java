package com.grandhaven.service.impl;

import com.grandhaven.dao.*;
import com.grandhaven.model.*;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Layer: Test. Module: 1,4. UC: UC04, UC16. BR: BR-03.
 * @author TheGrandHaven Team
 */
class MasterDataAvailabilityTest {
    private MasterDataServiceImpl service() throws Exception {
        MasterDataServiceImpl service = new MasterDataServiceImpl();
        inject(service, "villaCategoryDao", VillaCategoryDao.class);
        inject(service, "spaServiceDao", SpaServiceDao.class);
        inject(service, "retreatPackageDao", RetreatPackageDao.class);
        return service;
    }
    private void inject(Object target, String field, Class<?> api) throws Exception {
        Object fake = Proxy.newProxyInstance(api.getClassLoader(), new Class<?>[]{api}, (p,m,a) -> {
            if (m.getName().startsWith("count")) return 1;
            if (m.getName().equals("findAll")) return List.of();
            if (m.getName().startsWith("exists")) return false;
            if (m.getName().equals("update") || m.getName().equals("toggleActive"))
                throw new AssertionError("An in-use item must never reach the write operation");
            return null;
        });
        Field f=target.getClass().getDeclaredField(field); f.setAccessible(true); f.set(target,fake);
    }
    @Test void cannotOverrideCategoryUseWarning() throws Exception {
        MasterDataServiceImpl s=service();
        assertThrows(IllegalStateException.class,()->s.toggleVillaCategory(1,false,true,1));
    }
    @Test void cannotOverrideSpaUseWarning() throws Exception {
        MasterDataServiceImpl s=service();
        assertThrows(IllegalStateException.class,()->s.toggleSpaService(1,false,true,1));
    }
    @Test void cannotOverridePackageUseWarning() throws Exception {
        MasterDataServiceImpl s=service();
        assertThrows(IllegalStateException.class,()->s.toggleRetreatPackage(1,false,true,1));
    }
    @Test void editingCannotDeactivateUsedCategory() throws Exception {
        MasterDataServiceImpl s=service(); VillaCategory v=new VillaCategory();
        v.setVillaCategoryId(1);v.setCategoryName("Changed name");v.setActive(false);
        v.setMaxOccupancy(2);v.setBedroomCount(1);v.setAreaSqm(50);v.setBasePricePerNight(BigDecimal.TEN);
        assertThrows(IllegalStateException.class,()->s.saveVillaCategory(v,Map.of(),true,1));
    }
    @Test void editingCannotDeactivateUsedSpa() throws Exception {
        MasterDataServiceImpl s=service();SpaService v=new SpaService();
        v.setSpaServiceId(1);v.setServiceName("Changed name");v.setActive(false);
        assertThrows(IllegalStateException.class,()->s.saveSpaService(v,true,1));
    }
    @Test void editingCannotDeactivateUsedPackage() throws Exception {
        MasterDataServiceImpl s=service();RetreatPackage v=new RetreatPackage();
        v.setPackageId(1);v.setPackageName("Changed name");v.setActive(false);
        assertThrows(IllegalStateException.class,()->s.saveRetreatPackage(v,true,1));
    }
    @Test void renamedDishKeepsItsPublicSlotAndNewContent() throws Exception {
        MasterDataServiceImpl s=new MasterDataServiceImpl();MenuItem item=new MenuItem();
        item.setMenuItemId(131);item.setItemName("Fresh edited name");
        item.setDescription("Fresh edited description");item.setImagePath("images/new-dish.png");item.setAvailable(true);
        Field f=s.getClass().getDeclaredField("menuItemDao");f.setAccessible(true);
        f.set(s,Proxy.newProxyInstance(MenuItemDao.class.getClassLoader(),new Class<?>[]{MenuItemDao.class},(p,m,a)->new ArrayList<>(List.of(item))));
        Map<String,String> value=s.getDiningContent().get("lime-leaf-cooler");
        assertEquals("Fresh edited name",value.get("name"));
        assertEquals("Fresh edited description",value.get("description"));
        assertEquals("images/new-dish.png",value.get("image"));
    }
    @Test void editedIngredientsAreNeverReplacedBySeedTranslation() {
        String edited = "New ingredients from Admin";
        assertEquals(edited, com.grandhaven.util.FnbI18nUtil.dishDesc("Lime leaf cooler", edited, "vi"));
        assertEquals(edited, com.grandhaven.util.FnbI18nUtil.dishDesc("Lime leaf cooler", edited, "en"));
    }
}
