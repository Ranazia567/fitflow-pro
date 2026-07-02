package com.sms.ui;

import com.sms.db.FoodDAO;
import com.sms.model.FoodItem;
import com.sms.ui.icons.AppIcons;
import com.sms.util.AppConstants;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

/** Halal food database — admin CRUD or member read-only browse. */
public class NutritionCenterPanel extends JPanel {

    private final FoodDAO dao = new FoodDAO();
    private final boolean adminMode;

    private JTextField tfSearch;
    private JComboBox<String> cbCategory, cbGoal, cbMeal;
    private JSpinner spMaxCal;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel lblCount;

    public NutritionCenterPanel() { this(true); }

    public NutritionCenterPanel(boolean adminMode) {
        this.adminMode = adminMode;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 12, 0));
        header.add(UITheme.label("Nutrition Center", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        header.add(UITheme.label("Professional Halal Food Database  •  " + (adminMode ? "Admin" : "View Only"),
                UITheme.FONT_BODY, UITheme.ACCENT_GREEN), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);

        tfSearch = UITheme.styledTextField("Search food name...");
        tfSearch.setPreferredSize(new Dimension(180, 38));
        cbCategory = new JComboBox<>(new String[]{"All"});
        cbCategory.setFont(UITheme.FONT_BODY);
        cbGoal = UITheme.styledCombo("All", AppConstants.GOAL_WEIGHT_LOSS, AppConstants.GOAL_WEIGHT_GAIN,
                AppConstants.GOAL_MUSCLE_GAIN, AppConstants.GOAL_MAINTENANCE);
        cbMeal = UITheme.styledCombo("All", "Breakfast", "Lunch", "Dinner", "Snack", "Pre Workout", "Post Workout");
        spMaxCal = new JSpinner(new SpinnerNumberModel(0, 0, 2000, 50));
        spMaxCal.setFont(UITheme.FONT_BODY);

        toolbar.add(tfSearch);
        toolbar.add(UITheme.label("Category", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        toolbar.add(cbCategory);
        toolbar.add(UITheme.label("Goal", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        toolbar.add(cbGoal);
        toolbar.add(UITheme.label("Meal", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        toolbar.add(cbMeal);
        toolbar.add(UITheme.label("Max Cal", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        toolbar.add(spMaxCal);

        JButton btnFilter = UITheme.glassButton(AppIcons.with(AppIcons.FILTER, "Filter"), UITheme.TEXT_PRIMARY);
        btnFilter.addActionListener(e -> refresh());
        toolbar.add(btnFilter);

        if (adminMode) {
            JButton btnAdd = UITheme.gradientButton(AppIcons.with(AppIcons.ADD, "Add Food"), UITheme.GRAD_START, UITheme.GRAD_END);
            btnAdd.addActionListener(e -> openForm(null));
            JButton btnEdit = UITheme.glassButton(AppIcons.with(AppIcons.EDIT, "Edit"), UITheme.TEXT_PRIMARY);
            btnEdit.addActionListener(e -> editSelected());
            JButton btnDelete = UITheme.glassButton(AppIcons.with(AppIcons.DELETE, "Delete"), UITheme.ACCENT_RED);
            btnDelete.addActionListener(e -> deleteSelected());
            toolbar.add(btnAdd);
            toolbar.add(btnEdit);
            toolbar.add(btnDelete);
        }

        JButton btnRefresh = UITheme.glassButton(AppIcons.with(AppIcons.REFRESH, "Refresh"), UITheme.TEXT_PRIMARY);
        btnRefresh.addActionListener(e -> refresh());
        toolbar.add(btnRefresh);
        add(toolbar, BorderLayout.NORTH);

        lblCount = UITheme.label("", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        lblCount.setBorder(new EmptyBorder(8, 0, 8, 0));

        String[] cols = adminMode
                ? new String[]{"ID", "Name", "Category", "Cal", "Protein", "Carbs", "Fat", "Fiber", "Serving", "Goal", "Meal"}
                : new String[]{"Name", "Category", "Cal", "Protein", "Carbs", "Fat", "Fiber", "Serving", "Goal"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        if (adminMode) table.getColumnModel().getColumn(0).setMaxWidth(40);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(lblCount, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        tfSearch.addActionListener(e -> refresh());
        loadCategories();
        refresh();
    }

    private void loadCategories() {
        AsyncLoader.run(this, dao::getCategories, cats -> {
            cbCategory.removeAllItems();
            cbCategory.addItem("All");
            for (String c : cats) cbCategory.addItem(c);
        });
    }

    public void refresh() {
        String search = tfSearch.getText().trim();
        String cat = (String) cbCategory.getSelectedItem();
        String goal = (String) cbGoal.getSelectedItem();
        String meal = (String) cbMeal.getSelectedItem();
        int maxCal = (Integer) spMaxCal.getValue();

        AsyncLoader.run(this, () -> dao.search(
                search.isEmpty() ? null : search,
                cat, goal, meal,
                maxCal > 0 ? maxCal : null,
                null
        ), this::populateTable);
    }

    private void populateTable(List<FoodItem> foods) {
        tableModel.setRowCount(0);
        for (FoodItem f : foods) {
            if (adminMode) {
                tableModel.addRow(new Object[]{
                        f.getId(), f.getName(), f.getCategory(), f.getCalories(),
                        fmt(f.getProtein()), fmt(f.getCarbs()), fmt(f.getFat()), fmt(f.getFiber()),
                        f.getServingSize(), f.getSuitableGoal(), f.getMealType()
                });
            } else {
                tableModel.addRow(new Object[]{
                        f.getName(), f.getCategory(), f.getCalories(),
                        fmt(f.getProtein()), fmt(f.getCarbs()), fmt(f.getFat()), fmt(f.getFiber()),
                        f.getServingSize(), f.getSuitableGoal()
                });
            }
        }
        lblCount.setText(foods.size() + " halal foods found");
    }

    private void openForm(FoodItem item) {
        FoodForm form = new FoodForm((Frame) SwingUtilities.getWindowAncestor(this), item);
        form.setVisible(true);
        if (form.isSaved()) { loadCategories(); refresh(); }
    }

    private void editSelected() {
        FoodItem f = getSelected();
        if (f == null) { JOptionPane.showMessageDialog(this, "Select a food to edit."); return; }
        openForm(f);
    }

    private void deleteSelected() {
        FoodItem f = getSelected();
        if (f == null) { JOptionPane.showMessageDialog(this, "Select a food to delete."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete \"" + f.getName() + "\"?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        AsyncLoader.run(this, () -> dao.delete(f.getId()), ok -> { if (Boolean.TRUE.equals(ok)) refresh(); });
    }

    private FoodItem getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int idCol = adminMode ? 0 : -1;
        if (!adminMode) return null;
        try {
            return dao.findById((int) tableModel.getValueAt(row, idCol));
        } catch (Exception e) {
            AsyncLoader.showError(this, e instanceof Exception ex ? ex : new Exception(e));
            return null;
        }
    }

    private void styleTable(JTable t) {
        t.setFont(UITheme.FONT_BODY);
        t.setRowHeight(36);
        t.setSelectionBackground(UITheme.TABLE_SEL);
        t.setGridColor(new Color(240, 235, 225));
        t.setShowVerticalLines(false);
        JTableHeader h = t.getTableHeader();
        h.setFont(UITheme.FONT_SUBHEAD);
        h.setBackground(UITheme.TABLE_HEADER);
    }

    private String fmt(double v) { return String.format("%.1f", v); }
}
