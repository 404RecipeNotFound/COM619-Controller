package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.policy.ProfilePicturePolicy;
import org.example.com619.com619controller.service.ProfilePictureServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory profile pictures for local development and tests. Every user is treated as existing.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockProfilePictureService implements ProfilePictureServiceInterface {

    private final Map<UUID, byte[]> pictures = new ConcurrentHashMap<>();

    @Override
    public void setProfilePicture(UUID userUuid, byte[] imageData) {
        pictures.put(userUuid, ProfilePicturePolicy.toPng(imageData));
    }

    @Override
    public Optional<byte[]> getProfilePicture(UUID userUuid) {
        return Optional.ofNullable(pictures.get(userUuid));
    }

    @Override
    public void deleteProfilePicture(UUID userUuid) {
        pictures.remove(userUuid);
    }
}
