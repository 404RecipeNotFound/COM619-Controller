package org.example.com619.com619controller.service.impl.live;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.example.com619.com619controller.dto.dto.recipe.RecipeCommentDto;
import org.example.com619.com619controller.dto.request.recipe.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.request.recipe.UpdateRecipeCommentRequest;
import org.example.com619.com619controller.entity.RecipeComments;
import org.example.com619.com619controller.entity.Recipes;
import org.example.com619.com619controller.entity.Users;
import org.example.com619.com619controller.policy.RecipeCommentPolicy;
import org.example.com619.com619controller.repository.RecipeCommentsRepository;
import org.example.com619.com619controller.repository.RecipesRepository;
import org.example.com619.com619controller.service.RecipeCommentServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Database-backed recipe comments.
 *
 * <p>Every change locks the recipe until it finishes. This stops two changes at the same time from
 * going over the pin limit, or adding a reply to a comment that is being deleted.
 */
@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RecipeCommentService implements RecipeCommentServiceInterface {

    static final String ANONYMOUS_AUTHOR = "Anonymous";

    private final RecipesRepository recipesRepository;
    private final RecipeCommentsRepository recipeCommentsRepository;
    private final EntityManager entityManager;
    private final MeterRegistry meterRegistry;

    /** {@inheritDoc} */
    @Override
    public List<RecipeCommentDto> getCommentsForRecipe(UUID recipeUuid, UUID currentUserId) {
        Recipes recipe = recipesRepository.findByUuid(recipeUuid).orElseThrow(this::recipeNotFound);
        requireVisible(recipe, currentUserId);
        return toDtos(recipeCommentsRepository.findTopLevelComments(recipe), recipeUuid);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public RecipeCommentDto addComment(UUID recipeUuid, UUID currentUserId, CreateRecipeCommentRequest request) {
        Recipes recipe = findRecipeForUpdate(recipeUuid);
        requireVisible(recipe, currentUserId);
        Users author = recipesRepository.findAuthorByUuid(currentUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        RecipeComments comment = new RecipeComments();
        comment.setRecipe(recipe);
        comment.setCreatedByUser(author);
        comment.setParentComment(findParent(recipe, request.parentCommentUuid()));
        comment.setValue(request.value().trim());
        recipeCommentsRepository.saveAndFlush(comment);

        // The database sets createdAt and lastModified, so read them back.
        entityManager.refresh(comment);
        RecipeCommentDto createdComment = toDto(comment, recipeUuid, List.of());
        meterRegistry.counter("recipe.comment.created.count").increment();
        return createdComment;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public RecipeCommentDto updateComment(
            UUID recipeUuid,
            UUID commentUuid,
            UUID currentUserId,
            UpdateRecipeCommentRequest request
    ) {
        Recipes recipe = findRecipeForUpdate(recipeUuid);
        RecipeComments comment = findComment(recipe, commentUuid);

        if (request.value() != null && !isUser(comment.getCreatedByUser(), currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the comment author can edit its text");
        }
        if (request.isPinned() != null && !isUser(recipe.getCreatedByUser(), currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the recipe author can pin comments");
        }
        if (Boolean.TRUE.equals(request.isPinned())) {
            RecipeCommentPolicy.validateCanPin(
                    comment.getParentComment() != null,
                    recipeCommentsRepository.countOtherPinnedComments(recipe, comment));
        }

        if (request.value() != null) {
            comment.setValue(request.value().trim());
        }
        if (request.isPinned() != null) {
            comment.setIsPinned(request.isPinned());
        }
        comment.setLastModified(LocalDateTime.now(ZoneId.of("UTC")));
        return toDtos(List.of(comment), recipeUuid).getFirst();
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public void deleteComment(UUID recipeUuid, UUID commentUuid, UUID currentUserId) {
        Recipes recipe = findRecipeForUpdate(recipeUuid);
        RecipeComments comment = findComment(recipe, commentUuid);
        if (!isUser(comment.getCreatedByUser(), currentUserId) && !isUser(recipe.getCreatedByUser(), currentUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only the comment author or recipe author can delete this comment");
        }
        recipeCommentsRepository.deleteReplies(comment);
        recipeCommentsRepository.delete(comment);
        meterRegistry.counter("recipe.comment.delete.actions.count").increment();
    }

    /**
     * Finds and validates the parent comment for a reply.
     *
     * @param recipe recipe that the new comment belongs to
     * @param parentCommentUuid parent identifier, or {@code null} for a top-level comment
     * @return the parent comment, or {@code null} when no parent was requested
     */
    private RecipeComments findParent(Recipes recipe, UUID parentCommentUuid) {
        if (parentCommentUuid == null) {
            return null;
        }
        RecipeComments parent = recipeCommentsRepository.findByUuid(parentCommentUuid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent comment not found"));
        if (!parent.getRecipe().getId().equals(recipe.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parent comment is on a different recipe");
        }
        RecipeCommentPolicy.validateCanReplyTo(parent.getParentComment() != null);
        return parent;
    }

    /**
     * Loads a recipe while locking it for the current transaction.
     *
     * @param recipeUuid unique identifier of the recipe
     * @return the locked recipe
     * @throws ResponseStatusException with {@code 404 Not Found} if the recipe does not exist
     */
    private Recipes findRecipeForUpdate(UUID recipeUuid) {
        return recipesRepository.findByUuidForUpdate(recipeUuid).orElseThrow(this::recipeNotFound);
    }

    /**
     * Finds a comment belonging to the specified recipe.
     *
     * @param recipe recipe that must contain the comment
     * @param commentUuid unique identifier of the comment
     * @return the matching comment
     * @throws ResponseStatusException with {@code 404 Not Found} if the comment does not exist
     */
    private RecipeComments findComment(Recipes recipe, UUID commentUuid) {
        return recipeCommentsRepository.findByUuidAndRecipe(commentUuid, recipe)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
    }

    /**
     * Ensures the current user may view the recipe.
     *
     * @param recipe recipe whose visibility is checked
     * @param currentUserId unique identifier of the requesting user, or {@code null} for a guest
     * @throws ResponseStatusException with {@code 403 Forbidden} if the recipe is restricted
     */
    private void requireVisible(Recipes recipe, UUID currentUserId) {
        boolean isRestricted = recipe.getIsDraft() || !recipe.getIsPublic();
        if (isRestricted && !isUser(recipe.getCreatedByUser(), currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Recipe is not accessible");
        }
    }

    /**
     * Checks whether the supplied user has the given UUID.
     *
     * @param user user to compare
     * @param currentUserId UUID of the current user
     * @return {@code true} if the UUIDs match
     */
    private boolean isUser(Users user, UUID currentUserId) {
        return user.getUuid().equals(currentUserId);
    }

    /**
     * Creates the standard not-found exception for a missing recipe.
     *
     * @return a {@code 404 Not Found} response exception
     */
    private ResponseStatusException recipeNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
    }

    /**
     * Converts top-level comments and their replies into response DTOs.
     *
     * @param comments top-level comments to convert
     * @param recipeUuid identifier of the recipe containing the comments
     * @return converted comments with their replies
     */
    private List<RecipeCommentDto> toDtos(List<RecipeComments> comments, UUID recipeUuid) {
        Map<Long, List<RecipeCommentDto>> repliesByParentId = recipeCommentsRepository.findReplies(comments).stream()
                .collect(Collectors.groupingBy(
                        reply -> reply.getParentComment().getId(),
                        Collectors.mapping(reply -> toDto(reply, recipeUuid, List.of()), Collectors.toList())));
        return comments.stream()
                .map(comment -> toDto(
                        comment, recipeUuid, repliesByParentId.getOrDefault(comment.getId(), List.of())))
                .toList();
    }

    /**
     * Converts one comment into a response DTO.
     *
     * @param comment comment to convert
     * @param recipeUuid identifier of the recipe containing the comment
     * @param replies reply DTOs to include
     * @return converted comment DTO
     */
    private RecipeCommentDto toDto(RecipeComments comment, UUID recipeUuid, List<RecipeCommentDto> replies) {
        Users author = comment.getCreatedByUser();
        RecipeComments parent = comment.getParentComment();
        return new RecipeCommentDto(
                comment.getUuid(),
                recipeUuid,
                author.getUuid(),
                displayName(author),
                parent == null ? null : parent.getUuid(),
                comment.getValue(),
                comment.getIsPinned(),
                toInstant(comment.getCreatedAt()),
                toInstant(comment.getLastModified()),
                replies
        );
    }

    /**
     * Builds the author's display name from the available name parts.
     *
     * @param author comment author
     * @return the author's name, or {@link #ANONYMOUS_AUTHOR} if no name was provided
     */
    private static String displayName(Users author) {
        String name = Stream.of(author.getFirstName(), author.getSurname())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(" "));
        return name.isEmpty() ? ANONYMOUS_AUTHOR : name;
    }

    /**
     * Converts a database local date-time to an instant using the server's configured time zone.
     *
     * @param time local date-time read from the database
     * @return the corresponding instant
     */
    private Instant toInstant(LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toInstant();
    }
}
