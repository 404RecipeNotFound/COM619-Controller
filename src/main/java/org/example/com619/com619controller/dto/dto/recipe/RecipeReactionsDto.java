package org.example.com619.com619controller.dto.dto.recipe;

/**
 * @param isLiked      whether the current user likes the recipe
 * @param isFavourited whether the current user has the recipe as a favourite
 */
public record RecipeReactionsDto(
        Long likesCount,
        Long favouritesCount,
        Boolean isLiked,
        Boolean isFavourited
) {
}
