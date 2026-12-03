package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.model.AccountStatus;
import com.vendy.vendy_backend.model.OtpCode;
import com.vendy.vendy_backend.model.OtpPurpose;
import com.vendy.vendy_backend.model.OtpStatus;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.OtpCodeRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VerificationService {

    private final UserRepository userRepository;
    private final OtpCodeRepository otpCodeRepository;

    public Map<String, Object> verifyEmail(String email, String code) {
        if (email == null || email.isBlank() || code == null || code.isBlank()) {
            throw new IllegalArgumentException("Email and OTP code are required");
        }

        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        OtpCode otp = otpCodeRepository
                .findByUserIdAndCodeAndPurposeAndStatus(
                        user.getId(),
                        code.trim(),
                        OtpPurpose.EMAIL_VERIFICATION,
                        OtpStatus.ACTIVE
                )
                .orElseThrow(() -> new IllegalArgumentException("Invalid or already used OTP"));

        LocalDateTime now = LocalDateTime.now();
        if (otp.getExpiresAt() != null && now.isAfter(otp.getExpiresAt())) {
            otp.setStatus(OtpStatus.EXPIRED);
            otpCodeRepository.save(otp);
            throw new IllegalArgumentException("OTP has expired");
        }

        otp.setStatus(OtpStatus.USED);
        otpCodeRepository.save(otp);

        user.setEmailVerified(true);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setUpdatedAt(now);
        userRepository.save(user);

        return Map.of(
                "message", "Email verified successfully",
                "userId", user.getId(),
                "email", user.getEmail(),
                "emailVerified", user.isEmailVerified(),
                "accountStatus", user.getAccountStatus().name()
        );
    }

    public Map<String, Object> acceptTerms(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        String normalizedEmail = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        LocalDateTime now = LocalDateTime.now();
        user.setTermsAccepted(true);
        user.setTermsAcceptedAt(now);
        user.setUpdatedAt(now);
        userRepository.save(user);

        return Map.of(
                "message", "License agreement accepted",
                "userId", user.getId(),
                "termsAccepted", user.isTermsAccepted()
        );
    }
}