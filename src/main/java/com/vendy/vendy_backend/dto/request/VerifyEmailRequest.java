package com.vendy.vendy_backend.dto.request;

import lombok.Data;

@Data
public class VerifyEmailRequest {

    private String email;
    private String code;
}