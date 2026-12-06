package com.vendy.vendy_backend.controller;

import com.vendy.vendy_backend.dto.request.AcceptTermsRequest;
import com.vendy.vendy_backend.dto.request.LoginRequest;
import com.vendy.vendy_backend.dto.request.RegisterRequest;
import com.vendy.vendy_backend.dto.request.VerifyEmailRequest;
import com.vendy.vendy_backend.dto.response.LoginResponse;
import com.vendy.vendy_backend.dto.response.RegisterResponse;
import com.vendy.vendy_backend.service.AuthService;
import com.vendy.vendy_backend.service.RegistrationService;
import com.vendy.vendy_backend.service.VerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegistrationService registrationService;
    private final VerificationService verificationService;
    private final AuthService authService;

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
}