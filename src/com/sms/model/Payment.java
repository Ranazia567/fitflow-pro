package com.sms.model;

public class Payment {
    private int id;
    private int memberId;
    private String memberName;  // joined for display
    private double amount;
    private String plan;
    private String paidDate;
    private String dueDate;
    private String status;       // Paid / Pending / Overdue / Renewed
    private String notes;

    public Payment() {}

    public Payment(int memberId, double amount, String plan, String paidDate, String dueDate, String status, String notes) {
        this.memberId = memberId;
        this.amount   = amount;
        this.plan     = plan;
        this.paidDate = paidDate;
        this.dueDate  = dueDate;
        this.status   = status;
        this.notes    = notes;
    }

    public int getId()                { return id; }
    public void setId(int v)          { id = v; }
    public int getMemberId()          { return memberId; }
    public void setMemberId(int v)    { memberId = v; }
    public String getMemberName()     { return memberName; }
    public void setMemberName(String v){ memberName = v; }
    public double getAmount()         { return amount; }
    public void setAmount(double v)   { amount = v; }
    public String getPlan()           { return plan; }
    public void setPlan(String v)     { plan = v; }
    public String getPaidDate()       { return paidDate; }
    public void setPaidDate(String v) { paidDate = v; }
    public String getDueDate()        { return dueDate; }
    public void setDueDate(String v)  { dueDate = v; }
    public String getStatus()         { return status; }
    public void setStatus(String v)   { status = v; }
    public String getNotes()          { return notes; }
    public void setNotes(String v)    { notes = v; }
}
