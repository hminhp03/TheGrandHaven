package com.grandhaven.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import com.grandhaven.model.BookingPayment;

/** Layer: DAO. Module: 2. UC: UC07. BR: BR-03.
 * @author TheGrandHaven Team
 */
public interface SepayReceiptDao {
    List<BookingPayment> findOwned(Connection conn, String reference, int accountId) throws SQLException;
    String lockReceipt(Connection conn, long id) throws SQLException;
}
