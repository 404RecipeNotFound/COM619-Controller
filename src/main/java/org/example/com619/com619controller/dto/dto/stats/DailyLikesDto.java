package org.example.com619.com619controller.dto.dto.stats;

import java.time.LocalDate;

public record DailyLikesDto(
        LocalDate date,
        Long likes
) {
}
