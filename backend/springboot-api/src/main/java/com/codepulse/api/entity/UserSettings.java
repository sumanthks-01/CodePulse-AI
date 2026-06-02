package com.codepulse.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * UserSettings entity — per-user AI provider config.
 * Maps to the `user_settings` table (one-to-one with users).
 */
@Entity
@Table(name = "user_settings")
public class UserSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "ai_provider", length = 50)
    private String aiProvider = "gemini";

    @Column(name = "ai_api_key", columnDefinition = "TEXT")
    private String aiApiKey;

    @Column(name = "ai_base_url", length = 500)
    private String aiBaseUrl;

    @Column(name = "ai_model", length = 100)
    private String aiModel = "gemini-2.0-flash";

    @Column(name = "min_daily_minutes", nullable = false)
    private int minDailyMinutes = 30;

    @Column(name = "min_daily_events", nullable = false)
    private int minDailyEvents = 10;

    @Column(name = "theme", length = 20)
    private String theme = "dark";

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ---- Constructors ----
    public UserSettings() {}

    // ---- Getters ----
    public Long getId()                   { return id; }
    public User getUser()                 { return user; }
    public String getAiProvider()         { return aiProvider; }
    public String getAiApiKey()           { return aiApiKey; }
    public String getAiBaseUrl()          { return aiBaseUrl; }
    public String getAiModel()            { return aiModel; }
    public int getMinDailyMinutes()       { return minDailyMinutes; }
    public int getMinDailyEvents()        { return minDailyEvents; }
    public String getTheme()              { return theme; }
    public LocalDateTime getUpdatedAt()   { return updatedAt; }

    // ---- Setters ----
    public void setUser(User user)                      { this.user = user; }
    public void setAiProvider(String aiProvider)        { this.aiProvider = aiProvider; }
    public void setAiApiKey(String aiApiKey)            { this.aiApiKey = aiApiKey; }
    public void setAiBaseUrl(String aiBaseUrl)          { this.aiBaseUrl = aiBaseUrl; }
    public void setAiModel(String aiModel)              { this.aiModel = aiModel; }
    public void setMinDailyMinutes(int v)               { this.minDailyMinutes = v; }
    public void setMinDailyEvents(int v)                { this.minDailyEvents = v; }
    public void setTheme(String theme)                  { this.theme = theme; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final UserSettings s = new UserSettings();
        public Builder user(User v)             { s.user = v; return this; }
        public Builder aiProvider(String v)     { s.aiProvider = v; return this; }
        public Builder aiApiKey(String v)       { s.aiApiKey = v; return this; }
        public Builder aiBaseUrl(String v)      { s.aiBaseUrl = v; return this; }
        public Builder aiModel(String v)        { s.aiModel = v; return this; }
        public Builder minDailyMinutes(int v)   { s.minDailyMinutes = v; return this; }
        public Builder minDailyEvents(int v)    { s.minDailyEvents = v; return this; }
        public Builder theme(String v)          { s.theme = v; return this; }
        public UserSettings build()             { return s; }
    }
}
