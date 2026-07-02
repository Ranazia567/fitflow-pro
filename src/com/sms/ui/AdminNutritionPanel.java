package com.sms.ui;

import com.sms.db.NutritionDAO;
import com.sms.model.Meal;
import com.sms.model.NutritionPlan;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class AdminNutritionPanel extends JPanel {

    private final NutritionDAO dao = new NutritionDAO();
    private JComboBox<NutritionPlan> cbPlans;
    private JPanel mealsPanel, macroPanel;

    public AdminNutritionPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        header.add(UITheme.label("Nutrition Plans", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);
        cbPlans = new JComboBox<>();
        cbPlans.setFont(UITheme.FONT_BODY);
        cbPlans.setPreferredSize(new Dimension(300, 38));
        cbPlans.addActionListener(e -> loadSelectedPlan());
        controls.add(UITheme.label("Plan:", UITheme.FONT_SUBHEAD, UITheme.TEXT_SECONDARY));
        controls.add(cbPlans);
        header.add(controls, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Main scrollable content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Macro panel
        macroPanel = new JPanel(new GridLayout(1, 6, 12, 0));
        macroPanel.setOpaque(false);
        macroPanel.setMaximumSize(new Dimension(9999, 100));
        content.add(macroPanel);
        content.add(Box.createVerticalStrut(20));

        // Meals header
        JLabel mealsTitle = UITheme.label("Meal Plan", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        mealsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(mealsTitle);
        content.add(Box.createVerticalStrut(12));

        // Meals panel (2x2 grid)
        mealsPanel = new JPanel(new GridLayout(2, 2, 16, 16));
        mealsPanel.setOpaque(false);
        mealsPanel.setMaximumSize(new Dimension(9999, 400));
        content.add(mealsPanel);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private void loadSelectedPlan() {
        NutritionPlan selected = (NutritionPlan) cbPlans.getSelectedItem();
        if (selected == null) return;

        new SwingWorker<NutritionPlan, Void>() {
            @Override protected NutritionPlan doInBackground() throws Exception {
                return dao.getPlanById(selected.getId());
            }
            @Override protected void done() {
                try {
                    NutritionPlan plan = get();
                    if (plan == null) return;

                    // Macros
                    macroPanel.removeAll();
                    macroPanel.add(macroCard("🔥 Calories", plan.getCalories() + " kcal", UITheme.ACCENT_AMBER));
                    macroPanel.add(macroCard("💪 Protein",  (int)plan.getProteinG() + "g",  UITheme.ACCENT_PRIMARY));
                    macroPanel.add(macroCard("🌾 Carbs",    (int)plan.getCarbsG() + "g",    UITheme.ACCENT_GREEN));
                    macroPanel.add(macroCard("🥑 Fats",     (int)plan.getFatG() + "g",      new Color(150, 100, 200)));
                    macroPanel.add(macroCard("🌿 Fiber",    (int)plan.getFiberG() + "g",    UITheme.TEXT_SECONDARY));
                    macroPanel.add(macroCard("💧 Water",    (plan.getWaterMl()/1000.0) + "L", new Color(80, 160, 220)));
                    macroPanel.revalidate();
                    macroPanel.repaint();

                    // Meals
                    mealsPanel.removeAll();
                    for (Meal meal : plan.getMeals()) {
                        mealsPanel.add(mealCard(meal));
                    }
                    mealsPanel.revalidate();
                    mealsPanel.repaint();
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private JPanel macroCard(String label, String value, Color accent) {
        JPanel card = UITheme.card(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel lbl = UITheme.label(label, UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        JLabel val = UITheme.label(value, UITheme.FONT_SUBHEAD, accent);
        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    private JPanel mealCard(Meal meal) {
        JPanel card = UITheme.card(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel icon = UITheme.label(meal.getMealIcon() + "  " + meal.getMealType(), UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        JLabel cal  = UITheme.label(meal.getCalories() + " kcal", UITheme.FONT_SUBHEAD, UITheme.ACCENT_AMBER);
        header.add(icon, BorderLayout.WEST);
        header.add(cal, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JTextArea foodArea = new JTextArea(meal.getFoods() != null ? meal.getFoods() : "");
        foodArea.setFont(UITheme.FONT_BODY);
        foodArea.setForeground(UITheme.TEXT_SECONDARY);
        foodArea.setOpaque(false);
        foodArea.setWrapStyleWord(true);
        foodArea.setLineWrap(true);
        foodArea.setEditable(false);
        foodArea.setBorder(null);
        card.add(foodArea, BorderLayout.CENTER);

        JLabel desc = UITheme.label(meal.getDescription() != null ? "💡 " + meal.getDescription() : "", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        card.add(desc, BorderLayout.SOUTH);

        return card;
    }

    public void refresh() {
        new SwingWorker<List<NutritionPlan>, Void>() {
            @Override protected List<NutritionPlan> doInBackground() throws Exception { return dao.getAllPlans(); }
            @Override protected void done() {
                try {
                    cbPlans.removeAllItems();
                    for (NutritionPlan p : get()) cbPlans.addItem(p);
                    if (cbPlans.getItemCount() > 0) loadSelectedPlan();
                } catch (Exception ignored) {}
            }
        }.execute();
    }
}
