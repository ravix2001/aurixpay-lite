package com.aurixpay.notification.dto;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class NotificationDTO {
    private UUID id;
    private UUID transactionId;
    private String title;
    private String message;
    private Instant readAt;
    private Instant createdAt;
}
