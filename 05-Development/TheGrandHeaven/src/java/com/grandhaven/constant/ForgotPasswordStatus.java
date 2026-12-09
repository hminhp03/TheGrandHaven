package com.grandhaven.constant;

/**
 * Result of asking for a password-reset link.
 *
 * <p>Layer: Constant
 * <p>Module: 1 — Authentication
 * <p>UC: UC01
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public enum ForgotPasswordStatus {
    /** A reset token was issued and the mail was handed to the mail sender. */
    SENT,
    /** No account uses that email. */
    UNKNOWN_EMAIL,
    /** The account exists but its email was never verified. */
    NOT_VERIFIED
}
