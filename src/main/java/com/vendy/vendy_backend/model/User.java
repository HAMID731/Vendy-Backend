package com.vendy.vendy_backend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {

    @Id
    private String id;

    private String firstName;
    private String lastName;
    private String businessName;

    private String email;
    private String phoneNumber;
    private String password;

    private AccountType accountType;
    private AccountStatus accountStatus;

    private boolean emailVerified;
    private boolean phoneVerified;

    private boolean termsAccepted;
    private LocalDateTime termsAcceptedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}