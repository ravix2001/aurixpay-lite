package com.aurixpay.core.service;

import com.aurixpay.core.dto.NotificationDTO;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private final UserRepository userRepository;
    private final RestClient restClient;

    public NotificationService(
            UserRepository userRepository,
            @Value("${notification.service.url}") String notificationServiceUrl,
            @Value("${notification.service.api-key}") String apiKey) {
        this.userRepository = userRepository;
        this.restClient = RestClient.builder()
                .baseUrl(notificationServiceUrl)
                .defaultHeader("X-Internal-API-Key", apiKey)
                .build();
    }

    public List<NotificationDTO> getNotifications(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/internal/api/v1/notifications")
                        .queryParam("userId", user.getId()).build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public void markAsRead(String email, UUID notificationId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        restClient.patch()
                .uri(uriBuilder -> uriBuilder.path("/internal/api/v1/notifications/{id}/read")
                        .queryParam("userId", user.getId()).build(notificationId))
                .contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity();
    }
}
