package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionDTO {

    public TransactionDTO(UUID id, String reference, String senderName, String senderAccountNumber,
                          String beneficiaryName, String beneficiaryAccountNumber,
                          BigDecimal amount, String status, String description, Instant createdAt) {
        this.id = id;
        this.reference = reference;
        this.senderName = senderName;
        this.senderAccountNumber = senderAccountNumber;
        this.beneficiaryName = beneficiaryName;
        this.beneficiaryAccountNumber = beneficiaryAccountNumber;
        this.amount = amount;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
    }

    private UUID id;

    private String reference;

    private UUID senderId;

    private String senderName;

    private String senderAccountNumber;

    private String beneficiaryName;

    private String beneficiaryAccountNumber;

    private BigDecimal amount;

    private String status;

    private String description;

    private Instant createdAt;
}