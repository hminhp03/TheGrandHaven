package com.grandhaven.constant;

/**
 * A safe front-desk status transition from the maintenance lock policy.
 * Layer: Constant
 * Module: 6
 * UC: UC29
 * BR: BR-09, Data BR #14
 * @author The Grand Haven Team
 */
public enum LockAction {
    LOCK_OOO,
    LOCK_OOS,
    ESCALATE_TO_OOO,
    DOWNGRADE_TO_OOS,
    UNLOCK,
    DEFER_GUEST_IN_VILLA,
    NO_CHANGE
}
