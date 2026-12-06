package com.vendy.vendy_backend.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {
    private String recipientPhone;
    private BigDecimal amount;
    private String description;
    private String invoiceReference;
}