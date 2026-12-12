package org.example.com619.com619controller.controllers;

import org.example.com619.com619controller.dto.dto.stats.UserStatsDto;
import org.example.com619.com619controller.service.UserStatsServiceInterface;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.ZoneId;
import java.util.UUID;

// The current user is read with expression = "uuid" because Users.id is the internal Long id.
@RestController
@RequestMapping("/recipe/me/stats")
@PreAuthorize("isAuthenticated()")
public class UserStatsController {

    private final UserStatsServiceInterface userStatsService;

    public UserStatsController(UserStatsServiceInterface userStatsService) {
        this.userStatsService = userStatsService;
    }

    /**
     * Returns the current user's stats, counting only their published, public recipes.
     *
     * @param days          how many days of daily likes to return, ending today (defaults to {@code 15})
     * @param timeZone      the user's time zone, e.g. {@code Europe/London} (the default)
     * @param currentUserId the authenticated user's UUID
     * @return totals, likes per day, and counts for each recipe
     */
    @GetMapping
    public UserStatsDto getUserStats(
            @RequestParam(defaultValue = "15") int days,
            @RequestParam(defaultValue = "Europe/London") ZoneId timeZone,
            @AuthenticationPrincipal(expression = "uuid") UUID currentUserId
    ) {
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return userStatsService.getUserStats(currentUserId, days, timeZone);
    }
}
