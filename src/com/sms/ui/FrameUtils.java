package com.sms.ui;

import com.sms.ui.icons.AppIcons;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Shared frame chrome — glass shell, drag-to-move, exit confirmation. */
public final class FrameUtils {

    private FrameUtils() {}

    /** Preferred frame size that adapts to the current screen. */
    public static Dimension adaptiveFrameSize() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width  = Math.min(UITheme.MOBILE_WIDTH,  screen.width - 32);
        int height = Math.min(UITheme.MOBILE_HEIGHT, screen.height - 48);
        return new Dimension(Math.max(360, width), Math.max(640, height));
    }

    /** Glassmorphic root panel used by all main windows. */
    public static JPanel createGlassRoot() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fillRoundRect(10, 10, getWidth() - 20, getHeight() - 20, 24, 24);
                g2.setColor(UITheme.BG_DARK);
                g2.fillRoundRect(10, 10, getWidth() - 20, getHeight() - 20, 24, 24);
                g2.setColor(UITheme.GLASS_BORDER);
                g2.drawRoundRect(10, 10, getWidth() - 21, getHeight() - 21, 24, 24);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        return root;
    }

    public static void enableDrag(JFrame frame, JComponent dragHandle) {
        final Point[] click = {null};
        dragHandle.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { click[0] = e.getPoint(); }
            @Override public void mouseReleased(MouseEvent e) { click[0] = null; }
        });
        dragHandle.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (click[0] == null) return;
                Point loc = frame.getLocation();
                frame.setLocation(loc.x + e.getX() - click[0].x, loc.y + e.getY() - click[0].y);
            }
        });
    }

    public static JButton createCloseButton(JFrame frame) {
        JButton btn = UITheme.glassButton(AppIcons.CLOSE, UITheme.TEXT_PRIMARY);
        btn.setPreferredSize(new Dimension(UITheme.MIN_TOUCH, UITheme.MIN_TOUCH));
        btn.setToolTipText("Close application");
        btn.getAccessibleContext().setAccessibleName("Close");
        btn.addActionListener(e -> confirmExit(frame));
        return btn;
    }

    public static JButton createLogoutButton(JFrame frame) {
        JButton btn = UITheme.glassButton(AppIcons.with(AppIcons.LOGOUT, "Logout"), UITheme.TEXT_PRIMARY);
        btn.setPreferredSize(new Dimension(88, UITheme.MIN_TOUCH));
        btn.setToolTipText("Sign out and return to login");
        btn.getAccessibleContext().setAccessibleName("Logout");
        btn.addActionListener(e -> NavigationHelper.logout(frame));
        return btn;
    }

    public static void confirmExit(JFrame frame) {
        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Exit " + AppConstants.APP_NAME + "?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            frame.dispose();
            System.exit(0);
        }
    }

    public static void installExitConfirmation(JFrame frame) {
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                confirmExit(frame);
            }
        });
    }

    public static JScrollPane createScrollPane(JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    public static JPanel createStubPanel(String moduleName) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(UITheme.label(moduleName + " — Coming Soon", UITheme.FONT_HEADING, UITheme.TEXT_MUTED));
        return p;
    }
}
