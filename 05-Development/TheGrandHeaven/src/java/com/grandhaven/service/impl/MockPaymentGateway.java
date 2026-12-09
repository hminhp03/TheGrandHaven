package com.grandhaven.service.impl;

import com.grandhaven.constant.PaymentMethod;
import com.grandhaven.exception.BusinessException;

import java.time.YearMonth;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Stand-in for a real payment gateway (no money moves and nothing is stored).
 *
 * <p>Cards are checked for format and the Luhn digit; a number ending in {@code 0002} is declined so the
 * failure path can be tried. Bank transfers are accepted as soon as the guest says they were made.
 *
 * <p>Layer: Service (helper)
 * <p>Module: 2 — Retreat Package & Accommodation Booking
 * <p>UC: UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
final class MockPaymentGateway {

    /** Outcome of one charge. */
    static final class Result {
        private final boolean approved;
        private final String reference;
        private final String message;

        Result(boolean approved, String reference, String message) {
            this.approved = approved;
            this.reference = reference;
            this.message = message;
        }

        boolean isApproved() { return approved; }
        String getReference() { return reference; }
        String getMessage() { return message; }
    }

    private static final Pattern EXPIRY = Pattern.compile("^(0[1-9]|1[0-2])\\s*/\\s*(\\d{2})$");

    private MockPaymentGateway() {
    }

    /**
     * Charges a card.
     *
     * @throws BusinessException when a card field is malformed or the card is expired
     */
    static Result chargeCard(String holder, String number, String expiry, String cvv) {
        String digits = number == null ? "" : number.replaceAll("[\\s-]", "");
        if (holder == null || holder.isBlank()) {
            throw invalid("Please enter the name on the card.");
        }
        if (!digits.matches("\\d{13,19}") || !luhn(digits)) {
            throw invalid("Please enter a valid card number.");
        }
        Matcher m = EXPIRY.matcher(expiry == null ? "" : expiry.trim());
        if (!m.matches()) {
            throw invalid("Please enter the expiry date as MM/YY.");
        }
        YearMonth expires = YearMonth.of(2000 + Integer.parseInt(m.group(2)), Integer.parseInt(m.group(1)));
        if (expires.isBefore(YearMonth.now())) {
            throw invalid("This card has expired.");
        }
        if (cvv == null || !cvv.trim().matches("\\d{3,4}")) {
            throw invalid("Please enter the 3 or 4 digit security code.");
        }
        if (digits.endsWith("0002")) {
            return new Result(false, null, "Your card was declined. Please try another card or pay by bank transfer.");
        }
        return new Result(true, "MOCK-" + shortId(), null);
    }

    /** Accepts a bank transfer the guest says they have made. */
    static Result confirmTransfer() {
        return new Result(true, "BT-" + shortId(), null);
    }

    /** Whether the method is handled by this gateway. */
    static boolean supports(PaymentMethod method) {
        return method == PaymentMethod.CREDIT_CARD || method == PaymentMethod.BANK_TRANSFER;
    }

    private static boolean luhn(String digits) {
        int sum = 0;
        boolean alternate = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (alternate) {
                d *= 2;
                if (d > 9) {
                    d -= 9;
                }
            }
            sum += d;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    private static String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }

    private static BusinessException invalid(String message) {
        return new BusinessException("M2-020", message, 400);
    }
}
