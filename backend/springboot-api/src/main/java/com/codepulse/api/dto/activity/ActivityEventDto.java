package com.codepulse.api.dto.activity;

import com.codepulse.api.entity.Activity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for incoming activity events from the VS Code extension.
 */
public class ActivityEventDto {

    @NotNull(message = "Event type is required")
    private Activity.EventType eventType;

    @Size(max = 50)
    private String language;

    @Size(max = 500)
    private String filePath;

    @Size(max = 255)
    private String fileName;

    @Size(max = 255)
    private String projectName;

    private Integer lineCount;

    // ---- Getters & Setters ----
    public Activity.EventType getEventType()       { return eventType; }
    public void setEventType(Activity.EventType v) { this.eventType = v; }
    public String getLanguage()                    { return language; }
    public void setLanguage(String v)              { this.language = v; }
    public String getFilePath()                    { return filePath; }
    public void setFilePath(String v)              { this.filePath = v; }
    public String getFileName()                    { return fileName; }
    public void setFileName(String v)              { this.fileName = v; }
    public String getProjectName()                 { return projectName; }
    public void setProjectName(String v)           { this.projectName = v; }
    public Integer getLineCount()                  { return lineCount; }
    public void setLineCount(Integer v)            { this.lineCount = v; }
}
