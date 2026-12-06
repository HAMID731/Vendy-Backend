package com.vendy.vendy_backend.controller;

import com.vendy.vendy_backend.dto.response.DashboardSummaryResponse;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import com.vendy.vendy_backend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardSummaryResponse> getDashboard(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(required = false) PaymentRequestStatus status
    ) {
        return ResponseEntity.ok(dashboardService.getDashboardSummary(userId, status));
    }
}