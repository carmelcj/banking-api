package stackly.banking_core_system.util;


import stackly.banking_core_system.constants.AppConstants;
import stackly.banking_core_system.constants.ErrorMessages;
import stackly.banking_core_system.entity.Account;
import stackly.banking_core_system.entity.enums.AccountType;
import stackly.banking_core_system.exception.InsufficientBalanceException;
import stackly.banking_core_system.exception.InvalidTransactionException;

import java.math.BigDecimal;

public final class ValidationUtil {

    private ValidationUtil() {}

    public static void validateAccountActive(Account account) {
        if (!account.isActive()) {
            throw new InvalidTransactionException(ErrorMessages.ACCOUNT_INACTIVE);
        }
    }

    public static void validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException(ErrorMessages.INVALID_AMOUNT);
        }
    }

    public static void validateWithdrawalLimit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.valueOf(AppConstants.MAX_WITHDRAWAL_PER_TXN)) > 0) {
            throw new InvalidTransactionException(ErrorMessages.EXCEEDS_MAX_WITHDRAWAL);
        }
    }

    public static void validateTransferLimit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.valueOf(AppConstants.MAX_TRANSFER_PER_TXN)) > 0) {
            throw new InvalidTransactionException(ErrorMessages.EXCEEDS_MAX_TRANSFER);
        }
    }

    public static void validateSufficientBalance(Account account, BigDecimal amount) {
        BigDecimal minBalance = account.getAccountType() == AccountType.SAVINGS
                ? BigDecimal.valueOf(AppConstants.MIN_BALANCE_SAVINGS)
                : BigDecimal.valueOf(AppConstants.MIN_BALANCE_CURRENT);

        BigDecimal remaining = account.getBalance().subtract(amount);
        if (remaining.compareTo(minBalance) < 0) {
            throw new InsufficientBalanceException(
                    ErrorMessages.INSUFFICIENT_BALANCE + account.getBalance() +
                            ". Minimum balance required: " + minBalance);
        }
    }
}