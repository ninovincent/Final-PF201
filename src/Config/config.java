package Config;

import java.sql.*;
import java.util.List;
import java.util.Map;

/**
 * Database Configuration Class
 * Handles database connection and basic CRUD operations
 * 
 * @author Parking Toll System
 * @version 1.0
 */
public class config {
    
    // Database connection constants
    private static final String DB_NAME = "parking_system.db";
    private static final String DRIVER = "org.sqlite.JDBC";
    
    /**
     * Establish database connection
     * @return Connection object or null if failed
     */
    public static Connection connectDB() {
        Connection con = null;
        try {
            Class.forName(DRIVER);
            String dbPath = new java.io.File(DB_NAME).getAbsolutePath();
            con = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            
            // Enable foreign key constraints
            try (Statement s = con.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
            }
            
            System.out.println("Database connection successful!");
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
        return con;
    }

    /**
     * Add a new record to database
     * @param sql SQL INSERT statement
     * @param values Values to insert
     */
    public void addRecord(String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameters
            for (int i = 0; i < values.length; i++) {
                if (values[i] instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) values[i]);
                } else if (values[i] instanceof Double) {
                    pstmt.setDouble(i + 1, (Double) values[i]);
                } else if (values[i] instanceof Float) {
                    pstmt.setFloat(i + 1, (Float) values[i]);
                } else if (values[i] instanceof Long) {
                    pstmt.setLong(i + 1, (Long) values[i]);
                } else if (values[i] instanceof Boolean) {
                    pstmt.setBoolean(i + 1, (Boolean) values[i]);
                } else {
                    pstmt.setString(i + 1, values[i].toString());
                }
            }

            pstmt.executeUpdate();
                System.out.println("Record added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding record: " + e.getMessage());
        }
    }

    /**
     * Fetch records from database
     * @param sqlQuery SQL SELECT statement
     * @param values Parameters for the query
     * @return List of records as Map objects
     */
    public java.util.List<java.util.Map<String, Object>> fetchRecords(String sqlQuery, Object... values) {
        java.util.List<java.util.Map<String, Object>> records = new java.util.ArrayList<>();

        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {
            
            // Set parameters
                    for (int i = 0; i < values.length; i++) {
                        pstmt.setObject(i + 1, values[i]);
                }

                try (ResultSet rs = pstmt.executeQuery()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    while (rs.next()) {
                        java.util.Map<String, Object> row = new java.util.HashMap<>();
                        for (int i = 1; i <= columnCount; i++) {
                            row.put(metaData.getColumnName(i), rs.getObject(i));
                        }
                        records.add(row);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching records: " + e.getMessage());
        }

        return records;
    }

    /**
     * Update/Delete records in database
     * @param sql SQL UPDATE/DELETE statement
     * @param params Parameters for the statement
     * @return Number of affected rows
     */
    public int updateRecord(String sql, Object... params) {
        int affected = 0;
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // Set parameters
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            
            affected = pstmt.executeUpdate();
            System.out.println("Record updated successfully! Rows affected: " + affected);
        } catch (SQLException e) {
            System.out.println("Error updating record: " + e.getMessage());
        }
            return affected;
        }
        
    /**
     * Display records in a formatted table
     * @param sqlQuery SQL SELECT statement
     * @param headers Column headers for display
     * @param columns Column names to display
     * @param values Parameters for the query
     */
    public void viewRecords(String sqlQuery, String[] headers, String[] columns, Object... values) {
        if (headers.length != columns.length) {
            System.out.println("Error: Mismatch between headers and columns.");
            return;
        }
        
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {
            
            // Set parameters
            for (int i = 0; i < values.length; i++) {
                pstmt.setObject(i + 1, values[i]);
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                // Print header
                
                System.out.print("| ");
                for (String header : headers) {
                    System.out.printf("%-15s | ", header);
                }
                System.out.println();
                
                
                // Print data rows
                while (rs.next()) {
                    System.out.print("| ");
                    for (String column : columns) {
                        String value = rs.getString(column);
                        System.out.printf("%-15s | ", value != null ? value : "");
                    }
                    System.out.println();
                }
                
            }
        } catch (SQLException e) {
            System.out.println("Error displaying records: " + e.getMessage());
        }
    }
    
    /**
     * Overloaded viewRecords method without parameters
     */
    
    // ========== TOLL INFORMATION CRUD OPERATIONS ==========
    
    /**
     * Add new toll information session
     * @param carId Car ID
     * @param spotId Spot ID
     * @param entryTime Entry time
     * @param tollRateApplied Toll rate applied
     * @param totalAmountDue Total amount due
     * @param sessionStatus Session status
     */
    public void addTollSession(int carId, String spotId, int entryTime, String tollRateApplied, String totalAmountDue, String sessionStatus) {
        String sql = "INSERT INTO tbl_TollInformation (car_id, spot_id, entry_time, toll_rate_applied, total_amount_due, session_status) VALUES (?,?,?,?,?,?)";
        addRecord(sql, carId, spotId, entryTime, tollRateApplied, totalAmountDue, sessionStatus);
    }
    
    /**
     * Update toll session exit time and status
     * @param sessionId Session ID to update
     * @param exitTime Exit time
     * @param sessionStatus New session status
     */
    public void updateTollSession(int sessionId, String exitTime, String sessionStatus) {
        String sql = "UPDATE tbl_TollInformation SET exit_time = ?, session_status = ? WHERE session_id = ?";
        updateRecord(sql, exitTime, sessionStatus, sessionId);
    }
    
    /**
     * Get toll session by ID
     * @param sessionId Session ID
     * @return List of toll session records
     */
    public java.util.List<java.util.Map<String, Object>> getTollSessionById(int sessionId) {
        String sql = "SELECT * FROM tbl_TollInformation WHERE session_id = ?";
        return fetchRecords(sql, sessionId);
    }
    
    /**
     * Get all toll sessions
     * @return List of all toll sessions
     */
    public java.util.List<java.util.Map<String, Object>> getAllTollSessions() {
        String sql = "SELECT * FROM tbl_TollInformation ORDER BY session_id";
        return fetchRecords(sql);
    }
    
    /**
     * Get toll sessions by car ID
     * @param carId Car ID
     * @return List of toll sessions for the car
     */
    public java.util.List<java.util.Map<String, Object>> getTollSessionsByCarId(int carId) {
        String sql = "SELECT * FROM tbl_TollInformation WHERE car_id = ? ORDER BY session_id";
        return fetchRecords(sql, carId);
    }
    
    /**
     * Get toll sessions by status
     * @param status Session status
     * @return List of toll sessions with the status
     */
    public java.util.List<java.util.Map<String, Object>> getTollSessionsByStatus(String status) {
        String sql = "SELECT * FROM tbl_TollInformation WHERE session_status = ? ORDER BY session_id";
        return fetchRecords(sql, status);
    }
    
    /**
     * Delete toll session by ID
     * @param sessionId Session ID to delete
     * @return Number of affected rows
     */
    public int deleteTollSession(int sessionId) {
        String sql = "DELETE FROM tbl_TollInformation WHERE session_id = ?";
        return updateRecord(sql, sessionId);
    }
    
    /**
     * Display all toll information sessions
     */
    public void viewAllTollSessions() {
        String sql = "SELECT session_id, car_id, spot_id, entry_time, exit_time, toll_rate_applied, total_amount_due, session_status FROM tbl_TollInformation ORDER BY session_id";
        String[] headers = {"Session ID", "Car ID", "Spot ID", "Entry Time", "Exit Time", "Toll Rate", "Amount Due", "Status"};
        String[] columns = {"session_id", "car_id", "spot_id", "entry_time", "exit_time", "toll_rate_applied", "total_amount_due", "session_status"};
        viewRecords(sql, headers, columns);
    }
    
    /**
     * Display toll sessions by status
     * @param status Session status to filter by
     */
    public void viewTollSessionsByStatus(String status) {
        String sql = "SELECT session_id, car_id, spot_id, entry_time, exit_time, toll_rate_applied, total_amount_due, session_status FROM tbl_TollInformation WHERE session_status = ? ORDER BY session_id";
        String[] headers = {"Session ID", "Car ID", "Spot ID", "Entry Time", "Exit Time", "Toll Rate", "Amount Due", "Status"};
        String[] columns = {"session_id", "car_id", "spot_id", "entry_time", "exit_time", "toll_rate_applied", "total_amount_due", "session_status"};
        viewRecords(sql, headers, columns, status);
    }
    
    /**
     * Initialize database schema
     */
    public static void initializeSchema() {
        try (Connection conn = connectDB();
             Statement stmt = conn.createStatement()) {
            
            // Create tbl_user table
            String createUsers = "CREATE TABLE IF NOT EXISTS tbl_user (\n" +
                    " u_id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    " complete_name TEXT NOT NULL,\n" +
                    " u_email TEXT NOT NULL,\n" +
                    " u_type TEXT NOT NULL,\n" +
                    " u_status TEXT NOT NULL DEFAULT 'Pending' CHECK (u_status IN ('Pending','Approved','Suspended')),\n" +
                    " u_pass TEXT NOT NULL,\n" +
                    " u_number TEXT NOT NULL UNIQUE,\n" +
                    " license_plate TEXT NOT NULL,\n" +
                    " u_address TEXT NOT NULL,\n" +
                    " created_date TEXT DEFAULT CURRENT_TIMESTAMP\n" +
                    ")";
            
            // Create tbl_car table
            String createCars = "CREATE TABLE IF NOT EXISTS tbl_car (\n" +
                    " car_id TEXT PRIMARY KEY,\n" +
                    " license_plate TEXT NOT NULL,\n" +
                    " user_id TEXT NOT NULL,\n" +
                    " vehicle_model TEXT NOT NULL,\n" +
                    " vehicle_color TEXT NOT NULL,\n" +
                    " registered_date TEXT DEFAULT CURRENT_TIMESTAMP,\n" +
                    " FOREIGN KEY (user_id) REFERENCES tbl_user(u_id) ON DELETE CASCADE\n" +
                    ")";
            
            // Create tbl_payments table
            String createPayments = "CREATE TABLE IF NOT EXISTS tbl_payments (\n" +
                    " payment_id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    " user_id INTEGER NOT NULL,\n" +
                    " session_id INTEGER NOT NULL,\n" +
                    " amount_paid REAL NOT NULL,\n" +
                    " payment_time TEXT NOT NULL,\n" +
                    " payment_method TEXT NOT NULL CHECK (payment_method IN ('Cash','Card','Digital','Mobile')),\n" +
                    " transaction_status TEXT NOT NULL DEFAULT 'Pending' CHECK (transaction_status IN ('Pending','Completed','Failed','Refunded')),\n" +
                    " FOREIGN KEY (user_id) REFERENCES tbl_user(u_id),\n" +
                    " FOREIGN KEY (session_id) REFERENCES tbl_TollInformation(session_id)\n" +
                    ")";
            
            // Create tbl_TollInformation table
            String createTollInfo = "CREATE TABLE IF NOT EXISTS tbl_TollInformation (\n" +
                    " session_id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                    " car_id INTEGER NOT NULL,\n" +
                    " spot_id TEXT NOT NULL,\n" +
                    " entry_time INTEGER NOT NULL,\n" +
                    " exit_time TEXT,\n" +
                    " toll_rate_applied TEXT NOT NULL,\n" +
                    " total_amount_due TEXT NOT NULL,\n" +
                    " session_status TEXT NOT NULL DEFAULT 'Active' CHECK (session_status IN ('Active','Completed','Cancelled'))\n" +
                    ")";
            
            // Execute table creation
            stmt.executeUpdate(createUsers);
            stmt.executeUpdate(createCars);
            stmt.executeUpdate(createTollInfo);
            stmt.executeUpdate(createPayments);
            
            // Create indexes for better performance
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_user_number ON tbl_user(u_number)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_user_status ON tbl_user(u_status)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_car_plate ON tbl_car(license_plate)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_car_user ON tbl_car(user_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_toll_car ON tbl_TollInformation(car_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_toll_spot ON tbl_TollInformation(spot_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_toll_status ON tbl_TollInformation(session_status)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_payment_user ON tbl_payments(user_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_payment_session ON tbl_payments(session_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_payment_status ON tbl_payments(transaction_status)");
            
            // Insert default admin user
            stmt.executeUpdate("INSERT OR IGNORE INTO tbl_user (complete_name, u_email, u_type, u_status, u_pass, u_number, license_plate, u_address) " +
                              "VALUES ('System Administrator', 'admin@system.com', 'Admin', 'Approved', 'admin123', 'ADMIN001', 'ADMIN-001', 'System Address')");
            
            System.out.println("Database schema initialized successfully!");
            
        } catch (Exception e) {
            System.out.println("Schema initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Console output helper methods
    public void print(String s) {
        System.out.print(s);
    }

    public void println(String s) {
        System.out.println(s);
    }

    public void printf(String format, Object... args) {
        System.out.printf(format, args);
    }
    
public static String hashPassword(String password) {
    try {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        byte[] hashedBytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashedBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    } catch (java.security.NoSuchAlgorithmException e) {
        System.out.println("Error hashing password: " + e.getMessage());
        return null;
    }
}

    public int deleteRecord(String sql, int userIdToActOn) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    public void addTollSession(int carId, String spotId, String entryTimeStr, String tollRateApplied, String totalAmountDue, String sessionStatus) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    public List<Map<String, Object>> getRecords(String sql) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}