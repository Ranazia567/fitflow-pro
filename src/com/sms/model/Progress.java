package com.sms.model;

/**
 * Member progress record — body metrics, measurements, and notes.
 */
public class Progress {

    private int id;
    private int memberId;
    private String memberName;
    private String recordDate;
    private double currentWeight;
    private double targetWeight;
    private double bmi;
    private double bodyFatPercentage;
    private double muscleMass;
    private double chest;
    private double waist;
    private double hips;
    private double leftArm;
    private double rightArm;
    private double leftLeg;
    private double rightLeg;
    private int caloriesBurned;
    private boolean workoutCompleted;
    private String trainerNotes;
    private String memberNotes;
    private String createdAt;
    private String updatedAt;

    public Progress() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getRecordDate() { return recordDate; }
    public void setRecordDate(String recordDate) { this.recordDate = recordDate; }

    public double getCurrentWeight() { return currentWeight; }
    public void setCurrentWeight(double currentWeight) { this.currentWeight = currentWeight; }

    public double getTargetWeight() { return targetWeight; }
    public void setTargetWeight(double targetWeight) { this.targetWeight = targetWeight; }

    public double getBmi() { return bmi; }
    public void setBmi(double bmi) { this.bmi = bmi; }

    public double getBodyFatPercentage() { return bodyFatPercentage; }
    public void setBodyFatPercentage(double bodyFatPercentage) { this.bodyFatPercentage = bodyFatPercentage; }

    public double getMuscleMass() { return muscleMass; }
    public void setMuscleMass(double muscleMass) { this.muscleMass = muscleMass; }

    public double getChest() { return chest; }
    public void setChest(double chest) { this.chest = chest; }

    public double getWaist() { return waist; }
    public void setWaist(double waist) { this.waist = waist; }

    public double getHips() { return hips; }
    public void setHips(double hips) { this.hips = hips; }

    public double getLeftArm() { return leftArm; }
    public void setLeftArm(double leftArm) { this.leftArm = leftArm; }

    public double getRightArm() { return rightArm; }
    public void setRightArm(double rightArm) { this.rightArm = rightArm; }

    public double getLeftLeg() { return leftLeg; }
    public void setLeftLeg(double leftLeg) { this.leftLeg = leftLeg; }

    public double getRightLeg() { return rightLeg; }
    public void setRightLeg(double rightLeg) { this.rightLeg = rightLeg; }

    public int getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(int caloriesBurned) { this.caloriesBurned = caloriesBurned; }

    public boolean isWorkoutCompleted() { return workoutCompleted; }
    public void setWorkoutCompleted(boolean workoutCompleted) { this.workoutCompleted = workoutCompleted; }

    public String getTrainerNotes() { return trainerNotes; }
    public void setTrainerNotes(String trainerNotes) { this.trainerNotes = trainerNotes; }

    public String getMemberNotes() { return memberNotes; }
    public void setMemberNotes(String memberNotes) { this.memberNotes = memberNotes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
