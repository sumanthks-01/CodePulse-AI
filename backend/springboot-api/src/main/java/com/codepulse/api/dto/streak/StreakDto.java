package com.codepulse.api.dto.streak;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for streak data returned to the frontend.
 */
public class StreakDto {
    private int currentStreak;
    private int bestStreak;
    private LocalDate lastActiveDate;
    private int totalActiveDays;
    private LocalDateTime updatedAt;

    // ---- Getters ----
    public int getCurrentStreak()          { return currentStreak; }
    public int getBestStreak()             { return bestStreak; }
    public LocalDate getLastActiveDate()   { return lastActiveDate; }
    public int getTotalActiveDays()        { return totalActiveDays; }
    public LocalDateTime getUpdatedAt()    { return updatedAt; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final StreakDto dto = new StreakDto();
        public Builder currentStreak(int v)          { dto.currentStreak = v; return this; }
        public Builder bestStreak(int v)             { dto.bestStreak = v; return this; }
        public Builder lastActiveDate(LocalDate v)   { dto.lastActiveDate = v; return this; }
        public Builder totalActiveDays(int v)        { dto.totalActiveDays = v; return this; }
        public Builder updatedAt(LocalDateTime v)    { dto.updatedAt = v; return this; }
        public StreakDto build()                     { return dto; }
    }
}
