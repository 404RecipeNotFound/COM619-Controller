package org.example.com619.com619controller.policy;

public final class RecipeCommentPolicy {

    // Application-level rule (not enforced by database constraints): a recipe can have at most
    // this many pinned comments at once. Shared across mock and real services so both stay in sync.
    public static final int MAX_PINNED_COMMENTS_PER_RECIPE = 3;

    private RecipeCommentPolicy() {
    }
}