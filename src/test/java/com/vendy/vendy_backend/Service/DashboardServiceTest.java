package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.dto.response.DashboardSummaryResponse;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.PaymentRequestRecord;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.PaymentRequestRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import com.vendy.vendy_backend.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private PaymentRequestRepository paymentRequestRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DashboardService dashboardService;

    private User businessUser;
    private User individualUser;

    @BeforeEach
    void setUp() {
        businessUser = new User();
        businessUser.setId("biz-1");
        businessUser.setEmail("ops@vendy.io");
        businessUser.setFirstName("Hamid");
        businessUser.setLastName("Abari");
        businessUser.setBusinessName("Vendy Enterprise");
        businessUser.setAccountType(AccountType.BUSINESS);

        individualUser = new User();
        individualUser.setId("ind-1");
        individualUser.setEmail("hamid@vendy.io");
        individualUser.setFirstName("Hamid");
        individualUser.setLastName("Abari");
        individualUser.setAccountType(AccountType.INDIVIDUAL);
    }

    @Test
    void getDashboardSummary_forBusinessWithPendingFilter_keepsFullTotalsAndFiltersTransactions() {
        PaymentRequestRecord completed = PaymentRequestRecord.builder()
                .id("tx-1")
                .requesterId("biz-1")
                .accountType(AccountType.BUSINESS)
                .requesterDisplayName("Vendy Enterprise")
                .recipientPhone("+2348011111111")
                .amount(new BigDecimal("100.00"))
                .invoiceReference("INV-01")
                .status(PaymentRequestStatus.COMPLETED)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        PaymentRequestRecord pending = PaymentRequestRecord.builder()
                .id("tx-2")
                .requesterId("biz-1")
                .accountType(AccountType.BUSINESS)
                .requesterDisplayName("Vendy Enterprise")
                .recipientPhone("+2348022222222")
                .amount(new BigDecimal("50.00"))
                .description("Delivery fee")
                .status(PaymentRequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findById("biz-1")).thenReturn(Optional.of(businessUser));
        when(paymentRequestRepository.findByRequesterIdOrderByCreatedAtDesc("biz-1"))
                .thenReturn(List.of(pending, completed));

        DashboardSummaryResponse summary =
                dashboardService.getDashboardSummary("biz-1", PaymentRequestStatus.PENDING);

        assertEquals(AccountType.BUSINESS, summary.getAccountType());
        assertEquals("Vendy Enterprise", summary.getAccountDisplayName());
        assertEquals(new BigDecimal("100.00"), summary.getCompletedAmount());
        assertEquals(1L, summary.getCompletedCount());
        assertEquals(new BigDecimal("50.00"), summary.getPendingAmount());
        assertEquals(1L, summary.getPendingCount());
        assertEquals(new BigDecimal("150.00"), summary.getTotalAmount());
        assertEquals(2L, summary.getTotalCount());

        assertEquals(1, summary.getRecentTransactions().size());
        assertEquals("tx-2", summary.getRecentTransactions().get(0).getId());
        assertEquals(PaymentRequestStatus.PENDING, summary.getRecentTransactions().get(0).getStatus());
    }

    @Test
    void getDashboardSummary_forIndividualWithLegacyRecord_fallsBackCleanlyToUserDetails() {
        PaymentRequestRecord legacyRecord = PaymentRequestRecord.builder()
                .id("tx-legacy")
                .requesterId("ind-1")
                .recipientPhone("+2348033333333")
                .amount(new BigDecimal("25.00"))
                .description("Lunch split")
                .status(PaymentRequestStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findById("ind-1")).thenReturn(Optional.of(individualUser));
        when(paymentRequestRepository.findByRequesterIdOrderByCreatedAtDesc("ind-1"))
                .thenReturn(List.of(legacyRecord));

        DashboardSummaryResponse summary = dashboardService.getDashboardSummary("ind-1", null);

        assertEquals(AccountType.INDIVIDUAL, summary.getAccountType());
        assertEquals("Hamid Abari", summary.getAccountDisplayName());
        assertEquals(1, summary.getRecentTransactions().size());
        assertEquals(AccountType.INDIVIDUAL, summary.getRecentTransactions().get(0).getAccountType());
        assertEquals("Hamid Abari", summary.getRecentTransactions().get(0).getRequesterDisplayName());
    }
}