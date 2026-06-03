package sms.gui;

import sms.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * Admin Dashboard - Complete management interface (Polished)
 */
public class AdminDashboard extends JFrame {

    // ── Colour palette ─────────────────────────────────────────────────────────
    private static final Color CLR_BG         = new Color(245, 247, 250);
    private static final Color CLR_PRIMARY    = new Color(41,  128, 185);
    private static final Color CLR_PRIMARY_DK = new Color(31,  97,  141);
    private static final Color CLR_SUCCESS    = new Color(39,  174,  96);
    private static final Color CLR_DANGER     = new Color(192,  57,  43);
    private static final Color CLR_WARNING    = new Color(211, 84,   0);
    private static final Color CLR_PURPLE     = new Color(142,  68, 173);
    private static final Color CLR_TEAL       = new Color(22,  160, 133);
    private static final Color CLR_DARK       = new Color(44,  62,  80);
    private static final Color CLR_HEADER_BG  = new Color(41,  128, 185);
    private static final Color CLR_ROW_ALT    = new Color(235, 243, 251);
    private static final Color CLR_BORDER     = new Color(200, 215, 230);

    // ── Typography ─────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD,  24);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_CARD_VAL = new Font("Segoe UI", Font.BOLD,  38);
    private static final Font FONT_CARD_LBL = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_BTN      = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_TABLE    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_HEADER   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_LABEL    = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_FIELD    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_MENU     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TAB      = new Font("Segoe UI", Font.BOLD,  13);

    // ── Stat-card value labels (stored for live updates) ───────────────────────
    private JLabel statTotalStudents;
    private JLabel statTotalFaculty;
    private JLabel statTotalSubjects;
    private JLabel statActiveStudents;
    private JLabel statKTStudents;
    private JLabel statPassedOut;

    // ── Table models ───────────────────────────────────────────────────────────
    private JTabbedPane tabbedPane;
    private DefaultTableModel studentTableModel;
    private DefaultTableModel facultyTableModel;
    private DefaultTableModel subjectTableModel;
    private JTable studentTable;
    private JTable facultyTable;
    private JTable subjectTable;

    // ══════════════════════════════════════════════════════════════════════════
    public AdminDashboard() {
        UIManager.put("TableHeader.background", new Color(41, 128, 185));
        UIManager.put("TableHeader.foreground", Color.WHITE);
        setTitle("Admin Dashboard — Student Management System");
        setSize(1200, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(CLR_BG);

        createMenuBar();

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_TAB);
        tabbedPane.setBackground(CLR_BG);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        tabbedPane.addTab("  📊 Dashboard  ", createDashboardPanel());
        tabbedPane.addTab("  👥 Students  ",  createStudentsPanel());
        tabbedPane.addTab("  👨‍🏫 Faculty  ",   createFacultyPanel());
        tabbedPane.addTab("  📚 Subjects  ",  createSubjectsPanel());

        add(tabbedPane);
        setVisible(true);

        refreshAllData();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MENU BAR
    // ══════════════════════════════════════════════════════════════════════════
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Color.WHITE);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER));

        JMenu fileMenu = styledMenu("File");
        fileMenu.add(styledMenuItem("Refresh All", e -> refreshAllData()));
        fileMenu.addSeparator();
        fileMenu.add(styledMenuItem("Logout",      e -> logout()));
        fileMenu.add(styledMenuItem("Exit",        e -> System.exit(0)));

        JMenu helpMenu = styledMenu("Help");
        helpMenu.add(styledMenuItem("About", e -> showAbout()));

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private JMenu styledMenu(String text) {
        JMenu m = new JMenu(text);
        m.setFont(FONT_MENU);
        m.setForeground(CLR_DARK);
        return m;
    }

    private JMenuItem styledMenuItem(String text, ActionListener al) {
        JMenuItem i = new JMenuItem(text);
        i.setFont(FONT_MENU);
        i.setForeground(CLR_DARK);
        i.addActionListener(al);
        return i;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DASHBOARD TAB
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBackground(CLR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // ── Header ──────────────────────────────────────────────────────────
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JLabel titleLabel = new JLabel("Dashboard Overview");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(CLR_DARK);

        JLabel subtitleLabel = new JLabel("Welcome back, Administrator");
        subtitleLabel.setFont(FONT_SUBTITLE);
        subtitleLabel.setForeground(new Color(120, 140, 160));

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(titleLabel);
        titleStack.add(Box.createRigidArea(new Dimension(0, 3)));
        titleStack.add(subtitleLabel);
        headerRow.add(titleStack, BorderLayout.WEST);

        // Refresh button in header
        JButton headerRefresh = styledButton("🔄  Refresh", CLR_PRIMARY);
        headerRefresh.addActionListener(e -> refreshAllData());
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        headerRight.setOpaque(false);
        headerRight.add(headerRefresh);
        headerRow.add(headerRight, BorderLayout.EAST);

        panel.add(headerRow, BorderLayout.NORTH);

        // ── Stat cards ───────────────────────────────────────────────────────
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 18, 18));
        statsPanel.setOpaque(false);

        // Store references to value labels so we can update them without
        // the fragile recursive component-name search the original used.
        statTotalStudents  = new JLabel("0");
        statTotalFaculty   = new JLabel("0");
        statTotalSubjects  = new JLabel("0");
        statActiveStudents = new JLabel("0");
        statKTStudents     = new JLabel("0");
        statPassedOut      = new JLabel("0");

        statsPanel.add(buildStatCard("Total Students",   statTotalStudents,  new Color(52,  152, 219)));
        statsPanel.add(buildStatCard("Total Faculty",    statTotalFaculty,   new Color(46,  204, 113)));
        statsPanel.add(buildStatCard("Total Subjects",   statTotalSubjects,  new Color(155,  89, 182)));
        statsPanel.add(buildStatCard("Active Students",  statActiveStudents, new Color(26,  188, 156)));
        statsPanel.add(buildStatCard("Students with KT", statKTStudents,     new Color(231,  76,  60)));
        statsPanel.add(buildStatCard("Passed Out",       statPassedOut,      new Color(52,   73,  94)));

        panel.add(statsPanel, BorderLayout.CENTER);

        // ── Quick-action buttons ─────────────────────────────────────────────
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JButton addStudentBtn  = styledButton("➕  Add Student",  CLR_PRIMARY);
        JButton addFacultyBtn  = styledButton("➕  Add Faculty",  CLR_SUCCESS);
        JButton addSubjectBtn  = styledButton("➕  Add Subject",  CLR_PURPLE);

        addStudentBtn.addActionListener(e -> showAddStudentDialog());
        addFacultyBtn.addActionListener(e -> showAddFacultyDialog());
        addSubjectBtn.addActionListener(e -> showAddSubjectDialog());

        actionsPanel.add(addStudentBtn);
        actionsPanel.add(addFacultyBtn);
        actionsPanel.add(addSubjectBtn);

        panel.add(actionsPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Builds a stat card. The value JLabel is passed in so the caller can
     * hold a direct reference — no fragile name-based recursive search needed.
     */
    private JPanel buildStatCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(new Color(255, 255, 255, 200));
        titleLabel.setFont(FONT_CARD_LBL);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(FONT_CARD_VAL);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(valueLabel);
        card.add(Box.createVerticalGlue());

        return card;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // STUDENTS TAB
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CLR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ── Toolbar ──────────────────────────────────────────────────────────
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JButton addBtn     = styledButton("➕  Add Student", CLR_PRIMARY);
        JButton editBtn    = styledButton("✏️  Edit",        CLR_PURPLE);
        JButton deleteBtn  = styledButton("🗑️  Delete",      CLR_DANGER);
        JButton refreshBtn = styledButton("🔄  Refresh",     CLR_SUCCESS);

        addBtn.addActionListener(e    -> showAddStudentDialog());
        editBtn.addActionListener(e   -> editSelectedStudent());
        deleteBtn.addActionListener(e -> deleteSelectedStudent());
        refreshBtn.addActionListener(e -> refreshStudentTable());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] columns = {"ID", "Name", "Email", "Phone", "Program", "Year", "Sem", "Status"};
        studentTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        studentTable = buildTable(studentTableModel);

        // Colour-code status column (index 7) for quick visual scanning
        studentTable.getColumnModel().getColumn(7).setCellRenderer(new StatusCellRenderer());

        JScrollPane scrollPane = styledScrollPane(studentTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // FACULTY TAB
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createFacultyPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CLR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ── Toolbar ──────────────────────────────────────────────────────────
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JButton addBtn     = styledButton("➕  Add Faculty", CLR_PRIMARY);
        JButton deleteBtn  = styledButton("🗑️  Delete",      CLR_DANGER);
        JButton refreshBtn = styledButton("🔄  Refresh",     CLR_SUCCESS);

        addBtn.addActionListener(e     -> showAddFacultyDialog());
        deleteBtn.addActionListener(e  -> deleteSelectedFaculty());
        refreshBtn.addActionListener(e -> refreshFacultyTable());

        toolbar.add(addBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] columns = {"ID", "Name", "Department", "Designation", "Assigned Subjects"};
        facultyTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        facultyTable = buildTable(facultyTableModel);

        JScrollPane scrollPane = styledScrollPane(facultyTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // SUBJECTS TAB
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createSubjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CLR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ── Toolbar ──────────────────────────────────────────────────────────
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        JButton addBtn     = styledButton("➕  Add Subject", CLR_PRIMARY);
        JButton refreshBtn = styledButton("🔄  Refresh",     CLR_SUCCESS);

        addBtn.addActionListener(e     -> showAddSubjectDialog());
        refreshBtn.addActionListener(e -> refreshSubjectTable());

        toolbar.add(addBtn);
        toolbar.add(refreshBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // ── Table ────────────────────────────────────────────────────────────
        String[] columns = {"Code", "Name", "Credits", "Semester", "Type"};
        subjectTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        subjectTable = buildTable(subjectTableModel);

        JScrollPane scrollPane = styledScrollPane(subjectTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DIALOGS
    // ══════════════════════════════════════════════════════════════════════════
    private void showAddStudentDialog() {
        JDialog dialog = styledDialog("Add New Student", 460, 360);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));

        GridBagConstraints gc = dialogGbc();

        JTextField idField      = styledField();
        JTextField nameField    = styledField();
        JTextField emailField   = styledField();
        JTextField phoneField   = styledField();
        JComboBox<String> programBox = styledCombo(
            "BScIT", "BCA", "MCA", "BSc", "MSc", "BE", "BTech", "MBA", "BBA");

        addFormRow(form, gc, 0, "Student ID",  idField);
        addFormRow(form, gc, 1, "Full Name",   nameField);
        addFormRow(form, gc, 2, "Email",       emailField);
        addFormRow(form, gc, 3, "Phone",       phoneField);
        addFormRow(form, gc, 4, "Program",     programBox);

        JPanel btnRow = dialogButtonRow();
        JButton saveBtn   = styledButton("Save",   CLR_SUCCESS);
        JButton cancelBtn = styledButton("Cancel", CLR_DANGER);

        saveBtn.addActionListener(e -> {
            try {
                int    id      = Integer.parseInt(idField.getText().trim());
                String name    = nameField.getText().trim();
                String email   = emailField.getText().trim();
                String phone   = phoneField.getText().trim();
                String program = (String) programBox.getSelectedItem();

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Name is required!", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Student student = new Student(id, name, program);
                if (!email.isEmpty()) student.setEmail(email);
                if (!phone.isEmpty()) student.setPhoneNumber(phone);

                if (DBHandler.addStudent(student)) {
                    JOptionPane.showMessageDialog(dialog, "Student added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshStudentTable();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add student.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Student ID must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());
        btnRow.add(saveBtn);
        btnRow.add(cancelBtn);

        dialog.setLayout(new BorderLayout());
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showAddFacultyDialog() {
        JDialog dialog = styledDialog("Add New Faculty", 460, 300);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));

        GridBagConstraints gc = dialogGbc();

        JTextField idField   = styledField();
        JTextField nameField = styledField();
        JTextField deptField = styledField();
        JComboBox<String> designationBox = styledCombo(
            "Professor", "Associate Professor", "Assistant Professor", "Lecturer");

        addFormRow(form, gc, 0, "Faculty ID",   idField);
        addFormRow(form, gc, 1, "Full Name",    nameField);
        addFormRow(form, gc, 2, "Department",   deptField);
        addFormRow(form, gc, 3, "Designation",  designationBox);

        JPanel btnRow = dialogButtonRow();
        JButton saveBtn   = styledButton("Save",   CLR_SUCCESS);
        JButton cancelBtn = styledButton("Cancel", CLR_DANGER);

        saveBtn.addActionListener(e -> {
            try {
                int    id   = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Name is required!", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Faculty faculty = new Faculty(id, name);
                faculty.setDepartment(deptField.getText().trim());
                faculty.setDesignation((String) designationBox.getSelectedItem());

                if (DBHandler.addFaculty(faculty)) {
                    JOptionPane.showMessageDialog(dialog, "Faculty added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshFacultyTable();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add faculty.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Faculty ID must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());
        btnRow.add(saveBtn);
        btnRow.add(cancelBtn);

        dialog.setLayout(new BorderLayout());
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showAddSubjectDialog() {
        JDialog dialog = styledDialog("Add New Subject", 460, 320);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));

        GridBagConstraints gc = dialogGbc();

        JTextField codeField = styledField();
        JTextField nameField = styledField();
        JSpinner creditsSpinner  = styledSpinner(4, 1, 10, 1);
        JSpinner semesterSpinner = styledSpinner(1, 1,  8, 1);
        JComboBox<String> typeBox = styledCombo("Theory", "Practical", "Project");

        addFormRow(form, gc, 0, "Subject Code",  codeField);
        addFormRow(form, gc, 1, "Subject Name",  nameField);
        addFormRow(form, gc, 2, "Credits",        creditsSpinner);
        addFormRow(form, gc, 3, "Semester",       semesterSpinner);
        addFormRow(form, gc, 4, "Type",           typeBox);

        JPanel btnRow = dialogButtonRow();
        JButton saveBtn   = styledButton("Save",   CLR_SUCCESS);
        JButton cancelBtn = styledButton("Cancel", CLR_DANGER);

        saveBtn.addActionListener(e -> {
            String code = codeField.getText().trim().toUpperCase();
            String name = nameField.getText().trim();

            if (code.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Code and Name are required!", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Subject subject = new Subject(
                code, name,
                (Integer) creditsSpinner.getValue(),
                (Integer) semesterSpinner.getValue()
            );
            subject.subjectType = (String) typeBox.getSelectedItem();

            if (DBHandler.addSubject(subject)) {
                JOptionPane.showMessageDialog(dialog, "Subject added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshSubjectTable();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to add subject.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());
        btnRow.add(saveBtn);
        btnRow.add(cancelBtn);

        dialog.setLayout(new BorderLayout());
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnRow, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DATA OPERATIONS
    // ══════════════════════════════════════════════════════════════════════════
    private void editSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, "Edit functionality — coming soon.", "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int studentId = (Integer) studentTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete student ID " + studentId + "? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (DBHandler.deleteStudent(studentId)) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                refreshStudentTable();
                updateDashboardStats();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedFaculty() {
        int row = facultyTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a faculty member to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int facultyId = (Integer) facultyTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete faculty ID " + facultyId + "? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (DBHandler.deleteFaculty(facultyId)) {
                JOptionPane.showMessageDialog(this, "Faculty deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                refreshFacultyTable();
                updateDashboardStats();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete faculty.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshAllData() {
        refreshStudentTable();
        refreshFacultyTable();
        refreshSubjectTable();
        updateDashboardStats();
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (Student s : DBHandler.getAllStudents()) {
            studentTableModel.addRow(new Object[]{
                s.studentId, s.name, s.getEmail(), s.getPhoneNumber(),
                s.degreeProgram, s.currentYear, s.currentSemester, s.status
            });
        }
    }

    private void refreshFacultyTable() {
        facultyTableModel.setRowCount(0);
        for (Faculty f : DBHandler.getAllFaculty()) {
            facultyTableModel.addRow(new Object[]{
                f.facultyId, f.name, f.department, f.designation,
                String.join(", ", f.assignedSubjects)
            });
        }
    }

    private void refreshSubjectTable() {
        subjectTableModel.setRowCount(0);
        for (Subject s : DBHandler.getAllSubjects()) {
            subjectTableModel.addRow(new Object[]{
                s.subjectCode, s.subjectName, s.credits, s.semester, s.subjectType
            });
        }
    }

    /**
     * Updates the six stat-card labels directly via stored references —
     * replaces the original fragile recursive component-name search.
     */
    private void updateDashboardStats() {
        ArrayList<Student> students = DBHandler.getAllStudents();
        int total = students.size(), active = 0, kt = 0, passedOut = 0;
        for (Student s : students) {
            if ("Active".equals(s.status))      active++;
            else if ("KT".equals(s.status))     kt++;
            else if ("Passed Out".equals(s.status)) passedOut++;
        }
        statTotalStudents .setText(String.valueOf(total));
        statTotalFaculty  .setText(String.valueOf(DBHandler.getAllFaculty().size()));
        statTotalSubjects .setText(String.valueOf(DBHandler.getAllSubjects().size()));
        statActiveStudents.setText(String.valueOf(active));
        statKTStudents    .setText(String.valueOf(kt));
        statPassedOut     .setText(String.valueOf(passedOut));
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Confirm Logout",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginWindow();
            dispose();
        }
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Student Management System\n\nVersion 2.0 — GUI Enhanced\n" +
            "Database: MySQL\nFramework: Java Swing\n\n© 2026 All Rights Reserved",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UI FACTORY HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /** Creates a fully styled JTable with alternating row colours and a
     *  coloured header. Every table in the app goes through this method so
     *  the styling is 100 % consistent. */
    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            // Alternating row colours
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : CLR_ROW_ALT);
                    c.setForeground(CLR_DARK);
                }
                return c;
            }
        };

        table.setFont(FONT_TABLE);
        table.setRowHeight(28);
        table.setGridColor(CLR_BORDER);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(52, 152, 219, 60));
        table.setSelectionForeground(CLR_DARK);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        // Header — styled ONCE here; no duplicate call elsewhere
        JTableHeader header = table.getTableHeader();
header.setDefaultRenderer(new DefaultTableCellRenderer() {
    @Override
    public Component getTableCellRendererComponent(JTable t, Object val,
            boolean sel, boolean foc, int row, int col) {
        JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
        lbl.setBackground(new Color(41, 128, 185));
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(31, 97, 141)));
        lbl.setHorizontalAlignment(SwingConstants.LEFT);
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(31, 97, 141)),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        lbl.setOpaque(true);
        return lbl;
    }
});
header.setReorderingAllowed(false);

        return table;
    }

    private JScrollPane styledScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(CLR_BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    /** Single method for all buttons — no two separate styling methods. */
    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited (MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JDialog styledDialog(String title, int w, int h) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(w, h);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Color.WHITE);
        return dialog;
    }

    private GridBagConstraints dialogGbc() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 12);
        gc.anchor = GridBagConstraints.WEST;
        return gc;
    }

    private void addFormRow(JPanel form, GridBagConstraints gc, int row,
                            String labelText, JComponent field) {
        gc.gridy  = row;
        gc.gridx  = 0; gc.weightx = 0.30;
        JLabel lbl = new JLabel(labelText + ":");
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(CLR_DARK);
        form.add(lbl, gc);

        gc.gridx  = 1; gc.weightx = 0.70;
        gc.insets = new Insets(6, 0, 6, 0);
        form.add(field, gc);
        gc.insets = new Insets(6, 0, 6, 12); // reset
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(FONT_FIELD);
        f.setPreferredSize(new Dimension(240, 32));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return f;
    }

    private JComboBox<String> styledCombo(String... items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(FONT_FIELD);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(240, 32));
        return box;
    }

    private JSpinner styledSpinner(int val, int min, int max, int step) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(val, min, max, step));
        s.setFont(FONT_FIELD);
        if (s.getEditor() instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) s.getEditor()).getTextField()
                .setFont(FONT_FIELD);
        }
        s.setPreferredSize(new Dimension(240, 32));
        return s;
    }

    private JPanel dialogButtonRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        row.setBackground(new Color(245, 247, 250));
        row.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, CLR_BORDER));
        return row;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // STATUS CELL RENDERER  (colours the Status column in the student table)
    // ══════════════════════════════════════════════════════════════════════════
    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!isSelected && value != null) {
                switch (value.toString()) {
                    case "Active":
                        setForeground(new Color(39, 174, 96));
                        break;
                    case "KT":
                        setForeground(new Color(192, 57, 43));
                        break;
                    case "Passed Out":
                        setForeground(new Color(52, 73, 94));
                        break;
                    default:
                        setForeground(new Color(44, 62, 80));
                }
            }
            return this;
        }
    }
}
