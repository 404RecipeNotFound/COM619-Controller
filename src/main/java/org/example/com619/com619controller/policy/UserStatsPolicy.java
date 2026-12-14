package org.example.com619.com619controller.policy;

import org.example.com619.com619controller.dto.dto.stats.DailyLikesDto;
import org.example.com619.com619controller.dto.dto.stats.RecipeStatsDto;
import org.example.com619.com619controller.dto.dto.stats.UserStatsDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;

/**
 * Stats rules shared by the mock and live services so both behave the same way.
 */
public final class UserStatsPolicy {

    public static final int MAX_DAYS = 365;

    private static final Comparator<RecipeStatsDto> MOST_LIKED_THEN_TITLE = Comparator
            .comparing(RecipeStatsDto::likes, Comparator.reverseOrder())
            .thenComparing(RecipeStatsDto::title, String.CASE_INSENSITIVE_ORDER);

    private UserStatsPolicy() {
    }

    /**
     * @throws ResponseStatusException {@code 400 Bad Request} if the number of days is out of range
     */
    public static void validateDays(int days) {
        if (days < 1 || days > MAX_DAYS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Days must be between 1 and " + MAX_DAYS);
        }
    }

    /**
     * The first day of the previous period. Likes from before this are only needed for the totals.
     */
    public static LocalDate previousPeriodStart(LocalDate today, int days) {
        return periodStart(today, days).minusDays(days);
    }

    /**
     * @param recipes   the user's published, public recipes in any order
     * @param likeDates the date of each like on those recipes, from {@link #previousPeriodStart} onwards
     */
    public static UserStatsDto toStats(
            List<RecipeStatsDto> recipes,
            List<LocalDate> likeDates,
            LocalDate today,
            int days
    ) {
        LocalDate start = periodStart(today, days);
        LocalDate previousStart = previousPeriodStart(today, days);
        Map<LocalDate, Long> likesByDate = likeDates.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        return new UserStatsDto(
                recipes.size(),
                sum(recipes, RecipeStatsDto::likes),
                sum(recipes, RecipeStatsDto::favourites),
                sum(recipes, RecipeStatsDto::comments),
                start.datesUntil(today.plusDays(1))
                        .map(date -> new DailyLikesDto(date, likesByDate.getOrDefault(date, 0L)))
                        .toList(),
                previousStart.datesUntil(start)
                        .mapToLong(date -> likesByDate.getOrDefault(date, 0L))
                        .sum(),
                recipes.stream().sorted(MOST_LIKED_THEN_TITLE).toList()
        );
    }

    private static LocalDate periodStart(LocalDate today, int days) {
        return today.minusDays(days - 1L);
    }

    private static long sum(List<RecipeStatsDto> recipes, ToLongFunction<RecipeStatsDto> count) {
        return recipes.stream().mapToLong(count).sum();
    }
}
