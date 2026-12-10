package com.codexa.servlet;

import com.codexa.exception.AuthException;
import com.codexa.model.Role;
import com.codexa.model.User;
import com.codexa.util.Json;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class Web {
    public static final String USER_ID = "userId";
    public static final String USER_NAME = "userName";
    public static final String USER_EMAIL = "userEmail";
    public static final String USER_ROLE = "userRole";

    private Web() {
    }

    public static void json(HttpServletResponse resp, int status, String body) throws IOException {
        resp.setStatus(status);
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write(body);
    }

    public static String body(HttpServletRequest req) throws IOException {
        byte[] bytes = req.getInputStream().readNBytes(20_001);
        if (bytes.length > 20_000) {
            throw new com.codexa.exception.ValidationException("Request is too large");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static void signIn(HttpServletRequest req, User user) {
        HttpSession session = req.getSession(true);
        session.setAttribute(USER_ID, user.id());
        session.setAttribute(USER_NAME, user.name());
        session.setAttribute(USER_EMAIL, user.email());
        session.setAttribute(USER_ROLE, user.role().name());
    }

    public static User current(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute(USER_ID) == null) {
            return null;
        }
        int id = (Integer) session.getAttribute(USER_ID);
        String name = (String) session.getAttribute(USER_NAME);
        String email = (String) session.getAttribute(USER_EMAIL);
        Role role = Role.parse((String) session.getAttribute(USER_ROLE));
        return User.of(id, name, email, role);
    }

    public static User require(HttpServletRequest req) {
        User user = current(req);
        if (user == null) {
            throw new AuthException("Sign in to continue");
        }
        return user;
    }

    public static void checkOrigin(HttpServletRequest req) {
        String origin = req.getHeader("Origin");
        if (origin == null || origin.isBlank() || "null".equals(origin)) {
            return;
        }
        String host = req.getHeader("Host");
        if (host == null || host.isBlank()) {
            throw new AuthException(403, "Cross-origin request blocked");
        }
        String expected = req.getScheme() + "://" + host;
        if (!origin.equalsIgnoreCase(expected)) {
            throw new AuthException(403, "Cross-origin request blocked");
        }
    }

    public static String path(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String context = req.getContextPath();
        if (context != null && !context.isEmpty() && uri.startsWith(context)) {
            return uri.substring(context.length());
        }
        return uri;
    }

    public static String userJson(User user) {
        return new Json.Obj()
                .put("id", user.id())
                .put("name", user.name())
                .put("email", user.email())
                .put("role", user.role().name())
                .put("dashboardTitle", user.dashboardTitle())
                .build();
    }
}
