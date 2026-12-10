package com.codexa.config;

import com.codexa.exception.CodexaException;
import com.codexa.util.CsvRows;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Database {
    private static final Logger LOG = Logger.getLogger(Database.class.getName());
    private static final Properties FILE = loadFile();
    private static boolean ready;

    private Database() {
    }

    public static synchronized void initialize() {
        if (ready) {
            return;
        }
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException ex) {
            LOG.fine("H2 driver not on the classpath; expecting another JDBC driver");
        }
        String url = url();
        if (url.startsWith("jdbc:h2:file:")) {
            try {
                Files.createDirectories(Path.of("data"));
            } catch (IOException ex) {
                throw new CodexaException("Could not create the data directory", ex);
            }
        }
        try (Connection conn = open()) {
            runScript(conn);
            SeedData.seedIfEmpty(conn);
        } catch (CodexaException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new CodexaException("Could not prepare the database", ex);
        }
        ready = true;
        LOG.info("Codexa database is ready");
    }

    public static synchronized void resetForTests() {
        ready = false;
    }

    public static Connection open() throws SQLException {
        String url = url();
        String user = setting("CODEXA_DB_USER", "codexa.db.user", "db.user");
        String password = password();
        if (url.isBlank()) {
            throw new SQLException("Database URL is not configured");
        }
        if (url.startsWith("jdbc:mysql:") && password.isBlank()) {
            throw new SQLException("Set CODEXA_DB_PASSWORD. Refusing a MySQL connection that would rely on a hardcoded password.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static void runScript(Connection conn) throws IOException, SQLException {
        InputStream in = Database.class.getResourceAsStream("/schema.sql");
        if (in == null) {
            throw new IOException("schema.sql is missing from the classpath");
        }
        StringBuilder statement = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                statement.append(line).append('\n');
                if (trimmed.endsWith(";")) {
                    String sql = statement.toString().trim();
                    sql = sql.substring(0, sql.length() - 1);
                    try (Statement st = conn.createStatement()) {
                        st.execute(sql);
                    }
                    statement.setLength(0);
                }
            }
        }
    }

    private static String url() {
        return setting("CODEXA_DB_URL", "codexa.db.url", "db.url");
    }

    private static String password() {
        String fromEnv = System.getenv("CODEXA_DB_PASSWORD");
        if (fromEnv != null) {
            return fromEnv;
        }
        String fromProperty = System.getProperty("codexa.db.password");
        if (fromProperty != null) {
            return fromProperty;
        }
        return FILE.getProperty("db.password", "");
    }

    private static String setting(String env, String systemProperty, String fileKey) {
        String fromEnv = System.getenv(env);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        String fromProperty = System.getProperty(systemProperty);
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty.trim();
        }
        return FILE.getProperty(fileKey, "").trim();
    }

    private static Properties loadFile() {
        Properties properties = new Properties();
        try (InputStream in = Database.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException ex) {
            LOG.log(Level.WARNING, "Could not read application.properties", ex);
        }
        return properties;
    }

    static String[] csvCells(String line) {
        return CsvRows.parseLine(line);
    }
}
