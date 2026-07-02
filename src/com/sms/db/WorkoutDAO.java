package com.sms.db;

import com.sms.model.Exercise;
import com.sms.model.WorkoutPlan;
import java.sql.*;
import java.util.*;

public class WorkoutDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<WorkoutPlan> getAllPlans() throws SQLException {
        List<WorkoutPlan> plans = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT * FROM workout_plans ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                WorkoutPlan p = new WorkoutPlan();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setDescription(rs.getString("description"));
                p.setDifficulty(rs.getString("difficulty"));
                plans.add(p);
            }
        }
        return plans;
    }

    public WorkoutPlan getPlanById(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT * FROM workout_plans WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                WorkoutPlan p = new WorkoutPlan();
                p.setId(rs.getInt("id"));
                p.setName(rs.getString("name"));
                p.setDescription(rs.getString("description"));
                p.setDifficulty(rs.getString("difficulty"));
                p.setExercises(getExercisesForPlan(id));
                return p;
            }
        }
        return null;
    }

    public List<Exercise> getExercisesForDay(int planId, int weekDay) throws SQLException {
        List<Exercise> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT * FROM workout_exercises WHERE plan_id = ? AND week_day = ? ORDER BY id")) {
            ps.setInt(1, planId);
            ps.setInt(2, weekDay);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapExercise(rs));
        }
        return list;
    }

    public List<Exercise> getExercisesForPlan(int planId) throws SQLException {
        List<Exercise> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT * FROM workout_exercises WHERE plan_id = ? ORDER BY week_day, id")) {
            ps.setInt(1, planId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapExercise(rs));
        }
        return list;
    }

    public int addPlan(WorkoutPlan plan) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT INTO workout_plans (name, description, difficulty) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, plan.getName());
            ps.setString(2, plan.getDescription());
            ps.setString(3, plan.getDifficulty());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    public boolean addExercise(Exercise ex) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT INTO workout_exercises (plan_id,week_day,exercise_name,sets,reps,rest_seconds,difficulty,notes) VALUES (?,?,?,?,?,?,?,?)")) {
            ps.setInt(1, ex.getPlanId());
            ps.setInt(2, ex.getWeekDay());
            ps.setString(3, ex.getExerciseName());
            ps.setInt(4, ex.getSets());
            ps.setString(5, ex.getReps());
            ps.setInt(6, ex.getRestSeconds());
            ps.setString(7, ex.getDifficulty());
            ps.setString(8, ex.getNotes());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateExercise(Exercise ex) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE workout_exercises SET exercise_name=?,sets=?,reps=?,rest_seconds=?,difficulty=?,notes=? WHERE id=?")) {
            ps.setString(1, ex.getExerciseName());
            ps.setInt(2, ex.getSets());
            ps.setString(3, ex.getReps());
            ps.setInt(4, ex.getRestSeconds());
            ps.setString(5, ex.getDifficulty());
            ps.setString(6, ex.getNotes());
            ps.setInt(7, ex.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteExercise(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "DELETE FROM workout_exercises WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Exercise mapExercise(ResultSet rs) throws SQLException {
        Exercise e = new Exercise();
        e.setId(rs.getInt("id"));
        e.setPlanId(rs.getInt("plan_id"));
        e.setWeekDay(rs.getInt("week_day"));
        e.setExerciseName(rs.getString("exercise_name"));
        e.setSets(rs.getInt("sets"));
        e.setReps(rs.getString("reps"));
        e.setRestSeconds(rs.getInt("rest_seconds"));
        e.setDifficulty(rs.getString("difficulty"));
        e.setNotes(rs.getString("notes"));
        return e;
    }
}
