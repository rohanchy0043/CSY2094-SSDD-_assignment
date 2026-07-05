package com.tokensystem.dao;

import com.tokensystem.database.DatabaseConnection;
import com.tokensystem.model.AuditLog;
import com.tokensystem.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditDAO {
    private Connection connection;
    private UserDAO userDAO;

    public AuditDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
        userDAO = new UserDAO();
    }

    // Create a new audit log entry
    public boolean createAuditLog(AuditLog log) throws SQLException {
        String sql = "INSERT INTO audit_logs (user_id, action, description, ip_address) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setObject(1, log.getUser() != null ? log.getUser().getUserId() : null);
            pstmt.setString(2, log.getAction());
            pstmt.setString(3, log.getDescription());
            pstmt.setString(4, log.getIpAddress());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) log.setLogId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public List<AuditLog> getAllAuditLogs() throws SQLException {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs ORDER BY created_at DESC";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<AuditLog> getAuditLogsByUser(int userId) throws SQLException {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT * FROM audit_logs WHERE user_id = ? ORDER BY created_at DESC";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setLogId(rs.getInt("log_id"));
        log.setAction(rs.getString("action"));
        log.setDescription(rs.getString("description"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            User user = userDAO.getUserById(rs.getInt("user_id"));
            log.setUser(user);
        } catch (SQLException e) { /* ignore */ }
        return log;
    }
}