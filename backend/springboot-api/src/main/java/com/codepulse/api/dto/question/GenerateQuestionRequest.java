package com.codepulse.api.dto.question;

import com.codepulse.api.entity.Question;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO for requesting a new AI-generated question.
 */
public class GenerateQuestionRequest {

    @NotNull(message = "Difficulty is required")
    private Question.Difficulty difficulty;

    @NotNull(message = "Topic is required")
    @Size(min = 2, max = 100, message = "Topic must be 2-100 characters")
    private String topic;

    /** Optional: preferred coding language for examples. */
    @Size(max = 50)
    private String language;

    public Question.Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Question.Difficulty v) { this.difficulty = v; }
    public String getTopic()    { return topic; }
    public void setTopic(String v) { this.topic = v; }
    public String getLanguage() { return language; }
    public void setLanguage(String v) { this.language = v; }
}
