package com.vendy.vendy_backend.repository;

import com.vendy.vendy_backend.model.PayoutAccount;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PayoutAccountRepository extends MongoRepository<PayoutAccount, String> {

    Optional<PayoutAccount> findByUserId(String userId);
}