package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.dto.request.ForgotPasswordRequest;
import com.vendy.vendy_backend.dto.request.ResetPasswordRequest;
import com.vendy.vendy_backend.dto.response.MessageResponse;
import com.vendy.vendy_backend.model.OtpCode;
import com.vendy.vendy_backend.model.OtpPurpose;
import com.vendy.vendy_backend.model.OtpStatus;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.OtpCodeRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import com.vendy.vendy_backend.service.OtpService;
import com.vendy.vendy_backend.service.PasswordResetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OtpCodeRepository otpCodeRepository;

    @Mock
    private OtpService otpService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordResetService passwordResetService;

    private User user;
    private OtpCode activeOtp;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId("user-123");
        user.setEmail("makena@example.com");
        user.setPassword("oldEncodedPassword");

        activeOtp = new OtpCode();
        activeOtp.setId("otp-1");
        activeOtp.setUserId("user-123");
        activeOtp.setCode("482910");
        activeOtp.setPurpose(OtpPurpose.PASSWORD_RESET);
        activeOtp.setStatus(OtpStatus.ACTIVE);
        activeOtp.setCreatedAt(LocalDateTime.now().minusMinutes(1));
        activeOtp.setExpiresAt(LocalDateTime.now().plusMinutes(4));
    }

    @Test
    void initiateForgotPassword_normalizesEmailAndCreatesOtp() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("  MAKENA@EXAMPLE.COM  ");

        when(userRepository.findByEmail("makena@example.com")).thenReturn(Optional.of(user));

        MessageResponse response = passwordResetService.initiateForgotPassword(request);

        assertEquals("Password reset OTP sent to your email", response.getMessage());
        verify(otpService).createOtp("user-123", OtpPurpose.PASSWORD_RESET);
    }

    @Test
    void initiateForgotPassword_whenBlankEmail_throwsIllegalArgument() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("   ");

        assertThrows(IllegalArgumentException.class, () -> passwordResetService.initiateForgotPassword(request));
        verifyNoInteractions(userRepository, otpService);
    }

    @Test
    void initiateForgotPassword_whenUserMissing_throwsNotFound() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("missing@example.com");

        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> passwordResetService.initiateForgotPassword(request)
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verifyNoInteractions(otpService);
    }

    @Test
    void verifyResetOtp_whenValid_returnsSuccess() {
        when(userRepository.findByEmail("makena@example.com")).thenReturn(Optional.of(user));
        when(otpCodeRepository.findByUserIdAndCodeAndPurposeAndStatus(
                "user-123", "482910", OtpPurpose.PASSWORD_RESET, OtpStatus.ACTIVE
        )).thenReturn(Optional.of(activeOtp));

        MessageResponse response = passwordResetService.verifyResetOtp("makena@example.com", "482910");

        assertEquals("OTP verified successfully", response.getMessage());
    }

    @Test
    void verifyResetOtp_whenExpired_throwsIllegalArgument() {
        activeOtp.setExpiresAt(LocalDateTime.now().minusSeconds(10));
        when(userRepository.findByEmail("makena@example.com")).thenReturn(Optional.of(user));
        when(otpCodeRepository.findByUserIdAndCodeAndPurposeAndStatus(
                "user-123", "482910", OtpPurpose.PASSWORD_RESET, OtpStatus.ACTIVE
        )).thenReturn(Optional.of(activeOtp));

        assertThrows(
                IllegalArgumentException.class,
                () -> passwordResetService.verifyResetOtp("makena@example.com", "482910")
        );
    }

    @Test
    void resetPassword_updatesPasswordAndMarksOtpUsed() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("makena@example.com");
        request.setCode("482910");
        request.setNewPassword("NewStr0ngPass!");
        request.setConfirmPassword("NewStr0ngPass!");

        when(userRepository.findByEmail("makena@example.com")).thenReturn(Optional.of(user));
        when(otpCodeRepository.findByUserIdAndCodeAndPurposeAndStatus(
                "user-123", "482910", OtpPurpose.PASSWORD_RESET, OtpStatus.ACTIVE
        )).thenReturn(Optional.of(activeOtp));
        when(passwordEncoder.encode("NewStr0ngPass!")).thenReturn("encodedNewPass");

        MessageResponse response = passwordResetService.resetPassword(request);

        assertEquals("Password reset was successful", response.getMessage());
        assertEquals("encodedNewPass", user.getPassword());
        assertEquals(OtpStatus.USED, activeOtp.getStatus());
        verify(userRepository).save(user);
        verify(otpCodeRepository).save(activeOtp);
    }

    @Test
    void resetPassword_whenPasswordsDoNotMatch_throwsIllegalArgument() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("makena@example.com");
        request.setCode("482910");
        request.setNewPassword("NewStr0ngPass!");
        request.setConfirmPassword("DifferentPass!");

        assertThrows(IllegalArgumentException.class, () -> passwordResetService.resetPassword(request));
        verify(userRepository, never()).save(any());
        verify(otpCodeRepository, never()).save(any());
    }
}