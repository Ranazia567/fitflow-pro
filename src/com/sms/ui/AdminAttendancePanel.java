package com.sms.ui;

import com.sms.db.AttendanceDAO;
import com.sms.db.MemberDAO;
import com.sms.model.Attendance;
import com.sms.model.Member;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class AdminAttendancePanel extends JPanel {

    private final AttendanceDAO attendDAO = new AttendanceDAO();
    private final MemberDAO memberDAO     = new MemberDAO();
    private DefaultTableModel tableModel;
    private JLabel lblTodayCount;

    public AdminAttendancePanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(12, 8));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        header.add(UITheme.label("Attendance Tracker", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        controls.setOpaque(false);

        lblTodayCount = UITheme.label("0 check-ins today", UITheme.FONT_SUBHEAD, UITheme.ACCENT_PRIMARY);
        controls.add(lblTodayCount);

        JButton btnMark = UITheme.gradientButton("✅ Mark for Member", UITheme.GRAD_START, UITheme.GRAD_END);
        btnMark.setPreferredSize(new Dimension(180, 38));
        btnMark.addActionListener(e -> markForMemberDialog());
        controls.add(btnMark);

        JButton btnRefresh = UITheme.glassButton("🔄 Refresh", UITheme.TEXT_PRIMARY);
        btnRefresh.setPreferredSize(new Dimension(110, 38));
        btnRefresh.addActionListener(e -> refresh());
        controls.add(btnRefresh);

        header.add(controls, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] cols = {"Member", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setFont(UITheme.FONT_BODY);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(240, 235, 225));
        table.setSelectionBackground(UITheme.TABLE_SEL);
        table.setSelectionForeground(UITheme.TEXT_PRIMARY);

        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setFont(UITheme.FONT_SUBHEAD);
        tableHeader.setBackground(UITheme.TABLE_HEADER);
        tableHeader.setForeground(UITheme.TEXT_SECONDARY);
        tableHeader.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Status column renderer (colored badges)
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String status = v != null ? v.toString() : "";
                lbl.setForeground("Present".equals(status) ? UITheme.ACCENT_GREEN : UITheme.ACCENT_RED);
                lbl.setFont(UITheme.FONT_SUBHEAD);
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private void markForMemberDialog() {
        try {
            List<Member> members = memberDAO.getAllMembers();
            if (members.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No members found.");
                return;
            }

            JComboBox<Member> cbMembers = new JComboBox<>();
            cbMembers.setFont(UITheme.FONT_BODY);
            for (Member m : members) cbMembers.addItem(m);

            // Custom renderer for combo
            cbMembers.setRenderer((list, value, index, sel, focus) -> {
                JLabel lbl = new JLabel(value != null ? value.getFullName() + " (@" + value.getUsername() + ")" : "");
                lbl.setFont(UITheme.FONT_BODY);
                lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
                lbl.setOpaque(true);
                lbl.setBackground(sel ? UITheme.TABLE_SEL : Color.WHITE);
                return lbl;
            });

            JPanel panel = new JPanel(new GridLayout(2, 1, 0, 8));
            panel.add(UITheme.label("Select Member:", UITheme.FONT_SUBHEAD, UITheme.TEXT_SECONDARY));
            panel.add(cbMembers);

            int result = JOptionPane.showConfirmDialog(this, panel, "Mark Attendance — " + LocalDate.now(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                Member selected = (Member) cbMembers.getSelectedItem();
                if (selected != null) {
                    boolean ok = attendDAO.markAttendance(selected.getId());
                    JOptionPane.showMessageDialog(this,
                        ok ? "✅ Attendance marked for " + selected.getFullName()
                           : "⚠ " + selected.getFullName() + " has already checked in today.",
                        "Attendance", JOptionPane.INFORMATION_MESSAGE);
                    refresh();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public void refresh() {
        new SwingWorker<Void, Void>() {
            List<Attendance> list;
            int todayCount;
            @Override protected Void doInBackground() throws Exception {
                list = attendDAO.getAll();
                todayCount = attendDAO.getTodayCount();
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    tableModel.setRowCount(0);
                    for (Attendance a : list) {
                        tableModel.addRow(new Object[]{
                            a.getMemberName(), a.getDate(), a.getCheckTime(), a.getStatus()
                        });
                    }
                    lblTodayCount.setText(todayCount + " check-in" + (todayCount == 1 ? "" : "s") + " today");
                } catch (Exception ignored) {}
            }
        }.execute();
    }
}
