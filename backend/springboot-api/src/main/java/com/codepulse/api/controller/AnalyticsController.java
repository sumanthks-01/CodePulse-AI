package com.codepulse.api.controller;

import com.codepulse.api.dto.ApiResponse;
import com.codepulse.api.dto.analytics.AnalyticsDto;
import com.codepulse.api.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * AnalyticsController — handles /api/analytics/** endpoints.
 */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /**
     * GET /api/analytics?days=7
     * Returns coding analytics for the last N days (7 or 30).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<AnalyticsDto>> getAnalytics(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "7") int days) {

        int safeDays = (days == 30) ? 30 : 7;
        AnalyticsDto data = analyticsService.getAnalytics(userDetails.getUsername(), safeDays);
        return ResponseEntity.ok(ApiResponse.success(data));
    }
}
