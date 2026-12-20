package Model;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Single shared access point to the MySQL database (Singleton pattern).
 *
 * Connection settings are never hard-coded. They are read, in this order, from:
 * 1. environment variables MOVIECRITICS_DB_URL, MOVIECRITICS_DB_USER, MOVIECRITICS_DB_PASSWORD
 * 2. a db.properties file in the working directory (see db.properties.example)
 * 3. a db.properties file on the classpath
 * If no URL is given, jdbc:mysql://localhost:3306/moviecritics is used.
 *
 * @author elifa
 */
public class DatabaseManager {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/moviecritics";

    private static DatabaseManager instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private DatabaseManager() {
        Properties fileProps = loadProperties();
        this.url = setting("MOVIECRITICS_DB_URL", fileProps, "db.url", DEFAULT_URL);
        this.user = setting("MOVIECRITICS_DB_USER", fileProps, "db.user", "root");
        this.password = setting("MOVIECRITICS_DB_PASSWORD", fileProps, "db.password", "");
        connect();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            System.err.println("Reconnection failed: " + e.getMessage());
        }
        return connection;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Could not close connection: " + e.getMessage());
            }
        }
    }

    private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to MySQL at " + url);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage()
                    + " (check db.properties or the MOVIECRITICS_DB_* environment variables)");
        }
    }

    private static String setting(String envName, Properties props, String key, String fallback) {
        String env = System.getenv(envName);
        if (env != null && !env.isBlank()) {
            return env;
        }
        return props.getProperty(key, fallback);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        Path local = Path.of("db.properties");
        try {
            if (Files.exists(local)) {
                try (InputStream in = Files.newInputStream(local)) {
                    props.load(in);
                }
            } else {
                try (InputStream in = DatabaseManager.class.getClassLoader().getResourceAsStream("db.properties")) {
                    if (in != null) {
                        props.load(in);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read db.properties: " + e.getMessage());
        }
        return props;
    }
}
