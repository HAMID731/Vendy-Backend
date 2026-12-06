package com.vendy.vendy_backend.controller;

import com.vendy.vendy_backend.dto.request.ChangePasswordRequest;
import com.vendy.vendy_backend.dto.request.PayoutAccountRequest;
import com.vendy.vendy_backend.dto.request.UpdateProfileRequest;
import com.vendy.vendy_backend.dto.response.MessageResponse;
import com.vendy.vendy_backend.dto.response.SettingsResponse;
import com.vendy.vendy_backend.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final SettingsService settingsService;

    @GetMapping
    public ResponseEntity<SettingsResponse> getSettings(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(settingsService.getSettings(userId));
    }

    @PutMapping("/profile")
    public ResponseEntity<SettingsResponse> updateProfile(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(settingsService.updateProfile(userId, request));
    }

    @PutMapping("/payout-account")
    public ResponseEntity<SettingsResponse> savePayoutAccount(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody PayoutAccountRequest request
    ) {
        return ResponseEntity.ok(settingsService.savePayoutAccount(userId, request));
    }

    @PutMapping("/password")
    public ResponseEntity<MessageResponse> changePassword(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody ChangePasswordRequest request
    ) {
        return ResponseEntity.ok(settingsService.changePassword(userId, request));
    }
}