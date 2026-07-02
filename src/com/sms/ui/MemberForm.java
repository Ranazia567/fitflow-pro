package com.sms.ui;

import com.sms.db.MemberDAO;
import com.sms.model.Member;
import com.sms.util.PasswordHasher;
import com.sms.util.UITheme;
import com.sms.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MemberForm extends JDialog {

    private final MemberDAO dao = new MemberDAO();
    private final Member existing;
    private boolean saved = false;

    private JTextField tfUsername, tfName, tfEmail, tfPhone, tfAge, tfHeight, tfWeight, tfGoalWeight, tfBmi, tfBodyFat, tfJoinDate, tfExpiryDate;
    private JPasswordField tfPassword;
    private JComboBox<String> cbGender, cbPlan, cbStatus;
    private JLabel lblError;
    private Point initialClick;

    public MemberForm(Frame parent, Member existing) {
        super(parent, true);
        this.existing = existing;
        setUndecorated(true);
        setBackground(new Color(0,0,0,0));
        
        buildUI();
        if (existing != null) populateFields();
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0,40));
                g2.fillRoundRect(10, 10, getWidth()-20, getHeight()-20, 30, 30);
                g2.setColor(UITheme.BG_DARK);
                g2.fillRoundRect(6, 6, getWidth()-12, getHeight()-12, 30, 30);
                g2.setColor(UITheme.GLASS_BORDER);
                g2.drawRoundRect(6, 6, getWidth()-13, getHeight()-13, 30, 30);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(10,10,10,10));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(10, 16, 10, 16));
        header.add(UITheme.label(existing == null ? "Add Member" : "Edit Member", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        
        JButton closeBtn = UITheme.glassButton("✕", UITheme.TEXT_PRIMARY);
        closeBtn.setPreferredSize(new Dimension(30, 30));
        closeBtn.addActionListener(e -> dispose());
        header.add(closeBtn, BorderLayout.EAST);
        
        root.add(header, BorderLayout.NORTH);

        // Dragging
        header.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { initialClick = e.getPoint(); }
        });
        header.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                int thisX = getLocation().x;
                int thisY = getLocation().y;
                int xMoved = e.getX() - initialClick.x;
                int yMoved = e.getY() - initialClick.y;
                setLocation(thisX + xMoved, thisY + yMoved);
            }
        });

        // Form
        JPanel form = new JPanel(new GridLayout(16, 2, 8, 4));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(10, 20, 10, 20));

        tfUsername = UITheme.styledTextField(null);
        tfPassword = UITheme.styledPasswordField(existing == null ? "Password" : "Leave blank to keep");
        tfName = UITheme.styledTextField("Full Name");
        tfEmail = UITheme.styledTextField("Email");
        tfPhone = UITheme.styledTextField("Phone");
        tfAge = UITheme.styledTextField("Age");
        tfHeight = UITheme.styledTextField("Height (cm)");
        tfWeight = UITheme.styledTextField("Weight (kg)");
        tfGoalWeight = UITheme.styledTextField("Goal Weight");
        tfBmi = UITheme.styledTextField("BMI");
        tfBodyFat = UITheme.styledTextField("Body Fat %");
        tfJoinDate = UITheme.styledTextField("YYYY-MM-DD");
        tfExpiryDate = UITheme.styledTextField("YYYY-MM-DD");
        
        cbGender = UITheme.styledCombo("Male", "Female", "Other");
        cbPlan = UITheme.styledCombo("Basic", "Premium", "VIP", "Annual");
        cbStatus = UITheme.styledCombo("Active", "Inactive");

        addRow(form, "Username *", tfUsername);
        addRow(form, "Password *", tfPassword);
        addRow(form, "Full Name *", tfName);
        addRow(form, "Email *", tfEmail);
        addRow(form, "Phone", tfPhone);
        addRow(form, "Age", tfAge);
        addRow(form, "Gender", cbGender);
        addRow(form, "Height (cm)", tfHeight);
        addRow(form, "Weight (kg)", tfWeight);
        addRow(form, "Goal Weight", tfGoalWeight);
        addRow(form, "BMI", tfBmi);
        addRow(form, "Body Fat %", tfBodyFat);
        addRow(form, "Plan", cbPlan);
        addRow(form, "Join Date", tfJoinDate);
        addRow(form, "Expiry Date", tfExpiryDate);
        addRow(form, "Status", cbStatus);

        root.add(form, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 20, 20, 20));

        lblError = UITheme.label("", UITheme.FONT_SMALL, UITheme.ACCENT_RED);
        footer.add(lblError, BorderLayout.NORTH);

        JButton saveBtn = UITheme.gradientButton("Save", UITheme.GRAD_START, UITheme.GRAD_END);
        saveBtn.setPreferredSize(new Dimension(100, 40));
        saveBtn.addActionListener(e -> save());
        footer.add(saveBtn, BorderLayout.EAST);
        
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        setPreferredSize(new Dimension(380, 850));
        
        if (existing == null) {
            LocalDate today = LocalDate.now();
            tfJoinDate.setText(today.format(DateTimeFormatter.ISO_LOCAL_DATE));
            tfExpiryDate.setText(today.plusMonths(1).format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
    }

    private void addRow(JPanel p, String lbl, JComponent c) {
        p.add(UITheme.label(lbl, UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        p.add(c);
    }

    private void populateFields() {
        tfUsername.setText(existing.getUsername());
        tfPassword.setText("");
        tfName.setText(existing.getFullName());
        tfEmail.setText(existing.getEmail());
        tfPhone.setText(existing.getPhone());
        tfAge.setText(String.valueOf(existing.getAge()));
        cbGender.setSelectedItem(existing.getGender());
        tfHeight.setText(String.valueOf(existing.getHeight()));
        tfWeight.setText(String.valueOf(existing.getCurrentWeight()));
        tfGoalWeight.setText(String.valueOf(existing.getGoalWeight()));
        tfBmi.setText(String.valueOf(existing.getBmi()));
        tfBodyFat.setText(String.valueOf(existing.getBodyFat()));
        cbPlan.setSelectedItem(existing.getMembershipPlan());
        tfJoinDate.setText(existing.getJoiningDate());
        tfExpiryDate.setText(existing.getExpiryDate());
        cbStatus.setSelectedItem(existing.getStatus());
    }

    private void save() {
        String username = tfUsername.getText().trim();
        String password = new String(tfPassword.getPassword());
        String fullName = tfName.getText().trim();
        String email = tfEmail.getText().trim();

        String err = firstError(
            Validator.validateUsername(username),
            Validator.validateFullName(fullName),
            Validator.validateEmail(email),
            Validator.validatePhone(tfPhone.getText().trim()),
            Validator.validatePassword(password, existing == null),
            Validator.validateDate(tfJoinDate.getText().trim(), "Join date", false),
            Validator.validateDate(tfExpiryDate.getText().trim(), "Expiry date", true),
            Validator.validatePositiveDouble(tfHeight.getText(), "Height", false),
            Validator.validatePositiveDouble(tfWeight.getText(), "Weight", false)
        );
        if (err != null) {
            lblError.setText(err);
            return;
        }

        try {
            double height = parseD(tfHeight.getText());
            double weight = parseD(tfWeight.getText());
            double bmi = parseD(tfBmi.getText());
            if (bmi <= 0 && height > 0 && weight > 0) {
                bmi = Validator.calculateBmi(height, weight);
            }

            Member m = new Member(
                username, password,
                fullName, email, tfPhone.getText().trim(),
                parseI(tfAge.getText()), cbGender.getSelectedItem().toString(),
                height, weight,
                parseD(tfGoalWeight.getText()), bmi,
                parseD(tfBodyFat.getText()), cbPlan.getSelectedItem().toString(),
                tfJoinDate.getText().trim(), tfExpiryDate.getText().trim(),
                cbStatus.getSelectedItem().toString()
            );
            m.setStatus(m.getCalculatedStatus());

            if (existing == null) {
                if (dao.addMember(m)) { saved = true; dispose(); }
                else lblError.setText("Could not add member. Username may already exist.");
            } else {
                m.setId(existing.getId());
                m.setWorkoutPlanId(existing.getWorkoutPlanId());
                m.setNutritionPlanId(existing.getNutritionPlanId());
                if (password.isBlank()) {
                    m.setPassword(existing.getPassword());
                } else {
                    m.setPassword(PasswordHasher.hash(password));
                }
                if (dao.updateMember(m)) { saved = true; dispose(); }
                else lblError.setText("Could not update member.");
            }
        } catch (Exception ex) {
            lblError.setText("Error saving: " + ex.getMessage());
        }
    }

    private String firstError(String... errors) {
        for (String e : errors) if (e != null) return e;
        return null;
    }
    
    private int parseI(String s) { return s.isEmpty() ? 0 : Integer.parseInt(s); }
    private double parseD(String s) { return s.isEmpty() ? 0 : Double.parseDouble(s); }

    public boolean isSaved() { return saved; }
}
