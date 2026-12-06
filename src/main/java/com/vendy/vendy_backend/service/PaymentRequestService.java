package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.dto.request.PaymentRequest;
import com.vendy.vendy_backend.dto.response.PaymentRequestResponse;
import com.vendy.vendy_backend.model.PaymentRequestRecord;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import com.vendy.vendy_backend.repository.PaymentRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentRequestService {

    private final PaymentRequestRepository paymentRequestRepository;

    public PaymentRequestResponse createPaymentRequest(String requesterId, PaymentRequest request) {
        if (requesterId == null || requesterId.isBlank()) {
            throw new IllegalArgumentException("Requester ID is required");
        }
        if (request == null) {
            throw new IllegalArgumentException("Payment request payload is required");
        }
        if (request.getRecipientPhone() == null || request.getRecipientPhone().isBlank()) {
            throw new IllegalArgumentException("Recipient phone number is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        String normalizedDescription = request.getDescription() != null
                ? request.getDescription().trim()
                : null;

        PaymentRequestRecord record = PaymentRequestRecord.builder()
                .requesterId(requesterId)
                .recipientPhone(request.getRecipientPhone().trim())
                .amount(request.getAmount())
                .description(normalizedDescription)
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
                ? paymentRequestRepository.findByRequesterIdAndStatusOrderByCreatedAtDesc(requesterId, status)
                : paymentRequestRepository.findByRequesterIdOrderByCreatedAtDesc(requesterId);

        return records.stream().map(this::toResponse).toList();
    }

    private PaymentRequestResponse toResponse(PaymentRequestRecord record) {
        return PaymentRequestResponse.builder()
                .id(record.getId())
                .recipientPhone(record.getRecipientPhone())
                .amount(record.getAmount())
                .description(record.getDescription())
                .status(record.getStatus())
                .createdAt(record.getCreatedAt())
                .build();
    }
}