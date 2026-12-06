package com.vendy.vendy_backend.dto.request;

import lombok.Data;

@Data
public class UpdatePayoutBankRequest {
    private String destinationBank;
    private String accountNumber;
    private String accountName;
}