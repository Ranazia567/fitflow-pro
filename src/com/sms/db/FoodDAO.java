package com.sms.db;

import com.sms.model.FoodItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FoodDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<FoodItem> search(String name, String category, String goal, String mealType,
                                 Integer maxCalories, Double minProtein) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM halal_foods WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (name != null && !name.isBlank()) {
            sql.append(" AND name LIKE ?");
            params.add("%" + name.trim() + "%");
        }
        if (category != null && !category.isBlank() && !"All".equals(category)) {
            sql.append(" AND category = ?");
            params.add(category.trim());
        }
        if (goal != null && !goal.isBlank() && !"All".equals(goal)) {
            sql.append(" AND suitable_goal LIKE ?");
            params.add("%" + goal.trim() + "%");
        }
        if (mealType != null && !mealType.isBlank() && !"All".equals(mealType)) {
            sql.append(" AND meal_type LIKE ?");
            params.add("%" + mealType.trim() + "%");
        }
        if (maxCalories != null && maxCalories > 0) {
            sql.append(" AND calories <= ?");
            params.add(maxCalories);
        }
        if (minProtein != null && minProtein > 0) {
            sql.append(" AND protein >= ?");
            params.add(minProtein);
        }
        sql.append(" ORDER BY category ASC, name ASC LIMIT 500");

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) ps.setInt(i + 1, (Integer) p);
                else if (p instanceof Double) ps.setDouble(i + 1, (Double) p);
                else ps.setString(i + 1, p.toString());
            }
            ResultSet rs = ps.executeQuery();
            List<FoodItem> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        }
    }

    public List<FoodItem> getAllHalalFoods() throws SQLException {
        return search(null, null, null, null, null, null);
    }

    public List<String> getCategories() throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT DISTINCT category FROM halal_foods WHERE category IS NOT NULL ORDER BY category")) {
            ResultSet rs = ps.executeQuery();
            List<String> cats = new ArrayList<>();
            while (rs.next()) cats.add(rs.getString(1));
            return cats;
        }
    }

    public FoodItem findById(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT * FROM halal_foods WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public boolean create(FoodItem f) throws SQLException {
        String sql = """
            INSERT INTO halal_foods (name,category,calories,protein,carbs,fat,fiber,sugar,serving_size,suitable_goal,meal_type)
            VALUES (?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            bind(ps, f);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(FoodItem f) throws SQLException {
        String sql = """
            UPDATE halal_foods SET name=?,category=?,calories=?,protein=?,carbs=?,fat=?,fiber=?,sugar=?,
            serving_size=?,suitable_goal=?,meal_type=? WHERE id=?
            """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            bind(ps, f);
            ps.setInt(12, f.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "DELETE FROM halal_foods WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int count() throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM halal_foods")) {
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void bind(PreparedStatement ps, FoodItem f) throws SQLException {
        ps.setString(1, f.getName());
        ps.setString(2, f.getCategory());
        ps.setInt(3, f.getCalories());
        ps.setDouble(4, f.getProtein());
        ps.setDouble(5, f.getCarbs());
        ps.setDouble(6, f.getFat());
        ps.setDouble(7, f.getFiber());
        ps.setDouble(8, f.getSugar());
        ps.setString(9, f.getServingSize());
        ps.setString(10, f.getSuitableGoal());
        ps.setString(11, f.getMealType());
    }

    private FoodItem mapRow(ResultSet rs) throws SQLException {
        FoodItem f = new FoodItem();
        f.setId(rs.getInt("id"));
        f.setName(rs.getString("name"));
        f.setCategory(rs.getString("category"));
        f.setCalories(rs.getInt("calories"));
        f.setProtein(rs.getDouble("protein"));
        f.setCarbs(rs.getDouble("carbs"));
        f.setFat(rs.getDouble("fat"));
        f.setFiber(rs.getDouble("fiber"));
        try { f.setSugar(rs.getDouble("sugar")); } catch (SQLException e) { f.setSugar(0); }
        f.setServingSize(rs.getString("serving_size"));
        try { f.setSuitableGoal(rs.getString("suitable_goal")); } catch (SQLException e) { f.setSuitableGoal("Maintenance"); }
        try { f.setMealType(rs.getString("meal_type")); } catch (SQLException e) { f.setMealType("Snack"); }
        return f;
    }
}
