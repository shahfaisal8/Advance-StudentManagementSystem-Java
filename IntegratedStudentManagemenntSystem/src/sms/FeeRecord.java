package sms;

import java.io.Serializable;
import java.time.LocalDateTime;

public class FeeRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public int receiptNumber;
    public String feeType;
    public double amount;
    public String status;
    
    private String paymentMode;
    private LocalDateTime paymentDate;
    private LocalDateTime createdDate;
    
    public FeeRecord(int receiptNumber, String feeType, double amount) {
        this.receiptNumber = receiptNumber;
        this.feeType = feeType;
        this.amount = amount;
        this.status = "Pending";
        this.paymentMode = "";
        this.createdDate = LocalDateTime.now();
    }
    
    public String getPaymentMode() {
        return paymentMode != null ? paymentMode : "";
    }
    
    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }
    
    public void markAsPaid(String paymentMode) {
        this.status = "Paid";
        this.paymentMode = paymentMode;
        this.paymentDate = LocalDateTime.now();
    }
    
    public boolean isPaid() {
        return "Paid".equals(status);
    }
}