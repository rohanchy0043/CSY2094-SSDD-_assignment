package com.tokensystem.dao;

import com.tokensystem.database.DatabaseConnection;
import com.tokensystem.model.Queue;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.Token;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QueueDAO {
    private Connection connection;
    private TokenDAO tokenDAO;
    private ServiceDAO serviceDAO;

    public QueueDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
        tokenDAO = new TokenDAO();
        serviceDAO = new ServiceDAO();
    }

    public boolean addToQueue(int tokenId, int serviceId) throws SQLException {
        if (connection == null) {
            return true;
        }
        // get current max position for that service
        String posSql = "SELECT COALESCE(MAX(position), 0) + 1 AS next_pos FROM queue WHERE service_id = ?";
        int position = 1;
        try (PreparedStatement pstmt = connection.prepareStatement(posSql)) {
            pstmt.setInt(1, serviceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) position = rs.getInt("next_pos");
            }
        }
        String sql = "INSERT INTO queue (token_id, service_id, position) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, tokenId);
            pstmt.setInt(2, serviceId);
            pstmt.setInt(3, position);
            return pstmt.executeUpdate() > 0;
        }
    }

    public Queue getQueueById(int queueId) throws SQLException {
        if (connection == null) {
            return null;
        }
        String sql = "SELECT * FROM queue WHERE queue_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, queueId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Queue getNextByService(int serviceId) throws SQLException {
        if (connection == null) {
            return null;
        }
        String sql = "SELECT * FROM queue WHERE service_id = ? ORDER BY position LIMIT 1";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, serviceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Queue> getQueueByService(int serviceId) throws SQLException {
        if (connection == null) {
            return new ArrayList<>();
        }
        List<Queue> list = new ArrayList<>();
        String sql = "SELECT * FROM queue WHERE service_id = ? ORDER BY position";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, serviceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean removeFromQueue(int queueId) throws SQLException {
        if (connection == null) {
            return true;
        }
        String sql = "DELETE FROM queue WHERE queue_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, queueId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean removeFromQueueByToken(int tokenId) throws SQLException {
        if (connection == null) {
            return true;
        }
        String sql = "DELETE FROM queue WHERE token_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, tokenId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public int getQueueCountByService(int serviceId) throws SQLException {
        if (connection == null) {
            return 0;
        }
        String sql = "SELECT COUNT(*) FROM queue WHERE service_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, serviceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private Queue mapRow(ResultSet rs) throws SQLException {
        Queue q = new Queue();
        q.setQueueId(rs.getInt("queue_id"));
        q.setPosition(rs.getInt("position"));
        q.setEstimatedWaitTime(rs.getInt("estimated_wait_time"));
        q.setEnqueuedAt(rs.getTimestamp("enqueued_at"));
        try {
            Token token = tokenDAO.getTokenById(rs.getInt("token_id"));
            q.setToken(token);
            ServiceType service = serviceDAO.getServiceById(rs.getInt("service_id"));
            q.setService(service);
        } catch (SQLException e) {
            System.err.println("Queue mapping failed: " + e.getMessage());
        }
        return q;
    }
}