package com.grandhaven.service.impl;

import com.grandhaven.constant.PasswordChangeStatus;
import com.grandhaven.dao.AccountDao;
import com.grandhaven.model.Account;
import com.grandhaven.util.PasswordPolicy;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Rejects weak password updates before persistence, even without browser validation.
 * Layer: Service test. Module: 1. UC: UC01, UC02. BR: Không có.
 * @author TheGrandHaven Team
 */
class AccountPasswordPolicyTest {
    @Test void everyMissingRequirementPreventsDatabaseUpdate() throws Exception {
        for (String weak : new String[]{"Ab1!abc", "Ab1!" + "a".repeat(29), "abcdef1!", "ABCDEF1!", "Abcdefg!", "Abcdef12"}) {
            Fixture f = new Fixture();
            PasswordChangeStatus result = f.service.changePassword(42, "Current12!", weak, weak);
            assertNotEquals(PasswordChangeStatus.SUCCESS, result);
            assertEquals(0, f.writes);
        }
    }
    @Test void eightAndThirtyTwoCharacterPasswordsAreAccepted() throws Exception {
        for (String strong : new String[]{"Abcdef1!", "Ab1!" + "a".repeat(28)}) {
            Fixture f = new Fixture();
            assertEquals(PasswordChangeStatus.SUCCESS, f.service.changePassword(42, "Current12!", strong, strong));
            assertEquals(1, f.writes);
            assertEquals(strong, f.saved);
            assertTrue(PasswordPolicy.isValid(strong));
        }
    }
    @Test void incorrectCurrentPasswordPreventsUpdate() throws Exception {
        Fixture f = new Fixture();
        assertEquals(PasswordChangeStatus.CURRENT_INCORRECT,
                f.service.changePassword(42, "Incorrect12!", "Abcdef1!", "Abcdef1!"));
        assertEquals(0, f.writes);
    }
    @Test void confirmationMustMatchExactlyWithoutSilentTrimming() throws Exception {
        Fixture f = new Fixture();
        assertEquals(PasswordChangeStatus.CONFIRM_MISMATCH,
                f.service.changePassword(42, "Current12!", "Abcdef1!", " Abcdef1!"));
        assertEquals(0, f.writes);
    }
    @Test void sharedRegistrationPolicyRejectsMissingAndOversizedValues() {
        assertFalse(PasswordPolicy.isValid(null));
        assertFalse(PasswordPolicy.isValid(""));
        assertFalse(PasswordPolicy.isValid("Ab1!" + "a".repeat(29)));
    }
    private static final class Fixture {
        int writes;
        String saved;
        final AccountServiceImpl service;
        Fixture() {
            Account account = new Account(); account.setAccountId(42); account.setPasswordHash("Current12!");
            AccountDao dao = (AccountDao) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{AccountDao.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("findById")) { return account; }
                        if (method.getName().equals("updatePasswordHash")) {
                            assertEquals(42, args[0]); writes++; saved = (String) args[1]; return null;
                        }
                        throw new AssertionError("Unexpected DAO call: " + method.getName());
                    });
            service = new AccountServiceImpl(dao);
        }
    }
}
