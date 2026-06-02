package com.codepulse.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * CodingSession entity — aggregated blocks of coding time.
 * A session ends when there is > 5 minutes of inactivity.
 * Maps to the `coding_sessions` table.
 */
@Entity
@Table(name = "coding_sessions",
       indexes = {
           @Index(name = "idx_coding_sessions_user_date", columnList = "user_id, start_time")
       })
public class CodingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "duration_minutes")
    private Integer durationMinutes = 0;

    @Column(name = "primary_language", length = 50)
    private String primaryLanguage;

    @Column(name = "project_name", length = 255)
    private String projectName;

    @Column(name = "activity_count")
    private Integer activityCount = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // ---- Constructors ----
    public CodingSession() {}

    // ---- Getters ----
    public Long getId()                   { return id; }
    public User getUser()                 { return user; }
    public LocalDateTime getStartTime()   { return startTime; }
    public LocalDateTime getEndTime()     { return endTime; }
    public Integer getDurationMinutes()   { return durationMinutes; }
    public String getPrimaryLanguage()    { return primaryLanguage; }
    public String getProjectName()        { return projectName; }
    public Integer getActivityCount()     { return activityCount; }
    public LocalDateTime getCreatedAt()   { return createdAt; }

    // ---- Setters ----
    public void setUser(User user)                    { this.user = user; }
    public void setStartTime(LocalDateTime v)         { this.startTime = v; }
    public void setEndTime(LocalDateTime v)           { this.endTime = v; }
    public void setDurationMinutes(Integer v)         { this.durationMinutes = v; }
    public void setPrimaryLanguage(String v)          { this.primaryLanguage = v; }
    public void setProjectName(String v)              { this.projectName = v; }
    public void setActivityCount(Integer v)           { this.activityCount = v; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final CodingSession s = new CodingSession();
        public Builder user(User v)             { s.user = v; return this; }
        public Builder startTime(LocalDateTime v) { s.startTime = v; return this; }
        public Builder endTime(LocalDateTime v)   { s.endTime = v; return this; }
        public Builder durationMinutes(Integer v) { s.durationMinutes = v; return this; }
        public Builder primaryLanguage(String v)  { s.primaryLanguage = v; return this; }
        public Builder projectName(String v)      { s.projectName = v; return this; }
        public Builder activityCount(Integer v)   { s.activityCount = v; return this; }
        public CodingSession build()              { return s; }
    }
}
