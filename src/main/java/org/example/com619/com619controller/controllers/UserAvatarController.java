package org.example.com619.com619controller.controllers;

import lombok.extern.slf4j.Slf4j;
import org.example.com619.com619controller.service.ProfilePictureServiceInterface;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Old name for the current user's profile picture. The avatar <em>is</em> the profile picture:
 * this reads and writes exactly what {@code /user/me/profile-picture} does, through the same
 * service, so uploads are converted to PNG with their metadata removed.
 *
 * @deprecated use {@code PUT}/{@code GET}/{@code DELETE /user/me/profile-picture} instead. Kept
 *             only so existing clients keep working; remove once nothing calls it.
 */
@Deprecated(forRemoval = true)
@Slf4j
@RestController
@RequestMapping("/account/avatar")
@PreAuthorize("isAuthenticated()")
public class UserAvatarController {

    private final ProfilePictureServiceInterface profilePictureService;

    public UserAvatarController(ProfilePictureServiceInterface profilePictureService) {
        this.profilePictureService = profilePictureService;
    }

    /** Same as {@code PUT /user/me/profile-picture}, with the file in an {@code avatar} part. */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void uploadProfilePicture(
            @RequestPart("avatar") MultipartFile avatar,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserUuid
    ) throws IOException {
        requireAuthenticated(currentUserUuid);
        if (avatar.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Avatar file is required");
        }
        log.info("Deprecated POST /account/avatar used by user {}; use PUT /user/me/profile-picture", currentUserUuid);
        profilePictureService.setProfilePicture(currentUserUuid, avatar.getBytes());
    }

    /**
     * Same as {@code GET /user/me/profile-picture}, except that having no picture returns
     * {@code 204 No Content} rather than {@code 404}, as this endpoint always has.
     */
    @GetMapping
    public ResponseEntity<byte[]> getProfilePicture(
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserUuid
    ) {
        requireAuthenticated(currentUserUuid);
        Optional<byte[]> picture = profilePictureService.getProfilePicture(currentUserUuid);
        if (picture.isEmpty()) {
            return ResponseEntity.noContent()
                    .cacheControl(CacheControl.noStore().cachePrivate())
                    .build();
        }
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore().cachePrivate())
                .contentType(ProfilePictureController.mediaTypeOf(picture.get()))
                .body(picture.get());
    }

    private void requireAuthenticated(UUID currentUserUuid) {
        if (currentUserUuid == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
