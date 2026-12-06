package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.model.AccountStatus;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.OtpCode;
import com.vendy.vendy_backend.model.OtpPurpose;
import com.vendy.vendy_backend.model.OtpStatus;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.OtpCodeRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import com.vendy.vendy_backend.service.VerificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VerificationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private OtpCodeRepository otpCodeRepository;

    @InjectMocks
    private VerificationService verificationService;

    private User pendingUser() {
        User user = new User();
        user.setId("user-101");
        user.setFirstName("Hamid");
        user.setLastName("Abari");
        user.setEmail("hamid@vendy.com");
        user.setPassword("encodedPwd");
        user.setAccountType(AccountType.BUSINESS);
        user.setAccountStatus(AccountStatus.PENDING_VERIFICATION);
        user.setEmailVerified(false);
        user.setTermsAccepted(false);
        return user;
    }

    private OtpCode activeOtp(String code) {
        OtpCode otp = new OtpCode();
        otp.setId("otp-101");
        otp.setUserId("user-101");
        otp.setCode(code);
        otp.setPurpose(OtpPurpose.EMAIL_VERIFICATION);
        otp.setStatus(OtpStatus.ACTIVE);
        otp.setCreatedAt(LocalDateTime.now().minusMinutes(1));
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        return otp;
    }

    @Test
    void verifyEmail_normalizesInputMarksOtpUsedAndActivatesUser() {
        User user = pendingUser();
        OtpCode otp = activeOtp("654321");

        when(userRepository.findByEmail("hamid@vendy.com")).thenReturn(Optional.of(user));
        when(otpCodeRepository.findByUserIdAndCodeAndPurposeAndStatus(
                "user-101", "654321", OtpPurpose.EMAIL_VERIFICATION, OtpStatus.ACTIVE))
                .thenReturn(Optional.of(otp));
        when(otpCodeRepository.save(any(OtpCode.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String, Object> response = verificationService.verifyEmail("  HAMID@VENDY.COM  ", " 654321 ");

        assertEquals(OtpStatus.USED, otp.getStatus());
        assertTrue(user.isEmailVerified());
        assertEquals(AccountStatus.ACTIVE, user.getAccountStatus());
        assertNotNull(user.getUpdatedAt());

        assertEquals("Email verified successfully", response.get("message"));
        assertEquals("user-101", response.get("userId"));
        assertEquals("hamid@vendy.com", response.get("email"));
        assertEquals(true, response.get("emailVerified"));
        assertEquals("ACTIVE", response.get("accountStatus"));

        verify(userRepository).findByEmail("hamid@vendy.com");
        verify(otpCodeRepository).findByUserIdAndCodeAndPurposeAndStatus(
                "user-101", "654321", OtpPurpose.EMAIL_VERIFICATION, OtpStatus.ACTIVE);
        verify(otpCodeRepository).save(otp);
        verify(userRepository).save(user);
    }

    @Test
    void verifyEmail_throwsIllegalArgumentWhenEmailOrCodeIsNullOrBlank() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> verificationService.verifyEmail(null, "654321")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> verificationService.verifyEmail("   ", "654321")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> verificationService.verifyEmail("hamid@vendy.com", null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> verificationService.verifyEmail("hamid@vendy.com", "  "))
        );
        verifyNoInteractions(userRepository, otpCodeRepository);
    }

    @Test
    void verifyEmail_throwsIllegalArgumentWhenUserNotFound() {
        when(userRepository.findByEmail("missing@vendy.com")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.verifyEmail("missing@vendy.com", "654321")
        );

        assertEquals("User not found", ex.getMessage());
        verifyNoInteractions(otpCodeRepository);
        verify(userRepository, never()).save(any());
    }

    @Test
    void verifyEmail_throwsIllegalArgumentWhenOtpNotFound() {
        User user = pendingUser();
        when(userRepository.findByEmail("hamid@vendy.com")).thenReturn(Optional.of(user));
        when(otpCodeRepository.findByUserIdAndCodeAndPurposeAndStatus(
                "user-101", "999999", OtpPurpose.EMAIL_VERIFICATION, OtpStatus.ACTIVE))
                .thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.verifyEmail("hamid@vendy.com", "999999")
        );

        assertEquals("Invalid or already used OTP", ex.getMessage());
        assertFalse(user.isEmailVerified());
        verify(userRepository, never()).save(any());
    }

    @Test
    void verifyEmail_marksOtpExpiredAndThrowsIllegalArgumentWhenExpired() {
        User user = pendingUser();
        OtpCode otp = activeOtp("654321");
        otp.setExpiresAt(LocalDateTime.now().minusSeconds(5));

        when(userRepository.findByEmail("hamid@vendy.com")).thenReturn(Optional.of(user));
        when(otpCodeRepository.findByUserIdAndCodeAndPurposeAndStatus(
                "user-101", "654321", OtpPurpose.EMAIL_VERIFICATION, OtpStatus.ACTIVE))
                .thenReturn(Optional.of(otp));
        when(otpCodeRepository.save(any(OtpCode.class))).thenAnswer(inv -> inv.getArgument(0));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.verifyEmail("hamid@vendy.com", "654321")
        );

        assertEquals("OTP has expired", ex.getMessage());
        assertEquals(OtpStatus.EXPIRED, otp.getStatus());
        assertFalse(user.isEmailVerified());
        assertEquals(AccountStatus.PENDING_VERIFICATION, user.getAccountStatus());
        verify(otpCodeRepository).save(otp);
        verify(userRepository, never()).save(any());
    }

    @Test
    void acceptTerms_normalizesEmailUpdatesFlagsAndReturnsResponse() {
        User user = pendingUser();
        when(userRepository.findByEmail("hamid@vendy.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String, Object> response = verificationService.acceptTerms("  HAMID@VENDY.COM ");

        assertTrue(user.isTermsAccepted());
        assertNotNull(user.getTermsAcceptedAt());
        assertNotNull(user.getUpdatedAt());

        assertEquals("License agreement accepted", response.get("message"));
        assertEquals("user-101", response.get("userId"));
        assertEquals(true, response.get("termsAccepted"));

        verify(userRepository).findByEmail("hamid@vendy.com");
        verify(userRepository).save(user);
    }

    @Test
    void acceptTerms_throwsIllegalArgumentWhenEmailIsNullOrBlank() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> verificationService.acceptTerms(null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> verificationService.acceptTerms("   "))
        );
        verifyNoInteractions(userRepository);
    }

    @Test
    void acceptTerms_throwsIllegalArgumentWhenUserNotFound() {
        when(userRepository.findByEmail("unknown@vendy.com")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> verificationService.acceptTerms("unknown@vendy.com")
        );

        assertEquals("User not found", ex.getMessage());
        verify(userRepository, never()).save(any());
    }
}