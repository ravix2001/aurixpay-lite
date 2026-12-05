package com.aurixpay.core.service;

import com.aurixpay.core.dto.TransactionDTO;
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

        if (status != ETransactionStatus.FLAGGED
                && status != ETransactionStatus.COMPLETED) {
            throw new BadRequestException("Unsupported staff action");
        }

        transaction.setStatus(status);

        Transaction saved = transactionRepository.save(transaction);

        return mapToResponse(saved);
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