package org.example.com619.com619controller.entity;

import lombok.*;

/** Authentication response containing a bearer token and its lifetime. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /** Issued bearer token. */
    @Getter
    @Setter
    private String token;

    /** Token lifetime in milliseconds. */
    @Getter
    @Setter
    private long expiresIn;
}
