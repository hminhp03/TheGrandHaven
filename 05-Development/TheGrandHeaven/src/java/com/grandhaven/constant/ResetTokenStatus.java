package com.grandhaven.constant;

/**
 * Result of checking a password-reset token.
 *
 * <p>Layer: Constant
 * <p>Module: 1 — Authentication
 * <p>UC: UC01
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public enum ResetTokenStatus {
    /** Token exists, is unused and not expired. */
    VALID,
    /** Token is unknown or was already used. */
    INVALID,
    /** Token exists but its lifetime is over. */
    EXPIRED
}
