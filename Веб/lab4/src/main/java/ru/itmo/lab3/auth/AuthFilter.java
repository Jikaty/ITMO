package ru.itmo.lab3.auth;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@WebFilter(urlPatterns = {"/app/*", "/api/*","/lab4/*"}, dispatcherTypes = DispatcherType.REQUEST)
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "no-referrer");

        String path = req.getRequestURI().substring(req.getContextPath().length());
        SessionUser user = Security.sessionUser(req);

        if (user == null) {
            if (path.startsWith("/api/")) {
                writeJsonError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Требуется аутентификация");
            } else {
                resp.sendRedirect(req.getContextPath() + "/login.xhtml");
            }
            return;
        }

        if (path.startsWith("/app/admin") && !Role.ADMIN.equals(user.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        if (path.startsWith("/app/") && "POST".equalsIgnoreCase(req.getMethod())) {
            String viewState = req.getParameter("jakarta.faces.ViewState");
            if (viewState == null || viewState.isBlank()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }

        if (path.startsWith("/api/") && isMutating(req.getMethod()) && !isCsrfValid(req, user)) {
            writeJsonError(resp, HttpServletResponse.SC_FORBIDDEN, "Неверный CSRF-токен");
            return;
        }

        if ("/lab4".equals(req.getServletPath())) {
            resp.setHeader("Cache-Control", "no-store");
            if (isMutating(req.getMethod()) && !matches(req.getParameter("_csrf"), user)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private static boolean isMutating(String method) {
        return !("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method));
    }

    private static boolean matches(String token, SessionUser user) {
        if (token == null || user.getCsrfToken() == null) {
            return false;
        }
        return MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),
                user.getCsrfToken().getBytes(StandardCharsets.UTF_8));
    }

    private static boolean isCsrfValid(HttpServletRequest req, SessionUser user) {
        return matches(req.getHeader(Security.CSRF_HEADER), user);
    }

    private static void writeJsonError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"ok\":false,\"error\":\"" + message + "\"}");
    }
}
