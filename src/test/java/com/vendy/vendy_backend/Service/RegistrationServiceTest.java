package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.dto.request.RegisterRequest;
import com.vendy.vendy_backend.dto.response.RegisterResponse;
import com.vendy.vendy_backend.model.AccountStatus;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.OtpPurpose;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.UserRepository;
import com.vendy.vendy_backend.service.OtpService;
import com.vendy.vendy_backend.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private OtpService otpService;

    @InjectMocks
    private RegistrationService registrationService;

    private RegisterRequest baseBusinessRequest() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("  Store@Vendy.com ");
        req.setPhoneNumber(" 08012345678 ");
        req.setPassword("SecretPass123!");
        req.setConfirmPassword("SecretPass123!");
        req.setBusinessName(" Vendy Lagos Hub ");
        req.setAccountType("BUSINESS");
        return req;
    }

    @Test
    void registerBusiness_createsPendingUserAndTriggersOtp() {
        RegisterRequest req = baseBusinessRequest();
        when(userRepository.existsByEmail("store@vendy.com")).thenReturn(false);
        when(userRepository.existsByPhoneNumber("08012345678")).thenReturn(false);
        when(passwordEncoder.encode("SecretPass123!")).thenReturn("encodedPwd");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("user-101");
            return u;
        });

        RegisterResponse res = registrationService.registerBusiness(req);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();

        assertEquals("store@vendy.com", saved.getEmail());
        assertEquals("08012345678", saved.getPhoneNumber());
        assertEquals("Vendy Lagos Hub", saved.getBusinessName());
        assertEquals("encodedPwd", saved.getPassword());
        assertEquals(AccountType.BUSINESS, saved.getAccountType());
        assertEquals(AccountStatus.PENDING_VERIFICATION, saved.getAccountStatus());        assertFalse(saved.isEmailVerified());
        assertFalse(saved.isTermsAccepted());
        assertNotNull(res);
        verify(otpService).createOtp(eq("user-101"), eq(OtpPurpose.EMAIL_VERIFICATION));
    }

    @Test
    void registerIndividual_createsPendingUserWithNames() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail(" Hamid.Abari@Example.com ");
        req.setPhoneNumber(" 08098765432 ");
        req.setFirstName(" Hamid ");
        req.setLastName(" Abari ");
        req.setPassword("Pass12345!");
        req.setConfirmPassword("Pass12345!");
        req.setAccountType("INDIVIDUAL");

        when(userRepository.existsByEmail("hamid.abari@example.com")).thenReturn(false);
        when(userRepository.existsByPhoneNumber("08098765432")).thenReturn(false);
        when(passwordEncoder.encode("Pass12345!")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("user-202");
            return u;
        });

        registrationService.registerIndividual(req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("hamid.abari@example.com", captor.getValue().getEmail());
        assertEquals("Hamid", captor.getValue().getFirstName());
        assertEquals("Abari", captor.getValue().getLastName());
        assertEquals(AccountType.INDIVIDUAL, captor.getValue().getAccountType());
        verify(otpService).createOtp("user-202", OtpPurpose.EMAIL_VERIFICATION);
    }

    @Test
    void register_throwsWhenPasswordsDoNotMatch() {
        RegisterRequest req = baseBusinessRequest();
        req.setConfirmPassword("DifferentPass123!");

        assertThrows(IllegalArgumentException.class, () -> registrationService.registerBusiness(req));

        verify(userRepository, never()).save(any());
        verify(otpService, never()).createOtp(any(), any());
    }

    @Test
    void register_throwsWhenEmailAlreadyExists() {
        RegisterRequest req = baseBusinessRequest();
        when(userRepository.existsByEmail("store@vendy.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> registrationService.registerBusiness(req));

        verify(userRepository, never()).save(any());
        verify(otpService, never()).createOtp(any(), any());
    }

    @Test
    void register_throwsWhenPhoneNumberAlreadyExists() {
        RegisterRequest req = baseBusinessRequest();
        when(userRepository.existsByEmail("store@vendy.com")).thenReturn(false);
        when(userRepository.existsByPhoneNumber("08012345678")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> registrationService.registerBusiness(req));

        verify(userRepository, never()).save(any());
        verify(otpService, never()).createOtp(any(), any());
    }

    @Test
    void register_throwsWhenEmailIsBlankOrNull() {
        RegisterRequest req = baseBusinessRequest();
        req.setEmail("   ");

        assertThrows(IllegalArgumentException.class, () -> registrationService.registerBusiness(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_throwsWhenPhoneNumberIsBlankOrNull() {
        RegisterRequest req = baseBusinessRequest();
        req.setPhoneNumber("");

        assertThrows(IllegalArgumentException.class, () -> registrationService.registerBusiness(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_throwsWhenBusinessNameIsMissingForBusinessAccount() {
        RegisterRequest req = baseBusinessRequest();
        req.setBusinessName("  ");

        assertThrows(IllegalArgumentException.class, () -> registrationService.registerBusiness(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_throwsWhenFirstOrLastNameMissingForIndividualAccount() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("test@example.com");
        req.setPhoneNumber("08011112222");
        req.setFirstName("");
        req.setLastName("Doe");
        req.setPassword("Pass12345!");
        req.setConfirmPassword("Pass12345!");

        assertThrows(IllegalArgumentException.class, () -> registrationService.registerIndividual(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_throwsWhenAccountTypeIsInvalidOrUnsupported() {
        RegisterRequest req = baseBusinessRequest();
        req.setAccountType("UNKNOWN_TYPE");

        assertThrows(IllegalArgumentException.class, () -> registrationService.register(req));
        verify(userRepository, never()).save(any());
    }
}