package stackly.banking_core_system.service.impl;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stackly.banking_core_system.constants.ErrorMessages;
import stackly.banking_core_system.dto.response.StatementResponseDTO;
import stackly.banking_core_system.dto.response.TransactionResponseDTO;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.Transaction;
import stackly.banking_core_system.entity.enums.TransactionType;
import stackly.banking_core_system.exception.AccountNotFoundException;
import stackly.banking_core_system.mapper.TransactionMapper;
import stackly.banking_core_system.repository.AccountRepository;
import stackly.banking_core_system.repository.TransactionRepository;
import stackly.banking_core_system.service.ReportService;
import stackly.banking_core_system.util.DateUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    @Override
    @Transactional(readOnly = true)
    public StatementResponseDTO getAccountStatement(String accountNumber, LocalDate from, LocalDate to) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        ErrorMessages.ACCOUNT_NOT_FOUND + accountNumber));

        List<Transaction> transactions = transactionRepository.findStatementByAccountAndDateRange(
                accountNumber, DateUtil.startOfDay(from), DateUtil.endOfDay(to));

        return buildStatement(account, transactions, from, to);
    }

    @Override
    @Transactional(readOnly = true)
    public StatementResponseDTO getDailyStatement(String accountNumber, LocalDate date) {
        return getAccountStatement(accountNumber, date, date);
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    private StatementResponseDTO buildStatement(Account account,
                                                List<Transaction> transactions,
                                                LocalDate from, LocalDate to) {
        List<TransactionResponseDTO> txnDTOs = transactionMapper.toDTOList(transactions);

        BigDecimal totalCredits = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.DEPOSIT
                        || t.getTransactionType() == TransactionType.TRANSFER_CREDIT)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebits = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.WITHDRAWAL
                        || t.getTransactionType() == TransactionType.TRANSFER_DEBIT)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Opening balance = current balance - net movement during period
        BigDecimal openingBalance = account.getBalance()
                .subtract(totalCredits)
                .add(totalDebits);

        StatementResponseDTO statement = new StatementResponseDTO();
        statement.setAccountNumber(account.getAccountNumber());
        statement.setAccountType(account.getAccountType().name());
        statement.setCustomerName(account.getCustomer().getFirstName()
                + " " + account.getCustomer().getLastName());
        statement.setOpeningBalance(openingBalance);
        statement.setClosingBalance(account.getBalance());
        statement.setTotalCredits(totalCredits);
        statement.setTotalDebits(totalDebits);
        statement.setFromDate(from);
        statement.setToDate(to);
        statement.setTransactions(txnDTOs);
        return statement;
    }
}