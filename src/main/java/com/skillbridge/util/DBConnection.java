package com.skillbridge.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Reusable JDBC connection utility for both the SkillBridge Web App and Swing Admin App.
 * Reads configuration from classpath db.properties with system property / env overrides.
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3307/skillbridge_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String url;
    private static final String user;
    private static final String password;

    static {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load db.properties, using default DB settings: " + e.getMessage());
        }

        url = resolveSetting("SKILLBRIDGE_DB_URL", "skillbridge.db.url",
                props.getProperty("db.url", DEFAULT_URL));
        user = resolveSetting("SKILLBRIDGE_DB_USER", "skillbridge.db.user",
                props.getProperty("db.user", DEFAULT_USER));
        password = resolveSetting("SKILLBRIDGE_DB_PASSWORD", "skillbridge.db.password",
                props.getProperty("db.password", DEFAULT_PASSWORD));

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL Connector/J driver not found on classpath.", e);
        }
    }

    private DBConnection() {
    }

    private static String resolveSetting(String envKey, String sysPropKey, String fallback) {
        String sysVal = System.getProperty(sysPropKey);
        if (sysVal != null && !sysVal.isEmpty()) {
            return sysVal;
        }
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isEmpty()) {
            return envVal;
        }
        return fallback != null ? fallback : "";
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static String getUrl() {
        return url;
    }

    public static String getUser() {
        return user;
    }

    public static void closeQuietly(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception ignored) {
                // Intentionally ignored during cleanup
            }
        }
    }

    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        closeQuietly(rs);
        closeQuietly(stmt);
        closeQuietly(conn);
    }

    public static void close(Connection conn, Statement stmt) {
        closeQuietly(stmt);
        closeQuietly(conn);
    }
}
