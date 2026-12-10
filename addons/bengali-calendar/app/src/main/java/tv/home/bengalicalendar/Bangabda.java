package tv.home.bengalicalendar;

import java.time.LocalDate;
import java.time.Year;

/**
 * Offline Bengali calendar (Bangabda) as kept in Bangladesh. Every year starts on April 14.
 * From 1426 (the 2019 revision): Boishakh to Ashwin have 31 days, Kartik to Magh and Choitro 30,
 * Falgun 29, or 30 when it falls in a Gregorian leap year.
 * Before 1426 (the 1987 calendar): Boishakh to Bhadro 31, the rest 30, Falgun 31 in a leap year.
 * The West Bengal calendar follows the sun and is not this one.
 */
final class Bangabda {
    static final int FIRST_YEAR = 1395, LAST_YEAR = 1500;
    private static final int REVISED_FROM = 1426;

    final int year, month, day;

    Bangabda(int year, int month, int day) { this.year = year; this.month = month; this.day = day; }

    static boolean supported(int year) { return year >= FIRST_YEAR && year <= LAST_YEAR; }

    private static LocalDate newYear(int year) { return LocalDate.of(year + 593, 4, 14); }

    /** 29 to 31; month is 1 (Boishakh) to 12 (Choitro). */
    static int daysInMonth(int year, int month) {
        if (!supported(year) || month < 1 || month > 12) throw new IllegalArgumentException(year + "/" + month);
        boolean leap = Year.isLeap(year + 594);  // Falgun is in the following Gregorian year
        if (year >= REVISED_FROM) return month <= 6 ? 31 : month == 11 ? (leap ? 30 : 29) : 30;
        return month <= 5 ? 31 : month == 11 && leap ? 31 : 30;
    }

    /** The Bengali date of a Gregorian day, or null outside the supported years. */
    static Bangabda of(LocalDate date) {
        int year = date.getYear() - 593;
        if (date.isBefore(newYear(year))) year--;
        if (!supported(year)) return null;
        long days = date.toEpochDay() - newYear(year).toEpochDay();
        for (int month = 1; month <= 12; month++) {
            int length = daysInMonth(year, month);
            if (days < length) return new Bangabda(year, month, (int) days + 1);
            days -= length;
        }
        return null;
    }

    LocalDate toGregorian() {
        if (day < 1 || day > daysInMonth(year, month)) throw new IllegalArgumentException(toString());
        long days = day - 1;
        for (int m = 1; m < month; m++) days += daysInMonth(year, m);
        return newYear(year).plusDays(days);
    }

    /** The first day of the month a number of months away, or null outside the supported years. */
    Bangabda plusMonths(int months) {
        int index = year * 12 + month - 1 + months;
        return supported(index / 12) ? new Bangabda(index / 12, index % 12 + 1, 1) : null;
    }

    /** The month count nearest to months that plusMonths still finds. */
    int clampMonths(int months) {
        int index = year * 12 + month - 1;
        return Math.max(FIRST_YEAR * 12 - index, Math.min((LAST_YEAR + 1) * 12 - 1 - index, months));
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof Bangabda)) return false;
        Bangabda that = (Bangabda) other;
        return year == that.year && month == that.month && day == that.day;
    }

    @Override public int hashCode() { return (year * 13 + month) * 32 + day; }

    @Override public String toString() { return String.format(java.util.Locale.ROOT, "%d-%02d-%02d", year, month, day); }
}
