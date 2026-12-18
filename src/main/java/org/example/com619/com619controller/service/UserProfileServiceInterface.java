package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.user.UserProfileDto;
import org.example.com619.com619controller.dto.request.user.UpdateUserProfileRequest;

import java.util.UUID;

public interface UserProfileServiceInterface {

    UserProfileDto updateProfile(UserProfileDto authenticatedProfile, UpdateUserProfileRequest request);

    /**
     * Permanently deletes the user's account along with their recipes, comments, likes and favourites.
     *
     * @param userUuid the signed-in user
     */
    void deleteAccount(UUID userUuid);
}
