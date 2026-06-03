package sms;

import java.util.Random;

/**
 * Database Seeder - Populates database with dummy data for testing/presentation
 * Run this AFTER connecting to database and creating tables
 */
public class DatabaseSeeder {
    
    private static Random random = new Random();
    
    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("  DATABASE SEEDER - Populating Dummy Data  ");
        System.out.println("===========================================\n");
        
        // Connect to database
        DatabaseConfig.setCredentials(
            "jdbc:mysql://localhost:3306/studentsdb",
            "root",
            "faisal123"  // Your MySQL password here
        );
        
        if (!DatabaseConfig.testConnection()) {
            System.err.println("❌ Failed to connect to database!");
            System.err.println("Please ensure MySQL is running and credentials are correct.");
            return;
        }
        
        System.out.println("✓ Connected to database successfully!\n");
        
        // Create tables if they don't exist
        DatabaseConfig.createTables();
        
        // Seed data
        System.out.println("📚 Seeding Subjects...");
        seedSubjects();
        
        System.out.println("👨‍🏫 Seeding Faculty...");
        seedFaculty();
        
        System.out.println("👥 Seeding Students...");
        seedStudents();
        
        System.out.println("📊 Seeding Exam Results...");
        seedExamResults();
        
        System.out.println("✓ Seeding Attendance Records...");
        seedAttendance();
        
        System.out.println("\n===========================================");
        System.out.println("  ✅ DATABASE SEEDING COMPLETED!  ");
        System.out.println("===========================================");
        System.out.println("\n📊 Summary:");
        printSummary();
        
        System.out.println("\n🔐 Login Credentials:");
        System.out.println("===========================================");
        System.out.println("Admin:");
        System.out.println("  Username: admin");
        System.out.println("  Password: admin123");
        System.out.println("\nFaculty (any from above):");
        System.out.println("  ID: 1001-1006");
        System.out.println("  Password: [Faculty Name]");
        System.out.println("\nStudents (any from above):");
        System.out.println("  ID: 101-150");
        System.out.println("  Password: [Student Name]");
        System.out.println("===========================================");
    }
    
    /**
     * Seed subjects for different semesters
     */
    private static void seedSubjects() {
        String[][] subjects = {
            // Semester 1
            {"CS101", "Programming in C", "4", "1", "Computer Science", "Theory"},
            {"MAT101", "Mathematics I", "4", "1", "Mathematics", "Theory"},
            {"PHY101", "Physics", "3", "1", "Physics", "Theory"},
            {"ENG101", "English Communication", "3", "1", "English", "Theory"},
            {"CS102", "C Programming Lab", "2", "1", "Computer Science", "Practical"},
            
            // Semester 2
            {"CS201", "Data Structures", "4", "2", "Computer Science", "Theory"},
            {"MAT201", "Mathematics II", "4", "2", "Mathematics", "Theory"},
            {"CS202", "Database Management", "4", "2", "Computer Science", "Theory"},
            {"CS203", "DS Lab", "2", "2", "Computer Science", "Practical"},
            {"ENV201", "Environmental Studies", "2", "2", "General", "Theory"},
            
            // Semester 3
            {"CS301", "Object Oriented Programming", "4", "3", "Computer Science", "Theory"},
            {"CS302", "Operating Systems", "4", "3", "Computer Science", "Theory"},
            {"CS303", "Web Technologies", "4", "3", "Computer Science", "Theory"},
            {"CS304", "OOP Lab", "2", "3", "Computer Science", "Practical"},
            {"MAT301", "Discrete Mathematics", "4", "3", "Mathematics", "Theory"},
            
            // Semester 4
            {"CS401", "Software Engineering", "4", "4", "Computer Science", "Theory"},
            {"CS402", "Computer Networks", "4", "4", "Computer Science", "Theory"},
            {"CS403", "Python Programming", "4", "4", "Computer Science", "Theory"},
            {"CS404", "Python Lab", "2", "4", "Computer Science", "Practical"},
            {"CS405", "Software Project", "4", "4", "Computer Science", "Project"}
        };
        
        for (String[] sub : subjects) {
            Subject subject = new Subject(sub[0], sub[1], 
                Integer.parseInt(sub[2]), Integer.parseInt(sub[3]));
            subject.department = sub[4];
            subject.subjectType = sub[5];
            
            if (DBHandler.addSubject(subject)) {
                System.out.println("  ✓ Added: " + sub[0] + " - " + sub[1]);
            }
        }
        System.out.println();
    }
    
    /**
     * Seed faculty members
     */
    private static void seedFaculty() {
        String[][] facultyData = {
            {"1001", "Dr. Rajesh Kumar", "Computer Science", "Professor"},
            {"1002", "Prof. Priya Sharma", "Computer Science", "Associate Professor"},
            {"1003", "Dr. Amit Patel", "Mathematics", "Professor"},
            {"1004", "Prof. Sneha Desai", "Computer Science", "Assistant Professor"},
            {"1005", "Dr. Vikram Singh", "Computer Science", "Associate Professor"},
            {"1006", "Prof. Anjali Mehta", "Mathematics", "Assistant Professor"}
        };
        
        for (String[] fac : facultyData) {
            Faculty faculty = new Faculty(Integer.parseInt(fac[0]), fac[1]);
            faculty.department = fac[2];
            faculty.designation = fac[3];
            faculty.setEmail(fac[1].toLowerCase().replace(" ", ".") + "@college.edu");
            faculty.setPhoneNumber("98765" + String.format("%05d", random.nextInt(100000)));
            
            // Assign subjects based on department
            if (fac[2].equals("Computer Science")) {
                assignComputerScienceSubjects(faculty);
            } else {
                assignMathSubjects(faculty);
            }
            
            if (DBHandler.addFaculty(faculty)) {
                System.out.println("  ✓ Added: " + fac[0] + " - " + fac[1] + 
                                 " (" + fac[3] + ")");
            }
        }
        System.out.println();
    }
    
    private static void assignComputerScienceSubjects(Faculty faculty) {
        String[] csSubjects = {"CS101", "CS201", "CS301", "CS401", "CS102", "CS203"};
        int numSubjects = 2 + random.nextInt(3); // 2-4 subjects
        for (int i = 0; i < numSubjects && i < csSubjects.length; i++) {
            faculty.assignedSubjects.add(csSubjects[i]);
        }
    }
    
    private static void assignMathSubjects(Faculty faculty) {
        faculty.assignedSubjects.add("MAT101");
        faculty.assignedSubjects.add("MAT201");
        if (random.nextBoolean()) {
            faculty.assignedSubjects.add("MAT301");
        }
    }
    
    /**
     * Seed students
     */
    private static void seedStudents() {
        String[] firstNames = {
            "Rahul", "Priya", "Amit", "Sneha", "Vikram", "Anjali", "Rohan", "Neha",
            "Arjun", "Pooja", "Karan", "Divya", "Aditya", "Riya", "Harsh", "Kavya",
            "Siddharth", "Ishita", "Varun", "Meera", "Nikhil", "Shreya", "Abhishek", "Tanvi",
            "Aarav", "Ananya", "Dev", "Isha", "Arnav", "Zara", "Vihaan", "Sara"
        };
        
        String[] lastNames = {
            "Sharma", "Patel", "Kumar", "Singh", "Reddy", "Nair", "Chopra", "Gupta",
            "Shah", "Desai", "Malhotra", "Kapoor", "Verma", "Agarwal", "Joshi", "Mehta"
        };
        
        String[] programs = {"BScIT", "BCA", "MCA", "BSc"};
        String[] years = {"FY", "SY", "TY"};
        int[] semesters = {1, 2, 3, 4, 5, 6};
        
        int studentId = 101;
        
        // Create 50 students
        for (int i = 0; i < 50; i++) {
            String firstName = firstNames[random.nextInt(firstNames.length)];
            String lastName = lastNames[random.nextInt(lastNames.length)];
            String fullName = firstName + " " + lastName;
            String program = programs[random.nextInt(programs.length)];
            
            Student student = new Student(studentId, fullName, program);
            
            // Set year and semester
            int semIndex = random.nextInt(semesters.length);
            student.currentSemester = semesters[semIndex];
            student.currentYear = years[semIndex / 2]; // 1-2=FY, 3-4=SY, 5-6=TY
            
            // Set contact info
            student.setEmail(firstName.toLowerCase() + "." + lastName.toLowerCase() + "@student.edu");
            student.setPhoneNumber("98" + String.format("%08d", random.nextInt(100000000)));
            
            // 10% chance of KT status
            if (random.nextInt(100) < 10) {
                student.status = "KT";
            } else {
                student.status = "Active";
            }
            
            if (DBHandler.addStudent(student)) {
                System.out.println("  ✓ Added: " + studentId + " - " + fullName + 
                                 " (" + program + ", Sem " + student.currentSemester + ")");
            }
            
            studentId++;
        }
        System.out.println();
    }
    
    /**
     * Seed exam results for students
     */
    private static void seedExamResults() {
        for (int studentId = 101; studentId <= 150; studentId++) {
            Student student = DBHandler.getStudent(studentId);
            if (student == null) continue;
            
            // Get subjects for student's semester
            String[] subjectsForSem = getSubjectsForSemester(student.currentSemester);
            
            for (String subjectCode : subjectsForSem) {
                ExamResult result = new ExamResult(subjectCode);
                
                // Generate marks based on student status
                if (student.status.equals("KT")) {
                    // KT students have at least one failed subject
                    if (random.nextBoolean()) {
                        result.internalMarks = 10 + random.nextInt(15); // 10-24
                        result.externalMarks = 15 + random.nextInt(20); // 15-34
                    } else {
                        result.internalMarks = 20 + random.nextInt(10); // 20-29
                        result.externalMarks = 45 + random.nextInt(25); // 45-69
                    }
                } else {
                    // Active students have passing marks
                    result.internalMarks = 20 + random.nextInt(11); // 20-30
                    result.externalMarks = 45 + random.nextInt(26); // 45-70
                }
                
                result.calculateGrade();
                DBHandler.saveExamResult(studentId, result);
            }
            
            System.out.println("  ✓ Results for Student ID: " + studentId);
        }
        System.out.println();
    }
    
    /**
     * Seed attendance records
     */
    private static void seedAttendance() {
        for (int studentId = 101; studentId <= 150; studentId++) {
            Student student = DBHandler.getStudent(studentId);
            if (student == null) continue;
            
            String[] subjectsForSem = getSubjectsForSemester(student.currentSemester);
            
            for (String subjectCode : subjectsForSem) {
                int totalLectures = 40 + random.nextInt(21); // 40-60 lectures
                int attendedLectures;
                
                // Generate realistic attendance
                double attendancePercent = 60 + random.nextInt(36); // 60-95%
                attendedLectures = (int) (totalLectures * attendancePercent / 100);
                
                // Some students have low attendance
                if (random.nextInt(100) < 15) { // 15% students
                    attendancePercent = 50 + random.nextInt(20); // 50-69%
                    attendedLectures = (int) (totalLectures * attendancePercent / 100);
                }
                
                DBHandler.updateAttendance(studentId, subjectCode, totalLectures, attendedLectures);
            }
            
            System.out.println("  ✓ Attendance for Student ID: " + studentId);
        }
        System.out.println();
    }
    
    /**
     * Get subjects for a given semester
     */
    private static String[] getSubjectsForSemester(int semester) {
        switch (semester) {
            case 1:
                return new String[]{"CS101", "MAT101", "PHY101", "ENG101", "CS102"};
            case 2:
                return new String[]{"CS201", "MAT201", "CS202", "CS203", "ENV201"};
            case 3:
                return new String[]{"CS301", "CS302", "CS303", "CS304", "MAT301"};
            case 4:
                return new String[]{"CS401", "CS402", "CS403", "CS404", "CS405"};
            case 5:
                return new String[]{"CS101", "CS201", "CS301"}; // Simplified for sem 5
            case 6:
                return new String[]{"CS201", "CS301", "CS401"}; // Simplified for sem 6
            default:
                return new String[]{"CS101", "MAT101"};
        }
    }
    
    /**
     * Print summary of seeded data
     */
    private static void printSummary() {
        int totalStudents = DBHandler.getAllStudents().size();
        int totalFaculty = DBHandler.getAllFaculty().size();
        int totalSubjects = DBHandler.getAllSubjects().size();
        
        int activeStudents = 0;
        int ktStudents = 0;
        
        for (Student s : DBHandler.getAllStudents()) {
            if (s.status.equals("Active")) activeStudents++;
            else if (s.status.equals("KT")) ktStudents++;
        }
        
        System.out.println("  📚 Total Subjects: " + totalSubjects);
        System.out.println("  👨‍🏫 Total Faculty: " + totalFaculty);
        System.out.println("  👥 Total Students: " + totalStudents);
        System.out.println("     - Active: " + activeStudents);
        System.out.println("     - KT: " + ktStudents);
        System.out.println("  📊 Exam Results: ~" + (totalStudents * 5) + " records");
        System.out.println("  ✓ Attendance Records: ~" + (totalStudents * 5) + " records");
    }
}
