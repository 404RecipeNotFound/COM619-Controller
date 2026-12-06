package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.RecipeDetailDto;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/recipe")
public class RecipeController {

    /**
     * Retrieves full recipe details by recipe UUID, including ingredients, photos, and steps.
     * Draft or non-public recipes are restricted to the recipe author.
     *
     * @param uuid        the UUID of the recipe to retrieve
     * @param currentUserId the authenticated user's UUID from Spring Security, or {@code null} if anonymous
     * @return the full {@link RecipeDetailDto} for the requested recipe
     */
    @GetMapping("/{uuid}")
    public RecipeDetailDto getRecipeByUuid(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal(expression = "id") UUID currentUserId
    ) {
        // Replace with service/repository lookup by uuid:
        // Recipes recipe = recipeService.findEntityByUuid(uuid)
        //         .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        //
        // UUID authorUuid = recipe.getCreatedByUser().getUuid();
        // boolean isRestricted = Boolean.TRUE.equals(recipe.getIsDraft()) || Boolean.FALSE.equals(recipe.getIsPublic());
        // if (isRestricted && (currentUserId == null || !currentUserId.equals(authorUuid))) {
        //     throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Recipe is not publicly accessible");
        // }
        //
        // return recipeService.toDetailDto(recipe);
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }


}