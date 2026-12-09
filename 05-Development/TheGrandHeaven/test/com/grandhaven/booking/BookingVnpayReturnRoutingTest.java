package com.grandhaven.booking;

import com.grandhaven.controller.booking.BookingVnpayReturnRouter;
import com.grandhaven.controller.booking.BookingVnpayReturnRouter.Route;
import com.grandhaven.dto.response.BookingVnpayResult;
import com.grandhaven.util.BookingContinuation;
import java.util.List;

/**
 * Regression checks for a booking payment that comes back from VNPay with or without the Guest session.
 * Layer: Test. Module: 2. UC: UC07. BR: Data BR #14, BR-03.
 *
 * @author TheGrandHaven Team
 */
public final class BookingVnpayReturnRoutingTest {
    private static final String CTX = "/TheGrandHaven";
    private static final BookingVnpayResult PAID = new BookingVnpayResult(7, List.of(42, 43), true, "ok");
    private static final BookingVnpayResult DECLINED =
            new BookingVnpayResult(7, List.of(42, 43), false, "VNPay did not complete the payment.");

    private BookingVnpayReturnRoutingTest() {}

    public static void main(String[] args) {
        // 1. Session lost on the way (the reported bug): sign in again, then land on the confirmation page.
        Route lost = BookingVnpayReturnRouter.route(CTX, null, false, PAID);
        equal(CTX + "/auth/login?continue=%2Fbooking%2Fconfirmation%3Fids%3D42%2C43&payment=success", lost.redirectUrl());
        // ... and the sign-in page really accepts that continue target
        equal("/booking/confirmation?ids=42,43", BookingContinuation.sanitize("/booking/confirmation?ids=42,43"));

        // 2. Session lost and the payment was declined: back to My bookings, nothing is shown as paid.
        equal(CTX + "/auth/login?continue=%2Fmy-bookings&payment=failed", BookingVnpayReturnRouter.route(CTX, null, false, DECLINED).redirectUrl());

        // 3. Same Guest still signed in: unchanged behaviour.
        equal(CTX + "/booking/confirmation?ids=42,43", BookingVnpayReturnRouter.route(CTX, 7, true, PAID).redirectUrl());
        String retry = BookingVnpayReturnRouter.route(CTX, 7, true, DECLINED).redirectUrl();
        check(retry.startsWith(CTX + "/booking/payment?ids=42,43&error="), "declined payment returns to the payment page");

        // 4. Another Guest, or staff, is signed in: 403 (the payment itself is already recorded for its owner).
        check(BookingVnpayReturnRouter.route(CTX, 8, true, PAID).isForbidden(), "other guest");
        check(BookingVnpayReturnRouter.route(CTX, 3, false, PAID).isForbidden(), "staff session");

        // 5. The continue whitelist stays tight.
        rejected("/booking/confirmation");
        rejected("/booking/confirmation?ids=");
        rejected("/booking/confirmation?ids=0");
        rejected("/booking/confirmation?ids=1,,2");
        rejected("/booking/confirmation?ids=1&next=//evil.example");
        rejected("/booking/confirmation?ids=1,2,3,4,5,6,7,8,9,10,11");
        rejected("//evil.example/booking/confirmation?ids=1");
        equal("/my-bookings", BookingContinuation.sanitize("/my-bookings"));
        System.out.println("Booking VNPay return routing: all checks passed.");
    }

    private static void rejected(String candidate) {
        if (BookingContinuation.sanitize(candidate) != null) {
            throw new AssertionError("Continue target was accepted: " + candidate);
        }
    }

    private static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("Failed: " + what);
        }
    }

    private static void equal(String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }
}
