package com.tokensystem.dao;

import com.tokensystem.database.DatabaseConnection;
import com.tokensystem.model.Counter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CounterDAO {
    private Connection connection;

    public CounterDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean createCounter(Counter counter) throws SQLException {
        String sql = "INSERT INTO counters (counter_name, is_active) VALUES (?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, counter.getCounterName());
            pstmt.setBoolean(2, counter.isActive());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) counter.setCounterId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public Counter getCounterById(int id) throws SQLException {
        String sql = "SELECT * FROM counters WHERE counter_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Counter> getAllCounters() throws SQLException {
        if (connection == null) {
            return getFallbackCounters();
        }
        List<Counter> list = new ArrayList<>();
        String sql = "SELECT * FROM counters ORDER BY counter_id ASC";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Counter> getActiveCounters() throws SQLException {
        if (connection == null) {
            return getFallbackCounters();
        }
        List<Counter> list = new ArrayList<>();
        String sql = "SELECT * FROM counters WHERE is_active = TRUE ORDER BY counter_id ASC";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean updateCounter(Counter counter) throws SQLException {
        String sql = "UPDATE counters SET counter_name = ?, is_active = ? WHERE counter_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, counter.getCounterName());
            pstmt.setBoolean(2, counter.isActive());
            pstmt.setInt(3, counter.getCounterId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteCounter(int id) throws SQLException {
        String sql = "DELETE FROM counters WHERE counter_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    private List<Counter> getFallbackCounters() {
        List<Counter> counters = new ArrayList<>();
        Counter counter1 = new Counter();
        counter1.setCounterId(1);
        counter1.setCounterName("Counter 1 - New Accounts");
        counter1.setActive(true);
        counters.add(counter1);

        Counter counter2 = new Counter();
        counter2.setCounterId(2);
        counter2.setCounterName("Counter 2 - Cash");
        counter2.setActive(true);
        counters.add(counter2);

        Counter counter3 = new Counter();
        counter3.setCounterId(3);
        counter3.setCounterName("Counter 3 - Complaints");
        counter3.setActive(true);
        counters.add(counter3);

        Counter counter4 = new Counter();
        counter4.setCounterId(4);
        counter4.setCounterName("Counter 4 - General");
        counter4.setActive(true);
        counters.add(counter4);

        Counter counter5 = new Counter();
        counter5.setCounterId(5);
        counter5.setCounterName("Counter 5 - Premium");
        counter5.setActive(true);
        counters.add(counter5);

        return counters;
    }

    private Counter mapRow(ResultSet rs) throws SQLException {
        Counter c = new Counter();
        c.setCounterId(rs.getInt("counter_id"));
        c.setCounterName(rs.getString("counter_name"));
        c.setActive(rs.getBoolean("is_active"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        return c;
    }
}