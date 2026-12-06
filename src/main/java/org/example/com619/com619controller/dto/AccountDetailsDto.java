package org.example.com619.com619controller.dto;

import java.util.UUID;

public record AccountDetailsDto(
        UUID uuid,
        String email,
        String firstName,
        String surname,
        byte[] profilePicture
) {
}