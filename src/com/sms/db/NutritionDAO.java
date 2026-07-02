package com.sms.db;

import com.sms.model.Meal;
import com.sms.model.NutritionPlan;
import java.sql.*;
import java.util.*;

public class NutritionDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<NutritionPlan> getAllPlans() throws SQLException {
        List<NutritionPlan> plans = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT * FROM nutrition_plans ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) plans.add(mapPlan(rs, false));
        }
        return plans;
    }

    public NutritionPlan getPlanById(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT * FROM nutrition_plans WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                NutritionPlan plan = mapPlan(rs, false);
                plan.setMeals(getMealsForPlan(id));
                return plan;
            }
        }
        return null;
    }

    public List<Meal> getMealsForPlan(int planId) throws SQLException {
        List<Meal> list = new ArrayList<>();
        String[] order = {"Breakfast", "Lunch", "Dinner", "Snacks"};
        for (String type : order) {
            try (PreparedStatement ps = db.getConnection().prepareStatement(
                    "SELECT * FROM nutrition_meals WHERE plan_id = ? AND meal_type = ?")) {
                ps.setInt(1, planId);
                ps.setString(2, type);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) list.add(mapMeal(rs));
            }
        }
        return list;
    }

    public int addPlan(NutritionPlan p) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT INTO nutrition_plans (name,category,calories,protein_g,carbs_g,fat_g,fiber_g,water_ml) VALUES (?,?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getName()); ps.setString(2, p.getCategory());
            ps.setInt(3, p.getCalories()); ps.setDouble(4, p.getProteinG());
            ps.setDouble(5, p.getCarbsG()); ps.setDouble(6, p.getFatG());
            ps.setDouble(7, p.getFiberG()); ps.setInt(8, p.getWaterMl());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    public boolean addMeal(Meal m) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT INTO nutrition_meals (plan_id,meal_type,foods,description,calories) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, m.getPlanId()); ps.setString(2, m.getMealType());
            ps.setString(3, m.getFoods()); ps.setString(4, m.getDescription());
            ps.setInt(5, m.getCalories());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateMeal(Meal m) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE nutrition_meals SET foods=?,description=?,calories=? WHERE id=?")) {
            ps.setString(1, m.getFoods()); ps.setString(2, m.getDescription());
            ps.setInt(3, m.getCalories()); ps.setInt(4, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    private NutritionPlan mapPlan(ResultSet rs, boolean withMeals) throws SQLException {
        NutritionPlan p = new NutritionPlan();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setCategory(rs.getString("category"));
        p.setCalories(rs.getInt("calories"));
        p.setProteinG(rs.getDouble("protein_g"));
        p.setCarbsG(rs.getDouble("carbs_g"));
        p.setFatG(rs.getDouble("fat_g"));
        p.setFiberG(rs.getDouble("fiber_g"));
        p.setWaterMl(rs.getInt("water_ml"));
        return p;
    }

    private Meal mapMeal(ResultSet rs) throws SQLException {
        Meal m = new Meal();
        m.setId(rs.getInt("id"));
        m.setPlanId(rs.getInt("plan_id"));
        m.setMealType(rs.getString("meal_type"));
        m.setFoods(rs.getString("foods"));
        m.setDescription(rs.getString("description"));
        m.setCalories(rs.getInt("calories"));
        return m;
    }
}
