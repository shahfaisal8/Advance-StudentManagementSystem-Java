package sms;

import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        DataStore.loadData();

        System.out.println("========================================");
        System.out.println(" Integrated Academic & Student Management System ");
        System.out.println("========================================");

        System.out.println("Login As:");
        System.out.println("1. Admin");
        System.out.println("2. Faculty");
        System.out.println("3. Student");
        System.out.print("Choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {

            case 1:
                adminLogin();
                break;

            case 2:
                facultyLogin();
                break;

            case 3:
                studentLogin();
                break;

            default:
                System.out.println("Invalid choice.");
        }

        DataStore.saveData();
        sc.close();
        System.out.println("System closed safely.");
    }

    /* =========================
       ADMIN DASHBOARD
       ========================= */

    static void adminLogin() {
        System.out.print("Username: ");
        String u = sc.nextLine();
        System.out.print("Password: ");
        String p = sc.nextLine();

        if (!AuthServices.adminLogin(u, p).equals(AuthServices.ROLE_ADMIN)) {
            System.out.println("Invalid admin credentials.");
            return;
        }

        int ch;
        do {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println("1. Add Subject");
            System.out.println("2. Add Faculty");
            System.out.println("3. Admit Student");
            System.out.println("4. View Students");
            System.out.println("5. Exit");
            System.out.print("Choice: ");

            ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Subject Code: ");
                    String code = sc.nextLine();
                    System.out.print("Subject Name: ");
                    String name = sc.nextLine();
                    System.out.print("Credits: ");
                    int credits = sc.nextInt();
                    System.out.print("Semester: ");
                    int sem = sc.nextInt();
                    sc.nextLine();

                    AcademicServices.addSubject(code, name, credits, sem);
                    System.out.println("Subject added.");
                    break;

                case 2:
                    System.out.print("Faculty ID: ");
                    int fid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Faculty Name: ");
                    String fname = sc.nextLine();

                    AcademicServices.addFaculty(fid, fname);
                    System.out.println("Faculty added.");
                    break;

                case 3:
                    System.out.print("Student ID: ");
                    int sid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Student Name: ");
                    String sname = sc.nextLine();
                    System.out.print("Program: ");
                    String prog = sc.nextLine();

                    StudentServices.admitStudent(sid, sname, prog);
                    System.out.println("Student admitted.");
                    break;

                case 4:
                    StudentServices.listAllStudents();
                    break;
            }

        } while (ch != 5);
    }

    /* =========================
       FACULTY DASHBOARD
       ========================= */

    static void facultyLogin() {
        System.out.print("Faculty ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();

        Faculty faculty = AuthServices.facultyLogin(id, name);
        if (faculty == null) {
            System.out.println("Invalid faculty credentials.");
            return;
        }

        System.out.print("Student ID: ");
        int sid = sc.nextInt();
        sc.nextLine();

        Student student = StudentServices.findStudentById(sid);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.print("Subject Code: ");
        String sub = sc.nextLine();
        System.out.print("Internal Marks: ");
        int in = sc.nextInt();
        System.out.print("External Marks: ");
        int ex = sc.nextInt();
        sc.nextLine();

        ExamServices.enterMarks(student, sub, in, ex);
        System.out.println("Marks updated.");
    }

    /* =========================
       STUDENT DASHBOARD
       ========================= */

    static void studentLogin() {
        System.out.print("Student ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();

        Student student = AuthServices.studentLogin(id, name);
        if (student == null) {
            System.out.println("Invalid student credentials.");
            return;
        }

        ExamServices.generateStudentReport(student);
    }
}
