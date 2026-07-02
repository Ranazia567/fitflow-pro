package com.sms.ui;

import com.sms.db.WorkoutDAO;
import com.sms.model.Exercise;
import com.sms.model.Member;
import com.sms.model.Session;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MemberWorkoutPanel extends JPanel {

    private final WorkoutDAO dao = new WorkoutDAO();

    public MemberWorkoutPanel() {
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
        int todayDay = LocalDate.now().getDayOfWeek().getValue();
        String dayName  = Exercise.dayName(todayDay);
        String dayFocus = Exercise.dayFocus(todayDay);

        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(9999, 80));
        header.add(UITheme.label("My Workout Plan", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        header.add(UITheme.label("📅  " + dayName + "  —  " + dayFocus, UITheme.FONT_SUBHEAD, UITheme.ACCENT_PRIMARY), BorderLayout.CENTER);
        content.add(header);
        content.add(Box.createVerticalStrut(16));

        if (user.getWorkoutPlanId() <= 0) {
            JPanel emptyCard = UITheme.card(new GridBagLayout());
            emptyCard.setBorder(new EmptyBorder(40, 20, 40, 20));
            emptyCard.setMaximumSize(new Dimension(9999, 180));
            JLabel msg = UITheme.label("No workout plan assigned. Please contact your trainer.", UITheme.FONT_HEADING, UITheme.TEXT_MUTED);
            msg.setHorizontalAlignment(SwingConstants.CENTER);
            emptyCard.add(msg);
            content.add(emptyCard);
        } else {
            // Day tabs
            JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
            tabs.setFont(UITheme.FONT_SMALL);
            tabs.setOpaque(false);

            String[] shortDays = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            for (int i = 1; i <= 7; i++) {
                JPanel dayPanel = buildDayPanel(user.getWorkoutPlanId(), i);
                String tabTitle = "<html><center>" + shortDays[i-1] + (i == todayDay ? " ●" : "") + "</center></html>";
                tabs.addTab(tabTitle, dayPanel);
            }
            // Select today's tab
            tabs.setSelectedIndex(todayDay - 1);

            content.add(tabs);
        }

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildDayPanel(int planId, int dayNum) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 4, 4, 4));

        new SwingWorker<List<Exercise>, Void>() {
            @Override protected List<Exercise> doInBackground() throws Exception {
                return dao.getExercisesForDay(planId, dayNum);
            }
            @Override protected void done() {
                try {
                    List<Exercise> list = get();
                    // Day focus label
                    JLabel focusLbl = UITheme.label(Exercise.dayFocus(dayNum), UITheme.FONT_HEADING, UITheme.ACCENT_PRIMARY);
                    focusLbl.setBorder(new EmptyBorder(0, 8, 12, 0));
                    panel.add(focusLbl);

                    if (list.isEmpty()) {
                        panel.add(UITheme.label("  Rest day or no exercises configured.", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
                    }
                    for (int i = 0; i < list.size(); i++) {
                        Exercise ex = list.get(i);
                        panel.add(buildExerciseCard(ex, i + 1));
                        panel.add(Box.createVerticalStrut(10));
                    }
                    panel.revalidate();
                    panel.repaint();
                } catch (Exception ignored) {}
            }
        }.execute();
        return panel;
    }

    private JPanel buildExerciseCard(Exercise ex, int num) {
        JPanel card = UITheme.card(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(9999, 120));

        // Number badge + name
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setOpaque(false);

        JLabel numBadge = UITheme.label(" " + num + " ", UITheme.FONT_SMALL, Color.WHITE);
        numBadge.setOpaque(true);
        numBadge.setBackground(UITheme.ACCENT_PRIMARY);
        topRow.add(numBadge);
        topRow.add(UITheme.label(ex.getExerciseName(), UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
        card.add(topRow, BorderLayout.NORTH);

        // Stats row
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        statsRow.setOpaque(false);
        statsRow.add(statChip("Sets",  String.valueOf(ex.getSets())));
        statsRow.add(statChip("Reps",  ex.getReps()));
        statsRow.add(statChip("Rest",  ex.getRestSeconds() + "s"));
        statsRow.add(diffBadge(ex.getDifficulty()));
        card.add(statsRow, BorderLayout.CENTER);

        if (ex.getNotes() != null && !ex.getNotes().isEmpty()) {
            JLabel notesLbl = UITheme.label("💡  " + ex.getNotes(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
            notesLbl.setBorder(new EmptyBorder(4, 0, 0, 0));
            card.add(notesLbl, BorderLayout.SOUTH);
        }
        return card;
    }

    private JPanel statChip(String label, String value) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);
        p.add(UITheme.label(value, UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
        p.add(UITheme.label(label, UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        return p;
    }

    private JLabel diffBadge(String difficulty) {
        Color c = switch (difficulty) {
            case "Beginner" -> UITheme.ACCENT_GREEN;
            case "Advanced" -> UITheme.ACCENT_RED;
            default         -> UITheme.ACCENT_AMBER;
        };
        JLabel lbl = UITheme.label("  " + difficulty + "  ", UITheme.FONT_SMALL, Color.WHITE);
        lbl.setOpaque(true);
        lbl.setBackground(c);
        return lbl;
    }
}
