package com.sms.ui;

import com.sms.db.WorkoutDAO;
import com.sms.model.Exercise;
import com.sms.model.WorkoutPlan;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class WorkoutPlanPanel extends JPanel {

    private final WorkoutDAO dao = new WorkoutDAO();
    private JComboBox<WorkoutPlan> cbPlans;
    private JPanel tabContent;
    private JTabbedPane tabs;

    public WorkoutPlanPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = UITheme.label("Workout Plans", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);

        cbPlans = new JComboBox<>();
        cbPlans.setFont(UITheme.FONT_BODY);
        cbPlans.setPreferredSize(new Dimension(280, 38));
        cbPlans.addActionListener(e -> loadSelectedPlan());
        controls.add(cbPlans);
        header.add(controls, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);

        // ── Tabs for each day ───────────────────────────────────────────────
        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setOpaque(false);
        tabs.setFont(UITheme.FONT_SUBHEAD);
        tabs.setForeground(UITheme.TEXT_PRIMARY);
        tabs.setBackground(new Color(0, 0, 0, 0));

        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        String[] focus = {"Chest + Triceps", "Back + Biceps", "Legs", "Shoulders", "Full Body", "Cardio + Core", "Stretching"};
        for (int i = 0; i < 7; i++) {
            JPanel dayPanel = buildDayPanel(i + 1, days[i], focus[i]);
            tabs.addTab("<html><center>" + days[i] + "<br><small>" + focus[i] + "</small></center></html>", dayPanel);
        }

        JScrollPane scroll = new JScrollPane(tabs);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildDayPanel(int dayNum, String dayName, String focus) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setName("DAY_" + dayNum);
        return panel;
    }

    private void loadSelectedPlan() {
        WorkoutPlan selected = (WorkoutPlan) cbPlans.getSelectedItem();
        if (selected == null) return;

        for (int i = 0; i < tabs.getTabCount(); i++) {
            int dayNum = i + 1;
            JPanel dayPanel = (JPanel) tabs.getComponentAt(i);
            dayPanel.removeAll();

            // Header bar for the day
            JPanel dayHeader = new JPanel(new BorderLayout());
            dayHeader.setOpaque(false);
            dayHeader.setBorder(new EmptyBorder(12, 16, 8, 16));
            String dayFocus = Exercise.dayName(dayNum) + " — " + Exercise.dayFocus(dayNum);
            dayHeader.add(UITheme.label(dayFocus, UITheme.FONT_HEADING, UITheme.ACCENT_PRIMARY), BorderLayout.WEST);
            dayPanel.add(dayHeader, BorderLayout.NORTH);

            // Exercise list
            JPanel exList = new JPanel();
            exList.setLayout(new BoxLayout(exList, BoxLayout.Y_AXIS));
            exList.setOpaque(false);
            exList.setBorder(new EmptyBorder(0, 12, 12, 12));

            // Load exercises async
            final int capturedDay = dayNum;
            final JPanel capturedList = exList;
            new SwingWorker<List<Exercise>, Void>() {
                @Override protected List<Exercise> doInBackground() throws Exception {
                    return dao.getExercisesForDay(selected.getId(), capturedDay);
                }
                @Override protected void done() {
                    try {
                        List<Exercise> exercises = get();
                        capturedList.removeAll();
                        if (exercises.isEmpty()) {
                            capturedList.add(UITheme.label("   No exercises assigned for this day.", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
                        }
                        for (Exercise ex : exercises) {
                            capturedList.add(exerciseCard(ex, selected.getId(), capturedDay));
                            capturedList.add(Box.createVerticalStrut(8));
                        }
                        // Add exercise button
                        JButton btnAdd = UITheme.gradientButton("+ Add Exercise", UITheme.GRAD_START, UITheme.GRAD_END);
                        btnAdd.setPreferredSize(new Dimension(160, 36));
                        btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
                        btnAdd.addActionListener(e -> addExerciseDialog(selected.getId(), capturedDay));
                        capturedList.add(Box.createVerticalStrut(8));
                        capturedList.add(btnAdd);
                        capturedList.revalidate();
                        capturedList.repaint();
                    } catch (Exception ignored) {}
                }
            }.execute();

            JScrollPane scroll = new JScrollPane(exList);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
            dayPanel.add(scroll, BorderLayout.CENTER);
            dayPanel.revalidate();
            dayPanel.repaint();
        }
    }

    private JPanel exerciseCard(Exercise ex, int planId, int day) {
        JPanel card = UITheme.card(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setMaximumSize(new Dimension(9999, 90));

        // Left
        JPanel info = new JPanel(new GridLayout(3, 1, 0, 2));
        info.setOpaque(false);
        info.add(UITheme.label(ex.getExerciseName(), UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
        info.add(UITheme.label(
            ex.getSets() + " sets × " + ex.getReps() + " reps  •  Rest: " + ex.getRestSeconds() + "s  •  " + ex.getDifficulty(),
            UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));
        String notes = ex.getNotes() != null && !ex.getNotes().isEmpty() ? "💡 " + ex.getNotes() : "";
        info.add(UITheme.label(notes, UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        card.add(info, BorderLayout.CENTER);

        // Difficulty badge
        Color diffColor = switch (ex.getDifficulty()) {
            case "Beginner" -> UITheme.ACCENT_GREEN;
            case "Advanced" -> UITheme.ACCENT_RED;
            default -> UITheme.ACCENT_AMBER;
        };
        JLabel diffBadge = UITheme.label("  " + ex.getDifficulty() + "  ", UITheme.FONT_SMALL, Color.WHITE);
        diffBadge.setOpaque(true);
        diffBadge.setBackground(diffColor);
        card.add(diffBadge, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card);
        return wrapper;
    }

    private void addExerciseDialog(int planId, int day) {
        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        form.setBackground(UITheme.BG_DARK);

        JTextField tfName  = new JTextField(); tfName.setFont(UITheme.FONT_BODY);
        JTextField tfSets  = new JTextField("3"); tfSets.setFont(UITheme.FONT_BODY);
        JTextField tfReps  = new JTextField("10-12"); tfReps.setFont(UITheme.FONT_BODY);
        JTextField tfRest  = new JTextField("60"); tfRest.setFont(UITheme.FONT_BODY);
        JComboBox<String> cbDiff = new JComboBox<>(new String[]{"Beginner", "Intermediate", "Advanced"});
        cbDiff.setFont(UITheme.FONT_BODY);
        JTextField tfNotes = new JTextField(); tfNotes.setFont(UITheme.FONT_BODY);

        form.add(new JLabel("Exercise Name:")); form.add(tfName);
        form.add(new JLabel("Sets:"));         form.add(tfSets);
        form.add(new JLabel("Reps:"));         form.add(tfReps);
        form.add(new JLabel("Rest (sec):"));   form.add(tfRest);
        form.add(new JLabel("Difficulty:"));   form.add(cbDiff);
        form.add(new JLabel("Notes:"));        form.add(tfNotes);

        int result = JOptionPane.showConfirmDialog(this, form,
            "Add Exercise — " + Exercise.dayName(day), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            Exercise ex = new Exercise();
            ex.setPlanId(planId); ex.setWeekDay(day);
            ex.setExerciseName(tfName.getText().trim());
            try { ex.setSets(Integer.parseInt(tfSets.getText().trim())); } catch (Exception ignored) { ex.setSets(3); }
            ex.setReps(tfReps.getText().trim());
            try { ex.setRestSeconds(Integer.parseInt(tfRest.getText().trim())); } catch (Exception ignored) {}
            ex.setDifficulty((String) cbDiff.getSelectedItem());
            ex.setNotes(tfNotes.getText().trim());
            try { dao.addExercise(ex); loadSelectedPlan(); }
            catch (Exception e2) { JOptionPane.showMessageDialog(this, "Error: " + e2.getMessage()); }
        }
    }

    public void refresh() {
        new SwingWorker<List<WorkoutPlan>, Void>() {
            @Override protected List<WorkoutPlan> doInBackground() throws Exception { return dao.getAllPlans(); }
            @Override protected void done() {
                try {
                    List<WorkoutPlan> plans = get();
                    cbPlans.removeAllItems();
                    for (WorkoutPlan p : plans) cbPlans.addItem(p);
                    if (!plans.isEmpty()) loadSelectedPlan();
                } catch (Exception ignored) {}
            }
        }.execute();
    }
}
