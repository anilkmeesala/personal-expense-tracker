package com.expensetracker.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class to initialize database schemas.
 */
public class SchemaInitializer {

    private static final Logger logger = LoggerFactory.getLogger(SchemaInitializer.class);

    /**
     * Initialize SQLite schema.
     */
    public static void initializeSQLite(Connection connection) throws Exception {
        executeScript(connection, "schema-sqlite.sql");
        logger.info("SQLite schema initialized successfully");
    }

    /**
     * Initialize MySQL schema.
     */
    public static void initializeMySQL(Connection connection) throws Exception {
        executeScript(connection, "schema-mysql.sql");
        logger.info("MySQL schema initialized successfully");
    }

    private static void executeScript(Connection connection, String scriptName) throws Exception {
        try (InputStream inputStream = SchemaInitializer.class.getClassLoader().getResourceAsStream(scriptName);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
             Statement statement = connection.createStatement()) {

            if (inputStream == null) {
                throw new IOException("Script file not found: " + scriptName);
            }

            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("--")) {
                    sql.append(line).append(" ");
                    if (line.endsWith(";")) {
                        String sqlStatement = sql.toString().trim();
                        if (!sqlStatement.isEmpty()) {
                            try {
                                statement.execute(sqlStatement);
                            } catch (SQLException e) {
                                // Log but continue for statements that might fail (e.g., CREATE IF NOT EXISTS)
                                logger.warn("Failed to execute SQL: {}", sqlStatement, e);
                            }
                        }
                        sql.setLength(0);
                    }
                }
            }
        } catch (IOException | SQLException e) {
            logger.error("Error executing schema script: {}", scriptName, e);
            throw new Exception("Failed to initialize schema", e);
        }
    }
}