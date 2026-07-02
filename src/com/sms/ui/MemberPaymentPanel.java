package com.sms.ui;

import com.sms.db.PaymentDAO;
import com.sms.model.Member;
import com.sms.model.Payment;
import com.sms.model.Session;
import com.sms.model.Session;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Member-facing payment history panel. */
public class MemberPaymentPanel extends JPanel {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final JPanel listPanel = new JPanel();

    public MemberPaymentPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        header.add(UITheme.label("Payment History", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        Member user = Session.getCurrentUser();
        if (user == null) return;

        AsyncLoader.run(this, () -> paymentDAO.getByMember(user.getId()), payments -> {
            listPanel.removeAll();
            if (payments.isEmpty()) {
                listPanel.add(UITheme.label("No payment records yet.", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
            } else {
                for (Payment p : payments) {
                    listPanel.add(createPaymentCard(p));
                    listPanel.add(Box.createVerticalStrut(10));
                }
            }
            listPanel.revalidate();
            listPanel.repaint();
        });
    }

    private JPanel createPaymentCard(Payment p) {
        JPanel card = UITheme.card(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(9999, 72));

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
        info.setOpaque(false);
        info.add(UITheme.label(String.format("$%.2f — %s", p.getAmount(), p.getPlan() != null ? p.getPlan() : "Membership"),
                UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
        info.add(UITheme.label("Paid: " + (p.getPaidDate() != null ? p.getPaidDate() : "N/A") + "  •  " + p.getStatus(),
                UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY));
        card.add(info, BorderLayout.CENTER);
        return card;
    }
}
