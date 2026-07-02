package com.sms.ui;

import com.sms.db.MembershipDAO;
import com.sms.model.MembershipPlan;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;
import com.sms.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

/** Add / edit membership plan dialog. */
public class MembershipForm extends JDialog {

    private final MembershipDAO dao = new MembershipDAO();
    private final MembershipPlan existing;
    private boolean saved = false;
    private Point initialClick;

    private JTextField tfName, tfPrice, tfDuration, tfBenefits;
    private JComboBox<String> cbStatus;
    private JLabel lblError;

    public MembershipForm(Frame parent, MembershipPlan existing) {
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
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRoundRect(10, 10, getWidth() - 20, getHeight() - 20, 30, 30);
                g2.setColor(UITheme.BG_DARK);
                g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 30, 30);
                g2.setColor(UITheme.GLASS_BORDER);
                g2.drawRoundRect(6, 6, getWidth() - 13, getHeight() - 13, 30, 30);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
        header.add(UITheme.label(existing == null ? "Add Membership Plan" : "Edit Membership Plan",
                UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        JButton closeBtn = UITheme.glassButton("✕", UITheme.TEXT_PRIMARY);
        closeBtn.setPreferredSize(new Dimension(30, 30));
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
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(10, 20, 10, 20));

        tfName = UITheme.styledTextField("Plan name");
        tfPrice = UITheme.styledTextField("Price");
        tfDuration = UITheme.styledTextField("Months");
        tfBenefits = UITheme.styledTextField("Benefits (comma separated)");
        cbStatus = UITheme.styledCombo(AppConstants.STATUS_ACTIVE, "Inactive");

        addRow(form, "Plan Name *", tfName);
        addRow(form, "Price (USD) *", tfPrice);
        addRow(form, "Duration (months) *", tfDuration);
        addRow(form, "Benefits", tfBenefits);
        addRow(form, "Status", cbStatus);
        root.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 20, 20, 20));
        lblError = UITheme.label("", UITheme.FONT_SMALL, UITheme.ACCENT_RED);
        footer.add(lblError, BorderLayout.NORTH);
        JButton saveBtn = UITheme.gradientButton("Save Plan", UITheme.GRAD_START, UITheme.GRAD_END);
        saveBtn.setPreferredSize(new Dimension(120, 40));
        saveBtn.addActionListener(e -> save());
        footer.add(saveBtn, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setPreferredSize(new Dimension(460, 380));
    }

    private void addRow(JPanel form, String label, Component field) {
        form.add(UITheme.label(label, UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        form.add(field);
    }

    private void populate() {
        tfName.setText(existing.getName());
        tfPrice.setText(String.valueOf(existing.getPrice()));
        tfDuration.setText(String.valueOf(existing.getDurationMonths()));
        tfBenefits.setText(existing.getBenefits() != null ? existing.getBenefits() : "");
        cbStatus.setSelectedItem(existing.getStatus() != null ? existing.getStatus() : AppConstants.STATUS_ACTIVE);
    }

    private void save() {
        String err = Validator.firstError(
                Validator.validateFullName(tfName.getText().trim().isEmpty() ? null : tfName.getText()),
                Validator.validatePositiveDouble(tfPrice.getText(), "Price", true),
                Validator.validatePositiveInt(tfDuration.getText(), "Duration", true)
        );
        if (err != null) {
            lblError.setText(err);
            return;
        }

        double price = Double.parseDouble(tfPrice.getText().trim());
        int months = Integer.parseInt(tfDuration.getText().trim());
        if (months < 1 || months > 60) {
            lblError.setText("Duration must be between 1 and 60 months.");
            return;
        }

        MembershipPlan plan = existing != null ? existing : new MembershipPlan();
        plan.setName(tfName.getText().trim());
        plan.setPrice(price);
        plan.setDurationMonths(months);
        plan.setBenefits(tfBenefits.getText().trim());
        plan.setStatus((String) cbStatus.getSelectedItem());

        try {
            boolean ok = existing == null ? dao.addMembershipPlan(plan) : dao.updateMembershipPlan(plan);
            if (ok) {
                saved = true;
                dispose();
            } else {
                lblError.setText("Save failed. Please try again.");
            }
        } catch (SQLException ex) {
            lblError.setText(ex.getMessage() != null ? ex.getMessage() : "Database error.");
        }
    }

    public boolean isSaved() { return saved; }
}
