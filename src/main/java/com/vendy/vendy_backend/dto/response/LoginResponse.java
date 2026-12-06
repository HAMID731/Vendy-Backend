package com.vendy.vendy_backend.dto.response;

import com.vendy.vendy_backend.model.AccountStatus;
import com.vendy.vendy_backend.model.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String userId;
    private String email;
    private AccountType accountType;
    private AccountStatus accountStatus;
    private boolean emailVerified;
    private boolean termsAccepted;
}