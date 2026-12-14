package org.example.com619.com619controller.constants;

/**
 * Holds shared descriptions and messages used when reporting application errors.
 */
public final class ExceptionConstants {

    /** Property name used for the error description in error responses. */
    public static final String ERROR_NAME = "Description";

    /** Message returned when the supplied username or password is invalid. */
    public static final String BAD_CREDENTIALS_MESSAGE = "The username or password is incorrect";

    /** Message returned when the user's account is locked. */
    public static final String LOCKED_ACCOUNT_MESSAGE = "The account is locked";

    /** Message returned when the user is not authorized to access a resource. */
    public static final String ACCESS_DENIED_MESSAGE = "You are not authorized to access this resource";

    /** Message returned when a JWT has an invalid signature. */
    public static final String BAD_SIGNATURE_MESSAGE = "The JWT signature is invalid";

    /** Message returned when a JWT has expired. */
    public static final String EXPIRED_JWT_MESSAGE = "The JWT token has expired";

    /** Message returned for an unexpected server error. */
    public static final String SERVER_ERROR_MESSAGE = "Unknown internal server error.";

    /** Message returned for an invalid email or password during registration. */
    public static final String INVALID_REGISTRATION = "Registration failed due to  invalid email or password";

    /** Prevents instantiation of this constants utility class. */
    private ExceptionConstants() {
    }
}
