package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountDTO {

    private String accountNumber;

    private BigDecimal balance;

    private String currency;

    private String status;
}