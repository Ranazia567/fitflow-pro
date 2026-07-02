package com.sms.ui.components;

import com.sms.model.Member;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Reusable membership status badge — Active / Expiring Soon / Expired.
 */
public final class MembershipBadge {

    private MembershipBadge() {}

    public static JLabel create(Member member) {
        return create(member != null ? member.getCalculatedStatus() : AppConstants.STATUS_EXPIRED);
    }

    public static JLabel create(String status) {
        Color bg = switch (status) {
            case AppConstants.STATUS_ACTIVE -> UITheme.ACCENT_GREEN;
            case AppConstants.STATUS_EXPIRING -> UITheme.ACCENT_AMBER;
            default -> UITheme.ACCENT_RED;
        };

        String label = switch (status) {
            case AppConstants.STATUS_ACTIVE -> "ACTIVE";
            case AppConstants.STATUS_EXPIRING -> "EXPIRING SOON";
            default -> "EXPIRED";
        };

        JLabel badge = UITheme.label("  " + label + "  ", UITheme.FONT_SMALL, Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return badge;
    }
}
