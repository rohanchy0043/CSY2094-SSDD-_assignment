package com.tokensystem.service;

import com.tokensystem.dao.AuditDAO;
import com.tokensystem.dao.CounterDAO;
import com.tokensystem.dao.QueueDAO;
import com.tokensystem.dao.ServiceDAO;
import com.tokensystem.dao.TokenDAO;
import com.tokensystem.model.AuditLog;
import com.tokensystem.model.Counter;
import com.tokensystem.model.Queue;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.Token;
import com.tokensystem.model.User;
import com.tokensystem.util.TokenSystemException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Manages counter operations: add/update, activate/deactivate,
 * call next, complete, recall, skip, and delete counters.
 */
public class CounterManager {

    private final CounterDAO counterDAO;
    private final TokenDAO tokenDAO;
    private final QueueDAO queueDAO;
    private final AuditDAO auditDAO;
    private final ServiceDAO serviceDAO;   // for suspension check

    public CounterManager() {
        counterDAO = new CounterDAO();
        tokenDAO = new TokenDAO();
        queueDAO = new QueueDAO();
        auditDAO = new AuditDAO();
        serviceDAO = new ServiceDAO();
    }

    // ==================== Counter CRUD ====================

    public Counter addCounter(Counter counter) throws TokenSystemException {
        try {
            counterDAO.createCounter(counter);
            return counter;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to add counter", e);
        }
    }

    public Counter updateCounter(Counter counter) throws TokenSystemException {
        try {
            counterDAO.updateCounter(counter);
            return counter;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to update counter", e);
        }
    }

    public List<Counter> getAllCounters() throws TokenSystemException {
        try {
            return counterDAO.getAllCounters();
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to retrieve counters", e);
        }
    }

    /**
     * Deletes a counter after clearing references from tokens, and logs the action.
     */
    public boolean deleteCounter(int counterId, User admin) throws TokenSystemException {
        try {
            // First, remove references to this counter from all tokens
            tokenDAO.clearCounterFromTokens(counterId);

            // Now delete the counter
            boolean deleted = counterDAO.deleteCounter(counterId);
            if (deleted) {
                AuditLog log = new AuditLog();
                log.setUser(admin);
                log.setAction("COUNTER_DELETED");
                log.setDescription("Counter " + counterId + " deleted by " + admin.getUsername());
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            }
            return deleted;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to delete counter", e);
        }
    }

    // ==================== Activate / Deactivate with Audit ====================

    public boolean activateCounter(int counterId, User admin) throws TokenSystemException {
        try {
            Counter c = counterDAO.getCounterById(counterId);
            if (c == null) throw new TokenSystemException("Counter not found");
            c.setActive(true);
            boolean updated = counterDAO.updateCounter(c);
            if (updated) {
                AuditLog log = new AuditLog();
                log.setUser(admin);
                log.setAction("COUNTER_ACTIVATED");
                log.setDescription("Counter " + counterId + " activated by " + admin.getUsername());
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            }
            return updated;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to activate counter", e);
        }
    }

    public boolean deactivateCounter(int counterId, User admin) throws TokenSystemException {
        try {
            Counter c = counterDAO.getCounterById(counterId);
            if (c == null) throw new TokenSystemException("Counter not found");
            c.setActive(false);
            boolean updated = counterDAO.updateCounter(c);
            if (updated) {
                AuditLog log = new AuditLog();
                log.setUser(admin);
                log.setAction("COUNTER_DEACTIVATED");
                log.setDescription("Counter " + counterId + " deactivated by " + admin.getUsername());
                log.setIpAddress("127.0.0.1");
                auditDAO.createAuditLog(log);
            }
            return updated;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to deactivate counter", e);
        }
    }

    // ==================== Token Operations ====================

    public Token getTokenById(int tokenId) throws TokenSystemException {
        try {
            return tokenDAO.getTokenById(tokenId);
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to get token", e);
        }
    }

    /**
     * Calls the next waiting token for a given service and assigns it to a counter.
     * Checks if the service queue is suspended before proceeding.
     */
    public Token callNext(int counterId, int serviceId) throws TokenSystemException {
        try {
            // Check if the service is suspended
            ServiceType service = serviceDAO.getServiceById(serviceId);
            if (service == null) {
                throw new TokenSystemException("Service not found");
            }
            if (service.isSuspended()) {
                throw new TokenSystemException("This service queue is currently suspended.");
            }

            Queue next = queueDAO.getNextByService(serviceId);
            if (next == null) {
                return null; // No waiting tokens
            }

            Token token = next.getToken();
            token.setStatus(Token.Status.Called);
            token.setCalledAt(new Timestamp(System.currentTimeMillis()));

            Counter counter = counterDAO.getCounterById(counterId);
            if (counter == null) {
                throw new TokenSystemException("Counter not found");
            }
            token.setCounter(counter);

            tokenDAO.updateToken(token);
            queueDAO.removeFromQueue(next.getQueueId());

            return token;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to call next token", e);
        }
    }

    public List<Queue> getTokenQueueByService(int serviceId) throws TokenSystemException {
        try {
            return queueDAO.getQueueByService(serviceId);
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to retrieve queue", e);
        }
    }

    public boolean completeService(int tokenId) throws TokenSystemException {
        try {
            Token token = tokenDAO.getTokenById(tokenId);
            if (token == null) throw new TokenSystemException("Token not found");
            token.setStatus(Token.Status.Completed);
            token.setCompletedAt(new Timestamp(System.currentTimeMillis()));
            token.setCounter(null);
            boolean updated = tokenDAO.updateToken(token);
            if (!updated) {
                throw new TokenSystemException("Failed to update token status in database");
            }
            return true;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to complete service", e);
        }
    }

    public boolean recallToken(int tokenId) throws TokenSystemException {
        try {
            Token token = tokenDAO.getTokenById(tokenId);
            if (token == null) throw new TokenSystemException("Token not found");
            token.setCalledAt(new Timestamp(System.currentTimeMillis()));
            tokenDAO.updateToken(token);
            return true;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to recall token", e);
        }
    }

    public boolean skipToken(int tokenId) throws TokenSystemException {
        try {
            Token token = tokenDAO.getTokenById(tokenId);
            if (token == null) throw new TokenSystemException("Token not found");
            token.setStatus(Token.Status.NoShow);
            token.setCounter(null);
            return tokenDAO.updateToken(token);
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to skip token", e);
        }
    }
}