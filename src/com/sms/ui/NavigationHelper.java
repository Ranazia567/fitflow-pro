package com.sms.ui;

import com.sms.model.Session;

import javax.swing.*;

/**
 * Shared navigation utilities — logout, return to login.
 */
public final class NavigationHelper {

    private NavigationHelper() {}

    public static void logout(JFrame currentFrame) {
        int confirm = JOptionPane.showConfirmDialog(
                currentFrame,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        Session.logout();
        currentFrame.dispose();
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
