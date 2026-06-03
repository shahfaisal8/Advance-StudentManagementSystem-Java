package sms.gui;

import sms.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * Faculty Dashboard - Marks and attendance entry (Polished)
 */
public class FacultyDashboard extends JFrame {

    // ── Colour palette (matches AdminDashboard) ────────────────────────────────
    private static final Color CLR_BG          = new Color(245, 247, 250);
    private static final Color CLR_WHITE       = Color.WHITE;
    private static final Color CLR_PRIMARY     = new Color(41,  128, 185);
    private static final Color CLR_PRIMARY_DK  = new Color(31,   97, 141);
    private static final Color CLR_SUCCESS     = new Color(39,  174,  96);
    private static final Color CLR_DANGER      = new Color(192,  57,  43);
    private static final Color CLR_ORANGE      = new Color(211,  84,   0);
    private static final Color CLR_DARK        = new Color(44,   62,  80);
    private static final Color CLR_MUTED       = new Color(120, 140, 160);
    private static final Color CLR_BORDER      = new Color(200, 215, 230);
    private static final Color CLR_ROW_ALT     = new Color(235, 243, 251);
    private static final Color CLR_FIELD_BG    = new Color(250, 252, 255);
    private static final Color CLR_FIELD_RO    = new Color(236, 240, 245); // read-only field

    // ── Typography ─────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  20);
    private static final Font FONT_SUB     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_FIELD   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_TABLE   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_MENU    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_TAB     = new Font("Segoe UI", Font.BOLD,  13);

    private Faculty faculty;
    private DefaultTableModel studentsTableModel;
    private JTable studentsTable;
    private JComboBox<String> subjectComboBox;

    // ══════════════════════════════════════════════════════════════════════════
    public FacultyDashboard(Faculty faculty) {
        this.faculty = faculty;

        setTitle("Faculty Dashboard — " + faculty.name);
        setSize(1050, 660);
        setMinimumSize(new Dimension(900, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(CLR_BG);

        createMenuBar();

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(CLR_BG);

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_TAB);
        tabbedPane.setBackground(CLR_BG);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        tabbedPane.addTab("  📝 Enter Marks  ",     createMarksPanel());
        tabbedPane.addTab("  ✓ Mark Attendance  ",  createAttendancePanel());
        tabbedPane.addTab("  📊 View Students  ",   createStudentsListPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
        setVisible(true);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MENU BAR
    // ══════════════════════════════════════════════════════════════════════════
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(CLR_WHITE);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER));

        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(FONT_MENU);
        fileMenu.setForeground(CLR_DARK);

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setFont(FONT_MENU);
        logoutItem.setForeground(CLR_DARK);
        logoutItem.addActionListener(e -> logout());
        fileMenu.add(logoutItem);

        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // HEADER
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CLR_PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Left: name + meta
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel welcomeLabel = new JLabel("Welcome, " + faculty.name);
        welcomeLabel.setFont(FONT_TITLE);
        welcomeLabel.setForeground(CLR_WHITE);

        JLabel infoLabel = new JLabel(
            "Department: " + faculty.department + "   |   Designation: " + faculty.designation);
        infoLabel.setFont(FONT_SUB);
        infoLabel.setForeground(new Color(210, 230, 250));

        left.add(welcomeLabel);
        left.add(Box.createRigidArea(new Dimension(0, 4)));
        left.add(infoLabel);
        panel.add(left, BorderLayout.WEST);

        // Right: logout button
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(FONT_BTN);
        logoutBtn.setBackground(CLR_DANGER);
        logoutBtn.setForeground(CLR_WHITE);
        logoutBtn.setOpaque(true);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { logoutBtn.setBackground(CLR_DANGER.darker()); }
            public void mouseExited (MouseEvent e) { logoutBtn.setBackground(CLR_DANGER); }
        });
        logoutBtn.addActionListener(e -> logout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(logoutBtn);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // MARKS PANEL
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createMarksPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(CLR_BG);

        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setBackground(CLR_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER),
            BorderFactory.createEmptyBorder(24, 28, 20, 28)
        ));
        card.setPreferredSize(new Dimension(560, 420));

        // Section title
        JLabel sectionTitle = new JLabel("Enter Exam Marks");
        sectionTitle.setFont(FONT_SECTION);
        sectionTitle.setForeground(CLR_PRIMARY);
        sectionTitle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER),
            BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));
        card.add(sectionTitle, BorderLayout.NORTH);

        // Form fields
        JTextField studentIdField   = styledField(false);
        JTextField studentNameField = styledField(true);  // read-only
        studentNameField.setText("Search student first...");
        studentNameField.setForeground(CLR_MUTED);

        subjectComboBox = new JComboBox<>();
        subjectComboBox.setFont(FONT_FIELD);
        subjectComboBox.setBackground(CLR_WHITE);
        subjectComboBox.setPreferredSize(new Dimension(240, 32));
        for (String code : faculty.assignedSubjects) subjectComboBox.addItem(code);

        JSpinner internalSpinner = styledSpinner(0, 0, 30, 1);
        JSpinner externalSpinner = styledSpinner(0, 0, 70, 1);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CLR_WHITE);
        GridBagConstraints gc = formGbc();

        addFormRow(form, gc, 0, "Student ID",           studentIdField);
        addFormRow(form, gc, 1, "Student Name",         studentNameField);
        addFormRow(form, gc, 2, "Subject",              subjectComboBox);
        addFormRow(form, gc, 3, "Internal Marks (0–30)", internalSpinner);
        addFormRow(form, gc, 4, "External Marks (0–70)", externalSpinner);

        card.add(form, BorderLayout.CENTER);

        // Buttons
        JButton searchBtn = styledButton("🔍  Search",       CLR_PRIMARY);
        JButton submitBtn = styledButton("✓  Submit Marks",  CLR_SUCCESS);
        JButton clearBtn  = styledButton("Clear",            new Color(149, 165, 166));

        searchBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(studentIdField.getText().trim());
                Student s = DBHandler.getStudent(id);
                if (s != null) {
                    studentNameField.setText(s.name + " — " + s.degreeProgram);
                    studentNameField.setForeground(CLR_DARK);
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found!", "Not Found", JOptionPane.WARNING_MESSAGE);
                    studentNameField.setText("Not found");
                    studentNameField.setForeground(CLR_DANGER);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Student ID must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
            }
        });

        submitBtn.addActionListener(e -> {
            try {
                int studentId = Integer.parseInt(studentIdField.getText().trim());
                Student student = DBHandler.getStudent(studentId);
                if (student == null) {
                    JOptionPane.showMessageDialog(this, "Please search for a valid student first!", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String subjectCode = (String) subjectComboBox.getSelectedItem();
                int internal = (Integer) internalSpinner.getValue();
                int external = (Integer) externalSpinner.getValue();

                ExamResult result = new ExamResult(subjectCode);
                result.internalMarks = internal;
                result.externalMarks = external;
                result.calculateGrade();

                if (DBHandler.saveExamResult(studentId, result)) {
                    if (result.isKT) {
                        student.status = "KT";
                        DBHandler.updateStudent(student);
                    }
                    JOptionPane.showMessageDialog(this,
                        "Marks submitted successfully!\n\n" +
                        "Total: " + result.getTotalMarks() + "/100\n" +
                        "Grade: " + result.grade + "\n" +
                        "Status: " + (result.isKT ? "KT (Failed)" : "Passed"),
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearMarksForm(studentIdField, studentNameField, internalSpinner, externalSpinner);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to save marks.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Student ID must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
            }
        });

        clearBtn.addActionListener(e ->
            clearMarksForm(studentIdField, studentNameField, internalSpinner, externalSpinner));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnRow.setBackground(CLR_WHITE);
        btnRow.add(searchBtn);
        btnRow.add(submitBtn);
        btnRow.add(clearBtn);
        card.add(btnRow, BorderLayout.SOUTH);

        outer.add(card);
        return outer;
    }

    private void clearMarksForm(JTextField idField, JTextField nameField,
                                JSpinner internal, JSpinner external) {
        idField.setText("");
        nameField.setText("Search student first...");
        nameField.setForeground(CLR_MUTED);
        internal.setValue(0);
        external.setValue(0);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ATTENDANCE PANEL
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createAttendancePanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(CLR_BG);

        JPanel card = new JPanel(new BorderLayout(0, 20));
        card.setBackground(CLR_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER),
            BorderFactory.createEmptyBorder(24, 28, 20, 28)
        ));
        card.setPreferredSize(new Dimension(520, 360));

        JLabel sectionTitle = new JLabel("Mark Attendance");
        sectionTitle.setFont(FONT_SECTION);
        sectionTitle.setForeground(CLR_PRIMARY);
        sectionTitle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER),
            BorderFactory.createEmptyBorder(0, 0, 12, 0)
        ));
        card.add(sectionTitle, BorderLayout.NORTH);

        JTextField studentIdField   = styledField(false);
        JTextField studentNameField = styledField(true);
        studentNameField.setText("Search student first...");
        studentNameField.setForeground(CLR_MUTED);

        JComboBox<String> subjectBox = new JComboBox<>();
        subjectBox.setFont(FONT_FIELD);
        subjectBox.setBackground(CLR_WHITE);
        subjectBox.setPreferredSize(new Dimension(240, 32));
        for (String code : faculty.assignedSubjects) subjectBox.addItem(code);

        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Present", "Absent"});
        statusBox.setFont(FONT_FIELD);
        statusBox.setBackground(CLR_WHITE);
        statusBox.setPreferredSize(new Dimension(240, 32));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CLR_WHITE);
        GridBagConstraints gc = formGbc();
        addFormRow(form, gc, 0, "Student ID",    studentIdField);
        addFormRow(form, gc, 1, "Student Name",  studentNameField);
        addFormRow(form, gc, 2, "Subject",       subjectBox);
        addFormRow(form, gc, 3, "Status",        statusBox);
        card.add(form, BorderLayout.CENTER);

        JButton searchBtn = styledButton("🔍  Search",          CLR_PRIMARY);
        JButton markBtn   = styledButton("✓  Mark Attendance",  CLR_SUCCESS);

        searchBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(studentIdField.getText().trim());
                Student s = DBHandler.getStudent(id);
                if (s != null) {
                    studentNameField.setText(s.name);
                    studentNameField.setForeground(CLR_DARK);
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found!", "Not Found", JOptionPane.WARNING_MESSAGE);
                    studentNameField.setText("Not found");
                    studentNameField.setForeground(CLR_DANGER);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Student ID must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
            }
        });

        markBtn.addActionListener(e -> {
            try {
                int studentId = Integer.parseInt(studentIdField.getText().trim());
                Student student = DBHandler.getStudent(studentId);
                if (student == null) {
                    JOptionPane.showMessageDialog(this, "Student not found!", "Not Found", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String subjectCode = (String) subjectBox.getSelectedItem();
                boolean present = "Present".equals(statusBox.getSelectedItem());

                AttendanceRecord record = null;
                for (AttendanceRecord ar : student.attendanceRecords) {
                    if (ar.subjectCode.equals(subjectCode)) { record = ar; break; }
                }
                if (record == null) record = new AttendanceRecord(subjectCode);

                record.totalLectures++;
                if (present) record.attendedLectures++;

                if (DBHandler.updateAttendance(studentId, subjectCode,
                        record.totalLectures, record.attendedLectures)) {
                    double pct = record.getAttendancePercentage();
                    JOptionPane.showMessageDialog(this,
                        "Attendance marked!\n\n" +
                        "Subject: " + subjectCode + "\n" +
                        "Status: " + (present ? "Present" : "Absent") + "\n" +
                        "Attendance: " + record.attendedLectures + "/" + record.totalLectures +
                        " (" + String.format("%.1f%%", pct) + ")",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    studentIdField.setText("");
                    studentNameField.setText("Search student first...");
                    studentNameField.setForeground(CLR_MUTED);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Student ID must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnRow.setBackground(CLR_WHITE);
        btnRow.add(searchBtn);
        btnRow.add(markBtn);
        card.add(btnRow, BorderLayout.SOUTH);

        outer.add(card);
        return outer;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // STUDENTS LIST PANEL
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createStudentsListPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CLR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        toolbar.setBackground(CLR_WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));
        JButton refreshBtn = styledButton("🔄  Refresh", CLR_SUCCESS);
        refreshBtn.addActionListener(e -> loadStudents());
        toolbar.add(refreshBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Program", "Year", "Semester", "Status"};
        studentsTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        studentsTable = buildTable(studentsTableModel);
        // Colour-code the Status column (index 5)
        studentsTable.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(CLR_BORDER));
        scrollPane.getViewport().setBackground(CLR_WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);

        loadStudents();
        return panel;
    }

    private void loadStudents() {
        studentsTableModel.setRowCount(0);
        for (Student s : DBHandler.getAllStudents()) {
            studentsTableModel.addRow(new Object[]{
                s.studentId, s.name, s.degreeProgram,
                s.currentYear, s.currentSemester, s.status
            });
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UI FACTORY HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Builds a fully styled JTable with alternating rows and a custom
     * header renderer so column names always show correctly on all platforms.
     */
    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? CLR_WHITE : CLR_ROW_ALT);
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

        // Custom header renderer — guaranteed to work on all Look & Feels
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                lbl.setBackground(CLR_PRIMARY);
                lbl.setForeground(CLR_WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return lbl;
            }
        });

        return table;
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(bg);
        btn.setForeground(CLR_WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited (MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JTextField styledField(boolean readOnly) {
        JTextField f = new JTextField();
        f.setFont(FONT_FIELD);
        f.setForeground(CLR_DARK);
        f.setBackground(readOnly ? CLR_FIELD_RO : CLR_FIELD_BG);
        f.setEditable(!readOnly);
        f.setPreferredSize(new Dimension(260, 32));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return f;
    }

    private JSpinner styledSpinner(int val, int min, int max, int step) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(val, min, max, step));
        s.setFont(FONT_FIELD);
        s.setPreferredSize(new Dimension(260, 32));
        if (s.getEditor() instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) s.getEditor()).getTextField();
            tf.setFont(FONT_FIELD);
            tf.setBackground(CLR_FIELD_BG);
            tf.setForeground(CLR_DARK);
        }
        s.setBorder(BorderFactory.createLineBorder(CLR_BORDER));
        return s;
    }

    private GridBagConstraints formGbc() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.anchor  = GridBagConstraints.WEST;
        gc.insets  = new Insets(7, 0, 7, 12);
        return gc;
    }

    private void addFormRow(JPanel form, GridBagConstraints gc,
                            int row, String labelText, JComponent field) {
        gc.gridy = row;
        gc.gridx = 0; gc.weightx = 0.35;
        JLabel lbl = new JLabel(labelText + ":");
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(CLR_DARK);
        form.add(lbl, gc);

        gc.gridx = 1; gc.weightx = 0.65;
        gc.insets = new Insets(7, 0, 7, 0);
        form.add(field, gc);
        gc.insets = new Insets(7, 0, 7, 12); // reset
    }

    // ══════════════════════════════════════════════════════════════════════════
    // STATUS CELL RENDERER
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
                    case "Active":     setForeground(new Color(39, 174, 96));  break;
                    case "KT":         setForeground(new Color(192, 57, 43));  break;
                    case "Passed Out": setForeground(new Color(52,  73, 94));  break;
                    default:           setForeground(new Color(44,  62, 80));  break;
                }
            }
            return this;
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // LOGOUT
    // ══════════════════════════════════════════════════════════════════════════
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Confirm Logout",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginWindow();
            dispose();
        }
    }
}