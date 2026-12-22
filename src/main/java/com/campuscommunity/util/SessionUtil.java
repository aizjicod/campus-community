package com.campuscommunity.util;

import com.campuscommunity.model.User;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/** The one place that knows how the logged-in user is stored in the session. */
public final class SessionUtil {

    /** In a JSP: ${sessionScope.currentUser} */
    public static final String CURRENT_USER = "currentUser";

    private SessionUtil() {
    }

    /** Returns the logged-in user, or null for a visitor. */
    public static User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute(CURRENT_USER);
    }

    /** Call this after the password has been verified. */
    public static void login(HttpServletRequest request, User user) {
        user.setPasswordHash(null); // The session never needs the hash.
        request.getSession(true);
        request.changeSessionId(); // Prevents session fixation.
        request.getSession().setAttribute(CURRENT_USER, user);
    }

    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
