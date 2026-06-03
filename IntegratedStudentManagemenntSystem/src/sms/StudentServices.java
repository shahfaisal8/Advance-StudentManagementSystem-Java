package sms;

public class StudentServices {

    /* =========================
       STUDENT ADMISSION
       ========================= */

    public static void admitStudent(int studentId, String name, String degreeProgram) {
        Student student = new Student(studentId, name, degreeProgram);
        DataStore.students.add(student);
    }

    public static Student findStudentById(int studentId) {
        for (Student s : DataStore.students) {
            if (s.studentId == studentId) {
                return s;
            }
        }
        return null;
    }

    /* =========================
       SEMESTER PROGRESSION
       ========================= */

    public static void promoteStudent(Student student) {
        if (student.currentSemester < 6) {
            student.currentSemester++;
            updateYear(student);
        } else {
            student.status = "Passed Out";
        }
    }

    private static void updateYear(Student student) {
        if (student.currentSemester <= 2) {
            student.currentYear = "FY";
        } else if (student.currentSemester <= 4) {
            student.currentYear = "SY";
        } else {
            student.currentYear = "TY";
        }
    }

    /* =========================
       ATTENDANCE MANAGEMENT
       ========================= */

    public static void markAttendance(Student student, String subjectCode, boolean present) {

        AttendanceRecord record = getAttendanceRecord(student, subjectCode);

        record.totalLectures++;

        if (present) {
            record.attendedLectures++;
        }
    }

    private static AttendanceRecord getAttendanceRecord(Student student, String subjectCode) {

        for (AttendanceRecord ar : student.attendanceRecords) {
            if (ar.subjectCode.equalsIgnoreCase(subjectCode)) {
                return ar;
            }
        }

        AttendanceRecord newRecord = new AttendanceRecord(subjectCode);
        student.attendanceRecords.add(newRecord);
        return newRecord;
    }

    public static double calculateAttendancePercentage(Student student, String subjectCode) {

        AttendanceRecord record = getAttendanceRecord(student, subjectCode);

        if (record.totalLectures == 0) return 0.0;

        return (record.attendedLectures * 100.0) / record.totalLectures;
    }

    public static boolean isAttendanceEligible(Student student, String subjectCode) {
        return calculateAttendancePercentage(student, subjectCode) >= 75.0;
    }

    /* =========================
       STUDENT LISTING
       ========================= */

    public static void listAllStudents() {
        for (Student s : DataStore.students) {
            System.out.println(
                "ID: " + s.studentId +
                " | Name: " + s.name +
                " | Program: " + s.degreeProgram +
                " | Year: " + s.currentYear +
                " | Sem: " + s.currentSemester +
                " | Status: " + s.status
            );
        }
    }
}
