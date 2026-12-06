package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.dto.request.ForgotPasswordRequest;
import com.vendy.vendy_backend.dto.request.ResetPasswordRequest;
import com.vendy.vendy_backend.dto.response.MessageResponse;
import com.vendy.vendy_backend.model.OtpCode;
import com.vendy.vendy_backend.model.OtpPurpose;
import com.vendy.vendy_backend.model.OtpStatus;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.OtpCodeRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepository;
    private final OtpCodeRepository otpCodeRepository;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;

    public MessageResponse initiateForgotPassword(ForgotPasswordRequest request) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        otpService.createOtp(user.getId(), OtpPurpose.PASSWORD_RESET);

        return new MessageResponse("Password reset OTP sent to your email");
    }

    public MessageResponse verifyResetOtp(String email, String code) {
        if (email == null || email.isBlank() || code == null || code.isBlank()) {
            throw new IllegalArgumentException("Email and OTP code are required");
        }

        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        validateActiveOtp(user.getId(), code.trim());

        return new MessageResponse("OTP verified successfully");
    }

    public MessageResponse resetPassword(ResetPasswordRequest request) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (request.getCode() == null || request.getCode().isBlank()) {
            throw new IllegalArgumentException("OTP code is required");
        }
        if (request.getNewPassword() == null || request.getNewPassword().isBlank()) {
            throw new IllegalArgumentException("New password is required");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        OtpCode otpCode = validateActiveOtp(user.getId(), request.getCode().trim());

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        otpCode.setStatus(OtpStatus.USED);
        otpCodeRepository.save(otpCode);

        return new MessageResponse("Password reset was successful");
    }

    private OtpCode validateActiveOtp(String userId, String code) {
        OtpCode otpCode = otpCodeRepository
                .findByUserIdAndCodeAndPurposeAndStatus(
                        userId, code, OtpPurpose.PASSWORD_RESET, OtpStatus.ACTIVE
                )
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP code"));

        if (otpCode.getExpiresAt() != null && otpCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired OTP code");
        }

        return otpCode;
    }
}