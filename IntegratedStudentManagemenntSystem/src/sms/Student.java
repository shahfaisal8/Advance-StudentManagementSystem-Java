package sms;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public int studentId;
    public String name;
    public String degreeProgram;
    public String currentYear;
    public int currentSemester;
    public String status;
    
    private String email;
    private String phoneNumber;
    private LocalDateTime admissionDate;
    private LocalDateTime lastModified;
    
    public ArrayList<AttendanceRecord> attendanceRecords = new ArrayList<>();
    public ArrayList<ExamResult> examResults = new ArrayList<>();
    public ArrayList<FeeRecord> feeRecords = new ArrayList<>();
    
    public Student(int studentId, String name, String degreeProgram) {
        this.studentId = studentId;
        this.name = name;
        this.degreeProgram = degreeProgram;
        this.currentYear = "FY";
        this.currentSemester = 1;
        this.status = "Active";
        this.email = "";
        this.phoneNumber = "";
        this.admissionDate = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
    }
    
    public String getEmail() {
        return email != null ? email : "";
    }
    
    public void setEmail(String email) {
        this.email = email;
        this.lastModified = LocalDateTime.now();
    }
    
    public String getPhoneNumber() {
        return phoneNumber != null ? phoneNumber : "";
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.lastModified = LocalDateTime.now();
    }
    
    public LocalDateTime getAdmissionDate() {
        return admissionDate;
    }
    
    public LocalDateTime getLastModified() {
        return lastModified;
    }
}