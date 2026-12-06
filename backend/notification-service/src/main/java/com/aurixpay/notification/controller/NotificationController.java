package com.aurixpay.notification.controller;

import com.aurixpay.notification.dto.NotificationDTO;
import com.aurixpay.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @Value("${notification.internal-api-key}")
    private String internalApiKey;

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getNotifications(
            @RequestHeader("X-Internal-API-Key") String apiKey,
            @RequestParam UUID userId) {
        verify(apiKey);
        return ResponseEntity.ok(notificationService.getNotifications(userId));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(
            @RequestHeader("X-Internal-API-Key") String apiKey,
            @PathVariable UUID id,
            @RequestParam UUID userId) {
        verify(apiKey);
        notificationService.markAsRead(userId, id);
        return ResponseEntity.noContent().build();
    }

    private void verify(String apiKey) {
        if (!internalApiKey.equals(apiKey)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED, "Invalid internal API key");
        }
    }
}
