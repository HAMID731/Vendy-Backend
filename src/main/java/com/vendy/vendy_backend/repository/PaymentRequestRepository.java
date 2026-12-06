package com.vendy.vendy_backend.repository;

import com.vendy.vendy_backend.model.PaymentRequestRecord;
import com.vendy.vendy_backend.model.PaymentRequestStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PaymentRequestRepository extends MongoRepository<PaymentRequestRecord, String> {

    List<PaymentRequestRecord> findByRequesterIdOrderByCreatedAtDesc(String requesterId);

    List<PaymentRequestRecord> findByRequesterIdAndStatusOrderByCreatedAtDesc(
            String requesterId,
            PaymentRequestStatus status
    );
}