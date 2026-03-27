package stackly.banking_core_system.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import stackly.banking_core_system.dto.request.DepositRequestDTO;
import stackly.banking_core_system.dto.request.TransferRequestDTO;
import stackly.banking_core_system.dto.request.WithdrawRequestDTO;
import stackly.banking_core_system.dto.response.TransactionResponseDTO;
import stackly.banking_core_system.service.TransactionService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transaction Management", description = "Deposit, withdrawal, and fund transfer operations")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    @Operation(summary = "Deposit funds into an account")
    public ResponseEntity<TransactionResponseDTO> deposit(
            @Valid @RequestBody DepositRequestDTO request) {
        return ResponseEntity.ok(transactionService.deposit(request));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw funds from an account")
    public ResponseEntity<TransactionResponseDTO> withdraw(
            @Valid @RequestBody WithdrawRequestDTO request) {
        return ResponseEntity.ok(transactionService.withdraw(request));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer funds between two accounts (returns debit + credit records)")
    public ResponseEntity<List<TransactionResponseDTO>> transfer(
            @Valid @RequestBody TransferRequestDTO request) {
        return ResponseEntity.ok(transactionService.transfer(request));
    }

    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "Get full transaction history for an account")
    public ResponseEntity<List<TransactionResponseDTO>> getTransactionHistory(
            @PathVariable String accountNumber) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccountNumber(accountNumber));
    }

    @GetMapping("/{transactionRef}")
    @Operation(summary = "Look up a specific transaction by its reference number")
    public ResponseEntity<TransactionResponseDTO> getTransaction(
            @PathVariable String transactionRef) {
        return ResponseEntity.ok(transactionService.getTransactionByRef(transactionRef));
    }
}