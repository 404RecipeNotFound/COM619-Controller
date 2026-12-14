package org.example.com619.com619controller.policy;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class UserProfilePolicyTest {

    @Test
    void trimsAndAcceptsInternationalNames() {
        assertThat(UserProfilePolicy.normalizeName("  Zoë 李  ", "firstName"))
                .isEqualTo("Zoë 李");
    }

    @Test
    void countsUnicodeCodePointsForDatabaseLengthLimit() {
        String supplementaryLetter = new String(Character.toChars(0x10400));
        String name = supplementaryLetter.repeat(UserProfilePolicy.MAX_NAME_LENGTH);

        assertThat(UserProfilePolicy.normalizeName(name, "firstName")).isEqualTo(name);
        assertInvalidName(name + supplementaryLetter);
    }

    @Test
    void rejectsEmojiCharactersAndSequences() {
        assertInvalidName("Ann😀");
        assertInvalidName("👨\u200D👩\u200D👧\u200D👦");
        assertInvalidName("1️⃣");
        assertInvalidName("#\uFE0F");
        assertInvalidName("#\u20E3");
    }

    @Test
    void rejectsBlankNullAndControlCharacters() {
        assertInvalidName(null);
        assertInvalidName(" \t ");
        assertInvalidName("Ann\nMarie");
    }

    private static void assertInvalidName(String name) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> UserProfilePolicy.normalizeName(name, "firstName"))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }
}
