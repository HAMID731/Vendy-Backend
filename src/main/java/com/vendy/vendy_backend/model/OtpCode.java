package com.vendy.vendy_backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "otp_codes")
public class OtpCode {

    @Id
    private String id;

    private String userId;
    private String code;

    private OtpPurpose purpose;
    private OtpStatus status;

    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}