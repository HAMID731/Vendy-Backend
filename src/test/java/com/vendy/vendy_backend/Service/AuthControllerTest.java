package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.controller.AuthController;
import com.vendy.vendy_backend.dto.request.AcceptTermsRequest;
import com.vendy.vendy_backend.dto.request.LoginRequest;
import com.vendy.vendy_backend.dto.request.RegisterRequest;
import com.vendy.vendy_backend.dto.request.VerifyEmailRequest;
import com.vendy.vendy_backend.dto.response.LoginResponse;
import com.vendy.vendy_backend.dto.response.RegisterResponse;
import com.vendy.vendy_backend.service.AuthService;
import com.vendy.vendy_backend.service.RegistrationService;
import com.vendy.vendy_backend.service.VerificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private RegistrationService registrationService;

    @Mock
    private VerificationService verificationService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void register_returnsCreatedAndDelegatesToRegistrationService() {
        RegisterRequest request = new RegisterRequest();
        RegisterResponse expected = mock(RegisterResponse.class);
        when(registrationService.register(request)).thenReturn(expected);

        ResponseEntity<RegisterResponse> response = authController.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(expected, response.getBody());
        verify(registrationService).register(request);
    }

    @Test
    void registerIndividual_returnsCreatedAndDelegatesToRegistrationService() {
        RegisterRequest request = new RegisterRequest();
        RegisterResponse expected = mock(RegisterResponse.class);
        when(registrationService.registerIndividual(request)).thenReturn(expected);

        ResponseEntity<RegisterResponse> response = authController.registerIndividual(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(expected, response.getBody());
        verify(registrationService).registerIndividual(request);
    }

    @Test
    void registerBusiness_returnsCreatedAndDelegatesToRegistrationService() {
        RegisterRequest request = new RegisterRequest();
        RegisterResponse expected = mock(RegisterResponse.class);
        when(registrationService.registerBusiness(request)).thenReturn(expected);

        ResponseEntity<RegisterResponse> response = authController.registerBusiness(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(expected, response.getBody());
        verify(registrationService).registerBusiness(request);
    }

    @Test
    void verifyEmail_returnsOkAndDelegatesEmailAndCode() {
        VerifyEmailRequest request = new VerifyEmailRequest();
        request.setEmail("hamid@vendy.com");
        request.setCode("654321");

        Map<String, Object> expected = Map.of(
                "message", "Email verified successfully",
                "emailVerified", true
        );
        when(verificationService.verifyEmail("hamid@vendy.com", "654321")).thenReturn(expected);

        ResponseEntity<?> response = authController.verifyEmail(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(verificationService).verifyEmail("hamid@vendy.com", "654321");
    }

    @Test
    void acceptTerms_returnsOkAndDelegatesEmail() {
        AcceptTermsRequest request = new AcceptTermsRequest();
        request.setEmail("hamid@vendy.com");

        Map<String, Object> expected = Map.of(
                "message", "License agreement accepted",
                "termsAccepted", true
        );
        when(verificationService.acceptTerms("hamid@vendy.com")).thenReturn(expected);

        ResponseEntity<?> response = authController.acceptTerms(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(verificationService).acceptTerms("hamid@vendy.com");
    }

    @Test
    void login_returnsOkAndDelegatesToAuthService() {
        LoginRequest request = new LoginRequest();
        LoginResponse expected = mock(LoginResponse.class);
        when(authService.login(request)).thenReturn(expected);

        ResponseEntity<LoginResponse> response = authController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());
        verify(authService).login(request);
    }
}
