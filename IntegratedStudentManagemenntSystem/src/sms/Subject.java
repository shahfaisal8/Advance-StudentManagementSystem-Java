package sms;

import java.io.Serializable;
import java.util.ArrayList;

public class Subject implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public String subjectCode;
    public String subjectName;
    public int credits;
    public int semester;
    public String department;          
    public String subjectType;          
    
    public ArrayList<String> prerequisiteSubjects = new ArrayList<>();
    
    public Subject(String subjectCode, String subjectName, int credits, int semester) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.credits = credits;
        this.semester = semester;
        this.department = "";
        this.subjectType = "Theory";
    }
    
    public String getDepartment() {
        return department != null ? department : "";
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getSubjectType() {
        return subjectType != null ? subjectType : "Theory";
    }
    
    public void setSubjectType(String subjectType) {
        this.subjectType = subjectType;
    }
}