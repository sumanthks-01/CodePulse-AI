package com.codepulse.api.dto.settings;

public class UserSettingsDto {
    private String aiProvider;
    private boolean aiApiKeySet;
    private String aiBaseUrl;
    private String aiModel;
    private int minDailyMinutes;
    private int minDailyEvents;
    private String theme;

    public UserSettingsDto() {}

    public String getAiProvider()       { return aiProvider; }
    public boolean isAiApiKeySet()      { return aiApiKeySet; }
    public String getAiBaseUrl()        { return aiBaseUrl; }
    public String getAiModel()          { return aiModel; }
    public int getMinDailyMinutes()     { return minDailyMinutes; }
    public int getMinDailyEvents()      { return minDailyEvents; }
    public String getTheme()            { return theme; }

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final UserSettingsDto dto = new UserSettingsDto();
        public Builder aiProvider(String v)       { dto.aiProvider = v; return this; }
        public Builder aiApiKeySet(boolean v)     { dto.aiApiKeySet = v; return this; }
        public Builder aiBaseUrl(String v)        { dto.aiBaseUrl = v; return this; }
        public Builder aiModel(String v)          { dto.aiModel = v; return this; }
        public Builder minDailyMinutes(int v)     { dto.minDailyMinutes = v; return this; }
        public Builder minDailyEvents(int v)      { dto.minDailyEvents = v; return this; }
        public Builder theme(String v)            { dto.theme = v; return this; }
        public UserSettingsDto build()            { return dto; }
    }
}
