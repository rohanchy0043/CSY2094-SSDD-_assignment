package com.tokensystem.service;

import com.tokensystem.dao.QueueDAO;
import com.tokensystem.dao.TokenDAO;
import com.tokensystem.dao.ServiceDAO;
import com.tokensystem.database.DatabaseConnection;
import com.tokensystem.model.Queue;
import com.tokensystem.model.Token;
import com.tokensystem.model.ServiceType;
import com.tokensystem.util.TokenSystemException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QueueManager {
    private QueueDAO queueDAO;
    private TokenDAO tokenDAO;
    private ServiceDAO serviceDAO;

    public QueueManager() {
        queueDAO = new QueueDAO();
        tokenDAO = new TokenDAO();
        serviceDAO = new ServiceDAO();
    }

    // ==================== Queue Operations ====================

    public void enqueueToken(Token token) throws TokenSystemException {
        try {
            queueDAO.addToQueue(token.getTokenId(), token.getService().getServiceId());
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to enqueue token", e);
        }
    }

    public Token callNext(int counterId, int serviceId) throws TokenSystemException {
        try {
            // Check suspension
            ServiceType service = serviceDAO.getServiceById(serviceId);
            if (service == null) throw new TokenSystemException("Service not found");
            if (service.isSuspended()) {
                throw new TokenSystemException("This service queue is currently suspended.");
            }

            Queue nextQueue = queueDAO.getNextByService(serviceId);
            if (nextQueue == null) return null;
            Token token = nextQueue.getToken();
            token.setStatus(Token.Status.Called);
            tokenDAO.updateToken(token);
            queueDAO.removeFromQueue(nextQueue.getQueueId());
            return token;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to call next token", e);
        }
    }

    public List<Queue> getQueueByService(int serviceId) throws TokenSystemException {
        try {
            return queueDAO.getQueueByService(serviceId);
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to retrieve queue", e);
        }
    }

    public int getQueueCountByService(int serviceId) throws TokenSystemException {
        try {
            return queueDAO.getQueueCountByService(serviceId);
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to get queue count", e);
        }
    }

    // ==================== Transfer Operations ====================

    public void transferToken(int tokenId, int newServiceId) throws TokenSystemException {
        try {
            Token token = tokenDAO.getTokenById(tokenId);
            if (token == null) throw new TokenSystemException("Token not found");
            ServiceType newService = serviceDAO.getServiceById(newServiceId);
            if (newService == null) throw new TokenSystemException("Service not found");
            token.setService(newService);
            tokenDAO.updateToken(token);
            queueDAO.removeFromQueueByToken(tokenId);
            queueDAO.addToQueue(tokenId, newServiceId);
        } catch (SQLException e) {
            throw new TokenSystemException("Transfer failed", e);
        }
    }

    public void transferToken(String tokenNumber, int newServiceId) throws TokenSystemException {
        try {
            Token token = tokenDAO.getTokenByNumber(tokenNumber);
            if (token == null) throw new TokenSystemException("Token not found");
            ServiceType newService = serviceDAO.getServiceById(newServiceId);
            if (newService == null || !newService.isActive())
                throw new TokenSystemException("Destination service not available");
            queueDAO.removeFromQueueByToken(token.getTokenId());
            token.setService(newService);
            tokenDAO.updateToken(token);
            queueDAO.addToQueue(token.getTokenId(), newServiceId);
        } catch (SQLException e) {
            throw new TokenSystemException("Transfer failed", e);
        }
    }

    // ==================== Cancel Token ====================

    public void cancelToken(int tokenId) throws TokenSystemException {
        try {
            Token token = tokenDAO.getTokenById(tokenId);
            if (token == null) throw new TokenSystemException("Token not found");
            token.setStatus(Token.Status.Cancelled);
            tokenDAO.updateToken(token);
            queueDAO.removeFromQueueByToken(tokenId);
        } catch (SQLException e) {
            throw new TokenSystemException("Cancellation failed", e);
        }
    }

    // ==================== Queue Monitoring (for Supervisor) ====================

    public List<Queue> getAllQueues(int serviceId) throws TokenSystemException {
        try {
            if (serviceId == 0) {
                List<Queue> all = new ArrayList<>();
                for (int i = 1; i <= 5; i++) {
                    all.addAll(queueDAO.getQueueByService(i));
                }
                return all;
            } else {
                return queueDAO.getQueueByService(serviceId);
            }
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to retrieve queues", e);
        }
    }

    // ==================== Admin System Controls ====================

    /**
     * Suspends a specific queue or all queues.
     */
    public void suspendQueue(String queueName) throws TokenSystemException {
        try {
            List<ServiceType> all = serviceDAO.getAllServices();
            for (ServiceType s : all) {
                if (s.getServiceName().equalsIgnoreCase(queueName) || "All Queues".equalsIgnoreCase(queueName)) {
                    s.setSuspended(true);
                    serviceDAO.updateService(s);
                }
            }
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to suspend queue", e);
        }
    }

    /**
     * Resumes a suspended queue.
     */
    public void resumeQueue(String queueName) throws TokenSystemException {
        try {
            List<ServiceType> all = serviceDAO.getAllServices();
            for (ServiceType s : all) {
                if (s.getServiceName().equalsIgnoreCase(queueName) || "All Queues".equalsIgnoreCase(queueName)) {
                    s.setSuspended(false);
                    serviceDAO.updateService(s);
                }
            }
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to resume queue", e);
        }
    }

    /**
     * Archives token records older than 1 year.
     */
    public int archiveOldTokens() throws TokenSystemException {
        Connection conn = null;
        PreparedStatement insertStmt = null;
        PreparedStatement deleteStmt = null;
        int archived = 0;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            String insertSQL = "INSERT INTO archive_tokens (token_id, token_number, service_id, status, priority, counter_id, customer_name, generated_at, completed_at) " +
                    "SELECT token_id, token_number, service_id, status, priority, counter_id, customer_name, generated_at, completed_at " +
                    "FROM tokens WHERE generated_at < NOW() - INTERVAL 1 YEAR";
            insertStmt = conn.prepareStatement(insertSQL);
            archived = insertStmt.executeUpdate();

            String deleteSQL = "DELETE FROM tokens WHERE generated_at < NOW() - INTERVAL 1 YEAR";
            deleteStmt = conn.prepareStatement(deleteSQL);
            deleteStmt.executeUpdate();

            conn.commit();
            return archived;
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            throw new TokenSystemException("Archive failed", e);
        } finally {
            try { if (insertStmt != null) insertStmt.close(); } catch (SQLException e) {}
            try { if (deleteStmt != null) deleteStmt.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.setAutoCommit(true); } catch (SQLException e) {}
        }
    }
}