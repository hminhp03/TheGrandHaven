package com.grandhaven.checkout;

import com.grandhaven.dao.impl.SepayReceiptDaoImpl;
import com.grandhaven.util.DbContext;

/** Layer: Test. Module: 2. UC: UC07. BR: BR-03.
 * @author TheGrandHaven Team
 */
public class SepayReceiptSqlServerTest {
    /** Regression: a fresh JDBC transaction must support a transaction-owned application lock. */
    public static void main(String[] args) throws Exception {
        try (var conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                new SepayReceiptDaoImpl().lockReceipt(conn, Long.MAX_VALUE);
                try (var ps = conn.prepareStatement("SELECT @@TRANCOUNT"); var rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt(1) != 1) throw new AssertionError("Expected one active transaction");
                }
            } finally { conn.rollback(); }
            conn.setAutoCommit(true);
            try (var ps = conn.prepareStatement("SELECT @@TRANCOUNT"); var rs = ps.executeQuery()) {
                if (!rs.next() || rs.getInt(1) != 0) throw new AssertionError("Transaction leaked");
            }
        }
        System.out.println("SePay receipt lock: PASS; rolled back without payment changes");
    }
}
