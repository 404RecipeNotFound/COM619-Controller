package org.example.com619.com619controller.service.impl.live;

import org.example.com619.com619controller.dto.dto.user.UserProfileDto;
import org.example.com619.com619controller.dto.request.user.UpdateUserProfileRequest;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserProfileServiceTest {

    private static final UUID USER_UUID = UUID.fromString("77777777-7777-7777-7777-777777777777");
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2024, 2, 3, 4, 5);

    private final UsersRepository usersRepository = mock(UsersRepository.class);
    private final UserProfileService service = new UserProfileService(usersRepository);

    @Test
    void updatesNamesAndReturnsSafeProfileDto() {
        Users user = new Users();
        ReflectionTestUtils.setField(user, "uuid", USER_UUID);
        user.setEmail("user@example.com");
        user.setFirstName("Before");
        user.setSurname("Update");
        user.setCreatedAt(CREATED_AT);
        user.setProfilePictureThumbnail(new byte[]{1, 2, 3});
        when(usersRepository.findByUuidForUpdate(USER_UUID)).thenReturn(Optional.of(user));

        UserProfileDto result = service.updateProfile(
                new UserProfileDto(USER_UUID, "stale@example.com", "Before", "Update", CREATED_AT),
                new UpdateUserProfileRequest("  Zoë Li  ", "  O'Connor ")
        );

        assertThat(result).isEqualTo(new UserProfileDto(
                USER_UUID, "user@example.com", "Zoë Li", "O'Connor", CREATED_AT));
        assertThat(user.getProfilePictureThumbnail()).containsExactly(1, 2, 3);
        verify(usersRepository).save(user);
    }

    @Test
    void reportsMissingUserAndRejectsInvalidRequest() {
        when(usersRepository.findByUuidForUpdate(USER_UUID)).thenReturn(Optional.empty());
        UserProfileDto authenticated = new UserProfileDto(USER_UUID, "user@example.com", "", "", CREATED_AT);
        UpdateUserProfileRequest request = new UpdateUserProfileRequest("Test", "User");
        UpdateUserProfileRequest invalidRequest = new UpdateUserProfileRequest("Test", null);

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.updateProfile(authenticated, request))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.updateProfile(authenticated, invalidRequest))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void deleteAccountUnlinksImagesThenDeletesEverythingPointingAtTheUserBeforeTheUser() {
        Users user = new Users();
        ReflectionTestUtils.setField(user, "uuid", USER_UUID);
        when(usersRepository.findByUuidForUpdate(USER_UUID)).thenReturn(Optional.of(user));

        service.deleteAccount(USER_UUID);

        InOrder order = inOrder(usersRepository);
        order.verify(usersRepository).deleteRecipePhotoImages(USER_UUID);
        order.verify(usersRepository).deleteProfilePictureImage(USER_UUID);
        order.verify(usersRepository).deleteReactions(user);
        order.verify(usersRepository).deleteComments(user);
        order.verify(usersRepository).deleteRecipePhotos(user);
        order.verify(usersRepository).deleteRecipeIngredients(user);
        order.verify(usersRepository).deleteRecipeSteps(user);
        order.verify(usersRepository).deleteRecipes(user);
        order.verify(usersRepository).delete(user);
    }

    @Test
    void deleteAccountRejectsMissingOrUnknownUser() {
        when(usersRepository.findByUuidForUpdate(USER_UUID)).thenReturn(Optional.empty());

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.deleteAccount(null))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.deleteAccount(USER_UUID))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
        verify(usersRepository, never()).delete(any(Users.class));
    }
}
