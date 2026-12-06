package com.vendy.vendy_backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "payment_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequestRecord {

    @Id
    private String id;

    private String requesterId;
    private AccountType accountType;
    private String requesterDisplayName;
    private String recipientPhone;
    private BigDecimal amount;
    private String description;
    private String invoiceReference;
    private PaymentRequestStatus status;
    private LocalDateTime createdAt;
}