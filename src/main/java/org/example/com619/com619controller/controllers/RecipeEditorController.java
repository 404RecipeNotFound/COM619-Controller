package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.RecipeDetailDto;
import org.example.com619.com619controller.dto.UpdateRecipeRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/recipe")
@PreAuthorize("isAuthenticated()")
public class RecipeEditorController {

    /**
     * Retrieves full recipe details by recipe UUID, including ingredients, photos, and steps.
     * Draft or non-public recipes are restricted to the recipe author.
     *
     * @param uuid          the UUID of the recipe to retrieve
     * @param currentUserId the authenticated user's UUID from Spring Security
     * @return the full {@link RecipeDetailDto} for the requested recipe
     */
    @GetMapping("/{uuid}")
    public RecipeDetailDto getRecipeByUuid(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // Replace with service/repository lookup by uuid:
        // Recipes recipe = recipeService.findEntityByUuid(uuid)
        //         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        //
        // UUID authorUuid = recipe.getCreatedByUser().getUuid();
        // boolean isRestricted = Boolean.TRUE.equals(recipe.getIsDraft()) || Boolean.FALSE.equals(recipe.getIsPublic());
        // if (isRestricted && !currentUserId.equals(authorUuid)) {
        //     throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Recipe is not accessible");
        // }
        //
        // return recipeService.toDetailDto(recipe);
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    /**
     * Creates a new draft recipe ({@code isDraft = true}) so the user can edit everything
     * inside a single form and delete the draft if abandoned.
     *
     * @param request       optional initial title or description for the draft
     * @param currentUserId the authenticated author's UUID
     * @return {@code 201 Created} with the newly created {@link RecipeDetailDto} where {@code isDraft} is {@code true}
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<RecipeDetailDto> createRecipeDraft(
            @RequestBody(required = false) CreateRecipeDraftRequest request,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // In your service:
        // - Set isDraft = true and isPublic = false initially
        // - Default blank/null title (e.g. "Untitled Recipe") if title column is NOT NULL
        // - Set createdByUser to currentUserId
        // - Return RecipeDetailDto with isDraft = true and empty steps/ingredients/photos lists
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }

    /**
     * Saves changes from the single recipe editor form, updating recipe fields,
     * creating/updating/removing steps and ingredients, and optionally publishing ({@code isDraft = false}).
     *
     * @param uuid          the UUID of the recipe to update
     * @param request       the full editor state including recipe fields, steps, and ingredients
     * @param currentUserId the authenticated user's UUID (must match the recipe author)
     * @return the updated {@link RecipeDetailDto}
     */
    @PutMapping("/{uuid}")
    public RecipeDetailDto updateRecipe(
            @PathVariable UUID uuid,
            @RequestBody UpdateRecipeRequest request,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // In your service:
        // - Load recipe by uuid (404 if not found)
        // - Verify recipe.getCreatedByUser().getUuid().equals(currentUserId) (403 if not author)
        // - Update recipe fields & isDraft / isPublic flags
        // - Reconcile steps & ingredients by UUID (insert new, update existing, remove deleted)
        // - custom rules:
        // 1. All non-draft recipes must have at least 1 step, 1 ingredient and the yield, prep time and cooking time populated
        // 2. The prep time and cooking time must be in sensible range (keep in mind this is in minutes)
        // - Return updated RecipeDetailDto
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }

    /**
     * Deletes an existing recipe or draft by UUID. Only the recipe author may delete it.
     *
     * @param uuid          the UUID of the recipe to delete
     * @param currentUserId the authenticated user's UUID (must match the recipe author)
     */
    @DeleteMapping("/{uuid}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecipeByUuid(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // In your service:
        // - Load recipe by uuid (404 if not found)
        // - Verify recipe.getCreatedByUser().getUuid().equals(currentUserId) (403 if not author)
        // - Delete child rows (steps, ingredients, photos) first or rely on DB/JPA cascade rules
        // - Delete the recipe entity
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }
}