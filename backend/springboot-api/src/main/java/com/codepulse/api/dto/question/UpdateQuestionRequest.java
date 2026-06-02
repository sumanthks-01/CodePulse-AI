package com.codepulse.api.dto.question;

import com.codepulse.api.entity.Question;

/**
 * DTO for updating a question's status or solution.
 */
public class UpdateQuestionRequest {
    private Question.Status status;
    private String userSolution;

    public Question.Status getStatus()      { return status; }
    public void setStatus(Question.Status v) { this.status = v; }
    public String getUserSolution()         { return userSolution; }
    public void setUserSolution(String v)   { this.userSolution = v; }
}
