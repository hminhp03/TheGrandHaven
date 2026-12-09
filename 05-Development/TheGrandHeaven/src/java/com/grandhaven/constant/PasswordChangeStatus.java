package com.grandhaven.constant;

/**
 * Result of changing the password from the account settings page.
 *
 * <p>Layer: Constant
 * <p>Module: 1 — Authentication
 * <p>UC: UC02
 * <p>BR: BR-01
 *
 * @author TheGrandHaven Team
 */
public enum PasswordChangeStatus {
    /** The password was replaced. */
    SUCCESS,
    /** The account does not exist any more. */
    ACCOUNT_NOT_FOUND,
    /** The current password was left empty. */
    CURRENT_REQUIRED,
    /** The current password does not match. */
    CURRENT_INCORRECT,
    /** The new password is shorter than the minimum length. */
    NEW_TOO_SHORT,
    /** The new password is too long or lacks a required character category. */
    NEW_POLICY_VIOLATION,
    /** The confirmation differs from the new password. */
    CONFIRM_MISMATCH
}
