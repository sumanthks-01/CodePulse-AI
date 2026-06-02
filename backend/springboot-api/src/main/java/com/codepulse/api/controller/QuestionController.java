package com.codepulse.api.controller;

import com.codepulse.api.dto.ApiResponse;
import com.codepulse.api.dto.question.GenerateQuestionRequest;
import com.codepulse.api.dto.question.QuestionDto;
import com.codepulse.api.dto.question.UpdateQuestionRequest;
import com.codepulse.api.service.AiQuestionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * QuestionController — handles /api/questions/** endpoints.
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final AiQuestionService questionService;

    public QuestionController(AiQuestionService questionService) {
        this.questionService = questionService;
    }

    /**
     * POST /api/questions/generate
     * Generate a new AI question using the user's configured provider.
     */
    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<QuestionDto>> generate(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody GenerateQuestionRequest request) throws Exception {
        QuestionDto question = questionService.generate(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Question generated successfully.", question));
    }

    /**
     * GET /api/questions?status=UNSOLVED&difficulty=EASY&page=0&size=20
     * List paginated questions with optional filters.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<QuestionDto>>> list(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<QuestionDto> questions = questionService.getQuestions(
                userDetails.getUsername(), status, difficulty, page, size);
        return ResponseEntity.ok(ApiResponse.success(questions));
    }

    /**
     * GET /api/questions/{id}
     * Get a single question by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionDto>> get(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        QuestionDto question = questionService.getQuestion(userDetails.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success(question));
    }

    /**
     * PATCH /api/questions/{id}
     * Update status or save the user's solution.
     */
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionDto>> update(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody UpdateQuestionRequest request) {
        QuestionDto question = questionService.updateQuestion(userDetails.getUsername(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Question updated.", question));
    }
}
