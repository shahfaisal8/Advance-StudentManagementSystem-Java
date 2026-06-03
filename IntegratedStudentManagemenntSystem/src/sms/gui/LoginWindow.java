package sms.gui;

import sms.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

/**
 * Fixed Login Window with Proper Layout
 */
public class LoginWindow extends JFrame {
    
    private JTextField dbUrlField;
    private JTextField dbUserField;
    private JPasswordField dbPasswordField;
    private JButton connectButton;
    private JButton testConnectionButton;
    
    private JComboBox<String> roleComboBox;
    private JTextField idField;
    private JPasswordField passwordField;
    private JButton loginButton;
    
    private JPanel connectionPanel;
    private JPanel loginPanel;
    
    private boolean isConnected = false;
    
    public LoginWindow() {
        setTitle("Student Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(new Color(245, 247, 250));
        
        // Main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("Student Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(41, 128, 185));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        
        // Content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(new Color(245, 247, 250));
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        
        // Create panels
        createConnectionPanel();
        createLoginPanel();
        connectionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(connectionPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(loginPanel);
        
        // Initially disable login panel
        setLoginPanelEnabled(false);
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    /**
     * Create database connection panel with FIXED layout
     */
    private void createConnectionPanel() {
        connectionPanel = new JPanel();
        connectionPanel.setBackground(Color.WHITE);
        connectionPanel.setLayout(new GridBagLayout());

        // FIX 1: Use named TitledBorder constants instead of raw 0 literals
        connectionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
            "Database Connection",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 14),
            new Color(41, 128, 185)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        
        // Database URL
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        JLabel urlLabel = new JLabel("Database URL:");
        urlLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        connectionPanel.add(urlLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        dbUrlField = new JTextField("jdbc:mysql://localhost:3306/studentsdb");
        dbUrlField.setPreferredSize(new Dimension(350, 30));
        dbUrlField.setFont(new Font("Arial", Font.PLAIN, 12));
        connectionPanel.add(dbUrlField, gbc);
        
        // Username
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        connectionPanel.add(userLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        dbUserField = new JTextField("root");
        dbUserField.setPreferredSize(new Dimension(350, 30));
        dbUserField.setFont(new Font("Arial", Font.PLAIN, 12));
        connectionPanel.add(dbUserField, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        connectionPanel.add(passLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        dbPasswordField = new JPasswordField();
        dbPasswordField.setPreferredSize(new Dimension(350, 30));
        dbPasswordField.setFont(new Font("Arial", Font.PLAIN, 12));
        connectionPanel.add(dbPasswordField, gbc);
        
        // Buttons
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 10, 10);
        
        // FIX 2: Set background on buttonPanel to match parent white panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        testConnectionButton = new JButton("Test Connection");
        testConnectionButton.setPreferredSize(new Dimension(150, 35));
        testConnectionButton.setBackground(new Color(52, 152, 219));
        testConnectionButton.setForeground(Color.WHITE);
        testConnectionButton.setFont(new Font("Arial", Font.BOLD, 13));
        testConnectionButton.setFocusPainted(false);
        // FIX 3: Ensure button background color renders on all platforms
        testConnectionButton.setOpaque(true);
        testConnectionButton.setBorderPainted(false);
        testConnectionButton.addActionListener(e -> testConnection());
        
        connectButton = new JButton("Connect");
        connectButton.setPreferredSize(new Dimension(150, 35));
        connectButton.setBackground(new Color(46, 204, 113));
        connectButton.setForeground(Color.WHITE);
        connectButton.setFont(new Font("Arial", Font.BOLD, 13));
        connectButton.setFocusPainted(false);
        // FIX 4: Ensure button background color renders on all platforms
        connectButton.setOpaque(true);
        connectButton.setBorderPainted(false);
        connectButton.addActionListener(e -> connectToDatabase());
        
        buttonPanel.add(testConnectionButton);
        buttonPanel.add(connectButton);
        connectionPanel.add(buttonPanel, gbc);
    }
    
    /**
     * Create login panel with FIXED layout
     */
    private void createLoginPanel() {
        loginPanel = new JPanel();
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setLayout(new GridBagLayout());

        // FIX 5: Use named TitledBorder constants; match border thickness to connectionPanel (2)
        loginPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
            "User Login",
            TitledBorder.DEFAULT_JUSTIFICATION,
            TitledBorder.DEFAULT_POSITION,
            new Font("Arial", Font.BOLD, 14),
            new Color(41, 128, 185)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        
        // Role selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        JLabel roleLabel = new JLabel("Login as:");
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        loginPanel.add(roleLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        roleComboBox = new JComboBox<>(new String[]{"Admin", "Faculty", "Student"});
        roleComboBox.setPreferredSize(new Dimension(350, 30));
        roleComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        loginPanel.add(roleComboBox, gbc);
        
        // ID field
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        JLabel idLabel = new JLabel("ID:");
        idLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        loginPanel.add(idLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        idField = new JTextField();
        idField.setPreferredSize(new Dimension(350, 30));
        idField.setFont(new Font("Arial", Font.PLAIN, 12));
        loginPanel.add(idField, gbc);
        
        // Password field
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        loginPanel.add(passLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(350, 30));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 12));
        passwordField.addActionListener(e -> handleLogin());
        loginPanel.add(passwordField, gbc);
        
        // Login button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 10, 10);
        
        loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(180, 40));
        loginButton.setBackground(new Color(41, 128, 185));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        // FIX 6: Ensure login button background color renders on all platforms
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        loginButton.addActionListener(e -> handleLogin());
        
        // FIX 7: Set background on loginBtnPanel to match parent white panel
        JPanel loginBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginBtnPanel.setBackground(Color.WHITE);
        loginBtnPanel.add(loginButton);
        loginPanel.add(loginBtnPanel, gbc);
    }
    
    /**
     * Test database connection
     */
    private void testConnection() {
        String url = dbUrlField.getText().trim();
        String user = dbUserField.getText().trim();
        String pass = new String(dbPasswordField.getPassword());
        
        if (url.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all database connection fields!",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        DatabaseConfig.setCredentials(url, user, pass);
        
        if (DatabaseConfig.testConnection()) {
            JOptionPane.showMessageDialog(this,
                "✓ Connection successful!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "❌ Connection failed!\nPlease check:\n" +
                "1. MySQL is running\n" +
                "2. Database 'studentsdb' exists\n" +
                "3. Username and password are correct",
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Connect to database and create tables
     */
    private void connectToDatabase() {
        String url = dbUrlField.getText().trim();
        String user = dbUserField.getText().trim();
        String pass = new String(dbPasswordField.getPassword());
        
        if (url.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all database connection fields!",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        DatabaseConfig.setCredentials(url, user, pass);
        
        if (DatabaseConfig.testConnection() && DatabaseConfig.createTables()) {
            isConnected = true;
            setLoginPanelEnabled(true);
            setConnectionPanelEnabled(false);
            
            JOptionPane.showMessageDialog(this,
                "✓ Connected successfully!\nTables created/verified.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "❌ Failed to connect or create tables!\n\n" +
                "Please ensure:\n" +
                "1. MySQL server is running\n" +
                "2. Database 'studentsdb' exists (or will be created)\n" +
                "3. Credentials are correct",
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Handle login
     */
    private void handleLogin() {
        if (!isConnected) {
            JOptionPane.showMessageDialog(this,
                "Please connect to database first!",
                "Not Connected",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String role = (String) roleComboBox.getSelectedItem();
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter your ID!",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Handle different login types
        if (role.equals("Admin")) {
            if (AuthServices.adminLogin(id, password).equals(AuthServices.ROLE_ADMIN)) {
                openAdminDashboard();
            } else {
                showLoginError();
            }
        } else if (role.equals("Faculty")) {
            try {
                int facultyId = Integer.parseInt(id);
                Faculty faculty = DBHandler.getFaculty(facultyId);
                if (faculty != null && faculty.name.equalsIgnoreCase(password)) {
                    openFacultyDashboard(faculty);
                } else {
                    showLoginError();
                }
            } catch (NumberFormatException e) {
                showLoginError();
            }
        } else if (role.equals("Student")) {
            try {
                int studentId = Integer.parseInt(id);
                Student student = DBHandler.getStudent(studentId);
                if (student != null && student.name.equalsIgnoreCase(password)) {
                    openStudentDashboard(student);
                } else {
                    showLoginError();
                }
            } catch (NumberFormatException e) {
                showLoginError();
            }
        }
    }
    
    /**
     * Show login error
     */
    private void showLoginError() {
        JOptionPane.showMessageDialog(this,
            "❌ Invalid credentials!\n\n" +
            "For testing:\n" +
            "• Admin: username='admin', password='admin123'\n" +
            "• Faculty/Student: ID number + Name as password\n\n" +
            "(First add users via Admin dashboard)",
            "Login Failed",
            JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Open admin dashboard
     */
    private void openAdminDashboard() {
        new AdminDashboard();
        dispose();
    }
    
    /**
     * Open faculty dashboard
     */
    private void openFacultyDashboard(Faculty faculty) {
        new FacultyDashboard(faculty);
        dispose();
    }
    
    /**
     * Open student dashboard
     */
    private void openStudentDashboard(Student student) {
        new StudentDashboard(student);
        dispose();
    }
    
    /**
     * Enable/disable login panel
     */
    private void setLoginPanelEnabled(boolean enabled) {
        roleComboBox.setEnabled(enabled);
        idField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        loginButton.setEnabled(enabled);
    }
    
    /**
     * Enable/disable connection panel
     */
    private void setConnectionPanelEnabled(boolean enabled) {
        dbUrlField.setEnabled(enabled);
        dbUserField.setEnabled(enabled);
        dbPasswordField.setEnabled(enabled);
        connectButton.setEnabled(enabled);
        testConnectionButton.setEnabled(enabled);
    }
    
    /**
     * Main method to launch the application
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new LoginWindow());
    }
}