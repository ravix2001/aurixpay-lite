package com.aurixpay.core.service;

import com.aurixpay.core.dto.TransactionDTO;
import com.aurixpay.core.dto.TransactionCompletedEvent;
import com.aurixpay.core.entity.Transaction;
import com.aurixpay.core.enums.ETransactionStatus;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final TransactionRepository transactionRepository;
    private final TransactionEventProducer transactionEventProducer;

    @Transactional(readOnly = true)
    public Page<TransactionDTO> getTransactions(
            ETransactionStatus status,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int size) {

        Instant start = startDate != null
                ? startDate.atStartOfDay(ZoneOffset.UTC).toInstant()
                : Instant.EPOCH;

        Instant end = endDate != null
                ? endDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()
                : Instant.parse("9999-12-31T00:00:00Z");

        Pageable pageable = PageRequest.of(
                page, size, Sort.by("createdAt").descending());

        return transactionRepository.searchStaffTransactions(
                status,
                minAmount,
                maxAmount,
                start,
                end,
                pageable
        );
    }

    @Transactional
    public TransactionDTO updateStatus(UUID id, ETransactionStatus status) {

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() ->
                        new BadRequestException("Transaction not found")
                );

        boolean validTransition = false;

        if(ETransactionStatus.FLAGGED == status
                || ETransactionStatus.COMPLETED == status
                || ETransactionStatus.APPROVED == status
                || ETransactionStatus.REJECTED == status) {
            validTransition = true;
        }

        if (!validTransition) {
            throw new BadRequestException("Invalid transaction status transition from "
                    + transaction.getStatus() + " to " + status);
        }

        transaction.setStatus(status);

        Transaction saved = transactionRepository.save(transaction);

        transactionEventProducer.publishAfterCommit(new TransactionCompletedEvent(
                UUID.randomUUID(),
                eventType(status),
                saved.getId(), saved.getReference(), saved.getAmount(), "NPR",
                saved.getStatus().name(), saved.getSenderAccount().getUser().getId(),
                saved.getSenderName(), saved.getBeneficiaryName(), Instant.now()));

        return mapToResponse(saved);
    }

    private String eventType(ETransactionStatus status) {
        return switch (status) {
            case FLAGGED -> "TRANSFER_FLAGGED";
            case APPROVED -> "TRANSFER_APPROVED";
            case COMPLETED -> "TRANSFER_COMPLETED";
            case REJECTED -> "TRANSFER_REJECTED";
            default -> "TRANSFER_STATUS_UPDATED";
        };
    }

    private TransactionDTO mapToResponse(Transaction transaction) {

        TransactionDTO response = new TransactionDTO();

        response.setId(transaction.getId());
        response.setReference(transaction.getReference());
        response.setSenderName(transaction.getSenderName());
        response.setSenderAccountNumber(transaction.getSenderAccountNumber());
        response.setBeneficiaryName(transaction.getBeneficiaryName());
        response.setBeneficiaryAccountNumber(
                transaction.getBeneficiaryAccountNumber()
        );
        response.setAmount(transaction.getAmount());
        response.setStatus(transaction.getStatus().name());
        response.setDescription(transaction.getDescription());
        response.setCreatedAt(transaction.getCreatedAt());

        return response;
    }
}