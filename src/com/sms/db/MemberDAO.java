package com.sms.db;

import com.sms.model.Member;
import com.sms.util.AppConstants;
import com.sms.util.PasswordHasher;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    public boolean addMember(Member m) throws SQLException {
        String sql = "INSERT INTO members (username,password,full_name,email,phone,age,gender,height,current_weight,goal_weight,bmi,body_fat,membership_plan,joining_date,expiry_date,goal,status) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        String hashedPassword = PasswordHasher.isHashed(m.getPassword())
                ? m.getPassword() : PasswordHasher.hash(m.getPassword());
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getUsername());    ps.setString(2, hashedPassword);
            ps.setString(3, m.getFullName());    ps.setString(4, m.getEmail());
            ps.setString(5, m.getPhone());       ps.setInt(6, m.getAge());
            ps.setString(7, m.getGender());      ps.setDouble(8, m.getHeight());
            ps.setDouble(9, m.getCurrentWeight()); ps.setDouble(10, m.getGoalWeight());
            ps.setDouble(11, m.getBmi());         ps.setDouble(12, m.getBodyFat());
            ps.setString(13, m.getMembershipPlan()); ps.setString(14, m.getJoiningDate());
            ps.setString(15, m.getExpiryDate());  ps.setString(16, m.getGoal() != null ? m.getGoal() : "Maintenance");
            ps.setString(17, m.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateMember(Member m) throws SQLException {
        String sql = "UPDATE members SET password=?,full_name=?,email=?,phone=?,age=?,gender=?,height=?,current_weight=?,goal_weight=?,bmi=?,body_fat=?,membership_plan=?,joining_date=?,expiry_date=?,goal=?,workout_plan_id=?,nutrition_plan_id=?,status=? WHERE id=?";
        String storedPassword = m.getPassword();
        if (storedPassword != null && !storedPassword.isEmpty() && !PasswordHasher.isHashed(storedPassword)) {
            storedPassword = PasswordHasher.hash(storedPassword);
        }
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, storedPassword);       ps.setString(2, m.getFullName());
            ps.setString(3, m.getEmail());         ps.setString(4, m.getPhone());
            ps.setInt(5, m.getAge());              ps.setString(6, m.getGender());
            ps.setDouble(7, m.getHeight());        ps.setDouble(8, m.getCurrentWeight());
            ps.setDouble(9, m.getGoalWeight());    ps.setDouble(10, m.getBmi());
            ps.setDouble(11, m.getBodyFat());      ps.setString(12, m.getMembershipPlan());
            ps.setString(13, m.getJoiningDate());  ps.setString(14, m.getExpiryDate());
            ps.setString(15, m.getGoal() != null ? m.getGoal() : "Maintenance");
            ps.setInt(16, m.getWorkoutPlanId());   ps.setInt(17, m.getNutritionPlanId());
            ps.setString(18, m.getStatus());       ps.setInt(19, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** @deprecated Use {@link com.sms.service.AuthService#login} instead. */
    @Deprecated
    public Member authenticate(String username, String password) throws SQLException {
        Member member = findByUsername(username);
        if (member != null && PasswordHasher.verify(password, member.getPassword())) {
            return member;
        }
        return null;
    }

    public Member findByUsername(String username) throws SQLException {
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "SELECT * FROM members WHERE username = ?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    public Member findById(int id) throws SQLException {
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "SELECT * FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    public boolean updatePassword(int memberId, String hashedPassword) throws SQLException {
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "UPDATE members SET password = ? WHERE id = ?")) {
            ps.setString(1, hashedPassword);
            ps.setInt(2, memberId);
            return ps.executeUpdate() > 0;
        }
    }

    /** Syncs stored status column with calculated membership state. */
    public void refreshMembershipStatus(Member member) throws SQLException {
        if (member == null) return;
        String calculated = member.getCalculatedStatus();
        member.setStatus(calculated);
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "UPDATE members SET status = ? WHERE id = ?")) {
            ps.setString(1, calculated);
            ps.setInt(2, member.getId());
            ps.executeUpdate();
        }
    }

    public List<Member> getAllMembers() throws SQLException {
        List<Member> list = new ArrayList<>();
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement("SELECT * FROM members ORDER BY full_name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Member> searchMembers(String keyword) throws SQLException {
        String pattern = "%" + keyword + "%";
        List<Member> list = new ArrayList<>();
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "SELECT * FROM members WHERE full_name LIKE ? OR username LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY full_name")) {
            ps.setString(1, pattern); ps.setString(2, pattern);
            ps.setString(3, pattern); ps.setString(4, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Members whose expiry_date is between today and today+7 */
    public List<Member> getExpiringMembers() throws SQLException {
        List<Member> list = new ArrayList<>();
        String today = LocalDate.now().toString();
        String in7   = LocalDate.now().plusDays(7).toString();
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "SELECT * FROM members WHERE expiry_date >= ? AND expiry_date <= ? ORDER BY expiry_date")) {
            ps.setString(1, today); ps.setString(2, in7);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Members whose expiry_date < today */
    public List<Member> getExpiredMembers() throws SQLException {
        List<Member> list = new ArrayList<>();
        String today = LocalDate.now().toString();
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "SELECT * FROM members WHERE expiry_date < ? ORDER BY expiry_date DESC")) {
            ps.setString(1, today);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean deleteMember(int id) throws SQLException {
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement("DELETE FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int getTotalCount() throws SQLException { return countWhere("1=1"); }
    public int getActiveCount() throws SQLException {
        String today = LocalDate.now().toString();
        return countWhere("expiry_date >= ?", today);
    }

    public int getExpiredCount() throws SQLException {
        String today = LocalDate.now().toString();
        return countWhere("expiry_date < ?", today);
    }

    public int getExpiringCount() throws SQLException {
        String today = LocalDate.now().toString();
        String in7 = LocalDate.now().plusDays(AppConstants.EXPIRING_SOON_DAYS).toString();
        return countWhere("expiry_date >= ? AND expiry_date <= ?", today, in7);
    }

    public int getGoalCount(String goal) throws SQLException {
        return countWhere("goal = ?", goal);
    }

    private int countWhere(String condition, String... params) throws SQLException {
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM members WHERE " + condition)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setId(rs.getInt("id"));
        m.setUsername(rs.getString("username"));
        m.setPassword(rs.getString("password"));
        m.setFullName(rs.getString("full_name"));
        m.setEmail(rs.getString("email"));
        m.setPhone(rs.getString("phone"));
        m.setAge(rs.getInt("age"));
        m.setGender(rs.getString("gender"));
        m.setHeight(rs.getDouble("height"));
        m.setCurrentWeight(rs.getDouble("current_weight"));
        m.setGoalWeight(rs.getDouble("goal_weight"));
        m.setBmi(rs.getDouble("bmi"));
        m.setBodyFat(rs.getDouble("body_fat"));
        m.setMembershipPlan(rs.getString("membership_plan"));
        m.setJoiningDate(rs.getString("joining_date"));
        m.setExpiryDate(rs.getString("expiry_date"));
        m.setStatus(rs.getString("status"));
        if (hasColumn(rs, "goal")) m.setGoal(rs.getString("goal"));
        if (hasColumn(rs, "workout_plan_id")) m.setWorkoutPlanId(rs.getInt("workout_plan_id"));
        if (hasColumn(rs, "nutrition_plan_id")) m.setNutritionPlanId(rs.getInt("nutrition_plan_id"));
        return m;
    }

    private static boolean hasColumn(ResultSet rs, String column) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            if (column.equalsIgnoreCase(meta.getColumnLabel(i))) return true;
        }
        return false;
    }
}
