package stackly.banking_core_system.util;



import stackly.banking_core_system.constants.AppConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class DateUtil {

    private DateUtil() {}

    private static final DateTimeFormatter DATE_FMT      = DateTimeFormatter.ofPattern(AppConstants.DATE_FORMAT);
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern(AppConstants.DATE_TIME_FORMAT);

    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FMT) : null;
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATE_TIME_FMT) : null;
    }

    public static LocalDate parseDate(String date) {
        return LocalDate.parse(date, DATE_FMT);
    }

    public static LocalDateTime startOfDay(LocalDate date) {
        return date.atStartOfDay();
    }

    public static LocalDateTime endOfDay(LocalDate date) {
        return date.atTime(23, 59, 59);
    }
}