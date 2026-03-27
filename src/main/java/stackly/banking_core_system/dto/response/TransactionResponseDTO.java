package stackly.banking_core_system.dto.response;


import lombok.Data;
import stackly.banking_core_system.entity.enums.TransactionStatus;
import stackly.banking_core_system.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponseDTO {

    private Long id;
    private String transactionRef;
    private TransactionType transactionType;
    private TransactionStatus status;
    private BigDecimal amount;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;
    private String relatedAccountNumber;
    private String description;
    private String accountNumber;
    private LocalDateTime createdAt;
}
