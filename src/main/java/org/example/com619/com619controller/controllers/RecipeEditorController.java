package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.dto.recipe.RecipeDetailDto;
import org.example.com619.com619controller.dto.dto.recipe.RecipeSummaryDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeDraftRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeRequest;
import org.example.com619.com619controller.service.RecipeServiceInterface;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

// The current user is read with expression = "uuid" because Users.id is the internal Long id.
/** Handles authenticated recipe retrieval, editing, draft creation, and deletion. */
@RestController
@RequestMapping("/recipe")
@PreAuthorize("isAuthenticated()")
public class RecipeEditorController {

    /** Service that retrieves and updates recipe data. */
    private final RecipeServiceInterface recipeService;

    /**
     * Creates the controller with its recipe service.
     *
     * @param recipeService service for recipe operations
     */
    public RecipeEditorController(RecipeServiceInterface recipeService) {
        this.recipeService = recipeService;
    }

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
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return recipeService.getRecipeByUuid(uuid, currentUserId);
    }

    /**
     * Returns a page of the current user's own recipes for their "My recipes" list, newest first.
     * Unlike the guest feed, drafts and private recipes are included.
     *
     * @param page          zero-based page index (defaults to {@code 0})
     * @param size          number of recipes per page (defaults to {@code 100})
     * @param currentUserId the authenticated user's UUID
     * @return a page of {@link RecipeSummaryDto}
     */
    @GetMapping("/me")
    public Page<RecipeSummaryDto> getOwnRecipes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        if (page < 0 || size < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be positive"
            );
        }
        return recipeService.getOwnRecipes(currentUserId, PageRequest.of(page, size));
    }

    /**
     * Creates a new draft recipe ({@code isDraft = true}) so the user can edit everything
     * inside a single form and delete the draft if abandoned.
     *
     * @param request       optional initial title or description for the draft
     * @param currentUserId the authenticated author's UUID
     * @return the newly created {@link RecipeDetailDto} where {@code isDraft} is {@code true}
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeDetailDto createRecipeDraft(
            @RequestBody(required = false) CreateRecipeDraftRequest request,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return recipeService.createRecipeDraft(currentUserId, request);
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
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        return recipeService.updateRecipe(uuid, currentUserId, request);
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
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        requireAuthenticated(currentUserId);
        recipeService.deleteRecipe(uuid, currentUserId);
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
