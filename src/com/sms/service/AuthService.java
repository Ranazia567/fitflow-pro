package com.sms.service;

import com.sms.db.MemberDAO;
import com.sms.db.SettingsDAO;
import com.sms.model.Member;
import com.sms.util.AppConstants;
import com.sms.util.PasswordHasher;

import java.sql.SQLException;
import java.util.prefs.Preferences;

/**
 * Central authentication service for admin and member login.
 */
public class AuthService {

    public enum Role { ADMIN, MEMBER, NONE }

    public record AuthResult(Role role, Member member, String error) {
        public boolean success() { return role != Role.NONE; }
    }

    private final SettingsDAO settings = new SettingsDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final Preferences prefs = Preferences.userRoot().node(AppConstants.PREFS_NODE);

    public AuthResult login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return new AuthResult(Role.NONE, null, "Username and password are required.");
        }

        String trimmedUser = username.trim();

        try {
            if (authenticateAdmin(trimmedUser, password)) {
                return new AuthResult(Role.ADMIN, null, null);
            }

            Member member = memberDAO.findByUsername(trimmedUser);
            if (member != null && PasswordHasher.verify(password, member.getPassword())) {
                migrateMemberPasswordIfNeeded(member, password);
                memberDAO.refreshMembershipStatus(member);
                return new AuthResult(Role.MEMBER, member, null);
            }

            return new AuthResult(Role.NONE, null, "Invalid credentials. Please try again.");
        } catch (SQLException e) {
            return new AuthResult(Role.NONE, null, "Database error: " + e.getMessage());
        }
    }

    private boolean authenticateAdmin(String username, String password) {
        String adminUser = settings.get(AppConstants.KEY_ADMIN_USERNAME, "admin");
        String adminPass = settings.get(AppConstants.KEY_ADMIN_PASSWORD, "admin");

        if (!username.equals(adminUser)) return false;
        if (!PasswordHasher.verify(password, adminPass)) return false;

        if (!PasswordHasher.isHashed(adminPass)) {
            settings.set(AppConstants.KEY_ADMIN_PASSWORD, PasswordHasher.hash(password));
        }
        return true;
    }

    private void migrateMemberPasswordIfNeeded(Member member, String plainPassword) throws SQLException {
        if (!PasswordHasher.isHashed(member.getPassword())) {
            memberDAO.updatePassword(member.getId(), PasswordHasher.hash(plainPassword));
            member.setPassword(PasswordHasher.hash(plainPassword));
        }
    }

    public void saveRememberMe(boolean remember, String username, Role role) {
        prefs.putBoolean(AppConstants.PREFS_REMEMBER, remember);
        if (remember) {
            prefs.put(AppConstants.PREFS_USERNAME, username);
            prefs.put(AppConstants.PREFS_ROLE, role.name());
        } else {
            prefs.remove(AppConstants.PREFS_USERNAME);
            prefs.remove(AppConstants.PREFS_ROLE);
        }
    }

    public boolean isRememberMe() {
        return prefs.getBoolean(AppConstants.PREFS_REMEMBER, false);
    }

    public String getSavedUsername() {
        return prefs.get(AppConstants.PREFS_USERNAME, "");
    }

    public Role getSavedRole() {
        try {
            return Role.valueOf(prefs.get(AppConstants.PREFS_ROLE, Role.NONE.name()));
        } catch (IllegalArgumentException e) {
            return Role.NONE;
        }
    }

    /** Admin password reset — updates credentials in settings. */
    public boolean resetAdminPassword(String username, String newPassword) {
        String err = com.sms.util.Validator.validatePassword(newPassword, true);
        if (err != null || username == null || username.isBlank()) return false;
        settings.set(AppConstants.KEY_ADMIN_USERNAME, username.trim());
        settings.set(AppConstants.KEY_ADMIN_PASSWORD, PasswordHasher.hash(newPassword));
        return true;
    }

    public boolean changeMemberPassword(int memberId, String newPassword) throws SQLException {
        String err = com.sms.util.Validator.validatePassword(newPassword, true);
        if (err != null) return false;
        return memberDAO.updatePassword(memberId, PasswordHasher.hash(newPassword));
    }
}
