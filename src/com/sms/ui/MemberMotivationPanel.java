package com.sms.ui;

import com.sms.db.QuoteDAO;
import com.sms.model.Quote;
import com.sms.util.AsyncLoader;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class MemberMotivationPanel extends JPanel {

    private static final String[] CATEGORIES = {
            "Daily Motivation", "Fitness Quote", "Healthy Habit", "Workout Tip", "Nutrition Tip"
    };

    private final QuoteDAO dao = new QuoteDAO();
    private List<Quote> quotes = List.of();
    private int index = 0;
    private Timer rotateTimer;

    private JLabel lblCategory, lblQuote;
    private JPanel tipsPanel;

    public MemberMotivationPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(10, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        content.add(UITheme.label("Motivation Center", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(16));

        JPanel hero = UITheme.card(new BorderLayout(0, 12));
        hero.setBorder(new EmptyBorder(32, 32, 32, 32));
        hero.setMaximumSize(new Dimension(9999, 200));
        lblCategory = UITheme.label("Daily Motivation", UITheme.FONT_SMALL, UITheme.ACCENT_PRIMARY);
        lblQuote = UITheme.label("Loading inspiration...", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        lblQuote.setHorizontalAlignment(SwingConstants.CENTER);
        hero.add(lblCategory, BorderLayout.NORTH);
        hero.add(lblQuote, BorderLayout.CENTER);
        content.add(hero);
        content.add(Box.createVerticalStrut(20));

        content.add(UITheme.label("Today's Tips", UITheme.FONT_SUBHEAD, UITheme.TEXT_PRIMARY));
        content.add(Box.createVerticalStrut(10));
        tipsPanel = new JPanel();
        tipsPanel.setLayout(new BoxLayout(tipsPanel, BoxLayout.Y_AXIS));
        tipsPanel.setOpaque(false);
        content.add(tipsPanel);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        if (rotateTimer != null) rotateTimer.stop();
        AsyncLoader.run(this, () -> dao.getAll(null), list -> {
            quotes = list;
            index = 0;
            showCurrent();
            populateTips();
            rotateTimer = new Timer(8000, e -> {
                if (quotes.isEmpty()) return;
                index = (index + 1) % quotes.size();
                showCurrent();
            });
            rotateTimer.start();
        });
    }

    private void showCurrent() {
        if (quotes.isEmpty()) {
            lblCategory.setText("Motivation");
            lblQuote.setText("<html><i>No quotes available yet.</i></html>");
            return;
        }
        Quote q = quotes.get(index);
        lblCategory.setText(q.getCategory());
        lblQuote.setText("<html><center><i>" + q.getText() + "</i></center></html>");
    }

    private void populateTips() {
        tipsPanel.removeAll();
        for (String cat : CATEGORIES) {
            quotes.stream().filter(q -> cat.equals(q.getCategory())).findFirst().ifPresent(q -> {
                JPanel card = UITheme.card(new BorderLayout(0, 6));
                card.setBorder(new EmptyBorder(14, 16, 14, 16));
                card.setMaximumSize(new Dimension(9999, 80));
                card.add(UITheme.label(cat, UITheme.FONT_SUBHEAD, UITheme.ACCENT_PRIMARY), BorderLayout.NORTH);
                String text = q.getText().length() > 100 ? q.getText().substring(0, 97) + "..." : q.getText();
                card.add(UITheme.label(text, UITheme.FONT_BODY, UITheme.TEXT_SECONDARY), BorderLayout.CENTER);
                tipsPanel.add(card);
                tipsPanel.add(Box.createVerticalStrut(8));
            });
        }
        tipsPanel.revalidate();
        tipsPanel.repaint();
    }
}
