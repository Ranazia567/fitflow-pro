package com.sms.ui.icons;

import javax.swing.*;
import java.awt.*;

/**
 * Central icon registry — Segoe MDL2 Assets on Windows, emoji fallback elsewhere.
 * Use {@link #with(String, String)} for consistent button labels.
 */
public final class AppIcons {

    private static final Font MDL2 = loadMdl2();
    private static final boolean USE_MDL2 = MDL2 != null;

    public static final String DASHBOARD   = "dashboard";
    public static final String MEMBERS     = "members";
    public static final String MEMBERSHIP  = "membership";
    public static final String ATTENDANCE  = "attendance";
    public static final String WORKOUT     = "workout";
    public static final String NUTRITION   = "nutrition";
    public static final String FOOD        = "food";
    public static final String REPORTS     = "reports";
    public static final String PAYMENTS    = "payments";
    public static final String REVENUE     = "revenue";
    public static final String PROGRESS    = "progress";
    public static final String SETTINGS    = "settings";
    public static final String LOGOUT      = "logout";
    public static final String PROFILE     = "profile";
    public static final String SEARCH      = "search";
    public static final String EDIT        = "edit";
    public static final String DELETE      = "delete";
    public static final String SAVE        = "save";
    public static final String ADD         = "add";
    public static final String REFRESH     = "refresh";
    public static final String CALENDAR    = "calendar";
    public static final String WEIGHT      = "weight";
    public static final String BMI         = "bmi";
    public static final String EXERCISE    = "exercise";
    public static final String TRAINER     = "trainer";
    public static final String STATS       = "stats";
    public static final String CHART       = "chart";
    public static final String MOTIVATION  = "motivation";
    public static final String HOME        = "home";
    public static final String EXPORT      = "export";
    public static final String FILTER      = "filter";
    public static final String CLOSE       = "close";

    private AppIcons() {}

    private static Font loadMdl2() {
        try {
            Font f = new Font("Segoe MDL2 Assets", Font.PLAIN, 14);
            if ("Segoe MDL2 Assets".equalsIgnoreCase(f.getFamily())) return f;
        } catch (Exception ignored) {}
        return null;
    }

    /** Icon glyph only. */
    public static String get(String key) {
        if (USE_MDL2) {
            String ch = mdl2Char(key);
            if (ch != null) return ch;
        }
        return emoji(key);
    }

    /** Icon + space + label for buttons and nav. */
    public static String with(String key, String label) {
        return get(key) + "  " + label;
    }

    /** Apply MDL2 font to a label when using MDL2 icons. */
    public static void styleIconLabel(JLabel label, String key) {
        if (USE_MDL2 && mdl2Char(key) != null) {
            label.setFont(MDL2.deriveFont(Font.PLAIN, 14f));
        }
    }

    private static String mdl2Char(String key) {
        return switch (key) {
            case DASHBOARD, HOME -> "\uE80F";
            case MEMBERS -> "\uE716";
            case MEMBERSHIP -> "\uE8D9";
            case ATTENDANCE, CALENDAR -> "\uE787";
            case WORKOUT, EXERCISE -> "\uE945";
            case NUTRITION, FOOD -> "\uE816";
            case REPORTS, CHART, STATS -> "\uE9D2";
            case PAYMENTS, REVENUE -> "\uEB42";
            case PROGRESS, WEIGHT -> "\uE9D9";
            case SETTINGS -> "\uE713";
            case LOGOUT -> "\uE7E8";
            case PROFILE -> "\uE77B";
            case SEARCH, FILTER -> "\uE721";
            case EDIT -> "\uE70F";
            case DELETE -> "\uE74D";
            case SAVE -> "\uE74E";
            case ADD -> "\uE710";
            case REFRESH -> "\uE72C";
            case BMI -> "\uE9D9";
            case TRAINER -> "\uE77B";
            case MOTIVATION -> "\uE734";
            case EXPORT -> "\uEDE1";
            case CLOSE -> "\uE711";
            default -> null;
        };
    }

    private static String emoji(String key) {
        return switch (key) {
            case DASHBOARD, HOME -> "🏠";
            case MEMBERS -> "👥";
            case MEMBERSHIP -> "💳";
            case ATTENDANCE, CALENDAR -> "📅";
            case WORKOUT, EXERCISE -> "🏋️";
            case NUTRITION -> "🥗";
            case FOOD -> "🍽️";
            case REPORTS, CHART, STATS -> "📊";
            case PAYMENTS, REVENUE -> "💰";
            case PROGRESS, WEIGHT, BMI -> "📈";
            case SETTINGS -> "⚙️";
            case LOGOUT -> "🚪";
            case PROFILE -> "👤";
            case SEARCH, FILTER -> "🔍";
            case EDIT -> "✏️";
            case DELETE -> "🗑";
            case SAVE -> "💾";
            case ADD -> "➕";
            case REFRESH -> "🔄";
            case TRAINER -> "🎯";
            case MOTIVATION -> "💡";
            case EXPORT -> "📤";
            case CLOSE -> "✕";
            default -> "•";
        };
    }
}
