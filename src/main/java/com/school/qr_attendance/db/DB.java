package com.school.qr_attendance.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.ZoneId;
import java.util.Map;

public class DB {
    private static final Map<String, String> ENV = loadEnv();

    private static final String URL = getEnv("DB_URL");
    private static final String USER = getEnv("DB_USER");
    private static final String PASS = getEnv("DB_PASSWORD");

    private static Map<String, String> loadEnv() {
        Path envPath = Path.of(".env");
        if (Files.exists(envPath)) {
            try {
                return Files.readAllLines(envPath).stream()
                        .map(String::trim)
                        .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                        .filter(line -> line.contains("="))
                        .map(line -> line.split("=", 2))
                        .filter(parts -> parts.length == 2)
                        .collect(java.util.stream.Collectors.toMap(
                                parts -> parts[0].trim(),
                                parts -> parts[1].trim().replaceAll("^\"|\"$|^'|'$", "")));
            } catch (IOException ignored) {}
        }
        return Map.of();
    }

    private static String getEnv(String key) {
        String val = System.getenv(key);
        if (val != null && !val.isBlank()) return val;
        val = ENV.get(key);
        if (val == null || val.isBlank()) {
            throw new IllegalStateException("Missing required env: " + key + " (set in .env or environment)");
        }
        return val;
    }

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL, USER, PASS);
        try {
            c.createStatement().execute("SET SESSION time_zone = '" + ZoneId.systemDefault().getId().replace("'", "''") + "'");
        } catch (SQLException ignored) {
            // use connection default if session TZ not supported
        }
        return c;
    }
}
