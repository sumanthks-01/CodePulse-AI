package com.codepulse.api.controller;

import com.codepulse.api.dto.ApiResponse;
import com.codepulse.api.dto.streak.StreakDto;
import com.codepulse.api.entity.Streak;
import com.codepulse.api.entity.User;
import com.codepulse.api.repository.UserRepository;
import com.codepulse.api.service.StreakService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * StreakController — handles /api/streak/** endpoints.
 */
@RestController
@RequestMapping("/api/streak")
public class StreakController {

    private final StreakService streakService;
    private final UserRepository userRepository;

    public StreakController(StreakService streakService, UserRepository userRepository) {
        this.streakService  = streakService;
        this.userRepository = userRepository;
    }

    /**
     * GET /api/streak/current
     * Returns the current user's streak data.
     */
    @GetMapping("/current")
    public ResponseEntity<ApiResponse<StreakDto>> getCurrentStreak(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = findUser(userDetails.getUsername());
        Streak streak = streakService.getStreak(user);
        return ResponseEntity.ok(ApiResponse.success(toDto(streak)));
    }

    // ---- Private helpers ----

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private StreakDto toDto(Streak s) {
        return StreakDto.builder()
                .currentStreak(s.getCurrentStreak())
                .bestStreak(s.getBestStreak())
                .lastActiveDate(s.getLastActiveDate())
                .totalActiveDays(s.getTotalActiveDays())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
