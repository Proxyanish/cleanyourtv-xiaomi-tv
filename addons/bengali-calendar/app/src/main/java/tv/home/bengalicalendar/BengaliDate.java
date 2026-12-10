package tv.home.bengalicalendar;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Names, numerals and the fixed-date national days of the Bengali calendar of Bangladesh. */
final class BengaliDate {
    static final String[] MONTHS = {"বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
            "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"};
    static final String[] MONTHS_LATIN = {"Boishakh", "Joishtho", "Asharh", "Srabon", "Bhadro", "Ashwin",
            "Kartik", "Ogrohayon", "Poush", "Magh", "Falgun", "Choitro"};
    /** Sunday first. */
    static final String[] WEEKDAYS = {"রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"};
    static final String[] WEEKDAYS_SHORT = {"রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি"};

    /**
     * Days kept on a fixed Bengali date since the 2019 revision, {month, day}, in the order of
     * R.array.national_days. Festivals that follow the moon (the Eids, Durga Puja) are not here.
     */
    private static final int[][] NATIONAL_DAYS = {
            {1, 1},   // Pohela Boishakh, New Year, April 14
            {1, 25},  // Rabindra Jayanti, May 8
            {2, 11},  // Nazrul Jayanti, May 25
            {9, 1},   // Victory Day, December 16
            {11, 1},  // Pohela Falgun, February 14
            {11, 8},  // Language Martyrs' Day, February 21
            {12, 12}, // Independence Day, March 26
    };

    private BengaliDate() {}

    /** Western digits to Bengali digits; everything else is kept. */
    static String digits(CharSequence text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            out.append(c >= '0' && c <= '9' ? (char) (c - '0' + '\u09e6') : c);
        }
        return out.toString();
    }

    static String digits(int number) { return digits(Integer.toString(number)); }

    /** Sunday = 0 to Saturday = 6. */
    static int weekday(LocalDate date) { return date.getDayOfWeek().getValue() % 7; }

    /** Friday and Saturday, the weekend in Bangladesh, shown in red like the holidays. */
    static boolean weekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY;
    }

    static String text(Bangabda bs, LocalDate date) {
        return WEEKDAYS[weekday(date)] + ", " + MONTHS[bs.month - 1] + " " + digits(bs.day) + ", " + digits(bs.year);
    }

    /** "Ogrohayon 21, 1433 BS" */
    static String latin(Bangabda bs) { return MONTHS_LATIN[bs.month - 1] + " " + bs.day + ", " + bs.year + " BS"; }

    static String monthTitle(Bangabda bs) {
        return MONTHS[bs.month - 1] + " " + digits(bs.year) + " · " + MONTHS_LATIN[bs.month - 1] + " " + bs.year;
    }

    /** 1-based index into R.array.national_days, or 0 when the day is none of them. */
    static int nationalDay(Bangabda bs) {
        if (bs.year < 1426) return 0;  // the dates above are those of the revised calendar
        for (int i = 0; i < NATIONAL_DAYS.length; i++) {
            if (NATIONAL_DAYS[i][0] == bs.month && NATIONAL_DAYS[i][1] == bs.day) return i + 1;
        }
        return 0;
    }

    static int nationalDayCount() { return NATIONAL_DAYS.length; }
}
