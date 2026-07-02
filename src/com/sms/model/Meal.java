package com.sms.model;

public class Meal {
    private int id;
    private int planId;
    private String mealType;   // Breakfast / Lunch / Dinner / Snacks
    private String foods;
    private String description;
    private int calories;

    public Meal() {}

    public Meal(int planId, String mealType, String foods, String description, int calories) {
        this.planId      = planId;
        this.mealType    = mealType;
        this.foods       = foods;
        this.description = description;
        this.calories    = calories;
    }

    public int getId()               { return id; }
    public void setId(int v)         { id = v; }
    public int getPlanId()           { return planId; }
    public void setPlanId(int v)     { planId = v; }
    public String getMealType()      { return mealType; }
    public void setMealType(String v){ mealType = v; }
    public String getFoods()         { return foods; }
    public void setFoods(String v)   { foods = v; }
    public String getDescription()   { return description; }
    public void setDescription(String v) { description = v; }
    public int getCalories()         { return calories; }
    public void setCalories(int v)   { calories = v; }

    public String getMealIcon() {
        return switch(mealType) {
            case "Breakfast" -> "🌅";
            case "Lunch"     -> "☀️";
            case "Dinner"    -> "🌙";
            case "Snacks"    -> "🍎";
            default          -> "🍽️";
        };
    }
}
