package sms;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database configuration and connection management
 * Enhanced version combining your system with MySQL database
 */
public class DatabaseConfig {
    
    // Database connection parameters
    private static String DB_URL = "jdbc:mysql://localhost:3306/studentsdb";
    private static String DB_USER = "root";
    private static String DB_PASSWORD = "";
    
    // Connection instance
    private static Connection connection = null;
    
    /**
     * Set database credentials
     */
    public static void setCredentials(String url, String user, String password) {
        DB_URL = url;
        DB_USER = user;
        DB_PASSWORD = password;
    }
    
    /**
     * Get database connection
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Load MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("✓ Database connected successfully!");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-java to your classpath.");
            }
        }
        return connection;
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Test database connection
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Create all required tables
     */
    public static boolean createTables() {
        try {
            Connection conn = getConnection();
            var stmt = conn.createStatement();
            
            // Students table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS students (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "student_id INT UNIQUE NOT NULL, " +
                "name VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100), " +
                "phone VARCHAR(15), " +
                "degree_program VARCHAR(50) NOT NULL, " +
                "current_year VARCHAR(5), " +
                "current_semester INT, " +
                "status VARCHAR(20), " +
                "admission_date DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            
            // Faculty table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS faculty (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "faculty_id INT UNIQUE NOT NULL, " +
                "name VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100), " +
                "phone VARCHAR(15), " +
                "department VARCHAR(100), " +
                "designation VARCHAR(50), " +
                "joining_date DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")"
            );
            
            // Subjects table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS subjects (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "subject_code VARCHAR(20) UNIQUE NOT NULL, " +
                "subject_name VARCHAR(100) NOT NULL, " +
                "credits INT, " +
                "semester INT, " +
                "department VARCHAR(100), " +
                "subject_type VARCHAR(20)" +
                ")"
            );
            
            // Exam results table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS exam_results (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "student_id INT NOT NULL, " +
                "subject_code VARCHAR(20) NOT NULL, " +
                "internal_marks INT, " +
                "external_marks INT, " +
                "total_marks INT, " +
                "grade VARCHAR(2), " +
                "is_kt BOOLEAN, " +
                "exam_type VARCHAR(20), " +
                "result_date DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE" +
                ")"
            );
            
            // Attendance table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS attendance (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "student_id INT NOT NULL, " +
                "subject_code VARCHAR(20) NOT NULL, " +
                "total_lectures INT DEFAULT 0, " +
                "attended_lectures INT DEFAULT 0, " +
                "last_updated DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE, " +
                "UNIQUE KEY unique_student_subject (student_id, subject_code)" +
                ")"
            );
            
            // Fee records table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fee_records (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "student_id INT NOT NULL, " +
                "fee_type VARCHAR(50), " +
                "amount DECIMAL(10,2), " +
                "status VARCHAR(20), " +
                "payment_mode VARCHAR(30), " +
                "payment_date DATETIME, " +
                "created_date DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE" +
                ")"
            );
            
            // Faculty-Subject mapping table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS faculty_subjects (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "faculty_id INT NOT NULL, " +
                "subject_code VARCHAR(20) NOT NULL, " +
                "FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE CASCADE, " +
                "UNIQUE KEY unique_faculty_subject (faculty_id, subject_code)" +
                ")"
            );
            
            stmt.close();
            System.out.println("✓ All tables created successfully!");
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Drop all tables (use with caution!)
     */
    public static boolean dropAllTables() {
        try {
            Connection conn = getConnection();
            var stmt = conn.createStatement();
            
            // Disable foreign key checks temporarily
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
            
            stmt.executeUpdate("DROP TABLE IF EXISTS fee_records");
            stmt.executeUpdate("DROP TABLE IF EXISTS attendance");
            stmt.executeUpdate("DROP TABLE IF EXISTS exam_results");
            stmt.executeUpdate("DROP TABLE IF EXISTS faculty_subjects");
            stmt.executeUpdate("DROP TABLE IF EXISTS subjects");
            stmt.executeUpdate("DROP TABLE IF EXISTS faculty");
            stmt.executeUpdate("DROP TABLE IF EXISTS students");
            
            // Re-enable foreign key checks
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");
            
            stmt.close();
            System.out.println("✓ All tables dropped successfully!");
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error dropping tables: " + e.getMessage());
            return false;
        }
    }
}
