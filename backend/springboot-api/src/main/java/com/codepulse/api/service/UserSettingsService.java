package com.codepulse.api.service;

import com.codepulse.api.dto.settings.UpdateSettingsRequest;
import com.codepulse.api.dto.settings.UserSettingsDto;
import com.codepulse.api.entity.User;
import com.codepulse.api.entity.UserSettings;
import com.codepulse.api.repository.UserRepository;
import com.codepulse.api.repository.UserSettingsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserSettingsService {

    private static final Logger log = LoggerFactory.getLogger(UserSettingsService.class);

    private final UserRepository userRepository;
    private final UserSettingsRepository settingsRepository;

    public UserSettingsService(UserRepository userRepository,
                               UserSettingsRepository settingsRepository) {
        this.userRepository  = userRepository;
        this.settingsRepository = settingsRepository;
    }

    public UserSettingsDto getSettings(String email) {
        User user = findUser(email);
        UserSettings settings = getOrCreate(user);
        return toDto(settings);
    }

    @Transactional
    public UserSettingsDto updateSettings(String email, UpdateSettingsRequest request) {
        User user = findUser(email);
        UserSettings settings = getOrCreate(user);

        if (StringUtils.hasText(request.getAiProvider())) {
            settings.setAiProvider(request.getAiProvider());
        }
        if (request.getAiApiKey() != null) {
            settings.setAiApiKey(request.getAiApiKey().isBlank() ? null : request.getAiApiKey());
        }
        if (request.getAiBaseUrl() != null) {
            settings.setAiBaseUrl(request.getAiBaseUrl().isBlank() ? null : request.getAiBaseUrl());
        }
        if (StringUtils.hasText(request.getAiModel())) {
            settings.setAiModel(request.getAiModel());
        }
        if (request.getMinDailyMinutes() != null) {
            settings.setMinDailyMinutes(request.getMinDailyMinutes());
        }
        if (request.getMinDailyEvents() != null) {
            settings.setMinDailyEvents(request.getMinDailyEvents());
        }
        if (StringUtils.hasText(request.getTheme())) {
            settings.setTheme(request.getTheme());
        }

        settings = settingsRepository.save(settings);
        log.info("Settings updated for user: {}", email);
        return toDto(settings);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }

    private UserSettings getOrCreate(User user) {
        return settingsRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserSettings s = UserSettings.builder().user(user).build();
                    return settingsRepository.save(s);
                });
    }

    private UserSettingsDto toDto(UserSettings s) {
        return UserSettingsDto.builder()
                .aiProvider(s.getAiProvider())
                .aiApiKeySet(StringUtils.hasText(s.getAiApiKey()))
                .aiBaseUrl(s.getAiBaseUrl())
                .aiModel(s.getAiModel())
                .minDailyMinutes(s.getMinDailyMinutes())
                .minDailyEvents(s.getMinDailyEvents())
                .theme(s.getTheme())
                .build();
    }
}
