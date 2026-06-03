package sms;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Faculty implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public int facultyId;
    public String name;
    public String department;           // Make it PUBLIC
    public String designation;          // Make it PUBLIC
    
    private String email;
    private String phoneNumber;
    private LocalDateTime joiningDate;
    
    public ArrayList<String> assignedSubjects = new ArrayList<>();
    
    public Faculty(int facultyId, String name) {
        this.facultyId = facultyId;
        this.name = name;
        this.email = "";
        this.phoneNumber = "";
        this.department = "";
        this.designation = "Assistant Professor";
        this.joiningDate = LocalDateTime.now();
    }
    
    public String getEmail() {
        return email != null ? email : "";
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber != null ? phoneNumber : "";
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getDepartment() {
        return department != null ? department : "";
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getDesignation() {
        return designation != null ? designation : "Assistant Professor";
    }
    
    public void setDesignation(String designation) {
        this.designation = designation;
    }
}