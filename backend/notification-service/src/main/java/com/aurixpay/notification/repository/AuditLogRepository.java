package com.aurixpay.notification.repository;

import com.aurixpay.notification.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    boolean existsByEventId(UUID eventId);
}
