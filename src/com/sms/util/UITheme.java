package com.sms.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * FitFlow Pro design tokens and Swing component factories.
 */
public final class UITheme {

    // ── Palette (Warm Beige & Brown) ──────────────────────────────────────────
    public static final Color BG_DARK        = new Color(248, 245, 240);
    public static final Color GLASS_BG       = new Color(255, 255, 255, 180);
    public static final Color GLASS_BORDER   = new Color(255, 255, 255, 255);
    public static final Color GLASS_CARD_BG  = new Color(255, 255, 255, 200);

    public static final Color ACCENT_PRIMARY = new Color(139, 90, 43);
    public static final Color ACCENT_LIGHT   = new Color(193, 154, 107);
    public static final Color ACCENT_SAND    = new Color(222, 196, 161);
    public static final Color ACCENT_GREEN   = new Color(74, 137, 81);
    public static final Color ACCENT_AMBER   = new Color(212, 154, 38);
    public static final Color ACCENT_RED     = new Color(194, 76, 76);

    public static final Color TEXT_PRIMARY   = new Color(50, 40, 35);
    public static final Color TEXT_SECONDARY = new Color(130, 110, 95);
    public static final Color TEXT_MUTED     = new Color(170, 150, 135);

    public static final Color TABLE_HEADER   = new Color(240, 235, 225);
    public static final Color TABLE_ROW_ALT  = new Color(255, 255, 255, 100);
    public static final Color TABLE_SEL      = new Color(222, 196, 161, 100);

    public static final Color GRAD_START = ACCENT_LIGHT;
    public static final Color GRAD_END   = ACCENT_PRIMARY;

    public static final Font FONT_TITLE   = font(Font.BOLD, 28);
    public static final Font FONT_HEADING = font(Font.BOLD, 18);
    public static final Font FONT_SUBHEAD = font(Font.BOLD, 14);
    public static final Font FONT_BODY    = font(Font.PLAIN, 14);
    public static final Font FONT_SMALL   = font(Font.PLAIN, 12);

    public static final int CARD_RADIUS   = 28;
    public static final int BTN_RADIUS    = 24;
    public static final int INPUT_RADIUS  = 16;
    public static final int MOBILE_WIDTH  = 1024;
    public static final int MOBILE_HEIGHT = 768;
    public static final int MIN_TOUCH     = AppConstants.MIN_TOUCH;

    private UITheme() {}

    private static Font font(int style, int size) {
        String[] families = {"Inter", "Poppins", "Segoe UI", "sans-serif"};
        for (String family : families) {
            Font f = new Font(family, style, size);
            if (f.getFamily().equalsIgnoreCase(family) || "sans-serif".equals(family)) {
                return f;
            }
        }
        return new Font("Segoe UI", style, size);
    }

    public static JButton gradientButton(String text, Color c1, Color c2) {
        JButton btn = new JButton(text) {
            private float hoverAlpha;
            private Timer hoverTimer;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { animateHover(1f); }
                    @Override public void mouseExited(MouseEvent e) { animateHover(0f); }
                });
            }
            private void animateHover(float target) {
                if (hoverTimer != null) hoverTimer.stop();
                hoverTimer = new Timer(16, e -> {
                    if (Math.abs(hoverAlpha - target) < 0.05f) {
                        hoverAlpha = target;
                        hoverTimer.stop();
                    } else {
                        hoverAlpha += (target - hoverAlpha) * 0.2f;
                    }
                    repaint();
                });
                hoverTimer.start();
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(0, 4, getWidth(), getHeight() - 2, BTN_RADIUS * 2, BTN_RADIUS * 2);
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() - (hoverAlpha > 0.1f ? 2 : 4), BTN_RADIUS * 2, BTN_RADIUS * 2);
                if (hasFocus()) {
                    g2.setColor(ACCENT_PRIMARY);
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 5, BTN_RADIUS * 2, BTN_RADIUS * 2);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleButton(btn, text, Color.WHITE);
        return btn;
    }

    public static JButton flatButton(String text, Color ignored, Color fgColor) {
        return glassButton(text, fgColor);
    }

    public static JButton glassButton(String text, Color fgColor) {
        JButton btn = new JButton(text) {
            private float hoverAlpha;
            private Timer hoverTimer;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { animateHover(1f); }
                    @Override public void mouseExited(MouseEvent e) { animateHover(0f); }
                });
            }
            private void animateHover(float target) {
                if (hoverTimer != null) hoverTimer.stop();
                hoverTimer = new Timer(16, e -> {
                    if (Math.abs(hoverAlpha - target) < 0.05f) {
                        hoverAlpha = target;
                        hoverTimer.stop();
                    } else {
                        hoverAlpha += (target - hoverAlpha) * 0.2f;
                    }
                    repaint();
                });
                hoverTimer.start();
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int alpha = 120 + (int) (hoverAlpha * 80);
                g2.setColor(new Color(255, 255, 255, alpha));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), BTN_RADIUS * 2, BTN_RADIUS * 2);
                g2.setColor(Color.WHITE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, BTN_RADIUS * 2, BTN_RADIUS * 2);
                if (hasFocus()) {
                    g2.setColor(ACCENT_PRIMARY);
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, BTN_RADIUS * 2, BTN_RADIUS * 2);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleButton(btn, text, fgColor);
        return btn;
    }

    private static void styleButton(JButton btn, String text, Color fg) {
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setForeground(fg);
        btn.setFont(FONT_SUBHEAD);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setMinimumSize(new Dimension(0, MIN_TOUCH));
        btn.getAccessibleContext().setAccessibleName(text);
    }

    public static JTextField styledTextField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                paintInputBackground(g, getWidth(), getHeight(), hasFocus());
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT_PRIMARY);
        tf.setFont(FONT_BODY);
        tf.setBorder(new EmptyBorder(12, 16, 12, 16));
        applyPlaceholder(tf, placeholder);
        return tf;
    }

    public static JPasswordField styledPasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                paintInputBackground(g, getWidth(), getHeight(), hasFocus());
                super.paintComponent(g);
            }
        };
        pf.setOpaque(false);
        pf.setForeground(TEXT_PRIMARY);
        pf.setCaretColor(ACCENT_PRIMARY);
        pf.setFont(FONT_BODY);
        pf.setBorder(new EmptyBorder(12, 16, 12, 16));
        if (placeholder != null && !placeholder.isEmpty()) {
            pf.setToolTipText(placeholder);
        }
        return pf;
    }

    private static void paintInputBackground(Graphics g, int w, int h, boolean focused) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(GLASS_BG);
        g2.fillRoundRect(0, 0, w, h, INPUT_RADIUS * 2, INPUT_RADIUS * 2);
        g2.setColor(focused ? ACCENT_PRIMARY : new Color(255, 255, 255, 150));
        g2.drawRoundRect(0, 0, w - 1, h - 1, INPUT_RADIUS * 2, INPUT_RADIUS * 2);
        g2.dispose();
    }

    public static String fieldText(JTextField field, String placeholder) {
        String text = field.getText();
        if (text == null) return "";
        text = text.trim();
        if (placeholder != null && text.equals(placeholder)) return "";
        return text;
    }

    private static void applyPlaceholder(JTextField field, String placeholder) {
        if (placeholder == null || placeholder.isEmpty()) return;
        field.setForeground(TEXT_MUTED);
        field.setText(placeholder);
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (field.getText().isBlank()) {
                    field.setForeground(TEXT_MUTED);
                    field.setText(placeholder);
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    public static JComboBox<String> styledCombo(String... items) {
        JComboBox<String> cb = new JComboBox<>(items) {
            @Override protected void paintComponent(Graphics g) {
                paintInputBackground(g, getWidth(), getHeight(), hasFocus());
                super.paintComponent(g);
            }
        };
        cb.setOpaque(false);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
        cb.setBorder(new EmptyBorder(10, 12, 10, 12));
        return cb;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        lbl.putClientProperty("html.disable", true);
        return lbl;
    }

    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(0, 4, getWidth(), getHeight() - 4, CARD_RADIUS * 2, CARD_RADIUS * 2);
                g2.setColor(GLASS_CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CARD_RADIUS * 2, CARD_RADIUS * 2);
                g2.setColor(Color.WHITE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CARD_RADIUS * 2, CARD_RADIUS * 2);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }
}
