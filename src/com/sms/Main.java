package com.sms;

import com.sms.db.DatabaseManager;
import com.sms.ui.LoginFrame;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Application entry point — initializes the database and launches the login screen.
 */
public class Main {

    public static void main(String[] args) {
        try {
            DatabaseManager.getInstance().initializeSchema();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "Cannot connect to the FitFlow database.\n\n"
                    + "Please check:\n"
                    + "  • sqlite-jdbc JAR is in the lib\\ folder\n"
                    + "  • The fitflow.db file is writable\n\n"
                    + "Error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        SwingUtilities.invokeLater(() -> {
            SplashScreen splash = new SplashScreen();
            splash.setVisible(true);

            Timer timer = new Timer(900, e -> {
                splash.dispose();
                LoginFrame frame = new LoginFrame();
                frame.setVisible(true);
            });
            timer.setRepeats(false);
            timer.start();
        });
    }

    static class SplashScreen extends JWindow {

        SplashScreen() {
            setSize(480, 280);
            setLocationRelativeTo(null);

            JPanel p = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(UITheme.BG_DARK);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.setPaint(new GradientPaint(0, 40, UITheme.ACCENT_LIGHT, getWidth(), 180, UITheme.ACCENT_PRIMARY));
                    g2.fillOval(getWidth() / 2 - 44, 36, 88, 88);
                    g2.setColor(Color.WHITE);
                    g2.setFont(UITheme.FONT_TITLE);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("F", getWidth() / 2 - fm.stringWidth("F") / 2, 96);
                    g2.dispose();
                }
            };
            p.setOpaque(false);
            p.setBorder(BorderFactory.createLineBorder(UITheme.ACCENT_SAND, 1, true));

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

            JLabel title = UITheme.label(AppConstants.APP_NAME, UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel sub = UITheme.label("Premium Gym Management", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
            sub.setAlignmentX(Component.CENTER_ALIGNMENT);

            JProgressBar bar = new JProgressBar();
            bar.setIndeterminate(true);
            bar.setPreferredSize(new Dimension(280, 4));
            bar.setMaximumSize(new Dimension(280, 4));
            bar.setForeground(UITheme.ACCENT_PRIMARY);
            bar.setBackground(UITheme.ACCENT_SAND);
            bar.setBorderPainted(false);
            bar.setAlignmentX(Component.CENTER_ALIGNMENT);

            text.add(Box.createVerticalStrut(136));
            text.add(title);
            text.add(Box.createVerticalStrut(6));
            text.add(sub);
            text.add(Box.createVerticalStrut(18));
            text.add(bar);

            p.add(text, BorderLayout.CENTER);
            setContentPane(p);
        }
    }
}
