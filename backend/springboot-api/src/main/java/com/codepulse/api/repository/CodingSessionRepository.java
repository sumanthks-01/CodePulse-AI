package com.codepulse.api.repository;

import com.codepulse.api.entity.CodingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CodingSessionRepository extends JpaRepository<CodingSession, Long> {

    /** Find open session (no end_time) for a user. */
    Optional<CodingSession> findByUserIdAndEndTimeIsNull(Long userId);

    /** All sessions for a user in a date range. */
    List<CodingSession> findByUserIdAndStartTimeBetweenOrderByStartTimeDesc(
            Long userId, LocalDateTime start, LocalDateTime end);

    /** Sum of coding minutes for a user in a date range. */
    @Query("SELECT COALESCE(SUM(s.durationMinutes), 0) FROM CodingSession s " +
           "WHERE s.user.id = :userId " +
           "AND s.startTime BETWEEN :start AND :end")
    int sumDurationByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
