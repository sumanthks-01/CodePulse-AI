package com.codepulse.api.dto.analytics;

/**
 * DTO for language usage percentage breakdown.
 */
public class LanguageStatsDto {
    private String language;
    private long count;
    private double percentage;

    public LanguageStatsDto() {}
    public LanguageStatsDto(String language, long count, double percentage) {
        this.language   = language;
        this.count      = count;
        this.percentage = percentage;
    }

    public String getLanguage()   { return language; }
    public long getCount()        { return count; }
    public double getPercentage() { return percentage; }
}
