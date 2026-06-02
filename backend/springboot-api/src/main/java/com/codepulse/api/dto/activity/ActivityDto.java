package com.codepulse.api.dto.activity;

import com.codepulse.api.entity.Activity;

import java.time.LocalDateTime;

/**
 * DTO for returning a single activity record in history responses.
 */
public class ActivityDto {
    private Long id;
    private String eventType;
    private String language;
    private String fileName;
    private String projectName;
    private LocalDateTime createdAt;

    public static ActivityDto from(Activity a) {
        ActivityDto dto = new ActivityDto();
        dto.id          = a.getId();
        dto.eventType   = a.getEventType().name();
        dto.language    = a.getLanguage();
        dto.fileName    = a.getFileName();
        dto.projectName = a.getProjectName();
        dto.createdAt   = a.getCreatedAt();
        return dto;
    }

    public Long getId()                  { return id; }
    public String getEventType()         { return eventType; }
    public String getLanguage()          { return language; }
    public String getFileName()          { return fileName; }
    public String getProjectName()       { return projectName; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
}
