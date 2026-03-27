package stackly.banking_core_system.dto.response;


import lombok.Data;
import stackly.banking_core_system.entity.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AccountResponseDTO {

    private Long id;
    private String accountNumber;
    private AccountType accountType;
    private BigDecimal balance;
    private boolean active;
    private Long customerId;
    private String customerName;
    private LocalDateTime createdAt;
}