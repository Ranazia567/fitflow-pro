package com.sms.ui;

import com.sms.db.AttendanceDAO;
import com.sms.model.Attendance;
import com.sms.model.Member;
import com.sms.model.Session;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MemberAttendancePanel extends JPanel {

    private final AttendanceDAO dao = new AttendanceDAO();
    private JPanel historyPanel;
    private JLabel lblMonthCount, lblStatus;

    public MemberAttendancePanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        Member user = Session.getCurrentUser();
        if (user == null) return;

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Header
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(9999, 70));
        header.add(UITheme.label("Attendance", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        header.add(UITheme.label("📅  " + LocalDate.now().toString(), UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.CENTER);
        content.add(header);
        content.add(Box.createVerticalStrut(20));

        // ── Check-in Card ──────────────────────────────────────────────────────
        JPanel checkInCard = UITheme.card(new BorderLayout(0, 12));
        checkInCard.setBorder(new EmptyBorder(28, 28, 28, 28));
        checkInCard.setMaximumSize(new Dimension(9999, 180));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        lblMonthCount = UITheme.label("...", UITheme.FONT_TITLE, UITheme.ACCENT_PRIMARY);
        lblStatus     = UITheme.label("", UITheme.FONT_BODY, UITheme.ACCENT_GREEN);
        topRow.add(UITheme.label("Days attended this month:", UITheme.FONT_SUBHEAD, UITheme.TEXT_SECONDARY), BorderLayout.WEST);
        topRow.add(lblMonthCount, BorderLayout.EAST);
        checkInCard.add(topRow, BorderLayout.NORTH);
        checkInCard.add(lblStatus, BorderLayout.CENTER);

        boolean isExpired = AppConstants.STATUS_EXPIRED.equals(user.getCalculatedStatus());

        JButton btnCheckIn = UITheme.gradientButton("✅  Mark Today's Attendance", UITheme.GRAD_START, UITheme.GRAD_END);
        btnCheckIn.setPreferredSize(new Dimension(280, 48));
        btnCheckIn.setFont(UITheme.FONT_HEADING);
        btnCheckIn.setEnabled(!isExpired);

        if (isExpired) {
            btnCheckIn.setText("🔒  Membership Expired");
        }

        btnCheckIn.addActionListener(e -> {
            try {
                boolean ok = dao.markAttendance(user.getId());
                if (ok) {
                    lblStatus.setForeground(UITheme.ACCENT_GREEN);
                    lblStatus.setText("✅  Attendance marked for today — " + LocalDate.now());
                    btnCheckIn.setEnabled(false);
                    btnCheckIn.setText("✅  Checked in today");
                } else {
                    lblStatus.setForeground(UITheme.ACCENT_AMBER);
                    lblStatus.setText("⚠  You've already checked in today.");
                    btnCheckIn.setEnabled(false);
                    btnCheckIn.setText("✅  Already checked in");
                }
                refreshHistory(user.getId());
                loadMonthCount(user.getId());
            } catch (Exception ex) {
                lblStatus.setText("Error: " + ex.getMessage());
            }
        });

        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrapper.setOpaque(false);
        btnWrapper.add(btnCheckIn);
        checkInCard.add(btnWrapper, BorderLayout.SOUTH);
        content.add(checkInCard);
        content.add(Box.createVerticalStrut(22));

        // Check if already checked in today (async)
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception { return dao.hasMarkedToday(user.getId()); }
            @Override protected void done() {
                try {
                    if (get() || isExpired) {
                        btnCheckIn.setEnabled(false);
                        if (!isExpired) {
                            btnCheckIn.setText("✅  Already checked in today");
                            lblStatus.setForeground(UITheme.TEXT_MUTED);
                            lblStatus.setText("✅  Already checked in today — come back tomorrow!");
                        }
                    }
                } catch (Exception ignored) {}
            }
        }.execute();

        // ── History ────────────────────────────────────────────────────────────
        JLabel histTitle = UITheme.label("Recent Attendance History", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        histTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(histTitle);
        content.add(Box.createVerticalStrut(10));

        historyPanel = new JPanel();
        historyPanel.setLayout(new BoxLayout(historyPanel, BoxLayout.Y_AXIS));
        historyPanel.setOpaque(false);
        content.add(historyPanel);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        add(scroll, BorderLayout.CENTER);

        // Load initial data
        loadMonthCount(user.getId());
        refreshHistory(user.getId());
    }

    private void loadMonthCount(int memberId) {
        new SwingWorker<Integer, Void>() {
            @Override protected Integer doInBackground() throws Exception { return dao.getMemberMonthCount(memberId); }
            @Override protected void done() {
                try { lblMonthCount.setText(String.valueOf(get())); } catch (Exception ignored) {}
            }
        }.execute();
    }

    private void refreshHistory(int memberId) {
        new SwingWorker<List<Attendance>, Void>() {
            @Override protected List<Attendance> doInBackground() throws Exception { return dao.getByMember(memberId); }
            @Override protected void done() {
                try {
                    List<Attendance> list = get();
                    historyPanel.removeAll();
                    if (list.isEmpty()) {
                        historyPanel.add(UITheme.label("   No attendance records yet.", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
                    }
                    for (Attendance a : list) {
                        JPanel row = UITheme.card(new BorderLayout(12, 0));
                        row.setBorder(new EmptyBorder(10, 16, 10, 16));
                        row.setMaximumSize(new Dimension(9999, 48));
                        row.add(UITheme.label("📅  " + a.getDate(), UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
                        row.add(UITheme.label("🕐  " + a.getCheckTime(), UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.CENTER);
                        JLabel stLbl = UITheme.label("  " + a.getStatus() + "  ", UITheme.FONT_SMALL, Color.WHITE);
                        stLbl.setOpaque(true);
                        stLbl.setBackground("Present".equals(a.getStatus()) ? UITheme.ACCENT_GREEN : UITheme.ACCENT_RED);
                        row.add(stLbl, BorderLayout.EAST);
                        historyPanel.add(row);
                        historyPanel.add(Box.createVerticalStrut(6));
                    }
                    historyPanel.revalidate();
                    historyPanel.repaint();
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    public void refresh() {
        removeAll();
        buildUI();
        revalidate();
        repaint();
    }
}
