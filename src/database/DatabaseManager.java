/*
 * Campus Lost and Found System
 * Team members:
 *   - Mohamed Mabrouk - [25102402]
 *   - Abdullah Ibrahim - [25102335]
 *   - Jana Ibrahim - [25102376]
 *   - Rodina Ayman - [25102337]
 *   - Youssef Nasr - [25102386]
 *   - Farah Tawfik - [25100243]
 *
 * Developed by: Mohamed (database).
 * Storage only: searching an item by ID uses the BST (ItemBST), no SQL query.
 * Library used: 
 *          - SQLite JDBC driver (sqlite-jdbc.jar in lib/)
 * If the driver is not on the classpath the system still runs in memory-only mode.
 */
package database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import structures.MyList;

public class DatabaseManager {

    /** Turns one row of a query result into an object. */
    public interface RowReader<T> {
        T read(ResultSet rs) throws SQLException;
    }

    private Connection connection;
    private String lastError = "";
    private final String dbPath;

    /** Open the database file (create it if missing) and create the tables if they do not exist. */
    public DatabaseManager(String dbPath) {
        this.dbPath = dbPath;
        try {
            File parent = new File(dbPath).getAbsoluteFile().getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            createTables();
        } catch (SQLException e) {
            connection = null;
            lastError = describe(e);
        }
    }

    /** Tables: items, claims, missing_reports, status_events. */
    public void createTables() {
        executeUpdate("CREATE TABLE IF NOT EXISTS items (item_id INTEGER PRIMARY KEY, description TEXT NOT NULL, category TEXT, date_found TEXT, location TEXT, status TEXT NOT NULL)");
        executeUpdate("CREATE TABLE IF NOT EXISTS claims (claim_id INTEGER PRIMARY KEY, item_id INTEGER NOT NULL, claimant_name TEXT, contact TEXT, identifying_details TEXT, date_submitted TEXT, status TEXT NOT NULL, reviewed_by TEXT, date_reviewed TEXT)");
        executeUpdate("CREATE TABLE IF NOT EXISTS missing_reports (report_id INTEGER PRIMARY KEY, owner_name TEXT, contact TEXT, description TEXT, category TEXT, approx_date TEXT, location TEXT, identifying_details TEXT)");
        executeUpdate("CREATE TABLE IF NOT EXISTS status_events (event_id INTEGER PRIMARY KEY, item_id INTEGER NOT NULL, timestamp TEXT, actor TEXT, action TEXT, old_status TEXT, new_status TEXT, note TEXT)");
    }

    public boolean isConnected() { 
        return connection != null; 
    }

    public Connection getConnection() { 
        return connection; 
    }

    public String getDbPath() { 
        return dbPath; 
    }

    /** Text of the last error ("" when everything is fine). */
    public String getLastError() { 
        return lastError; 
    }

    /**
     * Run an INSERT / UPDATE / DELETE / CREATE statement.
     * Parameters: null, Integer or anything else (stored as text).
     * Returns the number of rows changed, or -1 when something went wrong.
     */
    public int executeUpdate(String sql, Object... params) {
        if (connection == null) return -1;
        
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            lastError = describe(e);
            return -1;
        }
    }

    /** Run a SELECT and turn every row into an object. This Never returns null. */
    public <T> MyList<T> query(String sql, RowReader<T> reader, Object... params) {
        MyList<T> result = new MyList<T>();
        if (connection == null) return result;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(reader.read(rs));
            }
        } catch (SQLException e) {
            lastError = describe(e);
        }
        return result;
    }

    public void close() {
        if (connection != null) {
            try { 
                connection.close(); 
            } 
            catch (SQLException e) { 
                lastError = describe(e); 
            }
            connection = null;
        }
    }

    private void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p == null) ps.setNull(i + 1, Types.VARCHAR);
            else if (p instanceof Integer) ps.setInt(i + 1, ((Integer) p).intValue());
            else ps.setString(i + 1, p.toString());
        }
    }

    private static String describe(SQLException e) {
        String m = String.valueOf(e.getMessage());
        if (m.contains("No suitable driver"))
            return "SQLite driver not found. Please make sure sqlite-jdbc.jar is in the lib/ folder and on the classpath.";
        return m;
    }
}
