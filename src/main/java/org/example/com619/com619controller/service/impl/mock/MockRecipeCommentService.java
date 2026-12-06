package org.example.com619.com619controller.service.impl.mock;

import org.example.com619.com619controller.dto.CreateRecipeCommentRequest;
import org.example.com619.com619controller.dto.RecipeCommentDto;
import org.example.com619.com619controller.dto.UpdateRecipeCommentRequest;
import org.example.com619.com619controller.policy.RecipeCommentPolicy;
import org.example.com619.com619controller.service.RecipeCommentServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "true")
public class MockRecipeCommentService implements RecipeCommentServiceInterface {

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
    ) {}

    // Keyed by recipeUuid -> (commentUuid -> CommentRecord)
    private final Map<UUID, Map<UUID, CommentRecord>> commentsByRecipe = new ConcurrentHashMap<>();

    public MockRecipeCommentService() {
        seedTestComments();
    }

    private void seedTestComments() {
        UUID sampleRecipeUuid = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID authorUuid = UUID.fromString("22222222-2222-2222-2222-222222222222");
        UUID commenterUuid = UUID.fromString("33333333-3333-3333-3333-333333333333");

        UUID topCommentUuid = UUID.fromString("44444444-4444-4444-4444-444444444444");
        UUID replyUuid = UUID.fromString("55555555-5555-5555-5555-555555555555");

        Instant baseTime = Instant.parse("2026-01-10T12:00:00Z");

        Map<UUID, CommentRecord> recipeMap = commentsByRecipe.computeIfAbsent(
                sampleRecipeUuid,
                ignored -> new ConcurrentHashMap<>()
        );

        recipeMap.put(topCommentUuid, new CommentRecord(
                topCommentUuid,
                sampleRecipeUuid,
                commenterUuid,
                "Samira Patel",
                null,
                "Made this last night—toasting the spices for 30 seconds really woke up the flavour.",
                true,
                baseTime,
                baseTime
        ));

        recipeMap.put(replyUuid, new CommentRecord(
                replyUuid,
                sampleRecipeUuid,
                authorUuid,
                "Alex Taylor",
                topCommentUuid,
                "Glad you liked it! Toasting before adding liquids makes a big difference.",
                false,
                baseTime.plusSeconds(900),
                baseTime.plusSeconds(900)
        ));
    }

    @Override
    public List<RecipeCommentDto> getCommentsForRecipe(UUID recipeUuid, UUID currentUserId) {
        Map<UUID, CommentRecord> recipeComments = commentsByRecipe.computeIfAbsent(
                recipeUuid,
                ignored -> new ConcurrentHashMap<>()
        );

        Map<UUID, List<CommentRecord>> repliesByParent = new ConcurrentHashMap<>();
        List<CommentRecord> topLevel = new ArrayList<>();

        for (CommentRecord record : recipeComments.values()) {
            if (record.parentCommentUuid() == null) {
                topLevel.add(record);
            } else {
                repliesByParent
                        .computeIfAbsent(record.parentCommentUuid(), ignored -> new ArrayList<>())
                        .add(record);
            }
        }

        // Pinned comments first, then newest first
        topLevel.sort(Comparator
                .comparing(CommentRecord::isPinned).reversed()
                .thenComparing(CommentRecord::createdAt).reversed());

        return topLevel.stream()
                .map(parent -> toDto(parent, repliesByParent))
                .toList();
    }

    @Override
    public RecipeCommentDto addComment(UUID recipeUuid, UUID currentUserId, CreateRecipeCommentRequest request) {
        Map<UUID, CommentRecord> recipeComments = commentsByRecipe.computeIfAbsent(
                recipeUuid,
                ignored -> new ConcurrentHashMap<>()
        );

        if (request.parentCommentUuid() != null) {
            CommentRecord parent = recipeComments.get(request.parentCommentUuid());
            if (parent == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent comment not found on recipe");
            }
        }

        UUID newUuid = UUID.randomUUID();
        Instant now = Instant.now();
        CommentRecord created = new CommentRecord(
                newUuid,
                recipeUuid,
                currentUserId,
                "Test User (" + currentUserId.toString().substring(0, 8) + ")",
                request.parentCommentUuid(),
                request.value().trim(),
                false,
                now,
                now
        );

        recipeComments.put(newUuid, created);
        return new RecipeCommentDto(
                created.uuid(),
                created.recipeUuid(),
                created.authorUuid(),
                created.authorDisplayName(),
                created.parentCommentUuid(),
                created.value(),
                created.isPinned(),
                created.createdAt(),
                created.lastModified(),
                List.of()
        );
    }

    @Override
    public RecipeCommentDto updateComment(
            UUID recipeUuid,
            UUID commentUuid,
            UUID currentUserId,
            UpdateRecipeCommentRequest request
    ) {
        Map<UUID, CommentRecord> recipeComments = commentsByRecipe.get(recipeUuid);
        if (recipeComments == null || !recipeComments.containsKey(commentUuid)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }

        CommentRecord existing = recipeComments.get(commentUuid);

        if (request.value() != null && !currentUserId.equals(existing.authorUuid())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the comment author can edit comment text");
        }

        // In mock mode, allow pinning when requested; in real mode, verify recipe ownership
        String nextValue = request.value() != null ? request.value().trim() : existing.value();
        boolean nextPinned = request.isPinned() != null ? request.isPinned() : existing.isPinned();
        Instant now = Instant.now();

        CommentRecord updated = new CommentRecord(
                existing.uuid(),
                existing.recipeUuid(),
                existing.authorUuid(),
                existing.authorDisplayName(),
                existing.parentCommentUuid(),
                nextValue,
                nextPinned,
                existing.createdAt(),
                now
        );

        recipeComments.put(commentUuid, updated);
        return toDto(updated, groupReplies(recipeComments));
    }

    @Override
    public void deleteComment(UUID recipeUuid, UUID commentUuid, UUID currentUserId) {
        Map<UUID, CommentRecord> recipeComments = commentsByRecipe.get(recipeUuid);
        if (recipeComments == null || !recipeComments.containsKey(commentUuid)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }

        CommentRecord existing = recipeComments.get(commentUuid);
        if (!currentUserId.equals(existing.authorUuid())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed to delete this comment");
        }

        // Remove comment and any direct replies in mock store
        recipeComments.remove(commentUuid);
        recipeComments.values().removeIf(r -> commentUuid.equals(r.parentCommentUuid()));
    }

    private Map<UUID, List<CommentRecord>> groupReplies(Map<UUID, CommentRecord> recipeComments) {
        Map<UUID, List<CommentRecord>> map = new ConcurrentHashMap<>();
        for (CommentRecord record : recipeComments.values()) {
            if (record.parentCommentUuid() != null) {
                map.computeIfAbsent(record.parentCommentUuid(), ignored -> new ArrayList<>()).add(record);
            }
        }
        return map;
    }

    private RecipeCommentDto toDto(CommentRecord record, Map<UUID, List<CommentRecord>> repliesByParent) {
        List<RecipeCommentDto> replies = repliesByParent
                .getOrDefault(record.uuid(), List.of())
                .stream()
                .sorted(Comparator.comparing(CommentRecord::createdAt))
                .map(reply -> new RecipeCommentDto(
                        reply.uuid(),
                        reply.recipeUuid(),
                        reply.authorUuid(),
                        reply.authorDisplayName(),
                        reply.parentCommentUuid(),
                        reply.value(),
                        reply.isPinned(),
                        reply.createdAt(),
                        reply.lastModified(),
                        List.of()
                ))
                .toList();

        return new RecipeCommentDto(
                record.uuid(),
                record.recipeUuid(),
                record.authorUuid(),
                record.authorDisplayName(),
                record.parentCommentUuid(),
                record.value(),
                record.isPinned(),
                record.createdAt(),
                record.lastModified(),
                replies
        );
    }

    @Override
    public RecipeCommentDto setCommentPinned(UUID recipeUuid, UUID commentUuid, UUID currentUserId, boolean pinned) {
        Map<UUID, CommentRecord> recipeComments = commentsByRecipe.get(recipeUuid);
        if (recipeComments == null || !recipeComments.containsKey(commentUuid)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found");
        }

        CommentRecord existing = recipeComments.get(commentUuid);

        if (pinned) {
            if (existing.parentCommentUuid() != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Only top-level comments can be pinned"
                );
            }

            // Enforced in application logic (not in DB): cap pinned comments per recipe
            long currentPinnedCount = recipeComments.values().stream()
                    .filter(CommentRecord::isPinned)
                    .filter(c -> !c.uuid().equals(commentUuid))
                    .count();

            if (currentPinnedCount >= RecipeCommentPolicy.MAX_PINNED_COMMENTS_PER_RECIPE) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Maximum of " + RecipeCommentPolicy.MAX_PINNED_COMMENTS_PER_RECIPE + " pinned comments per recipe reached"
                );
            }
        }

        Instant now = Instant.now();
        CommentRecord updated = new CommentRecord(
                existing.uuid(),
                existing.recipeUuid(),
                existing.authorUuid(),
                existing.authorDisplayName(),
                existing.parentCommentUuid(),
                existing.value(),
                pinned,
                existing.createdAt(),
                now
        );

        recipeComments.put(commentUuid, updated);
        return toDto(updated, groupReplies(recipeComments));
    }
}