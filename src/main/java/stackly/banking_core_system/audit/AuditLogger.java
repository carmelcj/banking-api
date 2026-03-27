package stackly.banking_core_system.audit;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import stackly.banking_core_system.service.AuditService;

@Component
@RequiredArgsConstructor
public class AuditLogger {

    private final AuditService auditService;

    public void logCustomerAction(Long customerId, String action, String details) {
        auditService.log("CUSTOMER", String.valueOf(customerId), action, "SYSTEM", details);
    }

    public void logAccountAction(String accountNumber, String action, String details) {
        auditService.log("ACCOUNT", accountNumber, action, "SYSTEM", details);
    }

    public void logTransactionAction(String txnRef, String action, String details) {
        auditService.log("TRANSACTION", txnRef, action, "SYSTEM", details);
    }
}