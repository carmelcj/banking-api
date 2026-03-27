package stackly.banking_core_system.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import stackly.banking_core_system.dto.request.AccountRequestDTO;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.Customer;
import stackly.banking_core_system.entity.enums.AccountType;
import stackly.banking_core_system.exception.AccountNotFoundException;
import stackly.banking_core_system.exception.CustomerNotFoundException;
import stackly.banking_core_system.exception.InvalidTransactionException;
import stackly.banking_core_system.mapper.AccountMapper;
import stackly.banking_core_system.repository.AccountRepository;
import stackly.banking_core_system.repository.CustomerRepository;
import stackly.banking_core_system.service.impl.AccountServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private AccountServiceImpl accountService;

    // ─── Helper ───────────────────────────────────────────────────────────────

    private Customer buildActiveCustomer() {
        return Customer.builder()
                .id(1L)
                .firstName("John")
                .active(true)
                .build();
    }

    private AccountRequestDTO buildRequest() {
        AccountRequestDTO request = new AccountRequestDTO();
        request.setCustomerId(1L);
        request.setAccountType(AccountType.SAVINGS);
        return request;
    }

    // ─── Create Account ───────────────────────────────────────────────────────

    @Test
    void createAccount_success() {
        Customer customer = buildActiveCustomer();
        Account account = Account.builder()
                .accountNumber("SAV0000000001")
                .accountType(AccountType.SAVINGS)
                .customer(customer)
                .active(true)
                .build();

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(accountRepository.save(any())).thenReturn(account);
        when(accountMapper.toDTO(any())).thenReturn(null);

        assertDoesNotThrow(() -> accountService.createAccount(buildRequest()));
        verify(accountRepository, times(2)).save(any());
    }

    @Test
    void createAccount_shouldThrow_whenCustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> accountService.createAccount(buildRequest()));

        verify(accountRepository, never()).save(any());
    }

    @Test
    void createAccount_shouldThrow_whenCustomerIsInactive() {
        Customer inactiveCustomer = buildActiveCustomer();
        inactiveCustomer.setActive(false);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(inactiveCustomer));

        assertThrows(InvalidTransactionException.class,
                () -> accountService.createAccount(buildRequest()));

        verify(accountRepository, never()).save(any());
    }

    // ─── Get Account ──────────────────────────────────────────────────────────

    @Test
    void getAccountByNumber_success() {
        Account account = Account.builder()
                .accountNumber("SAV0000000001")
                .active(true)
                .build();

        when(accountRepository.findByAccountNumber("SAV0000000001"))
                .thenReturn(Optional.of(account));
        when(accountMapper.toDTO(any())).thenReturn(null);

        assertDoesNotThrow(() -> accountService.getAccountByNumber("SAV0000000001"));
    }

    @Test
    void getAccountByNumber_shouldThrow_whenNotFound() {
        when(accountRepository.findByAccountNumber("SAV9999999999"))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccountByNumber("SAV9999999999"));
    }

    @Test
    void getAccountsByCustomerId_success() {
        when(customerRepository.existsById(1L)).thenReturn(true);
        when(accountRepository.findByCustomerIdAndActiveTrue(1L))
                .thenReturn(java.util.List.of());
        when(accountMapper.toDTOList(any())).thenReturn(java.util.List.of());

        assertDoesNotThrow(() -> accountService.getAccountsByCustomerId(1L));
    }

    @Test
    void getAccountsByCustomerId_shouldThrow_whenCustomerNotFound() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThrows(CustomerNotFoundException.class,
                () -> accountService.getAccountsByCustomerId(99L));
    }

    // ─── Deactivate Account ───────────────────────────────────────────────────

    @Test
    void deactivateAccount_success() {
        Account account = Account.builder()
                .accountNumber("SAV0000000001")
                .active(true)
                .build();

        when(accountRepository.findByAccountNumber("SAV0000000001"))
                .thenReturn(Optional.of(account));

        accountService.deactivateAccount("SAV0000000001");

        assertFalse(account.isActive());
        verify(accountRepository).save(account);
    }

    @Test
    void deactivateAccount_shouldThrow_whenAccountNotFound() {
        when(accountRepository.findByAccountNumber("SAV9999999999"))
                .thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> accountService.deactivateAccount("SAV9999999999"));
    }
}