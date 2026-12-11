package org.example.com619.com619controller.policy;

/**
 * Locations of the policy documents that may be served to the frontend.
 * <p>
 * Every path must point into {@code docs/policies/public}. The build copies only that folder
 * onto the classpath. Documents in any {@code internal} folder must never be served.
 */
public final class PolicyDocumentPolicy {

    public static final String PUBLIC_POLICY_LOCATION = "classpath:docs/policies/public/";

    public static final String PRIVACY_POLICY_NAME = "privacy-policy";
    public static final String PRIVACY_POLICY_FILE = "privacy_policy_master.md";

    public static final String TERMS_OF_USE_NAME = "terms-of-use";
    public static final String TERMS_OF_USE_FILE = "terms_of_use_master.md";

    private PolicyDocumentPolicy() {
        /* This utility class should not be instantiated */
    }
}
