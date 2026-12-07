package org.example.com619.com619controller.service.impl.live;

import org.example.com619.com619controller.dto.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.RecipeCommentDto;
import org.example.com619.com619controller.dto.UpdateRecipeCommentRequest;
import org.example.com619.com619controller.service.RecipeCommentServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
public class RecipeCommentService implements RecipeCommentServiceInterface {

    // Inject your repositories here, for example:
    // private final RecipeRepository recipeRepository;
    // private final RecipeCommentRepository recipeCommentRepository;
    // private final UserRepository userRepository;

    @Override
    public List<RecipeCommentDto> getCommentsForRecipe(UUID recipeUuid, UUID currentUserId) {
        // 1. Load recipe by uuid -> 404 if not found
        // 2. If recipe is draft or non-public, verify currentUserId equals recipe author -> 403 if not
        // 3. Query recipe_comments by recipe_id, assemble top-level comments and replies, return DTOs
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }

    @Override
    @Transactional
    public RecipeCommentDto addComment(UUID recipeUuid, UUID currentUserId, CreateRecipeCommentRequest request) {
        // 1. Load recipe by uuid -> 404 if not found (and check visibility if draft/non-public)
        // 2. Load author user by currentUserId -> 404/401 if missing
        // 3. If request.parentCommentUuid() != null:
        //      load parent comment by uuid -> 404 if missing, 400 if parent.recipe.id != recipe.id
        // 4. Create entity with uuid = UUID.randomUUID(), recipe, createdByUser, parentComment (nullable),
        //    value = request.value().trim(), isPinned = false, createdAt = now, lastModified = now
        // 5. Save and return mapped RecipeCommentDto
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }

    @Override
    @Transactional
    public RecipeCommentDto updateComment(
            UUID recipeUuid,
            UUID commentUuid,
            UUID currentUserId,
            UpdateRecipeCommentRequest request
    ) {
        // 1. Load comment by commentUuid and verify its recipe uuid matches recipeUuid -> 404 if not found
        // 2. If request.value() != null:
        //      require currentUserId.equals(comment.getCreatedByUser().getUuid()) -> 403 otherwise
        //      update comment.setValue(request.value().trim())
        // 3. If request.isPinned() != null:
        //      require currentUserId.equals(comment.getRecipe().getCreatedByUser().getUuid()) -> 403 otherwise
        //      update comment.setPinned(request.isPinned())
        // 4. Update lastModified = Instant.now() and save
        // 5. Return updated RecipeCommentDto
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }

    @Override
    @Transactional
    public void deleteComment(UUID recipeUuid, UUID commentUuid, UUID currentUserId) {
        // 1. Load comment by commentUuid and verify its recipe uuid matches recipeUuid -> 404 if not found
        // 2. Check permission: allow if currentUserId equals comment author OR recipe author -> 403 otherwise
        // 3. Delete replies referencing this comment (or rely on DB cascade/cleanup), then delete comment
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }

    @Override
    @Transactional
    public RecipeCommentDto setCommentPinned(UUID recipeUuid, UUID commentUuid, UUID currentUserId, boolean pinned) {
        // 1. Load recipe by recipeUuid -> 404 if not found
        // 2. Verify currentUserId equals recipe author UUID -> 403 Forbidden if not the recipe author
        // 3. Load comment by commentUuid and verify it belongs to this recipe -> 404 if not found
        //
        // 4. When pinning (pinned == true):
        //    - Reject with 400 Bad Request if comment.getParentComment() != null (replies cannot be pinned)
        //    - Application-level rule (not enforced in DB): count pinned comments on this recipe
        //      (excluding this comment if already pinned). If count >= RecipeCommentPolicy.MAX_PINNED_COMMENTS_PER_RECIPE,
        //      throw ResponseStatusException(HttpStatus.CONFLICT, "Maximum pinned comments reached").
        //
        // 5. Update isPinned = pinned and lastModified = Instant.now(), save, and return RecipeCommentDto
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED);
    }
}