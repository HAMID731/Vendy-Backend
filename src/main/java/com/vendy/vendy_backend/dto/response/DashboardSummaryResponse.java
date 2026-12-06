package com.vendy.vendy_backend.dto.response;

import com.vendy.vendy_backend.model.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {
    private String userId;
    private AccountType accountType;
    private String accountDisplayName;
    private BigDecimal completedAmount;
    private long completedCount;
    private BigDecimal pendingAmount;
    private long pendingCount;
    private BigDecimal totalAmount;
    private long totalCount;
    private List<PaymentRequestResponse> recentTransactions;
}