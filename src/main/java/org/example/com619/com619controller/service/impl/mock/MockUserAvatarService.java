package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.policy.ImagePolicy;
import org.example.com619.com619controller.service.UserAvatarServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockUserAvatarService implements UserAvatarServiceInterface {

    private final ConcurrentMap<UUID, byte[]> avatars = new ConcurrentHashMap<>();

    @Override
    public void uploadProfilePicture(UUID currentUserUuid, byte[] imageData) {
        ImagePolicy.validateImage(imageData);
        avatars.put(currentUserUuid, Arrays.copyOf(imageData, imageData.length));
    }

    @Override
    public Optional<byte[]> getProfilePicture(UUID currentUserUuid) {
        return Optional.ofNullable(avatars.get(currentUserUuid))
                .map(imageData -> Arrays.copyOf(imageData, imageData.length));
    }
}
