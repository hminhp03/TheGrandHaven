package com.grandhaven.dao.impl;

import com.grandhaven.dao.AncillaryItemDao;
import com.grandhaven.model.AncillaryItem;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Repository for the non-priced ancillary catalog after M6-MIG-001.
 * Layer: DAO
 * Module: 6
 * UC: UC28
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public class AncillaryItemDaoImpl implements AncillaryItemDao {
    @Override
    public List<AncillaryItem> findActive() throws SQLException {
        String sql = "SELECT item_code, item_name, item_category, unit_label, default_par_qty, "
                + "display_order, is_active, unit_price FROM ancillary_item WHERE is_active = 1 "
                + "ORDER BY item_category, display_order, item_name";
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            List<AncillaryItem> items = new ArrayList<>();
            while (result.next()) {
                items.add(map(result));
            }
            return Collections.unmodifiableList(items);
        }
    }

    @Override
    public Map<String, AncillaryItem> findByCodes(
            Connection connection, Set<String> itemCodes) throws SQLException {
        if (itemCodes == null || itemCodes.isEmpty()) {
            return Collections.emptyMap();
        }
        if (itemCodes.size() > 30) {
            throw new IllegalArgumentException("Too many ancillary item codes");
        }
        StringJoiner placeholders = new StringJoiner(",");
        for (int index = 0; index < itemCodes.size(); index++) {
            placeholders.add("?");
        }
        String sql = "SELECT item_code, item_name, item_category, unit_label, default_par_qty, "
                + "display_order, is_active, unit_price FROM ancillary_item WHERE is_active = 1 "
                + "AND item_code IN (" + placeholders + ")";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = 1;
            for (String code : itemCodes) {
                statement.setString(index++, code);
            }
            try (ResultSet result = statement.executeQuery()) {
                Map<String, AncillaryItem> items = new LinkedHashMap<>();
                while (result.next()) {
                    AncillaryItem item = map(result);
                    items.put(item.getItemCode(), item);
                }
                return Collections.unmodifiableMap(items);
            }
        }
    }

    private AncillaryItem map(ResultSet result) throws SQLException {
        AncillaryItem item = new AncillaryItem();
        item.setItemCode(result.getString("item_code"));
        item.setItemName(result.getString("item_name"));
        item.setItemCategory(result.getString("item_category"));
        item.setUnitLabel(result.getString("unit_label"));
        int parQty = result.getInt("default_par_qty");
        item.setDefaultParQty(result.wasNull() ? null : parQty);
        item.setDisplayOrder(result.getInt("display_order"));
        item.setActive(result.getBoolean("is_active"));
        item.setUnitPrice(result.getBigDecimal("unit_price"));
        return item;
    }
}
