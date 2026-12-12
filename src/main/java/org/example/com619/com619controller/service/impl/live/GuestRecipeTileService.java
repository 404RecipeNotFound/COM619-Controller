package org.example.com619.com619controller.service.impl.live;

import org.example.com619.com619controller.dto.dto.recipe.RecipeTileDto;
import org.example.com619.com619controller.repository.RecipeTileRepository;
import org.example.com619.com619controller.service.GuestRecipeTileServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Database-backed service for paginated public recipe tiles. */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
public class GuestRecipeTileService implements GuestRecipeTileServiceInterface {

    /** Repository that queries visible recipes and their tile data. */
    private final RecipeTileRepository recipeTileRepository;

    /**
     * Creates the service with the repository used for recipe tile queries.
     *
     * @param recipeTileRepository repository for visible recipe tile data
     */
    public GuestRecipeTileService(RecipeTileRepository recipeTileRepository) {
        this.recipeTileRepository = recipeTileRepository;
    }

    /** {@inheritDoc} */
    @Override
    public Page<RecipeTileDto> getRecipeTiles(Pageable pageable) {
        Page<RecipeTileRepository.RecipeTileProjection> recipes =
                recipeTileRepository.findVisibleRecipes(pageable);
        List<UUID> recipeUuids = recipes.getContent().stream()
                .map(RecipeTileRepository.RecipeTileProjection::getUuid)
                .toList();

        Map<UUID, RecipeTileRepository.RecipePhotoProjection> photosByRecipe = new HashMap<>();
        Map<UUID, ReactionCounts> reactionsByRecipe = new HashMap<>();
        // Fetch related data in batches for this page instead of querying once per recipe.
        if (!recipeUuids.isEmpty()) {
            for (RecipeTileRepository.RecipePhotoProjection photo :
                    recipeTileRepository.findFirstPhotos(recipeUuids)) {
                photosByRecipe.put(photo.getRecipeUuid(), photo);
            }

            for (RecipeTileRepository.ReactionCountProjection reaction :
                    recipeTileRepository.findReactionCounts(recipeUuids)) {
                ReactionCounts current = reactionsByRecipe.getOrDefault(
                        reaction.getRecipeUuid(),
                        new ReactionCounts(0L, 0L)
                );
                if ("like".equals(reaction.getReactionName())) {
                    current = new ReactionCounts(reaction.getReactionCount(), current.favouritesCount());
                } else if ("favourite".equals(reaction.getReactionName())) {
                    current = new ReactionCounts(current.likesCount(), reaction.getReactionCount());
                }
                reactionsByRecipe.put(reaction.getRecipeUuid(), current);
            }
        }

        return recipes.map(recipe -> {
            // Recipes without reaction rows still need explicit zero counts in the tile DTO.
            ReactionCounts counts = reactionsByRecipe.getOrDefault(
                    recipe.getUuid(),
                    new ReactionCounts(0L, 0L)
            );
            RecipeTileRepository.RecipePhotoProjection photo = photosByRecipe.get(recipe.getUuid());
            return new RecipeTileDto(
                    recipe.getUuid(),
                    recipe.getTitle(),
                    recipe.getDescription(),
                    recipe.getAuthorUuid(),
                    photo == null ? null : photo.getPhotoBytes(),
                    photo == null ? null : photo.getPhotoType(),
                    counts.likesCount(),
                    counts.favouritesCount()
            );
        });
    }

    /** Reaction totals used to populate a recipe tile.
     *
     * @param likesCount number of like reactions
     * @param favouritesCount number of favourite reactions
     */
    private record ReactionCounts(Long likesCount, Long favouritesCount) {
    }
}
