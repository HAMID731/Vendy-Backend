package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.model.OtpCode;
import com.vendy.vendy_backend.model.OtpPurpose;
import com.vendy.vendy_backend.model.OtpStatus;
import com.vendy.vendy_backend.repository.OtpCodeRepository;
import com.vendy.vendy_backend.service.OtpService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    @Mock
    private OtpCodeRepository otpCodeRepository;

    @InjectMocks
    private OtpService otpService;

    @Test
    void generateOtp_returnsSixDigitNumericStringInRange() {
        for (int i = 0; i < 50; i++) {
            String code = otpService.generateOtp();
            assertNotNull(code);
            assertEquals(6, code.length());
            assertTrue(code.matches("\\d{6}"));
            int value = Integer.parseInt(code);
            assertTrue(value >= 100000 && value <= 999999);
        }
        verifyNoInteractions(otpCodeRepository);
    }

    @Test
    void createOtp_populatesFieldsWithFiveMinuteExpiryAndSaves() {
        LocalDateTime beforeCall = LocalDateTime.now();
        when(otpCodeRepository.save(any(OtpCode.class))).thenAnswer(inv -> inv.getArgument(0));

        OtpCode result = otpService.createOtp("user-101", OtpPurpose.REGISTRATION);

        LocalDateTime afterCall = LocalDateTime.now();

        ArgumentCaptor<OtpCode> captor = ArgumentCaptor.forClass(OtpCode.class);
        verify(otpCodeRepository, times(1)).save(captor.capture());
        OtpCode saved = captor.getValue();

        assertNotNull(result);
        assertSame(saved, result);
        assertEquals("user-101", saved.getUserId());
        assertEquals(OtpPurpose.REGISTRATION, saved.getPurpose());
        assertEquals(OtpStatus.ACTIVE, saved.getStatus());
        assertNotNull(saved.getCode());
        assertTrue(saved.getCode().matches("\\d{6}"));

        assertNotNull(saved.getCreatedAt());
        assertFalse(saved.getCreatedAt().isBefore(beforeCall));
        assertFalse(saved.getCreatedAt().isAfter(afterCall));

        assertNotNull(saved.getExpiresAt());
        assertFalse(saved.getExpiresAt().isBefore(saved.getCreatedAt().plusMinutes(5).minusSeconds(1)));
        assertFalse(saved.getExpiresAt().isAfter(afterCall.plusMinutes(5).plusSeconds(1)));
    }

    @Test
    void createOtp_supportsAllOtpPurposes() {
        when(otpCodeRepository.save(any(OtpCode.class))).thenAnswer(inv -> inv.getArgument(0));

        for (OtpPurpose purpose : OtpPurpose.values()) {
            OtpCode saved = otpService.createOtp("user-202", purpose);
            assertEquals("user-202", saved.getUserId());
            assertEquals(purpose, saved.getPurpose());
            assertEquals(OtpStatus.ACTIVE, saved.getStatus());
        }

        verify(otpCodeRepository, times(OtpPurpose.values().length)).save(any(OtpCode.class));
    }

    @Test
    void createOtp_generatesDistinctCodesAcrossCalls() {
        when(otpCodeRepository.save(any(OtpCode.class))).thenAnswer(inv -> inv.getArgument(0));

        OtpCode first = otpService.createOtp("user-101", OtpPurpose.EMAIL_VERIFICATION);
        OtpCode second = otpService.createOtp("user-101", OtpPurpose.EMAIL_VERIFICATION);

        assertNotEquals(first.getCode(), second.getCode());
    }

    @Test
    void createOtp_returnsRepositorySavedInstance() {
        OtpCode persisted = new OtpCode();
        persisted.setId("mongo-id-999");
        persisted.setUserId("user-101");
        persisted.setStatus(OtpStatus.ACTIVE);

        when(otpCodeRepository.save(any(OtpCode.class))).thenReturn(persisted);

        OtpCode result = otpService.createOtp("user-101", OtpPurpose.PASSWORD_RESET);

        assertEquals("mongo-id-999", result.getId());
    }
}