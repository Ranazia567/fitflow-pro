package com.sms.ui;

import com.sms.model.Member;
import com.sms.model.Session;
import com.sms.ui.components.MembershipBadge;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MemberProfilePanel extends JPanel {

    public MemberProfilePanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    public void refresh() {
        removeAll();
        buildUI();
        revalidate();
        repaint();
    }

    private void buildUI() {
        Session.refreshCurrentUser();
        Member user = Session.getCurrentUser();
        if (user == null) return;

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JPanel heroCard = UITheme.card(new BorderLayout(16, 0));
        heroCard.setBorder(new EmptyBorder(28, 28, 28, 28));
        heroCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.ACCENT_PRIMARY);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(80, 80));
        avatar.setLayout(new GridBagLayout());
        avatar.add(UITheme.label(getInitials(user.getFullName()), UITheme.FONT_TITLE, Color.WHITE));
        heroCard.add(avatar, BorderLayout.WEST);

        JPanel nameBlock = new JPanel(new GridLayout(3, 1, 0, 4));
        nameBlock.setOpaque(false);
        nameBlock.add(UITheme.label(user.getFullName(), UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        nameBlock.add(UITheme.label("@" + user.getUsername(), UITheme.FONT_BODY, UITheme.TEXT_MUTED));
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(MembershipBadge.create(user));
        nameBlock.add(badgeRow);
        heroCard.add(nameBlock, BorderLayout.CENTER);
        content.add(heroCard);
        content.add(Box.createVerticalStrut(18));

        content.add(sectionTitle("📋 Personal Information"));
        content.add(Box.createVerticalStrut(10));
        JPanel personalCard = UITheme.card(new GridLayout(0, 2, 16, 12));
        personalCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        personalCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        addRow(personalCard, "Full Name", user.getFullName());
        addRow(personalCard, "Email", user.getEmail());
        addRow(personalCard, "Phone", user.getPhone());
        addRow(personalCard, "Age", user.getAge() > 0 ? user.getAge() + " years" : "—");
        addRow(personalCard, "Gender", user.getGender());
        content.add(personalCard);
        content.add(Box.createVerticalStrut(16));

        content.add(sectionTitle("💪 Body Metrics"));
        content.add(Box.createVerticalStrut(10));
        JPanel bodyCard = UITheme.card(new GridLayout(0, 2, 16, 12));
        bodyCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        bodyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        addRow(bodyCard, "Height", user.getHeight() > 0 ? user.getHeight() + " cm" : "—");
        addRow(bodyCard, "Current Weight", user.getCurrentWeight() > 0 ? user.getCurrentWeight() + " kg" : "—");
        addRow(bodyCard, "Goal Weight", user.getGoalWeight() > 0 ? user.getGoalWeight() + " kg" : "—");
        addRow(bodyCard, "BMI", user.getBmi() > 0 ? String.format("%.1f", user.getBmi()) : "—");
        addRow(bodyCard, "Body Fat", user.getBodyFat() > 0 ? user.getBodyFat() + "%" : "—");
        addRow(bodyCard, "Fitness Goal", user.getGoal() != null ? user.getGoal() : "Maintenance");
        content.add(bodyCard);
        content.add(Box.createVerticalStrut(16));

        content.add(sectionTitle("💳 Membership Details"));
        content.add(Box.createVerticalStrut(10));
        JPanel memberCard = UITheme.card(new GridLayout(0, 2, 16, 12));
        memberCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        memberCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        addRow(memberCard, "Plan", user.getMembershipPlan());
        addRow(memberCard, "Joined", user.getJoiningDate());
        addRow(memberCard, "Expires", user.getExpiryDate());
        addRow(memberCard, "Status", user.getCalculatedStatus());
        content.add(memberCard);

        add(FrameUtils.createScrollPane(content), BorderLayout.CENTER);
    }

    private void addRow(JPanel parent, String label, String value) {
        parent.add(UITheme.label(label + ":", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        parent.add(UITheme.label(value != null && !value.isEmpty() ? value : "—", UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
    }

    private JLabel sectionTitle(String text) {
        JLabel lbl = UITheme.label(text, UITheme.FONT_SUBHEAD, UITheme.ACCENT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private String getInitials(String fullName) {
        if (fullName == null || fullName.isEmpty()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}
