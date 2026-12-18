package org.example.com619.com619controller.service.impl.live;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityManager;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.example.com619.com619controller.dto.dto.recipe.RecipeCommentDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeCommentRequest;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.within;

/**
 * Runs against the real database. Every test is rolled back.
 */
@SpringBootTest
@Transactional
class RecipeCommentServiceTest {

    @Autowired
    private RecipeCommentService service;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private MeterRegistry meterRegistry;

    private Users recipeAuthorEntity;
    private UUID recipeAuthor;
    private UUID commenter;
    private UUID otherUser;
    private UUID recipe;

    @BeforeEach
    void setUp() {
        recipeAuthorEntity = persistUser("Alex", "Taylor");
        recipeAuthor = recipeAuthorEntity.getUuid();
        commenter = persistUser("Samira", "Patel").getUuid();
        otherUser = persistUser("Other", "User").getUuid();
        recipe = persistRecipe(false);
    }

    @Test
    void addsComment() {
        double commentsBefore = meterRegistry.counter("recipe.comment.created.count").count();
        RecipeCommentDto comment = add(commenter, " Lovely ", null);

        assertThat(meterRegistry.counter("recipe.comment.created.count").count()).isEqualTo(commentsBefore + 1);
        assertThat(comment.value()).isEqualTo("Lovely");
        assertThat(comment.recipeUuid()).isEqualTo(recipe);
        assertThat(comment.authorUuid()).isEqualTo(commenter);
        assertThat(comment.authorDisplayName()).isEqualTo("Samira Patel");
        assertThat(comment.isPinned()).isFalse();
        assertThat(comment.createdAt()).isCloseTo(Instant.now(), within(Duration.ofMinutes(1)));
        assertThat(comment.lastModified()).isEqualTo(comment.createdAt());
        assertThat(list()).containsExactly(comment);
    }

    @Test
    void namesAreOptionalForCommentAuthors() {
        UUID firstNameOnly = persistUser("Samira", null).getUuid();
        UUID nameless = persistUser(null, " ").getUuid();

        assertThat(add(firstNameOnly, "Hi", null).authorDisplayName()).isEqualTo("Samira");
        assertThat(add(nameless, "Hi", null).authorDisplayName())
                .isEqualTo(RecipeCommentService.ANONYMOUS_AUTHOR);
    }

    @Test
    void listsPinnedThenNewestWithRepliesOldestFirst() {
        UUID oldest = add(commenter, "Oldest", null).uuid();
        UUID middle = add(commenter, "Middle", null).uuid();
        UUID newest = add(commenter, "Newest", null).uuid();
        UUID firstReply = add(recipeAuthor, "First reply", oldest).uuid();
        UUID secondReply = add(otherUser, "Second reply", oldest).uuid();
        pin(oldest, recipeAuthor, true);

        List<RecipeCommentDto> comments = list();

        assertThat(comments).extracting(RecipeCommentDto::uuid).containsExactly(oldest, newest, middle);
        assertThat(comments.get(0).replies()).extracting(RecipeCommentDto::uuid)
                .containsExactly(firstReply, secondReply);
        assertThat(comments.get(0).replies()).extracting(RecipeCommentDto::parentCommentUuid).containsOnly(oldest);
    }

    @Test
    void checksRecipeVisibility() {
        UUID draft = persistRecipe(true);
        CreateRecipeCommentRequest request = new CreateRecipeCommentRequest("Hi", null);

        assertStatus(HttpStatus.FORBIDDEN, () -> service.getCommentsForRecipe(draft, otherUser));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.addComment(draft, otherUser, request));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.getCommentsForRecipe(UUID.randomUUID(), otherUser));
        assertThat(service.getCommentsForRecipe(draft, recipeAuthor)).isEmpty();
    }

    @Test
    void rejectsInvalidParents() {
        UUID comment = add(commenter, "Hi", null).uuid();
        UUID reply = add(commenter, "Reply", comment).uuid();
        UUID otherRecipe = persistRecipe(false);

        assertStatus(HttpStatus.NOT_FOUND, () -> add(otherUser, "Hi", UUID.randomUUID()));
        assertStatus(HttpStatus.BAD_REQUEST, () -> add(otherUser, "Hi", reply));
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.addComment(
                otherRecipe, otherUser, new CreateRecipeCommentRequest("Hi", comment)));
    }

    @Test
    void commentAuthorEditsTextAndLastModifiedIsSaved() {
        RecipeCommentDto comment = add(commenter, "Before", null);
        add(recipeAuthor, "Reply", comment.uuid());

        RecipeCommentDto edited = edit(comment.uuid(), commenter, " After ");

        assertThat(edited.value()).isEqualTo("After");
        assertThat(edited.replies()).hasSize(1);
        RecipeCommentDto saved = list().get(0);
        assertThat(saved.value()).isEqualTo("After");
        assertThat(saved.createdAt()).isEqualTo(comment.createdAt());
        assertThat(saved.lastModified()).isAfter(comment.lastModified());
        assertStatus(HttpStatus.FORBIDDEN, () -> edit(comment.uuid(), recipeAuthor, "Not mine"));
    }

    @Test
    void recipeAuthorPinsAtMostThreeTopLevelComments() {
        UUID first = add(commenter, "1", null).uuid();
        UUID second = add(commenter, "2", null).uuid();
        UUID third = add(commenter, "3", null).uuid();
        UUID fourth = add(commenter, "4", null).uuid();
        UUID reply = add(commenter, "Reply", first).uuid();

        assertStatus(HttpStatus.FORBIDDEN, () -> pin(first, commenter, true));
        assertStatus(HttpStatus.BAD_REQUEST, () -> pin(reply, recipeAuthor, true));
        pin(first, recipeAuthor, true);
        pin(second, recipeAuthor, true);
        pin(third, recipeAuthor, true);
        assertStatus(HttpStatus.CONFLICT, () -> pin(fourth, recipeAuthor, true));
        assertThat(pin(third, recipeAuthor, true).isPinned()).isTrue();
        pin(first, recipeAuthor, false);
        assertThat(pin(fourth, recipeAuthor, true).isPinned()).isTrue();
    }

    @Test
    void deletesCommentWithReplies() {
        UUID byCommenter = add(commenter, "1", null).uuid();
        UUID reply = add(otherUser, "Reply", byCommenter).uuid();
        UUID kept = add(commenter, "2", null).uuid();
        assertStatus(HttpStatus.FORBIDDEN, () -> service.deleteComment(recipe, byCommenter, otherUser));
        flushAndClear();
        double deletionsBefore = meterRegistry.counter("recipe.comment.delete.actions.count").count();

        service.deleteComment(recipe, byCommenter, commenter);

        assertThat(meterRegistry.counter("recipe.comment.delete.actions.count").count()).isEqualTo(deletionsBefore + 1);
        assertThat(list()).extracting(RecipeCommentDto::uuid).containsExactly(kept);
        assertStatus(HttpStatus.NOT_FOUND, () -> service.deleteComment(recipe, reply, recipeAuthor));
        service.deleteComment(recipe, kept, recipeAuthor);
        assertThat(meterRegistry.counter("recipe.comment.delete.actions.count").count()).isEqualTo(deletionsBefore + 2);
        assertThat(list()).isEmpty();
    }

    @Test
    void commentOnAnotherRecipeIsNotFound() {
        UUID comment = add(commenter, "Hi", null).uuid();
        UUID otherRecipe = persistRecipe(false);

        assertStatus(HttpStatus.NOT_FOUND, () -> service.deleteComment(otherRecipe, comment, commenter));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.updateComment(
                otherRecipe, comment, commenter, new UpdateRecipeCommentRequest("Edited", null)));
    }

    private RecipeCommentDto add(UUID user, String value, UUID parent) {
        return service.addComment(recipe, user, new CreateRecipeCommentRequest(value, parent));
    }

    private RecipeCommentDto edit(UUID comment, UUID user, String value) {
        return service.updateComment(recipe, comment, user, new UpdateRecipeCommentRequest(value, null));
    }

    private RecipeCommentDto pin(UUID comment, UUID user, boolean pinned) {
        return service.updateComment(recipe, comment, user, new UpdateRecipeCommentRequest(null, pinned));
    }

    private List<RecipeCommentDto> list() {
        flushAndClear();
        return service.getCommentsForRecipe(recipe, otherUser);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    private Users persistUser(String firstName, String surname) {
        Users user = new Users();
        user.setEmail(UUID.randomUUID() + "@example.com");
        user.setPassword("not-a-real-hash");
        user.setFirstName(firstName);
        user.setSurname(surname);
        entityManager.persist(user);
        return user;
    }

    private UUID persistRecipe(boolean isDraft) {
        Recipes entity = new Recipes();
        entity.setCreatedByUser(recipeAuthorEntity);
        entity.setTitle("Test recipe");
        entity.setIsDraft(isDraft);
        entityManager.persist(entity);
        return entity.getUuid();
    }

    private static void assertStatus(HttpStatus expected, ThrowingCallable call) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(call)
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(expected));
    }
}
