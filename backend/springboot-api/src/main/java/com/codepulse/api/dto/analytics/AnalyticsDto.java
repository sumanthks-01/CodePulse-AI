package com.codepulse.api.dto.analytics;

import java.util.List;

/**
 * DTO for the full analytics response — last N days + language breakdown.
 */
public class AnalyticsDto {
    private List<DailyStatsDto> dailyStats;
    private List<LanguageStatsDto> languageStats;
    private int totalCodingMinutes;
    private int totalEvents;
    private int activeDays;
    private String periodLabel;  // "Last 7 days" / "Last 30 days"

    // ---- Getters ----
    public List<DailyStatsDto> getDailyStats()         { return dailyStats; }
    public List<LanguageStatsDto> getLanguageStats()   { return languageStats; }
    public int getTotalCodingMinutes()                 { return totalCodingMinutes; }
    public int getTotalEvents()                        { return totalEvents; }
    public int getActiveDays()                         { return activeDays; }
    public String getPeriodLabel()                     { return periodLabel; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final AnalyticsDto dto = new AnalyticsDto();
        public Builder dailyStats(List<DailyStatsDto> v)         { dto.dailyStats = v; return this; }
        public Builder languageStats(List<LanguageStatsDto> v)   { dto.languageStats = v; return this; }
        public Builder totalCodingMinutes(int v)                 { dto.totalCodingMinutes = v; return this; }
        public Builder totalEvents(int v)                        { dto.totalEvents = v; return this; }
        public Builder activeDays(int v)                         { dto.activeDays = v; return this; }
        public Builder periodLabel(String v)                     { dto.periodLabel = v; return this; }
        public AnalyticsDto build()                              { return dto; }
    }
}
