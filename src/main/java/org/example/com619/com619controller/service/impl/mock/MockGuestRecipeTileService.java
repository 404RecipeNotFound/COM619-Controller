package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.dto.recipe.RecipeTileDto;
import org.example.com619.com619controller.service.GuestRecipeTileServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/** In-memory recipe tile provider for local development and tests. */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockGuestRecipeTileService implements GuestRecipeTileServiceInterface {

    /** Fixed sample tiles returned by the in-memory implementation. */
    private static final List<RecipeTileDto> RECIPE_TILES = List.of(
            new RecipeTileDto(
                    UUID.fromString("6d3e2be0-452d-4c8f-a835-45a4908eb77a"),
                    "Sample recipe",
                    "A sample public recipe tile.",
                    UUID.fromString("cf13223b-6e5d-4dca-b519-6589d0c0ea7e"),
                    null,
                    null,
                    0L,
                    0L
            )
    );

    /** {@inheritDoc} */
    @Override
    public Page<RecipeTileDto> getRecipeTiles(Pageable pageable) {
        if (pageable.getOffset() >= RECIPE_TILES.size()) {
            return new PageImpl<>(List.of(), pageable, RECIPE_TILES.size());
        }

        int start = Math.toIntExact(pageable.getOffset());
        int end = start + Math.min(pageable.getPageSize(), RECIPE_TILES.size() - start);
        return new PageImpl<>(RECIPE_TILES.subList(start, end), pageable, RECIPE_TILES.size());
    }
}
