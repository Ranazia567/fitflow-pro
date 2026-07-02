package com.sms.ui;

import com.sms.model.Session;
import com.sms.ui.components.MembershipBadge;
import com.sms.ui.icons.AppIcons;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MemberMainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final MemberDashboardPanel dashboardPanel = new MemberDashboardPanel();
    private final MemberProfilePanel profilePanel = new MemberProfilePanel();
    private final MemberMembershipPanel membershipPanel = new MemberMembershipPanel();
    private final MemberPaymentPanel paymentPanel = new MemberPaymentPanel();
    private final MemberWorkoutPanel workoutPanel = new MemberWorkoutPanel();
    private final MemberNutritionPanel nutritionPanel = new MemberNutritionPanel();
    private final MemberProgressPanel progressPanel = new MemberProgressPanel();
    private final MemberAttendancePanel attendancePanel = new MemberAttendancePanel();
    private final MemberMotivationPanel motivationPanel = new MemberMotivationPanel();
    private final JPanel lockPanel = createLockScreenPanel();

    private JButton activeNavButton;
    private JLabel headerBadge;

    public MemberMainFrame() {
        setTitle(AppConstants.APP_NAME + " — Member");
        setSize(FrameUtils.adaptiveFrameSize());
        setLocationRelativeTo(null);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        FrameUtils.installExitConfirmation(this);
        buildUI();
    }

    private void buildUI() {
        JPanel root = FrameUtils.createGlassRoot();
        root.add(createHeader(), BorderLayout.NORTH);

        contentPanel.setOpaque(false);
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(profilePanel, "PROFILE");
        contentPanel.add(membershipPanel, "MEMBERSHIP");
        contentPanel.add(paymentPanel, "PAYMENTS");
        contentPanel.add(workoutPanel, "WORKOUT");
        contentPanel.add(nutritionPanel, "NUTRITION");
        contentPanel.add(progressPanel, "PROGRESS");
        contentPanel.add(attendancePanel, "ATTENDANCE");
        contentPanel.add(motivationPanel, "MOTIVATION");
        contentPanel.add(lockPanel, "LOCK_SCREEN");

        JPanel mainArea = new JPanel(new BorderLayout(10, 0));
        mainArea.setOpaque(false);
        mainArea.setBorder(new EmptyBorder(0, 10, 10, 10));
        mainArea.add(createSidebar(), BorderLayout.WEST);
        mainArea.add(contentPanel, BorderLayout.CENTER);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        header.add(UITheme.label(AppConstants.APP_NAME, UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.WEST);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER));
        center.setOpaque(false);
        if (Session.getCurrentUser() != null) {
            headerBadge = MembershipBadge.create(Session.getCurrentUser());
            center.add(headerBadge);
        }
        header.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(FrameUtils.createLogoutButton(this));
        actions.add(FrameUtils.createCloseButton(this));
        header.add(actions, BorderLayout.EAST);

        FrameUtils.enableDrag(this, header);
        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebar = UITheme.card(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(16, 0, 16, 0));

        JPanel menuList = new JPanel();
        menuList.setLayout(new BoxLayout(menuList, BoxLayout.Y_AXIS));
        menuList.setOpaque(false);

        addNav(menuList, AppIcons.DASHBOARD, "Dashboard", "DASHBOARD", false);
        addNav(menuList, AppIcons.PROFILE, "My Profile", "PROFILE", false);
        addNav(menuList, AppIcons.MEMBERSHIP, "My Membership", "MEMBERSHIP", false);
        addNav(menuList, AppIcons.PAYMENTS, "Payment History", "PAYMENTS", false);
        addNav(menuList, AppIcons.WORKOUT, "Workout Plan", "WORKOUT", true);
        addNav(menuList, AppIcons.NUTRITION, "Nutrition Plan", "NUTRITION", true);
        addNav(menuList, AppIcons.PROGRESS, "My Progress", "PROGRESS", true);
        addNav(menuList, AppIcons.ATTENDANCE, "Attendance", "ATTENDANCE", true);
        addNav(menuList, AppIcons.MOTIVATION, "Motivation", "MOTIVATION", true);

        sidebar.add(FrameUtils.createScrollPane(menuList), BorderLayout.CENTER);
        return sidebar;
    }

    private void addNav(JPanel parent, String iconKey, String text, String cardKey, boolean premium) {
        boolean expired = Session.isMembershipExpired();
        JButton btn = new JButton(AppIcons.with(iconKey, text)) {
            @Override protected void paintComponent(Graphics g) {
                if (this == activeNavButton) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(139, 90, 43, 30));
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 12, 12);
                    g2.setColor(UITheme.ACCENT_PRIMARY);
                    g2.fillRoundRect(8, 2, 4, getHeight() - 4, 4, 4);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_SUBHEAD);
        btn.setForeground(expired && premium ? UITheme.TEXT_MUTED : UITheme.TEXT_SECONDARY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(240, UITheme.MIN_TOUCH));
        btn.setMinimumSize(new Dimension(240, UITheme.MIN_TOUCH));
        btn.setBorder(new EmptyBorder(0, 24, 0, 0));
        btn.getAccessibleContext().setAccessibleName(text);

        btn.addActionListener(e -> {
            Session.refreshCurrentUser();
            updateHeaderBadge();

            if (activeNavButton != null) activeNavButton.setForeground(UITheme.TEXT_SECONDARY);
            activeNavButton = btn;
            activeNavButton.setForeground(UITheme.ACCENT_PRIMARY);

            if (Session.isMembershipExpired() && premium) {
                cardLayout.show(contentPanel, "LOCK_SCREEN");
            } else {
                cardLayout.show(contentPanel, cardKey);
                refreshPanel(cardKey);
            }
            parent.repaint();
        });

        if (activeNavButton == null && "DASHBOARD".equals(cardKey)) {
            activeNavButton = btn;
            btn.setForeground(UITheme.ACCENT_PRIMARY);
        }
        parent.add(btn);
    }

    private void refreshPanel(String cardKey) {
        switch (cardKey) {
            case "DASHBOARD" -> dashboardPanel.refresh();
            case "PROFILE" -> profilePanel.refresh();
            case "MEMBERSHIP" -> membershipPanel.refresh();
            case "PAYMENTS" -> paymentPanel.refresh();
            case "ATTENDANCE" -> attendancePanel.refresh();
            case "NUTRITION" -> nutritionPanel.refresh();
            case "PROGRESS" -> progressPanel.refresh();
            case "MOTIVATION" -> motivationPanel.refresh();
            default -> {}
        }
    }

    private void updateHeaderBadge() {
        if (headerBadge == null) return;
        Container parent = headerBadge.getParent();
        if (parent == null) return;
        parent.remove(headerBadge);
        headerBadge = MembershipBadge.create(Session.getCurrentUser());
        parent.add(headerBadge);
        parent.revalidate();
        parent.repaint();
    }

    private JPanel createLockScreenPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel icon = UITheme.label("🔒", new Font("Segoe UI Emoji", Font.PLAIN, 64), UITheme.TEXT_PRIMARY);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(icon);
        content.add(Box.createVerticalStrut(20));

        JLabel title = UITheme.label("Membership Expired", UITheme.FONT_TITLE, UITheme.ACCENT_RED);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(16));

        JLabel msg1 = UITheme.label("Your membership has expired.", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
        msg1.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(msg1);

        JLabel msg2 = UITheme.label("Please contact your trainer to renew.", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
        msg2.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(msg2);

        p.add(content);
        return p;
    }
}
