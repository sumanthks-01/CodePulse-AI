package com.codepulse.api.service;

import com.codepulse.api.dto.activity.ActivityDto;
import com.codepulse.api.dto.activity.ActivityEventDto;
import com.codepulse.api.dto.activity.ActivitySummaryDto;
import com.codepulse.api.entity.Activity;
import com.codepulse.api.entity.CodingSession;
import com.codepulse.api.entity.User;
import com.codepulse.api.repository.ActivityRepository;
import com.codepulse.api.repository.CodingSessionRepository;
import com.codepulse.api.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * ActivityService — processes incoming coding events and manages sessions.
 *
 * Session logic:
 * - A session is "open" if there is a CodingSession with no end_time.
 * - If the last event was < 5 minutes ago, extend the current session.
 * - Otherwise, close the old session and open a new one.
 */
@Service
public class ActivityService {

    private static final Logger log = LoggerFactory.getLogger(ActivityService.class);
    private static final int SESSION_GAP_MINUTES = 5;

    private final ActivityRepository activityRepository;
    private final CodingSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final StreakService streakService;

    public ActivityService(ActivityRepository activityRepository,
                           CodingSessionRepository sessionRepository,
                           UserRepository userRepository,
                           StreakService streakService) {
        this.activityRepository = activityRepository;
        this.sessionRepository  = sessionRepository;
        this.userRepository     = userRepository;
        this.streakService      = streakService;
    }

    /**
     * Record a coding event and update the active session.
     */
    @Transactional
    public void recordEvent(String email, ActivityEventDto dto) {
        User user = findUser(email);

        // Persist the activity event
        Activity activity = Activity.builder()
                .user(user)
                .eventType(dto.getEventType())
                .language(dto.getLanguage())
                .filePath(dto.getFilePath())
                .fileName(dto.getFileName())
                .projectName(dto.getProjectName())
                .lineCount(dto.getLineCount())
                .build();
        activityRepository.save(activity);

        // Update session
        updateSession(user, dto.getLanguage(), dto.getProjectName());

        // Update streak (async-safe, same transaction)
        streakService.refreshStreak(user);

        log.debug("Activity recorded for user={} type={}", email, dto.getEventType());
    }

    /**
     * Get aggregated activity summary for today.
     */
    public ActivitySummaryDto getTodaySummary(String email) {
        User user  = findUser(email);
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end   = LocalDate.now().atTime(LocalTime.MAX);

        long totalEvents   = activityRepository.countByUserIdAndDateRange(user.getId(), start, end);
        long fileSaves     = activityRepository.countByUserIdAndEventTypeAndDateRange(user.getId(), Activity.EventType.FILE_SAVE, start, end);
        long fileOpens     = activityRepository.countByUserIdAndEventTypeAndDateRange(user.getId(), Activity.EventType.FILE_OPEN, start, end);
        long debugSessions = activityRepository.countByUserIdAndEventTypeAndDateRange(user.getId(), Activity.EventType.DEBUG_START, start, end);
        int codingMinutes  = sessionRepository.sumDurationByUserIdAndDateRange(user.getId(), start, end);

        List<String> topLangs = activityRepository.findTopLanguagesByUserIdAndDateRange(
                user.getId(), start, end, PageRequest.of(0, 1));
        String mostUsed = topLangs.isEmpty() ? null : topLangs.get(0);

        return ActivitySummaryDto.builder()
                .totalEvents((int) totalEvents)
                .fileSaves((int) fileSaves)
                .fileOpens((int) fileOpens)
                .debugSessions((int) debugSessions)
                .codingMinutesToday(codingMinutes)
                .mostUsedLanguage(mostUsed)
                .build();
    }

    /**
     * Get paginated activity history for a user.
     */
    public Page<ActivityDto> getHistory(String email, int page, int size) {
        User user = findUser(email);
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        return activityRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable)
                .map(ActivityDto::from);
    }

    // ---- Private helpers ----

    private void updateSession(User user, String language, String projectName) {
        LocalDateTime now = LocalDateTime.now();
        Optional<CodingSession> openSession = sessionRepository.findByUserIdAndEndTimeIsNull(user.getId());

        if (openSession.isPresent()) {
            CodingSession session = openSession.get();
            LocalDateTime lastActivity = session.getStartTime()
                    .plusMinutes(session.getDurationMinutes() != null ? session.getDurationMinutes() : 0);

            if (java.time.Duration.between(lastActivity, now).toMinutes() > SESSION_GAP_MINUTES) {
                // Close the old session
                session.setEndTime(lastActivity);
                sessionRepository.save(session);
                // Start a new session
                openNewSession(user, now, language, projectName);
            } else {
                // Extend the current session
                int newDuration = (int) java.time.Duration.between(session.getStartTime(), now).toMinutes();
                session.setDurationMinutes(newDuration);
                session.setActivityCount(session.getActivityCount() + 1);
                if (language != null && session.getPrimaryLanguage() == null) {
                    session.setPrimaryLanguage(language);
                }
                sessionRepository.save(session);
            }
        } else {
            openNewSession(user, now, language, projectName);
        }
    }

    private void openNewSession(User user, LocalDateTime startTime, String language, String projectName) {
        CodingSession newSession = CodingSession.builder()
                .user(user)
                .startTime(startTime)
                .durationMinutes(0)
                .activityCount(1)
                .primaryLanguage(language)
                .projectName(projectName)
                .build();
        sessionRepository.save(newSession);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }
}
