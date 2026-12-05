package com.aurixpay.core.service;

import com.aurixpay.core.dto.TransactionDTO;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.TransactionRepository;
import com.aurixpay.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public Page<TransactionDTO> getMyTransactions(
            String email,
            String search,
            int page,
            int size) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        Pageable pageable = PageRequest.of(
                page, size, Sort.by("createdAt").descending());

        return (search == null || search.isBlank())
                ? transactionRepository.findBySenderAccountUserId(
                user.getId(), pageable)
                : transactionRepository.searchCustomerTransactions(
                user.getId(), search.trim(), pageable);
    }
}