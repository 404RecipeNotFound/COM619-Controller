package org.example.com619.com619controller.dto.dto.stats;

import java.util.List;

/**
 * @param sharedRecipes       how many published, public recipes the user has
 * @param dailyLikes          one entry per day including days with no likes, oldest first and today last
 * @param likesPreviousPeriod total likes in the same number of days before {@code dailyLikes} starts
 * @param recipes             the user's published, public recipes, most liked first
 */
public record UserStatsDto(
        Integer sharedRecipes,
        Long totalLikes,
        Long totalFavourites,
        Long totalComments,
        List<DailyLikesDto> dailyLikes,
        Long likesPreviousPeriod,
        List<RecipeStatsDto> recipes
) {
}
