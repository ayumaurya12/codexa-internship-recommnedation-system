package com.codexa.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public final class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        Database.initialize();
        event.getServletContext().log("Codexa started");
    }
}
