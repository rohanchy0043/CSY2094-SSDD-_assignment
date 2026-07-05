package com.tokensystem.dao;

import com.tokensystem.database.DatabaseConnection;
import com.tokensystem.model.Counter;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.Token;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TokenDAO {
    private Connection connection;

    public TokenDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean createToken(Token token) throws SQLException {
        if (connection == null) {
            return true;
        }
        String sql = "INSERT INTO tokens (token_number, service_id, status, priority, customer_name, contact, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, token.getTokenNumber());
            pstmt.setInt(2, token.getService().getServiceId());
            pstmt.setString(3, token.getStatus().name());
            pstmt.setString(4, token.getPriority().name());
            pstmt.setString(5, token.getCustomerName());
            pstmt.setString(6, token.getContact());
            pstmt.setString(7, token.getNotes());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) token.setTokenId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public Token getTokenById(int id) throws SQLException {
        if (connection == null) {
            return null;
        }
        String sql = "SELECT t.*, s.service_id, s.service_code, s.service_name, c.counter_id, c.counter_name " +
                "FROM tokens t LEFT JOIN service_types s ON t.service_id = s.service_id " +
                "LEFT JOIN counters c ON t.counter_id = c.counter_id WHERE t.token_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Token getTokenByNumber(String number) throws SQLException {
        if (connection == null) {
            return null;
        }
        String sql = "SELECT t.*, s.service_id, s.service_code, s.service_name, c.counter_id, c.counter_name " +
                "FROM tokens t LEFT JOIN service_types s ON t.service_id = s.service_id " +
                "LEFT JOIN counters c ON t.counter_id = c.counter_id WHERE t.token_number = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, number);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Token> getTokensByService(int serviceId) throws SQLException {
        if (connection == null) {
            return new ArrayList<>();
        }
        List<Token> list = new ArrayList<>();
        String sql = "SELECT t.*, s.service_id, s.service_code, s.service_name, c.counter_id, c.counter_name " +
                "FROM tokens t JOIN service_types s ON t.service_id = s.service_id " +
                "LEFT JOIN counters c ON t.counter_id = c.counter_id WHERE t.service_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, serviceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Token> getTokensByStatus(Token.Status status) throws SQLException {
        if (connection == null) {
            return new ArrayList<>();
        }
        List<Token> list = new ArrayList<>();
        String sql = "SELECT t.*, s.service_id, s.service_code, s.service_name, c.counter_id, c.counter_name " +
                "FROM tokens t JOIN service_types s ON t.service_id = s.service_id " +
                "LEFT JOIN counters c ON t.counter_id = c.counter_id WHERE t.status = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Token> getTokensForDate(Date date) throws SQLException {
        if (connection == null) {
            return new ArrayList<>();
        }
        List<Token> list = new ArrayList<>();
        String sql = "SELECT t.*, s.service_id, s.service_code, s.service_name, c.counter_id, c.counter_name " +
                "FROM tokens t JOIN service_types s ON t.service_id = s.service_id " +
                "LEFT JOIN counters c ON t.counter_id = c.counter_id WHERE DATE(t.generated_at) = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDate(1, date);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateToken(Token token) throws SQLException {
        if (connection == null) {
            return true;
        }
        String sql = "UPDATE tokens SET service_id = ?, status = ?, priority = ?, counter_id = ?, " +
                "called_at = ?, completed_at = ?, customer_name = ?, contact = ?, notes = ? WHERE token_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, token.getService().getServiceId());
            pstmt.setString(2, token.getStatus().name());
            pstmt.setString(3, token.getPriority().name());
            pstmt.setObject(4, token.getCounter() != null ? token.getCounter().getCounterId() : null);
            pstmt.setTimestamp(5, token.getCalledAt());
            pstmt.setTimestamp(6, token.getCompletedAt());
            pstmt.setString(7, token.getCustomerName());
            pstmt.setString(8, token.getContact());
            pstmt.setString(9, token.getNotes());
            pstmt.setInt(10, token.getTokenId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteToken(int id) throws SQLException {
        if (connection == null) {
            return true;
        }
        String sql = "DELETE FROM tokens WHERE token_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Sets counter_id = NULL for all tokens that reference the given counter.
     * This removes the foreign key dependency before deleting the counter.
     */
    public boolean clearCounterFromTokens(int counterId) throws SQLException {
        if (connection == null) {
            return true;
        }
        String sql = "UPDATE tokens SET counter_id = NULL WHERE counter_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, counterId);
            return pstmt.executeUpdate() >= 0;
        }
    }

    public int getLastSequenceForToday(int serviceId) throws SQLException {
        if (connection == null) {
            return 0;
        }
        String sql = "SELECT MAX(CAST(SUBSTRING(token_number, -3) AS UNSIGNED)) AS last_seq " +
                "FROM tokens WHERE DATE(generated_at) = CURDATE() AND service_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, serviceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("last_seq");
                }
            }
        }
        return 0;
    }

    private Token mapRow(ResultSet rs) throws SQLException {
        Token token = new Token();
        token.setTokenId(rs.getInt("token_id"));
        token.setTokenNumber(rs.getString("token_number"));
        token.setStatus(Token.Status.valueOf(rs.getString("status")));
        token.setPriority(Token.Priority.valueOf(rs.getString("priority")));
        token.setGeneratedAt(rs.getTimestamp("generated_at"));
        token.setCalledAt(rs.getTimestamp("called_at"));
        token.setCompletedAt(rs.getTimestamp("completed_at"));
        token.setCustomerName(rs.getString("customer_name"));
        token.setContact(rs.getString("contact"));
        token.setNotes(rs.getString("notes"));

        ServiceType service = new ServiceType();
        service.setServiceId(rs.getInt("service_id"));
        service.setServiceCode(rs.getString("service_code"));
        service.setServiceName(rs.getString("service_name"));
        token.setService(service);

        int counterId = rs.getInt("counter_id");
        if (!rs.wasNull()) {
            Counter counter = new Counter();
            counter.setCounterId(counterId);
            counter.setCounterName(rs.getString("counter_name"));
            token.setCounter(counter);
        }
        return token;
    }
}