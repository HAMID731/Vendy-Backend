
package com.vendy.vendy_backend.service;

import com.vendy.vendy_backend.model.*;
import com.vendy.vendy_backend.repository.OtpCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpCodeRepository otpCodeRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateOtp() {
        int number = 100000 + secureRandom.nextInt(900000);
        return String.valueOf(number);
    }

    public OtpCode createOtp(String userId, OtpPurpose purpose) {

        String code = generateOtp();

        OtpCode otp = new OtpCode();

        otp.setUserId(userId);
        otp.setCode(code);
        otp.setPurpose(purpose);
        otp.setStatus(OtpStatus.ACTIVE);
        otp.setCreatedAt(LocalDateTime.now());
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        return otpCodeRepository.save(otp);
    }
}
