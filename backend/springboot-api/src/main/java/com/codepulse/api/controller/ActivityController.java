package com.codepulse.api.controller;

import com.codepulse.api.dto.ApiResponse;
import com.codepulse.api.dto.activity.ActivityDto;
import com.codepulse.api.dto.activity.ActivityEventDto;
import com.codepulse.api.dto.activity.ActivitySummaryDto;
import com.codepulse.api.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * ActivityController — handles /api/activity/** endpoints.
 * All endpoints require a valid JWT.
 */
@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    /**
     * POST /api/activity/event
     * Called by the VS Code extension for every coding event.
     */
    @PostMapping("/event")
    public ResponseEntity<ApiResponse<Void>> recordEvent(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ActivityEventDto dto) {
        activityService.recordEvent(userDetails.getUsername(), dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Event recorded.", null));
    }

    /**
     * GET /api/activity/today
     * Returns today's activity summary for the dashboard.
     */
    @GetMapping("/today")
    public ResponseEntity<ApiResponse<ActivitySummaryDto>> getTodaySummary(
            @AuthenticationPrincipal UserDetails userDetails) {
        ActivitySummaryDto summary = activityService.getTodaySummary(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    /**
     * GET /api/activity/history?page=0&size=20
     * Returns paginated activity history.
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<Page<ActivityDto>>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ActivityDto> history = activityService.getHistory(userDetails.getUsername(), page, size);
        return ResponseEntity.ok(ApiResponse.success(history));
    }
}
