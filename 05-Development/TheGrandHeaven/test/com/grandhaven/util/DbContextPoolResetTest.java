package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Kết nối trả về pool phải sạch: không để lại giao dịch dở hay LOCK_TIMEOUT của module khác ({@link DbContext#wrap}). */
class DbContextPoolResetTest {

    private final List<String> calls = new ArrayList<>();
    private boolean autoCommit = true;

    private Connection fake() {
        Statement statement = (Statement) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Statement.class},
                (p, m, a) -> {
                    if ("execute".equals(m.getName())) { calls.add("sql:" + a[0]); return Boolean.FALSE; }
                    if ("close".equals(m.getName())) { return null; }
                    throw new UnsupportedOperationException(m.getName());
                });
        return (Connection) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Connection.class}, (p, m, a) -> {
            switch (m.getName()) {
                case "getAutoCommit": return autoCommit;
                case "setAutoCommit": autoCommit = (Boolean) a[0]; calls.add("autoCommit:" + a[0]); return null;
                case "rollback": calls.add("rollback"); return null;
                case "commit": calls.add("commit"); return null;
                case "createStatement": return statement;
                case "isClosed": return calls.contains("close");
                case "close": calls.add("close"); return null;
                default: throw new UnsupportedOperationException(m.getName());
            }
        });
    }

    @Test
    @DisplayName("close: kết nối còn ở chế độ manual-commit (module khác quên bật lại) → rollback, bật auto-commit, LOCK_TIMEOUT -1, rồi mới trả về pool")
    void dirtyConnectionIsResetOnClose() throws Exception {
        Connection c = DbContext.wrap(fake());
        c.setAutoCommit(false);
        calls.clear();
        c.close();
        assertEquals(List.of("rollback", "autoCommit:true", "sql:SET LOCK_TIMEOUT -1", "close"), calls);
        assertTrue(autoCommit);
        assertTrue(c.isClosed());
    }

    @Test
    @DisplayName("close: kết nối đã commit và auto-commit đang bật thì không rollback / không gửi thêm câu lệnh nào")
    void cleanConnectionIsJustClosed() throws Exception {
        Connection c = DbContext.wrap(fake());
        c.close();
        assertEquals(List.of("close"), calls);
    }

    @Test
    @DisplayName("close: dữ liệu đã commit không bị ảnh hưởng; đóng hai lần chỉ trả về pool một lần")
    void committedWorkSurvivesAndDoubleCloseIsSafe() throws Exception {
        Connection c = DbContext.wrap(fake());
        c.setAutoCommit(false);
        c.commit();
        c.close();
        c.close();
        assertEquals(1, calls.stream().filter("close"::equals).count());
        assertTrue(calls.indexOf("commit") < calls.indexOf("rollback"), "commit trước, rollback chỉ dọn phần dở dang");
        assertFalse(calls.isEmpty());
    }

    @Test
    @DisplayName("runWithin: việc xong đúng hạn → true; việc treo (vd. đóng kết nối đang chờ khoá) → false, không giữ Tomcat lại")
    void runWithinNeverBlocksLonger() {
        assertTrue(DbContext.runWithin(() -> { }, 1000));
        long start = System.currentTimeMillis();
        assertFalse(DbContext.runWithin(() -> {
            try { Thread.sleep(60_000); } catch (InterruptedException ignored) { }
        }, 200));
        assertTrue(System.currentTimeMillis() - start < 5000);
    }
}
