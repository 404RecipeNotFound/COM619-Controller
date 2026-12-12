package org.example.com619.com619controller.service.impl.live;

import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.repository.UsersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserAvatarServiceTest {

    private static final UUID USER_UUID = UUID.fromString("44444444-4444-4444-4444-444444444444");
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};

    private final UsersRepository usersRepository = mock(UsersRepository.class);
    private final UserAvatarService service = new UserAvatarService(usersRepository);

    @Test
    void uploadsAndReturnsProfilePicture() {
        Users user = new Users();
        when(usersRepository.findByUuidForUpdate(USER_UUID)).thenReturn(Optional.of(user));

        service.uploadProfilePicture(USER_UUID, JPEG);

        assertThat(user.getProfilePictureThumbnail()).isEqualTo(JPEG);
        verify(usersRepository).save(user);
        assertThat(service.getProfilePicture(USER_UUID)).contains(JPEG);
    }

    @Test
    void returnsEmptyWhenProfilePictureIsNotSet() {
        when(usersRepository.findByUuidForUpdate(USER_UUID)).thenReturn(Optional.of(new Users()));

        assertThat(service.getProfilePicture(USER_UUID)).isEmpty();
    }

    @Test
    void reportsMissingUserAndRejectsUnsupportedImage() {
        when(usersRepository.findByUuidForUpdate(USER_UUID)).thenReturn(Optional.empty());

        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.uploadProfilePicture(USER_UUID, JPEG))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));

        Users user = new Users();
        when(usersRepository.findByUuidForUpdate(USER_UUID)).thenReturn(Optional.of(user));
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> service.uploadProfilePicture(USER_UUID, new byte[]{1, 2, 3}))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(usersRepository, never()).save(user);
    }
}
