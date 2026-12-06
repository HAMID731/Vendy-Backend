package com.vendy.vendy_backend.dto.response;

import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequestResponse {
    private String id;
    private AccountType accountType;
    private String requesterDisplayName;
    private String recipientPhone;
    private BigDecimal amount;
    private String description;
    private String invoiceReference;
    private PaymentRequestStatus status;
    private LocalDateTime createdAt;
}