package com.vendy.vendy_backend.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String firstName;
    private String lastName;
    private String businessName;
    private String phoneNumber;
}