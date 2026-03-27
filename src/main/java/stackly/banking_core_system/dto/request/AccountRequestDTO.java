package stackly.banking_core_system.dto.request;


import jakarta.validation.constraints.NotNull;
import lombok.Data;
import stackly.banking_core_system.entity.enums.AccountType;

@Data
public class AccountRequestDTO {

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    @NotNull(message = "Account type is required")
    private AccountType accountType;
}