package org.example.com619.com619controller.service.impl.live;

import org.example.com619.com619controller.dto.dto.recipe.RecipeTileDto;
import org.example.com619.com619controller.repository.RecipeTileRepository;
import org.example.com619.com619controller.repository.RecipeTileRepository.ReactionCountProjection;
import org.example.com619.com619controller.repository.RecipeTileRepository.RecipePhotoProjection;
import org.example.com619.com619controller.repository.RecipeTileRepository.RecipeTileProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GuestRecipeTileServiceTest {

    private final RecipeTileRepository recipeTileRepository = mock(RecipeTileRepository.class);
    private final GuestRecipeTileService guestRecipeTileService =
            new GuestRecipeTileService(recipeTileRepository);

    @Test
    void mapsRecipePhotoAndReactionCountsAndDefaultsMissingData() {
        UUID recipeUuid = UUID.randomUUID();
        UUID recipeWithoutEngagementUuid = UUID.randomUUID();
        UUID authorUuid = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 2);
        Page<RecipeTileProjection> recipes = new PageImpl<>(
                List.of(
                        recipe(recipeUuid, "Pasta", "Fresh pasta", authorUuid),
                        recipe(recipeWithoutEngagementUuid, "Soup", null, authorUuid)
                ),
                pageable,
                2
        );
        byte[] photoBytes = {1, 2, 3};

        when(recipeTileRepository.findVisibleRecipes(pageable)).thenReturn(recipes);
        when(recipeTileRepository.findFirstPhotos(List.of(recipeUuid, recipeWithoutEngagementUuid)))
                .thenReturn(List.of(photo(recipeUuid, photoBytes)));
        when(recipeTileRepository.findReactionCounts(List.of(recipeUuid, recipeWithoutEngagementUuid)))
                .thenReturn(List.of(
                        reactionCount(recipeUuid, "like", 4L),
                        reactionCount(recipeUuid, "favourite", 2L)
                ));

        Page<RecipeTileDto> result = guestRecipeTileService.getRecipeTiles(pageable);

        assertEquals(2, result.getTotalElements());
        RecipeTileDto recipeWithEngagement = result.getContent().get(0);
        assertEquals(recipeUuid, recipeWithEngagement.uuid());
        assertEquals("Pasta", recipeWithEngagement.title());
        assertEquals("Fresh pasta", recipeWithEngagement.description());
        assertEquals(authorUuid, recipeWithEngagement.authorUuid());
        assertArrayEquals(photoBytes, recipeWithEngagement.photo());
        assertEquals("image/png", recipeWithEngagement.photoType());
        assertEquals(4L, recipeWithEngagement.likesCount());
        assertEquals(2L, recipeWithEngagement.favouritesCount());

        RecipeTileDto recipeWithoutEngagement = result.getContent().get(1);
        assertNull(recipeWithoutEngagement.photo());
        assertNull(recipeWithoutEngagement.photoType());
        assertEquals(0L, recipeWithoutEngagement.likesCount());
        assertEquals(0L, recipeWithoutEngagement.favouritesCount());
    }

    @Test
    void skipsPhotoAndReactionQueriesForAnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        when(recipeTileRepository.findVisibleRecipes(pageable))
                .thenReturn(Page.empty(pageable));

        Page<RecipeTileDto> result = guestRecipeTileService.getRecipeTiles(pageable);

        assertTrue(result.isEmpty());
        verify(recipeTileRepository, never()).findFirstPhotos(anyCollection());
        verify(recipeTileRepository, never()).findReactionCounts(anyCollection());
    }

    private RecipeTileProjection recipe(UUID uuid, String title, String description, UUID authorUuid) {
        return new RecipeTileProjection() {
            @Override
            public UUID getUuid() {
                return uuid;
            }

            @Override
            public String getTitle() {
                return title;
            }

            @Override
            public String getDescription() {
                return description;
            }

            @Override
            public UUID getAuthorUuid() {
                return authorUuid;
            }
        };
    }

    private RecipePhotoProjection photo(UUID recipeUuid, byte[] photoBytes) {
        return new RecipePhotoProjection() {
            @Override
            public UUID getRecipeUuid() {
                return recipeUuid;
            }

            @Override
            public byte[] getPhotoBytes() {
                return photoBytes;
            }

            @Override
            public String getPhotoType() {
                return "image/png";
            }
        };
    }

    private ReactionCountProjection reactionCount(UUID recipeUuid, String name, Long count) {
        return new ReactionCountProjection() {
            @Override
            public UUID getRecipeUuid() {
                return recipeUuid;
            }

            @Override
            public String getReactionName() {
                return name;
            }

            @Override
            public Long getReactionCount() {
                return count;
            }
        };
    }
}
