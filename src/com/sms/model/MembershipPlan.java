package com.sms.model;

public class MembershipPlan {
    private int id;
    private String name;
    private double price;
    private int durationMonths;
    private String benefits;
    private String status;

    public MembershipPlan() {}

    public MembershipPlan(String name, double price, int durationMonths, String benefits, String status) {
        this.name = name;
        this.price = price;
        this.durationMonths = durationMonths;
        this.benefits = benefits;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getDurationMonths() { return durationMonths; }
    public void setDurationMonths(int durationMonths) { this.durationMonths = durationMonths; }
    public String getBenefits() { return benefits; }
    public void setBenefits(String benefits) { this.benefits = benefits; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
