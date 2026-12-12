package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.policy.TestImages;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.example.com619.com619controller.dto.dto.recipe.RecipePhotoDto;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class MockRecipePhotoServiceTest {

    private static final UUID RECIPE = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID OTHER_RECIPE = UUID.fromString("66666666-6666-6666-6666-666666666666");
    private static final UUID AUTHOR = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID OTHER_USER = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final byte[] JPEG = TestImages.jpeg(4, 3);

    private final MockRecipeService recipeService = new MockRecipeService();
    private final MockRecipePhotoService service = new MockRecipePhotoService(recipeService);

    @Test
    void addedPhotosAppearOnTheRecipeInOrder() {
        RecipePhotoDto first = service.addPhoto(RECIPE, AUTHOR, JPEG);
        RecipePhotoDto second = service.addPhoto(RECIPE, AUTHOR, JPEG);

        assertThat(first.orderId()).isEqualTo(1);
        assertThat(second.orderId()).isEqualTo(2);
        assertThat(recipeService.getRecipeByUuid(RECIPE, OTHER_USER).photos()).containsExactly(first, second);
    }

    @Test
    void canAddAfterDeletingAnEarlierPhoto() {
        RecipePhotoDto first = service.addPhoto(RECIPE, AUTHOR, JPEG);
        RecipePhotoDto second = service.addPhoto(RECIPE, AUTHOR, JPEG);
        service.deletePhoto(RECIPE, first.uuid(), AUTHOR);
        RecipePhotoDto third = service.addPhoto(RECIPE, AUTHOR, JPEG);

        assertThat(third.orderId()).isEqualTo(3);
        assertThat(recipeService.getRecipeByUuid(RECIPE, AUTHOR).photos()).containsExactly(second, third);
    }

    @Test
    void rejectsEleventhPhotoAndInvalidFiles() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.addPhoto(RECIPE, AUTHOR, new byte[]{1, 2, 3}));
        for (int i = 0; i < 10; i++) {
            service.addPhoto(RECIPE, AUTHOR, JPEG);
        }
        assertStatus(HttpStatus.CONFLICT, () -> service.addPhoto(RECIPE, AUTHOR, JPEG));
    }

    @Test
    void onlyAuthorCanAddOrDelete() {
        UUID photo = service.addPhoto(RECIPE, AUTHOR, JPEG).uuid();

        assertStatus(HttpStatus.FORBIDDEN, () -> service.addPhoto(RECIPE, OTHER_USER, JPEG));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.deletePhoto(RECIPE, photo, OTHER_USER));
    }

    @Test
    void missingRecipeOrPhotoIsNotFound() {
        UUID photo = service.addPhoto(RECIPE, AUTHOR, JPEG).uuid();

        assertStatus(HttpStatus.NOT_FOUND, () -> service.addPhoto(UUID.randomUUID(), AUTHOR, JPEG));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deletePhoto(RECIPE, UUID.randomUUID(), AUTHOR));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deletePhoto(OTHER_RECIPE, photo, AUTHOR));
    }

    private static void assertStatus(HttpStatus expected, ThrowingCallable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
