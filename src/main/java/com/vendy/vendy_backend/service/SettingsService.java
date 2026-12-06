package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.dto.request.ChangePasswordRequest;
import com.vendy.vendy_backend.dto.request.PayoutAccountRequest;
import com.vendy.vendy_backend.dto.request.UpdateProfileRequest;
import com.vendy.vendy_backend.dto.response.MessageResponse;
import com.vendy.vendy_backend.dto.response.SettingsResponse;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.PayoutAccount;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.PayoutAccountRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private final UserRepository userRepository;
    private final PayoutAccountRepository payoutAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public SettingsResponse getSettings(String userId) {
        User user = getUserOrThrow(userId);
        PayoutAccount payout = payoutAccountRepository.findByUserId(userId).orElse(null);
        return buildSettingsResponse(user, payout);
    }

    public SettingsResponse updateProfile(String userId, UpdateProfileRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Profile update payload is required");
        }

        User user = getUserOrThrow(userId);
        AccountType accountType = resolveAccountType(user);

        if (accountType == AccountType.BUSINESS) {
            updateBusinessProfile(user, request);
        } else {
            updateIndividualProfile(user, request);
        }

        if (request.getPhoneNumber() != null) {
            String trimmedPhone = request.getPhoneNumber().trim();
            if (trimmedPhone.isBlank()) {
                throw new IllegalArgumentException("Phone number cannot be blank");
            }
            user.setPhoneNumber(trimmedPhone);
        }

        user.setUpdatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        PayoutAccount payout = payoutAccountRepository.findByUserId(userId).orElse(null);
        return buildSettingsResponse(savedUser, payout);
    }

    private void updateIndividualProfile(User user, UpdateProfileRequest request) {
        if (request.getFirstName() != null) {
            String trimmedFirst = request.getFirstName().trim();
            if (trimmedFirst.isBlank()) {
                throw new IllegalArgumentException("First name cannot be blank");
            }
            user.setFirstName(trimmedFirst);
        }
        if (request.getLastName() != null) {
            String trimmedLast = request.getLastName().trim();
            if (trimmedLast.isBlank()) {
                throw new IllegalArgumentException("Last name cannot be blank");
            }
            user.setLastName(trimmedLast);
        }
        user.setBusinessName(null);
    }

    private void updateBusinessProfile(User user, UpdateProfileRequest request) {
        if (request.getBusinessName() == null || request.getBusinessName().isBlank()) {
            throw new IllegalArgumentException("Business name is required for business accounts");
        }
        user.setBusinessName(request.getBusinessName().trim());

        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            user.setFirstName(request.getFirstName().trim());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setLastName(request.getLastName().trim());
        }
    }

    public SettingsResponse savePayoutAccount(String userId, PayoutAccountRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Payout account payload is required");
        }
        if (request.getBankName() == null || request.getBankName().isBlank()) {
            throw new IllegalArgumentException("Bank name is required");
        }
        if (request.getAccountNumber() == null || request.getAccountNumber().isBlank()) {
            throw new IllegalArgumentException("Account number is required");
        }

        User user = getUserOrThrow(userId);
        AccountType accountType = resolveAccountType(user);
        String resolvedAccountName = resolvePayoutAccountName(user, accountType, request.getAccountName());

        PayoutAccount payout = payoutAccountRepository.findByUserId(userId)
                .orElse(PayoutAccount.builder().userId(userId).build());

        payout.setBankName(request.getBankName().trim());
        payout.setAccountNumber(request.getAccountNumber().trim());
        payout.setAccountName(resolvedAccountName);
        payout.setUpdatedAt(LocalDateTime.now());

        PayoutAccount savedPayout = payoutAccountRepository.save(payout);
        return buildSettingsResponse(user, savedPayout);
    }

    private String resolvePayoutAccountName(User user, AccountType accountType, String requestedAccountName) {
        if (requestedAccountName != null && !requestedAccountName.isBlank()) {
            return requestedAccountName.trim();
        }
        if (accountType == AccountType.BUSINESS) {
            if (user.getBusinessName() != null && !user.getBusinessName().isBlank()) {
                return user.getBusinessName().trim();
            }
            throw new IllegalArgumentException("Account name or business name is required for business payout accounts");
        }

        String fullName = buildIndividualName(user);
        if (!fullName.isBlank()) {
            return fullName;
        }
        throw new IllegalArgumentException("Account name is required");
    }

    private String buildIndividualName(User user) {
        String first = user.getFirstName() != null ? user.getFirstName().trim() : "";
        String last = user.getLastName() != null ? user.getLastName().trim() : "";
        return (first + " " + last).trim();
    }

    public MessageResponse changePassword(String userId, ChangePasswordRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Password change payload is required");
        }
        if (request.getCurrentPassword() == null || request.getCurrentPassword().isBlank()) {
            throw new IllegalArgumentException("Current password is required");
        }
        if (request.getNewPassword() == null || request.getNewPassword().isBlank()) {
            throw new IllegalArgumentException("New password is required");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New passwords do not match");
        }

        User user = getUserOrThrow(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        return new MessageResponse("Password updated successfully");
    }

    private AccountType resolveAccountType(User user) {
        return user.getAccountType() != null ? user.getAccountType() : AccountType.INDIVIDUAL;
    }

    private User getUserOrThrow(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private SettingsResponse buildSettingsResponse(User user, PayoutAccount payout) {
        return SettingsResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .accountType(resolveAccountType(user))
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .businessName(user.getBusinessName())
                .phoneNumber(user.getPhoneNumber())
                .bankName(payout != null ? payout.getBankName() : null)
                .accountNumber(payout != null ? payout.getAccountNumber() : null)
                .accountName(payout != null ? payout.getAccountName() : null)
                .build();
    }
}