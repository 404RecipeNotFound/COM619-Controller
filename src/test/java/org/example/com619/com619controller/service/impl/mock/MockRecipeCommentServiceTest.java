package org.example.com619.com619controller.service.impl.mock;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.example.com619.com619controller.dto.dto.recipe.RecipeCommentDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeCommentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class MockRecipeCommentServiceTest {

    private static final UUID RECIPE = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DRAFT = UUID.fromString("66666666-6666-6666-6666-666666666666");
    private static final UUID RECIPE_AUTHOR = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID COMMENTER = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID OTHER_USER = UUID.fromString("99999999-9999-9999-9999-999999999999");
    private static final UUID PINNED_COMMENT = UUID.fromString("44444444-4444-4444-4444-444444444444");
    private static final UUID REPLY = UUID.fromString("55555555-5555-5555-5555-555555555555");

    private final MockRecipeCommentService service = new MockRecipeCommentService(new MockRecipeService());

    @Test
    void listsPinnedCommentsFirstWithTheirReplies() {
        UUID newer = add(OTHER_USER, "Newer", null).uuid();

        List<RecipeCommentDto> comments = service.getCommentsForRecipe(RECIPE, OTHER_USER);

        assertThat(comments).extracting(RecipeCommentDto::uuid).containsExactly(PINNED_COMMENT, newer);
        assertThat(comments.get(0).replies()).extracting(RecipeCommentDto::uuid).containsExactly(REPLY);
    }

    @Test
    void checksRecipeVisibility() {
        CreateRecipeCommentRequest request = new CreateRecipeCommentRequest("Hi", null);

        assertStatus(HttpStatus.FORBIDDEN, () -> service.getCommentsForRecipe(DRAFT, OTHER_USER));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.addComment(DRAFT, OTHER_USER, request));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.getCommentsForRecipe(UUID.randomUUID(), OTHER_USER));
        assertThat(service.getCommentsForRecipe(DRAFT, RECIPE_AUTHOR)).isEmpty();
    }

    @Test
    void rejectsInvalidParents() {
        assertStatus(HttpStatus.NOT_FOUND, () -> add(OTHER_USER, "Hi", UUID.randomUUID()));
        assertStatus(HttpStatus.BAD_REQUEST, () -> add(OTHER_USER, "Hi", REPLY));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.addComment(
                DRAFT, RECIPE_AUTHOR, new CreateRecipeCommentRequest("Hi", PINNED_COMMENT)));
    }

    @Test
    void onlyCommentAuthorCanEditText() {
        assertThat(edit(PINNED_COMMENT, COMMENTER, " Edited ").value()).isEqualTo("Edited");
        assertStatus(HttpStatus.FORBIDDEN, () -> edit(PINNED_COMMENT, RECIPE_AUTHOR, "Edited"));
    }

    @Test
    void onlyRecipeAuthorCanPin() {
        assertThat(pin(PINNED_COMMENT, RECIPE_AUTHOR, false).isPinned()).isFalse();
        assertStatus(HttpStatus.FORBIDDEN, () -> pin(PINNED_COMMENT, COMMENTER, true));
    }

    @Test
    void pinsAtMostThreeTopLevelComments() {
        pin(add(OTHER_USER, "Second", null).uuid(), RECIPE_AUTHOR, true);
        UUID third = add(OTHER_USER, "Third", null).uuid();
        pin(third, RECIPE_AUTHOR, true);
        UUID fourth = add(OTHER_USER, "Fourth", null).uuid();

        assertStatus(HttpStatus.CONFLICT, () -> pin(fourth, RECIPE_AUTHOR, true));
        assertThat(pin(third, RECIPE_AUTHOR, true).isPinned()).isTrue();
        assertStatus(HttpStatus.BAD_REQUEST, () -> pin(REPLY, RECIPE_AUTHOR, true));
    }

    @Test
    void recipeAuthorCanDeleteCommentAndItsReplies() {
        assertStatus(HttpStatus.FORBIDDEN, () -> service.deleteComment(RECIPE, PINNED_COMMENT, OTHER_USER));

        service.deleteComment(RECIPE, PINNED_COMMENT, RECIPE_AUTHOR);

        assertThat(service.getCommentsForRecipe(RECIPE, RECIPE_AUTHOR)).isEmpty();
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deleteComment(RECIPE, REPLY, RECIPE_AUTHOR));
    }

    private RecipeCommentDto add(UUID user, String value, UUID parent) {
        return service.addComment(RECIPE, user, new CreateRecipeCommentRequest(value, parent));
    }

    private RecipeCommentDto edit(UUID comment, UUID user, String value) {
        return service.updateComment(RECIPE, comment, user, new UpdateRecipeCommentRequest(value, null));
    }

    private RecipeCommentDto pin(UUID comment, UUID user, boolean pinned) {
        return service.updateComment(RECIPE, comment, user, new UpdateRecipeCommentRequest(null, pinned));
    }

    private static void assertStatus(HttpStatus expected, ThrowingCallable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
