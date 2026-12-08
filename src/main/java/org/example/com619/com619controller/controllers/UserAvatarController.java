package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.policy.ImagePolicy;
import org.example.com619.com619controller.service.UserAvatarServiceInterface;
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

@RestController
@RequestMapping("/account/avatar")
@PreAuthorize("isAuthenticated()")
public class UserAvatarController {

    private final UserAvatarServiceInterface userAvatarService;

    public UserAvatarController(UserAvatarServiceInterface userAvatarService) {
        this.userAvatarService = userAvatarService;
    }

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
        userAvatarService.uploadProfilePicture(currentUserUuid, avatar.getBytes());
    }

    @GetMapping
    public ResponseEntity<byte[]> getProfilePicture(
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserUuid
    ) {
        requireAuthenticated(currentUserUuid);
        Optional<byte[]> imageData = userAvatarService.getProfilePicture(currentUserUuid);
        if (imageData.isEmpty()) {
            return ResponseEntity.noContent()
                    .cacheControl(CacheControl.noStore().cachePrivate())
                    .build();
        }

        byte[] image = imageData.get();
        MediaType contentType = ImagePolicy.detectMediaType(image)
                .orElseThrow(() -> new IllegalStateException("Stored profile picture has an unsupported format"));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore().cachePrivate())
                .contentType(contentType)
                .body(image);
    }

    private void requireAuthenticated(UUID currentUserUuid) {
        if (currentUserUuid == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
