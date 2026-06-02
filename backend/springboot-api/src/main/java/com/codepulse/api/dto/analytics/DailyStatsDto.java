package com.codepulse.api.dto.analytics;

/**
 * DTO for a single day's coding stats in weekly/monthly breakdowns.
 */
public class DailyStatsDto {
    private String date;          // "2025-05-30"
    private int totalEvents;
    private int fileSaves;
    private int codingMinutes;

    public DailyStatsDto() {}
    public DailyStatsDto(String date, int totalEvents, int fileSaves, int codingMinutes) {
        this.date = date;
        this.totalEvents = totalEvents;
        this.fileSaves = fileSaves;
        this.codingMinutes = codingMinutes;
    }

    public String getDate()          { return date; }
    public int getTotalEvents()      { return totalEvents; }
    public int getFileSaves()        { return fileSaves; }
    public int getCodingMinutes()    { return codingMinutes; }
}
