package com.sms.ui;

import com.sms.db.MemberDAO;
import com.sms.model.Member;
import com.sms.model.Progress;
import com.sms.service.ProgressService;
import com.sms.util.UITheme;
import com.sms.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Admin dialog to add or edit a progress record. */
public class ProgressForm extends JDialog {

    private final ProgressService progressService = new ProgressService();
    private final MemberDAO memberDAO = new MemberDAO();
    private final Progress existing;
    private final Integer presetMemberId;
    private boolean saved = false;
    private Point initialClick;

    private JComboBox<Member> cbMember;
    private JTextField tfDate, tfWeight, tfTarget, tfBmi, tfBodyFat, tfMuscle;
    private JTextField tfChest, tfWaist, tfHips, tfLeftArm, tfRightArm, tfLeftLeg, tfRightLeg;
    private JTextField tfCalories;
    private JCheckBox chkWorkout;
    private JTextArea taTrainerNotes, taMemberNotes;
    private JLabel lblError;

    public ProgressForm(Frame parent, Progress existing, Integer presetMemberId) {
        super(parent, true);
        this.existing = existing;
        this.presetMemberId = presetMemberId;
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        buildUI();
        loadMembers();
        if (existing != null) populateFields();
        else if (presetMemberId != null) selectMember(presetMemberId);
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
        header.add(UITheme.label(existing == null ? "Add Progress Record" : "Edit Progress Record",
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

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(10, 20, 10, 20));

        cbMember = new JComboBox<>();
        cbMember.setFont(UITheme.FONT_BODY);
        cbMember.setRenderer((list, value, index, sel, focus) -> {
            JLabel lbl = new JLabel(value != null ? value.getFullName() : "");
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
            lbl.setOpaque(true);
            lbl.setBackground(sel ? UITheme.TABLE_SEL : Color.WHITE);
            return lbl;
        });
        cbMember.addActionListener(e -> prefillFromMember());

        tfDate = UITheme.styledTextField("YYYY-MM-DD");
        tfWeight = UITheme.styledTextField("kg");
        tfTarget = UITheme.styledTextField("kg");
        tfBmi = UITheme.styledTextField("auto");
        tfBodyFat = UITheme.styledTextField("%");
        tfMuscle = UITheme.styledTextField("kg");
        tfChest = UITheme.styledTextField("cm");
        tfWaist = UITheme.styledTextField("cm");
        tfHips = UITheme.styledTextField("cm");
        tfLeftArm = UITheme.styledTextField("cm");
        tfRightArm = UITheme.styledTextField("cm");
        tfLeftLeg = UITheme.styledTextField("cm");
        tfRightLeg = UITheme.styledTextField("cm");
        tfCalories = UITheme.styledTextField("kcal");
        chkWorkout = new JCheckBox("Workout completed today");
        chkWorkout.setFont(UITheme.FONT_BODY);
        chkWorkout.setOpaque(false);
        chkWorkout.setForeground(UITheme.TEXT_PRIMARY);

        taTrainerNotes = styledArea(3);
        taMemberNotes = styledArea(2);

        tfWeight.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) { autoCalcBmi(); }
        });

        addRow(form, "Member *", cbMember);
        addRow(form, "Record Date *", tfDate);
        addRow(form, "Current Weight *", tfWeight);
        addRow(form, "Target Weight", tfTarget);
        addRow(form, "BMI", tfBmi);
        addRow(form, "Body Fat %", tfBodyFat);
        addRow(form, "Muscle Mass", tfMuscle);
        addRow(form, "Chest", tfChest);
        addRow(form, "Waist", tfWaist);
        addRow(form, "Hips", tfHips);
        addRow(form, "Left Arm", tfLeftArm);
        addRow(form, "Right Arm", tfRightArm);
        addRow(form, "Left Leg", tfLeftLeg);
        addRow(form, "Right Leg", tfRightLeg);
        addRow(form, "Calories Burned", tfCalories);
        form.add(chkWorkout);
        form.add(new JLabel());
        addRow(form, "Trainer Notes", new JScrollPane(taTrainerNotes));
        addRow(form, "Member Notes", new JScrollPane(taMemberNotes));

        JScrollPane scroll = new JScrollPane(form);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        root.add(scroll, BorderLayout.CENTER);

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
        setPreferredSize(new Dimension(520, 680));

        if (existing == null) {
            tfDate.setText(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        }
    }

    private JTextArea styledArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setFont(UITheme.FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.GLASS_BORDER),
                new EmptyBorder(6, 8, 6, 8)));
        return area;
    }

    private void addRow(JPanel form, String label, Component field) {
        form.add(UITheme.label(label, UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        form.add(field);
    }

    private void loadMembers() {
        try {
            cbMember.removeAllItems();
            for (Member m : memberDAO.getAllMembers()) cbMember.addItem(m);
        } catch (SQLException ex) {
            lblError.setText("Failed to load members.");
        }
    }

    private void selectMember(int memberId) {
        for (int i = 0; i < cbMember.getItemCount(); i++) {
            if (cbMember.getItemAt(i).getId() == memberId) {
                cbMember.setSelectedIndex(i);
                break;
            }
        }
    }

    private void prefillFromMember() {
        Member m = (Member) cbMember.getSelectedItem();
        if (m == null || existing != null) return;
        if (m.getCurrentWeight() > 0) tfWeight.setText(String.valueOf(m.getCurrentWeight()));
        if (m.getGoalWeight() > 0) tfTarget.setText(String.valueOf(m.getGoalWeight()));
        if (m.getBmi() > 0) tfBmi.setText(String.valueOf(m.getBmi()));
        if (m.getBodyFat() > 0) tfBodyFat.setText(String.valueOf(m.getBodyFat()));
        autoCalcBmi();
    }

    private void autoCalcBmi() {
        Member m = (Member) cbMember.getSelectedItem();
        if (m == null || tfWeight.getText().isBlank()) return;
        try {
            double w = Double.parseDouble(tfWeight.getText().trim());
            double bmi = Validator.calculateBmi(m.getHeight(), w);
            if (bmi > 0) tfBmi.setText(String.valueOf(bmi));
        } catch (NumberFormatException ignored) {}
    }

    private void populateFields() {
        cbMember.setEnabled(false);
        selectMember(existing.getMemberId());
        tfDate.setText(existing.getRecordDate());
        if (existing.getCurrentWeight() > 0) tfWeight.setText(String.valueOf(existing.getCurrentWeight()));
        if (existing.getTargetWeight() > 0) tfTarget.setText(String.valueOf(existing.getTargetWeight()));
        if (existing.getBmi() > 0) tfBmi.setText(String.valueOf(existing.getBmi()));
        if (existing.getBodyFatPercentage() > 0) tfBodyFat.setText(String.valueOf(existing.getBodyFatPercentage()));
        if (existing.getMuscleMass() > 0) tfMuscle.setText(String.valueOf(existing.getMuscleMass()));
        setIfPositive(tfChest, existing.getChest());
        setIfPositive(tfWaist, existing.getWaist());
        setIfPositive(tfHips, existing.getHips());
        setIfPositive(tfLeftArm, existing.getLeftArm());
        setIfPositive(tfRightArm, existing.getRightArm());
        setIfPositive(tfLeftLeg, existing.getLeftLeg());
        setIfPositive(tfRightLeg, existing.getRightLeg());
        if (existing.getCaloriesBurned() > 0) tfCalories.setText(String.valueOf(existing.getCaloriesBurned()));
        chkWorkout.setSelected(existing.isWorkoutCompleted());
        taTrainerNotes.setText(existing.getTrainerNotes() != null ? existing.getTrainerNotes() : "");
        taMemberNotes.setText(existing.getMemberNotes() != null ? existing.getMemberNotes() : "");
    }

    private void setIfPositive(JTextField tf, double v) {
        if (v > 0) tf.setText(String.valueOf(v));
    }

    private void save() {
        String err = Validator.firstError(
                Validator.validateDate(tfDate.getText(), "Record date", true),
                Validator.validateWeight(tfWeight.getText(), true),
                Validator.validateWeight(tfTarget.getText(), false),
                Validator.validateBodyFat(tfBodyFat.getText()),
                Validator.validateMeasurement(tfChest.getText(), "Chest"),
                Validator.validateMeasurement(tfWaist.getText(), "Waist"),
                Validator.validateMeasurement(tfHips.getText(), "Hips"),
                Validator.validateMeasurement(tfLeftArm.getText(), "Left arm"),
                Validator.validateMeasurement(tfRightArm.getText(), "Right arm"),
                Validator.validateMeasurement(tfLeftLeg.getText(), "Left leg"),
                Validator.validateMeasurement(tfRightLeg.getText(), "Right leg")
        );
        if (err != null) {
            lblError.setText(err);
            return;
        }

        Member member = (Member) cbMember.getSelectedItem();
        if (member == null) {
            lblError.setText("Please select a member.");
            return;
        }

        Progress p = existing != null ? existing : new Progress();
        p.setMemberId(member.getId());
        p.setRecordDate(tfDate.getText().trim());
        p.setCurrentWeight(parseDouble(tfWeight.getText()));
        p.setTargetWeight(parseDouble(tfTarget.getText()));
        p.setBmi(parseDouble(tfBmi.getText()));
        p.setBodyFatPercentage(parseDouble(tfBodyFat.getText()));
        p.setMuscleMass(parseDouble(tfMuscle.getText()));
        p.setChest(parseDouble(tfChest.getText()));
        p.setWaist(parseDouble(tfWaist.getText()));
        p.setHips(parseDouble(tfHips.getText()));
        p.setLeftArm(parseDouble(tfLeftArm.getText()));
        p.setRightArm(parseDouble(tfRightArm.getText()));
        p.setLeftLeg(parseDouble(tfLeftLeg.getText()));
        p.setRightLeg(parseDouble(tfRightLeg.getText()));
        p.setCaloriesBurned(parseInt(tfCalories.getText()));
        p.setWorkoutCompleted(chkWorkout.isSelected());
        p.setTrainerNotes(taTrainerNotes.getText().trim());
        p.setMemberNotes(taMemberNotes.getText().trim());

        if (p.getBmi() <= 0 && member.getHeight() > 0 && p.getCurrentWeight() > 0) {
            p.setBmi(Validator.calculateBmi(member.getHeight(), p.getCurrentWeight()));
        }

        try {
            boolean ok = existing == null
                    ? progressService.getDao().create(p)
                    : progressService.getDao().update(p);
            if (ok) {
                progressService.syncMemberFromLatestProgress(member.getId());
                saved = true;
                dispose();
            } else {
                lblError.setText("Save failed. Please try again.");
            }
        } catch (SQLException ex) {
            lblError.setText(ex.getMessage() != null ? ex.getMessage() : "Database error.");
        }
    }

    private double parseDouble(String s) {
        if (s == null || s.isBlank()) return 0;
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return 0; }
    }

    private int parseInt(String s) {
        if (s == null || s.isBlank()) return 0;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return 0; }
    }

    public boolean isSaved() { return saved; }
}
