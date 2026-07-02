package com.sms.model;

public class Attendance {
    private int id;
    private int memberId;
    private String memberName;
    private String date;
    private String checkTime;
    private String status;

    public Attendance() {}

    public Attendance(int memberId, String date, String checkTime, String status) {
        this.memberId  = memberId;
        this.date      = date;
        this.checkTime = checkTime;
        this.status    = status;
    }

    public int getId()              { return id; }
    public void setId(int id)       { this.id = id; }
    public int getMemberId()        { return memberId; }
    public void setMemberId(int v)  { memberId = v; }
    public String getMemberName()   { return memberName; }
    public void setMemberName(String v) { memberName = v; }
    public String getDate()         { return date; }
    public void setDate(String v)   { date = v; }
    public String getCheckTime()    { return checkTime; }
    public void setCheckTime(String v) { checkTime = v; }
    public String getStatus()       { return status; }
    public void setStatus(String v) { status = v; }
}
