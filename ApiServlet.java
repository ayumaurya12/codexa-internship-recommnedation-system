package com.codexa.servlet;

import com.codexa.exception.AuthException;
import com.codexa.exception.CodexaException;
import com.codexa.exception.ValidationException;
import com.codexa.util.Json;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class ApiServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(ApiServlet.class.getName());

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            super.service(req, resp);
        } catch (ValidationException ex) {
            Web.json(resp, 400, Json.error(ex.getMessage()));
        } catch (AuthException ex) {
            Web.json(resp, ex.status(), Json.error(ex.getMessage()));
        } catch (CodexaException ex) {
            LOG.log(Level.SEVERE, "Request failed", ex);
            Web.json(resp, 500, Json.error("Something went wrong. Please try again."));
        } catch (RuntimeException ex) {
            LOG.log(Level.SEVERE, "Unexpected request failure", ex);
            Web.json(resp, 500, Json.error("Something went wrong. Please try again."));
        }
    }
}
