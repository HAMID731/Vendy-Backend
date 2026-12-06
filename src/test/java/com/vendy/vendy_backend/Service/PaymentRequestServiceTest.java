package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.dto.request.PaymentRequest;
import com.vendy.vendy_backend.dto.response.PaymentRequestResponse;
import com.vendy.vendy_backend.model.AccountType;
import com.vendy.vendy_backend.model.PaymentRequestRecord;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import com.vendy.vendy_backend.model.User;
import com.vendy.vendy_backend.repository.PaymentRequestRepository;
import com.vendy.vendy_backend.repository.UserRepository;
import com.vendy.vendy_backend.service.PaymentRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentRequestServiceTest {

    @Mock
    private PaymentRequestRepository paymentRequestRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PaymentRequestService paymentRequestService;

    private User individualUser;
    private User businessUser;

    @BeforeEach
    void setUp() {
        individualUser = new User();
        individualUser.setId("ind-1");
        individualUser.setEmail("hamid@example.com");
        individualUser.setFirstName("Hamid");
        individualUser.setLastName("Abari");
        individualUser.setAccountType(AccountType.INDIVIDUAL);

        businessUser = new User();
        businessUser.setId("biz-1");
        businessUser.setEmail("billing@vendystores.com");
        businessUser.setFirstName("Hamid");
        businessUser.setLastName("Abari");
        businessUser.setBusinessName("Vendy Stores");
        businessUser.setAccountType(AccountType.BUSINESS);
    }

    @Test
    void createPaymentRequest_forIndividualWithoutInvoiceOrDescription_succeedsWithIndividualName() {
        PaymentRequest request = new PaymentRequest();
        request.setRecipientPhone("  +2348011122233  ");
        request.setAmount(new BigDecimal("15000.00"));

        when(userRepository.findById("ind-1")).thenReturn(Optional.of(individualUser));
        when(paymentRequestRepository.save(any(PaymentRequestRecord.class)))
                .thenAnswer(inv -> {
                    PaymentRequestRecord r = inv.getArgument(0);
                    r.setId("pr-1");
                    return r;
                });

        PaymentRequestResponse response = paymentRequestService.createPaymentRequest("ind-1", request);

        ArgumentCaptor<PaymentRequestRecord> captor = ArgumentCaptor.forClass(PaymentRequestRecord.class);
        verify(paymentRequestRepository).save(captor.capture());
        PaymentRequestRecord saved = captor.getValue();

        assertEquals(AccountType.INDIVIDUAL, saved.getAccountType());
        assertEquals("Hamid Abari", saved.getRequesterDisplayName());
        assertEquals("+2348011122233", saved.getRecipientPhone());
        assertEquals(new BigDecimal("15000.00"), saved.getAmount());
        assertNull(saved.getDescription());
        assertNull(saved.getInvoiceReference());
        assertEquals(PaymentRequestStatus.PENDING, saved.getStatus());
        assertEquals("pr-1", response.getId());
        assertEquals("Hamid Abari", response.getRequesterDisplayName());
    }

    @Test
    void createPaymentRequest_forBusinessWithInvoiceReference_succeedsWithBusinessName() {
        PaymentRequest request = new PaymentRequest();
        request.setRecipientPhone("+2348099988877");
        request.setAmount(new BigDecimal("125000.00"));
        request.setInvoiceReference("  INV-2026-0042  ");

        when(userRepository.findById("biz-1")).thenReturn(Optional.of(businessUser));
        when(paymentRequestRepository.save(any(PaymentRequestRecord.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        PaymentRequestResponse response = paymentRequestService.createPaymentRequest("biz-1", request);

        assertEquals(AccountType.BUSINESS, response.getAccountType());
        assertEquals("Vendy Stores", response.getRequesterDisplayName());
        assertEquals("INV-2026-0042", response.getInvoiceReference());
        assertEquals(PaymentRequestStatus.PENDING, response.getStatus());
    }

    @Test
    void createPaymentRequest_forBusinessWithoutDescriptionOrInvoice_throwsIllegalArgument() {
        PaymentRequest request = new PaymentRequest();
        request.setRecipientPhone("+2348099988877");
        request.setAmount(new BigDecimal("50000.00"));

        when(userRepository.findById("biz-1")).thenReturn(Optional.of(businessUser));

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentRequestService.createPaymentRequest("biz-1", request)
        );
        verify(paymentRequestRepository, never()).save(any());
    }

    @Test
    void getPaymentRequests_withStatusFilter_queriesFilteredRepositoryMethod() {
        PaymentRequestRecord record = PaymentRequestRecord.builder()
                .id("pr-2")
                .requesterId("biz-1")
                .accountType(AccountType.BUSINESS)
                .requesterDisplayName("Vendy Stores")
                .recipientPhone("+2348022233344")
                .amount(new BigDecimal("25000.00"))
                .description("Stock restock")
                .status(PaymentRequestStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        when(paymentRequestRepository.findByRequesterIdAndStatusOrderByCreatedAtDesc(
                "biz-1", PaymentRequestStatus.COMPLETED
        )).thenReturn(List.of(record));

        List<PaymentRequestResponse> results =
                paymentRequestService.getPaymentRequests("biz-1", PaymentRequestStatus.COMPLETED);

        assertEquals(1, results.size());
        assertEquals(PaymentRequestStatus.COMPLETED, results.get(0).getStatus());
        assertEquals("Vendy Stores", results.get(0).getRequesterDisplayName());
        verify(paymentRequestRepository, never()).findByRequesterIdOrderByCreatedAtDesc(any());
    }
}