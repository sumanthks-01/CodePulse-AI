package com.codepulse.api.controller;

import com.codepulse.api.dto.ApiResponse;
import com.codepulse.api.dto.settings.UpdateSettingsRequest;
import com.codepulse.api.dto.settings.UserSettingsDto;
import com.codepulse.api.service.UserSettingsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final UserSettingsService settingsService;

    public SettingsController(UserSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<UserSettingsDto>> getSettings(
            @AuthenticationPrincipal UserDetails userDetails) {
        UserSettingsDto settings = settingsService.getSettings(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(settings));
    }

    @PatchMapping
    public ResponseEntity<ApiResponse<UserSettingsDto>> updateSettings(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateSettingsRequest request) {
        UserSettingsDto settings = settingsService.updateSettings(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Settings updated.", settings));
    }
}
