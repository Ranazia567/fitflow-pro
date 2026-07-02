package com.sms.ui;

import com.sms.model.Progress;
import com.sms.service.ProgressService;
import com.sms.ui.components.ProgressRing;
import com.sms.ui.components.TrendChart;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminProgressPanel extends JPanel {

    private final ProgressService progressService = new ProgressService();

    private JTextField tfMemberFilter, tfDateFrom, tfDateTo;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel lblAvgProgress, lblWeightLoss, lblWeightGain, lblCompare;
    private JPanel improvedPanel, recentPanel;
    private TrendChart weightChart;
    private ProgressRing goalRing;

    public AdminProgressPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        content.add(UITheme.label("Progress Tracking", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(16));

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(9999, 100));
        lblAvgProgress = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_PRIMARY);
        lblWeightLoss = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_GREEN);
        lblWeightGain = UITheme.label("—", UITheme.FONT_TITLE, UITheme.ACCENT_AMBER);
        statsRow.add(statCard("📊 Avg Member Progress", lblAvgProgress));
        statsRow.add(statCard("📉 Weight Loss Members", lblWeightLoss));
        statsRow.add(statCard("📈 Weight Gain Members", lblWeightGain));
        content.add(statsRow);
        content.add(Box.createVerticalStrut(16));

        // Filters + actions
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.setMaximumSize(new Dimension(9999, 44));

        tfMemberFilter = UITheme.styledTextField("Filter by member");
        tfMemberFilter.setPreferredSize(new Dimension(160, 38));
        tfDateFrom = UITheme.styledTextField("From YYYY-MM-DD");
        tfDateFrom.setPreferredSize(new Dimension(140, 38));
        tfDateTo = UITheme.styledTextField("To YYYY-MM-DD");
        tfDateTo.setPreferredSize(new Dimension(140, 38));

        toolbar.add(tfMemberFilter);
        toolbar.add(tfDateFrom);
        toolbar.add(tfDateTo);

        JButton btnFilter = UITheme.glassButton("🔍 Filter", UITheme.TEXT_PRIMARY);
        btnFilter.setPreferredSize(new Dimension(90, 38));
        btnFilter.addActionListener(e -> refresh());
        toolbar.add(btnFilter);

        JButton btnAdd = UITheme.gradientButton("➕ Add Progress", UITheme.GRAD_START, UITheme.GRAD_END);
        btnAdd.setPreferredSize(new Dimension(150, 38));
        btnAdd.addActionListener(e -> openForm(null));
        toolbar.add(btnAdd);

        JButton btnEdit = UITheme.glassButton("✏️ Edit", UITheme.TEXT_PRIMARY);
        btnEdit.setPreferredSize(new Dimension(80, 38));
        btnEdit.addActionListener(e -> editSelected());
        toolbar.add(btnEdit);

        JButton btnDelete = UITheme.glassButton("🗑 Delete", UITheme.ACCENT_RED);
        btnDelete.setPreferredSize(new Dimension(90, 38));
        btnDelete.addActionListener(e -> deleteSelected());
        toolbar.add(btnDelete);

        JButton btnCompare = UITheme.glassButton("⇄ Compare", UITheme.TEXT_PRIMARY);
        btnCompare.setPreferredSize(new Dimension(100, 38));
        btnCompare.addActionListener(e -> compareSelected());
        toolbar.add(btnCompare);

        content.add(toolbar);
        content.add(Box.createVerticalStrut(12));

        lblCompare = UITheme.label("Select a record and click Compare to see changes vs previous entry.",
                UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        lblCompare.setMaximumSize(new Dimension(9999, 24));
        content.add(lblCompare);
        content.add(Box.createVerticalStrut(10));

        // Charts + insights
        JPanel analyticsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        analyticsRow.setOpaque(false);
        analyticsRow.setMaximumSize(new Dimension(9999, 200));

        weightChart = new TrendChart();
        goalRing = new ProgressRing();
        JPanel ringWrap = UITheme.card(new BorderLayout());
        ringWrap.setBorder(new EmptyBorder(12, 12, 12, 12));
        ringWrap.add(goalRing, BorderLayout.CENTER);

        improvedPanel = new JPanel();
        improvedPanel.setLayout(new BoxLayout(improvedPanel, BoxLayout.Y_AXIS));
        improvedPanel.setOpaque(false);
        JPanel improvedCard = UITheme.card(new BorderLayout());
        improvedCard.setBorder(new EmptyBorder(12, 16, 12, 16));
        improvedCard.add(UITheme.label("🏆 Most Improved", UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        improvedCard.add(improvedPanel, BorderLayout.CENTER);

        analyticsRow.add(weightChart);
        analyticsRow.add(ringWrap);
        analyticsRow.add(improvedCard);
        content.add(analyticsRow);
        content.add(Box.createVerticalStrut(12));

        recentPanel = new JPanel();
        recentPanel.setLayout(new BoxLayout(recentPanel, BoxLayout.Y_AXIS));
        recentPanel.setOpaque(false);
        recentPanel.setMaximumSize(new Dimension(9999, 120));
        content.add(UITheme.label("🕐 Recently Updated", UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(6));
        content.add(recentPanel);
        content.add(Box.createVerticalStrut(12));

        // Table
        String[] cols = {"ID", "Member", "Date", "Weight", "BMI", "Body Fat", "Workout", "Updated"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(40);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setOpaque(false);
        tableScroll.getViewport().setOpaque(false);
        tableScroll.setBorder(null);
        tableScroll.setPreferredSize(new Dimension(0, 220));
        content.add(tableScroll);

        JScrollPane mainScroll = new JScrollPane(content);
        mainScroll.setOpaque(false);
        mainScroll.getViewport().setOpaque(false);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(mainScroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        String member = tfMemberFilter.getText().trim();
        String from = tfDateFrom.getText().trim();
        String to = tfDateTo.getText().trim();

        AsyncLoader.run(this, () -> {
            List<Progress> records = progressService.getDao().getAll(
                    member.isEmpty() ? null : member, from.isEmpty() ? null : from, to.isEmpty() ? null : to);
            ProgressService.AdminProgressStats stats = progressService.getAdminStats();
            return new Object[] { records, stats };
        }, result -> {
            @SuppressWarnings("unchecked")
            List<Progress> records = (List<Progress>) result[0];
            ProgressService.AdminProgressStats stats = (ProgressService.AdminProgressStats) result[1];

            lblAvgProgress.setText(String.format("%.0f%%", stats.avgGoalProgress()));
            lblWeightLoss.setText(String.valueOf(stats.weightLossMembers()));
            lblWeightGain.setText(String.valueOf(stats.weightGainMembers()));

            goalRing.setProgress(stats.avgGoalProgress(), String.format("%.0f%%", stats.avgGoalProgress()),
                    "Avg Goal", UITheme.ACCENT_PRIMARY);

            populateTable(records);
            populateChart(records);
            populateImproved(stats);
            populateRecent(stats.recentlyUpdated());
        });
    }

    private void populateTable(List<Progress> records) {
        tableModel.setRowCount(0);
        for (Progress p : records) {
            tableModel.addRow(new Object[] {
                    p.getId(),
                    p.getMemberName(),
                    p.getRecordDate(),
                    fmt(p.getCurrentWeight(), " kg"),
                    fmt(p.getBmi(), ""),
                    fmt(p.getBodyFatPercentage(), "%"),
                    p.isWorkoutCompleted() ? "Yes" : "No",
                    p.getUpdatedAt() != null ? p.getUpdatedAt().substring(0, Math.min(16, p.getUpdatedAt().length())) : ""
            });
        }
    }

    private void populateChart(List<Progress> records) {
        List<Progress> chronological = new ArrayList<>(records);
        chronological.sort((a, b) -> a.getRecordDate().compareTo(b.getRecordDate()));
        if (chronological.size() > 12) {
            chronological = chronological.subList(chronological.size() - 12, chronological.size());
        }
        List<Double> weights = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (Progress p : chronological) {
            if (p.getCurrentWeight() > 0) {
                weights.add(p.getCurrentWeight());
                labels.add(p.getRecordDate());
            }
        }
        weightChart.setData("Weight Trend (filtered)", " kg", weights, labels, UITheme.ACCENT_PRIMARY);
    }

    private void populateImproved(ProgressService.AdminProgressStats stats) {
        improvedPanel.removeAll();
        if (stats.mostImproved().isEmpty()) {
            improvedPanel.add(UITheme.label("No progress data yet.", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        } else {
            for (ProgressService.MemberImprovement mi : stats.mostImproved()) {
                improvedPanel.add(UITheme.label(
                        String.format("• %s — %.1f kg (%s)", mi.memberName(), mi.improvementKg(), mi.goal()),
                        UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));
            }
        }
        improvedPanel.revalidate();
        improvedPanel.repaint();
    }

    private void populateRecent(List<Progress> recent) {
        recentPanel.removeAll();
        if (recent.isEmpty()) {
            recentPanel.add(UITheme.label("No recent updates.", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
        } else {
            for (Progress p : recent) {
                JPanel card = UITheme.card(new BorderLayout());
                card.setBorder(new EmptyBorder(8, 12, 8, 12));
                card.setMaximumSize(new Dimension(9999, 44));
                card.add(UITheme.label(p.getMemberName() + " — " + p.getRecordDate(),
                        UITheme.FONT_BODY, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
                card.add(UITheme.label(fmt(p.getCurrentWeight(), " kg"),
                        UITheme.FONT_BODY, UITheme.ACCENT_PRIMARY), BorderLayout.EAST);
                recentPanel.add(card);
                recentPanel.add(Box.createVerticalStrut(4));
            }
        }
        recentPanel.revalidate();
        recentPanel.repaint();
    }

    private void openForm(Progress p) {
        Window w = SwingUtilities.getWindowAncestor(this);
        ProgressForm form = new ProgressForm((Frame) w, p, null);
        form.setVisible(true);
        if (form.isSaved()) refresh();
    }

    private Progress getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            return progressService.getDao().findById(id);
        } catch (Exception e) {
            AsyncLoader.showError(this, e instanceof Exception ex ? ex : new Exception(e));
            return null;
        }
    }

    private void editSelected() {
        Progress p = getSelected();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Select a record to edit.");
            return;
        }
        openForm(p);
    }

    private void deleteSelected() {
        Progress p = getSelected();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Select a record to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete progress record for " + p.getMemberName() + " on " + p.getRecordDate() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        AsyncLoader.run(this, () -> progressService.getDao().delete(p.getId()), ok -> {
            if (Boolean.TRUE.equals(ok)) refresh();
        });
    }

    private void compareSelected() {
        Progress current = getSelected();
        if (current == null) {
            JOptionPane.showMessageDialog(this, "Select a record to compare.");
            return;
        }
        try {
            List<Progress> history = progressService.getDao().getHistoryByMember(current.getMemberId());
            Progress previous = null;
            for (Progress p : history) {
                if (p.getId() != current.getId()) {
                    if (p.getRecordDate().compareTo(current.getRecordDate()) < 0
                            || (p.getRecordDate().equals(current.getRecordDate()) && p.getId() < current.getId())) {
                        previous = p;
                        break;
                    }
                }
            }
            if (previous == null) {
                lblCompare.setText("No previous record found for " + current.getMemberName() + ".");
                lblCompare.setForeground(UITheme.TEXT_MUTED);
                return;
            }
            double wDiff = current.getCurrentWeight() - previous.getCurrentWeight();
            double bmiDiff = current.getBmi() - previous.getBmi();
            double bfDiff = current.getBodyFatPercentage() - previous.getBodyFatPercentage();
            lblCompare.setText(String.format(
                    "Compare: %s → %s | Weight: %+.1f kg | BMI: %+.1f | Body Fat: %+.1f%% | Waist: %+.1f cm",
                    previous.getRecordDate(), current.getRecordDate(), wDiff, bmiDiff, bfDiff,
                    current.getWaist() - previous.getWaist()));
            lblCompare.setForeground(UITheme.ACCENT_PRIMARY);
        } catch (Exception e) {
            AsyncLoader.showError(this, e instanceof Exception ex ? ex : new Exception(e));
        }
    }

    private JPanel statCard(String title, JLabel value) {
        JPanel card = UITheme.card(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.add(UITheme.label(title, UITheme.FONT_SMALL, UITheme.TEXT_MUTED), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private void styleTable(JTable table) {
        table.setFont(UITheme.FONT_BODY);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(38);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(UITheme.TABLE_SEL);
        JTableHeader header = table.getTableHeader();
        header.setFont(UITheme.FONT_SUBHEAD);
        header.setBackground(UITheme.TABLE_HEADER);
        header.setForeground(UITheme.TEXT_SECONDARY);
    }

    private String fmt(double v, String suffix) {
        return v > 0 ? String.format("%.1f%s", v, suffix) : "—";
    }
}
