package com.sms.db;

import com.sms.model.MembershipPlan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MembershipDAO {
    private final DatabaseManager dbManager = DatabaseManager.getInstance();

    public boolean addMembershipPlan(MembershipPlan mp) throws SQLException {
        String sql = "INSERT INTO memberships (name, price, duration_months, benefits, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, mp.getName());
            ps.setDouble(2, mp.getPrice());
            ps.setInt(3, mp.getDurationMonths());
            ps.setString(4, mp.getBenefits());
            ps.setString(5, mp.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateMembershipPlan(MembershipPlan mp) throws SQLException {
        String sql = "UPDATE memberships SET name=?, price=?, duration_months=?, benefits=?, status=? WHERE id=?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, mp.getName());
            ps.setDouble(2, mp.getPrice());
            ps.setInt(3, mp.getDurationMonths());
            ps.setString(4, mp.getBenefits());
            ps.setString(5, mp.getStatus());
            ps.setInt(6, mp.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteMembershipPlan(int id) throws SQLException {
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "DELETE FROM memberships WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public MembershipPlan findById(int id) throws SQLException {
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(
                "SELECT * FROM memberships WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<MembershipPlan> getAllPlans() throws SQLException {
        String sql = "SELECT * FROM memberships ORDER BY price ASC";
        List<MembershipPlan> list = new ArrayList<>();
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private MembershipPlan mapRow(ResultSet rs) throws SQLException {
        MembershipPlan m = new MembershipPlan();
        m.setId(rs.getInt("id"));
        m.setName(rs.getString("name"));
        m.setPrice(rs.getDouble("price"));
        m.setDurationMonths(rs.getInt("duration_months"));
        m.setBenefits(rs.getString("benefits"));
        m.setStatus(rs.getString("status"));
        return m;
    }
}
