package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.policy.ImagePolicy;
import org.example.com619.com619controller.service.ProfilePictureServiceInterface;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.UUID;

/**
 * Profile pictures. They are always stored and served as PNG: JPEG uploads are converted, and
 * any other format is rejected.
 */
// The current user is read with expression = "uuid" because Users.id is the internal Long id.
@RestController
@RequestMapping("/user")
@PreAuthorize("isAuthenticated()")
public class ProfilePictureController {

    private final ProfilePictureServiceInterface profilePictureService;

    public ProfilePictureController(ProfilePictureServiceInterface profilePictureService) {
        this.profilePictureService = profilePictureService;
    }

    /**
     * Sets or replaces the current user's profile picture.
     *
     * @param picture       a PNG or JPEG file (JPEG is converted to PNG)
     * @param currentUserId the authenticated user's UUID
     */
    @PutMapping(value = "/me/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setProfilePicture(
            @RequestPart("picture") MultipartFile picture,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) throws IOException {
        requireAuthenticated(currentUserId);
        if (picture.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile picture file is required");
        }
        profilePictureService.setProfilePicture(currentUserId, picture.getBytes());
    }

    /**
     * Returns the current user's profile picture as {@code image/png}, or {@code 404} if they have none.
     */
    @GetMapping("/me/profile-picture")
    public ResponseEntity<byte[]> getOwnProfilePicture(
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return pictureResponse(currentUserId);
    }

    /**
     * Returns any user's profile picture as {@code image/png}, for example a recipe author's
     * ({@code authorUuid} on a recipe tile). {@code 404} if the user does not exist or has none.
     */
    @GetMapping("/{userUuid}/profile-picture")
    public ResponseEntity<byte[]> getProfilePicture(@PathVariable UUID userUuid) {
        return pictureResponse(userUuid);
    }

    /**
     * Removes the current user's profile picture. Succeeds even if they have none.
     */
    @DeleteMapping("/me/profile-picture")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfilePicture(@AuthenticationPrincipal(expression = "uuid") UUID currentUserId) {
        requireAuthenticated(currentUserId);
        profilePictureService.deleteProfilePicture(currentUserId);
    }

    private ResponseEntity<byte[]> pictureResponse(UUID userUuid) {
        byte[] png = profilePictureService.getProfilePicture(userUuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No profile picture"));
        return ResponseEntity.ok()
                .contentType(mediaTypeOf(png))
                // The picture can change at any time, so make the browser check before reusing it.
                .cacheControl(CacheControl.noCache())
                .body(png);
    }

    /**
     * Content type of a stored picture. New uploads are always PNG, but pictures uploaded through
     * the old {@code /account/avatar} endpoint before it was aligned may still be the original
     * JPEG, so the type is read from the bytes rather than assumed.
     */
    static MediaType mediaTypeOf(byte[] picture) {
        return ImagePolicy.detectMediaType(picture).orElse(MediaType.IMAGE_PNG);
    }

    private void requireAuthenticated(UUID currentUserId) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
