package org.example.com619.com619controller.service.impl.live;

import lombok.RequiredArgsConstructor;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.policy.ProfilePicturePolicy;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.service.ProfilePictureServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Database-backed profile pictures, stored as PNG in {@code users.profile_picture_thumbnail}.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProfilePictureService implements ProfilePictureServiceInterface {

    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public void setProfilePicture(UUID userUuid, byte[] imageData) {
        // Convert before locking the user, so a slow conversion does not hold the lock.
        byte[] png = ProfilePicturePolicy.toPng(imageData);
        Users user = findForUpdate(userUuid);
        usersRepository.deleteProfilePictureImage(userUuid);
        user.setProfilePictureThumbnail(png);
        usersRepository.saveAndFlush(user);
    }

    @Override
    public Optional<byte[]> getProfilePicture(UUID userUuid) {
        List<byte[]> result = usersRepository.findProfilePicture(userUuid);
        if (result.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return Optional.ofNullable(result.getFirst());
    }

    @Override
    @Transactional
    public void deleteProfilePicture(UUID userUuid) {
        Users user = findForUpdate(userUuid);
        if (user.getProfilePictureThumbnail() == null) {
            return;
        }
        usersRepository.deleteProfilePictureImage(userUuid);
        user.setProfilePictureThumbnail(null);
        usersRepository.saveAndFlush(user);
    }

    private Users findForUpdate(UUID userUuid) {
        return usersRepository.findByUuidForUpdate(userUuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
