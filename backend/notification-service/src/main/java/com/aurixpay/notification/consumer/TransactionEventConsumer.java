package com.aurixpay.notification.consumer;

import com.aurixpay.notification.dto.TransactionCompletedEvent;
import com.aurixpay.notification.service.NotificationProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class TransactionEventConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationProcessor notificationProcessor;

    @KafkaListener(
            topics = "${app.kafka.transaction-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String message) throws Exception {

        TransactionCompletedEvent event = objectMapper.readValue(message, TransactionCompletedEvent.class);

        notificationProcessor.process(event);
    }
}