package com.vendy.vendy_backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "payout_accounts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayoutAccount {

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;

    private String bankName;
    private String accountNumber;
    private String accountName;
    private LocalDateTime updatedAt;
}