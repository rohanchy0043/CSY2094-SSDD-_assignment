package com.tokensystem.service;

import com.tokensystem.dao.AuditDAO;
import com.tokensystem.dao.UserDAO;
import com.tokensystem.model.AuditLog;
import com.tokensystem.model.User;
import com.tokensystem.util.PasswordHasher;
import com.tokensystem.util.TokenSystemException;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class AuthenticationService {
    private UserDAO userDAO;
    private AuditDAO auditDAO;
    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MINUTES = 15;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
        this.auditDAO = new AuditDAO();
    }

    public User login(String username, String password) throws TokenSystemException {
        System.out.println("=== LOGIN ATTEMPT ===");
        System.out.println("Username: " + username);

        try {
            User user = userDAO.getUserByUsername(username);
            if (user == null) {
                // Log failed attempt
                AuditLog log = new AuditLog();
                log.setAction("LOGIN_FAILED");
                log.setDescription("User not found: " + username);
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
                throw new TokenSystemException("Invalid username or password");
            }

            System.out.println("User found: " + user.getFullName());
            System.out.println("Role: " + user.getRole().getRoleName());
            System.out.println("Active: " + user.isActive());

            if (!user.isActive()) {
                AuditLog log = new AuditLog();
                log.setUser(user);
                log.setAction("LOGIN_FAILED");
                log.setDescription("Account deactivated: " + username);
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
                throw new TokenSystemException("Account is deactivated");
            }

            // Check lock
            Timestamp lockedUntil = user.getLockedUntil();
            if (lockedUntil != null && lockedUntil.after(Timestamp.from(Instant.now()))) {
                AuditLog log = new AuditLog();
                log.setUser(user);
                log.setAction("LOGIN_FAILED");
                log.setDescription("Account locked until " + lockedUntil);
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
                throw new TokenSystemException("Account locked until " + lockedUntil);
            }

            // Verify password
            String hashedInput = PasswordHasher.hash(password);
            if (!hashedInput.equals(user.getPasswordHash())) {
                int attempts = user.getFailedAttempts() + 1;
                Timestamp lockUntil = null;
                if (attempts >= MAX_ATTEMPTS) {
                    lockUntil = Timestamp.from(Instant.now().plus(LOCK_DURATION_MINUTES, ChronoUnit.MINUTES));
                }
                userDAO.updateFailedAttempts(user.getUserId(), attempts, lockUntil);

                AuditLog log = new AuditLog();
                log.setUser(user);
                log.setAction("LOGIN_FAILED");
                log.setDescription("Invalid password for user: " + username + " (attempt " + attempts + ")");
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
                throw new TokenSystemException("Invalid username or password");
            }

            // Success: reset attempts, update last login
            userDAO.updateFailedAttempts(user.getUserId(), 0, null);
            userDAO.updateLastLogin(user.getUserId());

            AuditLog log = new AuditLog();
            log.setUser(user);
            log.setAction("LOGIN_SUCCESS");
            log.setDescription("User logged in: " + username);
            log.setIpAddress("127.0.0.1");
            auditDAO.createAuditLog(log);

            System.out.println("Login successful.");
            return userDAO.getUserById(user.getUserId());

        } catch (SQLException e) {
            throw new TokenSystemException("Database error during login", e);
        }
    }

    public boolean changePassword(User user, String oldPassword, String newPassword) throws TokenSystemException {
        if (!PasswordHasher.hash(oldPassword).equals(user.getPasswordHash())) {
            throw new TokenSystemException("Old password is incorrect");
        }
        try {
            String newHash = PasswordHasher.hash(newPassword);
            boolean updated = userDAO.updatePassword(user.getUserId(), newHash);
            if (updated) {
                AuditLog log = new AuditLog();
                log.setUser(user);
                log.setAction("PASSWORD_CHANGED");
                log.setDescription("Password changed for user: " + user.getUsername());
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            }
            return updated;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to update password", e);
        }
    }
}