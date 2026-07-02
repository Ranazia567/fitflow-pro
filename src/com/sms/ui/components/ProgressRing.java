package com.sms.ui.components;

import com.sms.util.UITheme;

import javax.swing.*;
import java.awt.*;

/** Circular progress ring indicator. */
public class ProgressRing extends JComponent {

    private double progress = 0;
    private String centerText = "0%";
    private String subtitle = "";
    private Color ringColor = UITheme.ACCENT_PRIMARY;

    public ProgressRing() {
        setOpaque(false);
        setPreferredSize(new Dimension(140, 140));
    }

    public void setProgress(double percent, String center, String sub, Color color) {
        this.progress = Math.max(0, Math.min(100, percent));
        this.centerText = center;
        this.subtitle = sub != null ? sub : "";
        this.ringColor = color != null ? color : UITheme.ACCENT_PRIMARY;
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 16;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        g2.setColor(new Color(0, 0, 0, 8));
        g2.fillOval(x + 2, y + 4, size, size);

        g2.setColor(UITheme.ACCENT_SAND);
        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(x, y, size, size);

        if (progress > 0) {
            g2.setColor(ringColor);
            int arc = (int) Math.round(progress * 360 / 100);
            g2.drawArc(x, y, size, size, 90, -arc);
        }

        g2.setColor(UITheme.TEXT_PRIMARY);
        g2.setFont(UITheme.FONT_HEADING);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(centerText, getWidth() / 2 - fm.stringWidth(centerText) / 2, getHeight() / 2);

        if (!subtitle.isEmpty()) {
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.FONT_SMALL);
            fm = g2.getFontMetrics();
            g2.drawString(subtitle, getWidth() / 2 - fm.stringWidth(subtitle) / 2, getHeight() / 2 + 18);
        }
        g2.dispose();
    }
}
