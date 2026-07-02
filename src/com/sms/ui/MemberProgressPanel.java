package com.sms.ui;

import com.sms.model.Member;
import com.sms.model.Progress;
import com.sms.model.Session;
import com.sms.service.ProgressService;
import com.sms.ui.components.ProgressRing;
import com.sms.ui.components.TrendChart;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MemberProgressPanel extends JPanel {

    private final ProgressService progressService = new ProgressService();

    private ProgressRing goalRing;
    private JLabel lblCurrentWeight, lblTarget, lblBmi, lblDaysJoined, lblLatestUpdate;
    private JLabel lblWeekly, lblMonthly;
    private TrendChart weightChart, bmiChart, bodyFatChart;
    private JPanel timelinePanel, measurementsPanel;
    private JTextArea taNotes;
    private Progress selectedForNotes;

    public MemberProgressPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        content.add(UITheme.label("My Progress", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(16));

        // Top stats + goal ring
        JPanel topRow = new JPanel(new GridLayout(1, 2, 16, 0));
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(9999, 160));

        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 10, 10));
        statsGrid.setOpaque(false);
        lblCurrentWeight = statLabel("—");
        lblTarget = statLabel("—");
        lblBmi = statLabel("—");
        lblDaysJoined = statLabel("—");
        lblLatestUpdate = statLabel("—");
        lblWeekly = statLabel("—");
        statsGrid.add(miniCard("⚖ Current Weight", lblCurrentWeight));
        statsGrid.add(miniCard("🎯 Target Weight", lblTarget));
        statsGrid.add(miniCard("📊 BMI", lblBmi));
        statsGrid.add(miniCard("📅 Days Since Joining", lblDaysJoined));
        statsGrid.add(miniCard("🕐 Latest Update", lblLatestUpdate));
        statsGrid.add(miniCard("📆 This Week", lblWeekly));

        JPanel ringCard = UITheme.card(new BorderLayout());
        ringCard.setBorder(new EmptyBorder(8, 8, 8, 8));
        goalRing = new ProgressRing();
        ringCard.add(goalRing, BorderLayout.CENTER);

        topRow.add(statsGrid);
        topRow.add(ringCard);
        content.add(topRow);
        content.add(Box.createVerticalStrut(16));

        lblMonthly = UITheme.label("", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
        lblMonthly.setMaximumSize(new Dimension(9999, 24));
        content.add(lblMonthly);
        content.add(Box.createVerticalStrut(12));

        // Charts
        JPanel chartsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(9999, 200));
        weightChart = new TrendChart();
        bmiChart = new TrendChart();
        bodyFatChart = new TrendChart();
        chartsRow.add(weightChart);
        chartsRow.add(bmiChart);
        chartsRow.add(bodyFatChart);
        content.add(chartsRow);
        content.add(Box.createVerticalStrut(16));

        // Measurements
        content.add(UITheme.label("📏 Body Measurements (Latest)", UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(8));
        measurementsPanel = new JPanel(new GridLayout(2, 4, 10, 8));
        measurementsPanel.setOpaque(false);
        measurementsPanel.setMaximumSize(new Dimension(9999, 80));
        content.add(measurementsPanel);
        content.add(Box.createVerticalStrut(16));

        // Timeline
        content.add(UITheme.label("📋 Progress Timeline", UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(8));
        timelinePanel = new JPanel();
        timelinePanel.setLayout(new BoxLayout(timelinePanel, BoxLayout.Y_AXIS));
        timelinePanel.setOpaque(false);
        content.add(timelinePanel);
        content.add(Box.createVerticalStrut(16));

        // Personal notes
        JPanel notesCard = UITheme.card(new BorderLayout(0, 8));
        notesCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        notesCard.setMaximumSize(new Dimension(9999, 180));
        notesCard.add(UITheme.label("📝 Personal Notes", UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        taNotes = new JTextArea(4, 40);
        taNotes.setFont(UITheme.FONT_BODY);
        taNotes.setLineWrap(true);
        taNotes.setWrapStyleWord(true);
        taNotes.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.GLASS_BORDER),
                new EmptyBorder(8, 10, 8, 10)));
        notesCard.add(new JScrollPane(taNotes), BorderLayout.CENTER);

        JButton btnSaveNotes = UITheme.gradientButton("Save My Notes", UITheme.GRAD_START, UITheme.GRAD_END);
        btnSaveNotes.setPreferredSize(new Dimension(140, 38));
        btnSaveNotes.addActionListener(e -> saveMemberNotes());
        JPanel noteBtnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        noteBtnRow.setOpaque(false);
        noteBtnRow.add(btnSaveNotes);
        notesCard.add(noteBtnRow, BorderLayout.SOUTH);
        content.add(notesCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        Member user = Session.getCurrentUser();
        if (user == null) return;

        AsyncLoader.run(this, () -> {
            Session.refreshCurrentUser();
            Member fresh = Session.getCurrentUser();
            int memberId = fresh.getId();
            List<Progress> history = progressService.getDao().getHistoryByMember(memberId);
            Progress latest = progressService.getDao().getLatestByMember(memberId);
            ProgressService.GoalProgress gp = progressService.getGoalProgressForMember(memberId);
            ProgressService.PeriodStats week = progressService.getPeriodStats(memberId, LocalDate.now().minusDays(7));
            ProgressService.PeriodStats month = progressService.getPeriodStats(memberId, LocalDate.now().minusDays(30));
            long days = progressService.daysSinceJoining(fresh);
            return new ViewData(fresh, history, latest, gp, week, month, days);
        }, this::applyData);
    }

    private void applyData(ViewData data) {
        Member m = data.member();
        Progress latest = data.latest();
        ProgressService.GoalProgress gp = data.goalProgress();

        double weight = latest != null && latest.getCurrentWeight() > 0 ? latest.getCurrentWeight() : m.getCurrentWeight();
        double target = latest != null && latest.getTargetWeight() > 0 ? latest.getTargetWeight() : m.getGoalWeight();
        double bmi = latest != null && latest.getBmi() > 0 ? latest.getBmi() : m.getBmi();

        lblCurrentWeight.setText(weight > 0 ? String.format("%.1f kg", weight) : "—");
        lblTarget.setText(target > 0 ? String.format("%.1f kg", target) : "—");
        lblBmi.setText(bmi > 0 ? String.format("%.1f", bmi) : "—");
        lblDaysJoined.setText(data.daysJoined() + " days");
        lblLatestUpdate.setText(latest != null && latest.getRecordDate() != null ? latest.getRecordDate() : "No records");

        lblWeekly.setText(String.format("%d records · %d workouts · %+.1f kg",
                data.weekStats().recordCount(), data.weekStats().workoutsCompleted(), data.weekStats().weightChange()));
        lblMonthly.setText(String.format("Monthly: %d records · %d workouts · %+.1f kg · Avg BMI %.1f",
                data.monthStats().recordCount(), data.monthStats().workoutsCompleted(),
                data.monthStats().weightChange(), data.monthStats().avgBmi()));

        Color ringColor = gp.percent() >= 75 ? UITheme.ACCENT_GREEN
                : gp.percent() >= 40 ? UITheme.ACCENT_AMBER : UITheme.ACCENT_PRIMARY;
        goalRing.setProgress(gp.percent(), String.format("%.0f%%", gp.percent()), gp.label(), ringColor);

        populateCharts(data.history());
        populateMeasurements(latest);
        populateTimeline(data.history());

        selectedForNotes = latest;
        if (latest != null) {
            taNotes.setText(latest.getMemberNotes() != null ? latest.getMemberNotes() : "");
        } else {
            taNotes.setText("");
        }
    }

    private void populateCharts(List<Progress> history) {
        List<Progress> sorted = new ArrayList<>(history);
        sorted.sort(Comparator.comparing(Progress::getRecordDate));
        if (sorted.size() > 15) sorted = sorted.subList(sorted.size() - 15, sorted.size());

        List<Double> weights = new ArrayList<>();
        List<Double> bmis = new ArrayList<>();
        List<Double> bodyFats = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (Progress p : sorted) {
            labels.add(p.getRecordDate());
            weights.add(p.getCurrentWeight() > 0 ? p.getCurrentWeight() : null);
            bmis.add(p.getBmi() > 0 ? p.getBmi() : null);
            bodyFats.add(p.getBodyFatPercentage() > 0 ? p.getBodyFatPercentage() : null);
        }

        weightChart.setData("Weight Trend", " kg", filterNulls(weights, labels), labels, UITheme.ACCENT_PRIMARY);
        bmiChart.setData("BMI Trend", "", filterNulls(bmis, labels), labels, UITheme.ACCENT_AMBER);
        bodyFatChart.setData("Body Fat Trend", "%", filterNulls(bodyFats, labels), labels, UITheme.ACCENT_GREEN);
    }

    private List<Double> filterNulls(List<Double> values, List<String> labels) {
        List<Double> out = new ArrayList<>();
        for (Double v : values) {
            if (v != null && v > 0) out.add(v);
        }
        return out;
    }

    private void populateMeasurements(Progress latest) {
        measurementsPanel.removeAll();
        if (latest == null) {
            measurementsPanel.add(emptyLabel("No measurements recorded yet."));
        } else {
            addMeasure("Chest", latest.getChest());
            addMeasure("Waist", latest.getWaist());
            addMeasure("Hips", latest.getHips());
            addMeasure("L Arm", latest.getLeftArm());
            addMeasure("R Arm", latest.getRightArm());
            addMeasure("L Leg", latest.getLeftLeg());
            addMeasure("R Leg", latest.getRightLeg());
            addMeasure("Muscle", latest.getMuscleMass());
        }
        measurementsPanel.revalidate();
        measurementsPanel.repaint();
    }

    private void addMeasure(String name, double v) {
        JPanel card = UITheme.card(new BorderLayout());
        card.setBorder(new EmptyBorder(8, 10, 8, 10));
        card.add(UITheme.label(name, UITheme.FONT_SMALL, UITheme.TEXT_MUTED), BorderLayout.NORTH);
        card.add(UITheme.label(v > 0 ? String.format("%.1f cm", v) : "—",
                UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY), BorderLayout.CENTER);
        measurementsPanel.add(card);
    }

    private JLabel emptyLabel(String text) {
        JLabel lbl = UITheme.label(text, UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        lbl.setBorder(new EmptyBorder(8, 0, 8, 0));
        return lbl;
    }

    private void populateTimeline(List<Progress> history) {
        timelinePanel.removeAll();
        if (history.isEmpty()) {
            JPanel empty = UITheme.card(new BorderLayout());
            empty.setBorder(new EmptyBorder(24, 24, 24, 24));
            empty.setMaximumSize(new Dimension(9999, 100));
            empty.add(UITheme.label("📭 No progress records yet. Your trainer will add official measurements.",
                    UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.CENTER);
            timelinePanel.add(empty);
        } else {
            int limit = Math.min(history.size(), 8);
            for (int i = 0; i < limit; i++) {
                Progress p = history.get(i);
                timelinePanel.add(timelineCard(p));
                timelinePanel.add(Box.createVerticalStrut(8));
            }
        }
        timelinePanel.revalidate();
        timelinePanel.repaint();
    }

    private JPanel timelineCard(Progress p) {
        JPanel card = UITheme.card(new BorderLayout(12, 4));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setMaximumSize(new Dimension(9999, 120));

        JPanel left = new JPanel(new GridLayout(3, 1, 0, 2));
        left.setOpaque(false);
        left.add(UITheme.label(p.getRecordDate(), UITheme.FONT_SUBHEAD, UITheme.ACCENT_PRIMARY));
        left.add(UITheme.label(String.format("Weight: %.1f kg · BMI: %.1f · Body Fat: %.1f%%",
                p.getCurrentWeight(), p.getBmi(), p.getBodyFatPercentage()),
                UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        String workout = p.isWorkoutCompleted() ? "✅ Workout completed" : "⏸ No workout logged";
        left.add(UITheme.label(workout + (p.getCaloriesBurned() > 0 ? " · " + p.getCaloriesBurned() + " kcal" : ""),
                UITheme.FONT_SMALL, p.isWorkoutCompleted() ? UITheme.ACCENT_GREEN : UITheme.TEXT_MUTED));
        card.add(left, BorderLayout.CENTER);

        if (p.getTrainerNotes() != null && !p.getTrainerNotes().isBlank()) {
            card.add(UITheme.label("💬 " + truncate(p.getTrainerNotes(), 60),
                    UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), BorderLayout.SOUTH);
        }

        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                selectedForNotes = p;
                taNotes.setText(p.getMemberNotes() != null ? p.getMemberNotes() : "");
            }
        });
        return card;
    }

    private void saveMemberNotes() {
        if (selectedForNotes == null) {
            JOptionPane.showMessageDialog(this, "No progress record selected. Notes apply to your latest entry.");
            return;
        }
        Member user = Session.getCurrentUser();
        if (user == null) return;

        String notes = taNotes.getText().trim();
        AsyncLoader.run(this, () ->
                progressService.getDao().updateMemberNotes(selectedForNotes.getId(), user.getId(), notes),
                ok -> {
                    if (Boolean.TRUE.equals(ok)) {
                        JOptionPane.showMessageDialog(this, "Notes saved.");
                        refresh();
                    }
                });
    }

    private JLabel statLabel(String text) {
        return UITheme.label(text, UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY);
    }

    private JPanel miniCard(String title, JLabel value) {
        JPanel card = UITheme.card(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(10, 12, 10, 12));
        card.add(UITheme.label(title, UITheme.FONT_SMALL, UITheme.TEXT_MUTED), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }

    private record ViewData(
            Member member,
            List<Progress> history,
            Progress latest,
            ProgressService.GoalProgress goalProgress,
            ProgressService.PeriodStats weekStats,
            ProgressService.PeriodStats monthStats,
            long daysJoined
    ) {}
}
