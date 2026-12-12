package org.example.com619.com619controller.dto.dto.user;

import org.example.com619.com619controller.entity.Users;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * The public view of a user account. Exposes the user's UUID, never the internal database id,
 * and leaves out the password hash, profile picture bytes and Spring Security fields.
 */
public record UserDetailDto(
        UUID uuid,
        String email,
        String firstName,
        String surname,
        LocalDateTime privacyPolicyAcceptedAt,
        LocalDateTime termsOfServiceAcceptedAt,
        LocalDateTime createdAt
) {

    public static UserDetailDto from(Users user) {
        return new UserDetailDto(
                user.getUuid(),
                user.getEmail(),
                user.getFirstName(),
                user.getSurname(),
                user.getPrivacyPolicyAcceptedAt(),
                user.getTermsOfServiceAcceptedAt(),
                user.getCreatedAt()
        );
    }
}
