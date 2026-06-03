package sms;

public class AuthServices {

    // ===============================
    // ROLE CONSTANTS
    // ===============================
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_FACULTY = "FACULTY";
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_INVALID = "INVALID";

    // ===============================
    // ADMIN LOGIN (HARDCODED)
    // ===============================
    public static String adminLogin(String username, String password) {
        if (username.equals("admin") && password.equals("admin123")) {
            return ROLE_ADMIN;
        }
        return ROLE_INVALID;
    }

    // ===============================
    // STUDENT LOGIN
    // ===============================
    public static Student studentLogin(int studentId, String name) {
        for (Student s : DataStore.students) {
            if (s.studentId == studentId && s.name.equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }

    // ===============================
    // FACULTY LOGIN
    // ===============================
    public static Faculty facultyLogin(int facultyId, String name) {
        for (Faculty f : DataStore.facultyList) {
            if (f.facultyId == facultyId && f.name.equalsIgnoreCase(name)) {
                return f;
            }
        }
        return null;
    }
}
