package stackly.banking_core_system.audit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import stackly.banking_core_system.service.AuditService;

import java.util.Arrays;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditService auditService;

    // ─── Around — log entry and exit timing for every service method ──────────

    @Around("execution(* stackly.banking_core_system.service.impl.*.*(..))")
    public Object logServiceCall(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().toShortString();
        long start = System.currentTimeMillis();
        log.debug("→ Entering: {} | args: {}", method, Arrays.toString(pjp.getArgs()));

        Object result = pjp.proceed();

        long elapsed = System.currentTimeMillis() - start;
        log.debug("← Exiting:  {} | time: {}ms", method, elapsed);
        return result;
    }

    // ─── AfterReturning — audit successful transactions ───────────────────────

    @AfterReturning(
            pointcut = "execution(* stackly.banking_core_system.service.impl.TransactionServiceImpl.deposit(..))"
                    + " || execution(* stackly.banking_core_system.service.impl.TransactionServiceImpl.withdraw(..))"
                    + " || execution(* stackly.banking_core_system.service.impl.TransactionServiceImpl.transfer(..))",
            returning = "result")
    public void auditTransaction(JoinPoint jp, Object result) {
        try {
            String action = jp.getSignature().getName().toUpperCase();
            String details = "Method: " + jp.getSignature().toShortString()
                    + " | Args: " + Arrays.toString(jp.getArgs());
            auditService.log("TRANSACTION", "N/A", action, "SYSTEM", details);
        } catch (Exception ex) {
            log.warn("Audit logging failed (non-fatal): {}", ex.getMessage());
        }
    }

    // ─── AfterThrowing — audit any service failure ────────────────────────────

    @AfterThrowing(
            pointcut = "execution(* stackly.banking_core_system.service.impl.*.*(..))",
            throwing = "exception")
    public void auditFailure(JoinPoint jp, Throwable exception) {
        try {
            String method = jp.getSignature().toShortString();
            String details = "FAILED | method: " + method
                    + " | error: " + exception.getMessage();
            auditService.log("ERROR", "N/A", "SERVICE_FAILURE", "SYSTEM", details);
        } catch (Exception logEx) {
            log.warn("Audit failure logging failed: {}", logEx.getMessage());
        }
    }
}
