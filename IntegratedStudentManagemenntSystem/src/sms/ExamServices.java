package sms;

public class ExamServices {

    /* =========================
       MARKS ENTRY & EVALUATION
       ========================= */

    public static void enterMarks(Student student, String subjectCode,
                                  int internal, int external) {

        ExamResult result = getExamResult(student, subjectCode);

        result.internalMarks = internal;
        result.externalMarks = external;

        int total = internal + external;

        if (total >= 40) {
            result.grade = calculateGrade(total);
            result.isKT = false;
        } else {
            result.grade = "F";
            result.isKT = true;
            student.status = "KT";
        }
    }

    private static ExamResult getExamResult(Student student, String subjectCode) {

        for (ExamResult er : student.examResults) {
            if (er.subjectCode.equalsIgnoreCase(subjectCode)) {
                return er;
            }
        }

        ExamResult newResult = new ExamResult(subjectCode);
        student.examResults.add(newResult);
        return newResult;
    }

    /* =========================
       GRADE & GPA LOGIC
       ========================= */

    private static String calculateGrade(int total) {
        if (total >= 75) return "A";
        if (total >= 60) return "B";
        if (total >= 50) return "C";
        return "D";
    }

    private static int gradePoint(String grade) {
        switch (grade) {
            case "A": return 10;
            case "B": return 8;
            case "C": return 6;
            case "D": return 4;
            default: return 0;
        }
    }

    public static double calculateGPA(Student student) {

        int totalPoints = 0;
        int subjectCount = 0;

        for (ExamResult er : student.examResults) {
            totalPoints += gradePoint(er.grade);
            subjectCount++;
        }

        if (subjectCount == 0) return 0.0;
        return (double) totalPoints / subjectCount;
    }

    /* =========================
       KT & RE-EXAM MANAGEMENT
       ========================= */

    public static void clearKT(Student student, String subjectCode,
                               int newInternal, int newExternal) {

        ExamResult result = getExamResult(student, subjectCode);

        result.internalMarks = newInternal;
        result.externalMarks = newExternal;

        int total = newInternal + newExternal;

        if (total >= 40) {
            result.grade = calculateGrade(total);
            result.isKT = false;
            updateStudentStatus(student);
        }
    }

    private static void updateStudentStatus(Student student) {
        for (ExamResult er : student.examResults) {
            if (er.isKT) return;
        }
        student.status = "Active";
    }

    /* =========================
       ANALYTICS & REPORTS
       ========================= */

    public static void generateStudentReport(Student student) {

        System.out.println("\n===== STUDENT REPORT =====");
        System.out.println("Name: " + student.name);
        System.out.println("Program: " + student.degreeProgram);
        System.out.println("Status: " + student.status);

        for (ExamResult er : student.examResults) {
            System.out.println(
                er.subjectCode +
                " | Grade: " + er.grade +
                " | KT: " + er.isKT
            );
        }

        System.out.println("GPA: " + calculateGPA(student));
    }

    public static void listTopPerformers() {

        System.out.println("\n===== TOP PERFORMERS =====");

        for (Student s : DataStore.students) {
            double gpa = calculateGPA(s);
            if (gpa >= 8.0) {
                System.out.println(s.name + " | GPA: " + gpa);
            }
        }
    }

    public static void listKTStudents() {

        System.out.println("\n===== KT STUDENTS =====");

        for (Student s : DataStore.students) {
            if (s.status.equals("KT")) {
                System.out.println(s.name);
            }
        }
    }
}
