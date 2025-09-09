package com.expensetracker.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection manager supporting SQLite and MySQL.
 */
public class DatabaseManager {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);

    private static DatabaseManager instance;
    private Connection connection;
    private String dbType;

    private DatabaseManager() {
        initializeConnection();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void initializeConnection() {
        Properties props = loadProperties();
        dbType = props.getProperty("db.type", "sqlite");

        try {
            if ("mysql".equalsIgnoreCase(dbType)) {
                setupMySQLConnection(props);
            } else {
                setupSQLiteConnection(props);
            }
            logger.info("Database connection established successfully. Type: {}", dbType);
        } catch (SQLException e) {
            logger.error("Failed to establish database connection", e);
            throw new RuntimeException("Database connection failed", e);
        }
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                // Default properties
                props.setProperty("db.type", "sqlite");
                props.setProperty("db.sqlite.path", "expense_tracker.db");
                props.setProperty("db.mysql.url", "jdbc:mysql://localhost:3306/expense_tracker");
                props.setProperty("db.mysql.username", "root");
                props.setProperty("db.mysql.password", "");
            }
        } catch (IOException e) {
            logger.warn("Could not load application.properties, using defaults", e);
        }
        return props;
    }

    private void setupSQLiteConnection(Properties props) throws SQLException {
        String dbPath = props.getProperty("db.sqlite.path", "expense_tracker.db");
        String url = "jdbc:sqlite:" + dbPath;
        connection = DriverManager.getConnection(url);
        initializeSQLiteSchema();
    }

    private void setupMySQLConnection(Properties props) throws SQLException {
        String url = props.getProperty("db.mysql.url");
        String username = props.getProperty("db.mysql.username");
        String password = props.getProperty("db.mysql.password");

        connection = DriverManager.getConnection(url, username, password);
        initializeMySQLSchema();
    }

    private void initializeSQLiteSchema() {
        try {
            SchemaInitializer.initializeSQLite(connection);
        } catch (Exception e) {
            logger.error("Failed to initialize SQLite schema", e);
        }
    }

    private void initializeMySQLSchema() {
        try {
            SchemaInitializer.initializeMySQL(connection);
        } catch (Exception e) {
            logger.error("Failed to initialize MySQL schema", e);
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                initializeConnection();
            }
        } catch (SQLException e) {
            logger.error("Connection is closed, reinitializing", e);
            initializeConnection();
        }
        return connection;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }

    public String getDbType() {
        return dbType;
    }
}