package com.sms.model;

import com.sms.util.AppConstants;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Member {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private int age;
    private String gender;
    private double height;
    private double currentWeight;
    private double goalWeight;
    private double bmi;
    private double bodyFat;
    private String membershipPlan;
    private String joiningDate;
    private String expiryDate;
    private String status;
    private String goal = "Maintenance";
    private int workoutPlanId;
    private int nutritionPlanId;

    public Member() {}

    public Member(String username, String password, String fullName, String email, String phone, int age, String gender,
                  double height, double currentWeight, double goalWeight, double bmi,
                  double bodyFat, String membershipPlan, String joiningDate, String expiryDate, String status) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.age = age;
        this.gender = gender;
        this.height = height;
        this.currentWeight = currentWeight;
        this.goalWeight = goalWeight;
        this.bmi = bmi;
        this.bodyFat = bodyFat;
        this.membershipPlan = membershipPlan;
        this.joiningDate = joiningDate;
        this.expiryDate = expiryDate;
        this.status = status;
    }

    // --- Core Authentication ---
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // --- Membership Validation Engine ---
    public String getCalculatedStatus() {
        if (expiryDate == null || expiryDate.isEmpty()) return AppConstants.STATUS_EXPIRED;

        try {
            LocalDate expiry = LocalDate.parse(expiryDate);
            LocalDate today = LocalDate.now();
            long daysBetween = ChronoUnit.DAYS.between(today, expiry);

            if (daysBetween < 0) return AppConstants.STATUS_EXPIRED;
            if (daysBetween <= AppConstants.EXPIRING_SOON_DAYS) return AppConstants.STATUS_EXPIRING;
            return AppConstants.STATUS_ACTIVE;
        } catch (Exception e) {
            return AppConstants.STATUS_EXPIRED;
        }
    }

    public long getDaysRemaining() {
        if (expiryDate == null || expiryDate.isEmpty()) return 0;
        try {
            LocalDate expiry = LocalDate.parse(expiryDate);
            LocalDate today = LocalDate.now();
            long daysBetween = ChronoUnit.DAYS.between(today, expiry);
            return Math.max(0, daysBetween);
        } catch (Exception e) {
            return 0;
        }
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }
    public double getCurrentWeight() { return currentWeight; }
    public void setCurrentWeight(double currentWeight) { this.currentWeight = currentWeight; }
    public double getGoalWeight() { return goalWeight; }
    public void setGoalWeight(double goalWeight) { this.goalWeight = goalWeight; }
    public double getBmi() { return bmi; }
    public void setBmi(double bmi) { this.bmi = bmi; }
    public double getBodyFat() { return bodyFat; }
    public void setBodyFat(double bodyFat) { this.bodyFat = bodyFat; }
    public String getMembershipPlan() { return membershipPlan; }
    public void setMembershipPlan(String membershipPlan) { this.membershipPlan = membershipPlan; }
    public String getJoiningDate() { return joiningDate; }
    public void setJoiningDate(String joiningDate) { this.joiningDate = joiningDate; }
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }
    public int getWorkoutPlanId() { return workoutPlanId; }
    public void setWorkoutPlanId(int v) { workoutPlanId = v; }
    public int getNutritionPlanId() { return nutritionPlanId; }
    public void setNutritionPlanId(int v) { nutritionPlanId = v; }
}
