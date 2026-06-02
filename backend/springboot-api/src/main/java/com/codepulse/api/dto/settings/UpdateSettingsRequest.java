package com.codepulse.api.dto.settings;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateSettingsRequest {
    @Pattern(
        regexp = "^(gemini|openai|anthropic|openai_compatible)$",
        message = "AI provider must be one of: gemini, openai, anthropic, openai_compatible"
    )
    private String aiProvider;

    @Size(max = 500, message = "API key is too long")
    private String aiApiKey;

    @Size(max = 500, message = "Base URL is too long")
    private String aiBaseUrl;

    @Size(max = 100, message = "Model name is too long")
    private String aiModel;

    @Min(value = 1, message = "Minimum daily minutes must be at least 1")
    private Integer minDailyMinutes;

    @Min(value = 1, message = "Minimum daily events must be at least 1")
    private Integer minDailyEvents;

    @Pattern(regexp = "^(dark|light|system)$", message = "Theme must be dark, light, or system")
    private String theme;

    public String getAiProvider()           { return aiProvider; }
    public void setAiProvider(String v)     { this.aiProvider = v; }
    public String getAiApiKey()             { return aiApiKey; }
    public void setAiApiKey(String v)       { this.aiApiKey = v; }
    public String getAiBaseUrl()            { return aiBaseUrl; }
    public void setAiBaseUrl(String v)      { this.aiBaseUrl = v; }
    public String getAiModel()              { return aiModel; }
    public void setAiModel(String v)        { this.aiModel = v; }
    public Integer getMinDailyMinutes()     { return minDailyMinutes; }
    public void setMinDailyMinutes(Integer v) { this.minDailyMinutes = v; }
    public Integer getMinDailyEvents()      { return minDailyEvents; }
    public void setMinDailyEvents(Integer v) { this.minDailyEvents = v; }
    public String getTheme()                { return theme; }
    public void setTheme(String v)          { this.theme = v; }
}
