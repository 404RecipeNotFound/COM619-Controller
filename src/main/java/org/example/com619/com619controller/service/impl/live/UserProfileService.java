package org.example.com619.com619controller.service.impl.live;

import lombok.RequiredArgsConstructor;
import org.example.com619.com619controller.dto.dto.user.UserProfileDto;
import org.example.com619.com619controller.dto.request.user.UpdateUserProfileRequest;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.policy.UserProfilePolicy;
import org.example.com619.com619controller.repository.UsersRepository;
import org.example.com619.com619controller.service.UserProfileServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserProfileService implements UserProfileServiceInterface {

    private final UsersRepository usersRepository;

    @Override
    @Transactional
    public UserProfileDto updateProfile(UserProfileDto authenticatedProfile, UpdateUserProfileRequest request) {
        if (authenticatedProfile == null || authenticatedProfile.uuid() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile update is required");
        }

        String firstName = UserProfilePolicy.normalizeName(request.firstName(), "firstName");
        String surname = UserProfilePolicy.normalizeName(request.surname(), "surname");

        Users user = usersRepository.findByUuidForUpdate(authenticatedProfile.uuid())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setFirstName(firstName);
        user.setSurname(surname);
        usersRepository.save(user);

        return toDto(user);
    }

    @Override
    @Transactional
    public void deleteAccount(UUID userUuid) {
        if (userUuid == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        Users user = usersRepository.findByUuidForUpdate(userUuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Images are large objects, so unlink them while the rows that point at them still exist.
        usersRepository.deleteRecipePhotoImages(userUuid);
        usersRepository.deleteProfilePictureImage(userUuid);
        usersRepository.deleteReactions(user);
        usersRepository.deleteComments(user);
        usersRepository.deleteRecipePhotos(user);
        usersRepository.deleteRecipeIngredients(user);
        usersRepository.deleteRecipeSteps(user);
        usersRepository.deleteRecipes(user);
        usersRepository.delete(user);
    }

    private UserProfileDto toDto(Users user) {
        return new UserProfileDto(
                user.getUuid(),
                user.getEmail(),
                user.getFirstName(),
                user.getSurname(),
                user.getCreatedAt()
        );
    }
}
