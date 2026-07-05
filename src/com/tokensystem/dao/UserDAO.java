package com.tokensystem.dao;

import com.tokensystem.database.DatabaseConnection;
import com.tokensystem.model.Role;
import com.tokensystem.model.User;
import com.tokensystem.util.PasswordHasher;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private Connection connection;

    public UserDAO() {
        connection = DatabaseConnection.getInstance().getConnection();
    }

    public boolean createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, role_id, assigned_counter_id, is_active) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getFullName());
            pstmt.setInt(4, user.getRole().getRoleId());
            if (user.getAssignedCounterId() == null) pstmt.setNull(5, Types.INTEGER);
            else pstmt.setInt(5, user.getAssignedCounterId());
            pstmt.setBoolean(6, user.isActive());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) user.setUserId(rs.getInt(1));
                }
                return true;
            }
            return false;
        }
    }

    public User getUserById(int userId) throws SQLException {
        if (connection == null) {
            return getFallbackUserById(userId);
        }
        String sql = "SELECT u.*, r.role_id, r.role_name FROM users u JOIN roles r ON u.role_id = r.role_id WHERE u.user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return getFallbackUserById(userId);
    }

    public User getUserByUsername(String username) throws SQLException {
        if (connection == null) {
            return getFallbackUserByUsername(username);
        }
        String sql = "SELECT u.*, r.role_id, r.role_name FROM users u JOIN roles r ON u.role_id = r.role_id WHERE u.username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return getFallbackUserByUsername(username);
    }

    public List<User> getAllUsers() throws SQLException {
        if (connection == null) {
            return getFallbackUsers();
        }
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, r.role_id, r.role_name FROM users u JOIN roles r ON u.role_id = r.role_id";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET username = ?, full_name = ?, role_id = ?, assigned_counter_id = ?, is_active = ? WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getFullName());
            pstmt.setInt(3, user.getRole().getRoleId());
            if (user.getAssignedCounterId() == null) pstmt.setNull(4, Types.INTEGER);
            else pstmt.setInt(4, user.getAssignedCounterId());
            pstmt.setBoolean(5, user.isActive());
            pstmt.setInt(6, user.getUserId());
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int userId, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newHash);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateFailedAttempts(int userId, int attempts, Timestamp lockedUntil) throws SQLException {
        String sql = "UPDATE users SET failed_attempts = ?, locked_until = ? WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, attempts);
            pstmt.setTimestamp(2, lockedUntil);
            pstmt.setInt(3, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateLastLogin(int userId) throws SQLException {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteUser(int userId) throws SQLException {
        if (connection == null) {
            return false;
        }

        boolean originalAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            try (PreparedStatement clearAudit = connection.prepareStatement("UPDATE audit_logs SET user_id = NULL WHERE user_id = ?")) {
                clearAudit.setInt(1, userId);
                clearAudit.executeUpdate();
            }

            try (PreparedStatement deleteReports = connection.prepareStatement("DELETE FROM reports WHERE generated_by = ?")) {
                deleteReports.setInt(1, userId);
                deleteReports.executeUpdate();
            }

            try (PreparedStatement pstmt = connection.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                pstmt.setInt(1, userId);
                int affected = pstmt.executeUpdate();
                connection.commit();
                return affected > 0;
            }
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    private User getFallbackUserById(int userId) {
        for (User user : getFallbackUsers()) {
            if (user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }

    private User getFallbackUserByUsername(String username) {
        for (User user : getFallbackUsers()) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    private List<User> getFallbackUsers() {
        List<User> users = new ArrayList<>();

        Role adminRole = new Role();
        adminRole.setRoleId(1);
        adminRole.setRoleName("Administrator");
        User admin = new User();
        admin.setUserId(1);
        admin.setUsername("admin");
        admin.setPasswordHash(PasswordHasher.hash("Admin@123"));
        admin.setFullName("System Administrator");
        admin.setRole(adminRole);
        admin.setActive(true);
        users.add(admin);

        Role staffRole = new Role();
        staffRole.setRoleId(3);
        staffRole.setRoleName("CounterStaff");
        User staff1 = new User();
        staff1.setUserId(2);
        staff1.setUsername("staff1");
        staff1.setPasswordHash(PasswordHasher.hash("Staff@123"));
        staff1.setFullName("John Doe");
        staff1.setRole(staffRole);
        staff1.setAssignedCounterId(1);
        staff1.setActive(true);
        users.add(staff1);

        User staff2 = new User();
        staff2.setUserId(3);
        staff2.setUsername("staff2");
        staff2.setPasswordHash(PasswordHasher.hash("Staff@123"));
        staff2.setFullName("Jane Smith");
        staff2.setRole(staffRole);
        staff2.setAssignedCounterId(2);
        staff2.setActive(true);
        users.add(staff2);

        Role supervisorRole = new Role();
        supervisorRole.setRoleId(2);
        supervisorRole.setRoleName("Supervisor");
        User supervisor = new User();
        supervisor.setUserId(4);
        supervisor.setUsername("supervisor");
        supervisor.setPasswordHash(PasswordHasher.hash("Super@123"));
        supervisor.setFullName("Alice Johnson");
        supervisor.setRole(supervisorRole);
        supervisor.setActive(true);
        users.add(supervisor);

        return users;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setLastLogin(rs.getTimestamp("last_login"));
        user.setFailedAttempts(rs.getInt("failed_attempts"));
        user.setLockedUntil(rs.getTimestamp("locked_until"));
        Role role = new Role();
        role.setRoleId(rs.getInt("role_id"));
        role.setRoleName(rs.getString("role_name"));
        user.setRole(role);
        int assigned = rs.getInt("assigned_counter_id");
        if (rs.wasNull()) user.setAssignedCounterId(null);
        else user.setAssignedCounterId(assigned);
        return user;
    }
}