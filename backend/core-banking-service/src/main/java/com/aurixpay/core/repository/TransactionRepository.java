package com.aurixpay.core.repository;

import com.aurixpay.core.dto.TransactionDTO;
import com.aurixpay.core.entity.Transaction;
import com.aurixpay.core.enums.ETransactionStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    @Query("SELECT new com.aurixpay.core.dto.TransactionDTO(t.id, " +
            "t.reference, t.senderName, t.senderAccountNumber, " +
            "t.beneficiaryName, t.beneficiaryAccountNumber, t.amount, " +
            "CAST(t.status AS string), t.description, t.createdAt) " +
            "FROM Transaction t " +
            "WHERE t.senderAccount.user.id = :userId")
    Page<TransactionDTO> findBySenderAccountUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    @Query("SELECT new com.aurixpay.core.dto.TransactionDTO(t.id, " +
            "t.reference, t.senderName, t.senderAccountNumber, " +
            "t.beneficiaryName, t.beneficiaryAccountNumber, t.amount, " +
            "CAST(t.status AS string), t.description, t.createdAt) " +
            "FROM Transaction t " +
            "WHERE t.senderAccount.user.id = :userId " +
            "AND (LOWER(t.beneficiaryName) " +
            "LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR LOWER(t.reference) " +
            "LIKE LOWER(CONCAT('%', :search, '%')) " +
            "OR CAST(t.amount AS string) " +
            "LIKE CONCAT('%', :search, '%'))")
    Page<TransactionDTO> searchCustomerTransactions(
            @Param("userId") UUID userId,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT new com.aurixpay.core.dto.TransactionDTO(t.id, " +
            "t.reference, t.senderName, t.senderAccountNumber, " +
            "t.beneficiaryName, t.beneficiaryAccountNumber, t.amount, " +
            "CAST(t.status AS string), t.description, t.createdAt) " +
            "FROM Transaction t " +
            "WHERE (:status IS NULL OR t.status = :status) " +
            "AND (:minAmount IS NULL OR t.amount >= :minAmount) " +
            "AND (:maxAmount IS NULL OR t.amount <= :maxAmount) " +
            "AND t.createdAt >= :startDate " +
            "AND t.createdAt < :endDate")
    Page<TransactionDTO> searchStaffTransactions(
            @Param("status") ETransactionStatus status,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            Pageable pageable
    );
}