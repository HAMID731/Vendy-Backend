package com.vendy.vendy_backend.repository;

import com.vendy.vendy_backend.model.OtpCode;
import com.vendy.vendy_backend.model.OtpPurpose;
import com.vendy.vendy_backend.model.OtpStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OtpCodeRepository extends MongoRepository<OtpCode, String> {

    Optional<OtpCode> findByUserIdAndCodeAndPurposeAndStatus(
            String userId,
            String code,
            OtpPurpose purpose,
            OtpStatus status
    );
}
