package stackly.banking_core_system.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import stackly.banking_core_system.dto.request.AccountRequestDTO;
import stackly.banking_core_system.dto.response.AccountResponseDTO;
import stackly.banking_core_system.service.AccountService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management", description = "Savings/current accounts with balance tracking")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @Operation(summary = "Open a new account for an existing customer")
    public ResponseEntity<AccountResponseDTO> createAccount(
            @Valid @RequestBody AccountRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(request));
    }

    @GetMapping("/{accountNumber}")
    @Operation(summary = "Fetch account details by account number")
    public ResponseEntity<AccountResponseDTO> getAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccountByNumber(accountNumber));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List all active accounts for a customer")
    public ResponseEntity<List<AccountResponseDTO>> getAccountsByCustomer(
            @PathVariable Long customerId) {
        return ResponseEntity.ok(accountService.getAccountsByCustomerId(customerId));
    }

    @DeleteMapping("/{accountNumber}")
    @Operation(summary = "Deactivate an account (soft delete)")
    public ResponseEntity<Void> deactivateAccount(@PathVariable String accountNumber) {
        accountService.deactivateAccount(accountNumber);
        return ResponseEntity.noContent().build();
    }
}