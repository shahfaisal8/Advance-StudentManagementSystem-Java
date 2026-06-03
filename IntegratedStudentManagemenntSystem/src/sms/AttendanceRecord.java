package sms;

import java.io.Serializable;
import java.time.LocalDateTime;

public class AttendanceRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public String subjectCode;
    public int totalLectures;
    public int attendedLectures;
    
    private LocalDateTime lastUpdated;
    
    public AttendanceRecord(String subjectCode) {
        this.subjectCode = subjectCode;
        this.totalLectures = 0;
        this.attendedLectures = 0;
        this.lastUpdated = LocalDateTime.now();
    }
    
    public double getAttendancePercentage() {
        if (totalLectures == 0) return 0.0;
        return (attendedLectures * 100.0) / totalLectures;
    }
    
    public boolean isEligible() {
        return getAttendancePercentage() >= 75.0;
    }
    
    public void markPresent() {
        totalLectures++;
        attendedLectures++;
        lastUpdated = LocalDateTime.now();
    }
    
    public void markAbsent() {
        totalLectures++;
        lastUpdated = LocalDateTime.now();
    }
}