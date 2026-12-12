package org.example.com619.com619controller.controller.dto.dto.recipe;

import org.example.com619.com619controller.dto.dto.recipe.RecipeTileDto;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeTileDtoTest {

    @Test
    void comparesPhotoContentsRatherThanArrayReferences() {
        RecipeTileDto first = recipeTile(new byte[]{1, 2, 3});
        RecipeTileDto samePhotoContents = recipeTile(new byte[]{1, 2, 3});
        RecipeTileDto differentPhotoContents = recipeTile(new byte[]{1, 2, 4});

        assertEquals(first, samePhotoContents);
        assertEquals(first.hashCode(), samePhotoContents.hashCode());
        assertNotEquals(first, differentPhotoContents);
    }

    @Test
    void summarizesPhotoInToStringWithoutPrintingTheImageBytes() {
        assertTrue(recipeTile(new byte[]{1, 2, 3}).toString().contains("photo=byte[3]"));
        assertTrue(recipeTile(null).toString().contains("photo=null"));
    }

    private RecipeTileDto recipeTile(byte[] photo) {
        return new RecipeTileDto(
                UUID.fromString("6d3e2be0-452d-4c8f-a835-45a4908eb77a"),
                "Sample recipe",
                "A sample description",
                UUID.fromString("cf13223b-6e5d-4dca-b519-6589d0c0ea7e"),
                photo,
                photo == null ? null : "image/png",
                4L,
                2L
        );
    }
}
