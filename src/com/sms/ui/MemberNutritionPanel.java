package com.sms.ui;

import com.sms.db.NutritionDAO;
import com.sms.model.Meal;
import com.sms.model.Member;
import com.sms.model.NutritionPlan;
import com.sms.model.Session;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MemberNutritionPanel extends JPanel {

    private final NutritionDAO dao = new NutritionDAO();
    private final NutritionCenterPanel foodBrowsePanel = new NutritionCenterPanel(false);
    private JPanel planContentPanel;

    public MemberNutritionPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_SUBHEAD);
        tabs.setOpaque(false);

        planContentPanel = new JPanel();
        planContentPanel.setLayout(new BoxLayout(planContentPanel, BoxLayout.Y_AXIS));
        planContentPanel.setOpaque(false);
        JScrollPane planScroll = new JScrollPane(planContentPanel);
        planScroll.setOpaque(false);
        planScroll.getViewport().setOpaque(false);
        planScroll.setBorder(null);
        planScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());

        tabs.addTab("My Meal Plan", planScroll);
        tabs.addTab("Food Database", foodBrowsePanel);
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        foodBrowsePanel.refresh();
        planContentPanel.removeAll();
        Member user = Session.getCurrentUser();
        if (user == null) return;

        planContentPanel.add(UITheme.label("My Nutrition Plan", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        planContentPanel.add(Box.createVerticalStrut(8));
        planContentPanel.add(UITheme.label("All foods are Halal certified", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
        planContentPanel.add(Box.createVerticalStrut(16));

        if (user.getNutritionPlanId() <= 0) {
            JPanel empty = UITheme.card(new GridBagLayout());
            empty.setBorder(new EmptyBorder(40, 20, 40, 20));
            empty.setMaximumSize(new Dimension(9999, 180));
            empty.add(UITheme.label("No nutrition plan assigned. Contact your trainer.", UITheme.FONT_HEADING, UITheme.TEXT_MUTED));
            planContentPanel.add(empty);
            planContentPanel.revalidate();
            planContentPanel.repaint();
            return;
        }

        final int planId = user.getNutritionPlanId();
        new SwingWorker<NutritionPlan, Void>() {
            @Override protected NutritionPlan doInBackground() throws Exception {
                return dao.getPlanById(planId);
            }
            @Override protected void done() {
                try {
                    NutritionPlan plan = get();
                    if (plan == null) return;
                    renderPlan(plan);
                } catch (Exception ignored) {}
            }
        }.execute();
    }

    private void renderPlan(NutritionPlan plan) {
        JPanel planBanner = UITheme.card(new BorderLayout(0, 6));
        planBanner.setBorder(new EmptyBorder(16, 20, 16, 20));
        planBanner.setMaximumSize(new Dimension(9999, 90));
        planBanner.add(UITheme.label(plan.getName(), UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        planBanner.add(UITheme.label("Category: " + plan.getCategory(), UITheme.FONT_BODY, UITheme.ACCENT_PRIMARY), BorderLayout.CENTER);
        planContentPanel.add(planBanner);
        planContentPanel.add(Box.createVerticalStrut(14));

        JPanel macros = new JPanel(new GridLayout(1, 6, 10, 0));
        macros.setOpaque(false);
        macros.setMaximumSize(new Dimension(9999, 90));
        macros.add(macroChip("Calories", plan.getCalories() + " kcal", UITheme.ACCENT_AMBER));
        macros.add(macroChip("Protein", (int) plan.getProteinG() + "g", UITheme.ACCENT_PRIMARY));
        macros.add(macroChip("Carbs", (int) plan.getCarbsG() + "g", UITheme.ACCENT_GREEN));
        macros.add(macroChip("Fats", (int) plan.getFatG() + "g", new Color(150, 100, 200)));
        macros.add(macroChip("Fiber", (int) plan.getFiberG() + "g", UITheme.TEXT_SECONDARY));
        macros.add(macroChip("Water", (plan.getWaterMl() / 1000.0) + "L", new Color(80, 160, 220)));
        planContentPanel.add(macros);
        planContentPanel.add(Box.createVerticalStrut(18));

        planContentPanel.add(UITheme.label("Meal Schedule", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY));
        planContentPanel.add(Box.createVerticalStrut(10));
        for (Meal m : plan.getMeals()) {
            planContentPanel.add(mealCard(m));
            planContentPanel.add(Box.createVerticalStrut(10));
        }
        planContentPanel.revalidate();
        planContentPanel.repaint();
    }

    private JPanel macroChip(String label, String value, Color accent) {
        JPanel p = UITheme.card(new BorderLayout(0, 4));
        p.setBorder(new EmptyBorder(12, 12, 12, 12));
        p.add(UITheme.label(label, UITheme.FONT_SMALL, UITheme.TEXT_MUTED), BorderLayout.NORTH);
        p.add(UITheme.label(value, UITheme.FONT_SUBHEAD, accent), BorderLayout.CENTER);
        return p;
    }

    private JPanel mealCard(Meal meal) {
        JPanel card = UITheme.card(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.setMaximumSize(new Dimension(9999, 160));
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(UITheme.label(meal.getMealIcon() + "  " + meal.getMealType(), UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        headerRow.add(UITheme.label(meal.getCalories() + " kcal", UITheme.FONT_SUBHEAD, UITheme.ACCENT_AMBER), BorderLayout.EAST);
        card.add(headerRow, BorderLayout.NORTH);
        JTextArea foodTxt = new JTextArea(meal.getFoods() != null ? meal.getFoods() : "");
        foodTxt.setFont(UITheme.FONT_BODY);
        foodTxt.setForeground(UITheme.TEXT_SECONDARY);
        foodTxt.setOpaque(false);
        foodTxt.setWrapStyleWord(true);
        foodTxt.setLineWrap(true);
        foodTxt.setEditable(false);
        card.add(foodTxt, BorderLayout.CENTER);
        return card;
    }
}
