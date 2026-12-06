package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.dto.request.PaymentRequest;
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
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentRequestService {

    private final PaymentRequestRepository paymentRequestRepository;
    private final UserRepository userRepository;

    public PaymentRequestResponse createPaymentRequest(String requesterId, PaymentRequest request) {
        if (requesterId == null || requesterId.isBlank()) {
            throw new IllegalArgumentException("Requester ID is required");
        }
        if (request == null) {
            throw new IllegalArgumentException("Payment request payload is required");
        }
        if (request.getRecipientPhone() == null || request.getRecipientPhone().isBlank()) {
            throw new IllegalArgumentException("Recipient phone is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        User requester = userRepository.findById(requesterId.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        AccountType accountType = resolveAccountType(requester);
        String displayName = resolveRequesterDisplayName(requester, accountType);

        String description = (request.getDescription() != null && !request.getDescription().isBlank())
                ? request.getDescription().trim()
                : null;

        String invoiceReference = (request.getInvoiceReference() != null && !request.getInvoiceReference().isBlank())
                ? request.getInvoiceReference().trim()
                : null;

        if (accountType == AccountType.BUSINESS && description == null && invoiceReference == null) {
            throw new IllegalArgumentException("Business payment requests require a description or invoice reference");
        }

        PaymentRequestRecord record = PaymentRequestRecord.builder()
                .requesterId(requester.getId())
                .accountType(accountType)
                .requesterDisplayName(displayName)
                .recipientPhone(request.getRecipientPhone().trim())
                .amount(request.getAmount())
                .description(description)
                .invoiceReference(invoiceReference)
                .status(PaymentRequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        PaymentRequestRecord saved = paymentRequestRepository.save(record);
        return toResponse(saved);
    }

    public List<PaymentRequestResponse> getPaymentRequests(String requesterId, PaymentRequestStatus status) {
        if (requesterId == null || requesterId.isBlank()) {
            throw new IllegalArgumentException("Requester ID is required");
        }

        List<PaymentRequestRecord> records = (status != null)
                ? paymentRequestRepository.findByRequesterIdAndStatusOrderByCreatedAtDesc(requesterId.trim(), status)
                : paymentRequestRepository.findByRequesterIdOrderByCreatedAtDesc(requesterId.trim());

        return records.stream().map(this::toResponse).toList();
    }

    private AccountType resolveAccountType(User user) {
        return user.getAccountType() != null ? user.getAccountType() : AccountType.INDIVIDUAL;
    }

    private String resolveRequesterDisplayName(User user, AccountType accountType) {
        if (accountType == AccountType.BUSINESS) {
            if (user.getBusinessName() != null && !user.getBusinessName().isBlank()) {
                return user.getBusinessName().trim();
            }
            throw new IllegalArgumentException("Business name is not configured for this business account");
        }

        String first = user.getFirstName() != null ? user.getFirstName().trim() : "";
        String last = user.getLastName() != null ? user.getLastName().trim() : "";
        String fullName = (first + " " + last).trim();
        return !fullName.isBlank() ? fullName : user.getEmail();
    }

    private PaymentRequestResponse toResponse(PaymentRequestRecord record) {
        return PaymentRequestResponse.builder()
                .id(record.getId())
                .accountType(record.getAccountType())
                .requesterDisplayName(record.getRequesterDisplayName())
                .recipientPhone(record.getRecipientPhone())
                .amount(record.getAmount())
                .description(record.getDescription())
                .invoiceReference(record.getInvoiceReference())
                .status(record.getStatus())
                .createdAt(record.getCreatedAt())
                .build();
    }
}