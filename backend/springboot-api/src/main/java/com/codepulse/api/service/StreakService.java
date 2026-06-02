package com.codepulse.api.service;

import com.codepulse.api.entity.Streak;
import com.codepulse.api.entity.User;
import com.codepulse.api.entity.UserSettings;
import com.codepulse.api.repository.ActivityRepository;
import com.codepulse.api.repository.CodingSessionRepository;
import com.codepulse.api.repository.StreakRepository;
import com.codepulse.api.repository.UserSettingsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * StreakService — calculates and maintains the user's coding streak.
 *
 * A day is "active" if the user meets EITHER of their configured thresholds:
 *   1. Minimum coding minutes (default: 30)
 *   2. Minimum activity events (default: 10)
 *
 * Streak logic:
 *   - If last active date was yesterday → increment streak
 *   - If last active date was today    → no change (already counted)
 *   - Otherwise                        → reset streak to 1
 *
 * Best streak is never decreased — only updated when current exceeds it.
 */
@Service
public class StreakService {

    private static final Logger log = LoggerFactory.getLogger(StreakService.class);

    private final StreakRepository streakRepository;
    private final UserSettingsRepository settingsRepository;
    private final ActivityRepository activityRepository;
    private final CodingSessionRepository sessionRepository;

    public StreakService(StreakRepository streakRepository,
                         UserSettingsRepository settingsRepository,
                         ActivityRepository activityRepository,
                         CodingSessionRepository sessionRepository) {
        this.streakRepository  = streakRepository;
        this.settingsRepository = settingsRepository;
        this.activityRepository = activityRepository;
        this.sessionRepository  = sessionRepository;
    }

    /**
     * Called after every activity event. Checks if today is an active day
     * and updates the streak accordingly.
     */
    @Transactional
    public void refreshStreak(User user) {
        Streak streak = streakRepository.findByUserId(user.getId())
                .orElseGet(() -> Streak.builder().user(user).build());

        LocalDate today = LocalDate.now();

        // Don't recalculate if we already counted today
        if (today.equals(streak.getLastActiveDate())) {
            return;
        }

        // Check if today meets the activity threshold
        if (!isTodayActive(user)) {
            return;
        }

        // Update streak
        LocalDate lastActive = streak.getLastActiveDate();
        if (lastActive == null || lastActive.isBefore(today.minusDays(1))) {
            // Streak broken or first day
            streak.setCurrentStreak(1);
        } else if (lastActive.equals(today.minusDays(1))) {
            // Consecutive day
            streak.setCurrentStreak(streak.getCurrentStreak() + 1);
        }

        streak.setLastActiveDate(today);
        streak.setTotalActiveDays(streak.getTotalActiveDays() + 1);

        if (streak.getCurrentStreak() > streak.getBestStreak()) {
            streak.setBestStreak(streak.getCurrentStreak());
        }

        streakRepository.save(streak);
        log.debug("Streak updated for user={}: current={}, best={}",
                user.getEmail(), streak.getCurrentStreak(), streak.getBestStreak());
    }

    /**
     * Get the current streak data for a user (read-only).
     */
    public Streak getStreak(User user) {
        return streakRepository.findByUserId(user.getId())
                .orElseGet(() -> Streak.builder().user(user).build());
    }

    // ---- Private helpers ----

    private boolean isTodayActive(User user) {
        UserSettings settings = settingsRepository.findByUserId(user.getId())
                .orElseGet(() -> UserSettings.builder().user(user).build());

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay   = LocalDate.now().atTime(LocalTime.MAX);

        // Check event count threshold
        long todayEvents = activityRepository.countByUserIdAndDateRange(
                user.getId(), startOfDay, endOfDay);
        if (todayEvents >= settings.getMinDailyEvents()) {
            return true;
        }

        // Check coding minutes threshold
        int todayMinutes = sessionRepository.sumDurationByUserIdAndDateRange(
                user.getId(), startOfDay, endOfDay);
        return todayMinutes >= settings.getMinDailyMinutes();
    }
}
