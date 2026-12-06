package com.vendy.vendy_backend.controller;

import com.vendy.vendy_backend.dto.request.*;
import com.vendy.vendy_backend.dto.response.LoginResponse;
import com.vendy.vendy_backend.dto.response.MessageResponse;
import com.vendy.vendy_backend.dto.response.RegisterResponse;
import com.vendy.vendy_backend.service.AuthService;
import com.vendy.vendy_backend.service.PasswordResetService;
import com.vendy.vendy_backend.service.RegistrationService;
import com.vendy.vendy_backend.service.VerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegistrationService registrationService;
    private final VerificationService verificationService;
    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registrationService.register(request));
    }

    @PostMapping("/register/individual")
    public ResponseEntity<RegisterResponse> registerIndividual(@RequestBody RegisterRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registrationService.registerIndividual(request));
    }

    @PostMapping("/register/business")
    public ResponseEntity<RegisterResponse> registerBusiness(@RequestBody RegisterRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registrationService.registerBusiness(request));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody VerifyEmailRequest request) {
        return ResponseEntity.ok(verificationService.verifyEmail(request.getEmail(), request.getCode()));
    }

    @PostMapping("/accept-terms")
    public ResponseEntity<?> acceptTerms(@RequestBody AcceptTermsRequest request) {
        return ResponseEntity.ok(verificationService.acceptTerms(request.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(passwordResetService.initiateForgotPassword(request));
    }

    @PostMapping("/verify-reset-otp")
    public ResponseEntity<MessageResponse> verifyResetOtp(@RequestParam String email, @RequestParam String code) {
        return ResponseEntity.ok(passwordResetService.verifyResetOtp(email, code));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(passwordResetService.resetPassword(request));
    }
}