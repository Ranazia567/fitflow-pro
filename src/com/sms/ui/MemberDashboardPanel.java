package com.sms.ui;

import com.sms.db.WorkoutDAO;
import com.sms.model.Exercise;
import com.sms.model.Member;
import com.sms.model.Progress;
import com.sms.model.Session;
import com.sms.service.ProgressService;
import com.sms.ui.components.MembershipBadge;
import com.sms.ui.components.ProgressRing;
import com.sms.util.AppConstants;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MemberDashboardPanel extends JPanel {

    private static final String[] QUOTES = {
        "\"The only bad workout is the one that didn't happen.\"",
        "\"Push yourself because no one else is going to do it for you.\"",
        "\"Success starts with self-discipline.\"",
        "\"Discipline is the bridge between goals and accomplishment.\"",
        "\"Your body can stand almost anything. It's your mind you have to convince.\"",
        "\"Sweat is just fat crying.\"",
        "\"You don't have to be great to start, but you have to start to be great.\"",
        "\"Train insane or remain the same.\"",
        "\"The pain you feel today is the strength you feel tomorrow.\"",
        "\"Fall in love with taking care of yourself — mind, body, spirit.\""
    };

    private final ProgressService progressService = new ProgressService();
    private JLabel lblProgressWeight, lblProgressTarget, lblProgressBmi, lblProgressDays, lblProgressUpdate;
    private ProgressRing progressRing;
    private JPanel progressSection;

    public MemberDashboardPanel() {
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

        // ── Welcome Card ──────────────────────────────────────────────────────
        JPanel welcomeCard = UITheme.card(new BorderLayout(0, 8));
        welcomeCard.setBorder(new EmptyBorder(24, 24, 24, 24));
        welcomeCard.setMaximumSize(new Dimension(9999, 130));

        String greeting = getGreeting();
        JLabel greetLbl = UITheme.label(greeting + ", " + firstName(user.getFullName()) + "! 💪", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        String dateStr  = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d yyyy"));
        JLabel dateLbl  = UITheme.label(dateStr, UITheme.FONT_BODY, UITheme.TEXT_MUTED);

        // Status badge
        String status = user.getCalculatedStatus();
        JLabel badge = MembershipBadge.create(status);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(greetLbl, BorderLayout.CENTER);
        topRow.add(badge, BorderLayout.EAST);

        welcomeCard.add(topRow, BorderLayout.NORTH);
        welcomeCard.add(dateLbl, BorderLayout.CENTER);

        // Days remaining text
        long days = user.getDaysRemaining();
        String expiryText = days > 0
            ? "📅 Membership expires in " + days + " day" + (days == 1 ? "" : "s") + "  (" + user.getExpiryDate() + ")"
            : "⛔ Membership expired on " + user.getExpiryDate();
        Color expiryColor = AppConstants.STATUS_ACTIVE.equals(status) ? UITheme.ACCENT_GREEN
                          : AppConstants.STATUS_EXPIRING.equals(status) ? UITheme.ACCENT_AMBER
                          : UITheme.ACCENT_RED;
        welcomeCard.add(UITheme.label(expiryText, UITheme.FONT_SMALL, expiryColor), BorderLayout.SOUTH);
        content.add(welcomeCard);
        content.add(Box.createVerticalStrut(18));

        // ── Quick Stats Row ───────────────────────────────────────────────────
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(9999, 100));

        // Today's focus
        int weekDay = LocalDate.now().getDayOfWeek().getValue(); // 1=Mon
        String focus = Exercise.dayFocus(weekDay);
        statsRow.add(quickStatCard("🏋️ Today's Focus", focus, UITheme.ACCENT_PRIMARY));

        // Plan info
        String plan = user.getMembershipPlan() != null ? user.getMembershipPlan() : "N/A";
        statsRow.add(quickStatCard("💳 Plan", plan, UITheme.ACCENT_GREEN));
        statsRow.add(quickStatCard("🎯 Goal", user.getGoal() != null ? user.getGoal() : "Maintenance", UITheme.ACCENT_AMBER));
        content.add(statsRow);
        content.add(Box.createVerticalStrut(18));

        // ── Progress Overview ─────────────────────────────────────────────────
        content.add(UITheme.label("📈 My Progress", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(10));

        progressSection = new JPanel(new GridLayout(1, 2, 16, 0));
        progressSection.setOpaque(false);
        progressSection.setMaximumSize(new Dimension(9999, 150));

        JPanel progressStats = new JPanel(new GridLayout(2, 2, 10, 10));
        progressStats.setOpaque(false);
        lblProgressWeight = progressLabel("—");
        lblProgressTarget = progressLabel("—");
        lblProgressBmi = progressLabel("—");
        lblProgressDays = progressLabel("—");
        lblProgressUpdate = progressLabel("—");
        progressStats.add(progressMini("⚖ Current Weight", lblProgressWeight));
        progressStats.add(progressMini("🎯 Target Weight", lblProgressTarget));
        progressStats.add(progressMini("📊 BMI", lblProgressBmi));
        progressStats.add(progressMini("📅 Days Since Joining", lblProgressDays));

        JPanel ringCard = UITheme.card(new BorderLayout());
        ringCard.setBorder(new EmptyBorder(8, 8, 8, 8));
        progressRing = new ProgressRing();
        ringCard.add(progressRing, BorderLayout.CENTER);

        progressSection.add(progressStats);
        progressSection.add(ringCard);
        content.add(progressSection);

        JPanel updateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        updateRow.setOpaque(false);
        updateRow.setMaximumSize(new Dimension(9999, 28));
        updateRow.add(UITheme.label("Latest update: ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        updateRow.add(lblProgressUpdate);
        content.add(updateRow);
        content.add(Box.createVerticalStrut(18));

        // ── Today's Workout Preview ───────────────────────────────────────────
        JLabel workoutTitle = UITheme.label("Today's Workout — " + Exercise.dayName(weekDay), UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        workoutTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(workoutTitle);
        content.add(Box.createVerticalStrut(10));

        JPanel workoutPreview = new JPanel();
        workoutPreview.setLayout(new BoxLayout(workoutPreview, BoxLayout.Y_AXIS));
        workoutPreview.setOpaque(false);

        if (user.getWorkoutPlanId() > 0) {
            final int planId = user.getWorkoutPlanId();
            new SwingWorker<List<Exercise>, Void>() {
                @Override protected List<Exercise> doInBackground() throws Exception {
                    return new WorkoutDAO().getExercisesForDay(planId, weekDay);
                }
                @Override protected void done() {
                    try {
                        List<Exercise> exList = get();
                        int limit = Math.min(exList.size(), 3);
                        for (int i = 0; i < limit; i++) {
                            Exercise ex = exList.get(i);
                            JPanel row = UITheme.card(new BorderLayout(12, 0));
                            row.setBorder(new EmptyBorder(10, 14, 10, 14));
                            row.setMaximumSize(new Dimension(9999, 56));
                            row.add(UITheme.label(ex.getExerciseName(), UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
                            row.add(UITheme.label(ex.getSets() + " × " + ex.getReps(), UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.EAST);
                            workoutPreview.add(row);
                            workoutPreview.add(Box.createVerticalStrut(6));
                        }
                        if (exList.size() > 3) {
                            workoutPreview.add(UITheme.label("  + " + (exList.size()-3) + " more exercises  →  Go to Workout Plan", UITheme.FONT_SMALL, UITheme.ACCENT_PRIMARY));
                        }
                        workoutPreview.revalidate();
                        workoutPreview.repaint();
                    } catch (Exception ignored) {}
                }
            }.execute();
        } else {
            workoutPreview.add(UITheme.label("   No workout plan assigned yet. Contact your trainer.", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
        }
        content.add(workoutPreview);
        content.add(Box.createVerticalStrut(20));

        // ── Motivational Quote ────────────────────────────────────────────────
        int quoteIdx = LocalDate.now().getDayOfYear() % QUOTES.length;
        JPanel quoteCard = UITheme.card(new BorderLayout(0, 8));
        quoteCard.setBorder(new EmptyBorder(20, 24, 20, 24));
        quoteCard.setMaximumSize(new Dimension(9999, 110));
        quoteCard.add(UITheme.label("💡 Daily Motivation", UITheme.FONT_SMALL, UITheme.ACCENT_PRIMARY), BorderLayout.NORTH);
        JLabel quoteLbl = UITheme.label("<html><i>" + QUOTES[quoteIdx] + "</i></html>", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        quoteLbl.setHorizontalAlignment(SwingConstants.CENTER);
        quoteCard.add(quoteLbl, BorderLayout.CENTER);
        content.add(quoteCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        Member user = Session.getCurrentUser();
        if (user == null || progressRing == null) return;

        AsyncLoader.run(this, () -> {
            Session.refreshCurrentUser();
            Member fresh = Session.getCurrentUser();
            Progress latest = progressService.getDao().getLatestByMember(fresh.getId());
            ProgressService.GoalProgress gp = progressService.getGoalProgressForMember(fresh.getId());
            long daysJoined = progressService.daysSinceJoining(fresh);
            return new Object[] { fresh, latest, gp, daysJoined };
        }, result -> {
            Member m = (Member) result[0];
            Progress latest = (Progress) result[1];
            ProgressService.GoalProgress gp = (ProgressService.GoalProgress) result[2];
            long daysJoined = (Long) result[3];

            double weight = latest != null && latest.getCurrentWeight() > 0 ? latest.getCurrentWeight() : m.getCurrentWeight();
            double target = latest != null && latest.getTargetWeight() > 0 ? latest.getTargetWeight() : m.getGoalWeight();
            double bmi = latest != null && latest.getBmi() > 0 ? latest.getBmi() : m.getBmi();

            lblProgressWeight.setText(weight > 0 ? String.format("%.1f kg", weight) : "—");
            lblProgressTarget.setText(target > 0 ? String.format("%.1f kg", target) : "—");
            lblProgressBmi.setText(bmi > 0 ? String.format("%.1f", bmi) : "—");
            lblProgressDays.setText(daysJoined + " days");
            lblProgressUpdate.setText(latest != null && latest.getRecordDate() != null ? latest.getRecordDate() : "No records yet");

            Color ringColor = gp.percent() >= 75 ? UITheme.ACCENT_GREEN
                    : gp.percent() >= 40 ? UITheme.ACCENT_AMBER : UITheme.ACCENT_PRIMARY;
            progressRing.setProgress(gp.percent(), String.format("%.0f%%", gp.percent()), gp.label(), ringColor);
        });
    }

    private JLabel progressLabel(String text) {
        return UITheme.label(text, UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY);
    }

    private JPanel progressMini(String title, JLabel value) {
        JPanel card = UITheme.card(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(10, 12, 10, 12));
        card.add(UITheme.label(title, UITheme.FONT_SMALL, UITheme.TEXT_MUTED), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel quickStatCard(String title, String value, Color accent) {
        JPanel card = UITheme.card(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.add(UITheme.label(title, UITheme.FONT_SMALL, UITheme.TEXT_MUTED), BorderLayout.NORTH);
        JLabel val = UITheme.label(value, UITheme.FONT_SUBHEAD, accent);
        val.setHorizontalAlignment(SwingConstants.LEFT);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    private String getGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }

    private String firstName(String fullName) {
        if (fullName == null) return "Member";
        return fullName.split(" ")[0];
    }
}
