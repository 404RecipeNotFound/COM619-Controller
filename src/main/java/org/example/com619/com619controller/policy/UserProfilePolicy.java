package org.example.com619.com619controller.policy;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class UserProfilePolicy {

    public static final int MAX_NAME_LENGTH = 255;

    private UserProfilePolicy() {
    }

    public static String normalizeName(String value, String fieldName) {
        if (value == null) {
            throw invalidName(fieldName, "is required");
        }

        if (value.codePoints().anyMatch(Character::isISOControl)) {
            throw invalidName(fieldName, "must not contain control characters");
        }
        if (value.codePoints().anyMatch(codePoint -> !isAllowedNameCharacter(codePoint))) {
            throw invalidName(
                    fieldName,
                    "must contain only letters, combining marks, spaces, and punctuation; emoji are not allowed");
        }

        String normalized = value.strip();
        if (normalized.isEmpty()) {
            throw invalidName(fieldName, "must not be blank");
        }

        if (normalized.codePointCount(0, normalized.length()) > MAX_NAME_LENGTH) {
            throw invalidName(fieldName, "must be at most " + MAX_NAME_LENGTH + " characters");
        }

        return normalized;
    }

    private static boolean isAllowedNameCharacter(int codePoint) {
        if (isVariationSelector(codePoint) || codePoint == 0x20E3) {
            return false;
        }

        int characterType = Character.getType(codePoint);
        return Character.isLetter(codePoint)
                || Character.isWhitespace(codePoint)
                || characterType == Character.NON_SPACING_MARK
                || characterType == Character.COMBINING_SPACING_MARK
                || characterType == Character.ENCLOSING_MARK
                || isPunctuation(characterType);
    }

    private static boolean isVariationSelector(int codePoint) {
        return codePoint >= 0xFE00 && codePoint <= 0xFE0F
                || codePoint >= 0xE0100 && codePoint <= 0xE01EF;
    }

    private static boolean isPunctuation(int characterType) {
        return characterType == Character.CONNECTOR_PUNCTUATION
                || characterType == Character.DASH_PUNCTUATION
                || characterType == Character.START_PUNCTUATION
                || characterType == Character.END_PUNCTUATION
                || characterType == Character.INITIAL_QUOTE_PUNCTUATION
                || characterType == Character.FINAL_QUOTE_PUNCTUATION
                || characterType == Character.OTHER_PUNCTUATION;
    }

    private static ResponseStatusException invalidName(String fieldName, String reason) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " " + reason);
    }
}
