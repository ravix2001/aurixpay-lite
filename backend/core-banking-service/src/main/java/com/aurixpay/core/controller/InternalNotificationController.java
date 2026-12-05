package com.aurixpay.core.controller;

import com.aurixpay.core.dto.NotificationDTO;
import com.aurixpay.core.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/api/v1/notifications")
public class InternalNotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody NotificationDTO request) {
        notificationService.create(request);
        return ResponseEntity.ok().build();
    }
}