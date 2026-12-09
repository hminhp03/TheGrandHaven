/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/util/DbContext.java
 * VAI TRÒ: Thành phần dùng chung; chỉ giải thích đúng hàm mà Module 5 gọi.
 *
 * [M5 3 - GIẢI THÍCH CODE]
 *
 * CÁCH NÓI: dữ liệu vào -> kiểm/xử lý -> dữ liệu ra/ghi DB -> kết quả màn hình. Ctrl+F ĐIỂM TRÌNH
 * BÀY VIEW để đọc khối bổ sung gần hàm, rồi chỉ câu lệnh thật. M5 3 cũ vẫn giải thích từng dòng.
 *
 * [M5 4 - FILE VÀ HÀM MỞ TIẾP]
 *
 * CÁCH ĐI: theo nút đang demo và đúng nhánh; sau DAO/Model quay lại hàm gọi. setAttribute/forward
 * dẫn sang JSP; redirect tạo GET mới và đọc dữ liệu lại.
 *
 * --------------------------------------------------------------------------
 */
package com.grandhaven.util;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.tomcat.jdbc.pool.DataSource;
import org.apache.tomcat.jdbc.pool.PoolProperties;

/**
 * Utility class to manage database connections.
 * 
 * Layer: Util
 * Module: 1
 * UC: Không có
 * BR: Không có
 *
 * NOTE: The password is read from environment variables or defined here for
 * development.
 * According to L22 in the spec, we should use env variables, but for local dev
 * we can fallback.
 *
 * @author TheGrandHaven Team
 */
public class DbContext {

    private static final Logger LOGGER = Logger.getLogger(DbContext.class.getName());

    private static final String DEFAULT_URL = "jdbc:sqlserver://localhost:1433;databaseName=TheGrandHaven;encrypt=false";
    private static final String DEFAULT_USER = "sa";

    private static final String DEFAULT_PASSWORD = "123456";

    /*
     * A single pool is shared by the web application. Opening a new SQL Server
     * connection for every DAO call made Admin screens noticeably slow because
     * one screen commonly executes several independent queries.
     */
    private static final DataSource DATA_SOURCE = createDataSource();

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Cannot find SQL Server Driver", e);
        }
    }

    /**
     * Returns a pooled connection. Closing it (try-with-resources in every DAO/service) always hands the connection
     * back to the pool in a clean state, see {@link #wrap(Connection)}.
     */
    public static Connection getConnection() throws SQLException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 1 - LUỒNG CHÍNH]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Điểm cấp JDBC Connection chung cho M5.
      //
      // [M5 2 - LUỒNG PHỤ]
      //
      // KIỂM TRA: Khi chỉ source chỉ getConnection; không đọc cấu hình mật khẩu lên màn hình.
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // DỮ LIỆU VÀO / XỬ LÝ: DATA_SOURCE lấy connection từ pool; wrap quản lý trạng thái sạch lúc
      // close/trả pool. Helper này chưa đọc/ghi hóa đơn.
      // DỮ LIỆU RA / MÀN HÌNH: Connection -> JdbcConnectionProvider.open hoặc hàm DAO/Service đang
      // gọi -> PreparedStatement -> SQL Server.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM: src/java/com/grandhaven/util/DbContext.java — getConnection()
      //
      // --------------------------------------------------------------------------

        return wrap(DATA_SOURCE.getConnection());
    }

    /**
     * Wraps a pooled connection so that {@code close()} resets it before it goes back to the pool.
     *
     * <p>The pool does not reset connection state. Several services call {@code setAutoCommit(false)} (and M6 also
     * {@code SET LOCK_TIMEOUT 5000}) and never restore it. Such a connection used to return to the pool in manual-commit
     * mode: the next caller's UPDATE (for example the login) was never committed, kept its row lock, and every later
     * request waited on it until SQL Server reported "Lock request time out period exceeded" (error 1222).
     * On close a connection left in manual-commit mode is rolled back (nothing the caller had not committed is kept),
     * set back to auto-commit and given the default unlimited lock timeout.
     */
    static Connection wrap(Connection pooled) {
        return (Connection) Proxy.newProxyInstance(DbContext.class.getClassLoader(), new Class<?>[] {Connection.class},
                new CleanOnClose(pooled));
    }

    private static final class CleanOnClose implements InvocationHandler {
        private final Connection real;
        private boolean closed;

        CleanOnClose(Connection real) {
            this.real = real;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("close".equals(method.getName()) && method.getParameterCount() == 0) {
                if (!closed) {
                    closed = true;
                    try {
                        reset(real);
                    } finally {
                        real.close();
                    }
                }
                return null;
            }
            if ("isClosed".equals(method.getName()) && method.getParameterCount() == 0 && closed) {
                return Boolean.TRUE;
            }
            if ("equals".equals(method.getName()) && args != null && args.length == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(method.getName()) && method.getParameterCount() == 0) {
                return System.identityHashCode(proxy);
            }
            try {
                return method.invoke(real, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    /**
     * Closes the pool when the web application stops or is redeployed, so no connection (and no half-finished
     * transaction) is left behind on SQL Server. Closing runs on a helper thread and is given a few seconds at most:
     * a connection stuck waiting for a lock must never keep Tomcat from stopping.
     */
    public static void shutdown() {
        if (!runWithin(() -> DATA_SOURCE.close(true), 5000)) {
            LOGGER.log(Level.WARNING, "Database pool did not close within 5 seconds; continuing shutdown");
        }
    }

    /** Runs {@code task} on a daemon thread; returns false if it has not finished after {@code millis}. */
    static boolean runWithin(Runnable task, long millis) {
        Thread thread = new Thread(task, "grandhaven-db-pool-close");
        thread.setDaemon(true);
        thread.start();
        try {
            thread.join(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return !thread.isAlive();
    }

    private static void reset(Connection connection) {
        try {
            if (connection.isClosed() || connection.getAutoCommit()) {
                return;
            }
            connection.rollback();
            connection.setAutoCommit(true);
            try (Statement statement = connection.createStatement()) {
                statement.execute("SET LOCK_TIMEOUT -1");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Cannot reset a pooled connection before returning it", e);
        }
    }

    /**
     * Creates the application-local Tomcat JDBC pool. Closing a connection in a
     * DAO returns it to this pool, so existing try-with-resources code remains
     * correct and no credentials or behavior are changed.
     */
    private static DataSource createDataSource() {
        PoolProperties properties = new PoolProperties();
        properties.setUrl(valueOrDefault("GH_DB_URL", DEFAULT_URL));
        properties.setUsername(valueOrDefault("GH_DB_USER", DEFAULT_USER));
        properties.setPassword(valueOrDefault("GH_DB_PASSWORD", DEFAULT_PASSWORD));
        properties.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        properties.setInitialSize(1);
        properties.setMinIdle(1);
        properties.setMaxIdle(4);
        properties.setMaxActive(12);
        properties.setMaxWait(5000);
        properties.setTestOnBorrow(true);
        properties.setValidationQuery("SELECT 1");
        properties.setValidationInterval(30000);
        properties.setJmxEnabled(false);
        return new DataSource(properties);
    }

    private static String valueOrDefault(String environmentName, String fallback) {
        String value = System.getenv(environmentName);
        return value == null || value.isBlank() ? fallback : value;
    }
}
