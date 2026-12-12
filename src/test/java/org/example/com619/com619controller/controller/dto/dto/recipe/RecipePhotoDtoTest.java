package org.example.com619.com619controller.controller.dto.dto.recipe;

import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class RecipePhotoDtoTest {

    private static final UUID UUID_1 = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final String PNG = "image/png";
    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 12, 11, 12, 0);

    private static RecipePhotoDto photo(byte[] data) {
        return new RecipePhotoDto(UUID_1, data, PNG, 1, CREATED);
    }

    @Test
    void photosWithTheSameImageBytesAreEqual() {
        RecipePhotoDto a = photo(new byte[]{1, 2, 3});
        RecipePhotoDto b = photo(new byte[]{1, 2, 3});

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void photoEqualsItself() {
        RecipePhotoDto a = photo(new byte[]{1});

        assertEquals(a, a);
    }

    static Stream<RecipePhotoDto> photosDifferingInOneField() {
        return Stream.of(
                photo(new byte[]{9}),
                new RecipePhotoDto(UUID.randomUUID(), new byte[]{1, 2, 3}, PNG, 1, CREATED),
                new RecipePhotoDto(UUID_1, new byte[]{1, 2, 3}, "image/jpeg", 1, CREATED),
                new RecipePhotoDto(UUID_1, new byte[]{1, 2, 3}, PNG, 2, CREATED),
                new RecipePhotoDto(UUID_1, new byte[]{1, 2, 3}, PNG, 1, CREATED.plusDays(1))
        );
    }

    @ParameterizedTest
    @MethodSource("photosDifferingInOneField")
    void photosThatDifferInAnyFieldAreNotEqual(RecipePhotoDto different) {
        RecipePhotoDto actual = photo(new byte[]{1, 2, 3});

        assertNotEquals(different, actual);
    }

    @Test
    void photoIsNotEqualToNullOrAnotherType() {
        RecipePhotoDto actual = photo(new byte[]{1, 2, 3});

        assertNotEquals(null, actual);
        assertNotEquals("not a photo", actual);
    }

    @Test
    void toStringShowsEveryFieldButOnlyTheImageSize() {
        String text = photo(new byte[]{1, 2}).toString();

        assertTrue(text.contains("uuid=" + UUID_1));
        assertTrue(text.contains("imageData=byte[2]"));
        assertTrue(text.contains("imageType=" + PNG));
        assertTrue(text.contains("orderId=1"));
        assertTrue(text.contains("createdAt=" + CREATED));
    }

    @Test
    void toStringHandlesMissingImageData() {
        assertTrue(photo(null).toString().contains("imageData=null"));
    }
}
