package stackly.banking_core_system.service;

import stackly.banking_core_system.dto.request.DepositRequestDTO;
import stackly.banking_core_system.dto.request.TransferRequestDTO;
import stackly.banking_core_system.dto.request.WithdrawRequestDTO;
import stackly.banking_core_system.dto.response.TransactionResponseDTO;

import java.util.List;

public interface TransactionService {

    TransactionResponseDTO deposit(DepositRequestDTO request);

    TransactionResponseDTO withdraw(WithdrawRequestDTO request);

    List<TransactionResponseDTO> transfer(TransferRequestDTO request);

    List<TransactionResponseDTO> getTransactionsByAccountNumber(String accountNumber);

    TransactionResponseDTO getTransactionByRef(String transactionRef);
}