package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.dto.user.UserProfileDto;
import org.example.com619.com619controller.dto.request.user.UpdateUserProfileRequest;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.service.UserProfileServiceInterface;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/account/profile")
@PreAuthorize("isAuthenticated()")
public class UserProfileController {

    private final UserProfileServiceInterface userProfileService;

    public UserProfileController(UserProfileServiceInterface userProfileService) {
        this.userProfileService = userProfileService;
    }

    @PutMapping
    public UserProfileDto updateProfile(
            @RequestBody UpdateUserProfileRequest request,
            @AuthenticationPrincipal Users currentUser
    ) {
        if (currentUser == null || currentUser.getUuid() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        UserProfileDto authenticatedProfile = new UserProfileDto(
                currentUser.getUuid(),
                currentUser.getEmail(),
                currentUser.getFirstName(),
                currentUser.getSurname(),
                currentUser.getCreatedAt()
        );
        return userProfileService.updateProfile(authenticatedProfile, request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@AuthenticationPrincipal Users currentUser) {
        if (currentUser == null || currentUser.getUuid() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        userProfileService.deleteAccount(currentUser.getUuid());
    }
}
