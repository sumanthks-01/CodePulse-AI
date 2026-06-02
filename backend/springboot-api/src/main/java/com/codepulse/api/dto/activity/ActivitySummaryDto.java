package com.codepulse.api.dto.activity;

/**
 * DTO for today's activity summary returned by GET /api/activity/today.
 */
public class ActivitySummaryDto {
    private int totalEvents;
    private int fileSaves;
    private int fileOpens;
    private int debugSessions;
    private int codingMinutesToday;
    private String mostUsedLanguage;

    // ---- Getters ----
    public int getTotalEvents()          { return totalEvents; }
    public int getFileSaves()            { return fileSaves; }
    public int getFileOpens()            { return fileOpens; }
    public int getDebugSessions()        { return debugSessions; }
    public int getCodingMinutesToday()   { return codingMinutesToday; }
    public String getMostUsedLanguage()  { return mostUsedLanguage; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ActivitySummaryDto dto = new ActivitySummaryDto();
        public Builder totalEvents(int v)         { dto.totalEvents = v; return this; }
        public Builder fileSaves(int v)           { dto.fileSaves = v; return this; }
        public Builder fileOpens(int v)           { dto.fileOpens = v; return this; }
        public Builder debugSessions(int v)       { dto.debugSessions = v; return this; }
        public Builder codingMinutesToday(int v)  { dto.codingMinutesToday = v; return this; }
        public Builder mostUsedLanguage(String v) { dto.mostUsedLanguage = v; return this; }
        public ActivitySummaryDto build()         { return dto; }
    }
}
