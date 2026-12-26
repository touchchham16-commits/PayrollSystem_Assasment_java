package payroll;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // ===== ១. ការកំណត់ Server និង Database =====
    private static final String SERVER   = getEnvOrDefault("PAYROLL_DB_SERVER",   "localhost\\SQLEXPRESS");
    private static final String PORT     = getEnvOrDefault("PAYROLL_DB_PORT",     "1433");
    private static final String DATABASE = getEnvOrDefault("PAYROLL_DB_NAME",     "PayrollDB");
    private static final String USER     = getEnvOrDefault("PAYROLL_DB_USER",     "sa");
    private static final String PASSWORD = getEnvOrDefault("PAYROLL_DB_PASSWORD", "admin123");

    private static final String URL =
            "jdbc:sqlserver://" + SERVER + ":" + PORT + ";"
          + "databaseName=" + DATABASE + ";"
          + "encrypt=true;"
          + "trustServerCertificate=true;"
          + "loginTimeout=10;";

    // ===== ២. អថេរ Static =====
    private static Connection connection = null;
    private static boolean driverLoaded = false;

    // ===== ៣. Load Driver ម្តងតែប៉ុណ្ណោះ =====
    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            driverLoaded = true;
            System.out.println("[DBConnection] SQL Server JDBC Driver loaded.");
        } catch (ClassNotFoundException e) {
            driverLoaded = false;
            System.err.println("[DBConnection] JDBC Driver not found: " + e.getMessage());
        }
    }

    private DBConnection() {} // មិនឱ្យ new

    // ===== ៤. getConnection() — ប្រើ Connection តែមួយ (Singleton) =====
    public static Connection getConnection() throws SQLException {
        if (!driverLoaded) {
            throw new SQLException("JDBC Driver not loaded. Add mssql-jdbc.jar to Libraries.");
        }
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[DBConnection] New connection opened to " + DATABASE);
        }
        return connection;
    }

    // ===== ៥. getNewConnection() — បង្កើត Connection ថ្មី (សម្រាប់ try-with-resources) =====
    public static Connection getNewConnection() throws SQLException {
        if (!driverLoaded) {
            throw new SQLException("JDBC Driver not loaded. Add mssql-jdbc.jar to Libraries.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ===== ៦. ពិនិត្យការភ្ជាប់ =====
    public static boolean testConnection() {
        try {
            Connection c = getConnection();
            boolean ok = c != null && !c.isClosed();
            if (ok) {
                System.out.println("[DBConnection] Connected to " + DATABASE + " @ " + SERVER);
            }
            return ok;
        } catch (SQLException e) {
            System.err.println("[DBConnection] DB connection failed: " + e.getMessage());
            System.err.println("[DBConnection] សូមពិនិត្យ:");
            System.err.println("  • SQL Server កំពុង RUNNING");
            System.err.println("  • Server: " + SERVER + ":" + PORT);
            System.err.println("  • Database: " + DATABASE);
            System.err.println("  • User: " + USER);
            System.err.println("  • TCP/IP Port 1433 បើក");
            System.err.println("  • SQL Server Authentication Mode បើក");
            return false;
        }
    }

    // ===== ៧. ពិនិត្យស្ថានភាព =====
    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // ===== ៨. Reconnect (បើ Connection ដាច់) =====
    public static void reconnect() {
        close();
        try {
            getConnection();
            System.out.println("[DBConnection] Reconnected.");
        } catch (SQLException e) {
            System.err.println("[DBConnection] Reconnect failed: " + e.getMessage());
        }
    }

    // ===== ៩. បិទ Connection =====
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DBConnection] Connection closed.");
            }
        } catch (SQLException ignored) {}
        connection = null;
    }

    // ===== ១០. ព័ត៌មាន Connection (Debug) =====
    public static String getConnectionInfo() {
        return "Server=" + SERVER
             + ", Port=" + PORT
             + ", DB=" + DATABASE
             + ", User=" + USER
             + ", Driver=" + (driverLoaded ? "OK" : "MISSING")
             + ", Connected=" + isConnected();
    }

    // ===== Helper: អាន Env Variable =====
    private static String getEnvOrDefault(String key, String def) {
        String v = System.getenv(key);
        return (v != null && !v.trim().isEmpty()) ? v.trim() : def;
    }
}