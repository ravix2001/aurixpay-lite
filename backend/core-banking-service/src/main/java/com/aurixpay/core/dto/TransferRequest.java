package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransferRequest {

    private UUID beneficiaryId;

    private BigDecimal amount;

    private String description;
}