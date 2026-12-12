package org.example.com619.com619controller.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsersRequestModel {
    private String emailAddress;

    private String password;

    private String firstName;

    private String surname;

    // Both must be true to sign up.
    private Boolean agreedToPrivacyPolicy;

    private Boolean agreedToTermsOfService;
}
