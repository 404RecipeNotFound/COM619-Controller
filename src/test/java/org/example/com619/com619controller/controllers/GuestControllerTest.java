package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.controller.dto.dto.recipe.RecipeTileDto;
import org.example.com619.com619controller.service.GuestRecipeTileServiceInterface;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuestControllerTest {

    private final RecordingGuestRecipeTileService guestRecipeTileService =
            new RecordingGuestRecipeTileService();
    private final GuestController guestController = new GuestController(guestRecipeTileService);

    @Test
    void forwardsRequestedPaginationParameters() {
        Page<RecipeTileDto> result = guestController.getRecipeTiles(2, 15);

        assertTrue(result.isEmpty());
        assertEquals(PageRequest.of(2, 15), guestRecipeTileService.requestedPageable);
    }

    @Test
    void rejectsNegativePage() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> guestController.getRecipeTiles(-1, 10)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertNull(guestRecipeTileService.requestedPageable);
    }

    @Test
    void rejectsNonPositiveSize() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> guestController.getRecipeTiles(0, 0)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertNull(guestRecipeTileService.requestedPageable);
    }

    private static class RecordingGuestRecipeTileService implements GuestRecipeTileServiceInterface {

        private Pageable requestedPageable;

        @Override
        public Page<RecipeTileDto> getRecipeTiles(Pageable pageable) {
            requestedPageable = pageable;
            return Page.empty(pageable);
        }
    }
}
