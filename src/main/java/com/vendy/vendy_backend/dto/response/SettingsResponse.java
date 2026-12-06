package com.vendy.vendy_backend.dto.response;

import com.vendy.vendy_backend.model.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SettingsResponse {
    private String userId;
    private String email;
    private AccountType accountType;
    private String firstName;
    private String lastName;
    private String businessName;
    private String phoneNumber;
    private String bankName;
    private String accountNumber;
    private String accountName;
}