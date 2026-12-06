package com.vendy.vendy_backend.controller;

import com.vendy.vendy_backend.dto.request.PaymentRequest;
import com.vendy.vendy_backend.dto.response.PaymentRequestResponse;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import com.vendy.vendy_backend.service.PaymentRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payment-requests")
@RequiredArgsConstructor
public class PaymentRequestController {

    private final PaymentRequestService paymentRequestService;

    @PostMapping
    public ResponseEntity<PaymentRequestResponse> createPaymentRequest(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody PaymentRequest request
    ) {
        PaymentRequestResponse created = paymentRequestService.createPaymentRequest(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<PaymentRequestResponse>> getPaymentRequests(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(required = false) PaymentRequestStatus status
    ) {
        return ResponseEntity.ok(paymentRequestService.getPaymentRequests(userId, status));
    }
}