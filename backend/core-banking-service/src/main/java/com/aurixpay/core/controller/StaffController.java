package com.aurixpay.core.controller;

import com.aurixpay.core.dto.TransactionDTO;
import com.aurixpay.core.enums.ETransactionStatus;
import com.aurixpay.core.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/staff/transactions")
@PreAuthorize("hasRole('STAFF')")
public class StaffController {

    private final StaffService staffService;

    @GetMapping
    public ResponseEntity<Page<TransactionDTO>> getTransactions(
            @RequestParam(required = false) ETransactionStatus status,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(staffService.getTransactions(
                status, minAmount, maxAmount,
                startDate, endDate, page, size));
    }

    @PutMapping("/{id}/flag")
    public ResponseEntity<TransactionDTO> flag(@PathVariable UUID id) {
        return ResponseEntity.ok(staffService.updateStatus(id, ETransactionStatus.FLAGGED));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<TransactionDTO> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(staffService.updateStatus(id, ETransactionStatus.APPROVED));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<TransactionDTO> reject(@PathVariable UUID id) {
        return ResponseEntity.ok(staffService.updateStatus(id, ETransactionStatus.REJECTED));
    }
}