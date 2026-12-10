package com.codexa.servlet;

import com.codexa.dao.UserDao;
import com.codexa.engine.Engines;
import com.codexa.exception.AuthException;
import com.codexa.exception.ValidationException;
import com.codexa.model.Role;
import com.codexa.model.User;
import com.codexa.util.InputRules;
import com.codexa.util.Json;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public final class AuthServlet extends ApiServlet {
    private final UserDao users = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"/me".equals(req.getPathInfo())) {
            throw new ValidationException("Unknown route");
        }
        User user = Web.current(req);
        String body = user == null ? "{\"user\":null}" : "{\"user\":" + Web.userJson(user) + "}";
        Web.json(resp, 200, body);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            Web.json(resp, 200, "{\"ok\":true}");
            return;
        }
        Map<String, Object> json = Json.parseObject(Web.body(req));
        if ("/login".equals(path)) {
            String email = InputRules.email(Json.text(json, "email"));
            String password = Json.text(json, "password");
            if (password.isBlank()) {
                throw new ValidationException("Password is required");
            }
            User user = users.authenticate(email, password)
                    .orElseThrow(() -> new AuthException("Invalid email or password"));
            Web.signIn(req, user);
            Web.json(resp, 200, "{\"user\":" + Web.userJson(user) + "}");
            return;
        }
        if ("/register".equals(path)) {
            register(json, req, resp);
            return;
        }
        throw new ValidationException("Unknown route");
    }

    private void register(Map<String, Object> json, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = InputRules.name(Json.text(json, "name"));
        String email = InputRules.email(Json.text(json, "email"));
        String password = InputRules.password(Json.text(json, "password"));
        Role role = parseRole(Json.text(json, "role"));
        User user = users.register(name, email, password, role);
        if (role == Role.STUDENT) {
            users.saveProfile(
                    user.id(),
                    InputRules.label(Json.text(json, "domain"), "Domain", 80),
                    InputRules.experience(Json.text(json, "experience")),
                    InputRules.work(Json.text(json, "workPreference")),
                    InputRules.label(Json.text(json, "location"), "Location", 80),
                    InputRules.optional(Json.text(json, "college"), "College", 160),
                    InputRules.optional(Json.text(json, "bio"), "Bio", 500),
                    InputRules.skills(Json.stringList(json, "skills"), 1));
        }
        Web.signIn(req, user);
        Engines.shared().invalidate(user.id());
        Web.json(resp, 201, "{\"user\":" + Web.userJson(user) + "}");
    }

    private static Role parseRole(String raw) {
        try {
            return Role.parse(raw);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException("Role must be STUDENT or RECRUITER");
        }
    }
}
