package com.gathin.tvhome;

import android.content.res.Resources;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

/**
 * Local patch: today's Bikram Sambat date for the header (nepali_date), three lines like the Nepali Calendar
 * add-on's panel: "आइतबार, मंसिर २०, २०८३", "Mangsir 20, 2083 BS", "Sunday, December 6, 2026".
 * With bengali_date also on, the same three lines show the Bengali calendar instead, as revised in Bangladesh
 * in 2019: "রবিবার, অগ্রহায়ণ ২১, ১৪৩৩", "Ogrohayon 21, 1433 BS".
 */
final class Nepali {
    private static final String[] MONTHS = {"बैशाख", "जेठ", "असार", "साउन", "भदौ", "असोज",
            "कार्तिक", "मंसिर", "पौष", "माघ", "फाल्गुन", "चैत"};
    private static final String[] MONTHS_LATIN = {"Baishakh", "Jestha", "Asar", "Shrawan", "Bhadra", "Asoj",
            "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"};
    /** Sunday first. */
    private static final String[] WEEKDAYS = {"आइतबार", "सोमबार", "मंगलबार", "बुधबार", "बिहीबार", "शुक्रबार", "शनिबार"};

    private static final String[] BN_MONTHS = {"বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
            "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"};
    private static final String[] BN_MONTHS_LATIN = {"Boishakh", "Joishtho", "Asharh", "Srabon", "Bhadro", "Ashwin",
            "Kartik", "Ogrohayon", "Poush", "Magh", "Falgun", "Choitro"};
    private static final String[] BN_WEEKDAYS = {"রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"};

    private Nepali() {}

    private static String digits(int number, char zero) {
        StringBuilder out = new StringBuilder();
        for (char c : Integer.toString(number).toCharArray()) out.append((char) (c - '0' + zero));
        return out.toString();
    }

    /**
     * {year, month 1-12, day} in the Bengali calendar as revised in Bangladesh in 2019: the year starts on
     * April 14, Boishakh to Ashwin have 31 days, Kartik to Magh and Choitro 30, Falgun 29 (30 in a Gregorian
     * leap year).
     */
    static int[] bengali(LocalDate date) {
        LocalDate start = LocalDate.of(date.getYear(), 4, 14);
        if (date.isBefore(start)) start = start.minusYears(1);
        int left = (int) (date.toEpochDay() - start.toEpochDay());
        boolean leap = start.plusYears(1).isLeapYear();  // Falgun falls in the following Gregorian year
        int month = 0;
        while (true) {
            int length = month < 6 ? 31 : month == 10 ? (leap ? 30 : 29) : 30;
            if (left < length || month == 11) break;
            left -= length;
            month++;
        }
        return new int[] {start.getYear() - 593, month + 1, left + 1};
    }

    /**
     * The Bikram Sambat date is the one in Nepal, whatever zone the set is in: a household abroad reads it to know
     * the day back home, while the Gregorian date beside it stays the set's own.
     */
    private static final java.time.ZoneId NEPAL = java.time.ZoneId.of("Asia/Kathmandu");

    /** "मंसिर २०, २०८३", or empty outside the table. */
    static String shortLine(Resources res) {
        if (res.getBoolean(R.bool.bengali_date)) {
            int[] bn = bengali(LocalDate.now());
            return BN_MONTHS[bn[1] - 1] + " " + digits(bn[2], '০') + ", " + digits(bn[0], '০');
        }
        BikramSambat bs = BikramSambat.of(LocalDate.now(NEPAL));
        return bs == null ? "" : MONTHS[bs.month - 1] + " " + digits(bs.day, '०') + ", " + digits(bs.year, '०');
    }

    static CharSequence today(Resources res) {
        LocalDate date = LocalDate.now();
        String gregorian = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(Locale.getDefault()));
        boolean bengali = res.getBoolean(R.bool.bengali_date);
        int year, month, day;
        // The weekday printed beside the Bikram Sambat date is Nepal's too.
        LocalDate there = bengali ? date : LocalDate.now(NEPAL);
        if (bengali) {
            int[] bn = bengali(date);
            year = bn[0];
            month = bn[1];
            day = bn[2];
        } else {
            BikramSambat bs = BikramSambat.of(there);
            if (bs == null) return gregorian;
            year = bs.year;
            month = bs.month;
            day = bs.day;
        }
        char zero = bengali ? '০' : '०';
        int weekday = there.getDayOfWeek().getValue() % 7;
        SpannableStringBuilder out = new SpannableStringBuilder();
        out.append((bengali ? BN_WEEKDAYS : WEEKDAYS)[weekday]).append(", ")
                .append((bengali ? BN_MONTHS : MONTHS)[month - 1])
                .append(" ").append(digits(day, zero)).append(", ").append(digits(year, zero));
        int small = out.length();
        // local_date_label names the place the Gregorian line is for ("Canada"); set, the Bikram Sambat line is
        // marked "Nepal" to match, since the two can be a day apart. Empty, both lines are unlabelled.
        String here = bengali ? "" : res.getString(R.string.local_date_label).trim();
        out.append("\n").append(here.isEmpty() ? "" : "Nepal  ·  ")
                .append((bengali ? BN_MONTHS_LATIN : MONTHS_LATIN)[month - 1]).append(" ")
                .append(String.valueOf(day)).append(", ")
                .append(String.valueOf(year)).append(" BS\n")
                .append(here.isEmpty() ? "" : here + "  ·  ").append(gregorian);
        out.setSpan(new RelativeSizeSpan(0.62f), small, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new ForegroundColorSpan(0xCCFFFFFF), small, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return out;
    }
}
