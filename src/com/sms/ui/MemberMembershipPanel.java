package com.sms.ui;

import com.sms.model.Member;
import com.sms.model.Session;
import com.sms.ui.components.MembershipBadge;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Member-facing membership details panel. */
public class MemberMembershipPanel extends JPanel {

    public MemberMembershipPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        Member user = Session.getCurrentUser();
        if (user == null) return;

        content.add(UITheme.label("My Membership", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(20));

        JPanel card = UITheme.card(new BorderLayout(0, 16));
        card.setBorder(new EmptyBorder(28, 28, 28, 28));
        card.setMaximumSize(new Dimension(9999, 280));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UITheme.label(user.getMembershipPlan() != null ? user.getMembershipPlan() : "No Plan",
                UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        top.add(MembershipBadge.create(user), BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(4, 1, 0, 10));
        details.setOpaque(false);
        details.add(detailRow("Joined", user.getJoiningDate()));
        details.add(detailRow("Expires", user.getExpiryDate()));
        long days = user.getDaysRemaining();
        details.add(detailRow("Days Remaining", days > 0 ? days + " days" : "Expired"));
        details.add(detailRow("Goal", user.getGoal() != null ? user.getGoal() : "Maintenance"));
        card.add(details, BorderLayout.CENTER);

        if (AppConstants.STATUS_EXPIRED.equals(user.getCalculatedStatus())) {
            JLabel renew = UITheme.label("Contact your trainer to renew your membership.",
                    UITheme.FONT_BODY, UITheme.ACCENT_RED);
            card.add(renew, BorderLayout.SOUTH);
        }

        content.add(card);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        removeAll();
        buildUI();
        revalidate();
        repaint();
    }

    private JPanel detailRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(UITheme.label(label, UITheme.FONT_SMALL, UITheme.TEXT_MUTED), BorderLayout.WEST);
        row.add(UITheme.label(value != null ? value : "—", UITheme.FONT_BODY, UITheme.TEXT_PRIMARY), BorderLayout.EAST);
        return row;
    }
}
