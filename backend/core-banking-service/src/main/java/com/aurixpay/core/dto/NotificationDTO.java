package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationDTO {

    @NotNull
    private UUID userId;

    private UUID transactionId;

    @NotBlank
    private String title;

    @NotBlank
    private String message;
}