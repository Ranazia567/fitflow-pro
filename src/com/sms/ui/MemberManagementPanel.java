package com.sms.ui;

import com.sms.db.MemberDAO;
import com.sms.model.Member;
import com.sms.ui.components.MembershipBadge;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class MemberManagementPanel extends JPanel {

    private static final String SEARCH_HINT = "Search members...";

    private final MemberDAO dao = new MemberDAO();
    private final JPanel listPanel = new JPanel();
    private final JTextField tfSearch = UITheme.styledTextField(SEARCH_HINT);

    public MemberManagementPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setOpaque(false);

        JLabel title = UITheme.label("Members", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        JButton btnAdd = UITheme.gradientButton("+ Add Member", UITheme.GRAD_START, UITheme.GRAD_END);
        btnAdd.setPreferredSize(new Dimension(130, UITheme.MIN_TOUCH));
        btnAdd.addActionListener(e -> openMemberForm(null));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(btnAdd, BorderLayout.EAST);
        header.add(top, BorderLayout.NORTH);

        tfSearch.setPreferredSize(new Dimension(400, UITheme.MIN_TOUCH));
        tfSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        header.add(tfSearch, BorderLayout.SOUTH);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        add(header, BorderLayout.NORTH);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        add(FrameUtils.createScrollPane(listPanel), BorderLayout.CENTER);
    }

    public void refresh() {
        String q = UITheme.fieldText(tfSearch, SEARCH_HINT);
        AsyncLoader.run(this, () -> q.isEmpty() ? dao.getAllMembers() : dao.searchMembers(q), this::renderMembers);
    }

    private void renderMembers(List<Member> members) {
        listPanel.removeAll();
        if (members.isEmpty()) {
            listPanel.add(UITheme.label("No members found.", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
        } else {
            for (Member m : members) {
                listPanel.add(createMemberCard(m));
                listPanel.add(Box.createVerticalStrut(12));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createMemberCard(Member m) {
        JPanel card = UITheme.card(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JLabel avatar = new JLabel("👤");
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        avatar.setForeground(UITheme.ACCENT_PRIMARY);
        card.add(avatar, BorderLayout.WEST);

        JPanel details = new JPanel(new GridLayout(3, 1, 0, 2));
        details.setOpaque(false);
        details.add(UITheme.label(m.getFullName(), UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY));
        details.add(UITheme.label(
                (m.getMembershipPlan() != null ? m.getMembershipPlan() : "No plan") + " • @" + m.getUsername(),
                UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));
        details.add(MembershipBadge.create(m));
        card.add(details, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 6));
        actions.setOpaque(false);
        JButton btnEdit = UITheme.glassButton("Edit", UITheme.ACCENT_PRIMARY);
        btnEdit.setPreferredSize(new Dimension(72, 36));
        btnEdit.addActionListener(e -> openMemberForm(m));
        JButton btnDelete = UITheme.glassButton("Delete", UITheme.ACCENT_RED);
        btnDelete.setPreferredSize(new Dimension(72, 36));
        btnDelete.addActionListener(e -> deleteMember(m));
        actions.add(btnEdit);
        actions.add(btnDelete);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private void deleteMember(Member m) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete member \"" + m.getFullName() + "\"?\nThis cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        AsyncLoader.run(this, () -> {
            dao.deleteMember(m.getId());
            return true;
        }, ok -> refresh());
    }

    private void openMemberForm(Member m) {
        Window parent = SwingUtilities.getWindowAncestor(this);
        MemberForm dialog = new MemberForm((Frame) parent, m);
        dialog.setVisible(true);
        if (dialog.isSaved()) refresh();
    }
}
