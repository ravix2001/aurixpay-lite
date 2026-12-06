package com.aurixpay.core.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionCompletedEvent {
    private UUID eventId;
    private String type;
    private UUID transactionId;
    private String reference;
    private BigDecimal amount;
    private String currency;
    private String status;
    private UUID senderUserId;
    private String senderName;
    private String beneficiaryName;
    private Instant timestamp;
}