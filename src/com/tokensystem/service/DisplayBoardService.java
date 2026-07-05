package com.tokensystem.service;

import com.tokensystem.dao.CounterDAO;
import com.tokensystem.dao.QueueDAO;
import com.tokensystem.dao.ServiceDAO;
import com.tokensystem.dao.TokenDAO;
import com.tokensystem.model.Queue;
import com.tokensystem.model.ServiceType;
import com.tokensystem.model.Token;
import com.tokensystem.util.TokenSystemException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DisplayBoardService {
    private TokenDAO tokenDAO;
    private QueueDAO queueDAO;
    private CounterDAO counterDAO;
    private ServiceDAO serviceDAO; // ✅ added

    public DisplayBoardService() {
        tokenDAO = new TokenDAO();
        queueDAO = new QueueDAO();
        counterDAO = new CounterDAO();
        serviceDAO = new ServiceDAO(); // ✅ added
    }

    public Token getCurrentTokenForCounter(int counterId) throws TokenSystemException {
        try {
            List<Token> tokens = tokenDAO.getTokensByStatus(Token.Status.Called);
            for (Token t : tokens) {
                if (t.getCounter() != null
                        && t.getCounter().getCounterId() == counterId
                        && t.getStatus() == Token.Status.Called) {
                    return t;
                }
            }
            return null;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to fetch current token", e);
        }
    }

    // Returns all waiting tokens for each active service.
    public Map<Integer, List<Token>> getNextTokensForAllServices(int limit) throws TokenSystemException {
        Map<Integer, List<Token>> result = new HashMap<>();
        try {
            List<ServiceType> services = serviceDAO.getAllServices();
            for (ServiceType s : services) {
                if (!s.isActive()) continue;
                List<Queue> queues = queueDAO.getQueueByService(s.getServiceId());
                List<Token> tokens = new ArrayList<>();
                for (Queue q : queues) {
                    tokens.add(q.getToken());
                }
                if (!tokens.isEmpty()) {
                    result.put(s.getServiceId(), tokens);
                }
            }
            return result;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to fetch next tokens for all services", e);
        }
    }

    // Keep the old method for backward compatibility if needed.
    public List<Token> getNextTokensForService(int serviceId, int limit) throws TokenSystemException {
        try {
            List<Queue> queues = queueDAO.getQueueByService(serviceId);
            List<Token> tokens = new ArrayList<>();
            for (Queue q : queues) {
                tokens.add(q.getToken());
            }
            return tokens;
        } catch (SQLException e) {
            throw new TokenSystemException("Failed to fetch next tokens", e);
        }
    }
}