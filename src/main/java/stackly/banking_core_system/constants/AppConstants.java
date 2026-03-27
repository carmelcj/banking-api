package stackly.banking_core_system.constants;

public final class AppConstants {

    private AppConstants() {}

    // Account Number Prefixes
    public static final String SAVINGS_PREFIX  = "SAV";
    public static final String CURRENT_PREFIX  = "CUR";
    public static final int    ACCOUNT_NUMBER_LENGTH = 13;

    // Transaction Limits
    public static final double MAX_WITHDRAWAL_PER_TXN = 200_000.00;
    public static final double MAX_TRANSFER_PER_TXN   = 500_000.00;
    public static final double MIN_BALANCE_SAVINGS     = 500.00;
    public static final double MIN_BALANCE_CURRENT     = 0.00;

    // Pagination Defaults
    public static final int DEFAULT_PAGE      = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;

    // Date Formats
    public static final String DATE_FORMAT          = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT     = "yyyy-MM-dd HH:mm:ss";
}