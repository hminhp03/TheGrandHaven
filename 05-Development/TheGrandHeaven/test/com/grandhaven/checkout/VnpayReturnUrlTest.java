package com.grandhaven.checkout;

import com.grandhaven.util.VnpayGateway;

/**
 * Regression checks for callback routing after deploying under a different context.
 * Layer: Test. Module: 2, 5. UC: UC07, UC22. BR: Không có.
 *
 * @author TheGrandHaven Team
 */
public final class VnpayReturnUrlTest {
    private VnpayReturnUrlTest() {}

    public static void main(String[] args) {
        String oldUrl = "http://localhost:8080/TheGrandHeaven_Old/payments/vnpay/return";
        equal("http://localhost:8080/TheGrandHaven_Old/payments/vnpay/return",
                VnpayGateway.returnUrlForContext(oldUrl, "/TheGrandHaven_Old"));
        equal("http://localhost:8080/payments/vnpay/return",
                VnpayGateway.returnUrlForContext(oldUrl, ""));
        equal("https://resort.example/TheGrandHeaven/payments/vnpay/return",
                VnpayGateway.returnUrlForContext(
                        "https://resort.example/old/payments/vnpay/return", "/TheGrandHeaven"));
        equal(oldUrl, VnpayGateway.returnUrlForContext(oldUrl, null));
        rejected("/relative/payments/vnpay/return", "/app");
        rejected("https://user@resort.example/return", "/app");
        rejected("https://resort.example/return?next=other", "/app");
        rejected("https://resort.example/return#section", "/app");
        rejected(oldUrl, "https://other.example");
        System.out.println("VNPay return URL: 9 checks passed.");
    }

    private static void equal(String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Unexpected callback route: " + actual);
        }
    }

    private static void rejected(String url, String contextPath) {
        try {
            VnpayGateway.returnUrlForContext(url, contextPath);
        } catch (IllegalStateException expected) {
            return;
        }
        throw new AssertionError("Invalid callback configuration was accepted.");
    }
}
