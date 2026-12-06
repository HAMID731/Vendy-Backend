package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.config.JwtService;
import com.vendy.vendy_backend.dto.request.LoginRequest;
import com.vendy.vendy_backend.dto.response.LoginResponse;
import com.vendy.vendy_backend.model.AccountStatus;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.UserRepository;
import com.vendy.vendy_backend.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User validActiveUser() {
        User user = new User();
        user.setId("user-101");
        user.setEmail("hamid@vendy.com");
        user.setPassword("hashed-password");
        user.setAccountType(AccountType.BUSINESS);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setEmailVerified(true);
        user.setTermsAccepted(true);
        return user;
    }

    private LoginRequest loginRequest(String email, String password) {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(password);
        return req;
    }

    @Test
    void login_normalizesEmailAndReturnsLoginResponseWhenValid() {
        User user = validActiveUser();
        when(userRepository.findByEmail("hamid@vendy.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed-password")).thenReturn(true);
        when(jwtService.generateToken("user-101", "BUSINESS")).thenReturn("jwt-token-xyz");

        LoginResponse response = authService.login(loginRequest("  HAMID@VENDY.COM ", "secret123"));

        assertEquals("jwt-token-xyz", response.getToken());
        assertEquals("user-101", response.getUserId());
        assertEquals("hamid@vendy.com", response.getEmail());
        assertEquals(AccountType.BUSINESS, response.getAccountType());
        assertEquals(AccountStatus.ACTIVE, response.getAccountStatus());
        assertTrue(response.isEmailVerified());
        assertTrue(response.isTermsAccepted());
        verify(userRepository).findByEmail("hamid@vendy.com");
        verify(jwtService).generateToken("user-101", "BUSINESS");
    }

    @Test
    void login_throwsUnauthorizedWhenUserNotFound() {
        when(userRepository.findByEmail("missing@vendy.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(loginRequest("missing@vendy.com", "secret123"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid email or password", ex.getReason());
        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void login_throwsUnauthorizedWhenPasswordDoesNotMatch() {
        User user = validActiveUser();
        when(userRepository.findByEmail("hamid@vendy.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed-password")).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(loginRequest("hamid@vendy.com", "wrong"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid email or password", ex.getReason());
        verify(jwtService, never()).generateToken(anyString(), anyString());
    }

    @Test
    void login_throwsForbiddenWhenEmailNotVerified() {
        User user = validActiveUser();
        user.setEmailVerified(false);
        when(userRepository.findByEmail("hamid@vendy.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed-password")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(loginRequest("hamid@vendy.com", "secret123"))
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        assertEquals("Email not verified", ex.getReason());
        verify(jwtService, never()).generateToken(anyString(), anyString());
    }

    @Test
    void login_throwsForbiddenWhenAccountIsNotActive() {
        User user = validActiveUser();
        user.setAccountStatus(AccountStatus.PENDING_VERIFICATION);
        when(userRepository.findByEmail("hamid@vendy.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed-password")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(loginRequest("hamid@vendy.com", "secret123"))
        );

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        assertEquals("Account is not active", ex.getReason());
        verify(jwtService, never()).generateToken(anyString(), anyString());
    }
}