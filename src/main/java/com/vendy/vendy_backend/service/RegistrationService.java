package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.dto.request.RegisterRequest;
import com.vendy.vendy_backend.dto.response.RegisterResponse;
import com.vendy.vendy_backend.model.AccountStatus;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.OtpPurpose;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public RegisterResponse register(RegisterRequest request) {
        AccountType accountType = parseAccountType(request.getAccountType());
        if (accountType == AccountType.BUSINESS) {
            return registerBusiness(request);
        }
        return registerIndividual(request);
    }

    public RegisterResponse registerIndividual(RegisterRequest request) {
        validateCommonFields(request);
        if (request.getFirstName() == null || request.getFirstName().isBlank()
                || request.getLastName() == null || request.getLastName().isBlank()) {
            throw new IllegalArgumentException("First name and last name are required for individual accounts");
        }

        User user = buildBaseUser(request, AccountType.INDIVIDUAL);
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setBusinessName(null);

        return saveAndSendOtp(user);
    }

    public RegisterResponse registerBusiness(RegisterRequest request) {
        validateCommonFields(request);
        if (request.getBusinessName() == null || request.getBusinessName().isBlank()) {
            throw new IllegalArgumentException("Business name is required for business accounts");
        }

        User user = buildBaseUser(request, AccountType.BUSINESS);
        user.setBusinessName(request.getBusinessName().trim());
        user.setFirstName(null);
        user.setLastName(null);

        return saveAndSendOtp(user);
    }

    private void validateCommonFields(RegisterRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (request.getPhoneNumber() == null || request.getPhoneNumber().isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (request.getConfirmPassword() == null || !request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedPhone = request.getPhoneNumber().trim();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email already registered");
        }
        if (userRepository.existsByPhoneNumber(normalizedPhone)) {
            throw new IllegalArgumentException("Phone number already registered");
        }
    }

    private User buildBaseUser(RegisterRequest request, AccountType accountType) {
        LocalDateTime now = LocalDateTime.now();
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedPhone = request.getPhoneNumber().trim();

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPhoneNumber(normalizedPhone);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAccountType(accountType);
        user.setAccountStatus(AccountStatus.PENDING_VERIFICATION);
        user.setEmailVerified(false);
        user.setPhoneVerified(false);
        user.setTermsAccepted(false);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return user;
    }

    private RegisterResponse saveAndSendOtp(User user) {
        User savedUser = userRepository.save(user);
        otpService.createOtp(savedUser.getId(), OtpPurpose.EMAIL_VERIFICATION);
        return new RegisterResponse(
                "Registration successful. OTP verification required.",
                savedUser.getId(),
                savedUser.getEmail()
        );
    }

    private AccountType parseAccountType(String rawType) {
        if (rawType == null || rawType.isBlank()) {
            throw new IllegalArgumentException("Account type is required");
        }
        String cleaned = rawType.trim().toUpperCase();
        if ("CUSTOMER".equals(cleaned)) {
            return AccountType.INDIVIDUAL;
        }
        return AccountType.valueOf(cleaned);
    }
}