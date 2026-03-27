package stackly.banking_core_system.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class StatementResponseDTO {

    private String accountNumber;
    private String accountType;
    private String customerName;
    private BigDecimal openingBalance;
    private BigDecimal closingBalance;
    private BigDecimal totalCredits;
    private BigDecimal totalDebits;
    private LocalDate fromDate;
    private LocalDate toDate;
    private List<TransactionResponseDTO> transactions;
}