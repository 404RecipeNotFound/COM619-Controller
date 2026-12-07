package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.controller.dto.dto.recipe.RecipeTileDto;
import org.example.com619.com619controller.service.GuestRecipeTileServiceInterface;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/guest")
public class GuestController {

        /**
     * Retrieves a paginated batch of recipe tile summaries for lazy loading in Vue.
     *
     * @param page zero-based page index (defaults to {@code 0})
     * @param size number of recipe tiles per page (defaults to {@code 100})
     * @return a {@link Page} of {@link RecipeTileDto} items containing recipe metadata,
     *         author GUID, engagement counts, and tile image bytes
     */

    private final GuestRecipeTileServiceInterface guestRecipeTileService;

    public GuestController(GuestRecipeTileServiceInterface guestRecipeTileService) {
        this.guestRecipeTileService = guestRecipeTileService;
    }

    @GetMapping("/tiles")
    public Page<RecipeTileDto> getRecipeTiles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        if (page < 0 || size < 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Page must be non-negative and size must be positive"
                );
        }

        Pageable pageable = PageRequest.of(page, size);
        return guestRecipeTileService.getRecipeTiles(pageable);
    }
}
