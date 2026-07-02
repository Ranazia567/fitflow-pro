package com.sms.ui;

import com.sms.db.*;
import com.sms.model.Member;
import com.sms.model.Payment;
import com.sms.service.ProgressService;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final MemberDAO memberDAO     = new MemberDAO();
    private final AttendanceDAO attendDAO = new AttendanceDAO();
    private final PaymentDAO paymentDAO   = new PaymentDAO();
    private final ProgressService progressService = new ProgressService();

    private JLabel lblTotal, lblActive, lblExpired, lblToday, lblRevenue, lblExpiringSoon;
    private JLabel lblAvgProgress, lblWeightLoss, lblWeightGain;
    private JPanel alertsPanel, progressInsightsPanel;
    private JScrollPane mainScroll;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(9999, 60));

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d yyyy"));
        header.add(UITheme.label("Dashboard", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        header.add(UITheme.label(dateStr, UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.EAST);
        content.add(header);
        content.add(Box.createVerticalStrut(20));

        // ── Quick Actions Bar ─────────────────────────────────────────────────
        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actionsBar.setOpaque(false);
        actionsBar.setMaximumSize(new Dimension(9999, 46));

        actionsBar.add(quickActionBtn("➕  Add Member", () -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            MemberForm f = new MemberForm((Frame) w, null);
            f.setVisible(true);
            if (f.isSaved()) refresh();
        }));
        actionsBar.add(quickActionBtn("🔄  Refresh", this::refresh));
        content.add(actionsBar);
        content.add(Box.createVerticalStrut(20));

        // ── Stats Grid ────────────────────────────────────────────────────────
        JPanel statsGrid = new JPanel(new GridLayout(1, 5, 14, 0));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(9999, 120));

        lblTotal       = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_PRIMARY);
        lblActive      = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_GREEN);
        lblExpired     = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_RED);
        lblToday       = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_AMBER);
        lblRevenue     = UITheme.label("—", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        lblExpiringSoon= UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_AMBER);

        statsGrid.add(statCard("👥 Total Members",      lblTotal,       UITheme.ACCENT_PRIMARY));
        statsGrid.add(statCard("✅ Active",             lblActive,      UITheme.ACCENT_GREEN));
        statsGrid.add(statCard("❌ Expired",            lblExpired,     UITheme.ACCENT_RED));
        statsGrid.add(statCard("📅 Today's Check-ins",  lblToday,       UITheme.ACCENT_AMBER));
        statsGrid.add(statCard("💰 Monthly Revenue",    lblRevenue,     UITheme.TEXT_PRIMARY));
        content.add(statsGrid);
        content.add(Box.createVerticalStrut(24));

        // ── Progress Stats ────────────────────────────────────────────────────
        JPanel progressBanner = new JPanel(new BorderLayout());
        progressBanner.setOpaque(false);
        progressBanner.setMaximumSize(new Dimension(9999, 36));
        progressBanner.add(UITheme.label("📈 Progress Overview", UITheme.FONT_SUBHEAD, UITheme.ACCENT_PRIMARY), BorderLayout.WEST);
        content.add(progressBanner);
        content.add(Box.createVerticalStrut(10));

        JPanel progressGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        progressGrid.setOpaque(false);
        progressGrid.setMaximumSize(new Dimension(9999, 100));
        lblAvgProgress = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_PRIMARY);
        lblWeightLoss = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_GREEN);
        lblWeightGain = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_AMBER);
        progressGrid.add(statCard("Avg Member Progress", lblAvgProgress, UITheme.ACCENT_PRIMARY));
        progressGrid.add(statCard("Weight Loss Stats", lblWeightLoss, UITheme.ACCENT_GREEN));
        progressGrid.add(statCard("Weight Gain Stats", lblWeightGain, UITheme.ACCENT_AMBER));
        content.add(progressGrid);
        content.add(Box.createVerticalStrut(10));

        progressInsightsPanel = new JPanel();
        progressInsightsPanel.setLayout(new BoxLayout(progressInsightsPanel, BoxLayout.Y_AXIS));
        progressInsightsPanel.setOpaque(false);
        content.add(progressInsightsPanel);
        content.add(Box.createVerticalStrut(24));

        // ── Expiring Soon Banner ──────────────────────────────────────────────
        JPanel expBanner = new JPanel(new BorderLayout());
        expBanner.setOpaque(false);
        expBanner.setMaximumSize(new Dimension(9999, 36));
        expBanner.add(UITheme.label("⚠️  Memberships Expiring Soon (within 7 days)", UITheme.FONT_SUBHEAD, UITheme.ACCENT_AMBER), BorderLayout.WEST);
        content.add(expBanner);
        content.add(Box.createVerticalStrut(10));

        // ── Alerts Panel ──────────────────────────────────────────────────────
        alertsPanel = new JPanel();
        alertsPanel.setLayout(new BoxLayout(alertsPanel, BoxLayout.Y_AXIS));
        alertsPanel.setOpaque(false);
        content.add(alertsPanel);
        content.add(Box.createVerticalStrut(24));

        // ── Expired Members Section ───────────────────────────────────────────
        JPanel expiredBanner = new JPanel(new BorderLayout());
        expiredBanner.setOpaque(false);
        expiredBanner.setMaximumSize(new Dimension(9999, 36));
        expiredBanner.add(UITheme.label("🔴  Expired Members", UITheme.FONT_SUBHEAD, UITheme.ACCENT_RED), BorderLayout.WEST);
        content.add(expiredBanner);
        content.add(Box.createVerticalStrut(10));

        // Expired list container — will be populated by refresh()
        JPanel expiredPanel = new JPanel() {
            { setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); setOpaque(false); }
        };
        content.add(expiredPanel);
        // Store reference for refresh
        this.putClientProperty("expiredPanel", expiredPanel);

        content.add(Box.createVerticalStrut(30));

        mainScroll = new JScrollPane(content);
        mainScroll.setOpaque(false);
        mainScroll.getViewport().setOpaque(false);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll, BorderLayout.CENTER);
    }

    // ── Refresh (async) ───────────────────────────────────────────────────────
    public void refresh() {
        AsyncLoader.run(this, () -> {
            record DashboardData(
                int total, int active, int expired, int today, int expiringSoon,
                double revenue, List<Member> expiringList, List<Member> expiredList,
                ProgressService.AdminProgressStats progressStats
            ) {}
            ProgressService.AdminProgressStats pStats = progressService.getAdminStats();
            return new DashboardData(
                memberDAO.getTotalCount(),
                memberDAO.getActiveCount(),
                memberDAO.getExpiredCount(),
                attendDAO.getTodayCount(),
                memberDAO.getExpiringCount(),
                paymentDAO.getMonthlyRevenue(),
                memberDAO.getExpiringMembers(),
                memberDAO.getExpiredMembers(),
                pStats
            );
        }, data -> {
            lblTotal.setText(String.valueOf(data.total()));
            lblActive.setText(String.valueOf(data.active()));
            lblExpired.setText(String.valueOf(data.expired()));
            lblToday.setText(String.valueOf(data.today()));
            lblRevenue.setText(String.format("$%.0f", data.revenue()));
            lblExpiringSoon.setText(String.valueOf(data.expiringSoon()));

            lblAvgProgress.setText(String.format("%.0f%%", data.progressStats().avgGoalProgress()));
            lblWeightLoss.setText(String.valueOf(data.progressStats().weightLossMembers()));
            lblWeightGain.setText(String.valueOf(data.progressStats().weightGainMembers()));

            progressInsightsPanel.removeAll();
            if (data.progressStats().mostImproved().isEmpty()) {
                progressInsightsPanel.add(emptyNote("No progress data recorded yet."));
            } else {
                progressInsightsPanel.add(UITheme.label("🏆 Most Improved Members", UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
                progressInsightsPanel.add(Box.createVerticalStrut(6));
                for (ProgressService.MemberImprovement mi : data.progressStats().mostImproved()) {
                    progressInsightsPanel.add(progressInsightCard(mi));
                }
                progressInsightsPanel.add(Box.createVerticalStrut(10));
                progressInsightsPanel.add(UITheme.label("🕐 Recently Updated", UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
                progressInsightsPanel.add(Box.createVerticalStrut(6));
                if (data.progressStats().recentlyUpdated().isEmpty()) {
                    progressInsightsPanel.add(emptyNote("No recent progress updates."));
                } else {
                    for (var p : data.progressStats().recentlyUpdated()) {
                        progressInsightsPanel.add(recentProgressCard(p));
                    }
                }
            }
            progressInsightsPanel.revalidate();
            progressInsightsPanel.repaint();

            alertsPanel.removeAll();
            if (data.expiringList().isEmpty()) {
                alertsPanel.add(emptyNote("No memberships expiring in the next 7 days."));
            } else {
                for (Member m : data.expiringList()) alertsPanel.add(alertCard(m, false));
            }

            JPanel expiredPanel = (JPanel) getClientProperty("expiredPanel");
            if (expiredPanel != null) {
                expiredPanel.removeAll();
                if (data.expiredList().isEmpty()) {
                    expiredPanel.add(emptyNote("No expired memberships."));
                } else {
                    for (Member m : data.expiredList()) expiredPanel.add(alertCard(m, true));
                }
                expiredPanel.revalidate();
                expiredPanel.repaint();
            }

            alertsPanel.revalidate();
            alertsPanel.repaint();
            mainScroll.revalidate();
        });
    }

    private JPanel progressInsightCard(ProgressService.MemberImprovement mi) {
        JPanel card = UITheme.card(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        card.setMaximumSize(new Dimension(9999, 50));
        card.add(UITheme.label(mi.memberName(), UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        card.add(UITheme.label(String.format("%.1f kg · %s", mi.improvementKg(), mi.goal()),
                UITheme.FONT_BODY, UITheme.ACCENT_PRIMARY), BorderLayout.EAST);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);
        wrapper.add(Box.createVerticalStrut(6), BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel recentProgressCard(com.sms.model.Progress p) {
        JPanel card = UITheme.card(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        card.setMaximumSize(new Dimension(9999, 50));
        card.add(UITheme.label(p.getMemberName() + " — " + p.getRecordDate(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        card.add(UITheme.label(p.getCurrentWeight() > 0 ? String.format("%.1f kg", p.getCurrentWeight()) : "—",
                UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.EAST);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);
        wrapper.add(Box.createVerticalStrut(6), BorderLayout.SOUTH);
        return wrapper;
    }

    // ── Helper: stat card ─────────────────────────────────────────────────────
    private JPanel statCard(String title, JLabel valueLbl, Color accentColor) {
        JPanel card = UITheme.card(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel titleLbl = UITheme.label(title, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        titleLbl.setHorizontalAlignment(SwingConstants.LEFT);
        card.add(titleLbl, BorderLayout.NORTH);
        valueLbl.setHorizontalAlignment(SwingConstants.LEFT);
        card.add(valueLbl, BorderLayout.CENTER);

        // Colored bottom accent bar
        JPanel bar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 4));
        card.add(bar, BorderLayout.SOUTH);
        return card;
    }

    // ── Helper: member alert card ─────────────────────────────────────────────
    private JPanel alertCard(Member m, boolean isExpired) {
        JPanel card = UITheme.card(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setMaximumSize(new Dimension(9999, 70));

        // Left: member info
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false);
        info.add(UITheme.label(m.getFullName(), UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));

        String daysStr;
        long days = m.getDaysRemaining();
        if (isExpired) {
            daysStr = "⛔ Expired: " + (m.getExpiryDate() != null ? m.getExpiryDate() : "N/A");
        } else {
            daysStr = "⏳ " + days + " day" + (days == 1 ? "" : "s") + " remaining  •  Plan: " + coalesce(m.getMembershipPlan(), "N/A");
        }
        Color subColor = isExpired ? UITheme.ACCENT_RED : UITheme.ACCENT_AMBER;
        info.add(UITheme.label(daysStr, UITheme.FONT_SMALL, subColor));
        card.add(info, BorderLayout.CENTER);

        // Right: Renew button
        JButton btnRenew = UITheme.gradientButton("Renew", UITheme.GRAD_START, UITheme.GRAD_END);
        btnRenew.setPreferredSize(new Dimension(80, 34));
        btnRenew.addActionListener(e -> renewMember(m));
        card.add(btnRenew, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);
        wrapper.add(Box.createVerticalStrut(8), BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel emptyNote(String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        p.add(UITheme.label(text, UITheme.FONT_BODY, UITheme.TEXT_MUTED));
        return p;
    }

    private JButton quickActionBtn(String label, Runnable action) {
        JButton btn = UITheme.gradientButton(label, UITheme.GRAD_START, UITheme.GRAD_END);
        btn.setPreferredSize(new Dimension(170, 38));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private void renewMember(Member m) {
        Window w = SwingUtilities.getWindowAncestor(this);
        MemberForm f = new MemberForm((Frame) w, m);
        f.setVisible(true);
        if (f.isSaved()) refresh();
    }

    private String coalesce(String s, String fallback) {
        return (s != null && !s.isEmpty()) ? s : fallback;
    }
}
