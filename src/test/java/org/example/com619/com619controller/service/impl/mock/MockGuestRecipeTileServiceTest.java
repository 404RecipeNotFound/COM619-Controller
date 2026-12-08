package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.controller.dto.dto.recipe.RecipeTileDto;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MockGuestRecipeTileServiceTest {

    private final MockGuestRecipeTileService mockGuestRecipeTileService =
            new MockGuestRecipeTileService();

    @Test
    void returnsSeededTileOnFirstPage() {
        Page<RecipeTileDto> result =
                mockGuestRecipeTileService.getRecipeTiles(PageRequest.of(0, 1));

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertNull(result.getContent().get(0).photo());
        assertEquals(0L, result.getContent().get(0).likesCount());
        assertEquals(0L, result.getContent().get(0).favouritesCount());
    }

    @Test
    void returnsEmptyPageWhenOffsetIsPastSeededTiles() {
        Page<RecipeTileDto> result =
                mockGuestRecipeTileService.getRecipeTiles(PageRequest.of(1, 1));

        assertTrue(result.isEmpty());
        assertEquals(1, result.getTotalElements());
    }
}
