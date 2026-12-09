package com.grandhaven.service.impl;

import com.grandhaven.util.EmailPolicy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Registration must reject malformed e-mail addresses on the server (system test AUTH-NEG-04, finding ST-M1-13).
 * Layer: Service test. Module: 1. UC: UC02. BR: BR-01.
 * @author TheGrandHaven Team
 */
class EmailPolicyTest {
    @Test void malformedAddressesAreRejected() {
        for (String bad : new String[]{null, "", "   ", "not-an-email", "a@b", "@x.com", "a@.com", "a@x..com", "a b@x.com",
                "a@x.c", ".a@x.com", "a.@x.com", "a..b@x.com", "a@@x.com", "a@x.com ,b@y.com", "a@-x.com", "a@x-.com"}) {
            assertFalse(EmailPolicy.isValid(bad), "should reject: " + bad);
        }
    }

    @Test void tooLongAddressesAreRejected() {
        assertFalse(EmailPolicy.isValid("a".repeat(65) + "@x.com"));
        assertFalse(EmailPolicy.isValid("a@" + "b".repeat(250) + ".com"));
    }

    @Test void normalAddressesAreAccepted() {
        for (String ok : new String[]{"lily@guest.com", "robert@staff.com", "sys@gh-systest.local", "first.last+tag@mail.example.co.uk",
                "o'brien@example.org", "  padded@example.com  ", "user_1@sub.domain.vn"}) {
            assertTrue(EmailPolicy.isValid(ok), "should accept: " + ok);
        }
    }
}
