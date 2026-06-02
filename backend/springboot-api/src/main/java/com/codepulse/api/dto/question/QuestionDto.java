package com.codepulse.api.dto.question;

import com.codepulse.api.entity.Question;

import java.time.LocalDateTime;

/**
 * DTO for returning a question to the frontend.
 */
public class QuestionDto {
    private Long id;
    private String difficulty;
    private String topic;
    private String title;
    private String description;
    private String hints;
    private String exampleInput;
    private String exampleOutput;
    private String userSolution;
    private String status;
    private String aiProviderUsed;
    private LocalDateTime createdAt;
    private LocalDateTime solvedAt;

    public static QuestionDto from(Question q) {
        QuestionDto dto = new QuestionDto();
        dto.id             = q.getId();
        dto.difficulty     = q.getDifficulty().name();
        dto.topic          = q.getTopic();
        dto.title          = q.getTitle();
        dto.description    = q.getDescription();
        dto.hints          = q.getHints();
        dto.exampleInput   = q.getExampleInput();
        dto.exampleOutput  = q.getExampleOutput();
        dto.userSolution   = q.getUserSolution();
        dto.status         = q.getStatus().name();
        dto.aiProviderUsed = q.getAiProviderUsed();
        dto.createdAt      = q.getCreatedAt();
        dto.solvedAt       = q.getSolvedAt();
        return dto;
    }

    public Long getId()                   { return id; }
    public String getDifficulty()         { return difficulty; }
    public String getTopic()              { return topic; }
    public String getTitle()              { return title; }
    public String getDescription()        { return description; }
    public String getHints()              { return hints; }
    public String getExampleInput()       { return exampleInput; }
    public String getExampleOutput()      { return exampleOutput; }
    public String getUserSolution()       { return userSolution; }
    public String getStatus()             { return status; }
    public String getAiProviderUsed()     { return aiProviderUsed; }
    public LocalDateTime getCreatedAt()   { return createdAt; }
    public LocalDateTime getSolvedAt()    { return solvedAt; }
}
