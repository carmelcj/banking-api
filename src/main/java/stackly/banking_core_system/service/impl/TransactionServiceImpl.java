package stackly.banking_core_system.service.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import stackly.banking_core_system.constants.ErrorMessages;
import stackly.banking_core_system.dto.request.DepositRequestDTO;
import stackly.banking_core_system.dto.request.TransferRequestDTO;
import stackly.banking_core_system.dto.request.WithdrawRequestDTO;
import stackly.banking_core_system.dto.response.TransactionResponseDTO;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.Transaction;
import stackly.banking_core_system.entity.enums.TransactionStatus;
import stackly.banking_core_system.entity.enums.TransactionType;
import stackly.banking_core_system.exception.AccountNotFoundException;
import stackly.banking_core_system.exception.InvalidTransactionException;
import stackly.banking_core_system.mapper.TransactionMapper;
import stackly.banking_core_system.repository.AccountRepository;
import stackly.banking_core_system.repository.TransactionRepository;
import stackly.banking_core_system.service.TransactionService;
import stackly.banking_core_system.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    // ─── Deposit ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponseDTO deposit(DepositRequestDTO request) {
        ValidationUtil.validatePositiveAmount(request.getAmount());

        Account account = accountRepository.findByAccountNumberWithLock(request.getAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        ErrorMessages.ACCOUNT_NOT_FOUND + request.getAccountNumber()));

        ValidationUtil.validateAccountActive(account);

        BigDecimal balanceBefore = account.getBalance();
        account.setBalance(balanceBefore.add(request.getAmount()));
        accountRepository.save(account);

        Transaction txn = buildTransaction(account, TransactionType.DEPOSIT,
                request.getAmount(), balanceBefore, account.getBalance(),
                null, request.getDescription());
        txn.setStatus(TransactionStatus.SUCCESS);
        txn = transactionRepository.save(txn);

        log.info("Deposit ₹{} to account {} | Ref: {}",
                request.getAmount(), request.getAccountNumber(), txn.getTransactionRef());
        return transactionMapper.toDTO(txn);
    }

    // ─── Withdrawal ───────────────────────────────────────────────────────────

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponseDTO withdraw(WithdrawRequestDTO request) {
        ValidationUtil.validatePositiveAmount(request.getAmount());
        ValidationUtil.validateWithdrawalLimit(request.getAmount());

        Account account = accountRepository.findByAccountNumberWithLock(request.getAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        ErrorMessages.ACCOUNT_NOT_FOUND + request.getAccountNumber()));

        ValidationUtil.validateAccountActive(account);
        ValidationUtil.validateSufficientBalance(account, request.getAmount());

        BigDecimal balanceBefore = account.getBalance();
        account.setBalance(balanceBefore.subtract(request.getAmount()));
        accountRepository.save(account);

        Transaction txn = buildTransaction(account, TransactionType.WITHDRAWAL,
                request.getAmount(), balanceBefore, account.getBalance(),
                null, request.getDescription());
        txn.setStatus(TransactionStatus.SUCCESS);
        txn = transactionRepository.save(txn);

        log.info("Withdrawal ₹{} from account {} | Ref: {}",
                request.getAmount(), request.getAccountNumber(), txn.getTransactionRef());
        return transactionMapper.toDTO(txn);
    }

    // ─── Transfer ─────────────────────────────────────────────────────────────

    /**
     * Thread-safe fund transfer using pessimistic locking.
     * Accounts are always locked in a consistent order (by account number)
     * to prevent deadlocks.
     */
    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public List<TransactionResponseDTO> transfer(TransferRequestDTO request) {
        ValidationUtil.validatePositiveAmount(request.getAmount());
        ValidationUtil.validateTransferLimit(request.getAmount());

        if (request.getFromAccountNumber().equals(request.getToAccountNumber())) {
            throw new InvalidTransactionException(ErrorMessages.SAME_ACCOUNT_TRANSFER);
        }

        // Determine lock order to prevent deadlock
        String first  = request.getFromAccountNumber().compareTo(request.getToAccountNumber()) < 0
                ? request.getFromAccountNumber() : request.getToAccountNumber();
        String second = first.equals(request.getFromAccountNumber())
                ? request.getToAccountNumber() : request.getFromAccountNumber();

        Account accountA = accountRepository.findByAccountNumberWithLock(first)
                .orElseThrow(() -> new AccountNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND + first));
        Account accountB = accountRepository.findByAccountNumberWithLock(second)
                .orElseThrow(() -> new AccountNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND + second));

        Account source = accountA.getAccountNumber().equals(request.getFromAccountNumber())
                ? accountA : accountB;
        Account destination = source == accountA ? accountB : accountA;

        ValidationUtil.validateAccountActive(source);
        ValidationUtil.validateAccountActive(destination);
        ValidationUtil.validateSufficientBalance(source, request.getAmount());

        // Debit source
        BigDecimal srcBefore = source.getBalance();
        source.setBalance(srcBefore.subtract(request.getAmount()));

        // Credit destination
        BigDecimal dstBefore = destination.getBalance();
        destination.setBalance(dstBefore.add(request.getAmount()));

        accountRepository.save(source);
        accountRepository.save(destination);

        String sharedRef  = "TRF-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        String description = request.getDescription() != null ? request.getDescription() : "Fund Transfer";

        Transaction debit = buildTransaction(source, TransactionType.TRANSFER_DEBIT,
                request.getAmount(), srcBefore, source.getBalance(),
                destination.getAccountNumber(), description);
        debit.setTransactionRef(sharedRef + "-D");
        debit.setStatus(TransactionStatus.SUCCESS);

        Transaction credit = buildTransaction(destination, TransactionType.TRANSFER_CREDIT,
                request.getAmount(), dstBefore, destination.getBalance(),
                source.getAccountNumber(), description);
        credit.setTransactionRef(sharedRef + "-C");
        credit.setStatus(TransactionStatus.SUCCESS);

        transactionRepository.save(debit);
        transactionRepository.save(credit);

        log.info("Transfer ₹{} from {} to {} | Ref: {}",
                request.getAmount(), source.getAccountNumber(),
                destination.getAccountNumber(), sharedRef);

        return transactionMapper.toDTOList(List.of(debit, credit));
    }

    // ─── Queries ──────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getTransactionsByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        ErrorMessages.ACCOUNT_NOT_FOUND + accountNumber));
        return transactionMapper.toDTOList(
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId()));
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponseDTO getTransactionByRef(String transactionRef) {
        return transactionMapper.toDTO(
                transactionRepository.findByTransactionRef(transactionRef)
                        .orElseThrow(() -> new InvalidTransactionException(
                                "Transaction not found with ref: " + transactionRef)));
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    private Transaction buildTransaction(Account account, TransactionType type,
                                         BigDecimal amount, BigDecimal before,
                                         BigDecimal after, String relatedAccount,
                                         String description) {
        return Transaction.builder()
                .transactionRef(UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase())
                .account(account)
                .transactionType(type)
                .amount(amount)
                .balanceBefore(before)
                .balanceAfter(after)
                .relatedAccountNumber(relatedAccount)
                .description(description)
                .status(TransactionStatus.PENDING)
                .build();
    }
}