package com.sms.ui;

import com.sms.db.*;
import com.sms.service.ProgressService;
import com.sms.ui.icons.AppIcons;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

public class ReportsPanel extends JPanel {

    private final MemberDAO memberDAO = new MemberDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final FoodDAO foodDAO = new FoodDAO();
    private final WorkoutDAO workoutDAO = new WorkoutDAO();
    private final ProgressService progressService = new ProgressService();

    private JTextField tfFrom, tfTo;
    private JPanel statsPanel, detailPanel;

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        header.add(UITheme.label("Reports & Analytics", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        header.add(UITheme.label("Business intelligence across all modules", UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);
        filterBar.setBorder(new EmptyBorder(16, 0, 12, 0));
        tfFrom = UITheme.styledTextField("From YYYY-MM-DD");
        tfTo = UITheme.styledTextField("To YYYY-MM-DD");
        tfFrom.setPreferredSize(new Dimension(140, 38));
        tfTo.setPreferredSize(new Dimension(140, 38));
        tfFrom.setText(LocalDate.now().minusMonths(1).toString());
        tfTo.setText(LocalDate.now().toString());
        filterBar.add(UITheme.label("Date Range:", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        filterBar.add(tfFrom);
        filterBar.add(tfTo);
        JButton btnRun = UITheme.gradientButton(AppIcons.with(AppIcons.STATS, "Generate"), UITheme.GRAD_START, UITheme.GRAD_END);
        btnRun.addActionListener(e -> refresh());
        filterBar.add(btnRun);
        add(filterBar, BorderLayout.CENTER);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        statsPanel = new JPanel(new GridLayout(2, 4, 12, 12));
        statsPanel.setOpaque(false);
        statsPanel.setMaximumSize(new Dimension(9999, 200));
        content.add(statsPanel);
        content.add(Box.createVerticalStrut(16));

        JPanel exportRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        exportRow.setOpaque(false);
        exportRow.add(exportBtn("PDF"));
        exportRow.add(exportBtn("Excel"));
        exportRow.add(exportBtn("CSV"));
        content.add(exportRow);
        content.add(Box.createVerticalStrut(16));

        detailPanel = new JPanel();
        detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
        detailPanel.setOpaque(false);
        content.add(detailPanel);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        AsyncLoader.run(this, () -> {
            int members = memberDAO.getTotalCount();
            int active = memberDAO.getActiveCount();
            int attendance = attendanceDAO.getTodayCount();
            double revenue = paymentDAO.getMonthlyRevenue();
            int foods = foodDAO.count();
            int workouts = workoutDAO.getAllPlans().size();
            var pStats = progressService.getAdminStats();
            int payments = paymentDAO.getAll().size();
            return new int[]{members, active, attendance, (int) revenue, foods, workouts, (int) pStats.avgGoalProgress(), payments};
        }, data -> {
            statsPanel.removeAll();
            statsPanel.add(statCard("Members", String.valueOf(data[0]), UITheme.ACCENT_PRIMARY));
            statsPanel.add(statCard("Active", String.valueOf(data[1]), UITheme.ACCENT_GREEN));
            statsPanel.add(statCard("Today Check-ins", String.valueOf(data[2]), UITheme.ACCENT_AMBER));
            statsPanel.add(statCard("Monthly Revenue", "$" + data[3], UITheme.TEXT_PRIMARY));
            statsPanel.add(statCard("Halal Foods", String.valueOf(data[4]), UITheme.ACCENT_GREEN));
            statsPanel.add(statCard("Workout Plans", String.valueOf(data[5]), UITheme.ACCENT_PRIMARY));
            statsPanel.add(statCard("Avg Progress", data[6] + "%", UITheme.ACCENT_AMBER));
            statsPanel.add(statCard("Payments", String.valueOf(data[7]), UITheme.TEXT_SECONDARY));
            statsPanel.revalidate();
            statsPanel.repaint();

            detailPanel.removeAll();
            detailPanel.add(section("Attendance Report", "Total check-ins today: " + data[2] + ". Filter: " + tfFrom.getText() + " to " + tfTo.getText()));
            detailPanel.add(section("Payment Report", "Recorded payments: " + data[7] + ". Revenue this month: $" + data[3]));
            detailPanel.add(section("Membership Report", "Total members: " + data[0] + ", Active: " + data[1] + ", Expired: " + (data[0] - data[1])));
            detailPanel.add(section("Nutrition Report", "Halal food database: " + data[4] + " items with full macro profiles."));
            detailPanel.add(section("Workout Report", "Active workout plans: " + data[5]));
            detailPanel.add(section("Progress Report", "Average member goal progress: " + data[6] + "%"));
            detailPanel.revalidate();
            detailPanel.repaint();
        });
    }

    private JPanel statCard(String title, String value, Color accent) {
        JPanel card = UITheme.card(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.add(UITheme.label(title, UITheme.FONT_SMALL, UITheme.TEXT_MUTED), BorderLayout.NORTH);
        card.add(UITheme.label(value, UITheme.FONT_HEADING, accent), BorderLayout.CENTER);
        return card;
    }

    private JPanel section(String title, String body) {
        JPanel card = UITheme.card(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setMaximumSize(new Dimension(9999, 70));
        card.add(UITheme.label(title, UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        card.add(UITheme.label(body, UITheme.FONT_BODY, UITheme.TEXT_SECONDARY), BorderLayout.CENTER);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(card);
        wrap.add(Box.createVerticalStrut(8), BorderLayout.SOUTH);
        return wrap;
    }

    private JButton exportBtn(String format) {
        JButton btn = UITheme.glassButton(AppIcons.with(AppIcons.EXPORT, "Export " + format), UITheme.TEXT_PRIMARY);
        btn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                format + " export architecture ready.\nConnect PDF/Excel library in a future release.",
                "Export " + format, JOptionPane.INFORMATION_MESSAGE));
        return btn;
    }
}
