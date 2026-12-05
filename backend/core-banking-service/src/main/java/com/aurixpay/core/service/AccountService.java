package com.aurixpay.core.service;

import com.aurixpay.core.dto.AccountDTO;
import com.aurixpay.core.dto.DepositDTO;
import com.aurixpay.core.entity.Account;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.enums.EAccountStatus;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.AccountRepository;
import com.aurixpay.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public AccountDTO getMyAccount(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Account not found"));

        AccountDTO response = new AccountDTO();
        response.setAccountNumber(account.getAccountNumber());
        response.setBalance(account.getBalance());
        response.setCurrency(account.getCurrency());
        response.setStatus(account.getStatus().name());

        return response;
    }

    public void createAccount(User user) {
        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setUser(user);
        account.setBalance(BigDecimal.ZERO);
        account.setCurrency("NPR");
        account.setStatus(EAccountStatus.ACTIVE);

        accountRepository.save(account);
    }

    private String generateAccountNumber() {
        Long sequenceValue = jdbcTemplate.queryForObject(
                "SELECT nextval('account_number_seq')",
                Long.class
        );

        return String.valueOf(sequenceValue);
    }

    @Transactional
    public DepositDTO deposit(String email, DepositDTO request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));

        Account account = accountRepository.findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new BadRequestException("Account not found"));

        if (account.getStatus() != EAccountStatus.ACTIVE) {
            throw new BadRequestException("Account is not active");
        }

        BigDecimal amount = request.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Deposit amount must be positive");
        }

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        request.setAccountNumber(account.getAccountNumber());
        request.setAvailableBalance(account.getBalance());
        request.setMessage("Deposit successful");

        return request;
    }
}