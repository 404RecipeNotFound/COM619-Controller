package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.recipe.RecipeTileDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Provides paginated recipe tiles for visitors browsing public recipes. */
public interface GuestRecipeTileServiceInterface {

    /**
     * Retrieves a page of visible recipe tiles.
     *
     * @param pageable page number, size, and sort details
     * @return page of public recipe summaries
     */
    Page<RecipeTileDto> getRecipeTiles(Pageable pageable);
}
