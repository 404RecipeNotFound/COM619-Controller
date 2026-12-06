package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.AccountDetailsDto;
import org.example.com619.com619controller.dto.UpdateAccountRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/account")
@PreAuthorize("isAuthenticated()")
public class AccountController {

    /**
     * Retrieves account details for the currently authenticated user, identified by UUID.
     *
     * @param currentUserId the authenticated user's UUID
     * @return the user's {@link AccountDetailsDto}
     */
    @GetMapping
    public AccountDetailsDto getAccountDetails(
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // Replace with service lookup by UUID:
        // return accountService.getAccountDetails(currentUserId);
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    /**
     * Updates permissible account name fields ({@code firstName} and {@code surname}) for the
     * authenticated user's UUID. Email cannot be changed here.
     *
     * @param request       permissible name fields submitted from the Vue form
     * @param currentUserId the authenticated user's UUID (always used as the user identifier)
     * @return the updated {@link AccountDetailsDto}
     */
    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public AccountDetailsDto updateAccountDetails(
            @RequestBody UpdateAccountRequest request,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // In your service:
        // - Load Users entity by currentUserId (never from request body/path)
        // - Update firstName and surname
        // - Leave email and profile picture untouched
        // - Return updated AccountDetailsDto
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }

    /**
     * Updates the authenticated user's profile picture from a separate {@code multipart/form-data}
     * request, always keyed by {@code currentUserId}.
     *
     * @param profilePicture uploaded profile picture file from the user's computer
     * @param currentUserId  the authenticated user's UUID (always used as the user identifier)
     * @return the updated {@link AccountDetailsDto}
     */
    @PutMapping(value = "/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AccountDetailsDto updateProfilePicture(
            @RequestPart("profilePicture") MultipartFile profilePicture,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (profilePicture == null || profilePicture.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile picture file is required");
        }

        // In your service:
        // - Load Users entity by currentUserId
        // - Read/validate/store profilePicture bytes in your service layer
        // - Return updated AccountDetailsDto
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }
}