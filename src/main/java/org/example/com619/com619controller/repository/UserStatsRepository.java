package org.example.com619.com619controller.repository;

import org.example.com619.com619controller.dto.dto.stats.RecipeStatsDto;
import org.example.com619.com619controller.entity.RecipeReactions;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Read-only queries for stats. Drafts and private recipes are left out because nobody else can see them.
 */
public interface UserStatsRepository extends Repository<RecipeReactions, Long> {

    @Query("""
            select new org.example.com619.com619controller.dto.dto.stats.RecipeStatsDto(
                recipe.uuid,
                recipe.title,
                (select count(l) from RecipeReactions l
                    where l.recipe = recipe and lower(l.reaction.name) = 'like'),
                (select count(f) from RecipeReactions f
                    where f.recipe = recipe and lower(f.reaction.name) = 'favourite'),
                (select count(c) from RecipeComments c where c.recipe = recipe)
            )
            from Recipes recipe
            where recipe.createdByUser.uuid = :authorUuid
              and recipe.isPublic = true
              and recipe.isDraft = false
            """)
    List<RecipeStatsDto> findRecipeStats(UUID authorUuid);

    @Query("""
            select l.createdAt
            from RecipeReactions l
            where l.recipe.createdByUser.uuid = :authorUuid
              and l.recipe.isPublic = true
              and l.recipe.isDraft = false
              and lower(l.reaction.name) = 'like'
              and l.createdAt >= :from
            """)
    List<LocalDateTime> findLikeTimes(UUID authorUuid, LocalDateTime from);
}
