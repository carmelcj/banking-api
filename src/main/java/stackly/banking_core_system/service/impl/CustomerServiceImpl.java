package stackly.banking_core_system.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import stackly.banking_core_system.constants.ErrorMessages;
import stackly.banking_core_system.dto.request.CustomerRequestDTO;
import stackly.banking_core_system.dto.response.CustomerResponseDTO;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.Customer;
import stackly.banking_core_system.exception.CustomerNotFoundException;
import stackly.banking_core_system.exception.InvalidTransactionException;
import stackly.banking_core_system.mapper.CustomerMapper;
import stackly.banking_core_system.repository.AccountRepository;
import stackly.banking_core_system.repository.CustomerRepository;
import stackly.banking_core_system.service.CustomerService;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CustomerMapper customerMapper;

    // ─── Create Customer ──────────────────────────────────────────────────────

    @Override
    public CustomerResponseDTO createCustomer(CustomerRequestDTO request) {
        log.info("Creating customer with email: {}", request.getEmail());

        // Step 1 — Check for duplicates
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new InvalidTransactionException(ErrorMessages.DUPLICATE_EMAIL);
        }
        if (customerRepository.existsByPanNumber(request.getPanNumber())) {
            throw new InvalidTransactionException(ErrorMessages.DUPLICATE_PAN);
        }

        // Step 2 — Save customer
        Customer customer = Customer.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .panNumber(request.getPanNumber().toUpperCase())
                .active(true)
                .build();

        customer = customerRepository.save(customer);

        // Step 3 — Save account first without account number
        // DB assigns a unique ID automatically via AUTO_INCREMENT
        Account account = Account.builder()
                .accountType(request.getAccountType())
                .balance(BigDecimal.ZERO)
                .customer(customer)
                .active(true)
                .build();

        account = accountRepository.save(account);

        // Step 4 — Use DB generated ID to build unique account number
        // ID is guaranteed unique so account number is guaranteed unique
        account.generateAccountNumber();
        account = accountRepository.save(account);

        customer.getAccounts().add(account);

        log.info("Customer created: {} with account: {}",
                customer.getId(), account.getAccountNumber());

        return customerMapper.toDTO(customer);
    }

    // ─── Get Customer By ID ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        ErrorMessages.CUSTOMER_NOT_FOUND + id));
        return customerMapper.toDTO(customer);
    }

    // ─── Get All Customers ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerMapper.toDTOList(customerRepository.findAll());
    }

    // ─── Update Customer ──────────────────────────────────────────────────────

    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        ErrorMessages.CUSTOMER_NOT_FOUND + id));

        // Check email uniqueness — ignore own email
        customerRepository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new InvalidTransactionException(
                                ErrorMessages.DUPLICATE_EMAIL);
                    }
                });

        // PAN number is immutable after creation — cannot be changed
        if (!customer.getPanNumber().equals(request.getPanNumber().toUpperCase())) {
            throw new InvalidTransactionException(
                    "PAN number cannot be changed after account creation.");
        }

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        customer = customerRepository.save(customer);
        log.info("Customer updated: {}", id);
        return customerMapper.toDTO(customer);
    }

    // ─── Deactivate Customer ──────────────────────────────────────────────────

    @Override
    public void deactivateCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        ErrorMessages.CUSTOMER_NOT_FOUND + id));

        // Check no account has a remaining balance
        boolean hasBalance = customer.getAccounts().stream()
                .anyMatch(a -> a.getBalance().compareTo(BigDecimal.ZERO) != 0);

        if (hasBalance) {
            throw new InvalidTransactionException(
                    "Customer cannot be deactivated. " +
                            "One or more accounts still have a remaining balance. " +
                            "Please withdraw all funds before closing.");
        }

        // Deactivate customer and all linked accounts
        customer.setActive(false);
        customer.getAccounts().forEach(a -> a.setActive(false));
        customerRepository.save(customer);

        log.info("Customer deactivated: {}", id);
    }
}
