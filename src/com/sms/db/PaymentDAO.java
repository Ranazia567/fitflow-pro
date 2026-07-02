package com.sms.db;

import com.sms.model.Payment;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class PaymentDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public boolean addPayment(Payment p) throws SQLException {
        String sql = "INSERT INTO payments (member_id,amount,plan,paid_date,due_date,status,notes) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, p.getMemberId());
            ps.setDouble(2, p.getAmount());
            ps.setString(3, p.getPlan());
            ps.setString(4, p.getPaidDate());
            ps.setString(5, p.getDueDate());
            ps.setString(6, p.getStatus());
            ps.setString(7, p.getNotes());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Payment> getAll() throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, m.full_name FROM payments p JOIN members m ON p.member_id = m.id ORDER BY p.id DESC LIMIT 500";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs, true));
        }
        return list;
    }

    public List<Payment> getByMember(int memberId) throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE member_id = ? ORDER BY id DESC";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs, false));
        }
        return list;
    }

    public double getMonthlyRevenue() throws SQLException {
        String yearMonth = LocalDate.now().toString().substring(0, 7);
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COALESCE(SUM(amount),0) FROM payments WHERE paid_date LIKE ? AND status = 'Paid'")) {
            ps.setString(1, yearMonth + "%");
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    public int getPendingCount() throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM payments WHERE status = 'Pending'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean deletePayment(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "DELETE FROM payments WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Payment mapRow(ResultSet rs, boolean withName) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setMemberId(rs.getInt("member_id"));
        if (withName) p.setMemberName(rs.getString("full_name"));
        p.setAmount(rs.getDouble("amount"));
        p.setPlan(rs.getString("plan"));
        p.setPaidDate(rs.getString("paid_date"));
        p.setDueDate(rs.getString("due_date"));
        p.setStatus(rs.getString("status"));
        p.setNotes(rs.getString("notes"));
        return p;
    }
}
