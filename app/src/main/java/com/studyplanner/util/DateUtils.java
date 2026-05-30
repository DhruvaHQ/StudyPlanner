package com.studyplanner.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    private DateUtils() {}

    /** Midnight (00:00:00.000) of today in the local timezone. */
    public static long todayMidnight() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** Midnight of the date that is {@code offsetDays} days from today (negative = past). */
    public static long midnightOffset(int offsetDays) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.DAY_OF_YEAR, offsetDays);
        return c.getTimeInMillis();
    }

    /** Returns midnight of any epoch-millis timestamp. */
    public static long toMidnight(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** "Mon 7 Apr" */
    public static String formatDateShort(long millis) {
        return new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(new Date(millis));
    }

    /** "Monday, 7 April 2025" */
    public static String formatDateLong(long millis) {
        return new SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(new Date(millis));
    }

    /** "09:30" */
    public static String formatTime(int hour, int minute) {
        return String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
    }

    /** "1h 30m" or "45m" */
    public static String formatDuration(int minutes) {
        if (minutes < 60) return minutes + "m";
        int h = minutes / 60, m = minutes % 60;
        return m == 0 ? h + "h" : h + "h " + m + "m";
    }

    /** Single uppercase day letter: M T W T F S S */
    public static String dayLetter(long midnightMillis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(midnightMillis);
        String[] letters = {"S", "M", "T", "W", "T", "F", "S"};
        return letters[c.get(Calendar.DAY_OF_WEEK) - 1];
    }

    /** Day-of-month number as string. */
    public static String dayNumber(long midnightMillis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(midnightMillis);
        return String.valueOf(c.get(Calendar.DAY_OF_MONTH));
    }

    /** True if two midnight-millis values represent the same calendar day. */
    public static boolean isSameDay(long a, long b) {
        return toMidnight(a) == toMidnight(b);
    }

    /** "7 Apr" short date for display. */
    public static String formatShort(long millis) {
        return new SimpleDateFormat("d MMM", Locale.getDefault()).format(new Date(millis));
    }
}
