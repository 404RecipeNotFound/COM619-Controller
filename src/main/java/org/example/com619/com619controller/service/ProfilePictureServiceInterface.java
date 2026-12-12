package org.example.com619.com619controller.service;

import java.util.Optional;
import java.util.UUID;

public interface ProfilePictureServiceInterface {

    /**
     * Sets or replaces the user's profile picture. PNG uploads are stored as they are and JPEG
     * uploads are converted to PNG; anything else is rejected with {@code 400 Bad Request}.
     */
    void setProfilePicture(UUID userUuid, byte[] imageData);

    /**
     * Returns the user's profile picture as PNG bytes, or empty if they have not set one.
     *
     * @throws org.springframework.web.server.ResponseStatusException {@code 404 Not Found} if the user does not exist
     */
    Optional<byte[]> getProfilePicture(UUID userUuid);

    /**
     * Removes the user's profile picture. Does nothing if they have not set one.
     */
    void deleteProfilePicture(UUID userUuid);
}
