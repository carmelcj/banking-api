package stackly.banking_core_system.util;

import org.junit.jupiter.api.Test;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.enums.AccountType;
import stackly.banking_core_system.exception.InsufficientBalanceException;
import stackly.banking_core_system.exception.InvalidTransactionException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    // ─── validatePositiveAmount ───────────────────────────────────────────────

    @Test
    void validatePositiveAmount_shouldPass_whenAmountIsPositive() {
        assertDoesNotThrow(() ->
                ValidationUtil.validatePositiveAmount(new BigDecimal("100.00")));
    }

    @Test
    void validatePositiveAmount_shouldThrow_whenAmountIsZero() {
        assertThrows(InvalidTransactionException.class, () ->
                ValidationUtil.validatePositiveAmount(BigDecimal.ZERO));
    }

    @Test
    void validatePositiveAmount_shouldThrow_whenAmountIsNegative() {
        assertThrows(InvalidTransactionException.class, () ->
                ValidationUtil.validatePositiveAmount(new BigDecimal("-50.00")));
    }

    @Test
    void validatePositiveAmount_shouldThrow_whenAmountIsNull() {
        assertThrows(InvalidTransactionException.class, () ->
                ValidationUtil.validatePositiveAmount(null));
    }

    // ─── validateAccountActive ────────────────────────────────────────────────

    @Test
    void validateAccountActive_shouldPass_whenActive() {
        Account account = Account.builder().active(true).build();

        assertDoesNotThrow(() -> ValidationUtil.validateAccountActive(account));
    }

    @Test
    void validateAccountActive_shouldThrow_whenInactive() {
        Account account = Account.builder().active(false).build();

        assertThrows(InvalidTransactionException.class, () ->
                ValidationUtil.validateAccountActive(account));
    }

    // ─── validateSufficientBalance ────────────────────────────────────────────

    @Test
    void validateSufficientBalance_shouldPass_forSavingsAboveMinimum() {
        Account account = Account.builder()
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("2000.00"))
                .build();

        // withdraw 1000 → leaves 1000 which is above 500 min
        assertDoesNotThrow(() ->
                ValidationUtil.validateSufficientBalance(account, new BigDecimal("1000.00")));
    }

    @Test
    void validateSufficientBalance_shouldThrow_forSavingsBelowMinimum() {
        Account account = Account.builder()
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("600.00"))
                .build();

        // withdraw 200 → leaves 400 which is below 500 min
        assertThrows(InsufficientBalanceException.class, () ->
                ValidationUtil.validateSufficientBalance(account, new BigDecimal("200.00")));
    }

    @Test
    void validateSufficientBalance_shouldPass_forCurrentAtZero() {
        Account account = Account.builder()
                .accountType(AccountType.CURRENT)
                .balance(new BigDecimal("500.00"))
                .build();

        // withdraw 500 → leaves 0 which is fine for CURRENT (min is 0)
        assertDoesNotThrow(() ->
                ValidationUtil.validateSufficientBalance(account, new BigDecimal("500.00")));
    }

    // ─── validateWithdrawalLimit ──────────────────────────────────────────────

    @Test
    void validateWithdrawalLimit_shouldThrow_whenExceedsLimit() {
        assertThrows(InvalidTransactionException.class, () ->
                ValidationUtil.validateWithdrawalLimit(new BigDecimal("300000.00")));
    }

    @Test
    void validateTransferLimit_shouldThrow_whenExceedsLimit() {
        assertThrows(InvalidTransactionException.class, () ->
                ValidationUtil.validateTransferLimit(new BigDecimal("600000.00")));
    }
}