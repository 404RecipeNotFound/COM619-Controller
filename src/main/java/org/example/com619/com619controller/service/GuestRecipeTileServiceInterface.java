package org.example.com619.com619controller.service;

import org.example.com619.com619controller.controller.dto.dto.recipe.RecipeTileDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GuestRecipeTileServiceInterface {

    Page<RecipeTileDto> getRecipeTiles(Pageable pageable);
}
