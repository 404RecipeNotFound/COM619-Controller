package org.example.com619.com619controller.policy;

import org.example.com619.com619controller.dto.dto.stats.DailyLikesDto;
import org.example.com619.com619controller.dto.dto.stats.RecipeStatsDto;
import org.example.com619.com619controller.dto.dto.stats.UserStatsDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class UserStatsPolicyTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 2);

    @Test
    void splitsLikesIntoDaysAndPreviousPeriod() {
        List<LocalDate> likeDates = List.of(
                TODAY,
                TODAY.minusDays(2), TODAY.minusDays(2),
                TODAY.minusDays(3), TODAY.minusDays(5),
                TODAY.minusDays(6)
        );

        UserStatsDto stats = UserStatsPolicy.toStats(List.of(), likeDates, TODAY, 3);

        assertThat(stats.dailyLikes()).containsExactly(
                new DailyLikesDto(LocalDate.of(2026, 2, 28), 2L),
                new DailyLikesDto(LocalDate.of(2026, 3, 1), 0L),
                new DailyLikesDto(LocalDate.of(2026, 3, 2), 1L)
        );
        assertThat(stats.likesPreviousPeriod()).isEqualTo(2);
        assertThat(UserStatsPolicy.previousPeriodStart(TODAY, 3)).isEqualTo(TODAY.minusDays(5));
    }

    @Test
    void addsUpTotalsAndSortsByLikesThenTitle() {
        RecipeStatsDto soup = new RecipeStatsDto(UUID.randomUUID(), "soup", 2L, 1L, 4L);
        RecipeStatsDto toast = new RecipeStatsDto(UUID.randomUUID(), "Toast", 2L, 0L, 0L);
        RecipeStatsDto cake = new RecipeStatsDto(UUID.randomUUID(), "Cake", 7L, 3L, 1L);

        UserStatsDto stats = UserStatsPolicy.toStats(List.of(toast, soup, cake), List.of(), TODAY, 15);

        assertThat(stats.recipes()).containsExactly(cake, soup, toast);
        assertThat(stats.sharedRecipes()).isEqualTo(3);
        assertThat(stats.totalLikes()).isEqualTo(11);
        assertThat(stats.totalFavourites()).isEqualTo(4);
        assertThat(stats.totalComments()).isEqualTo(5);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 15, 365})
    void acceptsDaysInRange(int days) {
        assertThatCode(() -> UserStatsPolicy.validateDays(days)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 366})
    void rejectsDaysOutOfRange(int days) {
        assertThatExceptionOfType(ResponseStatusException.class)
                .isThrownBy(() -> UserStatsPolicy.validateDays(days))
                .satisfies(e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    }
}
