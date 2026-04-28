package com.pocketpal.util;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AppUtils {

    private static final Locale ZA = new Locale("en", "ZA");

    // ─── Currency ────────────────────────────────────────────────────────────

    public static String formatAmount(double amount) {
        return String.format(ZA, "R %.2f", amount);
    }

    public static String formatAmountShort(double amount) {
        if (amount >= 1_000_000) return String.format(ZA, "R %.1fM", amount / 1_000_000);
        if (amount >= 1_000)    return String.format(ZA, "R %.1fK", amount / 1_000);
        return formatAmount(amount);
    }

    // ─── Dates ───────────────────────────────────────────────────────────────

    public static final String DB_DATE_FORMAT = "yyyy-MM-dd";
    public static final String DISPLAY_DATE_FORMAT = "dd MMM yyyy";

    public static String todayString() {
        return new SimpleDateFormat(DB_DATE_FORMAT, Locale.getDefault()).format(new Date());
    }

    public static String formatDisplayDate(String dbDate) {
        try {
            SimpleDateFormat in = new SimpleDateFormat(DB_DATE_FORMAT, Locale.getDefault());
            SimpleDateFormat out = new SimpleDateFormat(DISPLAY_DATE_FORMAT, Locale.getDefault());
            Date d = in.parse(dbDate);
            return d != null ? out.format(d) : dbDate;
        } catch (Exception e) {
            return dbDate;
        }
    }

    public static String getMonthStart() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        return new SimpleDateFormat(DB_DATE_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    public static String getMonthEnd() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        return new SimpleDateFormat(DB_DATE_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    public static String getWeekStart() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        return new SimpleDateFormat(DB_DATE_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    public static String getLastMonthStart() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        return new SimpleDateFormat(DB_DATE_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    public static String getLastMonthEnd() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        return new SimpleDateFormat(DB_DATE_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    public static String get3MonthsAgo() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -3);
        return new SimpleDateFormat(DB_DATE_FORMAT, Locale.getDefault()).format(cal.getTime());
    }

    // ─── Greeting ────────────────────────────────────────────────────────────

    public static String getGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning,";
        if (hour < 17) return "Good afternoon,";
        return "Good evening,";
    }

    // ─── Category icon ───────────────────────────────────────────────────────

    public static int getCategoryColor(String category) {
        if (category == null) return 0xFF95A5A6;
        switch (category.toLowerCase()) {
            case "food":          return 0xFFE74C3C;
            case "transport":     return 0xFF3498DB;
            case "bills":         return 0xFF9B59B6;
            case "entertainment": return 0xFFE67E22;
            case "health":        return 0xFF1ABC9C;
            case "shopping":      return 0xFFF39C12;
            case "savings":       return 0xFF27AE60;
            case "income":        return 0xFF2ECC71;
            default:              return 0xFF95A5A6;
        }
    }

    public static String getCategoryEmoji(String category) {
        if (category == null) return "💰";
        switch (category.toLowerCase()) {
            case "food":          return "🍔";
            case "transport":     return "🚌";
            case "bills":         return "📄";
            case "entertainment": return "🎬";
            case "health":        return "💊";
            case "shopping":      return "🛍️";
            case "savings":       return "🏦";
            case "income":        return "💵";
            default:              return "💰";
        }
    }
}
