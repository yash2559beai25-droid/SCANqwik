package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC driver loading and MySQL Connection creation via DriverManager.
 * Syllabus: Lect. 17-18 (JDBC architecture, drivers, URL, DriverManager, Connection).
 */
public final class DBConnection {

    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/scanqwik?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_SERVER_URL =
            "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "root";

    private static final Properties props = new Properties();
    private static boolean driverLoaded = false;

    static {
        loadProperties();
        loadDriver();
    }

    private DBConnection() {
    }

    private static void loadProperties() {
        try (FileInputStream fis = new FileInputStream("db.properties")) {
            props.load(fis);
        } catch (IOException ignored) {
            // Fall back to defaults if db.properties is not in working directory
        }
    }

    private static void loadDriver() {
        String driverClass = props.getProperty("db.driver", DEFAULT_DRIVER).trim();
        try {
            Class.forName(driverClass);
            driverLoaded = true;
        } catch (ClassNotFoundException e) {
            driverLoaded = false;
            System.err.println("[JDBC] MySQL Driver not found (" + driverClass + "). "
                    + "Ensure mysql-connector-j JAR is in lib/ and on the classpath.");
        }
    }

    public static boolean isDriverLoaded() {
        return driverLoaded;
    }

    public static String getUrl() {
        return props.getProperty("db.url", DEFAULT_URL).trim();
    }

    public static String getServerUrl() {
        return props.getProperty("db.serverUrl", DEFAULT_SERVER_URL).trim();
    }

    public static String getUser() {
        return props.getProperty("db.user", DEFAULT_USER).trim();
    }

    public static String getPassword() {
        return props.getProperty("db.password", DEFAULT_PASSWORD);
    }

    /**
     * Opens a Connection to the configured scanqwik database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getUrl(), getUser(), getPassword());
    }

    /**
     * Opens a Connection to the MySQL server (without selecting a schema),
     * used to create the scanqwik database if it does not exist yet.
     */
    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(getServerUrl(), getUser(), getPassword());
    }
}
