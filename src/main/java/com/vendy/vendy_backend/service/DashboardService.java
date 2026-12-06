package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.dto.response.DashboardSummaryResponse;
import com.vendy.vendy_backend.dto.response.PaymentRequestResponse;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.PaymentRequestRecord;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.PaymentRequestRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PaymentRequestRepository paymentRequestRepository;
    private final UserRepository userRepository;

    public DashboardSummaryResponse getDashboardSummary(String userId, PaymentRequestStatus statusFilter) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }

        String trimmedUserId = userId.trim();
        User user = userRepository.findById(trimmedUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        AccountType accountType = resolveAccountType(user);
        String accountDisplayName = resolveAccountDisplayName(user, accountType);

        List<PaymentRequestRecord> allUserRecords =
                paymentRequestRepository.findByRequesterIdOrderByCreatedAtDesc(trimmedUserId);

        BigDecimal completedAmount = BigDecimal.ZERO;
        long completedCount = 0;
        BigDecimal pendingAmount = BigDecimal.ZERO;
        long pendingCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (PaymentRequestRecord record : allUserRecords) {
            BigDecimal amount = record.getAmount() != null ? record.getAmount() : BigDecimal.ZERO;
            totalAmount = totalAmount.add(amount);

            if (record.getStatus() == PaymentRequestStatus.COMPLETED) {
                completedAmount = completedAmount.add(amount);
                completedCount++;
            } else if (record.getStatus() == PaymentRequestStatus.PENDING) {
                pendingAmount = pendingAmount.add(amount);
                pendingCount++;
            }
        }

        List<PaymentRequestRecord> filteredRecords = (statusFilter != null)
                ? allUserRecords.stream()
                .filter(record -> record.getStatus() == statusFilter)
                .toList()
                : allUserRecords;

        List<PaymentRequestResponse> transactions = filteredRecords.stream()
                .map(record -> toTransactionResponse(record, accountType, accountDisplayName))
                .toList();

        return DashboardSummaryResponse.builder()
                .userId(user.getId())
                .accountType(accountType)
                .accountDisplayName(accountDisplayName)
                .completedAmount(completedAmount)
                .completedCount(completedCount)
                .pendingAmount(pendingAmount)
                .pendingCount(pendingCount)
                .totalAmount(totalAmount)
                .totalCount(allUserRecords.size())
                .recentTransactions(transactions)
                .build();
    }

    private AccountType resolveAccountType(User user) {
        return user.getAccountType() != null ? user.getAccountType() : AccountType.INDIVIDUAL;
    }

    private String resolveAccountDisplayName(User user, AccountType accountType) {
        if (accountType == AccountType.BUSINESS) {
            if (user.getBusinessName() != null && !user.getBusinessName().isBlank()) {
                return user.getBusinessName().trim();
            }
        }

        String first = user.getFirstName() != null ? user.getFirstName().trim() : "";
        String last = user.getLastName() != null ? user.getLastName().trim() : "";
        String fullName = (first + " " + last).trim();
        return !fullName.isBlank() ? fullName : user.getEmail();
    }

    private PaymentRequestResponse toTransactionResponse(
            PaymentRequestRecord record,
            AccountType fallbackAccountType,
            String fallbackDisplayName
    ) {
        AccountType recordAccountType = record.getAccountType() != null
                ? record.getAccountType()
                : fallbackAccountType;

        String displayName = (record.getRequesterDisplayName() != null && !record.getRequesterDisplayName().isBlank())
                ? record.getRequesterDisplayName().trim()
                : fallbackDisplayName;

        return PaymentRequestResponse.builder()
                .id(record.getId())
                .accountType(recordAccountType)
                .requesterDisplayName(displayName)
                .recipientPhone(record.getRecipientPhone())
                .amount(record.getAmount())
                .description(record.getDescription())
                .invoiceReference(record.getInvoiceReference())
                .status(record.getStatus())
                .createdAt(record.getCreatedAt())
                .build();
    }
}