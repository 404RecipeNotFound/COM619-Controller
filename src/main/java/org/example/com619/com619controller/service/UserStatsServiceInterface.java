package org.example.com619.com619controller.service;

import org.example.com619.com619controller.dto.dto.stats.UserStatsDto;

import java.time.ZoneId;
import java.util.UUID;

public interface UserStatsServiceInterface {

    /**
     * Gets likes, favourites and comments on the user's published, public recipes.
     *
     * @param days     how many days of daily likes to include, ending today
     * @param timeZone decides when each day starts and ends
     */
    UserStatsDto getUserStats(UUID currentUserId, int days, ZoneId timeZone);
}
