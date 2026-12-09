package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountPrivacyDao;
import com.grandhaven.dto.response.AccountDataResponse;
import com.grandhaven.model.Account;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Identity, eligibility and atomic-commit regression checks for account privacy.
 * Layer: Service test. Module: 1. UC: UC01, UC05. BR: BR-03, BR-04, BR-05.
 * @author TheGrandHaven Team
 */
class AccountPrivacyServiceTest {
    @Test
    void demoPasswordNeverBypassesActualPassword() {
        Fixture f = new Fixture();
        assertThrows(IllegalArgumentException.class, () -> f.service.deleteAccount(42, "Staff@123", true));
        assertEquals(List.of("identity:42", "rollback"), f.events);
    }

    @Test
    void wrongPasswordCannotExportData() {
        Fixture f = new Fixture();
        assertThrows(IllegalArgumentException.class, () -> f.service.exportData(42, "wrong"));
        assertEquals(List.of("identity:42", "rollback"), f.events);
    }

    @Test
    void explicitConfirmationIsMandatoryBeforeOpeningTransaction() {
        Fixture f = new Fixture();
        assertThrows(IllegalArgumentException.class, () -> f.service.deleteAccount(42, "Correct123!", false));
        assertTrue(f.events.isEmpty());
    }

    @Test
    void activeStayPreventsAllMutations() {
        Fixture f = new Fixture(); f.outstanding = true;
        assertThrows(IllegalArgumentException.class, () -> f.service.deleteAccount(42, "Correct123!", true));
        assertFalse(f.events.contains("erase:42"));
        assertEquals("rollback", f.events.get(f.events.size() - 1));
    }

    @Test
    void guestWithStaffRoleCannotSelfDelete() {
        Fixture f = new Fixture(); f.staff = true;
        assertThrows(IllegalArgumentException.class, () -> f.service.deleteAccount(42, "Correct123!", true));
        assertFalse(f.events.contains("erase:42"));
    }

    @Test
    void eraseAndAuditCommitTogetherAndRestoreIsolation() throws Exception {
        Fixture f = new Fixture();
        f.service.deleteAccount(42, "Correct123!", true);
        assertEquals(List.of("identity:42", "erase:42", "audit:DELETE:42", "commit"), f.events);
        assertEquals(Connection.TRANSACTION_READ_COMMITTED, f.isolation);
    }

    @Test
    void auditFailureRollsBackErasure() {
        Fixture f = new Fixture(); f.failAudit = true;
        assertThrows(SQLException.class, () -> f.service.deleteAccount(42, "Correct123!", true));
        assertTrue(f.events.contains("erase:42"));
        assertFalse(f.events.contains("commit"));
        assertEquals("rollback", f.events.get(f.events.size() - 1));
        assertEquals(Connection.TRANSACTION_READ_COMMITTED, f.isolation);
    }

    @Test
    void bcryptIsVerifiedAndExportUsesTheSessionIdentity() throws Exception {
        Fixture f = new Fixture(); f.password = BCrypt.hashpw("Correct123!", BCrypt.gensalt(4));
        assertEquals("{\"account\":42}", f.service.exportData(42, "Correct123!").getJson());
        assertEquals(List.of("identity:42", "export:42", "audit:READ:42", "commit"), f.events);
    }

    @Test
    void malformedHashAndMissingAccountFailClosed() {
        Fixture f = new Fixture(); f.password = "$2b$broken";
        assertThrows(IllegalArgumentException.class, () -> f.service.exportData(42, "Correct123!"));
        f.missing = true;
        assertThrows(IllegalArgumentException.class, () -> f.service.deleteAccount(42, "Correct123!", true));
    }

    private static class Fixture implements AccountPrivacyDao {
        final List<String> events = new ArrayList<>();
        String password = "Correct123!";
        boolean outstanding, staff, failAudit, missing;
        int isolation = Connection.TRANSACTION_READ_COMMITTED;
        final Connection connection = (Connection) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getTransactionIsolation": return isolation;
                        case "setTransactionIsolation": isolation = (Integer) args[0]; return null;
                        case "commit": events.add("commit"); return null;
                        case "rollback": events.add("rollback"); return null;
                        default: return null;
                    }
                });
        final AccountPrivacyServiceImpl service = new AccountPrivacyServiceImpl(this, () -> connection);
        public Account lockAccount(Connection c, int id) {
            events.add("identity:" + id);
            if (missing) { return null; }
            Account a = new Account(); a.setAccountType("Guest"); a.setPasswordHash(password); return a;
        }
        public boolean hasStaffRole(Connection c, int id) { return staff; }
        public boolean hasOutstandingStay(Connection c, int id) { return outstanding; }
        public AccountDataResponse exportData(Connection c, int id) {
            events.add("export:" + id);
            AccountDataResponse r = new AccountDataResponse(); r.setJson("{\"account\":" + id + "}"); return r;
        }
        public void eraseData(Connection c, int id, String email) {
            assertTrue(email.startsWith("deleted-")); events.add("erase:" + id);
        }
        public void audit(Connection c, int id, String action) throws SQLException {
            events.add("audit:" + action + ":" + id);
            if (failAudit) { throw new SQLException("test audit failure"); }
        }
    }
}
