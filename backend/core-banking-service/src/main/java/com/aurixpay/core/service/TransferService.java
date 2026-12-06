package com.aurixpay.core.service;

import com.aurixpay.core.dto.TransferRequest;
import com.aurixpay.core.dto.TransactionCompletedEvent;
import com.aurixpay.core.dto.TransactionDTO;
import com.aurixpay.core.entity.Account;
import com.aurixpay.core.entity.Beneficiary;
import com.aurixpay.core.entity.Transaction;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.enums.EAccountStatus;
import com.aurixpay.core.enums.ETransactionStatus;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionEventProducer transactionEventProducer;

    @Transactional
    public TransactionDTO transfer(String email, TransferRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        Beneficiary beneficiary = beneficiaryRepository
                .findByIdAndOwnerId(request.getBeneficiaryId(), user.getId())
                .orElseThrow(() -> new BadRequestException("Beneficiary not found"));

        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Account not found"));

        // Lock the account row before changing its balance.
        account = accountRepository.findByIdForUpdate(account.getId())
                .orElseThrow(() -> new BadRequestException("Account not found"));

        if (account.getStatus() != EAccountStatus.ACTIVE) {
            throw new BadRequestException("Account is not active");
        }

        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be positive");
        }

        if (amount.scale() > 2) {
            throw new BadRequestException("Amount cannot have more than two decimal places");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setReference("AUR-" +
                UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        transaction.setSenderAccount(account);
        transaction.setSenderName(user.getFullName());
        transaction.setSenderAccountNumber(account.getAccountNumber());
        transaction.setBeneficiary(beneficiary);
        transaction.setBeneficiaryName(beneficiary.getBeneficiaryName());
        transaction.setBeneficiaryAccountNumber(beneficiary.getAccountNumber());
        transaction.setAmount(amount);
        transaction.setDescription(request.getDescription());
        transaction.setStatus(ETransactionStatus.COMPLETED);

        Transaction savedTransaction = transactionRepository.save(transaction);

        TransactionDTO transactionDTO = mapToTransactionDTO(savedTransaction);

        transactionEventProducer.publishAfterCommit(new TransactionCompletedEvent(
                UUID.randomUUID(), "TRANSFER_COMPLETED", savedTransaction.getId(),
                savedTransaction.getReference(), savedTransaction.getAmount(), account.getCurrency(),
                savedTransaction.getStatus().name(), user.getId(), savedTransaction.getSenderName(),
                savedTransaction.getBeneficiaryName(), savedTransaction.getCreatedAt()));

        return transactionDTO;
    }

    private TransactionDTO mapToTransactionDTO(Transaction savedTransaction) {
        TransactionDTO transactionDTO = new TransactionDTO();
        transactionDTO.setId(savedTransaction.getId());
        transactionDTO.setReference(savedTransaction.getReference());
        transactionDTO.setSenderId(savedTransaction.getSenderAccount().getUser().getId());
        transactionDTO.setSenderName(savedTransaction.getSenderName());
        transactionDTO.setSenderAccountNumber(savedTransaction.getSenderAccountNumber());
        transactionDTO.setBeneficiaryName(savedTransaction.getBeneficiaryName());
        transactionDTO.setBeneficiaryAccountNumber(savedTransaction.getBeneficiaryAccountNumber());
        transactionDTO.setAmount(savedTransaction.getAmount());
        transactionDTO.setStatus(savedTransaction.getStatus().name());
        transactionDTO.setDescription(savedTransaction.getDescription());
        transactionDTO.setCreatedAt(savedTransaction.getCreatedAt());
        return transactionDTO;
    }
}
