package stackly.banking_core_system.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import stackly.banking_core_system.dto.request.CustomerRequestDTO;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.Customer;
import stackly.banking_core_system.entity.enums.AccountType;
import stackly.banking_core_system.exception.CustomerNotFoundException;
import stackly.banking_core_system.exception.InvalidTransactionException;
import stackly.banking_core_system.mapper.CustomerMapper;
import stackly.banking_core_system.repository.AccountRepository;
import stackly.banking_core_system.repository.CustomerRepository;
import stackly.banking_core_system.service.impl.CustomerServiceImpl;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerServiceImpl customerService;

    // ─── Helper ───────────────────────────────────────────────────────────────

    private CustomerRequestDTO buildRequest() {
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john@example.com");
        request.setPhone("9876543210");
        request.setPanNumber("ABCDE1234F");
        request.setAccountType(AccountType.SAVINGS);
        return request;
    }

    private Customer buildCustomer() {
        return Customer.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phone("9876543210")
                .panNumber("ABCDE1234F")
                .active(true)
                .accounts(new ArrayList<>())
                .build();
    }

    // ─── Create Customer ──────────────────────────────────────────────────────

    @Test
    void createCustomer_success() {
        when(customerRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(customerRepository.existsByPanNumber("ABCDE1234F")).thenReturn(false);
        when(customerRepository.save(any())).thenReturn(buildCustomer());
        when(accountRepository.save(any())).thenReturn(new Account());
        when(customerMapper.toDTO(any())).thenReturn(null);

        assertDoesNotThrow(() -> customerService.createCustomer(buildRequest()));

        verify(customerRepository).save(any());
        verify(accountRepository, times(2)).save(any());
    }

    @Test
    void createCustomer_shouldThrow_whenEmailAlreadyExists() {
        when(customerRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(InvalidTransactionException.class,
                () -> customerService.createCustomer(buildRequest()));

        verify(customerRepository, never()).save(any());
    }

    @Test
    void createCustomer_shouldThrow_whenPanAlreadyExists() {
        when(customerRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(customerRepository.existsByPanNumber("ABCDE1234F")).thenReturn(true);

        assertThrows(InvalidTransactionException.class,
                () -> customerService.createCustomer(buildRequest()));

        verify(customerRepository, never()).save(any());
    }

    // ─── Get Customer ─────────────────────────────────────────────────────────

    @Test
    void getCustomerById_success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(buildCustomer()));
        when(customerMapper.toDTO(any())).thenReturn(null);

        assertDoesNotThrow(() -> customerService.getCustomerById(1L));
    }

    @Test
    void getCustomerById_shouldThrow_whenNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> customerService.getCustomerById(99L));
    }

    // ─── Update Customer ──────────────────────────────────────────────────────

    @Test
    void updateCustomer_success() {
        Customer customer = buildCustomer();

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(customer)); // same customer, not a duplicate
        when(customerRepository.save(any())).thenReturn(customer);
        when(customerMapper.toDTO(any())).thenReturn(null);

        assertDoesNotThrow(() -> customerService.updateCustomer(1L, buildRequest()));
    }

    @Test
    void updateCustomer_shouldThrow_whenEmailTakenByAnotherCustomer() {
        Customer existing = buildCustomer();
        existing.setId(2L); // different customer owns this email

        when(customerRepository.findById(1L)).thenReturn(Optional.of(buildCustomer()));
        when(customerRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(existing));

        assertThrows(InvalidTransactionException.class,
                () -> customerService.updateCustomer(1L, buildRequest()));
    }

    @Test
    void updateCustomer_shouldThrow_whenCustomerNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> customerService.updateCustomer(99L, buildRequest()));
    }

    // ─── Deactivate Customer ──────────────────────────────────────────────────

    @Test
    void deactivateCustomer_shouldDeactivateAllLinkedAccounts() {
        Account account1 = Account.builder().active(true).build();
        Account account2 = Account.builder().active(true).build();

        Customer customer = buildCustomer();
        customer.getAccounts().add(account1);
        customer.getAccounts().add(account2);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.deactivateCustomer(1L);

        assertFalse(customer.isActive());
        assertFalse(account1.isActive());
        assertFalse(account2.isActive());
        verify(customerRepository).save(customer);
    }
}