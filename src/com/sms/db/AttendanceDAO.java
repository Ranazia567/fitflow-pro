package com.sms.db;

import com.sms.model.Attendance;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

public class AttendanceDAO {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public boolean markAttendance(int memberId) throws SQLException {
        String today = LocalDate.now().toString();
        String now   = LocalTime.now().toString().substring(0, 5);
        String sql   = "INSERT OR IGNORE INTO attendance (member_id, date, check_time, status) VALUES (?, ?, ?, 'Present')";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setString(2, today);
            ps.setString(3, now);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasMarkedToday(int memberId) throws SQLException {
        String today = LocalDate.now().toString();
        String sql   = "SELECT COUNT(*) FROM attendance WHERE member_id = ? AND date = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setString(2, today);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public int getTodayCount() throws SQLException {
        String today = LocalDate.now().toString();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM attendance WHERE date = ?")) {
            ps.setString(1, today);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<Attendance> getAll() throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, m.full_name FROM attendance a JOIN members m ON a.member_id = m.id ORDER BY a.date DESC, a.check_time DESC LIMIT 200";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Attendance a = new Attendance();
                a.setId(rs.getInt("id"));
                a.setMemberId(rs.getInt("member_id"));
                a.setMemberName(rs.getString("full_name"));
                a.setDate(rs.getString("date"));
                a.setCheckTime(rs.getString("check_time"));
                a.setStatus(rs.getString("status"));
                list.add(a);
            }
        }
        return list;
    }

    public List<Attendance> getByMember(int memberId) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE member_id = ? ORDER BY date DESC LIMIT 90";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Attendance a = new Attendance();
                a.setId(rs.getInt("id"));
                a.setMemberId(memberId);
                a.setDate(rs.getString("date"));
                a.setCheckTime(rs.getString("check_time"));
                a.setStatus(rs.getString("status"));
                list.add(a);
            }
        }
        return list;
    }

    public int getMemberMonthCount(int memberId) throws SQLException {
        String yearMonth = LocalDate.now().toString().substring(0, 7); // YYYY-MM
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM attendance WHERE member_id = ? AND date LIKE ?")) {
            ps.setInt(1, memberId);
            ps.setString(2, yearMonth + "%");
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
