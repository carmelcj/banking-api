package stackly.banking_core_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stackly.banking_core_system.constants.ErrorMessages;
import stackly.banking_core_system.dto.request.AccountRequestDTO;
import stackly.banking_core_system.dto.response.AccountResponseDTO;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.Customer;
import stackly.banking_core_system.exception.AccountNotFoundException;
import stackly.banking_core_system.exception.CustomerNotFoundException;
import stackly.banking_core_system.exception.InvalidTransactionException;
import stackly.banking_core_system.mapper.AccountMapper;
import stackly.banking_core_system.repository.AccountRepository;
import stackly.banking_core_system.repository.CustomerRepository;
import stackly.banking_core_system.service.AccountService;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountMapper accountMapper;

    // ─── Create Account ───────────────────────────────────────────────────────

    @Override
    public AccountResponseDTO createAccount(AccountRequestDTO request) {

        // Step 1 — Validate customer exists and is active
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(
                        ErrorMessages.CUSTOMER_NOT_FOUND + request.getCustomerId()));

        if (!customer.isActive()) {
            throw new InvalidTransactionException(ErrorMessages.CUSTOMER_INACTIVE);
        }

        // Step 2 — Save account first without account number
        // DB assigns a unique ID automatically via AUTO_INCREMENT
        Account account = Account.builder()
                .accountType(request.getAccountType())
                .balance(BigDecimal.ZERO)
                .customer(customer)
                .active(true)
                .build();

        account = accountRepository.save(account);

        // Step 3 — Use DB generated ID to build unique account number
        // ID is guaranteed unique so account number is guaranteed unique
        account.generateAccountNumber();
        account = accountRepository.save(account);

        log.info("Account created: {} for customer: {}",
                account.getAccountNumber(), customer.getId());

        return accountMapper.toDTO(account);
    }

    // ─── Get Account By Number ────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public AccountResponseDTO getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        ErrorMessages.ACCOUNT_NOT_FOUND + accountNumber));
        return accountMapper.toDTO(account);
    }

    // ─── Get Account By ID ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public AccountResponseDTO getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(
                        ErrorMessages.ACCOUNT_ID_NOT_FOUND + id));
        return accountMapper.toDTO(account);
    }

    // ─── Get Accounts By Customer ID ──────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAccountsByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException(
                    ErrorMessages.CUSTOMER_NOT_FOUND + customerId);
        }
        return accountMapper.toDTOList(
                accountRepository.findByCustomerIdAndActiveTrue(customerId));
    }

    // ─── Deactivate Account ───────────────────────────────────────────────────

    @Override
    public void deactivateAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        ErrorMessages.ACCOUNT_NOT_FOUND + accountNumber));

        // Check balance is zero before deactivating
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new InvalidTransactionException(
                    "Account cannot be closed. Please withdraw remaining balance of "
                            + account.getBalance() + " before closing.");
        }

        account.setActive(false);
        accountRepository.save(account);
        log.info("Account deactivated: {}", accountNumber);
    }
}