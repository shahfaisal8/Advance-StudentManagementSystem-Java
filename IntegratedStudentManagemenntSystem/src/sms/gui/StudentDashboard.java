package sms.gui;

import sms.*;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * Student Dashboard - View personal information, results, and GPA (Polished)
 */
public class StudentDashboard extends JFrame {

    // ── Colour palette (matches AdminDashboard & FacultyDashboard) ─────────────
    private static final Color CLR_BG         = new Color(245, 247, 250);
    private static final Color CLR_WHITE      = Color.WHITE;
    private static final Color CLR_PRIMARY    = new Color(41,  128, 185);
    private static final Color CLR_SUCCESS    = new Color(39,  174,  96);
    private static final Color CLR_DANGER     = new Color(192,  57,  43);
    private static final Color CLR_ORANGE     = new Color(211,  84,   0);
    private static final Color CLR_PURPLE     = new Color(142,  68, 173);
    private static final Color CLR_TEAL       = new Color(22,  160, 133);
    private static final Color CLR_DARK       = new Color(44,   62,  80);
    private static final Color CLR_MUTED      = new Color(120, 140, 160);
    private static final Color CLR_BORDER     = new Color(200, 215, 230);
    private static final Color CLR_ROW_ALT    = new Color(235, 243, 251);
    private static final Color CLR_ROW_GOOD   = new Color(220, 250, 235);
    private static final Color CLR_ROW_BAD    = new Color(254, 226, 226);

    // ── Typography ─────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font FONT_SUB        = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION    = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_CARD_TITLE = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_CARD_VAL   = new Font("Segoe UI", Font.BOLD,  32);
    private static final Font FONT_BTN        = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_TABLE      = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL      = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_VALUE      = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_MENU       = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TAB        = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_GPA        = new Font("Segoe UI", Font.BOLD,  18);

    private Student student;
    private JTabbedPane tabbedPane;

    // ══════════════════════════════════════════════════════════════════════════
    public StudentDashboard(Student student) {
        this.student = student;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    /**
     * Builds (or rebuilds) the entire UI — used both on construction and
     * on refresh. Eliminates the duplicated inline UI code from the original.
     */
    private void buildUI() {
        setTitle("Student Dashboard — " + student.name);
        setSize(1000, 680);
        getContentPane().removeAll();
        getContentPane().setBackground(CLR_BG);

        createMenuBar();

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(CLR_BG);
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_TAB);
        tabbedPane.setBackground(CLR_BG);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        tabbedPane.addTab("  📊 Dashboard  ",    createDashboardPanel());
        tabbedPane.addTab("  📝 Exam Results  ", createResultsPanel());
        tabbedPane.addTab("  ✓ Attendance  ",    createAttendancePanel());
        tabbedPane.addTab("  ℹ Personal Info  ", createPersonalInfoPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
        revalidate();
        repaint();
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

        JMenuItem refreshItem = new JMenuItem("Refresh Data");
        refreshItem.setFont(FONT_MENU);
        refreshItem.setForeground(CLR_DARK);
        refreshItem.addActionListener(e -> refreshData());

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setFont(FONT_MENU);
        logoutItem.setForeground(CLR_DARK);
        logoutItem.addActionListener(e -> logout());

        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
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

        JLabel welcomeLabel = new JLabel("Welcome, " + student.name);
        welcomeLabel.setFont(FONT_TITLE);
        welcomeLabel.setForeground(CLR_WHITE);

        JLabel idLabel = new JLabel(
            "Student ID: " + student.studentId + "   |   " + student.degreeProgram);
        idLabel.setFont(FONT_SUB);
        idLabel.setForeground(new Color(210, 230, 250));

        left.add(welcomeLabel);
        left.add(Box.createRigidArea(new Dimension(0, 4)));
        left.add(idLabel);
        panel.add(left, BorderLayout.WEST);

        // Right: refresh + logout buttons
        JButton refreshBtn = headerButton("🔄 Refresh", new Color(52, 152, 219));
        refreshBtn.addActionListener(e -> refreshData());

        JButton logoutBtn = headerButton("Logout", CLR_DANGER);
        logoutBtn.addActionListener(e -> logout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(refreshBtn);
        right.add(logoutBtn);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // DASHBOARD TAB
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBackground(CLR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // ── Stat cards ───────────────────────────────────────────────────────
        double gpa = ExamServices.calculateGPA(student);

        double totalAtt = 0; int subCount = 0;
        for (AttendanceRecord ar : student.attendanceRecords) {
            totalAtt += ar.getAttendancePercentage(); subCount++;
        }
        double avgAtt = subCount > 0 ? totalAtt / subCount : 0;

        int ktCount = 0;
        for (ExamResult er : student.examResults) if (er.isKT) ktCount++;

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 18, 18));
        statsPanel.setOpaque(false);
        statsPanel.add(buildStatCard("Current Year",    student.currentYear,                   new Color(52,  152, 219)));
        statsPanel.add(buildStatCard("Semester",        String.valueOf(student.currentSemester), new Color(46,  204, 113)));
        statsPanel.add(buildStatCard("Status",          student.status,                         getStatusColor(student.status)));
        statsPanel.add(buildStatCard("GPA",             String.format("%.2f", gpa),             CLR_PURPLE));
        statsPanel.add(buildStatCard("Avg Attendance",  String.format("%.1f%%", avgAtt),        CLR_TEAL));
        statsPanel.add(buildStatCard("KT Subjects",     String.valueOf(ktCount),
                                     ktCount > 0 ? CLR_DANGER : CLR_SUCCESS));
        panel.add(statsPanel, BorderLayout.CENTER);

        // ── Quick-action buttons (now actually wired up) ─────────────────────
        JButton viewResultsBtn    = styledButton("📝  View Exam Results", CLR_PRIMARY);
        JButton viewAttendanceBtn = styledButton("✓  View Attendance",   CLR_TEAL);

        // FIX: original buttons had NO action listener — these were dead buttons
        viewResultsBtn.addActionListener(e    -> tabbedPane.setSelectedIndex(1));
        viewAttendanceBtn.addActionListener(e -> tabbedPane.setSelectedIndex(2));

        JPanel linksPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        linksPanel.setOpaque(false);
        linksPanel.add(viewResultsBtn);
        linksPanel.add(viewAttendanceBtn);
        panel.add(linksPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildStatCard(String title, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(new Color(255, 255, 255, 200));
        titleLabel.setFont(FONT_CARD_TITLE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(CLR_WHITE);
        valueLabel.setFont(FONT_CARD_VAL);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(valueLabel);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private Color getStatusColor(String status) {
        switch (status) {
            case "Active":     return CLR_SUCCESS;
            case "KT":         return CLR_DANGER;
            case "Passed Out": return new Color(52, 73, 94);
            default:           return new Color(149, 165, 166);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // EXAM RESULTS TAB
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(CLR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ── GPA summary bar ──────────────────────────────────────────────────
        double gpa = ExamServices.calculateGPA(student);

        JPanel gpaBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        gpaBar.setBackground(CLR_WHITE);
        gpaBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        JLabel gpaTitle = new JLabel("Overall Performance:");
        gpaTitle.setFont(FONT_SECTION);
        gpaTitle.setForeground(CLR_DARK);

        JLabel gpaLabel = new JLabel("GPA  " + String.format("%.2f", gpa) + " / 10.0");
        gpaLabel.setFont(FONT_GPA);
        gpaLabel.setForeground(gpa >= 8.0 ? CLR_SUCCESS : gpa >= 6.0 ? CLR_ORANGE : CLR_DANGER);

        gpaBar.add(gpaTitle);
        gpaBar.add(gpaLabel);
        panel.add(gpaBar, BorderLayout.NORTH);

        // ── Results table ────────────────────────────────────────────────────
        String[] columns = {"Subject Code", "Internal", "External", "Total", "Grade", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (ExamResult er : student.examResults) {
            model.addRow(new Object[]{
                er.subjectCode, er.internalMarks, er.externalMarks,
                er.getTotalMarks(), er.grade,
                er.isKT ? "KT (Failed)" : "Passed"
            });
        }

        JTable table = buildTable(model, (tbl, val, sel, row, col) -> {
            if (!sel) {
                String status = String.valueOf(tbl.getValueAt(row, 5));
                return status.contains("KT") ? CLR_ROW_BAD : CLR_WHITE;
            }
            return null;
        });
        // Colour the Status column (index 5)
        table.getColumnModel().getColumn(5).setCellRenderer(new ResultStatusRenderer());

        JScrollPane scroll = styledScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ATTENDANCE TAB
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(CLR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ── Average attendance bar ────────────────────────────────────────────
        double totalAtt = 0; int subCount = 0;
        for (AttendanceRecord ar : student.attendanceRecords) {
            totalAtt += ar.getAttendancePercentage(); subCount++;
        }
        double avgAtt = subCount > 0 ? totalAtt / subCount : 0;

        JPanel attBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        attBar.setBackground(CLR_WHITE);
        attBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        JLabel attTitle = new JLabel("Overall Attendance:");
        attTitle.setFont(FONT_SECTION);
        attTitle.setForeground(CLR_DARK);

        JLabel avgLabel = new JLabel(String.format("%.1f%%", avgAtt) +
            (avgAtt >= 75 ? "  ✓ Eligible" : "  ✗ Below 75%"));
        avgLabel.setFont(FONT_GPA);
        avgLabel.setForeground(avgAtt >= 75 ? CLR_SUCCESS : CLR_DANGER);

        attBar.add(attTitle);
        attBar.add(avgLabel);
        panel.add(attBar, BorderLayout.NORTH);

        // ── Attendance table ──────────────────────────────────────────────────
        String[] columns = {"Subject", "Total Lectures", "Attended", "Percentage", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (AttendanceRecord ar : student.attendanceRecords) {
            double pct = ar.getAttendancePercentage();
            model.addRow(new Object[]{
                ar.subjectCode, ar.totalLectures, ar.attendedLectures,
                String.format("%.1f%%", pct),
                ar.isEligible() ? "Eligible" : "Below 75%"
            });
        }

        JTable table = buildTable(model, (tbl, val, sel, row, col) -> {
            if (!sel) {
                String status = String.valueOf(tbl.getValueAt(row, 4));
                return status.contains("Below") ? CLR_ROW_BAD : CLR_ROW_GOOD;
            }
            return null;
        });
        // Colour the Status column (index 4)
        table.getColumnModel().getColumn(4).setCellRenderer(new AttendanceStatusRenderer());

        JScrollPane scroll = styledScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PERSONAL INFO TAB
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel createPersonalInfoPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(CLR_BG);

        // White card
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(CLR_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CLR_BORDER),
            BorderFactory.createEmptyBorder(24, 32, 24, 32)
        ));
        card.setPreferredSize(new Dimension(520, 420));

        JLabel cardTitle = new JLabel("Personal Information");
        cardTitle.setFont(FONT_SECTION);
        cardTitle.setForeground(CLR_PRIMARY);
        cardTitle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CLR_BORDER),
            BorderFactory.createEmptyBorder(0, 0, 14, 0)
        ));
        card.add(cardTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(CLR_WHITE);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill   = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(8, 0, 8, 20);

        String[][] rows = {
            {"Student ID",       String.valueOf(student.studentId)},
            {"Full Name",        student.name},
            {"Email",            student.getEmail()},
            {"Phone",            student.getPhoneNumber()},
            {"Program",          student.degreeProgram},
            {"Current Year",     student.currentYear},
            {"Current Semester", String.valueOf(student.currentSemester)},
            {"Status",           student.status}
        };

        for (int i = 0; i < rows.length; i++) {
            gc.gridy = i;

            gc.gridx  = 0; gc.weightx = 0.38;
            JLabel lbl = new JLabel(rows[i][0] + ":");
            lbl.setFont(FONT_LABEL);
            lbl.setForeground(CLR_MUTED);
            grid.add(lbl, gc);

            gc.gridx  = 1; gc.weightx = 0.62;
            gc.insets = new Insets(8, 0, 8, 0);
            String raw = rows[i][1];
            JLabel val = new JLabel(raw != null && !raw.isEmpty() ? raw : "N/A");
            val.setFont(FONT_VALUE);
            // Colour the status value
            if (rows[i][0].equals("Status")) {
                val.setForeground(getStatusColor(raw != null ? raw : ""));
                val.setFont(new Font("Segoe UI", Font.BOLD, 13));
            } else {
                val.setForeground(CLR_DARK);
            }
            grid.add(val, gc);
            gc.insets = new Insets(8, 0, 8, 20); // reset
        }

        card.add(grid, BorderLayout.CENTER);
        outer.add(card);
        return outer;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // REFRESH & LOGOUT
    // ══════════════════════════════════════════════════════════════════════════
    private void refreshData() {
        Student fresh = DBHandler.getStudent(student.studentId);
        if (fresh != null) {
            student = fresh;
            buildUI(); // single call — no duplicated UI code
            JOptionPane.showMessageDialog(this, "Data refreshed successfully.", "Refreshed", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to refresh data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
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

    // ══════════════════════════════════════════════════════════════════════════
    // UI FACTORY HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Functional interface so each table can supply its own row-colour logic
     * without duplicating the entire renderer.
     */
    @FunctionalInterface
    interface RowColorProvider {
        /** Return the desired background colour, or null to use the default alternating colour. */
        Color getColor(JTable table, Object value, boolean selected, int row, int col);
    }

    private JTable buildTable(DefaultTableModel model, RowColorProvider rowColor) {
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    Color override = rowColor.getColor(this, getValueAt(row, col), false, row, col);
                    c.setBackground(override != null ? override : (row % 2 == 0 ? CLR_WHITE : CLR_ROW_ALT));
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

        // Custom header renderer — guaranteed correct colours on all platforms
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

    private JScrollPane styledScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(CLR_BORDER));
        sp.getViewport().setBackground(CLR_WHITE);
        return sp;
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
        btn.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited (MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JButton headerButton(String text, Color bg) {
        JButton btn = styledButton(text, bg);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        return btn;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // STATUS CELL RENDERERS
    // ══════════════════════════════════════════════════════════════════════════
    private static class ResultStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!sel && val != null) {
                setForeground(val.toString().contains("KT")
                    ? new Color(192, 57, 43)
                    : new Color(39, 174, 96));
            }
            return this;
        }
    }

    private static class AttendanceStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (!sel && val != null) {
                setForeground(val.toString().contains("Below")
                    ? new Color(192, 57, 43)
                    : new Color(39, 174, 96));
            }
            return this;
        }
    }
}