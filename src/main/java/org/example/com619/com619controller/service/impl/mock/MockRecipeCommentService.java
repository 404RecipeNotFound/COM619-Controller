package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.dto.recipe.RecipeCommentDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeCommentRequest;
import org.example.com619.com619controller.policy.RecipeCommentPolicy;
import org.example.com619.com619controller.service.RecipeCommentServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory comments for local development and tests, on the recipes in {@link MockRecipeService}.
 * Methods that change comments are synchronized so their checks and changes happen together.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockRecipeCommentService implements RecipeCommentServiceInterface {

    /** Internal representation of a stored comment in the in-memory service. */
    private record CommentRecord(
            UUID uuid,
            UUID recipeUuid,
            UUID authorUuid,
            String authorDisplayName,
            UUID parentCommentUuid,
            String value,
            boolean isPinned,
            Instant createdAt,
            Instant lastModified
    ) {
    }

    /** Sorts top-level comments with pinned and newer comments first. */
    private static final Comparator<CommentRecord> PINNED_THEN_NEWEST = Comparator
            .comparing(CommentRecord::isPinned)
            .thenComparing(CommentRecord::createdAt)
            .reversed();

    /** In-memory comments indexed by their UUID. */
    private final Map<UUID, CommentRecord> comments = new ConcurrentHashMap<>();
    /** Mock recipe service used to validate visibility and recipe ownership. */
    private final MockRecipeService recipeService;

    /**
     * Creates the comment service and loads its sample comments.
     *
     * @param recipeService in-memory recipe service used by comment operations
     */
    public MockRecipeCommentService(MockRecipeService recipeService) {
        this.recipeService = recipeService;
        seedTestData();
    }

    /** Loads the fixed sample top-level comment and reply into the in-memory store. */
    private void seedTestData() {
        UUID recipeUuid = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID topCommentUuid = UUID.fromString("44444444-4444-4444-4444-444444444444");
        UUID replyUuid = UUID.fromString("55555555-5555-5555-5555-555555555555");
        Instant baseTime = Instant.parse("2026-01-10T12:00:00Z");

        comments.put(topCommentUuid, new CommentRecord(
                topCommentUuid,
                recipeUuid,
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                "Samira Patel",
                null,
                "Made this last night. Toasting the spices for 30 seconds really woke up the flavour.",
                true,
                baseTime,
                baseTime
        ));
        comments.put(replyUuid, new CommentRecord(
                replyUuid,
                recipeUuid,
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "Alex Taylor",
                topCommentUuid,
                "Glad you liked it! Toasting before adding liquids makes a big difference.",
                false,
                baseTime.plusSeconds(900),
                baseTime.plusSeconds(900)
        ));
    }

    /** {@inheritDoc} */
    @Override
    public List<RecipeCommentDto> getCommentsForRecipe(UUID recipeUuid, UUID currentUserId) {
        requireVisible(recipeUuid, currentUserId);
        return comments.values().stream()
                .filter(comment -> comment.recipeUuid().equals(recipeUuid) && comment.parentCommentUuid() == null)
                .sorted(PINNED_THEN_NEWEST)
                .map(this::toDto)
                .toList();
    }

    /** {@inheritDoc} */
    @Override
    public synchronized RecipeCommentDto addComment(
            UUID recipeUuid,
            UUID currentUserId,
            CreateRecipeCommentRequest request
    ) {
        requireVisible(recipeUuid, currentUserId);
        if (request.parentCommentUuid() != null) {
            CommentRecord parent = comments.get(request.parentCommentUuid());
            if (parent == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent comment not found");
            }
            if (!parent.recipeUuid().equals(recipeUuid)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parent comment is on a different recipe");
            }
            RecipeCommentPolicy.validateCanReplyTo(parent.parentCommentUuid() != null);
        }

        Instant now = Instant.now();
        CommentRecord created = new CommentRecord(
                UUID.randomUUID(),
                recipeUuid,
                currentUserId,
                "Test User (" + currentUserId.toString().substring(0, 8) + ")",
                request.parentCommentUuid(),
                request.value().trim(),
                false,
                now,
                now
        );
        comments.put(created.uuid(), created);
        return toDto(created);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized RecipeCommentDto updateComment(
            UUID recipeUuid,
            UUID commentUuid,
            UUID currentUserId,
            UpdateRecipeCommentRequest request
    ) {
        UUID recipeAuthorUuid = recipeService.getAuthorUuid(recipeUuid);
        CommentRecord existing = findComment(recipeUuid, commentUuid);

        if (request.value() != null && !existing.authorUuid().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the comment author can edit its text");
        }
        if (request.isPinned() != null && !recipeAuthorUuid.equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the recipe author can pin comments");
        }
        if (Boolean.TRUE.equals(request.isPinned())) {
            long otherPinnedComments = comments.values().stream()
                    .filter(comment -> comment.recipeUuid().equals(recipeUuid) && comment.isPinned())
                    .filter(comment -> !comment.uuid().equals(commentUuid))
                    .count();
            RecipeCommentPolicy.validateCanPin(existing.parentCommentUuid() != null, otherPinnedComments);
        }

        CommentRecord updated = new CommentRecord(
                existing.uuid(),
                existing.recipeUuid(),
                existing.authorUuid(),
                existing.authorDisplayName(),
                existing.parentCommentUuid(),
                request.value() != null ? request.value().trim() : existing.value(),
                request.isPinned() != null ? request.isPinned() : existing.isPinned(),
                existing.createdAt(),
                Instant.now()
        );
        comments.put(commentUuid, updated);
        return toDto(updated);
    }

    /** {@inheritDoc} */
    @Override
    public synchronized void deleteComment(UUID recipeUuid, UUID commentUuid, UUID currentUserId) {
        UUID recipeAuthorUuid = recipeService.getAuthorUuid(recipeUuid);
        CommentRecord existing = findComment(recipeUuid, commentUuid);
        if (!existing.authorUuid().equals(currentUserId) && !recipeAuthorUuid.equals(currentUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only the comment author or recipe author can delete this comment");
        }
        comments.remove(commentUuid);
        comments.values().removeIf(comment -> commentUuid.equals(comment.parentCommentUuid()));
    }

    /**
     Lets {@link MockUserStatsService} count a recipe's comments, including replies.
     */
    long countComments(UUID recipeUuid) {
        return comments.values().stream().filter(comment -> comment.recipeUuid().equals(recipeUuid)).count();
    }

    /**
     * Ensures the current user can view the recipe containing the comments.
     *
     * @param recipeUuid unique identifier of the recipe
     * @param currentUserId unique identifier of the requesting user, or {@code null} for a guest
     */
    private void requireVisible(UUID recipeUuid, UUID currentUserId) {
        // Throws 404 or 403 if the user cannot see the recipe.
        recipeService.getRecipeByUuid(recipeUuid, currentUserId);
    }

    /**
     * Finds a comment belonging to the specified recipe.
     *
     * @param recipeUuid unique identifier of the recipe
     * @param commentUuid unique identifier of the comment
     * @return the matching stored comment
     * @throws ResponseStatusException with {@code 404 Not Found} if the comment does not exist
     */
    private CommentRecord findComment(UUID recipeUuid, UUID commentUuid) {
        CommentRecord comment = comments.get(commentUuid);
        if (comment == null || !comment.recipeUuid().equals(recipeUuid)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }
        return comment;
    }

    /**
     * Converts a stored comment and its replies into a response DTO.
     *
     * @param comment comment to convert
     * @return comment DTO including replies ordered from oldest to newest
     */
    private RecipeCommentDto toDto(CommentRecord comment) {
        List<RecipeCommentDto> replies = comments.values().stream()
                .filter(reply -> comment.uuid().equals(reply.parentCommentUuid()))
                .sorted(Comparator.comparing(CommentRecord::createdAt))
                .map(this::toDto)
                .toList();
        return new RecipeCommentDto(
                comment.uuid(),
                comment.recipeUuid(),
                comment.authorUuid(),
                comment.authorDisplayName(),
                comment.parentCommentUuid(),
                comment.value(),
                comment.isPinned(),
                comment.createdAt(),
                comment.lastModified(),
                replies
        );
    }
}
