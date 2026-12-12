package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.user.UserProfileDto;
import org.example.com619.com619controller.dto.request.user.UpdateUserProfileRequest;

public interface UserProfileServiceInterface {

    UserProfileDto updateProfile(UserProfileDto authenticatedProfile, UpdateUserProfileRequest request);
}
