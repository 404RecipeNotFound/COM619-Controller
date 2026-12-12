package org.example.com619.com619controller.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The rows in the reactions table, which are seeded from {@code reactions.csv}.
 */
@Getter
@RequiredArgsConstructor
public enum ReactionType {
    LIKE("Like"),
    FAVOURITE("Favourite");

    private final String reactionName;
}
