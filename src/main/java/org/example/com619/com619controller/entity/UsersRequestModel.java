package org.example.com619.com619controller.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** User details submitted when creating an account. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsersRequestModel {
    /** Email address for the new account. */
    private String emailAddress;

    /** Password for the new account. */
    private String password;

    /** Optional given name for the new user. */
    private String firstName;

    /** Optional family name for the new user. */
    private String surname;

    // Both must be true to sign up.
    private Boolean agreedToPrivacyPolicy;

    private Boolean agreedToTermsOfService;
}
