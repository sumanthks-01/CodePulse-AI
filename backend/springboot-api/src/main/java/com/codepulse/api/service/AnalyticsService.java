package com.codepulse.api.service;

import com.codepulse.api.dto.analytics.AnalyticsDto;
import com.codepulse.api.dto.analytics.DailyStatsDto;
import com.codepulse.api.dto.analytics.LanguageStatsDto;
import com.codepulse.api.entity.Activity;
import com.codepulse.api.entity.User;
import com.codepulse.api.repository.ActivityRepository;
import com.codepulse.api.repository.CodingSessionRepository;
import com.codepulse.api.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * AnalyticsService — produces chart-ready data for the analytics page.
 * Supports 7-day and 30-day windows.
 */
@Service
public class AnalyticsService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final UserRepository userRepository;
    private final ActivityRepository activityRepository;
    private final CodingSessionRepository sessionRepository;

    public AnalyticsService(UserRepository userRepository,
                            ActivityRepository activityRepository,
                            CodingSessionRepository sessionRepository) {
        this.userRepository     = userRepository;
        this.activityRepository = activityRepository;
        this.sessionRepository  = sessionRepository;
    }

    /**
     * Get analytics for the last {@code days} days (7 or 30).
     */
    public AnalyticsDto getAnalytics(String email, int days) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));

        LocalDate today = LocalDate.now();
        LocalDate from  = today.minusDays(days - 1L);
        LocalDateTime rangeStart = from.atStartOfDay();
        LocalDateTime rangeEnd   = today.atTime(LocalTime.MAX);

        // ---- Daily breakdown ----
        List<DailyStatsDto> dailyStats = new ArrayList<>();
        int activeDays = 0;

        for (LocalDate d = from; !d.isAfter(today); d = d.plusDays(1)) {
            LocalDateTime start = d.atStartOfDay();
            LocalDateTime end   = d.atTime(LocalTime.MAX);

            long events    = activityRepository.countByUserIdAndDateRange(user.getId(), start, end);
            long saves     = activityRepository.countByUserIdAndEventTypeAndDateRange(
                                 user.getId(), Activity.EventType.FILE_SAVE, start, end);
            int minutes    = sessionRepository.sumDurationByUserIdAndDateRange(user.getId(), start, end);

            dailyStats.add(new DailyStatsDto(d.format(DATE_FMT), (int) events, (int) saves, minutes));
            if (events > 0) activeDays++;
        }

        // ---- Language breakdown ----
        List<Object[]> rawLang = activityRepository.findLanguageUsageByUserIdAndDateRange(
                user.getId(), rangeStart, rangeEnd);
        long totalLangEvents = rawLang.stream().mapToLong(r -> (Long) r[1]).sum();

        List<LanguageStatsDto> languageStats = rawLang.stream()
                .map(r -> {
                    String lang  = (String) r[0];
                    long cnt     = (Long) r[1];
                    double pct   = totalLangEvents > 0 ? Math.round((cnt * 100.0 / totalLangEvents) * 10) / 10.0 : 0;
                    return new LanguageStatsDto(lang, cnt, pct);
                })
                .limit(8)
                .toList();

        // ---- Totals ----
        long totalEvents  = dailyStats.stream().mapToLong(DailyStatsDto::getTotalEvents).sum();
        int  totalMinutes = dailyStats.stream().mapToInt(DailyStatsDto::getCodingMinutes).sum();

        return AnalyticsDto.builder()
                .dailyStats(dailyStats)
                .languageStats(languageStats)
                .totalCodingMinutes(totalMinutes)
                .totalEvents((int) totalEvents)
                .activeDays(activeDays)
                .periodLabel("Last " + days + " days")
                .build();
    }
}
