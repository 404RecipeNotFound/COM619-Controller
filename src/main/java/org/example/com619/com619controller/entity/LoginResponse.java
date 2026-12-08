package org.example.com619.com619controller.entity;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    @Getter
    @Setter
    private String token;

    @Getter
    @Setter
    private long expiresIn;
}
