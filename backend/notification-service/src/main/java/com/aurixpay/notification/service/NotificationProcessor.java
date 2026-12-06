package com.aurixpay.notification.service;

import com.aurixpay.notification.dto.TransactionCompletedEvent;
import com.aurixpay.notification.entity.Notification;
import com.aurixpay.notification.entity.AuditLog;
import com.aurixpay.notification.repository.AuditLogRepository;
import com.aurixpay.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationProcessor {

    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void process(TransactionCompletedEvent event) {
        if (auditLogRepository.existsByEventId(event.getEventId())) {
            return;
        }

        Notification notification = new Notification();
        notification.setEventId(event.getEventId());
        notification.setUserId(event.getSenderUserId());
        notification.setTransactionId(event.getTransactionId());
        notification.setTitle(titleFor(event));
        notification.setMessage(
                "Your transfer of " + event.getCurrency() + " " + event.getAmount()
                        + " to " + event.getBeneficiaryName()
                        + " is " + event.getStatus().toLowerCase() + ". Reference: "
                        + event.getReference()
        );
        notification.setCreatedAt(event.getTimestamp());

        notificationRepository.save(notification);

        AuditLog auditLog = new AuditLog();
        auditLog.setEventId(event.getEventId());
        auditLog.setActorUserId(event.getSenderUserId());
        auditLog.setAction(event.getType());
        auditLog.setEntityType("TRANSACTION");
        auditLog.setEntityId(event.getTransactionId());
        auditLog.setCreatedAt(event.getTimestamp());
        auditLogRepository.save(auditLog);
    }

    private String titleFor(TransactionCompletedEvent event) {
        return switch (event.getType()) {
            case "TRANSFER_FLAGGED" -> "Transfer flagged";
            case "TRANSFER_APPROVED" -> "Transfer approved";
            default -> "Transfer completed";
        };
    }
}
