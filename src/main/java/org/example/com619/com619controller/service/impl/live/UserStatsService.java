package org.example.com619.com619controller.service.impl.live;

import org.example.com619.com619controller.dto.dto.stats.UserStatsDto;
import org.example.com619.com619controller.policy.UserStatsPolicy;
import org.example.com619.com619controller.repository.UserStatsRepository;
import org.example.com619.com619controller.service.UserStatsServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.test-data.enabled", havingValue = "false", matchIfMissing = true)
@Transactional(readOnly = true)
public class UserStatsService implements UserStatsServiceInterface {

    private final UserStatsRepository userStatsRepository;

    public UserStatsService(UserStatsRepository userStatsRepository) {
        this.userStatsRepository = userStatsRepository;
    }

    @Override
    public UserStatsDto getUserStats(UUID currentUserId, int days, ZoneId timeZone) {
        UserStatsPolicy.validateDays(days);
        LocalDate today = LocalDate.now(timeZone);

        // Database times have no time zone and are in the server's, so convert on the way in and out.
        ZoneId serverZone = ZoneId.systemDefault();
        LocalDateTime from = UserStatsPolicy.previousPeriodStart(today, days)
                .atStartOfDay(timeZone)
                .withZoneSameInstant(serverZone)
                .toLocalDateTime();
        List<LocalDate> likeDates = userStatsRepository.findLikeTimes(currentUserId, from).stream()
                .map(time -> time.atZone(serverZone).withZoneSameInstant(timeZone).toLocalDate())
                .toList();

        return UserStatsPolicy.toStats(userStatsRepository.findRecipeStats(currentUserId), likeDates, today, days);
    }
}
