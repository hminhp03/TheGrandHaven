package com.grandhaven.checkout;

import com.grandhaven.service.impl.CheckoutServiceImpl;
import com.grandhaven.util.VnpayGateway;
import java.util.Map;

/**
 * Checks the environment boundary for Sandbox browser confirmation before any database access.
 * Layer: Test. Module: 5. UC: UC22. BR: Không có.
 *
 * @author TheGrandHaven Team
 */
public final class VnpaySandboxModeTest {
    private VnpaySandboxModeTest() {}

    public static void main(String[] args) throws Exception {
        boolean expected = Boolean.parseBoolean(args[0]);
        if (VnpayGateway.isSandboxEndpoint() != expected) {
            throw new AssertionError("Unexpected Sandbox endpoint classification.");
        }
        if (!expected) {
            boolean retryRejected = false;
            try {
                new CheckoutServiceImpl().retryUnpaidSandboxPayment(1, "GH1R1X" + "a".repeat(32), 1, true);
            } catch (IllegalStateException rejected) {
                retryRejected = true;
            }
            if (!retryRejected) throw new AssertionError("Sandbox retry must be blocked outside Sandbox.");
            System.out.println("Non-Sandbox unpaid retry blocked before database access.");
            try {
                new CheckoutServiceImpl().handleVnpaySandboxReturn(Map.of(), 1);
            } catch (IllegalStateException rejected) {
                System.out.println("Non-Sandbox browser settlement blocked before database access.");
                return;
            }
            throw new AssertionError("Browser settlement must not run outside Sandbox.");
        }
        System.out.println("Official Sandbox endpoint accepted.");
    }
}
