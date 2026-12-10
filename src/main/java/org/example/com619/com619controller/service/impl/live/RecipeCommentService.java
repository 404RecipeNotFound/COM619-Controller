package org.example.com619.com619controller.service.impl.live;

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

    @Override
    public List<RecipeCommentDto> getCommentsForRecipe(UUID recipeUuid, UUID currentUserId) {
        Recipes recipe = recipesRepository.findByUuid(recipeUuid).orElseThrow(this::recipeNotFound);
        requireVisible(recipe, currentUserId);
        return toDtos(recipeCommentsRepository.findTopLevelComments(recipe), recipeUuid);
    }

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
        return toDto(comment, recipeUuid, List.of());
    }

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
    }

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

    private Recipes findRecipeForUpdate(UUID recipeUuid) {
        return recipesRepository.findByUuidForUpdate(recipeUuid).orElseThrow(this::recipeNotFound);
    }

    private RecipeComments findComment(Recipes recipe, UUID commentUuid) {
        return recipeCommentsRepository.findByUuidAndRecipe(commentUuid, recipe)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
    }

    private void requireVisible(Recipes recipe, UUID currentUserId) {
        boolean isRestricted = recipe.getIsDraft() || !recipe.getIsPublic();
        if (isRestricted && !isUser(recipe.getCreatedByUser(), currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Recipe is not accessible");
        }
    }

    private boolean isUser(Users user, UUID currentUserId) {
        return user.getUuid().equals(currentUserId);
    }

    private ResponseStatusException recipeNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
    }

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

    // Names are optional, so use whichever parts the author gave us.
    private static String displayName(Users author) {
        String name = Stream.of(author.getFirstName(), author.getSurname())
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(" "));
        return name.isEmpty() ? ANONYMOUS_AUTHOR : name;
    }

    // The database connection uses the server's time zone, so stored times are in that zone.
    private Instant toInstant(LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toInstant();
    }
}
