package com.sms.ui;

import com.sms.ui.icons.AppIcons;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminMainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final MemberManagementPanel memberPanel = new MemberManagementPanel();
    private final MembershipPanel membershipPanel = new MembershipPanel();
    private final AdminAttendancePanel attendancePanel = new AdminAttendancePanel();
    private final PaymentPanel paymentPanel = new PaymentPanel();
    private final WorkoutPlanPanel workoutPanel = new WorkoutPlanPanel();
    private final AdminNutritionPanel nutritionPanel = new AdminNutritionPanel();
    private final NutritionCenterPanel foodPanel = new NutritionCenterPanel();
    private final SettingsPanel settingsPanel = new SettingsPanel();

    private final AdminProgressPanel progressPanel = new AdminProgressPanel();
    private final ReportsPanel reportsPanel = new ReportsPanel();
    private final AdminMotivationPanel motivationPanel = new AdminMotivationPanel();

    private JButton activeNavButton;

    public AdminMainFrame() {
        setTitle(AppConstants.APP_NAME + " — Admin");
        setSize(FrameUtils.adaptiveFrameSize());
        setLocationRelativeTo(null);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        FrameUtils.installExitConfirmation(this);
        buildUI();
        dashboardPanel.refresh();
    }

    private void buildUI() {
        JPanel root = FrameUtils.createGlassRoot();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        header.add(UITheme.label(AppConstants.APP_NAME, UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.WEST);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER));
        center.setOpaque(false);
        center.add(UITheme.label("Admin", UITheme.FONT_SMALL, UITheme.ACCENT_PRIMARY));
        header.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(FrameUtils.createLogoutButton(this));
        actions.add(FrameUtils.createCloseButton(this));
        header.add(actions, BorderLayout.EAST);
        FrameUtils.enableDrag(this, header);
        root.add(header, BorderLayout.NORTH);

        contentPanel.setOpaque(false);
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(memberPanel, "MEMBERS");
        contentPanel.add(membershipPanel, "MEMBERSHIPS");
        contentPanel.add(attendancePanel, "ATTENDANCE");
        contentPanel.add(paymentPanel, "PAYMENTS");
        contentPanel.add(workoutPanel, "WORKOUTS");
        contentPanel.add(nutritionPanel, "NUTRITION");
        contentPanel.add(foodPanel, "FOODS");
        contentPanel.add(progressPanel, "PROGRESS");
        contentPanel.add(reportsPanel, "REPORTS");
        contentPanel.add(motivationPanel, "MOTIVATION");
        contentPanel.add(settingsPanel, "SETTINGS");

        JPanel mainArea = new JPanel(new BorderLayout(10, 0));
        mainArea.setOpaque(false);
        mainArea.setBorder(new EmptyBorder(0, 10, 10, 10));
        mainArea.add(createSidebar(), BorderLayout.WEST);
        mainArea.add(contentPanel, BorderLayout.CENTER);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createSidebar() {
        JPanel sidebar = UITheme.card(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(16, 0, 16, 0));

        JPanel menuList = new JPanel();
        menuList.setLayout(new BoxLayout(menuList, BoxLayout.Y_AXIS));
        menuList.setOpaque(false);

        addNav(menuList, AppIcons.DASHBOARD, "Dashboard", "DASHBOARD");
        addNav(menuList, AppIcons.MEMBERS, "Members", "MEMBERS");
        addNav(menuList, AppIcons.MEMBERSHIP, "Memberships", "MEMBERSHIPS");
        addNav(menuList, AppIcons.ATTENDANCE, "Attendance", "ATTENDANCE");
        addNav(menuList, AppIcons.PAYMENTS, "Payments", "PAYMENTS");
        addNav(menuList, AppIcons.WORKOUT, "Workout Plans", "WORKOUTS");
        addNav(menuList, AppIcons.NUTRITION, "Nutrition Plans", "NUTRITION");
        addNav(menuList, AppIcons.FOOD, "Food Database", "FOODS");
        addNav(menuList, AppIcons.PROGRESS, "Progress", "PROGRESS");
        addNav(menuList, AppIcons.REPORTS, "Reports", "REPORTS");
        addNav(menuList, AppIcons.MOTIVATION, "Motivation", "MOTIVATION");
        addNav(menuList, AppIcons.SETTINGS, "Settings", "SETTINGS");

        sidebar.add(FrameUtils.createScrollPane(menuList), BorderLayout.CENTER);
        return sidebar;
    }

    private void addNav(JPanel parent, String iconKey, String text, String cardKey) {
        JButton btn = createNavButton(AppIcons.with(iconKey, text));
        btn.addActionListener(e -> navigateTo(parent, btn, cardKey));
        if (activeNavButton == null && "DASHBOARD".equals(cardKey)) {
            activeNavButton = btn;
            btn.setForeground(UITheme.ACCENT_PRIMARY);
        }
        parent.add(btn);
    }

    private void navigateTo(JPanel parent, JButton btn, String cardKey) {
        if (activeNavButton != null) activeNavButton.setForeground(UITheme.TEXT_SECONDARY);
        activeNavButton = btn;
        activeNavButton.setForeground(UITheme.ACCENT_PRIMARY);
        cardLayout.show(contentPanel, cardKey);
        refreshPanel(cardKey);
        parent.repaint();
    }

    private void refreshPanel(String cardKey) {
        switch (cardKey) {
            case "DASHBOARD" -> dashboardPanel.refresh();
            case "MEMBERS" -> memberPanel.refresh();
            case "MEMBERSHIPS" -> membershipPanel.refresh();
            case "ATTENDANCE" -> attendancePanel.refresh();
            case "PAYMENTS" -> paymentPanel.refresh();
            case "WORKOUTS" -> workoutPanel.refresh();
            case "NUTRITION" -> nutritionPanel.refresh();
            case "FOODS" -> foodPanel.refresh();
            case "PROGRESS" -> progressPanel.refresh();
            case "REPORTS" -> reportsPanel.refresh();
            case "MOTIVATION" -> motivationPanel.refresh();
            case "SETTINGS" -> settingsPanel.refresh();
            default -> {}
        }
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text) {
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
        btn.setForeground(UITheme.TEXT_SECONDARY);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(240, UITheme.MIN_TOUCH));
        btn.setMinimumSize(new Dimension(240, UITheme.MIN_TOUCH));
        btn.setBorder(new EmptyBorder(0, 24, 0, 0));
        btn.getAccessibleContext().setAccessibleName(text);
        return btn;
    }
}
