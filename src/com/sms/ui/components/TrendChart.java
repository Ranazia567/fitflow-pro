package com.sms.ui.components;

import com.sms.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Lightweight line trend chart — upgradeable to a chart library later. */
public class TrendChart extends JComponent {

    private List<Double> values = List.of();
    private List<String> labels = List.of();
    private String title = "";
    private String unit = "";
    private Color lineColor = UITheme.ACCENT_PRIMARY;

    public TrendChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 180));
    }

    public void setData(String title, String unit, List<Double> values, List<String> labels, Color color) {
        this.title = title != null ? title : "";
        this.unit = unit != null ? unit : "";
        this.values = values != null ? values : List.of();
        this.labels = labels != null ? labels : List.of();
        this.lineColor = color != null ? color : UITheme.ACCENT_PRIMARY;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int pad = 36;
        int w = getWidth();
        int h = getHeight();

        g2.setColor(UITheme.GLASS_CARD_BG);
        g2.fillRoundRect(0, 0, w, h, 20, 20);
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);

        g2.setColor(UITheme.TEXT_PRIMARY);
        g2.setFont(UITheme.FONT_SUBHEAD);
        g2.drawString(title, 16, 24);

        if (values.isEmpty()) {
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.FONT_BODY);
            g2.drawString("No data yet", w / 2 - 40, h / 2);
            g2.dispose();
            return;
        }

        double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(1);
        if (max - min < 0.01) { min -= 1; max += 1; }

        int chartW = w - pad * 2;
        int chartH = h - pad - 30;
        int baseY = h - 30;

        g2.setColor(new Color(0, 0, 0, 15));
        for (int i = 0; i <= 4; i++) {
            int y = baseY - (chartH * i / 4);
            g2.drawLine(pad, y, w - pad, y);
        }

        int n = values.size();
        int[] xs = new int[n];
        int[] ys = new int[n];

        for (int i = 0; i < n; i++) {
            xs[i] = pad + (n == 1 ? chartW / 2 : (chartW * i / (n - 1)));
            double v = values.get(i);
            ys[i] = baseY - (int) ((v - min) / (max - min) * chartH);
        }

        g2.setColor(lineColor);
        g2.setStroke(new BasicStroke(2.5f));
        for (int i = 1; i < n; i++) {
            g2.drawLine(xs[i - 1], ys[i - 1], xs[i], ys[i]);
        }

        for (int i = 0; i < n; i++) {
            g2.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
            if (i < labels.size() && (n <= 8 || i == 0 || i == n - 1 || i % 2 == 0)) {
                g2.setColor(UITheme.TEXT_MUTED);
                g2.setFont(UITheme.FONT_SMALL);
                String lbl = labels.get(i);
                if (lbl.length() > 6) lbl = lbl.substring(5);
                g2.drawString(lbl, xs[i] - 12, baseY + 16);
                g2.setColor(lineColor);
            }
        }

        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_SMALL);
        g2.drawString(String.format("%.1f%s", max, unit), 4, pad);
        g2.drawString(String.format("%.1f%s", min, unit), 4, baseY - 4);

        g2.dispose();
    }
}
