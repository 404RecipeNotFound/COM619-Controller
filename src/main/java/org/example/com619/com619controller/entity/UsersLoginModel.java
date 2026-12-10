package org.example.com619.com619controller.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Credentials submitted when a user signs in. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsersLoginModel {

    /** Email address supplied for authentication. */
    private String emailAddress;

    /** Plain-text password supplied for authentication. */
    private String password;

}
