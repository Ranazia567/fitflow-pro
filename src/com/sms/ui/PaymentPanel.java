package com.sms.ui;

import com.sms.db.MemberDAO;
import com.sms.db.PaymentDAO;
import com.sms.model.Member;
import com.sms.model.Payment;
import com.sms.util.AppConstants;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class PaymentPanel extends JPanel {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final MemberDAO  memberDAO  = new MemberDAO();
    private DefaultTableModel tableModel;
    private JLabel lblRevenue, lblPending;
    private JTable table;
    private final java.util.List<Payment> cachedPayments = new java.util.ArrayList<>();

    public PaymentPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        header.add(UITheme.label("Payment System", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);

        // Stats
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        statsRow.setOpaque(false);
        lblRevenue = UITheme.label("$0 monthly revenue", UITheme.FONT_SUBHEAD, UITheme.ACCENT_GREEN);
        lblPending = UITheme.label("0 pending",            UITheme.FONT_SUBHEAD, UITheme.ACCENT_AMBER);
        statsRow.add(lblRevenue);
        statsRow.add(UITheme.label(" | ", UITheme.FONT_SUBHEAD, UITheme.TEXT_MUTED));
        statsRow.add(lblPending);

        JButton btnNew = UITheme.gradientButton("+ Record Payment", UITheme.GRAD_START, UITheme.GRAD_END);
        btnNew.setPreferredSize(new Dimension(175, 38));
        btnNew.addActionListener(e -> recordPaymentDialog());
        statsRow.add(Box.createHorizontalStrut(16));
        statsRow.add(btnNew);

        header.add(statsRow, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] cols = {"Member", "Plan", "Amount", "Paid Date", "Due Date", "Status", "Notes"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(UITheme.FONT_BODY);
        table.setForeground(UITheme.TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(240, 235, 225));
        table.setSelectionBackground(UITheme.TABLE_SEL);
        table.setSelectionForeground(UITheme.TEXT_PRIMARY);

        JTableHeader th = table.getTableHeader();
        th.setFont(UITheme.FONT_SUBHEAD);
        th.setBackground(UITheme.TABLE_HEADER);
        th.setForeground(UITheme.TEXT_SECONDARY);

        // Status column color renderer
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                String s = v != null ? v.toString() : "";
                lbl.setForeground(switch (s) {
                    case "Paid"    -> UITheme.ACCENT_GREEN;
                    case "Pending" -> UITheme.ACCENT_AMBER;
                    case "Overdue" -> UITheme.ACCENT_RED;
                    default        -> UITheme.TEXT_SECONDARY;
                });
                lbl.setFont(UITheme.FONT_SUBHEAD);
                return lbl;
            }
        });

        JPopupMenu popup = new JPopupMenu();
        JMenuItem miDelete = new JMenuItem("Delete Payment");
        miDelete.addActionListener(e -> deleteSelectedPayment());
        popup.add(miDelete);
        table.setComponentPopupMenu(popup);

        JScrollPane scroll = FrameUtils.createScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private void recordPaymentDialog() {
        try {
            List<Member> members = memberDAO.getAllMembers();
            if (members.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No members found. Add members first.");
                return;
            }

            JComboBox<Member> cbMember = new JComboBox<>();
            for (Member m : members) cbMember.addItem(m);
            cbMember.setRenderer((list, value, index, sel, focus) -> {
                JLabel lbl = new JLabel(value != null ? value.getFullName() : "");
                lbl.setFont(UITheme.FONT_BODY);
                lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
                lbl.setBackground(sel ? UITheme.TABLE_SEL : Color.WHITE);
                lbl.setOpaque(true);
                return lbl;
            });

            JTextField tfAmount  = new JTextField("0.00");
            JComboBox<String> cbPlan = new JComboBox<>(new String[]{"Basic", "Standard", "Premium", "VIP", "Renewal", "Other"});
            JTextField tfPaidDate = new JTextField(LocalDate.now().toString());
            JTextField tfDueDate  = new JTextField(LocalDate.now().plusMonths(1).toString());
            JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Paid", "Pending", "Overdue", "Renewed"});
            JTextField tfNotes = new JTextField();

            JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
            form.add(new JLabel("Member:"));      form.add(cbMember);
            form.add(new JLabel("Amount ($):"));  form.add(tfAmount);
            form.add(new JLabel("Plan:"));        form.add(cbPlan);
            form.add(new JLabel("Paid Date:"));   form.add(tfPaidDate);
            form.add(new JLabel("Due Date:"));    form.add(tfDueDate);
            form.add(new JLabel("Status:"));      form.add(cbStatus);
            form.add(new JLabel("Notes:"));       form.add(tfNotes);

            int result = JOptionPane.showConfirmDialog(this, form, "Record Payment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                Member member = (Member) cbMember.getSelectedItem();
                double amount;
                try {
                    amount = Double.parseDouble(tfAmount.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Enter a valid payment amount.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than zero.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Payment p = new Payment(member.getId(), amount,
                    (String) cbPlan.getSelectedItem(),
                    tfPaidDate.getText().trim(),
                    tfDueDate.getText().trim(),
                    (String) cbStatus.getSelectedItem(),
                    tfNotes.getText().trim());
                paymentDAO.addPayment(p);
                refresh();
                JOptionPane.showMessageDialog(this, "✅ Payment recorded for " + member.getFullName());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteSelectedPayment() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= cachedPayments.size()) {
            JOptionPane.showMessageDialog(this, "Select a payment to delete.");
            return;
        }
        Payment selected = cachedPayments.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete payment of $" + String.format("%.2f", selected.getAmount()) + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        AsyncLoader.run(this, () -> {
            paymentDAO.deletePayment(selected.getId());
            return true;
        }, ok -> refresh());
    }

    public void refresh() {
        AsyncLoader.run(this, () -> {
            record PaymentData(List<Payment> payments, double revenue, int pending) {}
            return new PaymentData(paymentDAO.getAll(), paymentDAO.getMonthlyRevenue(), paymentDAO.getPendingCount());
        }, data -> {
            cachedPayments.clear();
            cachedPayments.addAll(data.payments());
            tableModel.setRowCount(0);
            for (Payment p : data.payments()) {
                tableModel.addRow(new Object[]{
                        p.getMemberName(), p.getPlan(),
                        String.format("$%.2f", p.getAmount()),
                        p.getPaidDate(), p.getDueDate(),
                        p.getStatus(), p.getNotes()
                });
            }
            lblRevenue.setText(String.format("$%.0f monthly revenue", data.revenue()));
            lblPending.setText(data.pending() + " pending");
        });
    }
}
