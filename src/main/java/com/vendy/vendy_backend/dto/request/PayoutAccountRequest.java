package com.vendy.vendy_backend.dto.request;

import lombok.Data;

@Data
public class PayoutAccountRequest {
    private String bankName;
    private String accountNumber;
    private String accountName;
}