package com.sms.ui;

import com.sms.db.QuoteDAO;
import com.sms.model.Quote;
import com.sms.ui.icons.AppIcons;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminMotivationPanel extends JPanel {

    private static final String[] CATEGORIES = {
            "Daily Motivation", "Fitness Quote", "Healthy Habit", "Workout Tip", "Nutrition Tip"
    };

    private final QuoteDAO dao = new QuoteDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JComboBox<String> cbFilter;
    private JLabel lblPreview, lblCategory;

    public AdminMotivationPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        top.add(UITheme.label("Motivation Center", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        top.add(Box.createVerticalStrut(4));
        top.add(UITheme.label("Manage inspirational content for members", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
        top.add(Box.createVerticalStrut(16));

        JPanel previewCard = UITheme.card(new BorderLayout(0, 8));
        previewCard.setBorder(new EmptyBorder(20, 24, 20, 24));
        previewCard.setMaximumSize(new Dimension(9999, 120));
        lblCategory = UITheme.label("Daily Motivation", UITheme.FONT_SMALL, UITheme.ACCENT_PRIMARY);
        lblPreview = UITheme.label("Loading...", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        previewCard.add(lblCategory, BorderLayout.NORTH);
        previewCard.add(lblPreview, BorderLayout.CENTER);
        top.add(previewCard);
        top.add(Box.createVerticalStrut(12));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        cbFilter = new JComboBox<>();
        cbFilter.setFont(UITheme.FONT_BODY);
        cbFilter.addItem("All");
        for (String c : CATEGORIES) cbFilter.addItem(c);
        cbFilter.addActionListener(e -> refresh());
        toolbar.add(UITheme.label("Category:", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        toolbar.add(cbFilter);
        JButton btnAdd = UITheme.gradientButton(AppIcons.with(AppIcons.ADD, "Add Quote"), UITheme.GRAD_START, UITheme.GRAD_END);
        btnAdd.addActionListener(e -> editQuote(null));
        JButton btnEdit = UITheme.glassButton(AppIcons.with(AppIcons.EDIT, "Edit"), UITheme.TEXT_PRIMARY);
        btnEdit.addActionListener(e -> editSelected());
        JButton btnDelete = UITheme.glassButton(AppIcons.with(AppIcons.DELETE, "Delete"), UITheme.ACCENT_RED);
        btnDelete.addActionListener(e -> deleteSelected());
        toolbar.add(btnAdd);
        toolbar.add(btnEdit);
        toolbar.add(btnDelete);
        top.add(toolbar);

        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Category", "Quote"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(40);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        String cat = (String) cbFilter.getSelectedItem();
        AsyncLoader.run(this, () -> dao.getAll("All".equals(cat) ? null : cat), quotes -> {
            tableModel.setRowCount(0);
            for (Quote q : quotes) {
                String text = q.getText().length() > 80 ? q.getText().substring(0, 77) + "..." : q.getText();
                tableModel.addRow(new Object[]{q.getId(), q.getCategory(), text});
            }
            if (!quotes.isEmpty()) {
                lblCategory.setText(quotes.get(0).getCategory());
                lblPreview.setText("<html><i>" + quotes.get(0).getText() + "</i></html>");
            }
        });
    }

    private void editQuote(Quote existing) {
        JTextArea ta = new JTextArea(existing != null ? existing.getText() : "", 4, 40);
        ta.setFont(UITheme.FONT_BODY);
        ta.setLineWrap(true);
        JComboBox<String> cbCat = new JComboBox<>(CATEGORIES);
        if (existing != null) cbCat.setSelectedItem(existing.getCategory());
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 8));
        panel.add(new JScrollPane(ta));
        panel.add(cbCat);
        if (JOptionPane.showConfirmDialog(this, panel, existing == null ? "Add Quote" : "Edit Quote",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION || ta.getText().isBlank()) return;
        Quote q = existing != null ? existing : new Quote();
        q.setText(ta.getText().trim());
        q.setCategory((String) cbCat.getSelectedItem());
        q.setStatus("Active");
        AsyncLoader.run(this, () -> existing == null ? dao.create(q) : dao.update(q), r -> refresh());
    }

    private Quote getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        try {
            return dao.findById((int) tableModel.getValueAt(row, 0));
        } catch (Exception e) {
            return null;
        }
    }

    private void editSelected() {
        Quote q = getSelected();
        if (q == null) { JOptionPane.showMessageDialog(this, "Select a quote to edit."); return; }
        editQuote(q);
    }

    private void deleteSelected() {
        Quote q = getSelected();
        if (q == null) { JOptionPane.showMessageDialog(this, "Select a quote to delete."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete this quote?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        AsyncLoader.run(this, () -> dao.delete(q.getId()), r -> refresh());
    }
}
