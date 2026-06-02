package com.codepulse.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Activity entity — one row per coding event from the VS Code extension.
 * Maps to the `activities` table.
 */
@Entity
@Table(name = "activities",
       indexes = {
           @Index(name = "idx_activities_user_date", columnList = "user_id, created_at"),
           @Index(name = "idx_activities_language",  columnList = "user_id, language")
       })
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 20)
    private EventType eventType;

    @Column(name = "language", length = 50)
    private String language;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "project_name", length = 255)
    private String projectName;

    @Column(name = "line_count")
    private Integer lineCount;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum EventType {
        FILE_OPEN, FILE_SAVE, DEBUG_START, DEBUG_STOP, HEARTBEAT
    }

    // ---- Constructors ----
    public Activity() {}

    // ---- Getters ----
    public Long getId()               { return id; }
    public User getUser()             { return user; }
    public EventType getEventType()   { return eventType; }
    public String getLanguage()       { return language; }
    public String getFilePath()       { return filePath; }
    public String getFileName()       { return fileName; }
    public String getProjectName()    { return projectName; }
    public Integer getLineCount()     { return lineCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // ---- Setters ----
    public void setUser(User user)                { this.user = user; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }
    public void setLanguage(String language)      { this.language = language; }
    public void setFilePath(String filePath)      { this.filePath = filePath; }
    public void setFileName(String fileName)      { this.fileName = fileName; }
    public void setProjectName(String projectName){ this.projectName = projectName; }
    public void setLineCount(Integer lineCount)   { this.lineCount = lineCount; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Activity a = new Activity();
        public Builder user(User v)             { a.user = v; return this; }
        public Builder eventType(EventType v)   { a.eventType = v; return this; }
        public Builder language(String v)       { a.language = v; return this; }
        public Builder filePath(String v)       { a.filePath = v; return this; }
        public Builder fileName(String v)       { a.fileName = v; return this; }
        public Builder projectName(String v)    { a.projectName = v; return this; }
        public Builder lineCount(Integer v)     { a.lineCount = v; return this; }
        public Activity build()                 { return a; }
    }
}
