package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.RecipeTileDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    @GetMapping("/tiles")
    public Page<RecipeTileDto> getRecipeTiles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        // Wire up your service/repository here to return a Page<RecipeTileDto>
        //ensure that all of the ones returned are not drafts and have been made public
        return Page.empty(pageable);
    }


}