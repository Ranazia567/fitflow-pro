package com.sms.ui;

import com.sms.db.SettingsDAO;
import com.sms.util.AppConstants;
import com.sms.util.PasswordHasher;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;
import com.sms.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SettingsPanel extends JPanel {

    private final SettingsDAO dao = new SettingsDAO();
    private JTextField tfGymName, tfUsername, tfCurrency;
    private JPasswordField pfPassword, pfConfirm;
    private JCheckBox chkMembersEditMeasurements;
    private JLabel lblStatus;

    public SettingsPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        content.add(makeTitle("Settings"));
        content.add(Box.createVerticalStrut(24));

        // ── Gym Info ─────────────────────────────────────────────────────────
        content.add(section("🏋️ Gym Information"));
        content.add(Box.createVerticalStrut(12));
        JPanel gymCard = UITheme.card(new GridLayout(2, 2, 16, 12));
        gymCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        gymCard.setMaximumSize(new Dimension(9999, 110));

        tfGymName = UITheme.styledTextField("");
        tfCurrency = UITheme.styledTextField("");

        gymCard.add(UITheme.label("Gym Name:", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        gymCard.add(tfGymName);
        gymCard.add(UITheme.label("Currency Symbol:", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        gymCard.add(tfCurrency);
        content.add(gymCard);
        content.add(Box.createVerticalStrut(20));

        // ── Admin Credentials ─────────────────────────────────────────────────
        content.add(section("🔐 Admin Credentials"));
        content.add(Box.createVerticalStrut(12));
        JPanel credCard = UITheme.card(new GridLayout(3, 2, 16, 12));
        credCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        credCard.setMaximumSize(new Dimension(9999, 150));

        tfUsername = UITheme.styledTextField("");
        pfPassword = UITheme.styledPasswordField("");
        pfConfirm  = UITheme.styledPasswordField("");

        credCard.add(UITheme.label("Admin Username:", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        credCard.add(tfUsername);
        credCard.add(UITheme.label("New Password:", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        credCard.add(pfPassword);
        credCard.add(UITheme.label("Confirm Password:", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        credCard.add(pfConfirm);
        content.add(credCard);
        content.add(Box.createVerticalStrut(20));

        // ── Progress Settings ─────────────────────────────────────────────────
        content.add(section("📈 Progress Settings"));
        content.add(Box.createVerticalStrut(12));
        JPanel progressCard = UITheme.card(new BorderLayout());
        progressCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        progressCard.setMaximumSize(new Dimension(9999, 60));
        chkMembersEditMeasurements = new JCheckBox("Allow members to edit official measurements");
        chkMembersEditMeasurements.setFont(UITheme.FONT_BODY);
        chkMembersEditMeasurements.setOpaque(false);
        chkMembersEditMeasurements.setForeground(UITheme.TEXT_PRIMARY);
        progressCard.add(chkMembersEditMeasurements, BorderLayout.CENTER);
        content.add(progressCard);
        content.add(Box.createVerticalStrut(24));

        // ── Save Button ───────────────────────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(9999, 50));

        JButton btnSave = UITheme.gradientButton("💾  Save Settings", UITheme.GRAD_START, UITheme.GRAD_END);
        btnSave.setPreferredSize(new Dimension(180, 44));
        btnSave.addActionListener(e -> saveSettings());
        btnRow.add(btnSave);

        lblStatus = UITheme.label("", UITheme.FONT_BODY, UITheme.ACCENT_GREEN);
        lblStatus.setBorder(new EmptyBorder(0, 16, 0, 0));
        btnRow.add(lblStatus);
        content.add(btnRow);
        content.add(Box.createVerticalStrut(30));

        // ── App Info ──────────────────────────────────────────────────────────
        content.add(section("ℹ️ Application Info"));
        content.add(Box.createVerticalStrut(12));
        JPanel infoCard = UITheme.card(new GridLayout(3, 2, 8, 8));
        infoCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        infoCard.setMaximumSize(new Dimension(9999, 120));
        infoCard.add(UITheme.label("Application:",  UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        infoCard.add(UITheme.label("FitFlow Pro Gym Management System", UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        infoCard.add(UITheme.label("Version:",      UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        infoCard.add(UITheme.label("4.0.0",         UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        infoCard.add(UITheme.label("Database:",     UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        infoCard.add(UITheme.label("SQLite / fitflow.db", UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        content.add(infoCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.CENTER);

        loadSettings();
    }

    private void loadSettings() {
        tfGymName.setText(dao.get("gym_name",        "FitFlow Pro Gym"));
        tfUsername.setText(dao.get("admin_username",  "admin"));
        tfCurrency.setText(dao.get("currency",        "USD"));
        chkMembersEditMeasurements.setSelected(
                "true".equalsIgnoreCase(dao.get(AppConstants.KEY_MEMBERS_CAN_EDIT_MEASUREMENTS, "false")));
        pfPassword.setText("");
        pfConfirm.setText("");
    }

    public void refresh() {
        loadSettings();
    }

    private void saveSettings() {
        String pass    = new String(pfPassword.getPassword()).trim();
        String confirm = new String(pfConfirm.getPassword()).trim();

        if (!pass.isEmpty() && !pass.equals(confirm)) {
            lblStatus.setForeground(UITheme.ACCENT_RED);
            lblStatus.setText("❌ Passwords do not match!");
            return;
        }

        String passwordError = Validator.validatePassword(pass, false);
        if (passwordError != null) {
            lblStatus.setForeground(UITheme.ACCENT_RED);
            lblStatus.setText("❌ " + passwordError);
            return;
        }

        if (tfUsername.getText().isBlank()) {
            lblStatus.setForeground(UITheme.ACCENT_RED);
            lblStatus.setText("❌ Admin username is required.");
            return;
        }

        dao.set("gym_name",        tfGymName.getText().trim());
        dao.set("admin_username",  tfUsername.getText().trim());
        dao.set("currency",        tfCurrency.getText().trim());
        dao.set(AppConstants.KEY_MEMBERS_CAN_EDIT_MEASUREMENTS,
                chkMembersEditMeasurements.isSelected() ? "true" : "false");
        if (!pass.isEmpty()) dao.set("admin_password", PasswordHasher.hash(pass));

        lblStatus.setForeground(UITheme.ACCENT_GREEN);
        lblStatus.setText("✅ Settings saved!");
        new Timer(3000, e -> lblStatus.setText("")).start();
    }

    private JLabel makeTitle(String text) {
        JLabel lbl = UITheme.label(text, UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JLabel section(String text) {
        JLabel lbl = UITheme.label(text, UITheme.FONT_SUBHEAD, UITheme.ACCENT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }
}
