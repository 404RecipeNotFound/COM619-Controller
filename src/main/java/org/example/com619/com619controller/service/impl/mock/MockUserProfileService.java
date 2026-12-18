package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.dto.user.UserProfileDto;
import org.example.com619.com619controller.dto.request.user.UpdateUserProfileRequest;
import org.example.com619.com619controller.policy.UserProfilePolicy;
import org.example.com619.com619controller.service.UserProfileServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockUserProfileService implements UserProfileServiceInterface {

    private final ConcurrentMap<UUID, UserProfileDto> profiles = new ConcurrentHashMap<>();

    @Override
    public UserProfileDto updateProfile(UserProfileDto authenticatedProfile, UpdateUserProfileRequest request) {
        if (authenticatedProfile == null || authenticatedProfile.uuid() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile update is required");
        }

        String firstName = UserProfilePolicy.normalizeName(request.firstName(), "firstName");
        String surname = UserProfilePolicy.normalizeName(request.surname(), "surname");
        return profiles.compute(authenticatedProfile.uuid(), (uuid, existingProfile) -> {
            UserProfileDto profile = existingProfile == null ? authenticatedProfile : existingProfile;
            return new UserProfileDto(uuid, profile.email(), firstName, surname, profile.createdAt());
        });
    }

    @Override
    public void deleteAccount(UUID userUuid) {
        if (userUuid == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        profiles.remove(userUuid);
    }
}
