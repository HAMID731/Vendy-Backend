package com.vendy.vendy_backend.dto.request;

import lombok.Data;

@Data
public class ForgotPasswordRequest {
    private String email;
}