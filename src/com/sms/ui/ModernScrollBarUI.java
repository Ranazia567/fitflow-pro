package com.sms.ui;

import com.sms.util.UITheme;

import javax.swing.JButton;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern floating glass scroll-bar override.
 */
public class ModernScrollBarUI extends BasicScrollBarUI {
    
    private boolean isHovering = false;
    private boolean isDragging = false;

    @Override protected void configureScrollBarColors() {
        thumbColor      = new Color(255, 255, 255, 80);
        trackColor      = new Color(0, 0, 0, 0); // Transparent track
        thumbDarkShadowColor = trackColor;
        thumbHighlightColor  = trackColor;
        thumbLightShadowColor = trackColor;
    }
    
    @Override protected void installListeners() {
        super.installListeners();
        scrollbar.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { isHovering = true; scrollbar.repaint(); }
            @Override public void mouseExited(MouseEvent e) { isHovering = false; scrollbar.repaint(); }
            @Override public void mousePressed(MouseEvent e) { isDragging = true; scrollbar.repaint(); }
            @Override public void mouseReleased(MouseEvent e) { isDragging = false; scrollbar.repaint(); }
        });
    }

    @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
    @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

    private javax.swing.JButton zeroButton() {
        javax.swing.JButton b = new javax.swing.JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override protected void paintThumb(Graphics g, javax.swing.JComponent c, Rectangle rect) {
        if (rect.isEmpty() || !scrollbar.isEnabled()) return;
        
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int alpha = isDragging ? 150 : (isHovering ? 100 : 50);
        int w = isHovering || isDragging ? 10 : 6;
        int xOffset = (rect.width - w) / 2;
        
        g2.setColor(new Color(255, 255, 255, alpha));
        g2.fillRoundRect(rect.x + xOffset, rect.y + 4, w, rect.height - 8, w, w);
        
        g2.dispose();
    }

    @Override protected void paintTrack(Graphics g, javax.swing.JComponent c, Rectangle rect) {
        // Transparent track
    }
}
