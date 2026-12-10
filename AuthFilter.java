package com.codexa.filter;

import com.codexa.exception.AuthException;
import com.codexa.servlet.Web;
import com.codexa.util.Json;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

public final class AuthFilter extends HttpFilter {
    private static final Set<String> PUBLIC = Set.of(
            "POST /api/auth/login",
            "POST /api/auth/register",
            "GET /api/auth/me",
            "POST /api/auth/logout",
            "GET /api/health"
    );

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        try {
            String method = req.getMethod();
            if ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method)) {
                Web.checkOrigin(req);
            }
            String key = method + " " + Web.path(req);
            if (!PUBLIC.contains(key) && Web.current(req) == null) {
                Web.json(resp, 401, Json.error("Sign in to continue"));
                return;
            }
            chain.doFilter(req, resp);
        } catch (AuthException ex) {
            Web.json(resp, ex.status(), Json.error(ex.getMessage()));
        }
    }
}
