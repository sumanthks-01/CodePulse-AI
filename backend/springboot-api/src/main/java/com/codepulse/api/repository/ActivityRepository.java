package com.codepulse.api.repository;

import com.codepulse.api.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    /** All activities for a user today (between start and end of day). */
    List<Activity> findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            Long userId, LocalDateTime start, LocalDateTime end);

    /** Paginated activity history for a user. */
    Page<Activity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /** Count events by type for today. */
    @Query("SELECT COUNT(a) FROM Activity a WHERE a.user.id = :userId " +
           "AND a.eventType = :eventType " +
           "AND a.createdAt BETWEEN :start AND :end")
    long countByUserIdAndEventTypeAndDateRange(
            @Param("userId") Long userId,
            @Param("eventType") Activity.EventType eventType,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    /** Most used language for a date range. */
    @Query("SELECT a.language FROM Activity a " +
           "WHERE a.user.id = :userId " +
           "AND a.language IS NOT NULL " +
           "AND a.createdAt BETWEEN :start AND :end " +
           "GROUP BY a.language ORDER BY COUNT(a.language) DESC")
    List<String> findTopLanguagesByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable);

    /** Count total events for a user in a date range. */
    @Query("SELECT COUNT(a) FROM Activity a WHERE a.user.id = :userId " +
           "AND a.createdAt BETWEEN :start AND :end")
    long countByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    /** Language usage breakdown for a date range. */
    @Query("SELECT a.language, COUNT(a) FROM Activity a " +
           "WHERE a.user.id = :userId " +
           "AND a.language IS NOT NULL " +
           "AND a.createdAt BETWEEN :start AND :end " +
           "GROUP BY a.language ORDER BY COUNT(a) DESC")
    List<Object[]> findLanguageUsageByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
