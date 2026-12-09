package com.grandhaven.checkout;
import com.grandhaven.dao.impl.AnalyticsDaoImpl;
import com.grandhaven.dao.impl.CheckoutDaoImpl;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
/**
 * Executes real report queries without changing application data.
 * Layer: Test. Module: 5. UC: UC24, UC25. BR: BR-03.
 * @author Module 5 Team
 */
public final class SqlServerReadCheck {
    public static void main(String[] args) throws Exception {
        DriverManager.setLoginTimeout(4);
        try(Connection conn=DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                AnalyticsDaoImpl dao=new AnalyticsDaoImpl();
                dao.findMonthlyMetrics(conn,2026,10);
                dao.findRevenue(conn,LocalDate.of(2026,1,1),LocalDate.of(2026,12,31));
                try { new CheckoutDaoImpl().requireRole(conn,-1,"Admin"); throw new AssertionError("Unauthorized account accepted"); }
                catch(SecurityException expected) { }
                System.out.println("PASS SQL Server: revenue, occupancy, utilization and SQL authorization queries executed.");
            } finally { conn.rollback(); }
        }
    }
}
