package com.sms.db;

import com.sms.model.Quote;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuoteDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Quote> getAll(String category) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM motivation_quotes WHERE status='Active'");
        if (category != null && !category.isBlank() && !"All".equals(category)) {
            sql.append(" AND category = ?");
        }
        sql.append(" ORDER BY id ASC");
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql.toString())) {
            if (category != null && !category.isBlank() && !"All".equals(category)) {
                ps.setString(1, category.trim());
            }
            ResultSet rs = ps.executeQuery();
            List<Quote> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        }
    }

    public Quote getRandom(String category) throws SQLException {
        List<Quote> all = getAll(category);
        if (all.isEmpty()) return null;
        return all.get((int) (System.currentTimeMillis() % all.size()));
    }

    public boolean create(Quote q) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT INTO motivation_quotes (text, category, status) VALUES (?,?,?)")) {
            ps.setString(1, q.getText());
            ps.setString(2, q.getCategory());
            ps.setString(3, q.getStatus() != null ? q.getStatus() : "Active");
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Quote q) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE motivation_quotes SET text=?, category=?, status=? WHERE id=?")) {
            ps.setString(1, q.getText());
            ps.setString(2, q.getCategory());
            ps.setString(3, q.getStatus());
            ps.setInt(4, q.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "DELETE FROM motivation_quotes WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Quote findById(int id) throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT * FROM motivation_quotes WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public int count() throws SQLException {
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT COUNT(*) FROM motivation_quotes WHERE status='Active'")) {
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Quote mapRow(ResultSet rs) throws SQLException {
        Quote q = new Quote();
        q.setId(rs.getInt("id"));
        q.setText(rs.getString("text"));
        q.setCategory(rs.getString("category"));
        q.setStatus(rs.getString("status"));
        return q;
    }
}
