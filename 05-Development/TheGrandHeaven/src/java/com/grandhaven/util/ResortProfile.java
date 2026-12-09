package com.grandhaven.util;

/**
 * Facts about the property that a foreign guest's temporary-residence declaration (form NA17) must state, such as
 * the lodging address in Vietnam. The address is set per deployment with the JVM property
 * {@code grandhaven.resort.address} or the environment variable {@code GH_RESORT_ADDRESS}.
 *
 * <p>Layer: Util
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public final class ResortProfile {

    private static final String DEFAULT_ADDRESS = "The Grand Haven, private island retreat, Viet Nam";

    private ResortProfile() {}

    /** Address of the lodging facility, printed on every foreign guest's declaration. */
    public static String lodgingAddress() {
        String configured = System.getProperty("grandhaven.resort.address");
        if (configured == null || configured.isBlank()) {
            configured = System.getenv("GH_RESORT_ADDRESS");
        }
        return configured == null || configured.isBlank() ? DEFAULT_ADDRESS : configured.trim();
    }
}
