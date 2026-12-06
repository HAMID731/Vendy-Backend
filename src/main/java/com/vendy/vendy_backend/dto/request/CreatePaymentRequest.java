package com.vendy.vendy_backend.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreatePaymentRequest {
    private BigDecimal amount;
    private String recipientPhone;
    private String description;
}