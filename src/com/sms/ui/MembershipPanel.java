package com.sms.ui;

import com.sms.db.MembershipDAO;
import com.sms.model.MembershipPlan;
import com.sms.ui.icons.AppIcons;
import com.sms.util.AppConstants;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class MembershipPanel extends JPanel {

    private final MembershipDAO dao = new MembershipDAO();
    private final JPanel listPanel = new JPanel();

    public MembershipPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel titleCol = new JPanel(new GridLayout(2, 1, 0, 4));
        titleCol.setOpaque(false);
        titleCol.add(UITheme.label("Membership Plans", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        titleCol.add(UITheme.label("Manage pricing, duration, and plan benefits", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
        header.add(titleCol, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnRefresh = UITheme.glassButton(AppIcons.with(AppIcons.REFRESH, "Refresh"), UITheme.TEXT_PRIMARY);
        btnRefresh.setPreferredSize(new Dimension(110, 38));
        btnRefresh.addActionListener(e -> refresh());
        JButton btnAdd = UITheme.gradientButton(AppIcons.with(AppIcons.ADD, "Add Plan"), UITheme.GRAD_START, UITheme.GRAD_END);
        btnAdd.setPreferredSize(new Dimension(130, 38));
        btnAdd.addActionListener(e -> openForm(null));
        actions.add(btnRefresh);
        actions.add(btnAdd);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        listPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 20));
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        AsyncLoader.run(this, dao::getAllPlans, plans -> {
            listPanel.removeAll();
            if (plans.isEmpty()) {
                JPanel empty = UITheme.card(new BorderLayout());
                empty.setBorder(new EmptyBorder(40, 40, 40, 40));
                empty.setPreferredSize(new Dimension(400, 120));
                empty.add(UITheme.label("No membership plans yet. Click Add Plan to create one.",
                        UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.CENTER);
                listPanel.add(empty);
            } else {
                for (MembershipPlan m : plans) listPanel.add(createPlanCard(m));
            }
            listPanel.revalidate();
            listPanel.repaint();
        });
    }

    private JPanel createPlanCard(MembershipPlan m) {
        JPanel card = UITheme.card(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(24, 24, 20, 24));
        card.setPreferredSize(new Dimension(300, 260));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UITheme.label(m.getName(), UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);
        top.add(UITheme.label(String.format("$%.2f / %d mo", m.getPrice(), m.getDurationMonths()),
                UITheme.FONT_TITLE, UITheme.ACCENT_PRIMARY), BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JTextArea benefits = new JTextArea(m.getBenefits() != null ? m.getBenefits() : "No benefits listed.");
        benefits.setOpaque(false);
        benefits.setWrapStyleWord(true);
        benefits.setLineWrap(true);
        benefits.setEditable(false);
        benefits.setFont(UITheme.FONT_BODY);
        benefits.setForeground(UITheme.TEXT_SECONDARY);
        card.add(benefits, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(statusBadge(m.getStatus()), BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        JButton btnEdit = UITheme.glassButton(AppIcons.with(AppIcons.EDIT, "Edit"), UITheme.ACCENT_PRIMARY);
        btnEdit.setPreferredSize(new Dimension(80, 34));
        btnEdit.addActionListener(e -> openForm(m));
        JButton btnDelete = UITheme.glassButton(AppIcons.with(AppIcons.DELETE, "Delete"), UITheme.ACCENT_RED);
        btnDelete.setPreferredSize(new Dimension(90, 34));
        btnDelete.addActionListener(e -> deletePlan(m));
        btns.add(btnEdit);
        btns.add(btnDelete);
        footer.add(btns, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JLabel statusBadge(String status) {
        boolean active = AppConstants.STATUS_ACTIVE.equals(status);
        Color bg = active ? UITheme.ACCENT_GREEN : UITheme.TEXT_MUTED;
        JLabel badge = UITheme.label("  " + (active ? "ACTIVE" : "INACTIVE") + "  ",
                UITheme.FONT_SMALL, Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(bg);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return badge;
    }

    private void openForm(MembershipPlan plan) {
        Window w = SwingUtilities.getWindowAncestor(this);
        MembershipForm form = new MembershipForm((Frame) w, plan);
        form.setVisible(true);
        if (form.isSaved()) refresh();
    }

    private void deletePlan(MembershipPlan m) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete plan \"" + m.getName() + "\"? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        AsyncLoader.run(this, () -> dao.deleteMembershipPlan(m.getId()), ok -> {
            if (Boolean.TRUE.equals(ok)) refresh();
        });
    }
}
