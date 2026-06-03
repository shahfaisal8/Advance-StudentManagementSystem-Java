package sms;

import java.sql.*;
import java.util.ArrayList;

/**
 * Database Handler - All database operations for the Student Management System
 */
public class DBHandler {

    /* =========================
       STUDENT OPERATIONS
       ========================= */

    /**
     * Add a new student to database
     */
    public static boolean addStudent(Student student) {
        String sql = "INSERT INTO students (student_id, name, email, phone, degree_program, " +
                     "current_year, current_semester, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, student.studentId);
            pstmt.setString(2, student.name);
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getPhoneNumber());
            pstmt.setString(5, student.degreeProgram);
            pstmt.setString(6, student.currentYear);
            pstmt.setInt(7, student.currentSemester);
            pstmt.setString(8, student.status);

            pstmt.executeUpdate();
            System.out.println("Student added: " + student.name);
            return true;

        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get student by ID
     */
    public static Student getStudent(int studentId) {
        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Student student = new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("degree_program")
                );

                student.setEmail(rs.getString("email") != null ? rs.getString("email") : "");
                student.setPhoneNumber(rs.getString("phone") != null ? rs.getString("phone") : "");
                student.currentYear = rs.getString("current_year");
                student.currentSemester = rs.getInt("current_semester");
                student.status = rs.getString("status");

                student.attendanceRecords = getAttendanceRecords(studentId);
                student.examResults = getExamResults(studentId);

                return student;
            }

        } catch (SQLException e) {
            System.err.println("Error getting student: " + e.getMessage());
        }

        return null;
    }

    /**
     * Get all students
     */
    public static ArrayList<Student> getAllStudents() {
        ArrayList<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY student_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Student student = new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("degree_program")
                );

                student.setEmail(rs.getString("email") != null ? rs.getString("email") : "");
                student.setPhoneNumber(rs.getString("phone") != null ? rs.getString("phone") : "");
                student.currentYear = rs.getString("current_year");
                student.currentSemester = rs.getInt("current_semester");
                student.status = rs.getString("status");

                students.add(student);
            }

        } catch (SQLException e) {
            System.err.println("Error getting all students: " + e.getMessage());
        }

        return students;
    }

    /**
     * Update student information
     */
    public static boolean updateStudent(Student student) {
        String sql = "UPDATE students SET name=?, email=?, phone=?, degree_program=?, " +
                     "current_year=?, current_semester=?, status=? WHERE student_id=?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, student.name);
            pstmt.setString(2, student.getEmail());
            pstmt.setString(3, student.getPhoneNumber());
            pstmt.setString(4, student.degreeProgram);
            pstmt.setString(5, student.currentYear);
            pstmt.setInt(6, student.currentSemester);
            pstmt.setString(7, student.status);
            pstmt.setInt(8, student.studentId);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete student by ID.
     * Also removes their exam results and attendance records to keep
     * the database consistent (avoids orphaned rows).
     */
    public static boolean deleteStudent(int studentId) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Remove dependent rows first to respect foreign-key constraints
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM exam_results WHERE student_id = ?")) {
                    p.setInt(1, studentId);
                    p.executeUpdate();
                }
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM attendance WHERE student_id = ?")) {
                    p.setInt(1, studentId);
                    p.executeUpdate();
                }
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM students WHERE student_id = ?")) {
                    p.setInt(1, studentId);
                    p.executeUpdate();
                }
                conn.commit();
                System.out.println("Student deleted: " + studentId);
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("Error deleting student (rolled back): " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error opening connection for deleteStudent: " + e.getMessage());
            return false;
        }
    }

    /* =========================
       FACULTY OPERATIONS
       ========================= */

    /**
     * Add faculty to database.
     * FIX: original hardcoded email and phone as empty strings — now correctly
     * reads them from the faculty object.
     */
    public static boolean addFaculty(Faculty faculty) {
        String sql = "INSERT INTO faculty (faculty_id, name, email, phone, department, designation) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, faculty.facultyId);
            pstmt.setString(2, faculty.name);
            // FIX: was hardcoded to "" — now uses the actual email/phone values
            pstmt.setString(3, faculty.getEmail() != null ? faculty.getEmail() : "");
            pstmt.setString(4, faculty.getPhoneNumber() != null ? faculty.getPhoneNumber() : "");
            pstmt.setString(5, faculty.department != null ? faculty.department : "");
            pstmt.setString(6, faculty.designation != null ? faculty.designation : "");

            pstmt.executeUpdate();

            // Save any pre-assigned subjects
            for (String subjectCode : faculty.assignedSubjects) {
                assignSubjectToFaculty(faculty.facultyId, subjectCode);
            }

            System.out.println("Faculty added: " + faculty.name);
            return true;

        } catch (SQLException e) {
            System.err.println("Error adding faculty: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get faculty by ID
     */
    public static Faculty getFaculty(int facultyId) {
        String sql = "SELECT * FROM faculty WHERE faculty_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, facultyId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Faculty faculty = new Faculty(
                    rs.getInt("faculty_id"),
                    rs.getString("name")
                );

                faculty.department = rs.getString("department");
                faculty.designation = rs.getString("designation");
                faculty.assignedSubjects = getAssignedSubjects(facultyId);

                return faculty;
            }

        } catch (SQLException e) {
            System.err.println("Error getting faculty: " + e.getMessage());
        }

        return null;
    }

    /**
     * Get all faculty
     */
    public static ArrayList<Faculty> getAllFaculty() {
        ArrayList<Faculty> facultyList = new ArrayList<>();
        String sql = "SELECT * FROM faculty ORDER BY faculty_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Faculty faculty = new Faculty(
                    rs.getInt("faculty_id"),
                    rs.getString("name")
                );

                faculty.department = rs.getString("department");
                faculty.designation = rs.getString("designation");
                faculty.assignedSubjects = getAssignedSubjects(faculty.facultyId);

                facultyList.add(faculty);
            }

        } catch (SQLException e) {
            System.err.println("Error getting all faculty: " + e.getMessage());
        }

        return facultyList;
    }

    /**
     * Delete faculty by ID.
     * Also removes their faculty_subjects assignments to keep the database consistent.
     */
    public static boolean deleteFaculty(int facultyId) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Remove subject assignments first (foreign-key safety)
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM faculty_subjects WHERE faculty_id = ?")) {
                    p.setInt(1, facultyId);
                    p.executeUpdate();
                }
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM faculty WHERE faculty_id = ?")) {
                    p.setInt(1, facultyId);
                    p.executeUpdate();
                }
                conn.commit();
                System.out.println("Faculty deleted: " + facultyId);
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("Error deleting faculty (rolled back): " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error opening connection for deleteFaculty: " + e.getMessage());
            return false;
        }
    }

    /**
     * Assign subject to faculty
     */
    private static boolean assignSubjectToFaculty(int facultyId, String subjectCode) {
        String sql = "INSERT IGNORE INTO faculty_subjects (faculty_id, subject_code) VALUES (?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, facultyId);
            pstmt.setString(2, subjectCode);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error assigning subject: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get subjects assigned to faculty
     */
    private static ArrayList<String> getAssignedSubjects(int facultyId) {
        ArrayList<String> subjects = new ArrayList<>();
        String sql = "SELECT subject_code FROM faculty_subjects WHERE faculty_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, facultyId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                subjects.add(rs.getString("subject_code"));
            }

        } catch (SQLException e) {
            System.err.println("Error getting assigned subjects: " + e.getMessage());
        }

        return subjects;
    }

    /* =========================
       SUBJECT OPERATIONS
       ========================= */

    /**
     * Add subject to database
     */
    public static boolean addSubject(Subject subject) {
        String sql = "INSERT INTO subjects (subject_code, subject_name, credits, semester, " +
                     "department, subject_type) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, subject.subjectCode);
            pstmt.setString(2, subject.subjectName);
            pstmt.setInt(3, subject.credits);
            pstmt.setInt(4, subject.semester);
            pstmt.setString(5, subject.department != null ? subject.department : "");
            pstmt.setString(6, subject.subjectType != null ? subject.subjectType : "Theory");

            pstmt.executeUpdate();
            System.out.println("Subject added: " + subject.subjectCode);
            return true;

        } catch (SQLException e) {
            System.err.println("Error adding subject: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get subject by code
     */
    public static Subject getSubject(String subjectCode) {
        String sql = "SELECT * FROM subjects WHERE subject_code = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, subjectCode);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Subject subject = new Subject(
                    rs.getString("subject_code"),
                    rs.getString("subject_name"),
                    rs.getInt("credits"),
                    rs.getInt("semester")
                );

                subject.department = rs.getString("department");
                subject.subjectType = rs.getString("subject_type");

                return subject;
            }

        } catch (SQLException e) {
            System.err.println("Error getting subject: " + e.getMessage());
        }

        return null;
    }

    /**
     * Get all subjects
     */
    public static ArrayList<Subject> getAllSubjects() {
        ArrayList<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects ORDER BY semester, subject_code";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Subject subject = new Subject(
                    rs.getString("subject_code"),
                    rs.getString("subject_name"),
                    rs.getInt("credits"),
                    rs.getInt("semester")
                );

                subject.department = rs.getString("department");
                subject.subjectType = rs.getString("subject_type");

                subjects.add(subject);
            }

        } catch (SQLException e) {
            System.err.println("Error getting all subjects: " + e.getMessage());
        }

        return subjects;
    }

    /**
     * Delete subject by code.
     * Also removes faculty_subjects assignments that reference this subject.
     */
    public static boolean deleteSubject(String subjectCode) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM faculty_subjects WHERE subject_code = ?")) {
                    p.setString(1, subjectCode);
                    p.executeUpdate();
                }
                try (PreparedStatement p = conn.prepareStatement(
                        "DELETE FROM subjects WHERE subject_code = ?")) {
                    p.setString(1, subjectCode);
                    p.executeUpdate();
                }
                conn.commit();
                System.out.println("Subject deleted: " + subjectCode);
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.err.println("Error deleting subject (rolled back): " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error opening connection for deleteSubject: " + e.getMessage());
            return false;
        }
    }

    /* =========================
       EXAM OPERATIONS
       ========================= */

    /**
     * Save exam result to database
     */
    public static boolean saveExamResult(int studentId, ExamResult result) {
        String sql = "INSERT INTO exam_results (student_id, subject_code, internal_marks, " +
                     "external_marks, total_marks, grade, is_kt, exam_type) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE internal_marks=?, external_marks=?, " +
                     "total_marks=?, grade=?, is_kt=?, exam_type=?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setString(2, result.subjectCode);
            pstmt.setInt(3, result.internalMarks);
            pstmt.setInt(4, result.externalMarks);
            pstmt.setInt(5, result.getTotalMarks());
            pstmt.setString(6, result.grade);
            pstmt.setBoolean(7, result.isKT);
            pstmt.setString(8, result.examType);
            // ON DUPLICATE KEY UPDATE values
            pstmt.setInt(9,  result.internalMarks);
            pstmt.setInt(10, result.externalMarks);
            pstmt.setInt(11, result.getTotalMarks());
            pstmt.setString(12, result.grade);
            pstmt.setBoolean(13, result.isKT);
            pstmt.setString(14, result.examType);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error saving exam result: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get exam results for a student
     */
    public static ArrayList<ExamResult> getExamResults(int studentId) {
        ArrayList<ExamResult> results = new ArrayList<>();
        String sql = "SELECT * FROM exam_results WHERE student_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                ExamResult result = new ExamResult(rs.getString("subject_code"));
                result.internalMarks = rs.getInt("internal_marks");
                result.externalMarks = rs.getInt("external_marks");
                result.totalMarks    = rs.getInt("total_marks");
                result.grade         = rs.getString("grade");
                result.isKT          = rs.getBoolean("is_kt");
                result.examType      = rs.getString("exam_type");

                results.add(result);
            }

        } catch (SQLException e) {
            System.err.println("Error getting exam results: " + e.getMessage());
        }

        return results;
    }

    /* =========================
       ATTENDANCE OPERATIONS
       ========================= */

    /**
     * Insert or update an attendance record
     */
    public static boolean updateAttendance(int studentId, String subjectCode,
                                           int totalLectures, int attendedLectures) {
        String sql = "INSERT INTO attendance (student_id, subject_code, total_lectures, attended_lectures) " +
                     "VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE total_lectures=?, attended_lectures=?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setString(2, subjectCode);
            pstmt.setInt(3, totalLectures);
            pstmt.setInt(4, attendedLectures);
            pstmt.setInt(5, totalLectures);
            pstmt.setInt(6, attendedLectures);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error updating attendance: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get attendance records for a student
     */
    public static ArrayList<AttendanceRecord> getAttendanceRecords(int studentId) {
        ArrayList<AttendanceRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE student_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                AttendanceRecord record = new AttendanceRecord(rs.getString("subject_code"));
                record.totalLectures    = rs.getInt("total_lectures");
                record.attendedLectures = rs.getInt("attended_lectures");

                records.add(record);
            }

        } catch (SQLException e) {
            System.err.println("Error getting attendance records: " + e.getMessage());
        }

        return records;
    }
}