package com.sms.model;

/** Halal food item with full nutrition profile. */
public class FoodItem {

    private int id;
    private String name;
    private String category;
    private int calories;
    private double protein;
    private double carbs;
    private double fat;
    private double fiber;
    private double sugar;
    private String servingSize;
    private String suitableGoal;
    private String mealType;

    public FoodItem() {}

    public FoodItem(int id, String name, String category, int calories, double protein,
                    double carbs, double fat, double fiber, double sugar,
                    String servingSize, String suitableGoal, String mealType) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.fiber = fiber;
        this.sugar = sugar;
        this.servingSize = servingSize;
        this.suitableGoal = suitableGoal;
        this.mealType = mealType;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }
    public double getProtein() { return protein; }
    public void setProtein(double protein) { this.protein = protein; }
    public double getCarbs() { return carbs; }
    public void setCarbs(double carbs) { this.carbs = carbs; }
    public double getFat() { return fat; }
    public void setFat(double fat) { this.fat = fat; }
    public double getFiber() { return fiber; }
    public void setFiber(double fiber) { this.fiber = fiber; }
    public double getSugar() { return sugar; }
    public void setSugar(double sugar) { this.sugar = sugar; }
    public String getServingSize() { return servingSize; }
    public void setServingSize(String servingSize) { this.servingSize = servingSize; }
    public String getSuitableGoal() { return suitableGoal; }
    public void setSuitableGoal(String suitableGoal) { this.suitableGoal = suitableGoal; }
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
}
