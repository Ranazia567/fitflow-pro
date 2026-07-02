package com.sms.model;

import com.sms.db.MemberDAO;
import com.sms.util.AppConstants;
import com.sms.util.AppLogger;

import java.sql.SQLException;

/**
 * In-memory session state for the currently logged-in user.
 */
public final class Session {

    private static Member currentUser;
    private static boolean isAdmin;

    private Session() {}

    public static void login(Member member, boolean admin) {
        currentUser = member;
        isAdmin = admin;
    }

    public static void logout() {
        currentUser = null;
        isAdmin = false;
    }

    public static Member getCurrentUser() {
        return currentUser;
    }

    public static boolean isAdmin() {
        return isAdmin;
    }

    public static boolean isMember() {
        return currentUser != null && !isAdmin;
    }

    /** Re-loads member from DB and refreshes membership status. */
    public static void refreshCurrentUser() {
        if (currentUser == null || isAdmin) return;
        try {
            MemberDAO dao = new MemberDAO();
            Member fresh = dao.findById(currentUser.getId());
            if (fresh != null) {
                dao.refreshMembershipStatus(fresh);
                currentUser = fresh;
            }
        } catch (SQLException ex) {
            AppLogger.warn("Could not refresh session user", ex);
        }
    }

    public static boolean isMembershipExpired() {
        return currentUser != null && !isAdmin
                && AppConstants.STATUS_EXPIRED.equals(currentUser.getCalculatedStatus());
    }
}
