package sms;

public class AcademicServices {

    /* =========================
       SUBJECT MANAGEMENT
       ========================= */

    public static void addSubject(String code, String name, int credits, int semester) {
        Subject subject = new Subject(code, name, credits, semester);
        DataStore.subjects.add(subject);
    }

    public static Subject findSubjectByCode(String code) {
        for (Subject s : DataStore.subjects) {
            if (s.subjectCode.equalsIgnoreCase(code)) {
                return s;
            }
        }
        return null;
    }

    /* =========================
       FACULTY MANAGEMENT
       ========================= */

    public static void addFaculty(int facultyId, String name) {
        Faculty faculty = new Faculty(facultyId, name);
        DataStore.facultyList.add(faculty);
    }

    public static Faculty findFacultyById(int facultyId) {
        for (Faculty f : DataStore.facultyList) {
            if (f.facultyId == facultyId) {
                return f;
            }
        }
        return null;
    }

    public static void assignSubjectToFaculty(int facultyId, String subjectCode) {
        Faculty faculty = findFacultyById(facultyId);
        Subject subject = findSubjectByCode(subjectCode);

        if (faculty != null && subject != null) {
            faculty.assignedSubjects.add(subject.subjectCode);
        }
    }

    /* =========================
       ACADEMIC STRUCTURE HELPERS
       ========================= */

    public static void listAllSubjects() {
        for (Subject s : DataStore.subjects) {
            System.out.println(
                s.subjectCode + " | " +
                s.subjectName + " | Credits: " +
                s.credits + " | Semester: " +
                s.semester
            );
        }
    }

    public static void listAllFaculty() {
        for (Faculty f : DataStore.facultyList) {
            System.out.println(
                "ID: " + f.facultyId +
                " | Name: " + f.name +
                " | Subjects: " + f.assignedSubjects
            );
        }
    }
}
