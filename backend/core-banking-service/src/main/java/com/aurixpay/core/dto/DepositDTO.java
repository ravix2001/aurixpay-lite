package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DepositDTO {

    private String accountNumber;

    private BigDecimal amount;

    private BigDecimal availableBalance;

    private String description;

    private String message;
}
