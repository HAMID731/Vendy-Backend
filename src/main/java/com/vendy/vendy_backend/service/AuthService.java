package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.config.JwtService;
import com.vendy.vendy_backend.dto.request.LoginRequest;
import com.vendy.vendy_backend.dto.response.LoginResponse;
import com.vendy.vendy_backend.model.AccountStatus;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        if (!user.isEmailVerified()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Email not verified");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is not active");
        }

        String token = jwtService.generateToken(user.getId(), user.getAccountType().name());

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .accountType(user.getAccountType())
                .accountStatus(user.getAccountStatus())
                .emailVerified(user.isEmailVerified())
                .termsAccepted(user.isTermsAccepted())
                .build();
    }
}