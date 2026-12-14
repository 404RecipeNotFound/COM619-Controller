package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.dto.recipe.RecipeCommentDto;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeCommentRequest;
import org.example.com619.com619controller.service.RecipeCommentServiceInterface;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

// The current user is read with expression = "uuid" because Users.id is the internal Long id.
/** Handles authenticated requests to read and manage recipe comments. */
@RestController
@RequestMapping("/recipe/{recipeUuid}/comments")
@PreAuthorize("isAuthenticated()")
public class RecipeCommentController {

    /** Service that applies comment rules and performs comment operations. */
    private final RecipeCommentServiceInterface recipeCommentService;

    /**
     * Creates the controller with the recipe comment service.
     *
     * @param recipeCommentService service for retrieving and managing comments
     */
    public RecipeCommentController(RecipeCommentServiceInterface recipeCommentService) {
        this.recipeCommentService = recipeCommentService;
    }

    /**
     * Retrieves comments (and nested/threaded replies) for a recipe identified by UUID.
     *
     * @param recipeUuid    the UUID of the target recipe
     * @param currentUserId the authenticated user's UUID from Spring Security
     * @return list of {@link RecipeCommentDto} items for the recipe
     */
    @GetMapping
    public List<RecipeCommentDto> getCommentsForRecipe(
            @PathVariable UUID recipeUuid,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return recipeCommentService.getCommentsForRecipe(recipeUuid, currentUserId);
    }

    /**
     * Adds a new top-level comment or threaded reply ({@code parentCommentUuid}) to a recipe.
     *
     * @param recipeUuid    the UUID of the recipe receiving the comment
     * @param request       comment content and optional parent comment UUID
     * @param currentUserId the authenticated author's UUID
     * @return the created {@link RecipeCommentDto}
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeCommentDto addComment(
            @PathVariable UUID recipeUuid,
            @RequestBody CreateRecipeCommentRequest request,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        if (request == null || request.value() == null || request.value().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment value is required");
        }
        return recipeCommentService.addComment(recipeUuid, currentUserId, request);
    }

    /**
     * Updates comment text (by comment author) and/or {@code isPinned} status (by recipe author).
     *
     * @param recipeUuid    the UUID of the parent recipe
     * @param commentUuid   the UUID of the comment to update
     * @param request       updated comment text and/or pin state
     * @param currentUserId the authenticated user's UUID
     * @return the updated {@link RecipeCommentDto}
     */
    @PatchMapping("/{commentUuid}")
    public RecipeCommentDto updateComment(
            @PathVariable UUID recipeUuid,
            @PathVariable UUID commentUuid,
            @RequestBody UpdateRecipeCommentRequest request,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        if (request == null || (request.value() == null && request.isPinned() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nothing to update");
        }
        if (request.value() != null && request.value().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment value cannot be blank");
        }
        return recipeCommentService.updateComment(recipeUuid, commentUuid, currentUserId, request);
    }

    /**
     * Deletes a comment by UUID. Allowed for the comment author or the recipe author.
     *
     * @param recipeUuid    the UUID of the parent recipe
     * @param commentUuid   the UUID of the comment to delete
     * @param currentUserId the authenticated user's UUID
     */
    @DeleteMapping("/{commentUuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable UUID recipeUuid,
            @PathVariable UUID commentUuid,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        recipeCommentService.deleteComment(recipeUuid, commentUuid, currentUserId);
    }

    /**
     * Rejects a request when the authenticated user's UUID is unavailable.
     *
     * @param currentUserId UUID resolved from the authenticated principal
     * @throws ResponseStatusException with {@code 401 Unauthorized} if the UUID is {@code null}
     */
    private void requireAuthenticated(UUID currentUserId) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
