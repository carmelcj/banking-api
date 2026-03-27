package stackly.banking_core_system.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import stackly.banking_core_system.dto.request.DepositRequestDTO;
import stackly.banking_core_system.dto.request.TransferRequestDTO;
import stackly.banking_core_system.dto.request.WithdrawRequestDTO;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.enums.AccountType;
import stackly.banking_core_system.exception.AccountNotFoundException;
import stackly.banking_core_system.exception.InsufficientBalanceException;
import stackly.banking_core_system.exception.InvalidTransactionException;
import stackly.banking_core_system.mapper.TransactionMapper;
import stackly.banking_core_system.repository.AccountRepository;
import stackly.banking_core_system.repository.TransactionRepository;
import stackly.banking_core_system.service.impl.TransactionServiceImpl;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    // ─── Helper ───────────────────────────────────────────────────────────────

    private Account buildAccount(String number, double balance, boolean active) {
        return Account.builder()
                .accountNumber(number)
                .balance(new BigDecimal(String.valueOf(balance)))
                .active(active)
                .accountType(AccountType.SAVINGS)
                .build();
    }

    // ─── Deposit ──────────────────────────────────────────────────────────────

    @Test
    void deposit_success() {
        Account account = buildAccount("SAV0000000001", 1000.00, true);

        DepositRequestDTO request = new DepositRequestDTO();
        request.setAccountNumber("SAV0000000001");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumberWithLock("SAV0000000001"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(transactionMapper.toDTO(any())).thenReturn(null);

        transactionService.deposit(request);

        assertEquals(new BigDecimal("1500.00"), account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void deposit_shouldThrow_whenAmountIsZero() {
        DepositRequestDTO request = new DepositRequestDTO();
        request.setAccountNumber("SAV0000000001");
        request.setAmount(BigDecimal.ZERO);

        assertThrows(InvalidTransactionException.class,
                () -> transactionService.deposit(request));
    }

    @Test
    void deposit_shouldThrow_whenAmountIsNegative() {
        DepositRequestDTO request = new DepositRequestDTO();
        request.setAccountNumber("SAV0000000001");
        request.setAmount(new BigDecimal("-100.00"));

        assertThrows(InvalidTransactionException.class,
                () -> transactionService.deposit(request));
    }

    @Test
    void deposit_shouldThrow_whenAccountNotFound() {
        DepositRequestDTO request = new DepositRequestDTO();
        request.setAccountNumber("SAV9999999999");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumberWithLock("SAV9999999999"))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> transactionService.deposit(request));
    }

    @Test
    void deposit_shouldThrow_whenAccountIsInactive() {
        Account account = buildAccount("SAV0000000001", 1000.00, false);

        DepositRequestDTO request = new DepositRequestDTO();
        request.setAccountNumber("SAV0000000001");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumberWithLock("SAV0000000001"))
                .thenReturn(Optional.of(account));

        assertThrows(InvalidTransactionException.class,
                () -> transactionService.deposit(request));
    }

    // ─── Withdraw ─────────────────────────────────────────────────────────────

    @Test
    void withdraw_success() {
        Account account = buildAccount("SAV0000000001", 2000.00, true);

        WithdrawRequestDTO request = new WithdrawRequestDTO();
        request.setAccountNumber("SAV0000000001");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumberWithLock("SAV0000000001"))
                .thenReturn(Optional.of(account));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(transactionMapper.toDTO(any())).thenReturn(null);

        transactionService.withdraw(request);

        assertEquals(new BigDecimal("1500.00"), account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void withdraw_shouldThrow_whenInsufficientBalance() {
        Account account = buildAccount("SAV0000000001", 600.00, true);

        WithdrawRequestDTO request = new WithdrawRequestDTO();
        request.setAccountNumber("SAV0000000001");
        request.setAmount(new BigDecimal("200.00")); // leaves 400 — below 500 min

        when(accountRepository.findByAccountNumberWithLock("SAV0000000001"))
                .thenReturn(Optional.of(account));

        assertThrows(InsufficientBalanceException.class,
                () -> transactionService.withdraw(request));

        verify(accountRepository, never()).save(any());
    }

    @Test
    void withdraw_shouldThrow_whenExceedsWithdrawalLimit() {
        WithdrawRequestDTO request = new WithdrawRequestDTO();
        request.setAccountNumber("SAV0000000001");
        request.setAmount(new BigDecimal("300000.00")); // exceeds 200,000 limit

        assertThrows(InvalidTransactionException.class,
                () -> transactionService.withdraw(request));
    }

    @Test
    void withdraw_shouldThrow_whenAccountIsInactive() {
        Account account = buildAccount("SAV0000000001", 5000.00, false);

        WithdrawRequestDTO request = new WithdrawRequestDTO();
        request.setAccountNumber("SAV0000000001");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumberWithLock("SAV0000000001"))
                .thenReturn(Optional.of(account));

        assertThrows(InvalidTransactionException.class,
                () -> transactionService.withdraw(request));
    }

    // ─── Transfer ─────────────────────────────────────────────────────────────

    @Test
    void transfer_success() {
        Account source = buildAccount("SAV0000000001", 5000.00, true);
        Account destination = buildAccount("SAV0000000002", 1000.00, true);

        TransferRequestDTO request = new TransferRequestDTO();
        request.setFromAccountNumber("SAV0000000001");
        request.setToAccountNumber("SAV0000000002");
        request.setAmount(new BigDecimal("1000.00"));

        when(accountRepository.findByAccountNumberWithLock("SAV0000000001"))
                .thenReturn(Optional.of(source));
        when(accountRepository.findByAccountNumberWithLock("SAV0000000002"))
                .thenReturn(Optional.of(destination));
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(transactionMapper.toDTOList(any())).thenReturn(null);

        transactionService.transfer(request);

        assertEquals(new BigDecimal("4000.00"), source.getBalance());
        assertEquals(new BigDecimal("2000.00"), destination.getBalance());
    }

    @Test
    void transfer_shouldThrow_whenSameAccount() {
        TransferRequestDTO request = new TransferRequestDTO();
        request.setFromAccountNumber("SAV0000000001");
        request.setToAccountNumber("SAV0000000001");
        request.setAmount(new BigDecimal("500.00"));

        assertThrows(InvalidTransactionException.class,
                () -> transactionService.transfer(request));
    }

    @Test
    void transfer_shouldThrow_whenInsufficientBalance() {
        Account source = buildAccount("SAV0000000001", 600.00, true);
        Account destination = buildAccount("SAV0000000002", 1000.00, true);

        TransferRequestDTO request = new TransferRequestDTO();
        request.setFromAccountNumber("SAV0000000001");
        request.setToAccountNumber("SAV0000000002");
        request.setAmount(new BigDecimal("200.00")); // leaves 400 — below 500 min

        when(accountRepository.findByAccountNumberWithLock("SAV0000000001"))
                .thenReturn(Optional.of(source));
        when(accountRepository.findByAccountNumberWithLock("SAV0000000002"))
                .thenReturn(Optional.of(destination));

        assertThrows(InsufficientBalanceException.class,
                () -> transactionService.transfer(request));
    }

    @Test
    void transfer_shouldThrow_whenExceedsTransferLimit() {
        TransferRequestDTO request = new TransferRequestDTO();
        request.setFromAccountNumber("SAV0000000001");
        request.setToAccountNumber("SAV0000000002");
        request.setAmount(new BigDecimal("600000.00")); // exceeds 500,000 limit

        assertThrows(InvalidTransactionException.class,
                () -> transactionService.transfer(request));
    }

    @Test
    void transfer_shouldThrow_whenSourceAccountNotFound() {
        TransferRequestDTO request = new TransferRequestDTO();
        request.setFromAccountNumber("SAV9999999999");
        request.setToAccountNumber("SAV0000000002");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumberWithLock(any()))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> transactionService.transfer(request));
    }
}