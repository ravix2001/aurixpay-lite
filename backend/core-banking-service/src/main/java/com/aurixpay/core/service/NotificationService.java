package com.aurixpay.core.service;

import com.aurixpay.core.dto.NotificationDTO;
import com.aurixpay.core.entity.Notification;
import com.aurixpay.core.entity.Transaction;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public Notification create(NotificationDTO request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BadRequestException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());

        if (request.getTransactionId() != null) {
            Transaction transaction = transactionRepository.findById(
                            request.getTransactionId())
                    .orElseThrow(() ->
                            new BadRequestException("Transaction not found"));

            notification.setTransaction(transaction);
        }

        return notificationRepository.save(notification);
    }
}