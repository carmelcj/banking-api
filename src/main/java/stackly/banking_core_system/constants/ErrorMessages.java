package stackly.banking_core_system.constants;

public final class ErrorMessages {

    private ErrorMessages() {}

    public static final String CUSTOMER_NOT_FOUND      = "Customer not found with id: ";
    public static final String ACCOUNT_NOT_FOUND       = "Account not found with number: ";
    public static final String ACCOUNT_ID_NOT_FOUND    = "Account not found with id: ";
    public static final String INSUFFICIENT_BALANCE    = "Insufficient balance. Available: ";
    public static final String INVALID_AMOUNT          = "Transaction amount must be positive.";
    public static final String SAME_ACCOUNT_TRANSFER   = "Source and destination accounts cannot be the same.";
    public static final String ACCOUNT_INACTIVE        = "Account is inactive.";
    public static final String CUSTOMER_INACTIVE       = "Customer account is inactive.";
    public static final String EXCEEDS_MAX_WITHDRAWAL  = "Amount exceeds maximum withdrawal limit per transaction.";
    public static final String EXCEEDS_MAX_TRANSFER    = "Amount exceeds maximum transfer limit per transaction.";
    public static final String MIN_BALANCE_BREACH      = "Transaction would violate minimum balance requirement.";
    public static final String DUPLICATE_EMAIL         = "A customer with this email already exists.";
    public static final String DUPLICATE_PAN           = "A customer with this PAN number already exists.";
}