package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationDTO {

    private UUID id;
    private UUID transactionId;
    private String title;
    private String message;
    private Instant readAt;
    private Instant createdAt;
}