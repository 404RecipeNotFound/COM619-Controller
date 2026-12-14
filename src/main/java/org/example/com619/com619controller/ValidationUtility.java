package org.example.com619.com619controller;

/** Provides basic validation helpers for user registration data. */
public class ValidationUtility {

    /** Prevents instantiation of this utility class. */
    private ValidationUtility() {
    }

    /**
     * Checks whether an email value is non-null and contains an {@code @} character.
     *
     * @param email email value to check
     * @return {@code true} if the value passes this basic check
     */
    public static Boolean validateEmail(String email){
        return email != null && email.contains("@");
    }

    /**
     * Checks whether a password meets following requirements
     * <p>- 8 to 25 characters long</p>
     * <p>- contains an uppercase letter</p>
     * <p>- contains a lowercase letter</p>
     * <p>- contains a digit</p>
     *
     * @param password password value to check
     * @return {@code true} if the password meets all of the requirements
     */
    public static Boolean validatePassword(String password){
        if (password == null) {
            return false;
        }

        return password.length() >= 8
                && password.length() <= 25
                && password.matches("[^A-Z]*[A-Z][\\s\\S]*")
                && password.matches("[^a-z]*[a-z][\\s\\S]*")
                && password.matches("\\D*\\d[\\s\\S]*");
    }
}
