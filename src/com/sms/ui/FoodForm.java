package com.sms.ui;

import com.sms.db.FoodDAO;
import com.sms.model.FoodItem;
import com.sms.ui.icons.AppIcons;
import com.sms.util.AppConstants;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;
import com.sms.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

public class FoodForm extends JDialog {

    private final FoodDAO dao = new FoodDAO();
    private final FoodItem existing;
    private boolean saved = false;
    private Point initialClick;

    private JTextField tfName, tfCategory, tfCalories, tfProtein, tfCarbs, tfFat, tfFiber, tfSugar, tfServing;
    private JComboBox<String> cbGoal, cbMealType;
    private JLabel lblError;

    public FoodForm(Frame parent, FoodItem existing) {
        super(parent, true);
        this.existing = existing;
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        buildUI();
        if (existing != null) populate();
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel root = dialogRoot();
        JPanel header = dialogHeader(existing == null ? "Add Halal Food" : "Edit Halal Food");
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(10, 20, 10, 20));

        tfName = UITheme.styledTextField("Food name");
        tfCategory = UITheme.styledTextField("Category");
        tfCalories = UITheme.styledTextField("kcal");
        tfProtein = UITheme.styledTextField("g");
        tfCarbs = UITheme.styledTextField("g");
        tfFat = UITheme.styledTextField("g");
        tfFiber = UITheme.styledTextField("g");
        tfSugar = UITheme.styledTextField("g");
        tfServing = UITheme.styledTextField("e.g. 100g");
        cbGoal = UITheme.styledCombo(AppConstants.GOAL_WEIGHT_LOSS, AppConstants.GOAL_WEIGHT_GAIN,
                AppConstants.GOAL_MUSCLE_GAIN, AppConstants.GOAL_MAINTENANCE);
        cbMealType = UITheme.styledCombo("Breakfast", "Lunch", "Dinner", "Snack", "Pre Workout", "Post Workout");

        addRow(form, "Name *", tfName);
        addRow(form, "Category *", tfCategory);
        addRow(form, "Calories *", tfCalories);
        addRow(form, "Protein (g)", tfProtein);
        addRow(form, "Carbs (g)", tfCarbs);
        addRow(form, "Healthy Fat (g)", tfFat);
        addRow(form, "Fiber (g)", tfFiber);
        addRow(form, "Sugar (g)", tfSugar);
        addRow(form, "Serving Size", tfServing);
        addRow(form, "Suitable Goal", cbGoal);
        addRow(form, "Meal Type", cbMealType);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        root.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 20, 20, 20));
        lblError = UITheme.label("", UITheme.FONT_SMALL, UITheme.ACCENT_RED);
        footer.add(lblError, BorderLayout.NORTH);
        JButton saveBtn = UITheme.gradientButton(AppIcons.with(AppIcons.SAVE, "Save"), UITheme.GRAD_START, UITheme.GRAD_END);
        saveBtn.addActionListener(e -> save());
        footer.add(saveBtn, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setPreferredSize(new Dimension(480, 520));
    }

    private JPanel dialogRoot() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRoundRect(10, 10, getWidth() - 20, getHeight() - 20, 30, 30);
                g2.setColor(UITheme.BG_DARK);
                g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 30, 30);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        return root;
    }

    private JPanel dialogHeader(String title) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
        header.add(UITheme.label(title, UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        JButton closeBtn = UITheme.glassButton(AppIcons.CLOSE, UITheme.TEXT_PRIMARY);
        closeBtn.addActionListener(e -> dispose());
        header.add(closeBtn, BorderLayout.EAST);
        header.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { initialClick = e.getPoint(); }
        });
        header.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                setLocation(getLocation().x + e.getX() - initialClick.x, getLocation().y + e.getY() - initialClick.y);
            }
        });
        return header;
    }

    private void addRow(JPanel form, String label, Component field) {
        form.add(UITheme.label(label, UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        form.add(field);
    }

    private void populate() {
        tfName.setText(existing.getName());
        tfCategory.setText(existing.getCategory());
        tfCalories.setText(String.valueOf(existing.getCalories()));
        tfProtein.setText(String.valueOf(existing.getProtein()));
        tfCarbs.setText(String.valueOf(existing.getCarbs()));
        tfFat.setText(String.valueOf(existing.getFat()));
        tfFiber.setText(String.valueOf(existing.getFiber()));
        tfSugar.setText(String.valueOf(existing.getSugar()));
        tfServing.setText(existing.getServingSize());
        if (existing.getSuitableGoal() != null) cbGoal.setSelectedItem(existing.getSuitableGoal().split(",")[0].trim());
        if (existing.getMealType() != null) cbMealType.setSelectedItem(existing.getMealType().split(",")[0].trim());
    }

    private void save() {
        String err = Validator.firstError(
                Validator.validateFullName(tfName.getText().trim().isEmpty() ? null : tfName.getText()),
                tfCategory.getText().isBlank() ? "Category is required." : null,
                Validator.validatePositiveInt(tfCalories.getText(), "Calories", true)
        );
        if (err != null) { lblError.setText(err); return; }

        FoodItem f = existing != null ? existing : new FoodItem();
        f.setName(tfName.getText().trim());
        f.setCategory(tfCategory.getText().trim());
        f.setCalories(Integer.parseInt(tfCalories.getText().trim()));
        f.setProtein(parseD(tfProtein.getText()));
        f.setCarbs(parseD(tfCarbs.getText()));
        f.setFat(parseD(tfFat.getText()));
        f.setFiber(parseD(tfFiber.getText()));
        f.setSugar(parseD(tfSugar.getText()));
        f.setServingSize(tfServing.getText().trim().isEmpty() ? "100g" : tfServing.getText().trim());
        f.setSuitableGoal((String) cbGoal.getSelectedItem());
        f.setMealType((String) cbMealType.getSelectedItem());

        try {
            boolean ok = existing == null ? dao.create(f) : dao.update(f);
            if (ok) { saved = true; dispose(); }
            else lblError.setText("Save failed.");
        } catch (SQLException ex) {
            lblError.setText(ex.getMessage() != null ? ex.getMessage() : "Database error.");
        }
    }

    private double parseD(String s) {
        if (s == null || s.isBlank()) return 0;
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return 0; }
    }

    public boolean isSaved() { return saved; }
}
