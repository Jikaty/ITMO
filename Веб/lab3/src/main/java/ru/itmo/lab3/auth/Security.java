package ru.itmo.lab3.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public final class Security {

    public static final String SESSION_USER = "lab3.sessionUser";

    public static final String CSRF_HEADER = "X-CSRF-Token";

    private Security() {
    }

    public static SessionUser sessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(SESSION_USER);
        return value instanceof SessionUser user ? user : null;
    }

    public static Long userId(HttpServletRequest request) {
        SessionUser user = sessionUser(request);
        return user == null ? null : user.getId();
    }

    public static String username(HttpServletRequest request) {
        SessionUser user = sessionUser(request);
        return user == null ? null : user.getUsername();
    }

    public static Role role(HttpServletRequest request) {
        SessionUser user = sessionUser(request);
        return user == null ? null : user.getRole();
    }

    public static boolean isAdmin(HttpServletRequest request) {
        return Role.ADMIN.equals(role(request));
    }
}
