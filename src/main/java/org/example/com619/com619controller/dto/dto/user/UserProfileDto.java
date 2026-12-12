package org.example.com619.com619controller.dto.dto.user;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserProfileDto(
        UUID uuid,
        String email,
        String firstName,
        String surname,
        LocalDateTime createdAt
) {
}
