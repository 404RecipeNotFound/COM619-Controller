package org.example.com619.com619controller.policy;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Comment rules shared by the mock and live services so both behave the same way.
 */
public final class RecipeCommentPolicy {

    // Application-level rule (not enforced by database constraints): a recipe can have at most
    // this many pinned comments at once.
    public static final int MAX_PINNED_COMMENTS_PER_RECIPE = 3;

    private RecipeCommentPolicy() {
    }

    /**
     * Replies are one level deep, so a reply cannot have replies of its own.
     *
     * @throws ResponseStatusException {@code 400 Bad Request} if the parent is a reply
     */
    public static void validateCanReplyTo(boolean parentIsReply) {
        if (parentIsReply) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only top-level comments can be replied to");
        }
    }

    /**
     * @param otherPinnedComments how many other comments on the recipe are pinned
     * @throws ResponseStatusException {@code 400 Bad Request} if the comment is a reply, or
     *                                 {@code 409 Conflict} if the recipe has no room for another pinned comment
     */
    public static void validateCanPin(boolean isReply, long otherPinnedComments) {
        if (isReply) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only top-level comments can be pinned");
        }
        if (otherPinnedComments >= MAX_PINNED_COMMENTS_PER_RECIPE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A recipe can have at most " + MAX_PINNED_COMMENTS_PER_RECIPE + " pinned comments");
        }
    }
}
