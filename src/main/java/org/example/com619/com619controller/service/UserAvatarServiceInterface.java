package org.example.com619.com619controller.service;

import java.util.Optional;
import java.util.UUID;

public interface UserAvatarServiceInterface {

    void uploadProfilePicture(UUID currentUserUuid, byte[] imageData);

    Optional<byte[]> getProfilePicture(UUID currentUserUuid);
}
