package com.aurixpay.core.service;

import com.aurixpay.core.dto.TransferRequest;
import com.aurixpay.core.dto.TransactionCompletedEvent;
import com.aurixpay.core.dto.TransactionDTO;
import com.aurixpay.core.entity.Account;
import com.aurixpay.core.entity.Beneficiary;
import com.aurixpay.core.entity.Transaction;
import com.aurixpay.core.entity.User;
import com.aurixpay.core.enums.EAccountStatus;
import com.aurixpay.core.exceptions.BadRequestException;
import com.aurixpay.core.repository.AccountRepository;
import com.aurixpay.core.repository.BeneficiaryRepository;
import com.aurixpay.core.repository.TransactionRepository;
import com.aurixpay.core.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private BeneficiaryRepository beneficiaryRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionEventProducer transactionEventProducer;

    @InjectMocks
    private TransferService transferService;

    private User user;
    private Account account;
    private Beneficiary beneficiary;
    private TransferRequest request;

    private final String email = "customer@example.com";

    @BeforeEach
    void setUp() {
        UUID userId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        UUID beneficiaryId = UUID.randomUUID();

        user = new User();
        user.setId(userId);
        user.setEmail(email);
        user.setFullName("Test Customer");

        account = new Account();
        account.setId(accountId);
        account.setUser(user);
        account.setAccountNumber("AUR100001");
        account.setBalance(new BigDecimal("10000.00"));
        account.setCurrency("NPR");
        account.setStatus(EAccountStatus.ACTIVE);

        beneficiary = new Beneficiary();
        beneficiary.setId(beneficiaryId);
        beneficiary.setOwner(user);
        beneficiary.setBeneficiaryName("John Doe");
        beneficiary.setAccountNumber("9876543210");
        beneficiary.setBankName("Test Bank");

        request = new TransferRequest();
        request.setBeneficiaryId(beneficiaryId);
        request.setAmount(new BigDecimal("1500.00"));
        request.setDescription("Test transfer");
    }

    private void mockValidTransfer() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(beneficiaryRepository.findByIdAndOwnerId(
                beneficiary.getId(), user.getId()))
                .thenReturn(Optional.of(beneficiary));

        when(accountRepository.findByUserId(user.getId()))
                .thenReturn(Optional.of(account));

        when(accountRepository.findByIdForUpdate(account.getId()))
                .thenReturn(Optional.of(account));

    }

    @Test
    void transfer_shouldCompleteSuccessfullyAndDeductBalance() {
        mockValidTransfer();
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionDTO result = transferService.transfer(email, request);

        assertNotNull(result);
        assertEquals("COMPLETED", result.getStatus());
        assertEquals("John Doe", result.getBeneficiaryName());
        assertEquals(new BigDecimal("1500.00"), result.getAmount());
        assertNotNull(result.getReference());
        assertTrue(result.getReference().startsWith("AUR-"));

        assertEquals(
                new BigDecimal("8500.00"),
                account.getBalance()
        );

        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
        verify(transactionEventProducer)
                .publishAfterCommit(any(TransactionCompletedEvent.class));
    }

    @Test
    void transfer_shouldThrowExceptionWhenUserDoesNotExist() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(email, request)
        );

        verifyNoInteractions(transactionRepository);
        verifyNoInteractions(transactionEventProducer);
    }

    @Test
    void transfer_shouldThrowExceptionWhenBeneficiaryDoesNotExist() {
        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(beneficiaryRepository.findByIdAndOwnerId(
                beneficiary.getId(), user.getId()))
                .thenReturn(Optional.empty());

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(email, request)
        );

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void transfer_shouldThrowExceptionWhenAccountIsBlocked(){
        mockValidTransfer();
        account.setStatus(EAccountStatus.BLOCKED);

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(email, request)
        );

        assertEquals(
                new BigDecimal("10000.00"),
                account.getBalance()
        );

        verify(accountRepository, never()).save(any());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void transfer_shouldThrowExceptionWhenBalanceIsInsufficient() {
        mockValidTransfer();
        account.setBalance(new BigDecimal("500.00"));

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(email, request)
        );

        assertEquals(
                new BigDecimal("500.00"),
                account.getBalance()
        );

        verify(accountRepository, never()).save(any());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void transfer_shouldRejectZeroOrNegativeAmount() {
        mockValidTransfer();
        request.setAmount(BigDecimal.ZERO);

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(email, request)
        );

        request.setAmount(new BigDecimal("-100.00"));

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(email, request)
        );

        verify(accountRepository, never()).save(any());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void transfer_shouldRejectAmountWithMoreThanTwoDecimalPlaces() {
        mockValidTransfer();
        request.setAmount(new BigDecimal("100.123"));

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(email, request)
        );

        verify(accountRepository, never()).save(any());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void transfer_shouldRejectNullAmount() {
        mockValidTransfer();
        request.setAmount(null);

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(email, request)
        );

        verify(accountRepository, never()).save(any());
        verifyNoInteractions(transactionRepository);
    }
}
