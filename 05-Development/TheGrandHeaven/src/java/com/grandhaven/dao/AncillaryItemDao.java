package com.grandhaven.dao;

import com.grandhaven.model.AncillaryItem;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Non-priced ancillary catalog repository.
 * Layer: DAO
 * Module: 6
 * UC: UC28
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public interface AncillaryItemDao {
    List<AncillaryItem> findActive() throws SQLException;
    Map<String, AncillaryItem> findByCodes(Connection connection, Set<String> itemCodes)
            throws SQLException;
}
