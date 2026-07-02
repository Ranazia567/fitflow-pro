package com.sms.model;

import java.util.ArrayList;
import java.util.List;

public class NutritionPlan {
    private int id;
    private String name;
    private String category;   // Weight Loss / Weight Gain / Muscle Gain / Maintenance
    private int calories;
    private double proteinG;
    private double carbsG;
    private double fatG;
    private double fiberG;
    private int waterMl;
    private List<Meal> meals = new ArrayList<>();

    public NutritionPlan() {}

    public NutritionPlan(String name, String category, int calories, double proteinG,
                         double carbsG, double fatG, double fiberG, int waterMl) {
        this.name     = name;
        this.category = category;
        this.calories = calories;
        this.proteinG = proteinG;
        this.carbsG   = carbsG;
        this.fatG     = fatG;
        this.fiberG   = fiberG;
        this.waterMl  = waterMl;
    }

    public int getId()                  { return id; }
    public void setId(int v)            { id = v; }
    public String getName()             { return name; }
    public void setName(String v)       { name = v; }
    public String getCategory()         { return category; }
    public void setCategory(String v)   { category = v; }
    public int getCalories()            { return calories; }
    public void setCalories(int v)      { calories = v; }
    public double getProteinG()         { return proteinG; }
    public void setProteinG(double v)   { proteinG = v; }
    public double getCarbsG()           { return carbsG; }
    public void setCarbsG(double v)     { carbsG = v; }
    public double getFatG()             { return fatG; }
    public void setFatG(double v)       { fatG = v; }
    public double getFiberG()           { return fiberG; }
    public void setFiberG(double v)     { fiberG = v; }
    public int getWaterMl()             { return waterMl; }
    public void setWaterMl(int v)       { waterMl = v; }
    public List<Meal> getMeals()        { return meals; }
    public void setMeals(List<Meal> v)  { meals = v; }

    @Override public String toString()  { return name; }
}
