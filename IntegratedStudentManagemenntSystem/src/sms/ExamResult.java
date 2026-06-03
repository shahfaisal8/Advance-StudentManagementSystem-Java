package sms;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ExamResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public String subjectCode;
    public int internalMarks;
    public int externalMarks;
    public int totalMarks;
    public String grade;
    public boolean isKT;
    
    String examType;
    private LocalDateTime resultDate;
    
    public ExamResult(String subjectCode) {
        this.subjectCode = subjectCode;
        this.internalMarks = 0;
        this.externalMarks = 0;
        this.totalMarks = 0;
        this.grade = "F";
        this.isKT = false;
        this.examType = "Regular";
        this.resultDate = LocalDateTime.now();
    }
    
    public String getExamType() {
        return examType != null ? examType : "Regular";
    }
    
    public void setExamType(String examType) {
        this.examType = examType;
    }
    
    public int getTotalMarks() {
        return internalMarks + externalMarks;
    }
    
    public void calculateGrade() {
        totalMarks = getTotalMarks();
        
        if (totalMarks >= 75) {
            grade = "A";
            isKT = false;
        } else if (totalMarks >= 60) {
            grade = "B";
            isKT = false;
        } else if (totalMarks >= 50) {
            grade = "C";
            isKT = false;
        } else if (totalMarks >= 40) {
            grade = "D";
            isKT = false;
        } else {
            grade = "F";
            isKT = true;
        }
        
        resultDate = LocalDateTime.now();
    }
    
    public int getGradePoint() {
        switch (grade) {
            case "A": return 10;
            case "B": return 8;
            case "C": return 6;
            case "D": return 4;
            default: return 0;
        }
    }
}