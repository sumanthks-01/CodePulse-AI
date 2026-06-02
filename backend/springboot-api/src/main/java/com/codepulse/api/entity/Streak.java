package com.codepulse.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Streak entity — one row per user, updated on each activity event.
 * Maps to the `streaks` table.
 */
@Entity
@Table(name = "streaks")
public class Streak {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "current_streak", nullable = false)
    private int currentStreak = 0;

    @Column(name = "best_streak", nullable = false)
    private int bestStreak = 0;

    @Column(name = "last_active_date")
    private LocalDate lastActiveDate;

    @Column(name = "total_active_days", nullable = false)
    private int totalActiveDays = 0;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ---- Constructors ----
    public Streak() {}

    // ---- Getters ----
    public Long getId()                   { return id; }
    public User getUser()                 { return user; }
    public int getCurrentStreak()         { return currentStreak; }
    public int getBestStreak()            { return bestStreak; }
    public LocalDate getLastActiveDate()  { return lastActiveDate; }
    public int getTotalActiveDays()       { return totalActiveDays; }
    public LocalDateTime getUpdatedAt()   { return updatedAt; }

    // ---- Setters ----
    public void setUser(User user)                    { this.user = user; }
    public void setCurrentStreak(int v)               { this.currentStreak = v; }
    public void setBestStreak(int v)                  { this.bestStreak = v; }
    public void setLastActiveDate(LocalDate v)        { this.lastActiveDate = v; }
    public void setTotalActiveDays(int v)             { this.totalActiveDays = v; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Streak s = new Streak();
        public Builder user(User v)               { s.user = v; return this; }
        public Builder currentStreak(int v)       { s.currentStreak = v; return this; }
        public Builder bestStreak(int v)          { s.bestStreak = v; return this; }
        public Builder lastActiveDate(LocalDate v) { s.lastActiveDate = v; return this; }
        public Builder totalActiveDays(int v)     { s.totalActiveDays = v; return this; }
        public Streak build()                     { return s; }
    }
}
