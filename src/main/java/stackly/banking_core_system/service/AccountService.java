package stackly.banking_core_system.service;


import stackly.banking_core_system.dto.request.AccountRequestDTO;
import stackly.banking_core_system.dto.response.AccountResponseDTO;

import java.util.List;

public interface AccountService {

    AccountResponseDTO createAccount(AccountRequestDTO request);

    AccountResponseDTO getAccountByNumber(String accountNumber);

    AccountResponseDTO getAccountById(Long id);

    List<AccountResponseDTO> getAccountsByCustomerId(Long customerId);

    void deactivateAccount(String accountNumber);
}