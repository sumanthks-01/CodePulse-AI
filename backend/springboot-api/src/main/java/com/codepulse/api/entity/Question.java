package com.codepulse.api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Question entity — AI-generated coding practice questions.
 * Maps to the `questions` table.
 */
@Entity
@Table(name = "questions",
       indexes = {
           @Index(name = "idx_questions_user_status", columnList = "user_id, status")
       })
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    @Column(nullable = false, length = 100)
    private String topic;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "hints", columnDefinition = "TEXT")
    private String hints;

    @Column(name = "example_input", columnDefinition = "TEXT")
    private String exampleInput;

    @Column(name = "example_output", columnDefinition = "TEXT")
    private String exampleOutput;

    @Column(name = "user_solution", columnDefinition = "TEXT")
    private String userSolution;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.UNSOLVED;

    @Column(name = "ai_provider_used", length = 50)
    private String aiProviderUsed;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "solved_at")
    private LocalDateTime solvedAt;

    public enum Difficulty { EASY, MEDIUM, HARD }
    public enum Status     { UNSOLVED, IN_PROGRESS, SOLVED, SKIPPED }

    // ---- Constructors ----
    public Question() {}

    // ---- Getters ----
    public Long getId()                  { return id; }
    public User getUser()                { return user; }
    public Difficulty getDifficulty()    { return difficulty; }
    public String getTopic()             { return topic; }
    public String getTitle()             { return title; }
    public String getDescription()       { return description; }
    public String getHints()             { return hints; }
    public String getExampleInput()      { return exampleInput; }
    public String getExampleOutput()     { return exampleOutput; }
    public String getUserSolution()      { return userSolution; }
    public Status getStatus()            { return status; }
    public String getAiProviderUsed()    { return aiProviderUsed; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public LocalDateTime getSolvedAt()   { return solvedAt; }

    // ---- Setters ----
    public void setUser(User user)                    { this.user = user; }
    public void setDifficulty(Difficulty v)           { this.difficulty = v; }
    public void setTopic(String v)                    { this.topic = v; }
    public void setTitle(String v)                    { this.title = v; }
    public void setDescription(String v)              { this.description = v; }
    public void setHints(String v)                    { this.hints = v; }
    public void setExampleInput(String v)             { this.exampleInput = v; }
    public void setExampleOutput(String v)            { this.exampleOutput = v; }
    public void setUserSolution(String v)             { this.userSolution = v; }
    public void setStatus(Status v)                   { this.status = v; }
    public void setAiProviderUsed(String v)           { this.aiProviderUsed = v; }
    public void setSolvedAt(LocalDateTime v)          { this.solvedAt = v; }

    // ---- Builder ----
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Question q = new Question();
        public Builder user(User v)              { q.user = v; return this; }
        public Builder difficulty(Difficulty v)  { q.difficulty = v; return this; }
        public Builder topic(String v)           { q.topic = v; return this; }
        public Builder title(String v)           { q.title = v; return this; }
        public Builder description(String v)     { q.description = v; return this; }
        public Builder hints(String v)           { q.hints = v; return this; }
        public Builder exampleInput(String v)    { q.exampleInput = v; return this; }
        public Builder exampleOutput(String v)   { q.exampleOutput = v; return this; }
        public Builder aiProviderUsed(String v)  { q.aiProviderUsed = v; return this; }
        public Builder status(Status v)          { q.status = v; return this; }
        public Question build()                  { return q; }
    }
}
