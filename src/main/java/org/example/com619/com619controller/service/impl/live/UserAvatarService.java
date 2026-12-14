package org.example.com619.com619controller.service.impl.live;

import lombok.RequiredArgsConstructor;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.policy.ImagePolicy;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.service.UserAvatarServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserAvatarService implements UserAvatarServiceInterface {

    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public void uploadProfilePicture(UUID currentUserUuid, byte[] imageData) {
        ImagePolicy.validateImage(imageData);
        Users user = findUser(currentUserUuid);
        user.setProfilePictureThumbnail(imageData);
        usersRepository.save(user);
    }

    @Override
    public Optional<byte[]> getProfilePicture(UUID currentUserUuid) {
        byte[] imageData = findUser(currentUserUuid).getProfilePictureThumbnail();
        return Optional.ofNullable(imageData);
    }

    private Users findUser(UUID userUuid) {
        return usersRepository.findByUuidForUpdate(userUuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
