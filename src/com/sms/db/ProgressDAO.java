package com.sms.db;

import com.sms.model.Progress;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProgressDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public boolean create(Progress p) throws SQLException {
        String sql = """
            INSERT INTO progress_records
            (member_id, record_date, current_weight, target_weight, bmi, body_fat_percentage,
             muscle_mass, chest, waist, hips, left_arm, right_arm, left_leg, right_leg,
             calories_burned, workout_completed, trainer_notes, member_notes, updated_at)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, CURRENT_TIMESTAMP)
            """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            bindProgress(ps, p);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Progress p) throws SQLException {
        String sql = """
            UPDATE progress_records SET
            member_id=?, record_date=?, current_weight=?, target_weight=?, bmi=?,
            body_fat_percentage=?, muscle_mass=?, chest=?, waist=?, hips=?,
            left_arm=?, right_arm=?, left_leg=?, right_leg=?,
            calories_burned=?, workout_completed=?, trainer_notes=?, member_notes=?,
            updated_at=CURRENT_TIMESTAMP
            WHERE id=?
            """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            bindProgress(ps, p);
            ps.setInt(19, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Members may only update their personal notes. */
    public boolean updateMemberNotes(int progressId, int memberId, String notes) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE progress_records SET member_notes=?, updated_at=CURRENT_TIMESTAMP WHERE id=? AND member_id=?")) {
            ps.setString(1, notes);
            ps.setInt(2, progressId);
            ps.setInt(3, memberId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "DELETE FROM progress_records WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Progress findById(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT pr.*, m.full_name AS member_name FROM progress_records pr " +
                "JOIN members m ON pr.member_id = m.id WHERE pr.id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs, true) : null;
        }
    }

    public Progress getLatestByMember(int memberId) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT pr.*, m.full_name AS member_name FROM progress_records pr " +
                "JOIN members m ON pr.member_id = m.id WHERE pr.member_id = ? " +
                "ORDER BY pr.record_date DESC, pr.id DESC LIMIT 1")) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs, true) : null;
        }
    }

    public Progress getFirstByMember(int memberId) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT pr.*, m.full_name AS member_name FROM progress_records pr " +
                "JOIN members m ON pr.member_id = m.id WHERE pr.member_id = ? " +
                "ORDER BY pr.record_date ASC, pr.id ASC LIMIT 1")) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs, true) : null;
        }
    }

    public List<Progress> getHistoryByMember(int memberId) throws SQLException {
        return query("pr.member_id = ?", List.of(String.valueOf(memberId)));
    }

    public List<Progress> getAll(String memberFilter, String dateFrom, String dateTo) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT pr.*, m.full_name AS member_name FROM progress_records pr " +
                "JOIN members m ON pr.member_id = m.id WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (memberFilter != null && !memberFilter.isBlank() && !"All".equals(memberFilter)) {
            sql.append(" AND m.full_name LIKE ?");
            params.add("%" + memberFilter.trim() + "%");
        }
        if (dateFrom != null && !dateFrom.isBlank()) {
            sql.append(" AND pr.record_date >= ?");
            params.add(dateFrom.trim());
        }
        if (dateTo != null && !dateTo.isBlank()) {
            sql.append(" AND pr.record_date <= ?");
            params.add(dateTo.trim());
        }
        sql.append(" ORDER BY pr.record_date DESC, pr.id DESC LIMIT 500");

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            List<Progress> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs, true));
            return list;
        }
    }

    public List<Progress> getRecentUpdates(int limit) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT pr.*, m.full_name AS member_name FROM progress_records pr " +
                "JOIN members m ON pr.member_id = m.id ORDER BY pr.updated_at DESC LIMIT ?")) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            List<Progress> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs, true));
            return list;
        }
    }

    public int countWorkoutsCompleted(int memberId, String sinceDate) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM progress_records WHERE member_id=? AND workout_completed=1 AND record_date >= ?")) {
            ps.setInt(1, memberId);
            ps.setString(2, sinceDate);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public double getAverageGoalProgressPercent() throws SQLException {
        // Computed in service layer; DAO provides raw data via getAll members with progress
        return 0;
    }

    public int getTotalRecords() throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM progress_records")) {
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private List<Progress> query(String condition, List<String> params) throws SQLException {
        String sql = "SELECT pr.*, m.full_name AS member_name FROM progress_records pr " +
                     "JOIN members m ON pr.member_id = m.id WHERE " + condition +
                     " ORDER BY pr.record_date DESC, pr.id DESC LIMIT 200";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            List<Progress> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs, true));
            return list;
        }
    }

    private void bindProgress(PreparedStatement ps, Progress p) throws SQLException {
        ps.setInt(1, p.getMemberId());
        ps.setString(2, p.getRecordDate());
        ps.setDouble(3, p.getCurrentWeight());
        ps.setDouble(4, p.getTargetWeight());
        ps.setDouble(5, p.getBmi());
        ps.setDouble(6, p.getBodyFatPercentage());
        ps.setDouble(7, p.getMuscleMass());
        ps.setDouble(8, p.getChest());
        ps.setDouble(9, p.getWaist());
        ps.setDouble(10, p.getHips());
        ps.setDouble(11, p.getLeftArm());
        ps.setDouble(12, p.getRightArm());
        ps.setDouble(13, p.getLeftLeg());
        ps.setDouble(14, p.getRightLeg());
        ps.setInt(15, p.getCaloriesBurned());
        ps.setInt(16, p.isWorkoutCompleted() ? 1 : 0);
        ps.setString(17, p.getTrainerNotes());
        ps.setString(18, p.getMemberNotes());
    }

    private Progress mapRow(ResultSet rs, boolean withName) throws SQLException {
        Progress p = new Progress();
        p.setId(rs.getInt("id"));
        p.setMemberId(rs.getInt("member_id"));
        if (withName) p.setMemberName(rs.getString("member_name"));
        p.setRecordDate(rs.getString("record_date"));
        p.setCurrentWeight(rs.getDouble("current_weight"));
        p.setTargetWeight(rs.getDouble("target_weight"));
        p.setBmi(rs.getDouble("bmi"));
        p.setBodyFatPercentage(rs.getDouble("body_fat_percentage"));
        p.setMuscleMass(rs.getDouble("muscle_mass"));
        p.setChest(rs.getDouble("chest"));
        p.setWaist(rs.getDouble("waist"));
        p.setHips(rs.getDouble("hips"));
        p.setLeftArm(rs.getDouble("left_arm"));
        p.setRightArm(rs.getDouble("right_arm"));
        p.setLeftLeg(rs.getDouble("left_leg"));
        p.setRightLeg(rs.getDouble("right_leg"));
        p.setCaloriesBurned(rs.getInt("calories_burned"));
        p.setWorkoutCompleted(rs.getInt("workout_completed") == 1);
        p.setTrainerNotes(rs.getString("trainer_notes"));
        p.setMemberNotes(rs.getString("member_notes"));
        p.setCreatedAt(rs.getString("created_at"));
        p.setUpdatedAt(rs.getString("updated_at"));
        return p;
    }
}
