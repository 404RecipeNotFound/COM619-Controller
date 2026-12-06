package org.example.com619.com619controller.dto;

import java.time.Instant;
import java.util.UUID;

public record AccountDetailsDto(
        UUID uuid,
        String email,
        String firstName,
        String surname,
        byte[] profilePicture,
        //This should be in format Day Month Year like "5th October 2026"
        //create a helper for this if needed - ensure it is accessible - as most dates on the frontend will be displayed
        //this way
        Instant createdAt
) {
}