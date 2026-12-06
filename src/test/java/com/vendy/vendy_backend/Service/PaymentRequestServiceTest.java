package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.dto.request.PaymentRequest;
import com.vendy.vendy_backend.dto.response.PaymentRequestResponse;
import com.vendy.vendy_backend.model.PaymentRequestRecord;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import com.vendy.vendy_backend.repository.PaymentRequestRepository;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentRequestServiceTest {

    @Mock
    private PaymentRequestRepository paymentRequestRepository;

    @InjectMocks
    private PaymentRequestService paymentRequestService;

    private PaymentRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new PaymentRequest();
        validRequest.setAmount(new BigDecimal("390.80"));
        validRequest.setRecipientPhone("  +254712345678  ");
        validRequest.setDescription("  Lunch split  ");
    }

    @Test
    void createPaymentRequest_savesNormalizedPendingRecordAndReturnsResponse() {
        PaymentRequestRecord savedRecord = PaymentRequestRecord.builder()
                .id("req-101")
                .requesterId("user-123")
                .recipientPhone("+254712345678")
                .amount(new BigDecimal("390.80"))
                .description("Lunch split")
                .status(PaymentRequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(paymentRequestRepository.save(any(PaymentRequestRecord.class))).thenReturn(savedRecord);

        PaymentRequestResponse response = paymentRequestService.createPaymentRequest("user-123", validRequest);

        ArgumentCaptor<PaymentRequestRecord> captor = ArgumentCaptor.forClass(PaymentRequestRecord.class);
        verify(paymentRequestRepository).save(captor.capture());
        PaymentRequestRecord captured = captor.getValue();

        assertEquals("user-123", captured.getRequesterId());
        assertEquals("+254712345678", captured.getRecipientPhone());
        assertEquals(new BigDecimal("390.80"), captured.getAmount());
        assertEquals("Lunch split", captured.getDescription());
        assertEquals(PaymentRequestStatus.PENDING, captured.getStatus());
        assertNotNull(captured.getCreatedAt());

        assertEquals("req-101", response.getId());
        assertEquals("+254712345678", response.getRecipientPhone());
        assertEquals(new BigDecimal("390.80"), response.getAmount());
        assertEquals("Lunch split", response.getDescription());
        assertEquals(PaymentRequestStatus.PENDING, response.getStatus());
    }

    @Test
    void createPaymentRequest_whenBlankRequesterId_throwsIllegalArgument() {
        assertThrows(
                IllegalArgumentException.class,
                () -> paymentRequestService.createPaymentRequest("   ", validRequest)
        );
        verifyNoInteractions(paymentRequestRepository);
    }

    @Test
    void createPaymentRequest_whenMissingPhone_throwsIllegalArgument() {
        validRequest.setRecipientPhone("  ");

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentRequestService.createPaymentRequest("user-123", validRequest)
        );
        verifyNoInteractions(paymentRequestRepository);
    }

    @Test
    void createPaymentRequest_whenZeroOrNegativeAmount_throwsIllegalArgument() {
        validRequest.setAmount(BigDecimal.ZERO);

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentRequestService.createPaymentRequest("user-123", validRequest)
        );
        verifyNoInteractions(paymentRequestRepository);
    }

    @Test
    void getPaymentRequests_withoutStatus_returnsAllRequestsForUser() {
        PaymentRequestRecord record = PaymentRequestRecord.builder()
                .id("req-101")
                .requesterId("user-123")
                .recipientPhone("+254712345678")
                .amount(new BigDecimal("390.80"))
                .status(PaymentRequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(paymentRequestRepository.findByRequesterIdOrderByCreatedAtDesc("user-123"))
                .thenReturn(List.of(record));

        List<PaymentRequestResponse> results = paymentRequestService.getPaymentRequests("user-123", null);

        assertEquals(1, results.size());
        assertEquals("req-101", results.get(0).getId());
        verify(paymentRequestRepository).findByRequesterIdOrderByCreatedAtDesc("user-123");
    }

    @Test
    void getPaymentRequests_withStatus_filtersByStatus() {
        PaymentRequestRecord record = PaymentRequestRecord.builder()
                .id("req-202")
                .requesterId("user-123")
                .recipientPhone("+254798765432")
                .amount(new BigDecimal("1200.00"))
                .status(PaymentRequestStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        when(paymentRequestRepository.findByRequesterIdAndStatusOrderByCreatedAtDesc(
                "user-123", PaymentRequestStatus.COMPLETED
        )).thenReturn(List.of(record));

        List<PaymentRequestResponse> results = paymentRequestService.getPaymentRequests(
                "user-123", PaymentRequestStatus.COMPLETED
        );

        assertEquals(1, results.size());
        assertEquals(PaymentRequestStatus.COMPLETED, results.get(0).getStatus());
        verify(paymentRequestRepository).findByRequesterIdAndStatusOrderByCreatedAtDesc(
                "user-123", PaymentRequestStatus.COMPLETED
        );
    }
}