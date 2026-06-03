package sms;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class KTRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public String subjectCode;
    public int attemptCount;
    public boolean cleared;
    
    private ArrayList<LocalDateTime> attemptDates = new ArrayList<>();
    
    public KTRecord(String subjectCode) {
        this.subjectCode = subjectCode;
        this.attemptCount = 1;
        this.cleared = false;
        this.attemptDates.add(LocalDateTime.now());
    }
    
    public void recordAttempt() {
        attemptCount++;
        attemptDates.add(LocalDateTime.now());
    }
    
    public void markCleared() {
        cleared = true;
    }
}