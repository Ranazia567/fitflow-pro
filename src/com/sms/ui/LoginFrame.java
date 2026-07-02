package com.sms.ui;

import com.sms.model.Session;
import com.sms.service.AuthService;
import com.sms.util.AppConstants;
import com.sms.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginFrame extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JCheckBox chkRemember;
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle(AppConstants.APP_NAME + " — Login");
        setSize(420, 580);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        FrameUtils.installExitConfirmation(this);
        buildUI();
        loadRememberMe();
    }

    private void buildUI() {
        JPanel root = FrameUtils.createGlassRoot();

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(10, 10, 0, 10));
        JButton btnClose = FrameUtils.createCloseButton(this);
        header.add(btnClose, BorderLayout.EAST);
        FrameUtils.enableDrag(this, header);
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(20, 40, 40, 40));

        JLabel logo = UITheme.label(AppConstants.APP_NAME, UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(logo);

        JLabel subtitle = UITheme.label("Premium Gym Management", UITheme.FONT_SUBHEAD, UITheme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(subtitle);
        content.add(Box.createVerticalStrut(40));

        txtUser = UITheme.styledTextField("Username");
        txtUser.setMaximumSize(new Dimension(400, 48));
        txtUser.getAccessibleContext().setAccessibleName("Username");
        content.add(txtUser);
        content.add(Box.createVerticalStrut(16));

        txtPass = UITheme.styledPasswordField("Password");
        txtPass.setMaximumSize(new Dimension(400, 48));
        txtPass.getAccessibleContext().setAccessibleName("Password");
        KeyAdapter enterKey = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        };
        txtPass.addKeyListener(enterKey);
        txtUser.addKeyListener(enterKey);
        content.add(txtPass);
        content.add(Box.createVerticalStrut(12));

        chkRemember = new JCheckBox("Remember me");
        chkRemember.setOpaque(false);
        chkRemember.setFont(UITheme.FONT_BODY);
        chkRemember.setForeground(UITheme.TEXT_SECONDARY);
        chkRemember.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(chkRemember);
        content.add(Box.createVerticalStrut(24));

        JButton btnLogin = UITheme.gradientButton("Login to FitFlow", UITheme.GRAD_START, UITheme.GRAD_END);
        btnLogin.setMaximumSize(new Dimension(400, 48));
        btnLogin.addActionListener(e -> handleLogin());
        getRootPane().setDefaultButton(btnLogin);
        content.add(btnLogin);
        content.add(Box.createVerticalStrut(16));

        JLabel forgot = UITheme.label("Forgot password? Contact your trainer.", UITheme.FONT_SMALL, UITheme.ACCENT_PRIMARY);
        forgot.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgot.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(LoginFrame.this,
                        "Password reset is handled by your gym administrator.\nPlease contact your trainer for assistance.",
                        "Password Reset", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        content.add(forgot);

        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void loadRememberMe() {
        if (authService.isRememberMe()) {
            chkRemember.setSelected(true);
            txtUser.setText(authService.getSavedUsername());
            txtUser.setForeground(UITheme.TEXT_PRIMARY);
        }
    }

    private void handleLogin() {
        String user = UITheme.fieldText(txtUser, "Username");
        String pass = new String(txtPass.getPassword());

        AuthService.AuthResult result = authService.login(user, pass);
        if (!result.success()) {
            JOptionPane.showMessageDialog(this, result.error(), "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        authService.saveRememberMe(chkRemember.isSelected(), user, result.role());
        txtPass.setText("");

        if (result.role() == AuthService.Role.ADMIN) {
            Session.login(null, true);
            new AdminMainFrame().setVisible(true);
        } else {
            Session.login(result.member(), false);
            new MemberMainFrame().setVisible(true);
        }
        dispose();
    }
}
