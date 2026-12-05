package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BeneficiaryDTO {

    private UUID id;

    private String beneficiaryName;

    private String accountNumber;

    private String bankName;

    private String nickname;

    private Instant createdAt;
}