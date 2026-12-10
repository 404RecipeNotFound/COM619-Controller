package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.dto.recipe.RecipeTileDto;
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

/** Exposes read-only endpoints for unauthenticated visitors. */
@RestController
@RequestMapping("/guest")
public class GuestController {

    /** Service that retrieves pages of public recipe tiles. */
    private final GuestRecipeTileServiceInterface guestRecipeTileService;

    /**
     * Creates the guest controller with its recipe tile service.
     *
     * @param guestRecipeTileService service that provides public recipe tiles
     */
    public GuestController(GuestRecipeTileServiceInterface guestRecipeTileService) {
        this.guestRecipeTileService = guestRecipeTileService;
    }

    /**
     * Returns a page of public recipe tiles for the unauthenticated guest feed.
     *
     * @param page zero-based page index (defaults to {@code 0})
     * @param size number of recipe tiles per page (defaults to {@code 100})
     * @return recipe metadata, author UUIDs, reaction counts, and photo bytes
     */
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
